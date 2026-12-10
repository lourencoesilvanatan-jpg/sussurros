package com.sussurros.teste;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Diario;
import com.sussurros.assombracao.Diretor;

/** As margens do diário (0.9.0-alpha38), com um jogador de verdade lendo. */
public class TestesDasMargens {
	@GameTest(maxTicks = 60)
	public void quemJaLeuRecebeAsMargensEOFimDoDiarioAindaTemFolha(GameTestHelper helper) {
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -11700, 0);
		Diretor.esquecer(jogador);
		helper.runAfterDelay(5, () -> {
			// Leu as dez primeiras antes desta versão.
			Diario.darPorLidasParaTeste(jogador, (1 << 10) - 1);
			helper.assertTrue(Diario.lerProxima(jogador), "a página 11");
			helper.assertTrue(Diario.margensParaTeste(jogador) == 1 << 4, "junto dela, a margem atrasada da 5: " + Diario.margensParaTeste(jogador));
			// Lidas todas: a folha solta traz as que faltam, uma por leitura, e depois acaba.
			Diario.darPorLidasParaTeste(jogador, (1 << Diario.TOTAL_PAGINAS) - 1);
			int folhas = 0;
			while (Diario.lerProxima(jogador)) {
				folhas++;
				helper.assertTrue(folhas <= 10, "as folhas soltas têm de acabar");
			}
			helper.assertTrue(folhas == 9, "as nove margens que faltavam: " + folhas);
			helper.assertTrue(Integer.bitCount(Diario.margensParaTeste(jogador)) == 10, "todas mostradas");
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
