package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Quanto o ESCALANDO dura esperando o escuro (0.9.0-alpha32). */
class PicoDaNoiteTest {
	@Test
	void semEsperaSaoQuinzeMinutos() {
		assertEquals(900, PicoDaNoite.limite(0));
		assertEquals(900, PicoDaNoite.limite(-30), "espera negativa não encurta");
	}

	@Test
	void aEsperaEmpurraOFimAteUmDiaDoJogo() {
		assertEquals(1200, PicoDaNoite.limite(300));
		assertEquals(2100, PicoDaNoite.limite(1200));
		assertEquals(2100, PicoDaNoite.limite(100000), "nunca mais que um dia inteiro a mais");
	}

	@Test
	void soEsperaQuemSoFaltaOMomento() {
		assertTrue(PicoDaNoite.esperando(true, 30, 10));
		assertFalse(PicoDaNoite.esperando(true, 60, 10), "com o momento, não espera: a ameaça vem");
		assertFalse(PicoDaNoite.esperando(false, 30, 10), "faltando outra coisa (obsessão, descanso, cena), não espera");
		assertFalse(PicoDaNoite.esperando(true, 30, 75), "com pressão de recuo, não espera");
	}
}
