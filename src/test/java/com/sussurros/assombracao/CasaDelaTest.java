package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** A casa é dela e o bicho que segue (0.9.0-alpha50): as contas sem mundo. */
class CasaDelaTest {
	@Test
	void soBlocoDeConstrucaoEDaCasa() {
		assertTrue(CasaDela.deConstrucao(false, false, false, false));
		assertFalse(CasaDela.deConstrucao(true, false, false, false), "terra, pedra natural: não");
		assertFalse(CasaDela.deConstrucao(false, true, false, false), "baú, fornalha: não");
		assertFalse(CasaDela.deConstrucao(false, false, true, false), "porta, alçapão, cama: nunca");
		assertFalse(CasaDela.deConstrucao(false, false, false, true), "tocha, flor: não");
	}

	@Test
	void aSegundaTentativaSempreQuebra() {
		assertTrue(CasaDela.nega(3, 1, true, false, false));
		assertTrue(CasaDela.nega(4, 2, false, true, false), "de noite, numa noite dela");
		assertFalse(CasaDela.nega(4, 2, true, true, true), "a segunda tentativa nunca é negada");
	}

	@Test
	void soDepoisDaFase3EDaPrimeiraIda() {
		assertFalse(CasaDela.nega(2, 3, true, true, false));
		assertFalse(CasaDela.nega(4, 0, true, true, false));
		assertFalse(CasaDela.nega(4, 2, false, false, false), "sem ela e fora da noite dela, a casa é dele");
	}

	@Test
	void oBichoQueSegueNaoRepeteEmDiasSeguidos() {
		assertFalse(BichoQueSegue.hoje(2, 0, 10, 0.0F), "antes da fase 3, nunca");
		assertTrue(BichoQueSegue.hoje(3, 0, 10, 0.1F));
		assertFalse(BichoQueSegue.hoje(3, 0, 10, 0.9F));
		assertFalse(BichoQueSegue.hoje(4, 10, 10, 0.0F), "ontem teve (dia 9 + 1)");
		assertTrue(BichoQueSegue.hoje(4, 9, 10, 0.0F), "anteontem teve");
		assertEquals(1, BichoQueSegue.quantos(3));
		assertEquals(2, BichoQueSegue.quantos(4));
	}
}
