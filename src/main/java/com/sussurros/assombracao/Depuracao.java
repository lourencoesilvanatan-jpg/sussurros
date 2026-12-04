package com.sussurros.assombracao;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.Properties;

import org.jspecify.annotations.Nullable;

import net.minecraft.server.level.ServerPlayer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

import com.sussurros.Sussurros;

/**
 * Log de decisões do Diretor, gravado em arquivo (nunca no chat). CONTÉM SPOILERS: é para enviar, não para ler.
 *
 * Desde a 0.9.0-alpha30 começa ligado e fica ligado entre uma abertura do jogo e outra: só desliga com
 * {@code /sussurros debug off}, e essa escolha também fica guardada (ver {@link EscolhaDoLog}). Cada abertura de
 * mundo escreve uma linha de cabeçalho com a data, e o arquivo grande demais vira {@code sussurros-debug.anterior.log}.
 *
 * Nada aqui usa números aleatórios (armadilha "RNG" do CLAUDE.md): o log ligado não muda nenhuma decisão.
 */
public final class Depuracao {
	public static boolean ativo = true;

	private Depuracao() {
	}

	/** Lê a escolha guardada e registra o cabeçalho de cada abertura de mundo. Chamado quando o mod carrega. */
	public static void inicializar() {
		ativo = EscolhaDoLog.ligado(lerEscolha());
		ServerLifecycleEvents.SERVER_STARTED.register(server -> aoAbrirMundo());
	}

	public static Path arquivo() {
		return FabricLoader.getInstance().getGameDir().resolve("sussurros-debug.log");
	}

	private static Path arquivoDaEscolha() {
		return FabricLoader.getInstance().getConfigDir().resolve(EscolhaDoLog.ARQUIVO);
	}

	/** Liga ou desliga e guarda a escolha para as próximas aberturas do jogo. É o que o comando usa. */
	public static void definir(boolean ligar) {
		ativo = ligar;
		Path arquivo = arquivoDaEscolha();
		try {
			Files.createDirectories(arquivo.getParent());
			try (OutputStream out = Files.newOutputStream(arquivo)) {
				EscolhaDoLog.paraGuardar(ligar).store(out, "Sussurros: log de decisoes (sussurros-debug.log). true = ligado");
			}
		} catch (IOException ex) {
			Sussurros.LOGGER.warn("Não foi possível gravar {}", EscolhaDoLog.ARQUIVO, ex);
		}
	}

	private static @Nullable Properties lerEscolha() {
		Path arquivo = arquivoDaEscolha();
		if (!Files.exists(arquivo)) {
			return null;
		}
		Properties p = new Properties();
		try (InputStream in = Files.newInputStream(arquivo)) {
			p.load(in);
			return p;
		} catch (IOException | IllegalArgumentException ex) {
			Sussurros.LOGGER.warn("Não foi possível ler {}: o log fica ligado", EscolhaDoLog.ARQUIVO, ex);
			return null;
		}
	}

	/** Uma abertura de mundo: troca de arquivo se o atual estiver grande e escreve o cabeçalho. */
	static void aoAbrirMundo() {
		if (!ativo) {
			return;
		}
		Path arquivo = arquivo();
		try {
			if (Files.exists(arquivo) && EscolhaDoLog.deveGirar(Files.size(arquivo))) {
				Files.move(arquivo, arquivo.resolveSibling(EscolhaDoLog.ANTERIOR), StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException ex) {
			Sussurros.LOGGER.warn("Não foi possível trocar o arquivo do log de depuração", ex);
		}
		String versao = FabricLoader.getInstance().getModContainer(Sussurros.MOD_ID)
				.map(m -> m.getMetadata().getVersion().getFriendlyString())
				.orElse("?");
		escrever(EscolhaDoLog.cabecalho(versao, LocalDateTime.now()));
	}

	public static void log(ServerPlayer p, long seg, String msg) {
		if (!ativo) {
			return;
		}
		escrever("[" + seg + "s][" + p.getName().getString() + "] " + msg);
	}

	private static void escrever(String linha) {
		try {
			Files.writeString(arquivo(), linha + System.lineSeparator(), StandardCharsets.UTF_8,
					StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException ex) {
			Sussurros.LOGGER.warn("Não foi possível escrever o log de depuração", ex);
		}
	}
}
