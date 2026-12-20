package com.sussurros.assombracao;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;

/**
 * A casa é a cama em que ele mais dorme (0.9.0-alpha45).
 *
 * Até a alpha44 qualquer cama em que ele clicava, ou em que deitava, virava a casa na hora: uma noite numa
 * cabana longe levava a porta do Ocupado, o cômodo, o que fica, o Conferir e a cópia do outro lado para a cabana,
 * e "dormir fora de casa" não existia. O dono pediu, em 20/12/2026, que dormir fora fosse diferente de dormir em
 * casa, e autorizou a troca: a casa passa a ser a cama com mais noites.
 *
 * As três últimas camas em que ele deitou ficam na Memoria, cada uma com as suas noites (uma por dia do jogo, por
 * mais que ele deite e levante na mesma noite). A casa é a de mais noites; no empate, fica a que já era. Uma cama
 * que não existe mais sai da conta, e clicar numa cama nova com a casa quebrada muda a casa na hora.
 *
 * Mundo antigo: a casa de antes entra na conta com as noites que o "você sempre dorme aqui" já tinha
 * ({@link Memoria#CAMA_VEZES}), para não perder o lugar para a primeira cama de fora.
 *
 * Só escreve na Memoria nos eventos de clicar e deitar (abre e salva a sua, como o clique dos itens), nunca de
 * dentro do tick do Diretor. Nada aqui sorteia.
 */
public final class Casa {
	/** Quantas camas ele lembra. */
	static final int VAGAS = 3;
	/** A partir desta distância (horizontal) da casa, a cama é "de fora". */
	public static final int LONGE = 64;
	/** A mesma tolerância do "mesma cama" de antes: as duas metades e um pouco. */
	private static final int PERTO = 4;

	private Casa() {
	}

	private static String chave(int vaga, String campo) {
		return "casa_cama" + vaga + "_" + campo;
	}

	// ===== As contas, sem mundo (JUnit) =====

	/** Qual das vagas é a casa: a de mais noites; no empate, a de hoje. noites[i] == 0 é vaga vazia. -1: nenhuma. */
	public static int escolher(int[] noites, int atual) {
		int melhor = atual >= 0 && noites[atual] > 0 ? atual : -1;
		for (int i = 0; i < noites.length; i++) {
			if (noites[i] > 0 && (melhor < 0 || noites[i] > noites[melhor])) {
				melhor = i;
			}
		}
		return melhor;
	}

	/** Em que vaga entra uma cama nova: a vazia; senão a de menos noites que não é a casa (no empate, a mais antiga). */
	public static int vagaNova(int[] noites, int[] dias, int casa) {
		for (int i = 0; i < noites.length; i++) {
			if (noites[i] <= 0) {
				return i;
			}
		}
		int vaga = -1;
		for (int i = 0; i < noites.length; i++) {
			if (i != casa && (vaga < 0 || noites[i] < noites[vaga] || (noites[i] == noites[vaga] && dias[i] < dias[vaga]))) {
				vaga = i;
			}
		}
		return vaga;
	}

	// ===== A Memoria =====

	private static boolean perto(BlockPos a, int x, int y, int z) {
		return Math.abs(a.getX() - x) <= PERTO && Math.abs(a.getY() - y) <= PERTO && Math.abs(a.getZ() - z) <= PERTO;
	}

	private static BlockPos posDaVaga(Memoria m, int i) {
		return new BlockPos(m.get(chave(i, "x")), m.get(chave(i, "y")), m.get(chave(i, "z")));
	}

	private static int vagaDe(Memoria m, BlockPos pos) {
		for (int i = 0; i < VAGAS; i++) {
			if (m.get(chave(i, "noites")) > 0 && perto(pos, m.get(chave(i, "x")), m.get(chave(i, "y")), m.get(chave(i, "z")))) {
				return i;
			}
		}
		return -1;
	}

	/** A vaga da casa de hoje, ou -1. */
	private static int vagaDaCasa(Memoria m) {
		return m.get(Memoria.TEM_CAMA) == 1 ? vagaDe(m, casa(m)) : -1;
	}

