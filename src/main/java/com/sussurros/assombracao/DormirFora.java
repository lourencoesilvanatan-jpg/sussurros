package com.sussurros.assombracao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.sussurros.assombracao.manifestacao.PedidoManifestacao;
import com.sussurros.entidade.HospedeEntity;
import com.sussurros.registro.ModSons;

/**
 * Dormir fora é pior (0.9.0-alpha46, a ideia do dono de 20/12: "a casa não é segura, mas outros lugares são ainda
 * piores"). A proposta é a 4.2 de `pesquisa/2026-12-20-cama-bichos-trapaca-e-o-outro-lado.md`.
 *
 * Uma escada, decidida quando ele deita (uma vez por dia do jogo, por um hash do UUID e do dia, sem o sorteio do mundo):
 *
 * - ACORDA_FORA: ele acorda de pé a dois ou três blocos da cama, no lugar mais escuro em volta dela, em vez de ao lado.
 *   Só num lugar seguro (chão inteiro, dois de altura livres, sem líquido) e à vista da cama.
 * - PE_DA_CAMA (fase 3+): dois ticks depois de acordar, a criatura está de pé ao pé da cama, virada para ela, fora da
 *   tela dele. Visto, vira a cabeça para ele e dissolve (modo OCUPADO, a regra do relance); sem ser visto, some em seis
 *   segundos. Chegar perto dela a faz não estar mais lá.
 * - NOITE (fase 4, só com ele sozinho no mundo): ele dorme e acorda ainda de noite, e ouve passos indo embora dali. A
 *   segunda vez que deitar na mesma noite, a noite passa. O jogo zera a conta das noites sem dormir ao deitar
 *   (`ServerPlayer.startSleeping`), então isso não traz os fantasmas.
 *
 * Fora (mais de 64 blocos da casa, `Casa.deFora`) a escada sobe; em casa só o ACORDA_FORA, raro. A primeira noite fora
 * de todas não tem nada: só conta. Nada disso por comando, em criativo, antes do primeiro contato, nem no outro lado.
 * Não gasta atenção ao acordar (é resposta a ele ter deitado); a criatura vista gasta, como a do Ocupado.
 */
public final class DormirFora {
	private DormirFora() {
	}

	public enum Degrau {
		NADA, ACORDA_FORA, PE_DA_CAMA, NOITE
	}

	static final String NOITES = "fora_noites";       // noites dormidas fora de casa (uma por dia do jogo)
	static final String ULTIMO_DIA = "fora_dia";       // o último dia contado, mais um (0: nunca)
	static final String PE_DA_CAMA_VEZES = "fora_pe";  // quantas vezes ela esteve ao pé da cama
	static final double CHANCE_EM_CASA = 0.12;
	static final double CHANCE_NOITE = 0.25;
	static final double CHANCE_PE = 0.6;
	private static final int DURACAO_PE = 20 * 6;
	private static final int INTENSIDADE = 18; // um pouco menos que o Ocupado (22): é um instante

	/** A escada, sem mundo. `sorteio` em [0, 1), do hash da noite. */
	public static Degrau degrau(int fase, boolean deFora, int noitesFora, boolean sozinho, int vezesPe, double sorteio) {
		if (fase < 2) {
			return Degrau.NADA;
		}
		if (!deFora) {
			return fase >= 3 && sorteio < CHANCE_EM_CASA ? Degrau.ACORDA_FORA : Degrau.NADA;
		}
		if (noitesFora < 2) {
			return Degrau.NADA; // a primeira noite fora é só a primeira
		}
		if (fase >= 4 && sozinho && sorteio < CHANCE_NOITE) {
			return Degrau.NOITE;
		}
		if (fase >= 3 && (vezesPe == 0 || sorteio < CHANCE_PE)) {
			return Degrau.PE_DA_CAMA;
		}
		return Degrau.ACORDA_FORA;
	}

