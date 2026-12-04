package com.sussurros.assombracao;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Properties;

import org.jspecify.annotations.Nullable;

/**
 * As contas do log de decisões que não dependem do jogo (0.9.0-alpha30), com JUnit.
 *
 * Até a alpha29 o log começava desligado e o {@code /sussurros debug on} valia só até o jogo fechar: em 18/10/2026
 * o dono abriu o jogo pela segunda vez sem ligar, e das duas caçadas daquela tarde só sobrou o horário. Agora o log
 * começa ligado e só desliga se alguém desligar; a escolha fica guardada em {@code config/sussurros-log.properties}.
 */
final class EscolhaDoLog {
	static final String ARQUIVO = "sussurros-log.properties";
	static final String CHAVE = "ligado";
	/** Acima disto, ao abrir o mundo, o log atual vira o anterior e começa um novo. */
	static final long TAMANHO_MAXIMO = 50L * 1024 * 1024;
	static final String ANTERIOR = "sussurros-debug.anterior.log";

	private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT);

	private EscolhaDoLog() {
	}

	/** Ligado, a menos que o arquivo diga claramente que não. Sem arquivo, sem chave ou com valor estranho: ligado. */
	static boolean ligado(@Nullable Properties p) {
		if (p == null) {
			return true;
		}
		String v = p.getProperty(CHAVE);
		if (v == null) {
			return true;
		}
		return switch (v.trim().toLowerCase(Locale.ROOT)) {
			case "false", "nao", "não", "off", "0", "desligado" -> false;
			default -> true;
		};
	}

	static Properties paraGuardar(boolean ligado) {
		Properties p = new Properties();
		p.setProperty(CHAVE, ligado ? "true" : "false");
		return p;
	}

	static boolean deveGirar(long tamanho) {
		return tamanho > TAMANHO_MAXIMO;
	}

	/**
	 * A linha que separa uma abertura de mundo da outra. Começa com "#" de propósito: o analisador
	 * ({@code ferramentas/log/analisar.py}) ignora o que não tem o formato {@code [Ns][jogador]}, e o {@code --ultima}
	 * dele usa esta linha para ficar só com a última abertura.
	 */
	static String cabecalho(String versao, LocalDateTime quando) {
		return "# Sussurros " + versao + " - mundo aberto em " + quando.format(DATA);
	}
}
