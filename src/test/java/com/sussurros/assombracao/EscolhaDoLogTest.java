package com.sussurros.assombracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Properties;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/** O log começa ligado e só desliga quando alguém pediu (0.9.0-alpha30). */
class EscolhaDoLogTest {
	/** O mesmo formato de linha que o analisador lê ({@code LINHA} em ferramentas/log/analisar.py). */
	private static final Pattern LINHA_DO_ANALISADOR = Pattern.compile("^\\[(\\d+)s\\]\\[([^\\]]+)\\] (.*)$");

	private static Properties com(String valor) {
		Properties p = new Properties();
		p.setProperty(EscolhaDoLog.CHAVE, valor);
		return p;
	}

	@Test
	void semEscolhaGuardadaFicaLigado() {
		assertTrue(EscolhaDoLog.ligado(null), "sem arquivo");
		assertTrue(EscolhaDoLog.ligado(new Properties()), "arquivo sem a chave");
		assertTrue(EscolhaDoLog.ligado(com("talvez")), "valor estranho não desliga");
		assertTrue(EscolhaDoLog.ligado(com("")), "valor vazio não desliga");
	}

	@Test
	void desligaSoQuandoDizQueNao() {
		for (String nao : new String[] {"false", "FALSE", " false ", "nao", "não", "off", "0", "desligado"}) {
			assertFalse(EscolhaDoLog.ligado(com(nao)), nao);
		}
		assertTrue(EscolhaDoLog.ligado(com("true")));
	}

	@Test
	void oQueEGuardadoVoltaIgual() {
		assertTrue(EscolhaDoLog.ligado(EscolhaDoLog.paraGuardar(true)));
		assertFalse(EscolhaDoLog.ligado(EscolhaDoLog.paraGuardar(false)));
	}

	@Test
	void trocaDeArquivoSoAcimaDoLimite() {
		assertFalse(EscolhaDoLog.deveGirar(0));
		assertFalse(EscolhaDoLog.deveGirar(EscolhaDoLog.TAMANHO_MAXIMO));
		assertTrue(EscolhaDoLog.deveGirar(EscolhaDoLog.TAMANHO_MAXIMO + 1));
	}

	@Test
	void oCabecalhoNaoEConfundidoComUmaLinhaDeJogador() {
		String c = EscolhaDoLog.cabecalho("0.9.0-alpha30", LocalDateTime.of(2026, 12, 4, 7, 30, 5));
		assertEquals("# Sussurros 0.9.0-alpha30 - mundo aberto em 2026-12-04 07:30:05", c);
		assertFalse(LINHA_DO_ANALISADOR.matcher(c).matches(), "o analisador tem de ignorar o cabeçalho");
		assertTrue(LINHA_DO_ANALISADOR.matcher("[12s][Jogador] EVENTO X").matches(), "a expressão copiada ainda lê uma linha comum");
	}
}
