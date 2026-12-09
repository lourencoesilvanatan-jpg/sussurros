package com.sussurros.teste;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.Evento;
import com.sussurros.assombracao.Referente;

/**
 * O ritmo da 0.9.0-alpha32: o pico que espera o escuro em vez de expirar de dia, e o sinal com lugar que às vezes
 * deixa ali uma coisa para achar.
 *
 * Conferem as regras contra um jogador de mentira. Não dizem se a noite ficou mais forte: isso só uma sessão do dono
 * (ou a sessão sintética, que mede quando a ameaça veio) mostra.
 */
public class TestesDoRitmo {
	/**
	 * A espera do escuro para o relógio do ESCALANDO: com 950 s de ESCALANDO, dos quais 100 esperando, ainda não
	 * deu os quinze minutos sem espera, e ele continua. Um dia inteiro de espera depois, recua como antes. Com o
	 * momento, a ameaça vem. Sem espera nenhuma (faltando outra coisa que não o momento), recua aos quinze minutos.
	 */
	@GameTest(maxTicks = 100)
	public void oPicoEsperaOEscuroEmVezDeExpirarDeDia(GameTestHelper helper) {
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -10800, 0);
		Diretor.esquecer(jogador);
		helper.runAfterDelay(20, () -> {
			String claro = Diretor.picoDaNoiteParaTeste(jogador, 950, 100, 30, true);
			helper.assertTrue(claro.equals("ESCALANDO 101"),
					"de dia, pronto para a ameaça, aos 950 s com 100 de espera deveria continuar esperando, mas ficou: " + claro);

			String muitoTempo = Diretor.picoDaNoiteParaTeste(jogador, 900 + 1200 + 60, 1200, 30, true);
			helper.assertTrue(muitoTempo.startsWith("RECUANDO"),
					"depois de um dia inteiro de espera deveria recuar, mas ficou: " + muitoTempo);

			String escuro = Diretor.picoDaNoiteParaTeste(jogador, 950, 120, 70, true);
			helper.assertTrue(escuro.startsWith("AMEACANDO"),
					"com o momento (V 70), a ameaça deveria vir, mas ficou: " + escuro);

			String naoPronta = Diretor.picoDaNoiteParaTeste(jogador, 950, 0, 30, false);
			helper.assertTrue(naoPronta.equals("RECUANDO 0"),
					"sem obsessão, aos 950 s deveria recuar como antes e sem espera, mas ficou: " + naoPronta);

			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}

	/**
	 * O som veio de trás dele: a coisa é posta logo, no chão a até três blocos de onde o som veio, como exibição com
	 * a etiqueta, e o item continua na mão dele (nada sai do inventário).
	 */
	@GameTest(maxTicks = 120)
	public void oSinalDeixaUmaCoisaDeleOndeOSomVeio(GameTestHelper helper) {
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -10900, 0);
		Diretor.esquecer(jogador);
		jogador.getInventory().setItem(0, new ItemStack(Items.IRON_SHOVEL));
		helper.runAfterDelay(20, () -> {
			Vec3 pes = jogador.position();
			jogador.lookAt(EntityAnchorArgument.Anchor.EYES, pes.add(10, 1.6, 0));
			Vec3 fonte = pes.add(-12, 0, 0);
			Referente.proximoDeixaParaTeste(jogador);
			Referente.depoisDoEventoParaTeste(jogador, Evento.ECO, fonte);
			Vec3 posto = Referente.postoParaTeste(jogador);
			helper.assertTrue(posto != null, "o som veio de trás: a coisa deveria ter sido posta logo");
			double lado = Math.hypot(posto.x - fonte.x, posto.z - fonte.z);
			helper.assertTrue(lado <= 4.3, "deveria estar a até três blocos (e meio) de onde o som veio, está a " + lado);
			helper.runAfterDelay(2, () -> {
				int exibicoes = jogador.level().getEntitiesOfClass(Display.ItemDisplay.class, AABB.ofSize(posto, 2, 2, 2),
						d -> d.entityTags().contains(Referente.ETIQUETA)).size();
				helper.assertTrue(exibicoes == 1, "deveria haver uma exibição com a etiqueta ali, há " + exibicoes);
				helper.assertTrue(jogador.getInventory().getItem(0).is(Items.IRON_SHOVEL), "o item dele não pode sair da mão");
				JogadorDeTeste.remover(jogador);
				helper.succeed();
			});
		});
	}

	/** O som veio da frente: com o lugar na tela, espera; quando ele vira as costas, a coisa é posta. */
	@GameTest(maxTicks = 200)
	public void naTelaEsperaEleOlharParaOutroLado(GameTestHelper helper) {
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -11000, 0);
		Diretor.esquecer(jogador);
		jogador.getInventory().setItem(0, new ItemStack(Items.BREAD));
		helper.runAfterDelay(20, () -> {
			Vec3 pes = jogador.position();
			Vec3 fonte = pes.add(12, 0, 0);
			jogador.lookAt(EntityAnchorArgument.Anchor.EYES, fonte.add(0, 0.5, 0));
			Referente.proximoDeixaParaTeste(jogador);
			Referente.depoisDoEventoParaTeste(jogador, Evento.SINAL, fonte);
			BlockPos pendente = Referente.pendenteParaTeste(jogador);
			helper.assertTrue(Referente.postoParaTeste(jogador) == null, "na tela, não pode aparecer");
			helper.assertTrue(pendente != null, "na tela, deveria ficar esperando");
			jogador.lookAt(EntityAnchorArgument.Anchor.EYES, pes.add(-10, 1.6, 0));
			helper.runAfterDelay(50, () -> {
				helper.assertTrue(Referente.postoParaTeste(jogador) != null, "de costas para o lugar, deveria ter sido posta");
				JogadorDeTeste.remover(jogador);
				helper.succeed();
			});
		});
	}
}
