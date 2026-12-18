package com.sussurros.assombracao;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * O reflexo (0.9.0-alpha42): só medida, não muda nada no jogo.
 *
 * Depois de cada saída que o mod empurra para o jogador (tudo o que passa por {@link Familias#registrar}), olha os
 * três segundos seguintes: ele virou a câmera mais de 45 graus, parou de andar ou mudou de rumo? E faz a mesma conta
 * em momentos escolhidos sem sinal nenhum (o controle), porque minerar e andar também viram a câmera. O sinal está
 * vivo se a reação depois dele for bem maior que a do controle; o analisador compara os dois, e o começo com o fim
 * da sessão, e uma abertura do mundo com a outra (ver `pesquisa/2026-12-15-o-medo-que-dura.md`, seção 4).
 *
 * Regras de forma: não consome nenhum número aleatório (o controle sai de um hash do UUID e do segundo, como o
 * {@code Relance.sorteioDaNoite}), não escreve na Memoria, não fala com o jogador, e nada do que ele mede muda decisão
 * nenhuma. É log puro. A antiga linha {@code REACAO} do Diretor é outra coisa: ela mede só os eventos do Diretor,
 * alimenta o aprendizado e não tem controle.
 */
public final class Reflexo {

	/** Quanto tempo depois do sinal se olha (60 ticks = 3 s). */
	static final int JANELA = 60;
	/** Giro que conta como reação (graus entre para onde ele olhava e para onde passou a olhar). */
	static final double GIRO = 45.0;
	/** "Olhou e voltou": girou pelo menos isto e terminou a menos de {@link #VOLTOU_PERTO} de onde estava. */
	static final double VOLTOU_GIRO = 30.0;
	static final double VOLTOU_PERTO = 20.0;
	/** Andando: pelo menos isto (blocos por segundo, no plano) antes do sinal. */
	static final double ANDANDO = 2.0;
	/** Parou: caiu a isto ou menos. */
	static final double PAROU = 0.5;
	/** Mudou de rumo: a direção do passo virou pelo menos isto, andando a {@link #RUMO_MINIMO} ou mais. */
	static final double DESVIO = 60.0;
	static final double RUMO_MINIMO = 1.0;
	/** O controle só começa com este silêncio de sinais (segundos), e com chance de um em {@link #CONTROLE_UM_EM} por segundo. */
	static final long CONTROLE_SILENCIO = 15;
	static final int CONTROLE_UM_EM = 90;
	/** Acima disto (blocos por segundo) não é passo, é mudança de lugar: a velocidade conta como zero. */
	static final double TELETRANSPORTE = 15.0;
	/** Quantos ticks de posição ficam guardados para medir a velocidade (10 ticks = meio segundo). */
	private static final int PASSO = 10;

	private Reflexo() {
	}

	private static final class Janela {
		final boolean controle;
		final String de;
		final String familia;
		final long tick0;
		final Vec3 olhar0;
		final double vx0;
		final double vz0;
		double maiorGiro;
		long tickGiro = -1;
		double menorVelocidade = Double.MAX_VALUE;
		double maiorDesvio;
		boolean menu;

		Janela(boolean controle, String de, String familia, long tick0, Vec3 olhar0, double vx0, double vz0) {
			this.controle = controle;
			this.de = de;
			this.familia = familia;
			this.tick0 = tick0;
			this.olhar0 = olhar0;
			this.vx0 = vx0;
			this.vz0 = vz0;
		}
	}

	private static final class Estado {
		final double[] xs = new double[PASSO + 1];
		final double[] zs = new double[PASSO + 1];
		int guardados;
		int cabeca;
		long ultimoSinal = Long.MIN_VALUE / 2;
		Janela aberta;

		void guardar(Vec3 pos) {
			cabeca = (cabeca + 1) % xs.length;
			xs[cabeca] = pos.x;
			zs[cabeca] = pos.z;
			guardados = Math.min(guardados + 1, xs.length);
		}

		/** Velocidade no plano, em blocos por segundo, no último meio segundo ({0, 0} sem dados bastantes). */
		double[] velocidade() {
			if (guardados < xs.length) {
				return new double[] { 0, 0 };
			}
			int antiga = (cabeca + 1) % xs.length;
			double fator = 20.0 / PASSO;
			double vx = (xs[cabeca] - xs[antiga]) * fator;
			double vz = (zs[cabeca] - zs[antiga]) * fator;
			// Mais rápido que isto não é andar: é o jogo (ou o mod, na captura e na volta do outro lado) mudando
			// ele de lugar. Sem esta conta, todo teletransporte virava "andava e parou".
			if (Math.hypot(vx, vz) > TELETRANSPORTE) {
				return new double[] { 0, 0 };
			}
			return new double[] { vx, vz };
		}
	}

	private static final Map<UUID, Estado> ESTADOS = new HashMap<>();
	/** A última linha de cada jogador, para os testes (só texto: ninguém decide nada por ela). */
	private static final Map<UUID, String> ULTIMA = new HashMap<>();

	// =====================================================================
	// Contas puras (JUnit em ReflexoTest)
	// =====================================================================

	/** Ângulo em graus entre dois vetores (0 a 180); 0 se um deles for nulo. */
	static double angulo(double ax, double ay, double az, double bx, double by, double bz) {
		double na = Math.sqrt(ax * ax + ay * ay + az * az);
		double nb = Math.sqrt(bx * bx + by * by + bz * bz);
		if (na < 1e-9 || nb < 1e-9) {
			return 0;
		}
		double c = (ax * bx + ay * by + az * bz) / (na * nb);
		return Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, c))));
	}

	/** O controle deste segundo? Hash do UUID e do segundo, sem gerador: o sorteio do mundo não muda. */
	static boolean controle(UUID id, long seg) {
		long h = id.getMostSignificantBits() ^ Long.rotateLeft(id.getLeastSignificantBits(), 17) ^ (seg * 0x9E3779B97F4A7C15L);
		h ^= h >>> 33;
		h *= 0xFF51AFD7ED558CCDL;
		h ^= h >>> 33;
		h *= 0xC4CEB9FE1A85EC53L;
		h ^= h >>> 33;
		return Math.floorMod(h, CONTROLE_UM_EM) == 0;
	}

	/** O que a janela conta, já decidido. */
	record Resultado(boolean girou, boolean parou, boolean desviou, boolean voltou, boolean andava) {
		boolean reagiu() {
			return girou || parou || desviou;
		}
	}

	static Resultado classificar(double maiorGiro, double giroFinal, double velocidade0, double menorVelocidade, double maiorDesvio) {
		boolean andava = velocidade0 >= ANDANDO;
		boolean girou = maiorGiro >= GIRO;
		boolean parou = andava && menorVelocidade <= PAROU;
		boolean desviou = andava && maiorDesvio >= DESVIO;
		boolean voltou = maiorGiro >= VOLTOU_GIRO && giroFinal <= VOLTOU_PERTO;
		return new Resultado(girou, parou, desviou, voltou, andava);
	}

	// =====================================================================
	// Ganchos
	// =====================================================================

	/** Chamado por {@link Familias#registrar} (já sem o que é de comando). Um controle aberto cede ao sinal. */
	static void sinal(ServerPlayer p, Familias.Familia familia, String de, long tick) {
		Estado st = ESTADOS.computeIfAbsent(p.getUUID(), k -> new Estado());
		st.ultimoSinal = tick / 20;
		if (st.aberta != null && !st.aberta.controle) {
			return; // um sinal já está sendo medido: o segundo fica de fora (a janela dele estaria contaminada)
		}
		abrir(p, st, false, de, familia.name(), tick);
	}

	private static void abrir(ServerPlayer p, Estado st, boolean controle, String de, String familia, long tick) {
		double[] v = st.velocidade();
		st.aberta = new Janela(controle, de, familia, tick, p.getLookAngle(), v[0], v[1]);
	}

	/** A cada tick do servidor (no tick do mundo normal: os jogadores de todas as dimensões). */
	static void tick(MinecraftServer server, long tick) {
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			Estado st = ESTADOS.computeIfAbsent(p.getUUID(), k -> new Estado());
			st.guardar(p.position());
			if (st.aberta == null) {
				if (tick % 20 == 0 && !p.isSpectator() && p.isAlive() && tick / 20 - st.ultimoSinal >= CONTROLE_SILENCIO
						&& controle(p.getUUID(), tick / 20)) {
					abrir(p, st, true, "-", "-", tick);
				}
				continue;
			}
			medir(p, st, st.aberta, tick);
		}
	}

	private static void medir(ServerPlayer p, Estado st, Janela j, long tick) {
		Vec3 olhar = p.getLookAngle();
		double giro = angulo(j.olhar0.x, j.olhar0.y, j.olhar0.z, olhar.x, olhar.y, olhar.z);
		if (giro > j.maiorGiro) {
			j.maiorGiro = giro;
		}
		if (j.tickGiro < 0 && giro >= GIRO) {
			j.tickGiro = tick;
		}
		if (p.containerMenu != p.inventoryMenu) {
			j.menu = true;
		}
		// A velocidade é a do último meio segundo: só depois dele ela já é toda de depois do sinal.
		if (tick - j.tick0 >= PASSO) {
			double[] v = st.velocidade();
			double rapidez = Math.hypot(v[0], v[1]);
			j.menorVelocidade = Math.min(j.menorVelocidade, rapidez);
			if (rapidez >= RUMO_MINIMO) {
				j.maiorDesvio = Math.max(j.maiorDesvio, angulo(j.vx0, 0, j.vz0, v[0], 0, v[1]));
			}
		}
		if (tick - j.tick0 >= JANELA || !p.isAlive()) {
			fechar(p, j, giro, tick);
			st.aberta = null;
		}
	}

	private static void fechar(ServerPlayer p, Janela j, double giroFinal, long tick) {
		double menor = j.menorVelocidade == Double.MAX_VALUE ? 0 : j.menorVelocidade;
		Resultado r = classificar(j.maiorGiro, giroFinal, Math.hypot(j.vx0, j.vz0), menor, j.maiorDesvio);
		String tGiro = j.tickGiro < 0 ? "-" : String.format(Locale.ROOT, "%.2f", (j.tickGiro - j.tick0) / 20.0);
		EstadoJogador e = Diretor.estado(p);
		String linha = String.format(Locale.ROOT,
				"REFLEXO tipo=%s de=%s familia=%s giro=%.0f tGiro=%s parou=%s desviou=%s voltou=%s andava=%s menu=%s reagiu=%s lugar=%s",
				j.controle ? "controle" : "sinal", j.de, j.familia, j.maiorGiro, tGiro, simNao(r.parou()), simNao(r.desviou()),
				simNao(r.voltou()), simNao(r.andava()), simNao(j.menu), simNao(r.reagiu()), e.contexto);
		ULTIMA.put(p.getUUID(), linha);
		Depuracao.log(p, j.tick0 / 20, linha);
	}

	private static String simNao(boolean b) {
		return b ? "sim" : "nao";
	}

	/** Ao sair do jogo: a janela aberta é descartada (ele não estava mais lá para reagir). */
	static void aoSair(ServerPlayer p) {
		ESTADOS.remove(p.getUUID());
		ULTIMA.remove(p.getUUID());
	}

	// =====================================================================
	// Testes
	// =====================================================================

	/** Abre a janela de um sinal sem passar pelo registro das famílias (o teste não quer mexer na janela delas). */
	public static void sinalParaTeste(ServerPlayer p, String de) {
		sinal(p, Familias.Familia.SOM, de, p.level().getGameTime());
	}

	/** Abre uma janela de controle agora, sem esperar o hash. */
	public static void controleParaTeste(ServerPlayer p) {
		Estado st = ESTADOS.computeIfAbsent(p.getUUID(), k -> new Estado());
		abrir(p, st, true, "-", "-", p.level().getGameTime());
	}

	/** A última linha REFLEXO dele, ou null. */
	public static String ultimaParaTeste(ServerPlayer p) {
		return ULTIMA.get(p.getUUID());
	}
}
