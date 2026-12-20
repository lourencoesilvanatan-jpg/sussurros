package com.sussurros.assombracao;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;

import com.sussurros.entidade.HospedeEntity;

/**
 * A cama que recusa (0.9.0-alpha45): a ideia do dono de 20/12/2026, quase como ele disse.
 *
 * Ele clica na cama de noite e, em vez de deitar, aparece a linha do próprio jogo, no lugar e no formato de "há
 * monstros por perto": "Você não pode dormir agora: está sendo observado." É a recusa do jogo
 * ({@code Player.BedSleepingProblem}, que na 26.2 é um record com o texto), devolvida pelo evento
 * {@code EntitySleepEvents.ALLOW_SLEEPING} da Fabric. Sem mixin.
 *
 * QUANDO É VERDADE (a regra que ele aprende): a criatura existe agora a até {@link #RAIO} blocos dele, ou o
 * encalço está vindo, ou ele a viu de verdade nos últimos {@link #VISTO_HA} segundos. Então a recusa informa, como
 * a dos monstros: se a cama recusou, havia alguém.
 *
 * QUANDO MENTE: só da fase 4, só depois de ele ter visto pelo menos uma recusa verdadeira (a mentira só funciona
 * contra uma regra aprendida), numa noite em dez decidida por hash do UUID e do dia (sem gerador).
 *
 * SEMPRE DEIXA DORMIR NA SEGUNDA VEZ (o dono escolheu: "impede, a segunda tentativa vale"). Uma recusa por noite
 * no máximo: recusar sem saída seria prender um verbo dele, e três noites sem dormir trazem os fantasmas do jogo.
 *
 * Só de noite (de dia o jogo já recusa com o texto dele), só no mundo normal, nunca em criativo ou espectador, da
 * fase 2 em diante e depois do primeiro contato. É resposta a uma ação dele (o clique): não gasta saldo de
 * atenção, mas registra a família CABECA. A recusa com uma criatura de comando por perto acontece (o teste usa),
 * e não conta para destrancar a mentira. Nada aqui sorteia.
 */
public final class CamaQueRecusa {
	/** Recusas verdadeiras que ele já viu (as de criatura de comando não contam). Destranca a mentira. */
	static final String VERDADES = "cama_recusas";
	/** Até quantos blocos a criatura conta como "por perto". */
	static final int RAIO = 48;
	/** Segundos depois de ele a ver de verdade em que a recusa ainda é verdade. */
	static final int VISTO_HA = 120;
	/** A mentira é uma noite em tanto, da fase 4. */
	static final float CHANCE_MENTIRA = 0.1F;
	/** Quantos textos há (message.sussurros.cama.recusa.N). */
	static final int TEXTOS = 2;

	public enum Motivo {
		VERDADE, MENTIRA
	}

	private CamaQueRecusa() {
	}

	static void registrar() {
		EntitySleepEvents.ALLOW_SLEEPING.register((player, cama) -> player instanceof ServerPlayer p ? decidir(p, cama) : null);
	}

	// ===== As contas, sem mundo (JUnit) =====

	/** É a noite da mentira? Hash do UUID e do dia, sem gerador. */
	public static boolean noiteDaMentira(UUID id, int dia) {
		return Relance.sorteioDaNoite(id, dia * 53 + 11) < CHANCE_MENTIRA;
	}

	/**
	 * O que fazer, sem mundo. jaRecusouHoje: houve recusa nesta noite (a segunda sempre deixa). alguem: a regra da
	 * verdade. Devolve null quando deixa dormir.
	 */
	public static @Nullable Motivo motivo(int fase, boolean jaRecusouHoje, boolean alguem, int verdadesVistas, boolean noiteDaMentira) {
		if (fase < 2 || jaRecusouHoje) {
			return null;
		}
		if (alguem) {
			return Motivo.VERDADE;
		}
		if (fase >= 4 && verdadesVistas >= 1 && noiteDaMentira) {
			return Motivo.MENTIRA;
		}
		return null;
	}

