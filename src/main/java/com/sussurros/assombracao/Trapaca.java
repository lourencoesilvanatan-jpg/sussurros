package com.sussurros.assombracao;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

import org.jspecify.annotations.Nullable;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.sussurros.Sussurros;
import com.sussurros.assombracao.manifestacao.PedidoManifestacao;
import com.sussurros.entidade.HospedeEntity;

/**
 * A trapaça que ele nota, e que escala (0.9.0-alpha49, a ideia do dono de 20/12, proposta 4.5 de
 * `pesquisa/2026-12-20-cama-bichos-trapaca-e-o-outro-lado.md`). O dono escolheu: conta, começa por "nada acontece", e
 * um arquivo desliga ({@code config/sussurros-trapaca.properties}, {@code ligada=false}).
 *
 * O que conta, medido pelos efeitos (sem mixin, sem ler comando): virar criativo ou espectador depois de ter sido visto
 * em sobrevivência; a hora do mundo saltar mais de mil ticks num segundo sem ninguém dormindo; mudar mais de cem blocos
 * num segundo na mesma dimensão, sendo a mesma entidade e não estando em criativo. Notas a menos de cinco minutos da
 * anterior não sobem a escada (só vão para o log). O {@code /sussurros} não muda modo, hora nem lugar por si.
 *
 * A escada (a conta {@code trapaca} na Memoria, que só sobe):
 * 1. nada acontece; só a linha {@code TRAPACA}.
 * 2. ele estava lá: de volta à sobrevivência, depois de meio minuto, a criatura de pé no lugar onde ele trapaceou,
 *    virada para ele, fora da tela, a 12-48 blocos (modo OCUPADO: vista, dissolve).
 * 3. a noite pulada volta: se ele pulou a noite, na noite seguinte o descanso da ameaça acaba.
 * 4. no criativo ele fica: voando em criativo, depois de vinte segundos, a criatura parada longe, virada para ele, mais
 *    perto a cada vez. Nunca caça.
 * 5. uma frase, uma vez só, na volta à sobrevivência depois do degrau 4.
 *
 * Fora do jogo do dono (os testes, a sessão sintética) o observador fica desligado: o teste de cliente usa {@code /time}
 * e o servidor de teste move jogadores de mentira de um lado para outro. Os testes chamam as partes direto.
 */
public final class Trapaca {
	private Trapaca() {
	}

	static final String CONTA = "trapaca";
	static final String FRASE = "trapaca_frase";
	static final String ARQUIVO = "sussurros-trapaca.properties";
	static final int ENTRE_NOTAS = 300;           // segundos
	static final int SALTO_DE_HORA = 1000;        // ticks
	static final double SALTO_DE_LUGAR = 100.0;   // blocos num segundo
	static final int ESPERA_LUGAR = 30;           // segundos de volta à sobrevivência antes do degrau 2
	static final int VALIDADE_LUGAR = 600;
	static final int ESPERA_CRIATIVO = 20;
	private static final int DURACAO = 20 * 30;
	private static final int INTENSIDADE = 18;

	private static @Nullable Boolean ligada;

	// ------------------------------------------------------------------ contas puras (JUnit)

	/** Ligada, a menos que o arquivo diga claramente que não. */
	static boolean ligada(@Nullable Properties p) {
		if (p == null) {
			return true;
		}
		String v = p.getProperty("ligada");
		if (v == null) {
			return true;
		}
		return switch (v.trim().toLowerCase(Locale.ROOT)) {
			case "false", "nao", "não", "off", "0", "desligada" -> false;
			default -> true;
		};
	}

	/** A hora saltou? Um segundo normal anda 20 ticks; dormir também salta, e não conta. */
	static boolean pulouAHora(long antes, long agora, boolean alguemDormia) {
		return !alguemDormia && Math.abs((agora - antes) - 20) > SALTO_DE_HORA;
	}

	static boolean teleporte(double distancia, boolean mesmaDimensao, boolean mesmaEntidade, boolean trapaceiro) {
		return mesmaDimensao && mesmaEntidade && !trapaceiro && distancia > SALTO_DE_LUGAR;
	}

	/** Esta nota sobe a escada? Não a menos de cinco minutos da anterior. */
	static boolean sobe(long agora, long ultima) {
		return ultima < 0 || agora - ultima >= ENTRE_NOTAS;
	}

	/** De quantos blocos ele aparece no criativo: 56 na primeira vez do degrau 4, quatro a menos a cada nota, nunca menos de 24. */
	static int distanciaNoCriativo(int conta) {
		return Math.max(24, 56 - 4 * Math.max(0, conta - 4));
	}

