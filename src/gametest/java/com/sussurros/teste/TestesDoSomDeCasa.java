package com.sussurros.teste;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.Memoria;
import com.sussurros.rede.PacoteSentidos;

/**
 * O som de casa (0.9.0-alpha34): o servidor manda o cliente tocá-lo quando o jogador está em casa, de noite,
 * debaixo de teto e com luz acesa. Os testes não mudam a hora do mundo (derrubaria os vizinhos): a noite é
 * passada direto para a conta dos sentidos.
 */
public class TestesDoSomDeCasa {
	@GameTest(maxTicks = 200)
	public void emCasaDeNoiteComLuzOSomDeCasaToca(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -11100);
		BlockPos canto = chao.below();
		for (BlockPos pos : BlockPos.betweenClosed(canto, canto.offset(6, 4, 6))) {
			int x = pos.getX() - canto.getX();
			int y = pos.getY() - canto.getY();
			int z = pos.getZ() - canto.getZ();
			boolean borda = x == 0 || x == 6 || z == 0 || z == 6;
			level.setBlock(pos, y == 0 || y == 4 || borda ? Blocks.OAK_PLANKS.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
		}
		BlockState cama = Blocks.BED.pick(DyeColor.RED).defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH);
		BlockPos cabeceira = canto.offset(2, 1, 2);
		level.setBlock(cabeceira, cama.setValue(BedBlock.PART, BedPart.HEAD), 2);
		level.setBlock(canto.offset(2, 1, 3), cama.setValue(BedBlock.PART, BedPart.FOOT), 2);
		BlockPos tocha = canto.offset(4, 1, 2);
		level.setBlock(tocha, Blocks.TORCH.defaultBlockState(), 3);

		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -11100, 0);
		Diretor.esquecer(jogador);
		Memoria m = Memoria.de(jogador);
		m.set(Memoria.TEM_CAMA, 1);
		m.set(Memoria.CAMA_X, cabeceira.getX());
		m.set(Memoria.CAMA_Y, cabeceira.getY());
		m.set(Memoria.CAMA_Z, cabeceira.getZ());
		m.salvar();
		BlockPos dentro = canto.offset(4, 1, 4);
		jogador.snapTo(dentro.getX() + 0.5, dentro.getY(), dentro.getZ() + 0.5, 0.0F, 0.0F);

		helper.runAfterDelay(60, () -> {
			PacoteSentidos noite = Diretor.sentidosParaTeste(jogador, true);
			helper.assertTrue((noite.flags() & PacoteSentidos.FLAG_CASA) != 0,
					"em casa, de noite, com a tocha acesa, o som de casa deveria tocar: flags=" + noite.flags());
			PacoteSentidos dia = Diretor.sentidosParaTeste(jogador, false);
			helper.assertTrue((dia.flags() & PacoteSentidos.FLAG_CASA) == 0, "de dia, não: flags=" + dia.flags());
			level.setBlock(tocha, Blocks.AIR.defaultBlockState(), 3);
		});
		helper.runAfterDelay(100, () -> {
			PacoteSentidos escuro = Diretor.sentidosParaTeste(jogador, true);
			helper.assertTrue((escuro.flags() & PacoteSentidos.FLAG_CASA) == 0,
					"com a luz apagada, não: flags=" + escuro.flags());
			level.setBlock(tocha, Blocks.TORCH.defaultBlockState(), 3);
			// Fora de casa, mas ainda perto da cama: debaixo do céu, no quintal.
			jogador.snapTo(canto.getX() + 9.5, canto.getY() + 1, canto.getZ() + 3.5, 0.0F, 0.0F);
		});
		helper.runAfterDelay(140, () -> {
			PacoteSentidos quintal = Diretor.sentidosParaTeste(jogador, true);
			helper.assertTrue((quintal.flags() & PacoteSentidos.FLAG_CASA) == 0,
					"no quintal, a céu aberto, não: flags=" + quintal.flags());
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
