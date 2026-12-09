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

import com.sussurros.assombracao.Avesso;
import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.Memoria;

/**
 * A virada (0.9.0-alpha35): quando um Véu que fecha leva o jogador para o outro lado. O servidor de teste não
 * carrega a dimensão, então aqui só se conferem as condições, num lugar de verdade: dentro de uma casa de tábuas
 * com cama, no quintal, e com outro jogador ao lado. A troca em si é conferida no teste de cliente.
 */
public class TestesDaVirada {
	@GameTest(maxTicks = 220)
	public void soViraDentroDeCasaSozinhoEDepoisDaPrimeiraIda(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -11200);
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

		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -11200, 0);
		Diretor.esquecer(jogador);
		Diretor.definirFase(jogador, 3);
		Avesso.definirVisitas(jogador, 1);
		Memoria m = Memoria.de(jogador);
		m.set(Memoria.TEM_CAMA, 1);
		m.set(Memoria.CAMA_X, cabeceira.getX());
		m.set(Memoria.CAMA_Y, cabeceira.getY());
		m.set(Memoria.CAMA_Z, cabeceira.getZ());
		m.set("avesso_dia", -100);
		m.salvar();
		BlockPos dentro = canto.offset(4, 1, 4);
		jogador.snapTo(dentro.getX() + 0.5, dentro.getY(), dentro.getZ() + 0.5, 0.0F, 0.0F);
		ServerPlayer[] amigo = new ServerPlayer[1];

		helper.runAfterDelay(50, () -> {
			helper.assertTrue(Avesso.podeVirarParaTeste(jogador), "em casa, debaixo de teto, sozinho, depois da primeira ida: vira");
			// Um amigo ao lado: não vira.
			amigo[0] = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -11200, 0);
			amigo[0].snapTo(dentro.getX() + 1.5, dentro.getY(), dentro.getZ() + 0.5, 0.0F, 0.0F);
		});
		helper.runAfterDelay(70, () -> {
			helper.assertFalse(Avesso.podeVirarParaTeste(jogador), "com outro jogador ao lado, não vira");
			JogadorDeTeste.remover(amigo[0]);
			// Quem nunca foi: não vira (a primeira ida é pela cama).
			Avesso.definirVisitas(jogador, 0);
		});
		helper.runAfterDelay(90, () -> {
			helper.assertFalse(Avesso.podeVirarParaTeste(jogador), "antes da primeira ida, não vira");
			Avesso.definirVisitas(jogador, 1);
			// No quintal, perto da cama mas debaixo do céu: não vira.
			jogador.snapTo(canto.getX() + 9.5, canto.getY() + 1, canto.getZ() + 3.5, 0.0F, 0.0F);
		});
		helper.runAfterDelay(140, () -> {
			helper.assertFalse(Avesso.podeVirarParaTeste(jogador), "no quintal, a céu aberto, não vira");
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