	/** Qual texto: o primeiro é sempre o 0 ("está sendo observado"); depois varia pelo dia. */
	public static int texto(int verdadesVistas, int dia) {
		return verdadesVistas <= 1 ? 0 : Math.floorMod(dia, TEXTOS);
	}

	// ===== O evento =====

	static Player.@Nullable BedSleepingProblem decidir(ServerPlayer p, BlockPos cama) {
		return decidir(p, cama, false);
	}

	/** qualquerHora: só o teste (o mundo de teste é um só, e a hora dele não é de nenhum teste). */
	private static Player.@Nullable BedSleepingProblem decidir(ServerPlayer p, BlockPos cama, boolean qualquerHora) {
		if (!(p.level() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || p.isCreative() || p.isSpectator()
				|| !qualquerHora && !Diretor.ehNoite(level)) {
			return null;
		}
		Memoria m = Memoria.de(p);
		if (!PrimeiroContato.liberado(m) || m.get(Avesso.DENTRO) == 1) {
			return null;
		}
		EstadoJogador e = Diretor.estado(p);
		long seg = level.getGameTime() / 20;
		int dia = (int) (level.getDefaultClockTime() / 24000L);
		boolean jaRecusou = e.camaRecusouDia == dia;
		HospedeEntity perto = criaturaPorPerto(level, p, e);
		boolean visto = e.criaturaVistaEm >= 0 && seg - e.criaturaVistaEm <= VISTO_HA;
		boolean alguem = perto != null || e.encalco != null || visto;
		int fase = m.get(Memoria.FASE);
		Motivo motivo = motivo(fase, jaRecusou, alguem, m.get(VERDADES), noiteDaMentira(p.getUUID(), dia));
		if (motivo == null) {
			if (jaRecusou) {
				Depuracao.log(p, seg, "CAMA deixou segunda=sim");
			}
			return null;
		}
		boolean deComando = perto != null && perto.ehTeste() && e.encalco == null && !visto;
		e.camaRecusouDia = dia;
		if (motivo == Motivo.VERDADE && !deComando) {
			m.add(VERDADES, 1);
			m.salvar();
		}
		int texto = texto(m.get(VERDADES), dia);
		if (!deComando) {
			Familias.registrar(p, e, Familias.Familia.CABECA, "CAMA_RECUSOU", seg);
		}
		String porque = perto != null ? "criatura" : e.encalco != null ? "encalco" : visto ? "visto" : "-";
		Depuracao.log(p, seg, "CAMA recusou motivo=" + motivo + " porque=" + porque + " texto=" + texto
				+ " deFora=" + (Casa.deFora(m, cama) ? "sim" : "nao") + " fase=" + fase + " forcado=" + (deComando ? "sim" : "nao"));
		return new Player.BedSleepingProblem(Component.translatable("message.sussurros.cama.recusa." + texto));
	}

	private static @Nullable HospedeEntity criaturaPorPerto(ServerLevel level, ServerPlayer p, EstadoJogador e) {
		HospedeEntity h = e.criatura;
		if (h == null || h.isRemoved() || h.level() != level || h.distanceToSqr(p) > (double) RAIO * RAIO) {
			return null;
		}
		return h;
	}

	// ===== Para os testes de servidor =====

	/** Ele clicou nesta cama agora: o que o jogo responderia? null: deixa dormir. */
	public static @Nullable Component recusaParaTeste(ServerPlayer p, BlockPos cama) {
		Player.BedSleepingProblem r = decidir(p, cama, true);
		return r == null ? null : r.message();
	}

	/** Esquece a recusa desta noite e o "viu há pouco". */
	public static void esquecerParaTeste(ServerPlayer p) {
		EstadoJogador e = Diretor.estado(p);
		e.camaRecusouDia = -1;
		e.criaturaVistaEm = -1;
	}
}
