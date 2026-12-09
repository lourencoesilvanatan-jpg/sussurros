package com.sussurros.teste;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Avesso;
import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.Memoria;
import com.sussurros.assombracao.OQueFica;

/**
 * O que fica (0.9.0-alpha37): na volta do outro lado, uma coisa pequena dentro da casa. A casinha é a mesma do
 * teste do `AlguemEsteveAqui` e é comparada bloco por bloco: só muda o vazio onde a coisa foi posta.
 */
public class TestesDoQueFica {
	@GameTest(maxTicks = 200)
	public void dentroDeCasaSoAcrescentaNoVazio(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -11500);
		BlockPos canto = TestesDeAlguem.casinha(level, chao);
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -11500, 0);
		Diretor.esquecer(jogador);
		BlockPos cama = canto.offset(2, 1, 2);
		Memoria m = Memoria.de(jogador);
		m.set(Memoria.TEM_CAMA, 1);
		m.set(Memoria.CAMA_X, cama.getX());
		m.set(Memoria.CAMA_Y, cama.getY());
		m.set(Memoria.CAMA_Z, cama.getZ());
		m.salvar();
		// Lá fora, longe e de costas, como na volta pela porta.
		jogador.snapTo(cama.getX() + 0.5, cama.getY() + 0.1, cama.getZ() - 40.5, 180.0F, 0.0F);
		helper.runAfterDelay(20, () -> {
			Avesso.definirVisitas(jogador, 1);
			helper.assertTrue(OQueFica.naVoltaParaTeste(jogador) == null, "a primeira visita fica limpa");
			Avesso.definirVisitas(jogador, 2);
			Map<BlockPos, BlockState> antes = TestesDeAlguem.fotografar(level, canto.offset(-2, -1, -2), canto.offset(8, 6, 8));
			BlockPos[] postas = new BlockPos[3];
			for (int i = 0; i < 3; i++) {
				postas[i] = OQueFica.naVoltaParaTeste(jogador);
				helper.assertTrue(postas[i] != null, "deveria caber a coisa " + (i + 1));
			}
			helper.assertTrue(level.getBlockState(postas[0]).is(Blocks.CANDLE), "a primeira é a vela: " + level.getBlockState(postas[0]));
			helper.assertTrue(level.getBlockState(postas[1]).is(Blocks.POTTED_DEAD_BUSH), "a segunda, o vaso: " + level.getBlockState(postas[1]));
			helper.assertTrue(level.getBlockState(postas[2]).is(Blocks.CANDLE), "e de novo a vela");
			for (BlockPos p : postas) {
				int x = p.getX() - canto.getX();
				int z = p.getZ() - canto.getZ();
				helper.assertTrue(x > 0 && x < 6 && z > 0 && z < 6 && !level.canSeeSky(p), "dentro da casa, debaixo do teto: " + p.subtract(canto).toShortString());
				helper.assertTrue(level.getBlockState(p.below()).is(Blocks.OAK_PLANKS), "sobre o chão de tábua");
				for (BlockPos v : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 1, 1))) {
					helper.assertFalse(level.getBlockState(v).getBlock() instanceof DoorBlock, "longe da porta");
				}
			}
			helper.assertTrue(OQueFica.naVoltaParaTeste(jogador) == null, "com três de pé, nenhuma a mais");
			for (Map.Entry<BlockPos, BlockState> b : antes.entrySet()) {
				BlockPos pos = b.getKey();
				if (pos.equals(postas[0]) || pos.equals(postas[1]) || pos.equals(postas[2])) {
					helper.assertTrue(b.getValue().isAir(), "só onde era vazio");
					continue;
				}
				helper.assertTrue(level.getBlockState(pos).equals(b.getValue()),
						"nada da casa pode mudar: " + pos.subtract(canto).toShortString() + " era " + b.getValue() + " e é " + level.getBlockState(pos));
			}
			// Ele tira uma com a mão: cabe outra.
			level.destroyBlock(postas[1], true);
			helper.assertTrue(OQueFica.naVoltaParaTeste(jogador) != null, "tirada uma, cabe outra");
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void comEleDentroOlhandoNadaAparece(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -11600);
		BlockPos canto = TestesDeAlguem.casinha(level, chao);
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -11600, 0);
		Diretor.esquecer(jogador);
		BlockPos cama = canto.offset(2, 1, 2);
		Memoria m = Memoria.de(jogador);
		m.set(Memoria.TEM_CAMA, 1);
		m.set(Memoria.CAMA_X, cama.getX());
		m.set(Memoria.CAMA_Y, cama.getY());
		m.set(Memoria.CAMA_Z, cama.getZ());
		m.salvar();
		// No canto de dentro, de frente para a casa inteira: tudo o que serve está à vista dele.
		jogador.snapTo(canto.getX() + 5.5, canto.getY() + 1, canto.getZ() + 5.5, 135.0F, 10.0F);
		jogador.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,
				new net.minecraft.world.phys.Vec3(canto.getX() + 1, canto.getY() + 1, canto.getZ() + 1));
		helper.runAfterDelay(20, () -> {
			Avesso.definirVisitas(jogador, 3);
			Map<BlockPos, BlockState> antes = TestesDeAlguem.fotografar(level, canto.offset(-1, -1, -1), canto.offset(7, 5, 7));
			BlockPos posta = OQueFica.naVoltaParaTeste(jogador);
			for (Map.Entry<BlockPos, BlockState> b : antes.entrySet()) {
				if (!b.getKey().equals(posta)) {
					helper.assertTrue(level.getBlockState(b.getKey()).equals(b.getValue()), "nada mais muda");
				}
			}
			if (posta != null) {
				// Só pode ter ido para onde ele não enxerga (atrás dele ou atrás da cama).
				helper.assertFalse(level.clip(new net.minecraft.world.level.ClipContext(jogador.getEyePosition(),
						net.minecraft.world.phys.Vec3.atCenterOf(posta), net.minecraft.world.level.ClipContext.Block.VISUAL,
						net.minecraft.world.level.ClipContext.Fluid.NONE, jogador)).getType() == net.minecraft.world.phys.HitResult.Type.MISS,
						"nunca à vista: " + posta.subtract(canto).toShortString());
			}
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