	// ------------------------------------------------------------------ o arquivo

	static boolean ativa() {
		if (FabricLoader.getInstance().isModLoaded("sussurros-testes")) {
			return false;
		}
		if (ligada == null) {
			ligada = lerArquivo();
		}
		return ligada;
	}

	private static boolean lerArquivo() {
		Path arquivo = FabricLoader.getInstance().getConfigDir().resolve(ARQUIVO);
		if (!Files.exists(arquivo)) {
			try {
				Files.createDirectories(arquivo.getParent());
				try (Writer w = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
					w.write("# Sussurros: mudar de modo de jogo, pular a hora ou se teletransportar conta para o mod.\n");
					w.write("# Para que nao conte (por exemplo, enquanto testa alguma coisa), troque para ligada=false.\n");
					w.write("ligada=true\n");
				}
			} catch (IOException ex) {
				Sussurros.LOGGER.warn("Não deu para criar {}", arquivo, ex);
			}
			return true;
		}
		try (Reader r = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
			Properties p = new Properties();
			p.load(r);
			return ligada(p);
		} catch (IOException ex) {
			Sussurros.LOGGER.warn("Não deu para ler {}", arquivo, ex);
			return true;
		}
	}

	// ------------------------------------------------------------------ o observador (fora do tick do Diretor)

	/** Uma vez por segundo, para todos os jogadores (inclusive espectadores). Não escreve na Memoria. */
	static void observar(ServerLevel mundo) {
		if (!ativa()) {
			return;
		}
		long seg = mundo.getGameTime() / 20;
		long hora = mundo.getDefaultClockTime();
		boolean alguemDorme = false;
		for (ServerPlayer o : mundo.getServer().getPlayerList().getPlayers()) {
			alguemDorme |= o.isSleeping();
		}
		for (ServerPlayer p : mundo.getServer().getPlayerList().getPlayers()) {
			observar(mundo, p, Diretor.estado(p), seg, hora, alguemDorme);
		}
		antesDormia = alguemDorme;
		horaAntes = hora;
	}

	private static long horaAntes = -1;
	private static boolean antesDormia;

	private static void observar(ServerLevel mundo, ServerPlayer p, EstadoJogador e, long seg, long hora, boolean dorme) {
		int modo = p.isCreative() || p.isSpectator() ? 1 : 0;
		Vec3 pos = p.position();
		boolean mesmaDim = e.trapacaDim != null && e.trapacaDim == p.level().dimension();
		boolean mesmaEnt = e.trapacaEntidade == p.getId();

		if (e.trapacaModo == 0 && modo == 1) {
			notar(p, e, seg, "MODO", p.blockPosition());
			e.trapacaCriativoDesde = seg;
			e.trapacaCriativoFeito = false;
		} else if (e.trapacaModo == 1 && modo == 0) {
			e.trapacaCriativoDesde = -1;
			if (e.trapacaLugar != null) {
				e.trapacaLugarDesde = seg;
			}
			if (e.trapacaCriativoFeito && Memoria.de(p).get(FRASE) == 0) {
				e.trapacaFraseDevida = true;
			}
		}
		if (horaAntes >= 0 && p.level().dimension() == Level.OVERWORLD && pulouAHora(horaAntes, hora, dorme || antesDormia)) {
			boolean eraNoite = noite(horaAntes);
			notar(p, e, seg, eraNoite && !noite(hora) ? "HORA_NOITE" : "HORA", p.blockPosition());
			if (eraNoite && !noite(hora)) {
				e.trapacaNoite = true;
			}
			if (modo == 0 && e.trapacaLugar != null) {
				e.trapacaLugarDesde = seg;
			}
		}
		if (e.trapacaPos != null && teleporte(e.trapacaPos.distanceTo(pos), mesmaDim, mesmaEnt, modo == 1 || e.trapacaModo == 1)) {
			notar(p, e, seg, "LUGAR", BlockPos.containing(e.trapacaPos));
			if (e.trapacaLugar != null) {
				e.trapacaLugarDesde = seg;
			}
		}
		e.trapacaModo = modo;
		e.trapacaPos = pos;
		e.trapacaDim = p.level().dimension();
		e.trapacaEntidade = p.getId();

		if (modo == 1) {
			noCriativo(mundo, p, e, seg);
		}
	}

	private static boolean noite(long hora) {
		long t = Math.floorMod(hora, 24000L);
		return t >= 13000 && t < 23000;
	}

