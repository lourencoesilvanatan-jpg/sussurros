package com.sussurros.teste;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.Relance;
import com.sussurros.rede.PacoteRelance;

/**
 * O relance colado (0.9.0-alpha41, ver Relance), do lado do servidor. A figura só existe no cliente e é conferida no
 * teste de cliente (TestesDeCliente.relance); aqui, a preparação (os sons são só dele), o armar, e o que o servidor
 * faz com a resposta do cliente, ou com a falta dela.
 */
public class TestesDoRelance {
	@GameTest(maxTicks = 800)
	public void aPreparacaoESoDeleEOMostradoFicaNaMemoria(GameTestHelper helper) {
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 0, -12500, 0);
		ServerPlayer vizinho = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 20, -12500, 0);
		Diretor.esquecer(jogador);
		Diretor.esquecer(vizinho);
		helper.runAfterDelay(20, () -> {
			JogadorDeTeste.esquecerSons(jogador);
			JogadorDeTeste.esquecerSons(vizinho);
			helper.assertTrue(Relance.comecarParaTeste(jogador), "a preparação deveria começar");
			helper.assertTrue(!Relance.comecarParaTeste(jogador), "um de cada vez");
		});
		helper.runAfterDelay(490, () -> {
			JogadorDeTeste.recebidos(jogador);
			JogadorDeTeste.recebidos(vizinho);
			helper.assertTrue(JogadorDeTeste.sonsNaCabeca(jogador, "sussurros:pano") >= 2
					&& JogadorDeTeste.sonsNaCabeca(jogador, "sussurros:estalo") >= 1
					&& JogadorDeTeste.sonsNaCabeca(jogador, "sussurros:respiracao") >= 1,
					"a preparação: pano, estalo, pano e respiração na cabeça dele");
			helper.assertTrue(JogadorDeTeste.sonsNaCabeca(vizinho, "sussurros:pano") == 0
					&& JogadorDeTeste.sonsNaCabeca(vizinho, "sussurros:respiracao") == 0, "o vizinho não ouve nada disso");
			helper.assertTrue("PREPARO".equals(Relance.etapaParaTeste(jogador)), "ainda preparando: " + Relance.etapaParaTeste(jogador));
		});
		helper.runAfterDelay(570, () -> {
			helper.assertTrue("ARMADO".equals(Relance.etapaParaTeste(jogador)), "depois da preparação, armado: " + Relance.etapaParaTeste(jogador));
			Relance.relatarParaTeste(jogador, PacoteRelance.MOSTRADO);
		});
		helper.runAfterDelay(620, () -> {
			helper.assertTrue("MOSTRADO".equals(Relance.ultimoFimParaTeste(jogador)), "fim: " + Relance.ultimoFimParaTeste(jogador));
			helper.assertTrue("NENHUM".equals(Relance.etapaParaTeste(jogador)), "acabou");
			helper.assertTrue(Relance.mostradosParaTeste(jogador) == 1, "a memória conta um mostrado");
			helper.assertTrue(Relance.mostradosParaTeste(vizinho) == 0, "o vizinho, nenhum");
			JogadorDeTeste.remover(jogador);
			JogadorDeTeste.remover(vizinho);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 600)
	public void semRespostaDoClienteAcabaSozinhoENaoConta(GameTestHelper helper) {
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 0, -12600, 0);
		Diretor.esquecer(jogador);
		helper.runAfterDelay(20, () -> Relance.armarParaTeste(jogador));
		helper.runAfterDelay(60, () -> {
			helper.assertTrue("ARMADO".equals(Relance.etapaParaTeste(jogador)), "armado");
			// Resposta fora de hora (o que um cliente mandaria depois de vencido) não muda nada além do fim.
		});
		helper.runAfterDelay(20 + Relance.JANELA + 100, () -> {
			helper.assertTrue("SEM_RESPOSTA".equals(Relance.ultimoFimParaTeste(jogador)), "fim: " + Relance.ultimoFimParaTeste(jogador));
			helper.assertTrue("NENHUM".equals(Relance.etapaParaTeste(jogador)), "acabou");
			Relance.relatarParaTeste(jogador, PacoteRelance.MOSTRADO);
			helper.assertTrue(Relance.mostradosParaTeste(jogador) == 0, "nada contou");
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
