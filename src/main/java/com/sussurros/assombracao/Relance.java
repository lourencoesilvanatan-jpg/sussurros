package com.sussurros.assombracao;

import java.util.Locale;
import java.util.UUID;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import com.sussurros.rede.PacoteEfeito;
import com.sussurros.rede.PacoteRelance;
import com.sussurros.rede.Rede;
import com.sussurros.registro.ModSons;

/**
 * O relance colado (0.9.0-alpha41): o susto raro e montado. Ideia do dono em 15/12/2026 ("susto muito de vez em
 * quando pode ser interessante, claro, bem construído"; "ele também pode aparecer nas costas do jogador por um
 * brevíssimo momento"). Ver pesquisa/2026-12-15-sessao-e-ideias.md, 3.2.
 *
 * Três tempos:
 *   1. Preparação (uns 25 s): o silêncio real e sons que ele já conhece (pano, estalo, respiração) na cabeça dele,
 *      sem lugar, cada vez mais perto.
 *   2. Entrega: o cliente fica armado por vinte segundos. Se ele vira a câmera depressa, a criatura está ali, a dois
 *      ou três blocos, no lado para onde ele virou, por meio segundo, e some de uma vez (sem dissolver). Se ele não
 *      vira, nada: a espera foi o susto.
 *   3. Respiro: silêncio, e o Diretor quieto por uns minutos.
 *
 * A figura só existe no cliente dele (client/RelanceCliente): do lado do servidor ela chegaria tarde, porque a
 * rotação do jogador chega com atraso. Por isso nada aqui põe corpo no mundo, e ninguém mais a vê.
 *
 * Regras de forma: da fase 3 em diante; no máximo uma por noite do jogo, e com pelo menos duas noites entre uma e
 * outra; a primeira é certa (na primeira noite em que cabe); só no escuro, nunca em casa antes da primeira ida ao
 * outro lado, nunca com outro jogador a dezesseis blocos (ele não veria e estranharia o colega), nunca com a criatura
 * presente, numa cena, na ameaça, no encalço, no Véu ou na zona da vela. Passa pelo saldo do Diretor (Atencao).
 * A decisão da noite é um número tirado do UUID e do dia, sem mexer em nenhum sorteio.
 */
public final class Relance {
	static final String NOITE = "relance_noite";       // dia + 1 da noite já decidida
	static final String PENDENTE = "relance_pendente"; // 1: esta noite tem relance esperando a hora
	static final String ULTIMA = "relance_ultima";     // dia + 1 da última que armou
	static final String VEZES = "relance_vezes";       // quantas armaram (fora as de comando)
	static final String MOSTRADOS = "relance_mostrados"; // quantas o cliente mostrou

	static final int INTENSIDADE = 30;
	/** Por quanto tempo o cliente fica armado, em ticks. */
	public static final int JANELA = 20 * 20;
	/** A preparação: quando cada som toca (ticks desde o começo) e com que volume. */
	static final int[] PREPARO_TICKS = {80, 200, 320, 440};
	static final float[] PREPARO_VOLUME = {0.2F, 0.3F, 0.42F, 0.55F};
	static final int PREPARO_FIM = 520;

	// --- O giro (no cliente; aqui só as contas, para o JUnit) ---
	/** Quantos graus, somados nos últimos três ticks, contam como virar depressa. */
	public static final float GIRO_RAPIDO = 75.0F;
	/** Quanto à frente de onde a câmera está agora a figura aparece, no sentido do giro. */
	public static final float ADIANTE = 35.0F;
	public static final double[] DISTANCIAS = {2.5, 3.0, 2.0};
	/** Quantos ticks a figura fica. */
	public static final int TICKS_NA_TELA = 9;

	private static int contador;

	private Relance() {
	}

	// ===== As contas, sem mundo (RelanceTest) =====

	/** Esta noite tem relance? A primeira vez é certa; depois, duas noites de espera e 40%. */
	public static boolean vez(int fase, int vezes, int noitesDesde, float sorteio) {
		if (fase < 3) {
			return false;
		}
		if (vezes <= 0) {
			return true;
		}
		if (noitesDesde < 2) {
			return false;
		}
		return sorteio < 0.4F;
	}

	/** O "sorteio" da noite: tirado do jogador e do dia, sem gerador nenhum. */
	public static float sorteioDaNoite(UUID id, int dia) {
		long h = id.getMostSignificantBits() * 31 + id.getLeastSignificantBits() + dia * 0x9E3779B97F4A7C15L;
		h ^= h >>> 33;
		h *= 0xff51afd7ed558ccdL;
		h ^= h >>> 33;
		return (h >>> 40) / (float) (1L << 24);
	}

	/** Os giros dos últimos ticks (graus, com sinal) são um giro rápido para um lado só? */
	public static boolean giroRapido(float[] giros) {
		float soma = 0;
		int positivos = 0;
		int negativos = 0;
		for (float g : giros) {
			soma += g;
			if (g > 2) {
				positivos++;
			} else if (g < -2) {
				negativos++;
			}
		}
		return Math.abs(soma) >= GIRO_RAPIDO && (positivos == 0 || negativos == 0);
	}