	private static void notar(ServerPlayer p, EstadoJogador e, long seg, String tipo, BlockPos onde) {
		boolean sobe = sobe(seg, e.trapacaUltimaNota);
		int conta = Memoria.de(p).get(CONTA) + e.trapacaPendentes + (sobe ? 1 : 0);
		if (sobe) {
			e.trapacaPendentes++;
			e.trapacaUltimaNota = seg;
			if (conta >= 2) {
				e.trapacaLugar = onde.immutable();
				e.trapacaLugarDesde = seg;
			}
		}
		e.trapacaTipo = tipo;
		Depuracao.log(p, seg, String.format(Locale.ROOT, "TRAPACA nota=%s conta=%d sobe=%s onde=%s",
				tipo, conta, sobe ? "sim" : "nao", onde.toShortString()));
	}

	// ------------------------------------------------------------------ no tick do Diretor (sobrevivência)

	/** De dentro do segundo do Diretor, com a Memoria do tick: grava as notas e faz os degraus 2, 3 e 5. */
	static void segundo(ServerLevel level, ServerPlayer p, Memoria m, EstadoJogador e, long seg) {
		if (e.trapacaPendentes > 0) {
			m.add(CONTA, e.trapacaPendentes);
			e.trapacaPendentes = 0;
		}
		if (!ativa() || p.isCreative() || p.isSpectator()) {
			return;
		}
		int conta = m.get(CONTA);
		if (e.trapacaFraseDevida) {
			e.trapacaFraseDevida = false;
			if (conta >= 5 && m.get(FRASE) == 0) {
				m.set(FRASE, 1);
				Diretor.agendar(level, 40, () -> {
					if (!p.isRemoved()) {
						p.sendOverlayMessage(Component.translatable("message.sussurros.trapaca.voltou").withStyle(s -> s.withColor(0x8A8A8A).withItalic(true)));
					}
				});
				Depuracao.log(p, seg, "TRAPACA frase");
			}
		}
		if (e.trapacaNoite && conta >= 3 && Diretor.ehNoite(level)) {
			e.trapacaNoite = false;
			if (e.ameacaLiberadaEm > seg) {
				long faltavam = e.ameacaLiberadaEm - seg;
				e.ameacaLiberadaEm = seg;
				m.set(Memoria.AMEACA_LIBERADA_EM, (int) Math.min(Integer.MAX_VALUE, seg));
				Depuracao.log(p, seg, "TRAPACA noite_volta faltavam=" + faltavam + "s");
			} else {
				Depuracao.log(p, seg, "TRAPACA noite_volta ja_liberada");
			}
		}
		if (e.trapacaLugar != null && e.trapacaLugarDesde >= 0) {
			if (seg - e.trapacaLugarDesde > VALIDADE_LUGAR) {
				Depuracao.log(p, seg, "TRAPACA lugar expirou");
				e.trapacaLugar = null;
			} else if (seg - e.trapacaLugarDesde >= ESPERA_LUGAR && conta >= 2 && PrimeiroContato.liberado(m)
					&& p.level() == level && estavaLa(level, p, e, seg)) {
				e.trapacaLugar = null;
			}
		}
	}

	/** Degrau 2: ela de pé onde ele trapaceou. Devolve se terminou (pôs, ou não há como). */
	private static boolean estavaLa(ServerLevel level, ServerPlayer p, EstadoJogador e, long seg) {
		if (e.criatura != null && !e.criatura.isRemoved() || e.avessoAte != 0) {
			return false;
		}
		BlockPos chao = chaoPerto(level, e.trapacaLugar);
		if (chao == null) {
			Depuracao.log(p, seg, "TRAPACA estava_la sem_lugar");
			return true;
		}
		double d = Math.sqrt(chao.distToCenterSqr(p.position()));
		if (d < 12 || d > 48 || Diretor.naTela(p, chao)) {
			return false;
		}
		aparecer(level, p, e, chao, "TRAPACA_ESTAVA_LA", seg, false);
		Depuracao.log(p, seg, String.format(Locale.ROOT, "TRAPACA estava_la pos=%s dist=%.1f", chao.toShortString(), d));
		return true;
	}

