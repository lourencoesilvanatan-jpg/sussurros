package com.sussurros.teste;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Bichos;
import com.sussurros.assombracao.Diretor;

/**
 * Os bichos que ficam estranhos (0.9.0-alpha47): o cercado arrumado, e um deles dentro da casa. Arrumar é chamado
 * direto (o mundo de teste não tem manhã própria); quando arruma, é o JUnit.
 */
public class TestesDosBichos {
	/** Um chão de pedra liso, com ar em cima: o mundo de teste não é plano. */
	private static void piso(ServerLevel level, BlockPos de, BlockPos ate) {
		for (int x = de.getX(); x <= ate.getX(); x++) {
			for (int z = de.getZ(); z <= ate.getZ(); z++) {
				level.setBlock(new BlockPos(x, de.getY() - 1, z), Blocks.STONE.defaultBlockState(), 2);
				for (int y = 0; y < 6; y++) {
					level.setBlock(new BlockPos(x, de.getY() + y, z), Blocks.AIR.defaultBlockState(), 2);
				}
			}
		}
	}

	/** Uma cerca em volta de um quadrado de `lado` por `lado` (por dentro), a partir de `canto`. */
	private static void cercado(ServerLevel level, BlockPos canto, int lado) {
		for (int i = 0; i <= lado + 1; i++) {
			level.setBlock(canto.offset(i, 0, 0), Blocks.OAK_FENCE.defaultBlockState(), 3);
			level.setBlock(canto.offset(i, 0, lado + 1), Blocks.OAK_FENCE.defaultBlockState(), 3);
			level.setBlock(canto.offset(0, 0, i), Blocks.OAK_FENCE.defaultBlockState(), 3);
			level.setBlock(canto.offset(lado + 1, 0, i), Blocks.OAK_FENCE.defaultBlockState(), 3);
		}
	}

