package com.sussurros.client;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import com.sussurros.Sussurros;
import com.sussurros.rede.PacoteMarca;

/**
 * As duas teclas de quem joga (0.9.0-alpha32): "isso me assustou" (K) e "tá parado" (J). Ficam no menu de controles,
 * numa categoria própria, e podem ser trocadas ali.
 *
 * Apertar só manda a marca ao servidor, que escreve uma linha no log (ver assombracao.Marcas). A única resposta é um
 * "anotado" discreto na barra de ação, para quem apertou saber que pegou: sem som, sem cor, sem nada que pareça parte
 * da assombração.
 */
final class MarcasDoJogador {
	private static final KeyMapping.Category CATEGORIA = KeyMapping.Category.register(Sussurros.id("marcas"));

	private static KeyMapping assustou;
	private static KeyMapping parado;

	private MarcasDoJogador() {
	}

	static void registrar() {
		assustou = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.sussurros.assustou", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, CATEGORIA));
		parado = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.sussurros.parado", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, CATEGORIA));
		ClientTickEvents.END_CLIENT_TICK.register(MarcasDoJogador::tick);
	}

	private static void tick(Minecraft mc) {
		boolean susto = false;
		boolean tedio = false;
		while (assustou.consumeClick()) {
			susto = true;
		}
		while (parado.consumeClick()) {
			tedio = true;
		}
		if (mc.player == null || !ClientPlayNetworking.canSend(PacoteMarca.TIPO)) {
			return;
		}
		if (susto) {
			ClientPlayNetworking.send(new PacoteMarca(PacoteMarca.SUSTO));
		}
		if (tedio) {
			ClientPlayNetworking.send(new PacoteMarca(PacoteMarca.PARADO));
		}
		if (susto || tedio) {
			mc.player.sendOverlayMessage(Component.translatable("message.sussurros.marca.anotada")
					.withStyle(ChatFormatting.DARK_GRAY));
		}
	}
}
