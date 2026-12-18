package com.sussurros.teste;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.Reflexo;

/**
 * O reflexo (0.9.0-alpha42, ver Reflexo): a linha sai três segundos depois do sinal e diz se ele virou. O jogador de
 * mentira não anda nem vira sozinho: aqui só se prova a linha e o giro; parar e mudar de rumo ficam no JUnit.
 */
public class TestesDoReflexo {
	@GameTest(maxTicks = 200)
	public void quemViraDepoisDoSinalReagiu(GameTestHelper helper) {
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 0, -12700, 0);
		Diretor.esquecer(jogador);
		helper.runAfterDelay(20, () -> {
			jogador.lookAt(EntityAnchorArgument.Anchor.EYES, jogador.getEyePosition().add(0, 0, 10));
			Reflexo.sinalParaTeste(jogador, "TESTE_GIRO");
		});
		helper.runAfterDelay(40, () -> jogador.lookAt(EntityAnchorArgument.Anchor.EYES, jogador.getEyePosition().add(10, 0, 0)));
		helper.runAfterDelay(90, () -> {
			String linha = Reflexo.ultimaParaTeste(jogador);
			helper.assertTrue(linha != null && linha.contains("tipo=sinal de=TESTE_GIRO"), "a linha do sinal: " + linha);
			helper.assertTrue(linha.contains("reagiu=sim") && !linha.contains("tGiro=-"), "virou 90 graus: " + linha);
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 200)
	public void quemFicaParadoNoControleNaoReagiu(GameTestHelper helper) {
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 0, -12800, 0);
		Diretor.esquecer(jogador);
		helper.runAfterDelay(20, () -> {
			jogador.lookAt(EntityAnchorArgument.Anchor.EYES, jogador.getEyePosition().add(new Vec3(0, 0, 10)));
			Reflexo.controleParaTeste(jogador);
		});
		helper.runAfterDelay(90, () -> {
			String linha = Reflexo.ultimaParaTeste(jogador);
			helper.assertTrue(linha != null && linha.contains("tipo=controle"), "a linha do controle: " + linha);
			helper.assertTrue(linha.contains("reagiu=nao") && linha.contains("giro=0 "), "parado, não reagiu: " + linha);
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