	/** Para onde a figura vai (um ângulo de câmera): à frente do giro. */
	public static float anguloDaFigura(float yawAgora, float[] giros) {
		float soma = 0;
		for (float g : giros) {
			soma += g;
		}
		return Mth.wrapDegrees(yawAgora + Math.signum(soma) * ADIANTE);
	}

	// ===== No mundo =====

	/**
	 * Uma vez por segundo, dentro do tick do Diretor, com a Memoria dele. Guarda o que o cliente contou, decide a
	 * noite e, com tudo certo, começa a preparação.
	 */
	static void segundo(ServerLevel level, ServerPlayer p, Memoria m, EstadoJogador e, int fase, boolean noite,
			boolean escuro, boolean calma, long seg, long tick) {
		resposta(level, p, m, e, seg, tick);
		if (e.relance != EstadoJogador.Relance.NENHUM || !Rede.temCliente(p) || level.dimension() != Level.OVERWORLD) {
			return;
		}
		int dia = (int) (level.getDefaultClockTime() / 24000L);
		if (!noite) {
			return;
		}
		if (m.get(NOITE) != dia + 1 && fase >= 3) {
			// A noite começou (para ele): decide uma vez.
			int ultima = m.get(ULTIMA);
			int noitesDesde = ultima == 0 ? Integer.MAX_VALUE / 2 : dia - (ultima - 1);
			boolean sim = vez(fase, m.get(VEZES), noitesDesde, sorteioDaNoite(p.getUUID(), dia));
			m.set(NOITE, dia + 1);
			m.set(PENDENTE, sim ? 1 : 0);
			Depuracao.log(p, seg, "RELANCE noite dia=" + dia + " vez=" + (sim ? "sim" : "nao"));
		}
		if (m.get(PENDENTE) != 1 || !podeAgora(level, p, m, e, escuro, calma, seg, tick)) {
			return;
		}
		m.set(PENDENTE, 0);
		m.set(ULTIMA, dia + 1);
		m.add(VEZES, 1);
		comecar(level, p, e, seg, tick, false);
	}

	private static boolean podeAgora(ServerLevel level, ServerPlayer p, Memoria m, EstadoJogador e, boolean escuro,
			boolean calma, long seg, long tick) {
		boolean criatura = e.criatura != null && !e.criatura.isRemoved();
		boolean casaProibida = e.contexto == ContextoMundo.Tipo.CASA && m.get(Avesso.VISITAS) < 1;
		boolean colega = !level.getPlayers(o -> o != p && !o.isSpectator() && o.distanceToSqr(p) < 16 * 16).isEmpty();
		return escuro && !calma && !criatura && !casaProibida && !colega && !e.forcando
				&& e.estado != EstadoDiretor.AMEACANDO && e.cena == EstadoJogador.Cena.NENHUMA
				&& e.cenaCasa == EstadoJogador.CenaCasa.NENHUMA && e.cenaTunel == EstadoJogador.CenaTunel.NENHUMA
				&& e.encalco == null && e.ocupadoTipo == null && tick >= e.veuAte && !Diretor.bloqueado(p, e, tick)
				&& Atencao.podeGastar(e, Atencao.custo(INTENSIDADE), seg);
	}

	/** A preparação. Os sons são só dele, na cabeça; no fim, o cliente é armado. */
	private static void comecar(ServerLevel level, ServerPlayer p, EstadoJogador e, long seg, long tick, boolean forcado) {
		String id = "R" + String.format(Locale.ROOT, "%03d", ++contador);
		e.relance = EstadoJogador.Relance.PREPARO;
		e.relanceId = id;
		e.relanceForcado = forcado;
		e.relanceAte = tick + PREPARO_FIM + JANELA + 60;
		e.relanceResposta = 0;
		if (!forcado) {
			Atencao.gastar(p, e, "relance", Atencao.custo(INTENSIDADE), seg);
		}
		Diretor.emudecer(level, p, 30, "RELANCE");
		Depuracao.log(p, seg, "RELANCE id=" + id + " preparo contexto=" + e.contexto + " forcado=" + (forcado ? "sim" : "nao"));
		ModSons.Som[] sons = {ModSons.Som.PANO, ModSons.Som.ESTALO, ModSons.Som.PANO, ModSons.Som.RESPIRACAO};
		for (int i = 0; i < PREPARO_TICKS.length; i++) {
			ModSons.Som som = sons[i];
			float volume = PREPARO_VOLUME[i];
			Diretor.agendar(level, PREPARO_TICKS[i], () -> {
				if (!p.isRemoved() && id.equals(e.relanceId) && e.relance == EstadoJogador.Relance.PREPARO) {
					ModSons.tocarNaCabeca(p, som, volume, 0.9F + p.getRandom().nextFloat() * 0.1F);
				}
			});
		}
		Diretor.agendar(level, PREPARO_FIM, () -> {
			if (p.isRemoved() || !id.equals(e.relanceId) || e.relance != EstadoJogador.Relance.PREPARO) {
				return;
			}
			e.relance = EstadoJogador.Relance.ARMADO;
			Rede.efeito(p, PacoteEfeito.Tipo.RELANCE, JANELA, 1.0F);
			Depuracao.log(p, level.getGameTime() / 20, "RELANCE id=" + id + " armado janela=" + JANELA / 20 + "s");
		});
	}

