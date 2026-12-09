package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** O som de casa e o som de caverna fora de hora (0.9.0-alpha34): quando valem. */
class SomDeCasaTest {
	@Test
	void oSomDeCasaPedeCasaNoiteTetoELuz() {
		assertTrue(Sentidos.somDeCasa(true, true, true, 12, 0.0F, false));
		assertTrue(Sentidos.somDeCasa(true, true, true, Sentidos.LUZ_DE_CASA, 0.0F, false), "no limite da luz, vale");
		assertFalse(Sentidos.somDeCasa(false, true, true, 12, 0.0F, false), "longe de casa, não");
		assertFalse(Sentidos.somDeCasa(true, false, true, 12, 0.0F, false), "de dia, não");
		assertFalse(Sentidos.somDeCasa(true, true, false, 12, 0.0F, false), "a céu aberto, não");
		assertFalse(Sentidos.somDeCasa(true, true, true, Sentidos.LUZ_DE_CASA - 1, 0.0F, false), "no escuro, não");
	}

	@Test
	void aCacadaEOSilencioCalamOSomDeCasa() {
		assertFalse(Sentidos.somDeCasa(true, true, true, 12, 0.1F, false), "com caçada, a casa cala");
		assertFalse(Sentidos.somDeCasa(true, true, true, 12, 0.0F, true), "com o silêncio do mod, a casa cala");
	}

	@Test
	void aCavernaForaDeHora() {
		assertTrue(Atmosfera.cavernaForaDeHora(true, false, false, true, Atmosfera.LUZ_ACESA), "debaixo da terra, com luz");
		assertFalse(Atmosfera.cavernaForaDeHora(true, false, false, true, Atmosfera.LUZ_ACESA - 1), "no escuro o jogo já toca o dele");
		assertTrue(Atmosfera.cavernaForaDeHora(false, true, true, true, 0), "em casa, de noite, debaixo de teto");
		assertFalse(Atmosfera.cavernaForaDeHora(false, true, false, true, 0), "em casa de dia, não");
		assertFalse(Atmosfera.cavernaForaDeHora(false, true, true, false, 0), "no quintal, não");
		assertFalse(Atmosfera.cavernaForaDeHora(false, false, true, true, 15), "na superfície, fora de casa, não");
	}
}
