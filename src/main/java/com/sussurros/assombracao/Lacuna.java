package com.sussurros.assombracao;

/**
 * A lacuna (0.9.0-alpha31): o tempo máximo sem nada que o jogador perceba. As contas, sem mundo, com JUnit.
 *
 * O dono e um amigo dele acharam que "demorou pra acontecer" e que "fica muito vazio entre esses espaços". O log
 * de 11/10/2026 mostra o porquê: o saldo do ambiente quase não enchia (catorze presságios e uma perturbação em
 * noventa minutos), e havia trechos longos sem nenhuma saída. Ninguém decidia o tamanho do vazio: era a soma de
 * vários portões (fase, saldo, respiro, noite, lugar).
 *
 * A regra: se passar {@link #limite(int)} segundos sem nenhuma saída que passe por {@link Atencao} (de qualquer
 * sistema), a Atmosfera tenta um presságio por conta própria, sem esperar o saldo do ambiente e sem gastá-lo. É
 * regra, como a cota de corpo e a dívida do subsolo, e respeita o que é vazio escolhido: o recuo do Diretor, a
 * trégua, o Véu, a criatura presente, a cena em andamento e o respiro comum. O que não coube tenta de novo em
 * {@link #NOVA_TENTATIVA} segundos.
 *
 * Um presságio, e não outra coisa, porque é o que o mod tem de mais barato e mais ambíguo: um passo longe, um
 * estalo na parede, um bicho que olha. Preencher o vazio não pode virar o susto: só lembrar que o mundo não está
 * vazio.
 */
final class Lacuna {
	/** Segundos sem saída, por fase, até a regra entrar. A fase 4 já tem as suas coisas fortes: aperta um pouco. */
	private static final int[] LIMITE = {360, 360, 360, 330, 300};
	static final int NOVA_TENTATIVA = 60;

	private Lacuna() {
	}

	static int limite(int fase) {
		return LIMITE[Math.max(0, Math.min(LIMITE.length - 1, fase))];
	}

	/**
	 * Está na hora? {@code ultimaSaida} negativo quer dizer que o relógio ainda não começou (o primeiro segundo do
	 * jogador nesta abertura de mundo). O resto (recuo, trégua, criatura, cena) quem confere é quem chama.
	 */
	static boolean devendo(int fase, long seg, long ultimaSaida, long proximaTentativa) {
		return ultimaSaida >= 0 && seg - ultimaSaida >= limite(fase) && seg >= proximaTentativa;
	}
}
