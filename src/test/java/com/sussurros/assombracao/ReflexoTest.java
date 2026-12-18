package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

/** O reflexo (0.9.0-alpha42): as contas da medida, sem mundo. */
class ReflexoTest {
	@Test
	void angulo() {
		assertEquals(0.0, Reflexo.angulo(1, 0, 0, 2, 0, 0), 1e-9);
		assertEquals(90.0, Reflexo.angulo(1, 0, 0, 0, 0, 1), 1e-9);
		assertEquals(180.0, Reflexo.angulo(1, 0, 0, -1, 0, 0), 1e-9);
		assertEquals(0.0, Reflexo.angulo(0, 0, 0, 1, 0, 0), 1e-9, "vetor nulo não é giro");
	}

	@Test
	void classificar() {
		assertTrue(Reflexo.classificar(50, 50, 0, 0, 0).reagiu(), "virou 50 graus");
		assertFalse(Reflexo.classificar(40, 40, 0, 0, 0).reagiu(), "40 graus não basta");
		assertTrue(Reflexo.classificar(0, 0, 4.3, 0.2, 0).parou(), "andava e parou");
		assertFalse(Reflexo.classificar(0, 0, 1.0, 0.0, 0).parou(), "quem estava parado não 'para'");
		assertTrue(Reflexo.classificar(0, 0, 4.3, 4.3, 70).desviou(), "mudou de rumo andando");
		assertFalse(Reflexo.classificar(0, 0, 1.0, 1.0, 90).desviou(), "sem andar antes, não é desvio");
		assertTrue(Reflexo.classificar(60, 10, 0, 0, 0).voltou(), "olhou e voltou");
		assertFalse(Reflexo.classificar(60, 50, 0, 0, 0).voltou(), "olhou e ficou olhando");
	}

	@Test
	void oControleEFixoEDaUmEmNoventa() {
		UUID id = new UUID(0x1234_5678_9ABCL, 0x0FED_CBA9_8765L);
		assertEquals(Reflexo.controle(id, 4242), Reflexo.controle(id, 4242), "o mesmo segundo dá sempre o mesmo");
		int sim = 0;
		for (long seg = 0; seg < 90_000; seg++) {
			if (Reflexo.controle(id, seg)) {
				sim++;
			}
		}
		assertTrue(sim > 850 && sim < 1150, "uns mil em noventa mil segundos: " + sim);
	}
}
