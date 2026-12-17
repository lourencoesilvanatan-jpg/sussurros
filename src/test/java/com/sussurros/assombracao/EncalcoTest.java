package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** O encalço (0.9.0-alpha40): as contas, sem mundo. */
class EncalcoTest {
	@Test
	void quandoVem() {
		assertFalse(Encalco.vez(2, 0, 99, 0.0F), "nunca antes da fase 3");
		assertTrue(Encalco.vez(3, 0, 99, 0.99F), "o primeiro é certo");
		assertTrue(Encalco.vez(4, 0, 0, 0.99F), "o primeiro é certo também na fase 4");
		assertFalse(Encalco.vez(3, 1, 1, 0.0F), "menos de dois dias desde o último: não");
		assertTrue(Encalco.vez(3, 1, 2, 0.49F));
		assertFalse(Encalco.vez(3, 1, 2, 0.5F));
		assertTrue(Encalco.vez(4, 3, 5, 0.34F));
		assertFalse(Encalco.vez(4, 3, 5, 0.35F), "na fase 4 divide a vez com a caçada");
	}

	@Test
	void correrSeguraAndarPerde() {
		assertEquals(0.0, Encalco.velocidade(0), 1e-9, "parado no aviso");
		assertEquals(0.0, Encalco.velocidade(3.9), 1e-9);
		assertEquals(Encalco.VELOCIDADE_INICIAL, Encalco.velocidade(Encalco.AVISO_SEG), 1e-9);
		double maxima = Encalco.velocidade(600);
		assertEquals(Encalco.VELOCIDADE_MAXIMA, maxima, 1e-9);
		assertTrue(maxima < 5.6, "mais lento que ele correndo");
		assertTrue(maxima > 4.3, "mais rápido que ele andando");
		for (double s = 0; s < 120; s += 0.5) {
			assertTrue(Encalco.velocidade(s + 0.5) >= Encalco.velocidade(s), "nunca desacelera");
		}
	}

	@Test
	void oCoracaoAceleraEAumentaDePerto() {
		assertEquals(24, Encalco.intervaloBatimento(Encalco.DISTANCIA_INICIAL));
		assertEquals(24, Encalco.intervaloBatimento(60));
		assertEquals(8, Encalco.intervaloBatimento(1));
		assertTrue(Encalco.intervaloBatimento(10) < Encalco.intervaloBatimento(20));
		assertTrue(Encalco.volumeBatimento(2) > Encalco.volumeBatimento(20));
		assertTrue(Encalco.volumeBatimento(0) <= 0.9F, "nunca alto");
		assertTrue(Encalco.volumeBatimento(100) >= 0.35F - 1e-6);
	}

	@Test
	void comoTermina() {
		assertNull(Encalco.fim(20, 100, false, false));
		assertEquals(Encalco.Fim.LUZ, Encalco.fim(1.0, 100, true, false), "quem chegou na luz, chegou");
		assertEquals(Encalco.Fim.LUZ, Encalco.fim(20, 100, false, true), "em casa também");
		assertEquals(Encalco.Fim.ALCANCOU, Encalco.fim(1.0, 100, false, false));
		assertEquals(Encalco.Fim.LONGE, Encalco.fim(Encalco.LONGE, 100, false, false));
		assertEquals(Encalco.Fim.TEMPO, Encalco.fim(20, Encalco.DURACAO_MAXIMA, false, false));
	}

	@Test
	void quemCorreDesdeOComecoNaoEAlcancado() {
		// Ele corre (5,6) em linha reta desde o primeiro segundo, fugindo do ponto: a distância nunca cai.
		double dist = Encalco.DISTANCIA_INICIAL;
		for (int t = 0; t < Encalco.DURACAO_MAXIMA; t++) {
			dist += 5.6 / 20.0 - Encalco.velocidade(t / 20.0) / 20.0;
			assertTrue(dist >= Encalco.DISTANCIA_INICIAL - 1e-9, "correndo, ele nunca perde terreno");
		}
	}

	@Test
	void quemFicaParadoEAlcancadoAntesDoFim() {
		double dist = Encalco.DISTANCIA_INICIAL;
		int t = 0;
		while (dist >= Encalco.ALCANCE && t < Encalco.DURACAO_MAXIMA) {
			dist -= Encalco.velocidade(t / 20.0) / 20.0;
			t++;
		}
		assertTrue(t < Encalco.DURACAO_MAXIMA, "parado, ele é alcançado");
		assertTrue(t > 20 * 8, "mas não de repente: dá tempo de entender e correr");
	}
}
