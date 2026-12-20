package com.sussurros.teste;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Avesso;
import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.Memoria;
import com.sussurros.entidade.HospedeEntity;

/**
 * A dimensão, até onde o servidor de teste alcança. Ele não carrega dimensões de pacotes de dados (o próprio
 * jogo as deixa de fora no GameTestServer), então ir e voltar é conferido no teste de cliente, que abre um
 * mundo de verdade. Aqui ficam as regras da cópia e o que acontece quando a dimensão não existe.
 */
public class TestesDoAvesso {
	/** O que é copiado para o outro lado fica sem luz e sem vida; o resto fica igual. */
	@GameTest
	public void oQueSeCopiaFicaApagado(GameTestHelper helper) {
		helper.assertTrue(Avesso.apagado(Blocks.TORCH.defaultBlockState()).isAir(), "tocha some");
		helper.assertTrue(Avesso.apagado(Blocks.LANTERN.defaultBlockState()).isAir(), "lanterna some");
		helper.assertTrue(Avesso.apagado(Blocks.FIRE.defaultBlockState()).isAir(), "fogo some");
		helper.assertTrue(Avesso.apagado(Blocks.SPAWNER.defaultBlockState()).isAir(), "gerador de monstros some");
		helper.assertTrue(Avesso.apagado(Blocks.GLOWSTONE.defaultBlockState()).is(Blocks.COBBLED_DEEPSLATE), "bloco de luz vira pedra");
		helper.assertTrue(Avesso.apagado(Blocks.LAVA.defaultBlockState()).is(Blocks.OBSIDIAN), "lava parada vira obsidiana");
		BlockState fornalha = Avesso.apagado(Blocks.FURNACE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
		helper.assertTrue(fornalha.is(Blocks.FURNACE) && !fornalha.getValue(BlockStateProperties.LIT), "fornalha acesa fica apagada");
		BlockState fogueira = Avesso.apagado(Blocks.CAMPFIRE.defaultBlockState());
		helper.assertTrue(fogueira.is(Blocks.CAMPFIRE) && !fogueira.getValue(BlockStateProperties.LIT), "fogueira fica apagada");
		helper.assertTrue(Avesso.apagado(Blocks.OAK_DOOR.defaultBlockState()).getValue(BlockStateProperties.OPEN), "porta de madeira fica aberta");
		helper.assertFalse(Avesso.apagado(Blocks.IRON_DOOR.defaultBlockState()).getValue(BlockStateProperties.OPEN), "porta de ferro fica como está");
		helper.assertTrue(Avesso.apagado(Blocks.CHEST.defaultBlockState()).is(Blocks.CHEST), "baú continua baú");
		helper.assertTrue(Avesso.apagado(Blocks.GOLD_BLOCK.defaultBlockState()).is(Blocks.GOLD_BLOCK), "bloco comum fica igual");
		helper.assertTrue(Avesso.apagado(Blocks.WATER.defaultBlockState()).is(Blocks.WATER), "água fica igual");
		for (BlockState s : new BlockState[] {Blocks.TORCH.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState(), Blocks.LAVA.defaultBlockState(),
				Blocks.SEA_LANTERN.defaultBlockState(), Blocks.JACK_O_LANTERN.defaultBlockState(), Blocks.REDSTONE_TORCH.defaultBlockState()}) {
			helper.assertTrue(Avesso.apagado(s).getLightEmission() == 0, "nada do que é copiado dá luz: " + s);
		}
		helper.succeed();
	}

	/** Até a segunda visita a cópia vem do mesmo lugar; da terceira em diante há uma fatia repetida a leste. */
	@GameTest
	public void aMedidaErradaDaTerceiraVisita(GameTestHelper helper) {
		BlockPos ancora = new BlockPos(100, 64, -40);
		for (int visita = 1; visita <= 2; visita++) {
			for (int dx = -14; dx <= 14; dx++) {
				BlockPos pos = ancora.offset(dx, 1, 3);
				helper.assertTrue(Avesso.fonte(pos, ancora, visita).equals(pos), "na visita " + visita + " cada bloco vem do seu lugar");
			}
		}
		for (int dx = -14; dx <= 2; dx++) {
			BlockPos pos = ancora.offset(dx, 0, -5);
			helper.assertTrue(Avesso.fonte(pos, ancora, 3).equals(pos), "na terceira, até dois blocos a leste nada muda (dx=" + dx + ")");
		}
		helper.assertTrue(Avesso.fonte(ancora.offset(3, 0, 0), ancora, 3).equals(ancora.offset(2, 0, 0)), "a fatia a três blocos repete a de dois");
		helper.assertTrue(Avesso.fonte(ancora.offset(9, 2, 4), ancora, 3).equals(ancora.offset(8, 2, 4)), "e tudo depois está um bloco mais longe");
		helper.succeed();
	}

	/**
	 * O espelho (0.9.0-alpha48): a cópia com leste e oeste trocados em volta da âncora. Uma porta a leste dele aparece
	 * a oeste, virada para o outro lado e com a dobradiça trocada; a escada também vira; o que está na linha da âncora
	 * fica no lugar; norte e sul não mudam. E o baú de onde algo foi levado é procurado do lado certo da cópia.
	 */
	@GameTest
	public void oEspelhoTrocaLesteEOeste(GameTestHelper helper) {
		BlockPos ancora = JogadorDeTeste.chao(helper, 0, -13700);
		var level = helper.getLevel();
		BlockPos porta = ancora.offset(3, 0, 1);
		BlockState portaCa = Blocks.OAK_DOOR.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING, net.minecraft.core.Direction.EAST)
				.setValue(BlockStateProperties.DOOR_HINGE, net.minecraft.world.level.block.state.properties.DoorHingeSide.LEFT);
		level.setBlock(porta, portaCa, 2);
		level.setBlock(porta.above(), portaCa.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,
				net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 2);
		BlockPos escada = ancora.offset(-2, 0, -2);
		level.setBlock(escada, Blocks.OAK_STAIRS.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING, net.minecraft.core.Direction.EAST), 2);
		BlockPos ouro = ancora.offset(0, 0, 4);
		level.setBlock(ouro, Blocks.GOLD_BLOCK.defaultBlockState(), 2);

