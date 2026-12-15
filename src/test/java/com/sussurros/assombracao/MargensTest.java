package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** As margens do diário (0.9.0-alpha38): qual regra sai junto de cada leitura. */
class MargensTest {
	@Test
	void aPropriaPaginaPrimeiro() {
		assertEquals(4, Diario.margem(0b11101, 0, 4), "a página 5 tem margem: sai a dela");
		assertEquals(-1, Diario.margem(0b101, 0, 3), "nenhuma lida com margem, a página lida não tem");
	}

	@Test
	void quemLeuAntesRecebeUmaPorLeitura() {
		int lidas = (1 << 10) - 1; // leu as dez primeiras antes desta versão
		assertEquals(1, Diario.margem(lidas, 0, 10), "a mais antiga devida");
		assertEquals(4, Diario.margem(lidas, 1 << 1, 11));
		assertEquals(5, Diario.margem(lidas, 1 << 1 | 1 << 4, 11));
		assertEquals(9, Diario.margem(lidas, 1 << 1 | 1 << 4 | 1 << 5, 12));
		assertEquals(-1, Diario.margem(lidas, 1 << 1 | 1 << 4 | 1 << 5 | 1 << 9, 12), "todas mostradas");
	}

	@Test
	void comODiarioAcabadoSoAsDevidas() {
		int todas = (1 << Diario.TOTAL_PAGINAS) - 1;
		assertEquals(1, Diario.margem(todas, 0, -1));
		assertEquals(-1, Diario.margem(todas, Diario.COM_MARGEM, -1));
	}

	@Test
	void nuncaAntesDeLerAPagina() {
		assertEquals(-1, Diario.margem(0, 0, 3), "a regra da caçada não chega antes da página dela");
		assertTrue(Integer.bitCount(Diario.COM_MARGEM) == 12);
	}

	@Test
	void aPaginaDoEncalcoNaoSaiNaOrdem() {
		// 0.9.0-alpha40: lidas as trinta da ordem, o diário acabou para a leitura normal; a 31 só sai pedida.
		int lidas = (1 << Diario.NA_ORDEM) - 1;
		assertEquals(-1, Diario.proxima(lidas, 0), "a do encalço não chega antes de ser vivida");
		assertEquals(30, Diario.proxima(lidas, 1 << 30), "pedida, ela vem");
		assertEquals(5, Diario.proxima(lidas & ~(1 << 5), 0), "as da ordem continuam vindo na ordem");
		assertEquals(30, Diario.proxima(0, 1 << 30), "pedida vem antes das da ordem");
	}
}