	/** O que o cliente contou (pela rede, já na linha do servidor). Só guarda: quem decide é o segundo. */
	public static void relatar(ServerPlayer p, int resultado) {
		EstadoJogador e = Diretor.estado(p);
		if (e.relance == EstadoJogador.Relance.ARMADO && (resultado == PacoteRelance.MOSTRADO || resultado == PacoteRelance.EXPIROU)) {
			e.relanceResposta = resultado;
		}
	}

	private static void resposta(ServerLevel level, ServerPlayer p, Memoria m, EstadoJogador e, long seg, long tick) {
		if (e.relance == EstadoJogador.Relance.NENHUM) {
			return;
		}
		boolean venceu = tick > e.relanceAte;
		if (e.relanceResposta == 0 && !venceu) {
			return;
		}
		String fim = e.relanceResposta == PacoteRelance.MOSTRADO ? "MOSTRADO"
				: e.relanceResposta == PacoteRelance.EXPIROU ? "NAO_VIROU" : "SEM_RESPOSTA";
		if (e.relanceResposta == PacoteRelance.MOSTRADO) {
			// Respiro: silêncio e o Diretor quieto por uns minutos.
			Diretor.emudecer(level, p, 20, "RELANCE_DEPOIS");
			e.proximoEvento = Math.max(e.proximoEvento, seg + 180);
			if (!e.relanceForcado) {
				m.add(MOSTRADOS, 1);
				Familias.registrar(p, e, Familias.Familia.CORPO, "RELANCE", seg);
			}
		}
		Depuracao.log(p, seg, "RELANCE id=" + e.relanceId + " resumo fim=" + fim + " forcado=" + (e.relanceForcado ? "sim" : "nao"));
		e.relanceUltimoFim = fim;
		e.relance = EstadoJogador.Relance.NENHUM;
		e.relanceResposta = 0;
	}

	// ===== Para os testes de servidor (o jogador de mentira não tem cliente) =====

	/** Começa a preparação agora, como se fosse a noite dele (conta para a memória). */
	public static boolean comecarParaTeste(ServerPlayer p) {
		EstadoJogador e = Diretor.estado(p);
		if (e.relance != EstadoJogador.Relance.NENHUM) {
			return false;
		}
		ServerLevel level = (ServerLevel) p.level();
		Memoria m = Memoria.de(p);
		m.add(VEZES, 1);
		m.salvar();
		comecar(level, p, e, level.getGameTime() / 20, level.getGameTime(), false);
		return true;
	}

	/** Pula a preparação e arma o cliente agora (para o teste de cliente). Conta como de comando. */
	public static void armarParaTeste(ServerPlayer p) {
		EstadoJogador e = Diretor.estado(p);
		long tick = p.level().getGameTime();
		e.relance = EstadoJogador.Relance.ARMADO;
		e.relanceId = "R" + String.format(Locale.ROOT, "%03d", ++contador);
		e.relanceForcado = true;
		e.relanceAte = tick + JANELA + 60;
		e.relanceResposta = 0;
		Rede.efeito(p, PacoteEfeito.Tipo.RELANCE, JANELA, 1.0F);
		Depuracao.log(p, tick / 20, "RELANCE id=" + e.relanceId + " armado janela=" + JANELA / 20 + "s forcado=sim");
	}

	/** O que o cliente contaria (o jogador de mentira não tem cliente). */
	public static void relatarParaTeste(ServerPlayer p, int resultado) {
		relatar(p, resultado);
	}

	public static String etapaParaTeste(ServerPlayer p) {
		return Diretor.estado(p).relance.name();
	}

	public static String ultimoFimParaTeste(ServerPlayer p) {
		String f = Diretor.estado(p).relanceUltimoFim;
		return f == null ? "-" : f;
	}

	public static int mostradosParaTeste(ServerPlayer p) {
		return Memoria.de(p).get(MOSTRADOS);
	}

	/** A noite decidida para este jogador, como o segundo decidiria (sem o escuro e o resto). */
	public static boolean decidirNoiteParaTeste(ServerPlayer p, int fase, int dia) {
		Memoria m = Memoria.de(p);
		int ultima = m.get(ULTIMA);
		int noitesDesde = ultima == 0 ? Integer.MAX_VALUE / 2 : dia - (ultima - 1);
		return vez(fase, m.get(VEZES), noitesDesde, sorteioDaNoite(p.getUUID(), dia));
	}
}
