package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** O que fica (0.9.0-alpha37): quando uma coisa nova aparece dentro da casa, na volta do outro lado. */
class OQueFicaTest {
	@Test
	void daSegundaVoltaEmDianteComCasa() {
		assertTrue(OQueFica.ficaNaVolta(2, false, false, true, 0));
		assertFalse(OQueFica.ficaNaVolta(1, false, false, true, 0), "a primeira visita fica limpa");
		assertFalse(OQueFica.ficaNaVolta(5, true, false, true, 0), "por comando, nunca");
		assertFalse(OQueFica.ficaNaVolta(5, false, false, false, 0), "sem casa, não");
	}

	@Test
	void umaMudancaPorVoltaENoMaximoTresDePe() {
		assertFalse(OQueFica.ficaNaVolta(5, false, true, true, 0), "na volta em que algo foi levado, nada fica");
		assertTrue(OQueFica.ficaNaVolta(5, false, false, true, OQueFica.MAX_DE_PE - 1));
		assertFalse(OQueFica.ficaNaVolta(5, false, false, true, OQueFica.MAX_DE_PE), "com três de pé, ele precisa tirar alguma");
	}
}