	/** Degrau 4: voando no criativo, ela parada longe, virada para ele. Uma vez por ida ao criativo. */
	private static void noCriativo(ServerLevel mundo, ServerPlayer p, EstadoJogador e, long seg) {
		if (e.trapacaCriativoFeito || e.trapacaCriativoDesde < 0 || seg - e.trapacaCriativoDesde < ESPERA_CRIATIVO
				|| p.level() != mundo || !(p.getAbilities().flying || p.isSpectator())) {
			return;
		}
		int conta = Memoria.de(p).get(CONTA) + e.trapacaPendentes;
		if (conta < 4 || e.criatura != null && !e.criatura.isRemoved() || e.avessoAte != 0) {
			return;
		}
		int dist = distanciaNoCriativo(conta);
		Vec3 olhar = p.getLookAngle().multiply(1, 0, 1);
		if (olhar.lengthSqr() < 1.0E-4) {
			olhar = new Vec3(0, 0, 1);
		}
		olhar = olhar.normalize();
		// Atrás dele, um pouco para o lado: ele acha quando vira.
		Vec3 alvo = p.position().subtract(olhar.yRot(0.5F).scale(dist));
		BlockPos chao = chaoPerto(mundo, BlockPos.containing(alvo.x, mundo.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(int) Math.floor(alvo.x), (int) Math.floor(alvo.z)), alvo.z));
		e.trapacaCriativoFeito = true;
		if (chao == null || Diretor.naTela(p, chao)) {
			Depuracao.log(p, seg, "TRAPACA criativo sem_lugar");
			return;
		}
		aparecer(mundo, p, e, chao, "TRAPACA_CRIATIVO", seg, false);
		Depuracao.log(p, seg, String.format(Locale.ROOT, "TRAPACA criativo pos=%s dist=%d", chao.toShortString(), dist));
	}

	private static void aparecer(ServerLevel level, ServerPlayer p, EstadoJogador e, BlockPos chao, String nota, long seg, boolean forcado) {
		PedidoManifestacao pedido = (forcado ? PedidoManifestacao.deComando(null) : PedidoManifestacao.doDiretor(null)).comNota(nota);
		Diretor.criar(level, p, e, chao, HospedeEntity.Modo.OCUPADO, DURACAO, 1.0, 1.0, pedido);
		HospedeEntity h = e.criatura;
		if (h == null) {
			return;
		}
		h.definirOcupado(p.position(), false, true, () -> {
			if (!p.isRemoved()) {
				Depuracao.log(p, level.getGameTime() / 20, "TRAPACA visto nota=" + nota);
				if (!forcado) {
					Atencao.gastar(p, Diretor.estado(p), "trapaca", Atencao.custo(INTENSIDADE), level.getGameTime() / 20);
				}
			}
		});
	}

	/** Um chão perto de um ponto (até três blocos para os lados e cinco para cima ou para baixo), ou null. */
	@Nullable
	static BlockPos chaoPerto(ServerLevel level, @Nullable BlockPos ponto) {
		if (ponto == null) {
			return null;
		}
		for (int r = 0; r <= 3; r++) {
			for (int dy = 0; dy <= 10; dy++) {
				int y = ponto.getY() + (dy % 2 == 0 ? dy / 2 : -(dy + 1) / 2);
				for (int dx = -r; dx <= r; dx++) {
					for (int dz = -r; dz <= r; dz++) {
						if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
							continue;
						}
						BlockPos b = new BlockPos(ponto.getX() + dx, y, ponto.getZ() + dz);
						if (level.isLoaded(b) && Diretor.livre(level, b) && Diretor.livre(level, b.above())
								&& level.getBlockState(b.below()).isFaceSturdy(level, b.below(), net.minecraft.core.Direction.UP)
								&& level.getFluidState(b).isEmpty()) {
							return b;
						}
					}
				}
			}
		}
		return null;
	}

	// ------------------------------------------------------------------ para os testes

	public static void notarParaTeste(ServerPlayer p, String tipo) {
		EstadoJogador e = Diretor.estado(p);
		notar(p, e, p.level().getGameTime() / 20, tipo, p.blockPosition());
	}

	public static int contaParaTeste(ServerPlayer p) {
		return Memoria.de(p).get(CONTA) + Diretor.estado(p).trapacaPendentes;
	}

	public static boolean estavaLaParaTeste(ServerPlayer p, BlockPos lugar) {
		EstadoJogador e = Diretor.estado(p);
		e.trapacaLugar = lugar.immutable();
		BlockPos chao = chaoPerto(p.level(), lugar);
		if (chao == null) {
			return false;
		}
		aparecer(p.level(), p, e, chao, "TRAPACA_ESTAVA_LA", p.level().getGameTime() / 20, true);
		return e.criatura != null && !e.criatura.isRemoved();
	}

	public static void esquecerParaTeste(ServerPlayer p) {
		EstadoJogador e = Diretor.estado(p);
		e.trapacaUltimaNota = -1;
		e.trapacaPendentes = 0;
		e.trapacaLugar = null;
		e.trapacaNoite = false;
		Memoria m = Memoria.de(p);
		m.set(CONTA, 0);
		m.set(FRASE, 0);
		m.salvar();
	}
}
