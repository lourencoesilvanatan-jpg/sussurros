package com.sussurros.client;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import com.sussurros.assombracao.Relance;
import com.sussurros.entidade.HospedeEntity;
import com.sussurros.rede.PacoteRelance;
import com.sussurros.registro.ModEntidades;

/**
 * O relance colado, do lado de quem joga (0.9.0-alpha41; a regra está em assombracao.Relance).
 *
 * Armado pelo servidor, fica de olho no giro da câmera. Quando ele vira depressa para um lado, a criatura aparece a
 * dois ou três blocos, um pouco à frente de onde a câmera está indo, olhando para ele, e some de uma vez, sem
 * dissolver, nove ticks depois. Ela só existe aqui: é uma entidade posta no mundo do cliente com um número que o
 * servidor nunca usa, então ninguém mais a vê e nada nela anda, bate ou é salvo.
 *
 * Tem de ser aqui, e não no servidor: lá a rotação do jogador chega atrasada, e a figura chegaria depois do giro.
 */
final class RelanceCliente {
	/** Número da entidade no mundo do cliente: negativo e longe de tudo o que o servidor manda. */
	private static final int ID = -0x5E_55_00;

	private static int armadoRestante;
	private static final float[] GIROS = new float[3];
	private static float yawAnterior;
	private static boolean temYaw;
	@Nullable
	private static HospedeEntity figura;
	private static int figuraRestante;
	private static int vezes;

	private RelanceCliente() {
	}

	static void armar(int duracao) {
		armadoRestante = Math.max(1, duracao);
	}

	static void zerar() {
		armadoRestante = 0;
		temYaw = false;
		tirarFigura(Minecraft.getInstance().level);
	}

	static void tick(Minecraft mc) {
		LocalPlayer jogador = mc.player;
		ClientLevel level = mc.level;
		if (jogador == null || level == null) {
			figura = null;
			return;
		}
		if (figura != null && (figura.level() != level || --figuraRestante <= 0)) {
			tirarFigura(level);
		}

		float yaw = jogador.getYRot();
		float giro = temYaw ? Mth.wrapDegrees(yaw - yawAnterior) : 0;
		yawAnterior = yaw;
		temYaw = true;
		GIROS[0] = GIROS[1];
		GIROS[1] = GIROS[2];
		GIROS[2] = giro;

		if (armadoRestante <= 0) {
			return;
		}
		if (--armadoRestante == 0) {
			enviar(PacoteRelance.EXPIROU);
			return;
		}
		if (mc.gui.screen() != null || !Relance.giroRapido(GIROS)) {
			return;
		}
		float angulo = Relance.anguloDaFigura(yaw, GIROS);
		if (mostrar(level, jogador, angulo)) {
			armadoRestante = 0;
			enviar(PacoteRelance.MOSTRADO);
		}
	}

	private static boolean mostrar(ClientLevel level, LocalPlayer jogador, float angulo) {
		double rad = Math.toRadians(angulo);
		double dx = -Math.sin(rad);
		double dz = Math.cos(rad);
		for (double dist : Relance.DISTANCIAS) {
			double x = jogador.getX() + dx * dist;
			double z = jogador.getZ() + dz * dist;
			BlockPos pes = lugar(level, BlockPos.containing(x, jogador.getY(), z));
			if (pes == null || !linhaLivre(level, jogador, new Vec3(x, pes.getY() + 1.2, z))) {
				continue;
			}
			HospedeEntity h = new HospedeEntity(ModEntidades.HOSPEDE, level);
			h.setId(ID - (vezes++ & 0xFF));
			float olhar = (float) (Mth.atan2(jogador.getZ() - z, jogador.getX() - x) * Mth.RAD_TO_DEG) - 90.0F;
			h.snapTo(x, pes.getY(), z, olhar, 0.0F);
			h.setYHeadRot(olhar);
			h.yHeadRotO = olhar;
			h.setYBodyRot(olhar);
			h.yBodyRotO = olhar;
			h.prepararFiguraDoCliente(vezes);
			h.definirAbaixado(!livre(level, pes.above(2)));
			tirarFigura(level);
			level.addEntity(h);
			figura = h;
			figuraRestante = Relance.TICKS_NA_TELA;
			return true;
		}
		return false;
	}

	/** Dois blocos livres em cima de chão firme, no andar dele, um acima ou um abaixo. */
	@Nullable
	private static BlockPos lugar(ClientLevel level, BlockPos perto) {
		for (int dy : new int[] {0, 1, -1}) {
			BlockPos pes = perto.above(dy);
			if (livre(level, pes) && livre(level, pes.above()) && level.getBlockState(pes.below()).isFaceSturdy(level, pes.below(), Direction.UP)) {
				return pes;
			}
		}
		return null;
	}

	private static boolean livre(ClientLevel level, BlockPos pos) {
		return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
	}

	/** Do olho dele até o peito da figura, sem bloco no meio: atrás de uma parede ele não estaria "colado". */
	private static boolean linhaLivre(ClientLevel level, LocalPlayer jogador, Vec3 peito) {
		Vec3 olho = jogador.getEyePosition();
		int passos = 8;
		for (int i = 1; i < passos; i++) {
			Vec3 ponto = olho.lerp(peito, i / (double) passos);
			if (!livre(level, BlockPos.containing(ponto))) {
				return false;
			}
		}
		return true;
	}

	private static void tirarFigura(@Nullable ClientLevel level) {
		if (figura != null && level != null && figura.level() == level) {
			level.removeEntity(figura.getId(), Entity.RemovalReason.DISCARDED);
		}
		figura = null;
		figuraRestante = 0;
	}

	private static void enviar(int resultado) {
		if (ClientPlayNetworking.canSend(PacoteRelance.TIPO)) {
			ClientPlayNetworking.send(new PacoteRelance(resultado));
		}
	}
}
