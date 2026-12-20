package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.sussurros.assombracao.DormirFora.Degrau;

/** A escada de dormir fora (0.9.0-alpha46), sem mundo. */
class DormirForaTest {
	@Test
	void antesDaFase2NadaEAPrimeiraNoiteForaESoAPrimeira() {
		assertEquals(Degrau.NADA, DormirFora.degrau(1, true, 9, true, 0, 0.0));
		assertEquals(Degrau.NADA, DormirFora.degrau(4, true, 1, true, 0, 0.0));
	}

	@Test
	void emCasaSoAcordaForaDoLugarERaro() {
		assertEquals(Degrau.NADA, DormirFora.degrau(2, false, 9, true, 0, 0.0), "fase 2 em casa: nada");
		assertEquals(Degrau.ACORDA_FORA, DormirFora.degrau(4, false, 9, true, 0, 0.05));
		assertEquals(Degrau.NADA, DormirFora.degrau(4, false, 9, true, 0, 0.5));
	}

	@Test
	void foraAEscadaSobeComAFase() {
		assertEquals(Degrau.ACORDA_FORA, DormirFora.degrau(2, true, 2, true, 0, 0.0));
		assertEquals(Degrau.PE_DA_CAMA, DormirFora.degrau(3, true, 2, true, 0, 0.99), "a primeira vez ao pé da cama é certa");
		assertEquals(Degrau.PE_DA_CAMA, DormirFora.degrau(3, true, 5, true, 2, 0.3));
		assertEquals(Degrau.ACORDA_FORA, DormirFora.degrau(3, true, 5, true, 2, 0.9));
		assertEquals(Degrau.NOITE, DormirFora.degrau(4, true, 5, true, 2, 0.1));
	}

	@Test
	void aNoiteQueNaoPassaSoComEleSozinho() {
		assertEquals(Degrau.PE_DA_CAMA, DormirFora.degrau(4, true, 5, false, 2, 0.1), "com mais gente, a noite é de todos");
	}
}
