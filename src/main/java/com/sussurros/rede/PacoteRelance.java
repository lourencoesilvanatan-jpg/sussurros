package com.sussurros.rede;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import com.sussurros.Sussurros;

/**
 * O que o cliente fez com o relance armado (cliente -> servidor, 0.9.0-alpha41): mostrou a figura, ou a janela
 * passou sem o jogador virar depressa. O servidor só guarda para o log, a memória e o respiro (ver
 * assombracao.Relance).
 */
public record PacoteRelance(int resultado) implements CustomPacketPayload {
	public static final int MOSTRADO = 1;
	public static final int EXPIROU = 2;

	public static final Type<PacoteRelance> TIPO = new Type<>(Sussurros.id("relance"));
	public static final StreamCodec<RegistryFriendlyByteBuf, PacoteRelance> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, PacoteRelance::resultado,
			PacoteRelance::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TIPO;
	}
}