	public static void registrar() {
		EntitySleepEvents.MODIFY_WAKE_UP_POSITION.register((entity, cama, estado, normal) ->
				entity instanceof ServerPlayer p ? ondeAcorda(p, cama, normal) : normal);
		EntitySleepEvents.ALLOW_RESETTING_TIME.register(player ->
				!(player instanceof ServerPlayer p) || !segurarANoite(p));
	}

	private static float sorteio(ServerPlayer p, int dia) {
		return Relance.sorteioDaNoite(p.getUUID(), dia * 71 + 29);
	}

	/** Deitou (depois da Casa contar a noite). Decide o degrau desta noite. */
	static void aoDeitar(ServerPlayer p, BlockPos cama) {
		aoDeitar(p, cama, (int) (p.level().getDefaultClockTime() / 24000L));
	}

	private static void aoDeitar(ServerPlayer p, BlockPos cama, int dia) {
		ServerLevel level = p.level();
		EstadoJogador e = Diretor.estado(p);
		e.foraDegrau = Degrau.NADA;
		e.foraCama = null;
		if (level.dimension() != Level.OVERWORLD || p.isCreative() || p.isSpectator()) {
			return;
		}
		Memoria m = Memoria.de(p);
		if (!PrimeiroContato.liberado(m) || m.get(Avesso.DENTRO) == 1) {
			return;
		}
		long seg = level.getGameTime() / 20;
		boolean fora = Casa.deFora(m, cama);
		if (fora && m.get(ULTIMO_DIA) != dia + 1) {
			m.add(NOITES, 1);
			m.set(ULTIMO_DIA, dia + 1);
			m.salvar();
		}
		if (e.foraNoiteDia == dia) {
			Depuracao.log(p, seg, "FORA deitou degrau=NADA motivo=SEGUNDA_DA_NOITE");
			return; // a noite que não passou: desta vez ela passa
		}
		boolean sozinho = level.getServer().getPlayerList().getPlayerCount() == 1;
		Degrau d = degrau(m.get(Memoria.FASE), fora, m.get(NOITES), sozinho, m.get(PE_DA_CAMA_VEZES), sorteio(p, dia));
		e.foraDegrau = d;
		e.foraCama = cama.immutable();
		Depuracao.log(p, seg, String.format(Locale.ROOT, "FORA deitou degrau=%s deFora=%s noitesFora=%d fase=%d sozinho=%s",
				d, fora ? "sim" : "nao", m.get(NOITES), m.get(Memoria.FASE), sozinho ? "sim" : "nao"));
	}

	/** A noite não passa para ele (o jogo pergunta a cada jogador deitado). */
	private static boolean segurarANoite(ServerPlayer p) {
		EstadoJogador e = Diretor.estado(p);
		return e.foraDegrau == Degrau.NOITE && p.level().getServer().getPlayerList().getPlayerCount() == 1
				&& Memoria.de(p).get(Avesso.DENTRO) != 1;
	}

	/** Onde ele fica de pé ao acordar. */
	private static Vec3 ondeAcorda(ServerPlayer p, BlockPos cama, Vec3 normal) {
		EstadoJogador e = Diretor.estado(p);
		if (e.foraDegrau != Degrau.ACORDA_FORA || !cama.equals(e.foraCama)) {
			return normal;
		}
		ServerLevel level = p.level();
		BlockPos lugar = lugarParaAcordar(level, cama);
		long seg = level.getGameTime() / 20;
		if (lugar == null) {
			Depuracao.log(p, seg, "FORA acordou_fora sem_lugar cama=" + cama.toShortString());
			return normal;
		}
		Depuracao.log(p, seg, "FORA acordou_fora cama=" + cama.toShortString() + " pos=" + lugar.toShortString());
		return Vec3.atBottomCenterOf(lugar);
	}

	/** Um lugar de pé a dois ou três blocos da cama, à vista dela, o mais escuro. Sem sorteio. */
	@Nullable
	static BlockPos lugarParaAcordar(ServerLevel level, BlockPos cama) {
		List<BlockPos> lugares = lugaresEmVolta(level, cama, 2, 3, null);
		lugares.sort(Comparator.comparingInt((BlockPos b) -> level.getBrightness(LightLayer.BLOCK, b)
				+ level.getBrightness(LightLayer.SKY, b)).thenComparingLong(BlockPos::asLong));
		return lugares.isEmpty() ? null : lugares.get(0);
	}

