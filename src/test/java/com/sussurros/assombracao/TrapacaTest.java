package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Properties;

import org.junit.jupiter.api.Test;

/** A trapaça (0.9.0-alpha49): o que conta, quando sobe a escada, e o arquivo que desliga. */
class TrapacaTest {
	@Test
	void oArquivoSoDesligaQuandoDizQueNao() {
		assertTrue(Trapaca.ligada(null), "sem arquivo, ligada");
		assertTrue(Trapaca.ligada(new Properties()), "sem chave, ligada");
		for (String v : new String[] {"false", "nao", "não", "OFF", " 0 ", "desligada"}) {
			Properties p = new Properties();
			p.setProperty("ligada", v);
			assertFalse(Trapaca.ligada(p), v);
		}
		Properties p = new Properties();
		p.setProperty("ligada", "talvez");
		assertTrue(Trapaca.ligada(p), "valor estranho: ligada");
	}

	@Test
	void aHoraQuePula() {
		assertFalse(Trapaca.pulouAHora(1000, 1020, false), "um segundo normal");
		assertFalse(Trapaca.pulouAHora(1000, 1000, false), "o ciclo parado");
		assertTrue(Trapaca.pulouAHora(14000, 25000, false), "da noite para a manhã");
		assertTrue(Trapaca.pulouAHora(14000, 6000, false), "para trás também");
		assertFalse(Trapaca.pulouAHora(14000, 25000, true), "dormindo, não");
	}

	@Test
	void oTeleporte() {
		assertTrue(Trapaca.teleporte(150, true, true, false));
		assertFalse(Trapaca.teleporte(90, true, true, false), "a menos de cem, não (captura, pérola, carrinho)");
		assertFalse(Trapaca.teleporte(500, false, true, false), "outra dimensão (portal, o outro lado), não");
		assertFalse(Trapaca.teleporte(500, true, false, false), "outra entidade (morreu e voltou), não");
		assertFalse(Trapaca.teleporte(500, true, true, true), "no criativo já contou o modo");
	}

	@Test
	void umaNotaACadaCincoMinutos() {
		assertTrue(Trapaca.sobe(100, -1));
		assertFalse(Trapaca.sobe(399, 100));
		assertTrue(Trapaca.sobe(400, 100));
	}

	@Test
	void noCriativoCadaVezMaisPerto() {
		assertEquals(56, Trapaca.distanciaNoCriativo(4));
		assertEquals(48, Trapaca.distanciaNoCriativo(6));
		assertEquals(24, Trapaca.distanciaNoCriativo(40), "nunca a menos de 24");
	}
}
