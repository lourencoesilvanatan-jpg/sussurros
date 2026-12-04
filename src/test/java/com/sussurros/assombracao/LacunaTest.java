package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** O tempo máximo sem nada que o jogador perceba (0.9.0-alpha31). */
class LacunaTest {
	@Test
	void seisMinutosAteAFase2EMenosNasAltas() {
		assertEquals(360, Lacuna.limite(0));
		assertEquals(360, Lacuna.limite(2));
		assertEquals(330, Lacuna.limite(3));
		assertEquals(300, Lacuna.limite(4));
		assertEquals(360, Lacuna.limite(-1), "fase estranha não quebra");
		assertEquals(300, Lacuna.limite(9), "fase estranha não quebra");
	}

	@Test
	void soDepoisDoLimite() {
		assertFalse(Lacuna.devendo(2, 1000 + 359, 1000, 0));
		assertTrue(Lacuna.devendo(2, 1000 + 360, 1000, 0));
		assertTrue(Lacuna.devendo(4, 1000 + 300, 1000, 0));
	}

	@Test
	void relogioQueNaoComecouNaoDeve() {
		assertFalse(Lacuna.devendo(2, 100000, -1, 0));
	}

	@Test
	void oQueNaoCoubeEsperaANovaTentativa() {
		assertFalse(Lacuna.devendo(2, 2000, 1000, 2030));
		assertTrue(Lacuna.devendo(2, 2030, 1000, 2030));
	}
}