	/** Lugares de pé, seguros e à vista da cama, a uma distância de `min` a `max` blocos. */
	private static List<BlockPos> lugaresEmVolta(ServerLevel level, BlockPos cama, int min, int max, @Nullable ServerPlayer foraDaTelaDe) {
		List<BlockPos> lugares = new ArrayList<>();
		Vec3 olhoDaCama = Vec3.atCenterOf(cama).add(0, 0.6, 0);
		for (int dx = -max; dx <= max; dx++) {
			for (int dz = -max; dz <= max; dz++) {
				int d2 = dx * dx + dz * dz;
				if (d2 < min * min || d2 > max * max) {
					continue;
				}
				for (int dy = -1; dy <= 1; dy++) {
					BlockPos pe = cama.offset(dx, dy, dz);
					if (!seguro(level, pe)) {
						continue;
					}
					Vec3 cabeca = Vec3.atBottomCenterOf(pe).add(0, 1.5, 0);
					if (level.clip(new ClipContext(olhoDaCama, cabeca, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY,
							net.minecraft.world.phys.shapes.CollisionContext.empty())).getType() != HitResult.Type.MISS) {
						continue;
					}
					if (foraDaTelaDe != null && Diretor.naTela(foraDaTelaDe, pe)) {
						continue;
					}
					lugares.add(pe);
					break;
				}
			}
		}
		return lugares;
	}

	private static boolean seguro(ServerLevel level, BlockPos pe) {
		BlockState chao = level.getBlockState(pe.below());
		return chao.isFaceSturdy(level, pe.below(), Direction.UP) && chao.getFluidState().isEmpty()
				&& Diretor.livre(level, pe) && Diretor.livre(level, pe.above())
				&& level.getFluidState(pe).isEmpty() && level.getFluidState(pe.above()).isEmpty();
	}

	/** Acordou (de dentro do `Diretor.aoAcordar`, com a Memoria dele). */
	static void aoAcordar(ServerLevel level, ServerPlayer p, Memoria m, BlockPos cama) {
		EstadoJogador e = Diretor.estado(p);
		Degrau d = e.foraDegrau;
		e.foraDegrau = Degrau.NADA;
		if (!cama.equals(e.foraCama)) {
			return;
		}
		long seg = level.getGameTime() / 20;
		if (d == Degrau.NOITE && Diretor.ehNoite(level)) {
			e.foraNoiteDia = (int) (level.getDefaultClockTime() / 24000L);
			Depuracao.log(p, seg, "FORA noite_nao_passou cama=" + cama.toShortString());
			passosIndoEmbora(level, p, cama);
		} else if (d == Degrau.PE_DA_CAMA && p.isSleepingLongEnough()) {
			m.add(PE_DA_CAMA_VEZES, 1);
			Diretor.agendar(level, 2, () -> peDaCama(level, p, cama, false));
		}
	}

	/** Quem não passou a noite é que não dormiu: passos saindo de perto da cama, para longe, só para ele. */
	private static void passosIndoEmbora(ServerLevel level, ServerPlayer p, BlockPos cama) {
		Vec3 de = Vec3.atBottomCenterOf(cama);
		Vec3 rumo = new Vec3(-p.getLookAngle().x, 0, -p.getLookAngle().z);
		if (rumo.lengthSqr() < 0.01) {
			rumo = new Vec3(1, 0, 0);
		}
		rumo = rumo.normalize();
		for (int i = 0; i < 7; i++) {
			Vec3 onde = de.add(rumo.scale(1.5 + i * 0.9));
			float volume = 0.9F - i * 0.1F;
			Diretor.agendar(level, 6 + i * 9, () -> {
				if (!p.isRemoved()) {
					BlockState chao = level.getBlockState(BlockPos.containing(onde).below());
					if (!chao.isAir()) {
						ModSons.tocarEventoPara(p, chao.getSoundType().getStepSound(), SoundSource.HOSTILE,
								onde.x, onde.y, onde.z, volume, 0.75F);
					}
				}
			});
		}
	}

