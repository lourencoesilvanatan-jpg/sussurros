package com.sussurros.teste;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Avesso;
import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.Levado;

/**
 * O que ele leva (0.9.0-alpha36). O servidor de teste não carrega o outro lado, então a coisa é posta e achada
 * aqui mesmo; a parte que só existe lá (a cópia do baú) é conferida pela conta do JUnit e pelo teste de cliente
 * da virada, que já atravessa.
 */
public class TestesDoLevado {
	@GameTest(maxTicks = 200)
	public void levaUmaPilhaComumDoBauMaisAbertoEDevolveQuandoAcha(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -11300);
		BlockPos bau = chao.offset(2, 0, 0);
		BlockPos outro = chao.offset(-2, 0, 0);
		level.setBlockAndUpdate(bau, Blocks.CHEST.defaultBlockState());
		level.setBlockAndUpdate(outro, Blocks.CHEST.defaultBlockState());
		Container c = (Container) level.getBlockEntity(bau);
		c.setItem(0, new ItemStack(Items.TORCH, 32));
		c.setItem(1, new ItemStack(Items.TORCH, 32));
		c.setItem(2, new ItemStack(Items.DIAMOND, 5));
		c.setItem(3, new ItemStack(Items.IRON_SWORD));
		Container o = (Container) level.getBlockEntity(outro);
		o.setItem(0, new ItemStack(Items.BREAD, 20));

		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -11300, 0);
		Diretor.esquecer(jogador);
		Levado.anotarBauParaTeste(jogador, bau, 3);
		Levado.anotarBauParaTeste(jogador, outro, 1);

		helper.runAfterDelay(20, () -> {
			// Depois da primeira volta, nada.
			Avesso.definirVisitas(jogador, 1);
			helper.assertValueEqual(Levado.naVoltaParaTeste(jogador, chao), "nada", "a primeira visita fica limpa");
			// Depois da segunda, uma pilha de tochas do baú mais aberto.
			Avesso.definirVisitas(jogador, 2);
			String levou = Levado.naVoltaParaTeste(jogador, chao);
			helper.assertValueEqual(levou, "minecraft:torch x32", "deveria levar uma das pilhas de tochas inteira");
			int tochas = 0;
			for (int i = 0; i < c.getContainerSize(); i++) {
				if (c.getItem(i).is(Items.TORCH)) {
					tochas += c.getItem(i).getCount();
				}
			}
			helper.assertValueEqual(tochas, 32, "sobra a outra pilha");
			helper.assertTrue(c.getItem(2).is(Items.DIAMOND) && c.getItem(2).getCount() == 5, "os diamantes ficam");
			helper.assertTrue(c.getItem(3).is(Items.IRON_SWORD), "a espada fica");
			helper.assertValueEqual(o.getItem(0).getCount(), 20, "o outro baú (menos aberto) fica como está");
			helper.assertValueEqual(Levado.naVoltaParaTeste(jogador, chao), "nada", "um de cada vez");
			helper.assertValueEqual(Levado.esperandoParaTeste(jogador), "minecraft:torch x32", "fica guardado");
		});
		Vec3[] posto = new Vec3[1];
		helper.runAfterDelay(40, () -> {
			posto[0] = Levado.mostrarParaTeste(jogador, chao, 2);
			helper.assertTrue(posto[0] != null, "deveria pôr a coisa em cima do baú");
		});
		helper.runAfterDelay(50, () -> {
			int exibicoes = level.getEntitiesOfClass(Display.ItemDisplay.class, AABB.ofSize(posto[0], 2, 2, 2),
					d -> d.entityTags().contains("sussurros_levado")).size();
			helper.assertValueEqual(exibicoes, 1, "uma exibição em cima do baú");
			jogador.snapTo(posto[0].x + 8, chao.getY(), posto[0].z, 0.0F, 0.0F);
			helper.assertFalse(Levado.conferirAchadoParaTeste(jogador, posto[0]), "de longe, não pega");
			jogador.snapTo(posto[0].x, chao.getY(), posto[0].z + 1.2, 0.0F, 0.0F);
			helper.assertTrue(Levado.conferirAchadoParaTeste(jogador, posto[0]), "perto, pega");
			helper.assertValueEqual(jogador.getInventory().countItem(Items.TORCH), 32, "as tochas voltam para ele");
			helper.assertTrue(Levado.esperandoParaTeste(jogador) == null, "nada mais esperando");
		});
		helper.runAfterDelay(60, () -> {
			int exibicoes = level.getEntitiesOfClass(Display.ItemDisplay.class, AABB.ofSize(posto[0], 2, 2, 2),
					d -> d.entityTags().contains("sussurros_levado")).size();
			helper.assertValueEqual(exibicoes, 0, "a exibição sai");
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void sendoAUnicaPilhaVaiAMetade(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -11400);
		BlockPos barril = chao.offset(2, 0, 0);
		level.setBlockAndUpdate(barril, Blocks.BARREL.defaultBlockState());
		Container c = (Container) level.getBlockEntity(barril);
		c.setItem(4, new ItemStack(Items.BREAD, 10));
		c.setItem(5, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 3));
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -11400, 0);
		Diretor.esquecer(jogador);
		Levado.anotarBauParaTeste(jogador, barril, 2);
		helper.runAfterDelay(20, () -> {
			Avesso.definirVisitas(jogador, 4);
			helper.assertValueEqual(Levado.naVoltaParaTeste(jogador, chao), "minecraft:bread x5", "a única pilha: vai a metade");
			helper.assertValueEqual(c.getItem(4).getCount(), 5, "a outra metade fica");
			helper.assertValueEqual(c.getItem(5).getCount(), 3, "a maçã encantada nunca");
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