	private static BlockPos casa(Memoria m) {
		return new BlockPos(m.get(Memoria.CAMA_X), m.get(Memoria.CAMA_Y), m.get(Memoria.CAMA_Z));
	}

	private static void porNaVaga(Memoria m, int i, BlockPos pos, int noites, int dia) {
		m.set(chave(i, "x"), pos.getX());
		m.set(chave(i, "y"), pos.getY());
		m.set(chave(i, "z"), pos.getZ());
		m.set(chave(i, "noites"), noites);
		m.set(chave(i, "dia"), dia);
	}

	private static void tornarCasa(Memoria m, BlockPos pos, int vezes) {
		m.set(Memoria.TEM_CAMA, 1);
		m.set(Memoria.CAMA_X, pos.getX());
		m.set(Memoria.CAMA_Y, pos.getY());
		m.set(Memoria.CAMA_Z, pos.getZ());
		m.set(Memoria.CAMA_VEZES, vezes);
	}

	private static int[] noites(Memoria m) {
		int[] n = new int[VAGAS];
		for (int i = 0; i < VAGAS; i++) {
			n[i] = m.get(chave(i, "noites"));
		}
		return n;
	}

	private static int[] dias(Memoria m) {
		int[] d = new int[VAGAS];
		for (int i = 0; i < VAGAS; i++) {
			d[i] = m.get(chave(i, "dia"), -1);
		}
		return d;
	}

	/**
	 * A casa que ainda não está na conta (mundo antigo, ou a cama que acabou de ser clicada) entra com as noites que
	 * já tinha, ao menos uma, já contada para hoje: deitar nela hoje não soma outra.
	 */
	private static void migrar(Memoria m, int dia) {
		if (m.get(Memoria.TEM_CAMA) != 1 || vagaDaCasa(m) >= 0) {
			return;
		}
		int vaga = vagaNova(noites(m), dias(m), -1);
		porNaVaga(m, vaga, casa(m), Math.max(1, m.get(Memoria.CAMA_VEZES)), dia);
	}

	/** Tira da conta as camas que não existem mais (só onde o mundo está carregado: longe, não dá para saber). */
	private static void esquecerSumidas(ServerLevel level, Memoria m) {
		for (int i = 0; i < VAGAS; i++) {
			if (m.get(chave(i, "noites")) <= 0) {
				continue;
			}
			BlockPos pos = posDaVaga(m, i);
			if (level.isLoaded(pos) && !(level.getBlockState(pos).getBlock() instanceof BedBlock)) {
				m.set(chave(i, "noites"), 0);
			}
		}
	}

	/** A casa de hoje ainda é uma cama? (Longe e sem carregar: supõe que sim.) */
	private static boolean casaExiste(ServerLevel level, Memoria m) {
		BlockPos c = casa(m);
		return !level.isLoaded(c) || level.getBlockState(c).getBlock() instanceof BedBlock;
	}

	// ===== Os eventos =====