	/** Ela, de pé ao pé da cama, fora da tela dele. */
	static boolean peDaCama(ServerLevel level, ServerPlayer p, BlockPos cama, boolean forcado) {
		if (p.isRemoved()) {
			return false;
		}
		EstadoJogador e = Diretor.estado(p);
		long seg = level.getGameTime() / 20;
		if (e.criatura != null && !e.criatura.isRemoved()) {
			Depuracao.log(p, seg, "FORA pe_da_cama ocupado=criatura");
			return false;
		}
		List<BlockPos> lugares = lugaresEmVolta(level, cama, 2, 3, p);
		// O mais longe dele: ao pé da cama, do outro lado de onde ele está.
		lugares.sort(Comparator.comparingDouble((BlockPos b) -> -b.distToCenterSqr(p.position())).thenComparingLong(BlockPos::asLong));
		if (lugares.isEmpty()) {
			Depuracao.log(p, seg, "FORA pe_da_cama sem_lugar cama=" + cama.toShortString());
			return false;
		}
		BlockPos chao = lugares.get(0);
		PedidoManifestacao pedido = (forcado ? PedidoManifestacao.deComando(null) : PedidoManifestacao.doDiretor(null))
				.comNota("FORA_PE_DA_CAMA");
		Diretor.criar(level, p, e, chao, HospedeEntity.Modo.OCUPADO, DURACAO_PE, 1.0, 1.0, pedido);
		HospedeEntity h = e.criatura;
		if (h == null) {
			return false;
		}
		h.definirOcupado(Vec3.atBottomCenterOf(cama), false, true, () -> {
			if (!p.isRemoved()) {
				Depuracao.log(p, level.getGameTime() / 20, "FORA pe_da_cama visto");
				if (!forcado) {
					Atencao.gastar(p, Diretor.estado(p), "fora:pe_da_cama", Atencao.custo(INTENSIDADE), level.getGameTime() / 20);
				}
			}
		});
		Depuracao.log(p, seg, String.format(Locale.ROOT, "FORA pe_da_cama pos=%s dist=%.1f forcado=%s",
				chao.toShortString(), Math.sqrt(chao.distToCenterSqr(p.position())), forcado ? "sim" : "nao"));
		return true;
	}

	// --- Para os testes de servidor ---

	public static void deitouParaTeste(ServerPlayer p, BlockPos cama, int dia) {
		aoDeitar(p, cama, dia);
	}

	public static Degrau degrauParaTeste(ServerPlayer p) {
		return Diretor.estado(p).foraDegrau;
	}

	public static Vec3 ondeAcordaParaTeste(ServerPlayer p, BlockPos cama, Vec3 normal) {
		return ondeAcorda(p, cama, normal);
	}

	public static boolean segurarANoiteParaTeste(ServerPlayer p) {
		return segurarANoite(p);
	}

	public static boolean peDaCamaParaTeste(ServerPlayer p, BlockPos cama) {
		return peDaCama(p.level(), p, cama, true);
	}

	public static void forcarDegrauParaTeste(ServerPlayer p, Degrau d, BlockPos cama) {
		EstadoJogador e = Diretor.estado(p);
		e.foraDegrau = d;
		e.foraCama = cama.immutable();
	}

	public static void esquecerParaTeste(ServerPlayer p) {
		EstadoJogador e = Diretor.estado(p);
		e.foraDegrau = Degrau.NADA;
		e.foraCama = null;
		e.foraNoiteDia = -1;
		Memoria m = Memoria.de(p);
		m.set(NOITES, 0);
		m.set(ULTIMO_DIA, 0);
		m.set(PE_DA_CAMA_VEZES, 0);
		m.salvar();
	}
}