	private static BlockPos cama(ServerLevel level, BlockPos cabeceira) {
		BlockState cama = Blocks.BED.pick(DyeColor.WHITE).defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH);
		level.setBlock(cabeceira, cama.setValue(BedBlock.PART, BedPart.HEAD), 2);
		level.setBlock(cabeceira.north(), cama.setValue(BedBlock.PART, BedPart.FOOT), 2);
		return cabeceira;
	}

	private static Animal vaca(ServerLevel level, BlockPos onde) {
		Animal v = EntityTypes.COW.create(level, EntitySpawnReason.COMMAND);
		v.snapTo(onde.getX() + 0.5, onde.getY(), onde.getZ() + 0.5, 0.0F, 0.0F);
		level.addFreshEntity(v);
		return v;
	}

	@GameTest(maxTicks = 160)
	public void oCercadoAmanheceArrumado(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -13500);
		BlockPos o = chao.offset(-16, 0, -3);
		piso(level, o.offset(-10, 0, -2), o.offset(9, 0, 9));
		BlockPos camaPos = cama(level, o.offset(-8, 0, 4));
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -13500, 0);
		Diretor.esquecer(jogador);
		List<Animal> vacas = new ArrayList<>();
		vacas.add(vaca(level, o.offset(3, 0, 3)));
		vacas.add(vaca(level, o.offset(4, 0, 5)));
		vacas.add(vaca(level, o.offset(5, 0, 2)));
		helper.runAfterDelay(5, () -> {
			helper.assertFalse(Bichos.arrumarParaTeste(jogador, camaPos, Bichos.Forma.LADO), "sem cerca, não há cercado");
			cercado(level, o, 5);
		});
		helper.runAfterDelay(10, () -> {
			helper.assertTrue(Bichos.arrumarParaTeste(jogador, camaPos, Bichos.Forma.LADO), "o cercado deveria ser achado");
			for (Animal v : vacas) {
				helper.assertTrue(Bichos.paradoParaTeste(v), "parada");
				helper.assertTrue(v.getX() < o.getX() + 3.0 && v.getX() > o.getX() + 0.9,
						"do lado do cercado mais perto da cama, dentro da cerca: x=" + (v.getX() - o.getX()));
			}
			// Ele chega perto: elas voltam a andar.
			jogador.snapTo(vacas.get(0).getX() + 3, vacas.get(0).getY(), vacas.get(0).getZ(), 0.0F, 0.0F);
		});
		helper.runAfterDelay(30, () -> {
			for (Animal v : vacas) {
				helper.assertFalse(Bichos.paradoParaTeste(v) || v.isNoAi(), "com ele perto, voltou a andar");
			}
			helper.assertTrue(Bichos.arrumarParaTeste(jogador, camaPos, Bichos.Forma.FILA), "de novo, em fila");
			boolean mesmoX = true;
			boolean mesmoZ = true;
			for (Animal v : vacas) {
				mesmoX &= v.getBlockX() == vacas.get(0).getBlockX();
				mesmoZ &= v.getBlockZ() == vacas.get(0).getBlockZ();
				helper.assertTrue(v.getX() > o.getX() + 0.9 && v.getX() < o.getX() + 6.1 && v.getZ() > o.getZ() + 0.9 && v.getZ() < o.getZ() + 6.1,
						"dentro da cerca");
			}
			helper.assertTrue(mesmoX || mesmoZ, "numa linha reta");
			for (Animal v : vacas) {
				v.discard();
			}
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void umDelesDentroDaCasaSemMexerEmNada(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -13600);
		BlockPos h = chao.offset(-24, 0, -4);
		piso(level, h.offset(-1, 0, -3), h.offset(20, 0, 10));
		// A casinha: paredes de tábua de três de altura, teto, uma porta no lado norte.
		for (int x = 0; x <= 8; x++) {
			for (int z = 0; z <= 8; z++) {
				level.setBlock(h.offset(x, 3, z), Blocks.OAK_PLANKS.defaultBlockState(), 2);
				if (x == 0 || x == 8 || z == 0 || z == 8) {
					for (int y = 0; y < 3; y++) {
						level.setBlock(h.offset(x, y, z), Blocks.OAK_PLANKS.defaultBlockState(), 2);
					}
				}
			}
		}
		BlockState porta = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH);
		level.setBlock(h.offset(4, 0, 0), porta.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER), 2);
		level.setBlock(h.offset(4, 1, 0), porta.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
		BlockPos camaPos = cama(level, h.offset(4, 0, 7));
		BlockPos pen = h.offset(12, 0, 0);
		cercado(level, pen, 4);
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -13600, 0);
		Diretor.esquecer(jogador);
		List<Animal> vacas = new ArrayList<>();
		vacas.add(vaca(level, pen.offset(2, 0, 2)));
		vacas.add(vaca(level, pen.offset(3, 0, 3)));
		Map<BlockPos, BlockState> casa = new HashMap<>();
		helper.runAfterDelay(10, () -> {
			for (int x = 0; x <= 8; x++) {
				for (int y = 0; y <= 3; y++) {
					for (int z = 0; z <= 8; z++) {
						casa.put(h.offset(x, y, z), level.getBlockState(h.offset(x, y, z)));
					}
				}
			}
			jogador.lookAt(EntityAnchorArgument.Anchor.EYES, jogador.getEyePosition().add(20, 0, 0));
			helper.assertTrue(Bichos.arrumarParaTeste(jogador, camaPos, Bichos.Forma.DENTRO), "o cercado deveria ser achado");
			Animal dentro = null;
			for (Animal v : vacas) {
				if (v.getX() > h.getX() + 0.9 && v.getX() < h.getX() + 8.1 && v.getZ() > h.getZ() + 0.9 && v.getZ() < h.getZ() + 8.1) {
					dentro = v;
				}
			}
			helper.assertTrue(dentro != null, "uma delas dentro da casa");
			double d = Math.sqrt(dentro.blockPosition().distSqr(camaPos));
			helper.assertTrue(d >= 2.9 && d <= 5.6, "no meio do cômodo, longe da cama: " + d);
			helper.assertTrue(dentro.blockPosition().distSqr(h.offset(4, 0, 0)) > 4, "longe da porta");
			helper.assertTrue(Diretor.livre(level, dentro.blockPosition()) && Diretor.livre(level, dentro.blockPosition().above()),
					"nunca dentro de um bloco");
			for (Map.Entry<BlockPos, BlockState> b : casa.entrySet()) {
				helper.assertTrue(level.getBlockState(b.getKey()).equals(b.getValue()), "nada da casa mudou: " + b.getKey());
			}
			for (Animal v : vacas) {
				v.discard();
			}
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
