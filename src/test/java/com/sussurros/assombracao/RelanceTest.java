package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

/** O relance colado (0.9.0-alpha41): as contas, sem mundo. */
class RelanceTest {
	@Test
	void quandoVem() {
		assertFalse(Relance.vez(2, 0, 99, 0.0F), "nunca antes da fase 3");
		assertTrue(Relance.vez(3, 0, 0, 0.99F), "o primeiro é certo");
		assertFalse(Relance.vez(3, 1, 1, 0.0F), "a noite seguinte, não");
		assertTrue(Relance.vez(3, 1, 2, 0.39F));
		assertFalse(Relance.vez(4, 1, 5, 0.4F));
	}

	@Test
	void oSorteioDaNoiteEFixoEEspalhado() {
		UUID id = UUID.fromString("12345678-1234-1234-1234-123456789abc");
		assertEquals(Relance.sorteioDaNoite(id, 7), Relance.sorteioDaNoite(id, 7), "a mesma noite, o mesmo número");
		int abaixo = 0;
		for (int dia = 0; dia < 1000; dia++) {
			float s = Relance.sorteioDaNoite(id, dia);
			assertTrue(s >= 0 && s < 1);
			if (s < 0.4F) {
				abaixo++;
			}
		}
		assertTrue(abaixo > 330 && abaixo < 470, "uns 40% das noites: " + abaixo);
	}

	@Test
	void soOGiroRapidoParaUmLado() {
		assertTrue(Relance.giroRapido(new float[] {25, 30, 25}), "virou 80 graus em três ticks");
		assertTrue(Relance.giroRapido(new float[] {-10, -40, -30}), "para o outro lado também");
		assertFalse(Relance.giroRapido(new float[] {10, 15, 12}), "olhar em volta devagar não conta");
		assertFalse(Relance.giroRapido(new float[] {60, -40, 60}), "sacudir o mouse não conta");
		assertFalse(Relance.giroRapido(new float[] {0, 0, 0}));
	}

	@Test
	void aFiguraFicaAFrenteDoGiro() {
		assertEquals(35.0F, Relance.anguloDaFigura(0.0F, new float[] {25, 30, 25}), 1e-4);
		assertEquals(-35.0F, Relance.anguloDaFigura(0.0F, new float[] {-25, -30, -25}), 1e-4);
		assertEquals(-155.0F, Relance.anguloDaFigura(170.0F, new float[] {25, 30, 25}), 1e-4, "dá a volta em 180");
	}
}
