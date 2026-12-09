package com.sussurros.assombracao;

/**
 * O pico é da noite (0.9.0-alpha32): a conta de quanto o ESCALANDO pode durar.
 *
 * Para passar de ESCALANDO a AMEACANDO o Diretor pede, além da fase, da obsessão, do descanso e de nenhuma cena ou
 * criatura no mundo, um bom momento: V >= 60 (escuro, sozinho, longe de casa). E até a alpha31 o ESCALANDO acabava
 * aos quinze minutos, de qualquer jeito. Se esses quinze minutos caíam de dia na superfície, V ficava entre 15 e 40,
 * o ESCALANDO virava RECUANDO, e a ameaça ia para o ciclo seguinte (de vinte a quarenta minutos depois), que podia
 * cair de dia outra vez. A conferência de 17/10 (fim do DESIGN-SPOILERS.md) achou isso numa sessão sintética: o
 * primeiro ESCALANDO expirou no dia, e a ameaça veio só aos 38 minutos, na noite seguinte. É a explicação mais
 * provável do "demorou pra acontecer" do dono (análise de 09/12/2026, seção 3).
 *
 * Agora, enquanto tudo está pronto para a ameaça menos o momento, o relógio do ESCALANDO para: ele espera o escuro,
 * até um dia inteiro do jogo a mais. Cada segundo de espera empurra o fim um segundo, então o ESCALANDO acaba com
 * quinze minutos sem espera ou com um dia inteiro de espera, o que vier antes. Quem não sai do claro a noite inteira
 * (em casa, de luz acesa) ainda vê o ESCALANDO acabar, como antes: a casa acesa continua sendo um lugar mais seguro.
 */
final class PicoDaNoite {
	/** Quanto o ESCALANDO dura sem esperar nada (o "no > 900" de antes). */
	static final long DURACAO = 900;
	/** O máximo de espera do escuro somado a isso: um dia inteiro do jogo, vinte minutos. */
	static final long ESPERA_MAXIMA = 1200;
	/** O momento que a ameaça pede (a vulnerabilidade V). */
	static final int MOMENTO = 60;

	private PicoDaNoite() {
	}

	/** Segundos de ESCALANDO depois dos quais ele recua, tendo esperado o escuro por "esperou" segundos. */
	static long limite(long esperou) {
		return DURACAO + Math.min(Math.max(0, esperou), ESPERA_MAXIMA);
	}

	/** Este segundo conta como espera: tudo pronto para a ameaça, menos o momento, e sem pressão para recuar. */
	static boolean esperando(boolean prontaMenosMomento, int v, double pressao) {
		return prontaMenosMomento && v < MOMENTO && pressao < 75;
	}
}
