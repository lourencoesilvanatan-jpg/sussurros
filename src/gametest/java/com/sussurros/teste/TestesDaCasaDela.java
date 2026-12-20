package com.sussurros.teste;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Avesso;
import com.sussurros.assombracao.BichoQueSegue;
import com.sussurros.assombracao.Casa;
import com.sussurros.assombracao.CasaDela;
import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.Ocupado;
import com.sussurros.entidade.HospedeEntity;

/** A casa é dela (0.9.0-alpha50): o bloco da casa que não quebra, e a segunda tentativa que sempre quebra. */
public class TestesDaCasaDela {
	@GameTest(maxTicks = 100)
	public void aCasaNaoDeixaEASegundaDeixa(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 0, -13900);
		BlockPos cabeceira = chao.offset(3, 0, 0);
		BlockState cama = Blocks.BED.pick(DyeColor.WHITE).defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH);
		level.setBlock(cabeceira, cama.setValue(BedBlock.PART, BedPart.HEAD), 2);
		level.setBlock(cabeceira.north(), cama.setValue(BedBlock.PART, BedPart.FOOT), 2);
		BlockPos parede = chao.offset(5, 0, 2);
		level.setBlock(parede, Blocks.OAK_PLANKS.defaultBlockState(), 2);
		BlockPos terra = chao.offset(5, -1, -2);
		level.setBlock(terra, Blocks.DIRT.defaultBlockState(), 2);
		BlockPos longe = chao.offset(18, 0, 0);
		level.setBlock(longe, Blocks.OAK_PLANKS.defaultBlockState(), 2);

		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 0, -13900, 0);
		Diretor.esquecer(jogador);
		CasaDela.esquecerParaTeste(jogador);
		Casa.dormiuParaTeste(jogador, cabeceira, 1);
		Diretor.definirFase(jogador, 2);
		Avesso.definirVisitas(jogador, 1);
		CasaDela.vistaAgoraParaTeste(jogador);
		helper.assertFalse(CasaDela.negaParaTeste(jogador, parede), "na fase 2 a casa ainda é dele");
		Diretor.definirFase(jogador, 3);
		Avesso.definirVisitas(jogador, 0);
		helper.assertFalse(CasaDela.negaParaTeste(jogador, parede), "antes da primeira ida ao outro lado, não");
		Avesso.definirVisitas(jogador, 1);

		helper.assertTrue(CasaDela.negaParaTeste(jogador, parede), "com ela vista há pouco, a parede não deveria quebrar");
		helper.assertFalse(CasaDela.negaParaTeste(jogador, parede), "a segunda tentativa sempre quebra");
		helper.assertFalse(CasaDela.negaParaTeste(jogador, terra), "terra não é da casa");
		helper.assertFalse(CasaDela.negaParaTeste(jogador, longe), "a dezoito blocos da cama não é da casa");
		helper.assertFalse(CasaDela.negaParaTeste(jogador, cabeceira), "a cama nunca");
		helper.assertTrue(level.getBlockState(parede).is(Blocks.OAK_PLANKS), "a parede continua lá");
		JogadorDeTeste.remover(jogador);
		helper.succeed();
	}

	/** Ela olha a casa (alpha50, OLHA): de pé lá fora, longe da cama, fora da tela, virada para a casa. */
	@GameTest(maxTicks = 120)
	public void elaOlhaACasaDeLonge(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 0, -14000);
		BlockPos cabeceira = chao.offset(2, 0, 0);
		BlockState cama = Blocks.BED.pick(DyeColor.WHITE).defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH);
		level.setBlock(cabeceira, cama.setValue(BedBlock.PART, BedPart.HEAD), 2);
		level.setBlock(cabeceira.north(), cama.setValue(BedBlock.PART, BedPart.FOOT), 2);
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 0, -14000, 0);
		Diretor.esquecer(jogador);
		Casa.dormiuParaTeste(jogador, cabeceira, 1);
		helper.runAfterDelay(5, () -> {
			helper.assertTrue(Ocupado.olhaParaTeste(jogador), "deveria achar lugar lá fora");
			HospedeEntity h = Ocupado.criaturaParaTeste(jogador);
			helper.assertTrue(h != null, "a criatura deveria estar lá");
			double daCama = Math.sqrt(h.blockPosition().distSqr(cabeceira));
			helper.assertTrue(daCama >= 15 && daCama <= 52, "longe da cama, mas não demais: " + daCama);
			helper.assertTrue(Ocupado.emCursoParaTeste(jogador) == Ocupado.Tipo.OLHA, "o tipo deveria ser OLHA");
			helper.assertFalse(Ocupado.naTelaParaTeste(jogador, h.blockPosition()), "nunca nasce na tela");
		});
		helper.runAfterDelay(15, () -> {
			HospedeEntity h = Ocupado.criaturaParaTeste(jogador);
			if (h != null) {
				h.discard();
			}
			Diretor.esquecer(jogador);
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}

	/** O bicho que segue (alpha50): olhado, para e encara; fora da tela, anda de novo. */
	@GameTest(maxTicks = 80)
	public void oBichoParaQuandoOlhado(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 0, -14100, 0);
		Diretor.esquecer(jogador);
		jogador.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, jogador.position().add(0, 1.6, 10));
		Animal vaca = EntityTypes.COW.create(level, EntitySpawnReason.COMMAND);
		vaca.snapTo(jogador.getX(), jogador.getY(), jogador.getZ() + 9, 0.0F, 0.0F);
		level.addFreshEntity(vaca);
		helper.runAfterDelay(5, () -> {
			helper.assertTrue(BichoQueSegue.comecarParaTeste(jogador, 1) == 1, "a vaca deveria começar a seguir");
			helper.assertTrue(BichoQueSegue.seguindoParaTeste(vaca), "a vaca deveria estar seguindo");
			BichoQueSegue.tickParaTeste(jogador);
			helper.assertTrue(vaca.isNoAi(), "olhada, ela para");
			vaca.snapTo(jogador.getX(), jogador.getY(), jogador.getZ() - 9, 0.0F, 0.0F);
		});
		helper.runAfterDelay(8, () -> {
			BichoQueSegue.tickParaTeste(jogador);
			helper.assertFalse(vaca.isNoAi(), "fora da tela, ela anda de novo");
			vaca.discard();
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
