package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.minecraft.core.BlockPos;

/** O que ele leva (0.9.0-alpha36): o que pode sumir, quanto, quando, e onde aparece do outro lado. */
class LevadoTest {
	@Test
	void soSomeOQueSeRepoe() {
		assertTrue(Levado.comum(true, false, false, false));
		assertFalse(Levado.comum(false, false, false, false), "ferramenta, armadura: não empilha, não some");
		assertFalse(Levado.comum(true, true, false, false), "com nome ou encantamento, não");
		assertFalse(Levado.comum(true, false, true, false), "valioso, não");
		assertFalse(Levado.comum(true, false, false, true), "do mod, não");
	}

	@Test
	void nuncaOUltimo() {
		assertEquals(32, Levado.quanto(32, true), "havendo outra pilha igual, vai a pilha inteira");
		assertEquals(16, Levado.quanto(32, false), "sendo a única, vai a metade");
		assertEquals(0, Levado.quanto(1, false), "sobrando um só, nada");
	}

	@Test
	void daSegundaVoltaEmDianteUmDeCadaVez() {
		assertFalse(Levado.levaNaVolta(1, false, false), "a primeira visita fica limpa");
		assertTrue(Levado.levaNaVolta(2, false, false));
		assertFalse(Levado.levaNaVolta(5, true, false), "por comando, nunca");
		assertFalse(Levado.levaNaVolta(5, false, true), "com outro esperando lá, não");
	}

	@Test
	void naCopiaOBauSegueAFatiaRepetida() {
		BlockPos ancora = new BlockPos(0, 64, 0);
		assertEquals(new BlockPos(5, 64, 0), Levado.naCopia(new BlockPos(5, 64, 0), ancora, 2));
		assertEquals(new BlockPos(6, 64, 0), Levado.naCopia(new BlockPos(5, 64, 0), ancora, 3), "da terceira visita, um bloco a leste");
		assertEquals(new BlockPos(-3, 64, 0), Levado.naCopia(new BlockPos(-3, 64, 0), ancora, 3), "do lado de cá da fatia, igual");
		// A fatia: o bloco x = ancora+2 aparece em +2 e em +3; o baú em +2 está nas duas, e vale o de +3.
		assertEquals(Avesso.fonte(new BlockPos(3, 64, 0), ancora, 3), new BlockPos(2, 64, 0));
		assertEquals(new BlockPos(3, 64, 0), Levado.naCopia(new BlockPos(2, 64, 0), ancora, 3));
	}

	/** Com o espelho (0.9.0-alpha48), o baú é procurado do outro lado da âncora, e a cópia de lá vem dele. */
	@Test
	void comOEspelhoOBauFicaDoOutroLado() {
		BlockPos ancora = new BlockPos(10, 64, 0);
		BlockPos bau = new BlockPos(14, 64, 3);
		assertEquals(new BlockPos(6, 64, 3), Levado.naCopia(bau, ancora, 2, true));
		assertEquals(bau, Levado.naCopia(bau, ancora, 2, false));
		for (int visita = 2; visita <= 6; visita++) {
			for (int dx = -9; dx <= 9; dx++) {
				BlockPos b = ancora.offset(dx, 0, 2);
				assertEquals(b, Avesso.origem(Levado.naCopia(b, ancora, visita, true), ancora, visita, true),
						"a cópia de lá, onde ele procura, vem do baú de cá (visita " + visita + ", dx " + dx + ")");
			}
		}
	}
}