	/** Ele clicou numa cama no mundo normal. Só vira a casa se ele ainda não tem uma, ou se a dele não existe mais. */
	static void clicou(ServerPlayer p, ServerLevel level, BlockPos pos) {
		Memoria m = Memoria.de(p);
		long seg = level.getGameTime() / 20;
		if (m.get(Memoria.TEM_CAMA) == 1 && perto(pos, m.get(Memoria.CAMA_X), m.get(Memoria.CAMA_Y), m.get(Memoria.CAMA_Z))) {
			return;
		}
		if (m.get(Memoria.TEM_CAMA) == 1 && casaExiste(level, m)) {
			Depuracao.log(p, seg, "CASA clicou cama=" + pos(pos) + " casa=" + pos(casa(m)) + " deFora=" + simNao(deFora(m, pos)));
			return;
		}
		String antes = m.get(Memoria.TEM_CAMA) == 1 ? pos(casa(m)) : "-";
		tornarCasa(m, pos, 0);
		m.salvar();
		Depuracao.log(p, seg, "casa: cama em " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
		Depuracao.log(p, seg, "CASA mudou motivo=CLIQUE de=" + antes + " para=" + pos(pos));
	}

	/** Ele deitou nesta cama. Conta a noite e, se for o caso, muda a casa. */
	static void dormiu(ServerPlayer p, BlockPos pos) {
		if (!(p.level() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) {
			return;
		}
		Memoria m = Memoria.de(p);
		int dia = (int) (level.getDefaultClockTime() / 24000L);
		dormiu(p, level, m, pos, dia);
		m.salvar();
	}

	static void dormiu(ServerPlayer p, ServerLevel level, Memoria m, BlockPos pos, int dia) {
		long seg = level.getGameTime() / 20;
		migrar(m, dia);
		esquecerSumidas(level, m);
		// Se a casa de hoje não existe mais, a vaga dela saiu da conta: casaAntes é -1 e a escolha abaixo troca.
		int casaAntes = vagaDaCasa(m);
		int vaga = vagaDe(m, pos);
		if (vaga < 0) {
			vaga = vagaNova(noites(m), dias(m), casaAntes);
			porNaVaga(m, vaga, pos, 0, -1);
		}
		if (m.get(chave(vaga, "dia"), -1) != dia) {
			m.add(chave(vaga, "noites"), 1);
			m.set(chave(vaga, "dia"), dia);
		}
		int[] n = noites(m);
		int casa = escolher(n, casaAntes);
		boolean mudou = casa != casaAntes;
		if (mudou) {
			String de = m.get(Memoria.TEM_CAMA) == 1 ? pos(casa(m)) : "-";
			BlockPos nova = posDaVaga(m, casa);
			tornarCasa(m, nova, n[casa]);
			Depuracao.log(p, seg, "CASA mudou motivo=NOITES de=" + de + " para=" + pos(nova) + " noites=" + n[casa]);
		} else if (casa == vaga) {
			m.add(Memoria.CAMA_VEZES, 1);
		}
		Depuracao.log(p, seg, "CASA dormiu cama=" + pos(pos) + " noites=" + n[vaga] + " casa=" + pos(casa(m))
				+ " deFora=" + simNao(deFora(m, pos)));
	}

	/** Esta cama é longe da casa? (Sem casa, nada é de fora.) */
	public static boolean deFora(Memoria m, BlockPos pos) {
		if (m.get(Memoria.TEM_CAMA) != 1) {
			return false;
		}
		double dx = pos.getX() - m.get(Memoria.CAMA_X);
		double dz = pos.getZ() - m.get(Memoria.CAMA_Z);
		return dx * dx + dz * dz > (double) LONGE * LONGE;
	}

	/** É a cama da casa? (A mesma tolerância de antes.) */
	static boolean ehACasa(Memoria m, BlockPos pos) {
		return m.get(Memoria.TEM_CAMA) == 1 && perto(pos, m.get(Memoria.CAMA_X), m.get(Memoria.CAMA_Y), m.get(Memoria.CAMA_Z));
	}

	private static String pos(BlockPos b) {
		return "(" + b.getX() + "," + b.getY() + "," + b.getZ() + ")";
	}

	private static String simNao(boolean b) {
		return b ? "sim" : "nao";
	}

	// ===== Para os testes de servidor =====

	/** Uma noite dormida nesta cama, no dia dado (o teste não espera a noite passar). */
	public static void dormiuParaTeste(ServerPlayer p, BlockPos pos, int dia) {
		Memoria m = Memoria.de(p);
		dormiu(p, p.level(), m, pos, dia);
		m.salvar();
	}

	/** Um clique nesta cama. */
	public static void clicouParaTeste(ServerPlayer p, BlockPos pos) {
		clicou(p, p.level(), pos);
	}

	/** A casa de hoje, ou null. */
	public static @Nullable BlockPos casaParaTeste(ServerPlayer p) {
		Memoria m = Memoria.de(p);
		return m.get(Memoria.TEM_CAMA) == 1 ? casa(m) : null;
	}

	/** Esquece a casa e as camas. */
	public static void esquecerParaTeste(ServerPlayer p) {
		Memoria m = Memoria.de(p);
		m.set(Memoria.TEM_CAMA, 0);
		m.set(Memoria.CAMA_VEZES, 0);
		for (int i = 0; i < VAGAS; i++) {
			m.set(chave(i, "noites"), 0);
			m.set(chave(i, "dia"), -1);
		}
		m.salvar();
	}
}
