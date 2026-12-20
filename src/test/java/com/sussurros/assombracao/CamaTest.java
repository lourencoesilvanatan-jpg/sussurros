package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

/** As contas da casa e da cama que recusa (0.9.0-alpha45), sem mundo. */
class CamaTest {
	@Test
	void aCasaEAdeMaisNoitesENoEmpateFicaADeHoje() {
		assertEquals(-1, Casa.escolher(new int[] {0, 0, 0}, -1));
		assertEquals(1, Casa.escolher(new int[] {0, 2, 0}, -1));
		assertEquals(0, Casa.escolher(new int[] {3, 3, 0}, 0), "empate: fica a de hoje");
		assertEquals(1, Casa.escolher(new int[] {3, 4, 0}, 0));
		assertEquals(2, Casa.escolher(new int[] {0, 1, 2}, 0), "a de hoje sem noites (quebrada) não segura");
	}

	@Test
	void aCamaNovaEntraNaVagaVaziaOuNaDeMenosNoitesQueNaoEACasa() {
		assertEquals(2, Casa.vagaNova(new int[] {5, 1, 0}, new int[] {1, 2, -1}, 0));
		assertEquals(1, Casa.vagaNova(new int[] {5, 1, 2}, new int[] {1, 2, 3}, 0));
		assertEquals(1, Casa.vagaNova(new int[] {1, 1, 1}, new int[] {9, 2, 5}, 0), "a casa nunca sai; entre as outras, a mais antiga");
	}

	@Test
	void aRecusaEVerdadeOuMentiraRaraESempreDeixaNaSegunda() {
		assertNull(CamaQueRecusa.motivo(1, false, true, 5, true), "fase 1: nunca");
		assertEquals(CamaQueRecusa.Motivo.VERDADE, CamaQueRecusa.motivo(2, false, true, 0, false));
		assertNull(CamaQueRecusa.motivo(2, true, true, 0, false), "a segunda tentativa na mesma noite sempre deixa");
		assertNull(CamaQueRecusa.motivo(2, false, false, 5, true), "sem ninguém, só mente da fase 4");
		assertNull(CamaQueRecusa.motivo(4, false, false, 0, true), "a mentira só depois de uma verdade vista");
		assertNull(CamaQueRecusa.motivo(4, false, false, 3, false), "nem fora da noite da mentira");
		assertEquals(CamaQueRecusa.Motivo.MENTIRA, CamaQueRecusa.motivo(4, false, false, 1, true));
	}

	@Test
	void aMentiraEUmaNoiteEmDezMaisOuMenos() {
		UUID id = UUID.fromString("00000000-0000-0000-0000-000000000045");
		int noites = 0;
		for (int dia = 0; dia < 1000; dia++) {
			if (CamaQueRecusa.noiteDaMentira(id, dia)) {
				noites++;
			}
		}
		assertTrue(noites > 50 && noites < 150, "noites da mentira em mil: " + noites);
	}

	@Test
	void oPrimeiroTextoESempreOObservado() {
		assertEquals(0, CamaQueRecusa.texto(0, 7));
		assertEquals(0, CamaQueRecusa.texto(1, 7));
		assertEquals(1, CamaQueRecusa.texto(2, 7));
		assertEquals(0, CamaQueRecusa.texto(2, 8));
	}
}
