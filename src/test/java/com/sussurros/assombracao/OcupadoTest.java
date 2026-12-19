package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/** Ocupado (0.9.0-alpha43): as contas, sem mundo. */
class OcupadoTest {
	@Test
	void quandoODiaTemUm() {
		assertTrue(Ocupado.vezDoDia(0, 0.99F), "o primeiro é certo");
		assertTrue(Ocupado.vezDoDia(3, 0.59F));
		assertFalse(Ocupado.vezDoDia(3, 0.6F));
	}

	@Test
	void oMesmoTipoNaoRepeteEmDoisDiasSeguidos() {
		assertTrue(Ocupado.descansou(0, 5), "nunca aconteceu");
		assertFalse(Ocupado.descansou(5 + 1, 5), "no mesmo dia, não");
		assertFalse(Ocupado.descansou(4 + 1, 5), "no dia seguinte, não");
		assertTrue(Ocupado.descansou(3 + 1, 5), "dois dias depois, sim");
	}

	@Test
	void chegandoEmCasa() {
		assertEquals(0, Ocupado.chegando(-1, 40, 0), "sem medida anterior, nada");
		assertEquals(1, Ocupado.chegando(40, 39, 0), "um segundo chegando");
		assertEquals(3, Ocupado.chegando(38, 36.5, 2));
		assertEquals(2, Ocupado.chegando(36, 35.8, 2), "parado um instante não zera");
		assertEquals(0, Ocupado.chegando(36, 37, 2), "afastando-se, zera");
	}

	@Test
	void asLuzesApagamDaMaisLongeParaAMaisPerto() {
		List<Integer> ordem = Ocupado.ordemDeApagar(new double[] {4.0, 25.0, 1.0, 9.0});
		assertEquals(List.of(1, 3, 0, 2), ordem);
	}
}
