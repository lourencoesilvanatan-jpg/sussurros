package com.sussurros.rede;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import com.sussurros.Sussurros;

/**
 * Uma marca de quem joga (cliente -> servidor): ele apertou "isso me assustou" ou "tá parado". O servidor só
 * escreve uma linha no log de decisões (ver assombracao.Marcas); nada no jogo muda.
 */
public record PacoteMarca(int tipo) implements CustomPacketPayload {
	public static final int SUSTO = 1;
	public static final int PARADO = 2;

	public static final Type<PacoteMarca> TIPO = new Type<>(Sussurros.id("marca"));
	public static final StreamCodec<RegistryFriendlyByteBuf, PacoteMarca> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, PacoteMarca::tipo,
			PacoteMarca::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TIPO;
	}
}
