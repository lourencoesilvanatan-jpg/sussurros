package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.sussurros.assombracao.Bichos.Forma;

/** As regras do cercado (0.9.0-alpha47), sem mundo. */
class BichosTest {
	@Test
	void soEmCasaDepoisDeUmaNoiteInteiraDaFase2() {
		assertFalse(Bichos.arruma(1, true, true, false, 0, 0.0));
		assertFalse(Bichos.arruma(3, false, true, false, 0, 0.0), "dormindo fora, não");
		assertFalse(Bichos.arruma(3, true, false, false, 0, 0.0), "sem a noite inteira, não");
		assertFalse(Bichos.arruma(3, true, true, true, 0, 0.0), "nunca duas manhãs seguidas");
	}

	@Test
	void aPrimeiraManhaECertaDepoisUmaEmTresOuQuatro() {
		assertTrue(Bichos.arruma(2, true, true, false, 0, 0.99));
		assertFalse(Bichos.arruma(2, true, true, false, 1, 0.5));
		assertTrue(Bichos.arruma(2, true, true, false, 1, 0.1));
	}

	@Test
	void aFormaCresceComAFase() {
		assertEquals(Forma.LADO, Bichos.forma(2, 0.0));
		assertEquals(Forma.FILA, Bichos.forma(3, 0.0));
		assertEquals(Forma.DENTRO, Bichos.forma(4, 0.2));
		assertEquals(Forma.FILA, Bichos.forma(4, 0.7));
	}
}
