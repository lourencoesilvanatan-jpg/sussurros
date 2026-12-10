package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Conferir (0.9.0-alpha39): quando deitar sem ir ver marca a noite. */
class ConferirTest {
	@Test
	void soDepoisDaPrimeiraIdaESoComDiferencaPendente() {
		assertTrue(Conferir.marcaANoite(true, 1));
		assertTrue(Conferir.marcaANoite(true, 4));
		assertFalse(Conferir.marcaANoite(true, 0), "antes da primeira ida ao outro lado, a regra ainda não vale");
		assertFalse(Conferir.marcaANoite(false, 3), "sem nada diferente, nada");
	}
}
