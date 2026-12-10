package com.sussurros.teste;

import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Avesso;
import com.sussurros.assombracao.Conferir;
import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.Memoria;

/**
 * Conferir (0.9.0-alpha39): com ele longe, uma coisa da casa fica diferente só para ele; o mundo não muda. Deitar
 * sem ir ver marca a noite (depois da primeira ida ao outro lado); ir ver desfaz e não marca.
 */
public class TestesDeConferir {
	private static ServerPlayer montar(GameTestHelper helper, int dz, BlockPos[] cantoSaida) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, dz);
		BlockPos canto = TestesDeAlguem.casinha(level, chao);
		level.setBlock(canto.offset(5, 1, 5), Blocks.TORCH.defaultBlockState(), 2);
		level.setBlock(canto.offset(1, 1, 4), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST), 2);
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, dz, 0);
		Diretor.esquecer(jogador);
		BlockPos cama = canto.offset(2, 1, 2);
		Memoria m = Memoria.de(jogador);
		m.set(Memoria.TEM_CAMA, 1);
		m.set(Memoria.CAMA_X, cama.getX());
		m.set(Memoria.CAMA_Y, cama.getY());
		m.set(Memoria.CAMA_Z, cama.getZ());
		m.salvar();
		// Quarenta blocos ao norte, de costas para a casa.
		jogador.snapTo(cama.getX() + 0.5, cama.getY() + 0.1, cama.getZ() - 40.5, 180.0F, 0.0F);
		cantoSaida[0] = canto;
		return jogador;
	}

	@GameTest(maxTicks = 100)
	public void deitarSemIrVerMarcaANoiteEOMundoNaoMuda(GameTestHelper helper) {
		BlockPos[] canto = new BlockPos[1];
		ServerPlayer jogador = montar(helper, -11800, canto);
		ServerLevel level = helper.getLevel();
		helper.runAfterDelay(20, () -> {
			Map<BlockPos, BlockState> antes = TestesDeAlguem.fotografar(level, canto[0].offset(-1, 0, -1), canto[0].offset(7, 5, 7));
			List<BlockPos> mudou = Conferir.mostrarParaTeste(jogador);
			helper.assertTrue(!mudou.isEmpty() && Conferir.pendenteParaTeste(jogador), "alguma coisa da casa deveria ficar diferente");
			helper.assertTrue(Conferir.miragensParaTeste(jogador) == mudou.size(), "e é miragem, só para ele");
			for (Map.Entry<BlockPos, BlockState> b : antes.entrySet()) {
				helper.assertTrue(level.getBlockState(b.getKey()).equals(b.getValue()), "o mundo não muda: " + b.getKey().subtract(canto[0]).toShortString());
			}
			Avesso.definirVisitas(jogador, 0);
			helper.assertFalse(Conferir.aoDeitarParaTeste(jogador), "antes da primeira ida, deitar não marca");
			helper.assertTrue(Conferir.miragensParaTeste(jogador) == 0 && !Conferir.pendenteParaTeste(jogador), "deitou: a diferença acaba");
			Conferir.mostrarParaTeste(jogador);
			Avesso.definirVisitas(jogador, 1);
			helper.assertTrue(Conferir.aoDeitarParaTeste(jogador), "depois da primeira ida, deitar sem ir ver marca a noite");
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 120)
	public void irVerDesfazENaoMarca(GameTestHelper helper) {
		BlockPos[] canto = new BlockPos[1];
		ServerPlayer jogador = montar(helper, -11900, canto);
		BlockPos[] alvo = new BlockPos[1];
		helper.runAfterDelay(20, () -> {
			Avesso.definirVisitas(jogador, 2);
			List<BlockPos> mudou = Conferir.mostrarParaTeste(jogador);
			helper.assertTrue(!mudou.isEmpty(), "alguma coisa deveria ficar diferente");
			alvo[0] = mudou.get(0);
			// Ele volta e vai até ela.
			jogador.snapTo(alvo[0].getX() + 0.5, canto[0].getY() + 1.1, alvo[0].getZ() + 0.5, 0.0F, 0.0F);
		});
		helper.runAfterDelay(70, () -> {
			helper.assertFalse(Conferir.pendenteParaTeste(jogador), "foi ver: não há mais o que ver");
			helper.assertTrue(Conferir.miragensParaTeste(jogador) == 0, "e a miragem se desfez");
			helper.assertFalse(Conferir.aoDeitarParaTeste(jogador), "quem foi ver dorme na própria cama");
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