		BlockState portaLa = Avesso.copiaDe(level, ancora.offset(-3, 0, 1), ancora, 2, true);
		helper.assertTrue(portaLa.is(Blocks.OAK_DOOR), "a porta a três blocos a leste deveria estar a três a oeste: " + portaLa);
		helper.assertTrue(portaLa.getValue(BlockStateProperties.HORIZONTAL_FACING) == net.minecraft.core.Direction.WEST,
				"virada para o outro lado: " + portaLa);
		helper.assertTrue(portaLa.getValue(BlockStateProperties.DOOR_HINGE) == net.minecraft.world.level.block.state.properties.DoorHingeSide.RIGHT,
				"com a dobradiça do outro lado: " + portaLa);
		helper.assertTrue(portaLa.getValue(BlockStateProperties.OPEN), "e aberta, como toda porta de madeira de lá");
		helper.assertFalse(Avesso.copiaDe(level, porta, ancora, 2, true).is(Blocks.OAK_DOOR), "onde ela estava, não há porta");
		BlockState escadaLa = Avesso.copiaDe(level, ancora.offset(2, 0, -2), ancora, 2, true);
		helper.assertTrue(escadaLa.is(Blocks.OAK_STAIRS) && escadaLa.getValue(BlockStateProperties.HORIZONTAL_FACING) == net.minecraft.core.Direction.WEST,
				"a escada também vira: " + escadaLa);
		helper.assertTrue(Avesso.copiaDe(level, ouro, ancora, 2, true).is(Blocks.GOLD_BLOCK), "na linha da âncora nada muda");
		helper.assertTrue(Avesso.copiaDe(level, porta, ancora, 2, false).is(Blocks.OAK_DOOR), "sem o espelho, a porta fica onde está");
		helper.assertTrue(Avesso.origem(ancora.offset(5, 1, -6), ancora, 2, true).equals(ancora.offset(-5, 1, -6)), "norte e sul não mudam");
		helper.succeed();
	}

	/** Como ele é do outro lado: ser olhado não o faz sumir; quando vem, vem até encostar. */
	@GameTest(maxTicks = 700)
	public void doOutroLadoEleNaoSomeEVem(GameTestHelper helper) {
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -1700, 0);
		Diretor.esquecer(jogador);
		Diretor.definirFase(jogador, 3);
		BlockPos pe = jogador.blockPosition();
		HospedeEntity[] ele = new HospedeEntity[1];
		double[] distInicial = new double[1];

		helper.runAfterDelay(5, () -> {
			helper.assertTrue(Avesso.criaturaParaTeste(jogador, false), "deveria haver lugar para ele");
			ele[0] = Diretor.criatura(jogador);
			distInicial[0] = ele[0].distanceTo(jogador);
			// O jogador vira o rosto para ele e fica olhando.
			jogador.lookAt(EntityAnchorArgument.Anchor.EYES, ele[0].getEyePosition());
		});
		helper.runAfterDelay(85, () -> {
			helper.assertFalse(ele[0].isRemoved(), "quatro segundos encarado, ele deveria continuar lá");
			helper.assertTrue(Math.abs(ele[0].distanceTo(jogador) - distInicial[0]) < 0.5, "parado, não deveria ter saído do lugar");
			ele[0].virNoAvesso();
		});
		helper.runAfterDelay(125, () -> helper.assertTrue(ele[0].isRemoved() || ele[0].distanceTo(jogador) < distInicial[0] - 2.0,
				"dois segundos depois de começar a vir, deveria estar mais perto mesmo sendo olhado"));
		helper.succeedWhen(() -> {
			helper.assertTrue(ele[0] != null && ele[0].isRemoved(), "ele ainda não encostou");
			helper.assertTrue(jogador.level().dimension() == Level.OVERWORLD && jogador.blockPosition().equals(pe),
					"fora da dimensão, encostar não leva ninguém a lugar nenhum");
			JogadorDeTeste.remover(jogador);
		});
	}

	/**
	 * A primeira ida é garantida (0.9.0-alpha21): da fase 3 em diante, quem nunca foi vai na terceira noite em que
	 * deita, mesmo sem sorte nenhuma. A contagem é por dia de jogo (deitar duas vezes na mesma noite conta uma), só
	 * vale da fase 3 em diante e só para a primeira visita. A ida em si precisa da dimensão, e quem a confere é o
	 * teste de cliente; aqui ficam a contagem e a decisão, com a Memoria de um jogador de verdade.
	 */
	@GameTest(maxTicks = 100)
	public void aPrimeiraIdaFicaGarantidaNaTerceiraNoite(GameTestHelper helper) {
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -7300, 0);
		Diretor.esquecer(jogador);
		float semSorte = 0.99F;
		helper.runAfterDelay(5, () -> {
			Diretor.definirFase(jogador, 2);
			helper.assertTrue("FORA".equals(Avesso.aoDeitarParaTeste(jogador, 10, semSorte)), "antes da fase 3 a noite não conta");
			Diretor.definirFase(jogador, 3);
			String[] esperado = {"NADA noite=1", "NADA noite=1", "NADA noite=2", "GARANTIDA noite=3", "GARANTIDA noite=3"};
			int[] dias = {11, 11, 12, 15, 15};
			for (int i = 0; i < dias.length; i++) {
				String veio = Avesso.aoDeitarParaTeste(jogador, dias[i], semSorte);
				helper.assertTrue(esperado[i].equals(veio), "ao deitar no dia " + dias[i] + " (vez " + (i + 1) + "): esperava " + esperado[i] + ", veio " + veio);
			}
			// Depois da primeira visita a garantia acabou: sem sorte, nada; e a contagem de noites para.
			Avesso.definirVisitas(jogador, 1);
			String depois = Avesso.aoDeitarParaTeste(jogador, 40, semSorte);
			helper.assertTrue(depois.startsWith("NADA"), "depois da primeira visita não há garantia: " + depois);
			helper.assertTrue(Avesso.aoDeitarParaTeste(jogador, 60, 0.01F).startsWith("SORTEIO"), "com sorte, o sorteio de sempre continua levando");
			helper.assertTrue(jogador.level().dimension() == Level.OVERWORLD, "o gancho de teste não leva ninguém");
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}

	/** Num mundo sem a dimensão, ninguém é levado e ninguém fica marcado como "lá dentro". */
	@GameTest(maxTicks = 100)
	public void semADimensaoNinguemFicaPreso(GameTestHelper helper) {
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -1500, 0);
		Diretor.esquecer(jogador);
		Diretor.definirFase(jogador, 3);
		helper.assertTrue(helper.getLevel().getServer().getLevel(Avesso.DIMENSAO) == null,
				"o servidor de teste passou a carregar a dimensão: mova para cá os testes de ir e voltar");
		helper.runAfterDelay(5, () -> {
			String resposta = Diretor.testarAvesso(jogador, true);
			helper.assertTrue(resposta.contains("não existe"), "sem a dimensão o comando deveria dizer isso: " + resposta);
		});
		helper.runAfterDelay(60, () -> {
			helper.assertTrue(jogador.level().dimension() == Level.OVERWORLD, "deveria continuar no mundo normal");
			helper.assertTrue(Memoria.de(jogador).get("avesso_dentro") == 0, "não deveria estar marcado como lá dentro");
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
