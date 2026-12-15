package com.sussurros.teste;

import java.util.List;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.Encalco;
import com.sussurros.assombracao.PrimeiroContato;
import com.sussurros.entidade.HospedeEntity;

/**
 * O encalço (0.9.0-alpha40, ver Encalco): a perseguição sem corpo. Os testes começam um como o Diretor começaria
 * (conta para a memória) e conferem as regras que não dependem de ouvido: parado ele é alcançado, e alcançado não
 * acontece nada além do som; fogo de verdade encerra e tocha não; o que muda no mundo é miragem e o mundo fica como
 * estava; e o som é só dele.
 */
public class TestesDoEncalco {
	@GameTest(maxTicks = 700)
	public void quemFicaParadoEAlcancadoEOSomESoDele(GameTestHelper helper) {
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 0, -12000, 0);
		ServerPlayer vizinho = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 20, -12000, 0);
		Diretor.esquecer(jogador);
		Diretor.esquecer(vizinho);
		float vida = jogador.getHealth();
		helper.runAfterDelay(20, () -> {
			JogadorDeTeste.esquecerSons(jogador);
			JogadorDeTeste.esquecerSons(vizinho);
			helper.assertTrue(Encalco.comecarParaTeste(jogador), "o encalço deveria começar");
			helper.assertTrue(!Encalco.comecarParaTeste(jogador), "um de cada vez");
		});
		helper.runAfterDelay(120, () -> {
			JogadorDeTeste.recebidos(jogador);
			JogadorDeTeste.recebidos(vizinho);
			helper.assertTrue(JogadorDeTeste.sonsNaCabeca(jogador, "sussurros:batimento") > 0,
					"o coração deveria bater na cabeça dele: " + JogadorDeTeste.ultimosSons(jogador));
			helper.assertTrue(JogadorDeTeste.sonsNaCabeca(vizinho, "sussurros:batimento") == 0,
					"o vizinho, a vinte blocos, não ouve o coração do outro");
		});
		// Parado: 4 s de aviso e cerca de 8 s até chegar. Aos 520 ticks já terminou, e o tick do Diretor já guardou.
		helper.runAfterDelay(520, () -> {
			JogadorDeTeste.recebidos(jogador);
			helper.assertTrue(!Encalco.ativoParaTeste(jogador), "parado, ele deveria ter sido alcançado");
			helper.assertTrue(Encalco.ultimoFimParaTeste(jogador) == Encalco.Fim.ALCANCOU,
					"deveria terminar alcançado, terminou " + Encalco.ultimoFimParaTeste(jogador));
			helper.assertTrue(JogadorDeTeste.sonsNaCabeca(jogador, "sussurros:sopro") > 0, "alcançado, o sopro");
			helper.assertTrue(jogador.getHealth() >= vida, "alcançado não fere: vida " + jogador.getHealth());
			helper.assertTrue(Encalco.vezesParaTeste(jogador) == 1,
					"a memória deveria contar um encalço: " + Encalco.vezesParaTeste(jogador));
			helper.assertTrue(Encalco.vezesParaTeste(vizinho) == 0, "o do vizinho não conta");
			JogadorDeTeste.remover(jogador);
			JogadorDeTeste.remover(vizinho);
			helper.succeed();
		});
	}

	/**
	 * A ligação com o Diretor: na fase 3, sem nenhum encalço antes, o golpe da sequência de ameaça é o encalço (e
	 * não a aparição atrás), a sequência espera ele terminar; alcançado, a aparição atrás vem (o encalço se cumpre);
	 * só então a sequência se dá por concluída, e a memória conta um.
	 * No túnel do TestesDePerto, porque o golpe espera o escuro.
	 */
	@GameTest(maxTicks = 3600)
	public void oPrimeiroGolpeDaFase3EOEncalco(GameTestHelper helper) {
		BlockPos pes = TestesDePerto.montarTunel(helper, -12400);
		ServerPlayer jogador = TestesDePerto.jogadorNoTunel(helper, pes);
		ServerLevel level = helper.getLevel();
		Diretor.definirFase(jogador, 3);
		PrimeiroContato.darPorFeitoParaTeste(jogador);
		int[] relogio = {0};
		int[] vistoHa = {0};
		boolean[] comecou = new boolean[1];
		boolean[] viuEncalco = new boolean[1];
		boolean[] apareceuDepois = new boolean[1];
		boolean[] acabou = new boolean[1];
		TestesDePerto.cadaTick(helper, () -> {
			if (acabou[0]) {
				return;
			}
			level.getChunkSource().move(jogador);
			relogio[0]++;
			if (!comecou[0]) {
				TestesDePerto.olharParaOSul(jogador);
				if (relogio[0] > 200) {
					helper.fail("o Diretor deveria ter lido o túnel como SUBSOLO; leu " + Diretor.contextoParaTeste(jogador));
				}
				if (relogio[0] >= 40 && "SUBSOLO".equals(Diretor.contextoParaTeste(jogador))) {
					Diretor.ameacaParaTeste(jogador);
					comecou[0] = true;
				}
				return;
			}
			HospedeEntity h = Diretor.criatura(jogador);
			if (h != null && viuEncalco[0]) {
				apareceuDepois[0] = true;
			}
			if (h != null) {
				// A presença que espreita antes do golpe, e a aparição atrás depois do alcance: um segundo, e ele olha
				// (de perto, ela some).
				if (++vistoHa[0] > 20) {
					jogador.lookAt(EntityAnchorArgument.Anchor.EYES, h.getEyePosition());
				}
			} else {
				vistoHa[0] = 0;
				TestesDePerto.olharParaOSul(jogador);
			}
			if (Encalco.ativoParaTeste(jogador)) {
				viuEncalco[0] = true;
				helper.assertTrue(h == null, "o encalço não tem corpo");
				helper.assertTrue("-".equals(Diretor.fimDaAmeacaParaTeste(jogador)), "a sequência espera o encalço terminar");
			}
			String fim = Diretor.fimDaAmeacaParaTeste(jogador);
			if (!"-".equals(fim)) {
				acabou[0] = true;
				helper.assertTrue(viuEncalco[0], "o golpe deveria ter sido o encalço");
				helper.assertTrue("GOLPE_CONCLUIDO".equals(fim), "a sequência deveria ir até o golpe; acabou em " + fim);
				helper.assertTrue(Encalco.ultimoFimParaTeste(jogador) == Encalco.Fim.ALCANCOU,
						"parado no túnel, ele é alcançado: " + Encalco.ultimoFimParaTeste(jogador));
				helper.assertTrue(apareceuDepois[0], "alcançado, o encalço se cumpre: ele aparece atrás, de verdade");
				helper.assertTrue(jogador.getHealth() == 20.0F, "nada o fere");
				helper.runAfterDelay(30, () -> {
					helper.assertTrue(Encalco.vezesParaTeste(jogador) == 1, "a memória conta um: " + Encalco.vezesParaTeste(jogador));
					JogadorDeTeste.remover(jogador);
					helper.succeed();
				});
			}
		});
	}

	@GameTest(maxTicks = 300)
	public void fogoDeVerdadeEncerraETochaNao(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 0, -12100);
		BlockPos tocha = chao.offset(1, 0, 0);
		BlockPos lanterna = chao.offset(-1, 0, 0);
		level.setBlock(tocha, Blocks.TORCH.defaultBlockState(), 3);
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 0, -12100, 0);
		Diretor.esquecer(jogador);
		helper.runAfterDelay(20, () -> helper.assertTrue(Encalco.comecarParaTeste(jogador), "o encalço deveria começar"));
		helper.runAfterDelay(60, () -> {
			helper.assertTrue(Encalco.ativoParaTeste(jogador), "tocha ao lado não encerra: terminou "
					+ Encalco.ultimoFimParaTeste(jogador));
			level.setBlock(lanterna, Blocks.LANTERN.defaultBlockState(), 3);
		});
		helper.runAfterDelay(80, () -> {
			helper.assertTrue(!Encalco.ativoParaTeste(jogador), "a lanterna ao lado deveria encerrar");
			helper.assertTrue(Encalco.ultimoFimParaTeste(jogador) == Encalco.Fim.LUZ,
					"deveria terminar na luz, terminou " + Encalco.ultimoFimParaTeste(jogador));
			level.setBlock(tocha, Blocks.AIR.defaultBlockState(), 3);
			level.setBlock(lanterna, Blocks.AIR.defaultBlockState(), 3);
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 200)
	public void asTochasApagamSoParaEleEOMundoFicaComoEstava(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 0, -12200);
		// Atrás dele (ele olha para +z): três tochas no chão, a quatro, seis e oito blocos.
		List<BlockPos> tochas = List.of(chao.offset(0, 0, -4), chao.offset(2, 0, -6), chao.offset(-2, 0, -8));
		for (BlockPos pos : tochas) {
			level.setBlock(pos, Blocks.TORCH.defaultBlockState(), 3);
		}
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 0, -12200, 0);
		Diretor.esquecer(jogador);
		helper.runAfterDelay(20, () -> {
			jogador.snapTo(jogador.getX(), jogador.getY(), jogador.getZ(), 0.0F, 0.0F);
			helper.assertTrue(Encalco.comecarParaTeste(jogador), "o encalço deveria começar");
			JogadorDeTeste.esquecerSons(jogador);
			helper.assertTrue(Encalco.reagirParaTeste(jogador, "APAGA"), "havia tochas atrás dele para apagar");
		});
		helper.runAfterDelay(25, () -> {
			int[] chegou = JogadorDeTeste.recebidos(jogador);
			List<BlockPos> miragens = Encalco.miragensParaTeste(jogador);
			helper.assertTrue(!miragens.isEmpty() && miragens.size() <= 2, "uma ou duas tochas apagadas: " + miragens);
			helper.assertTrue(chegou[2] >= miragens.size(), "a miragem chega a ele como bloco trocado: " + chegou[2]);
			for (BlockPos pos : tochas) {
				helper.assertTrue(level.getBlockState(pos).is(Blocks.TORCH), "a tocha de verdade continua lá: " + pos);
			}
			for (BlockPos pos : tochas) {
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
			}
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 200)
	public void aParedeQueSomeEMiragemEONunca(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 0, -12300);
		// Atrás dele, um bosque de pilares de pedra em xadrez, de dois blocos acima dos pés dele: cada pilar tem ar
		// ao lado (é parede, não rocha maciça), e o sorteio de lugar acha um com folga.
		BlockPos canto = chao.offset(-8, 1, -11);
		for (int x = 0; x <= 16; x++) {
			for (int z = 0; z <= 8; z++) {
				if ((x + z) % 2 == 0) {
					level.setBlock(canto.offset(x, 0, z), Blocks.STONE.defaultBlockState(), 3);
					level.setBlock(canto.offset(x, 1, z), Blocks.STONE.defaultBlockState(), 3);
				}
			}
		}
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 0, -12300, 0);
		Diretor.esquecer(jogador);
		helper.runAfterDelay(20, () -> {
			jogador.snapTo(jogador.getX(), jogador.getY(), jogador.getZ(), 0.0F, 0.0F);
			helper.assertTrue(Encalco.comecarParaTeste(jogador), "o encalço deveria começar");
			boolean coube = false;
			for (int i = 0; i < 5 && !coube; i++) {
				coube = Encalco.reagirParaTeste(jogador, "PAREDE");
			}
			helper.assertTrue(coube, "havia parede atrás dele");
			List<BlockPos> miragens = Encalco.miragensParaTeste(jogador);
			helper.assertTrue(miragens.size() == 2, "dois blocos, um em cima do outro: " + miragens);
			int pes = jogador.getBlockY();
			for (BlockPos pos : miragens) {
				helper.assertTrue(pos.getY() >= pes + 1, "nunca o chão nem a altura dos pés: " + pos + " pés=" + pes);
				helper.assertTrue(level.getBlockState(pos).is(Blocks.STONE), "a pedra de verdade continua lá: " + pos);
			}
			for (int x = 0; x <= 16; x++) {
				for (int z = 0; z <= 8; z++) {
					level.setBlock(canto.offset(x, 0, z), Blocks.AIR.defaultBlockState(), 3);
					level.setBlock(canto.offset(x, 1, z), Blocks.AIR.defaultBlockState(), 3);
				}
			}
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
