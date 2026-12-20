package com.sussurros.teste;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.Trapaca;
import com.sussurros.entidade.HospedeEntity;

/**
 * A trapaça (0.9.0-alpha49). O observador fica desligado no servidor de teste (aqui os jogadores de mentira são postos
 * de um lado para outro o tempo todo); as partes são chamadas direto.
 */
public class TestesDaTrapaca {
	/** Uma nota sobe a escada; outra logo em seguida não. E ela aparece onde ele trapaceou, sem tocar em nada. */
	@GameTest(maxTicks = 200)
	public void aNotaEOLugarOndeEleEstava(GameTestHelper helper) {
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 0, -13800, 0);
		Diretor.esquecer(jogador);
		Trapaca.esquecerParaTeste(jogador);
		Trapaca.notarParaTeste(jogador, "HORA");
		helper.assertTrue(Trapaca.contaParaTeste(jogador) == 1, "a primeira nota sobe a escada: " + Trapaca.contaParaTeste(jogador));
		Trapaca.notarParaTeste(jogador, "LUGAR");
		helper.assertTrue(Trapaca.contaParaTeste(jogador) == 1, "a segunda, logo depois, só vai para o log: " + Trapaca.contaParaTeste(jogador));

		BlockPos lugar = JogadorDeTeste.chao(helper, 18, -13800);
		helper.assertTrue(Trapaca.estavaLaParaTeste(jogador, lugar), "ela deveria estar no lugar");
		HospedeEntity h = Diretor.criatura(jogador);
		helper.assertTrue(h != null && h.blockPosition().distManhattan(lugar) <= 4,
				"perto do lugar onde ele trapaceou: " + (h == null ? "nada" : h.blockPosition().toShortString()));
		helper.runAfterDelay(40, () -> {
			HospedeEntity c = Diretor.criatura(jogador);
			if (c != null && !c.isRemoved()) {
				c.discard();
			}
			Trapaca.esquecerParaTeste(jogador);
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
