package com.sussurros.teste;

import java.util.Map;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Conferir;
import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.Memoria;
import com.sussurros.assombracao.Ocupado;
import com.sussurros.entidade.HospedeEntity;

/**
 * Ocupado (0.9.0-alpha43, ver Ocupado): a criatura fazendo alguma coisa, e a casa respondendo. Os três momentos,
 * do lado do servidor: quem nasce onde, o que ele faz enquanto não é visto, o que acontece quando é visto, e que
 * o mundo de verdade não muda (a porta e as luzes são miragem, só dele).
 */
public class TestesDoOcupado {
	private static void camaEm(ServerPlayer jogador, BlockPos cama) {
		Memoria m = Memoria.de(jogador);
		m.set(Memoria.TEM_CAMA, 1);
		m.set(Memoria.CAMA_X, cama.getX());
		m.set(Memoria.CAMA_Y, cama.getY());
		m.set(Memoria.CAMA_Z, cama.getZ());
		m.salvar();
	}

	/** Quantos graus entre para onde a cabeça dele está virada e a direção de um ponto. */
	private static double desvio(HospedeEntity h, Vec3 ponto) {
		double yaw = Math.toDegrees(Math.atan2(ponto.z - h.getZ(), ponto.x - h.getX())) - 90.0;
		double d = Math.abs(((h.getYHeadRot() - yaw) % 360 + 540) % 360 - 180);
		return d;
	}

	@GameTest(maxTicks = 300)
	public void naPortaDeCostasEAPortaAbreSoParaEle(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -12700);
		BlockPos canto = TestesDeAlguem.casinha(level, chao);
		BlockPos porta = canto.offset(3, 1, 6);
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -12700, 0);
		ServerPlayer vizinho = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 24, -12700, 0);
		Diretor.esquecer(jogador);
		Diretor.esquecer(vizinho);
		camaEm(jogador, canto.offset(2, 1, 2));
		// Trinta blocos ao sul da porta, olhando para o norte (para a casa).
		jogador.snapTo(porta.getX() + 0.5, porta.getY() + 0.1, porta.getZ() + 30.5, 180.0F, 0.0F);
		vizinho.snapTo(porta.getX() + 20.5, porta.getY() + 0.1, porta.getZ() + 30.5, 180.0F, 0.0F);
		Map<BlockPos, BlockState>[] antes = new Map[1];
		HospedeEntity[] h = new HospedeEntity[1];
		helper.runAfterDelay(20, () -> {
			antes[0] = TestesDeAlguem.fotografar(level, canto.offset(-1, 0, -1), canto.offset(7, 5, 8));
			helper.assertTrue(Ocupado.portaParaTeste(jogador), "deveria caber alguém na porta");
			h[0] = Ocupado.criaturaParaTeste(jogador);
			helper.assertTrue(h[0] != null && h[0].getModo() == HospedeEntity.Modo.OCUPADO, "a criatura, ocupada");
			helper.assertTrue(h[0].blockPosition().distManhattan(porta.south()) <= 2,
					"do lado de fora, junto da porta: " + h[0].blockPosition().subtract(porta).toShortString());
			// Ele ainda não olhou: ela está virada para a porta, de costas para ele.
			jogador.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(porta.getX() + 30.5, porta.getY() + 1.6, porta.getZ() + 30.5));
		});
		helper.runAfterDelay(40, () -> {
			helper.assertTrue(!h[0].isRemoved() && !h[0].ocupadoFoiVisto(), "sem ser vista, ela fica");
			helper.assertTrue(desvio(h[0], Vec3.atCenterOf(porta)) < 30, "virada para a porta");
			helper.assertTrue(desvio(h[0], jogador.position()) > 120, "de costas para ele");
			JogadorDeTeste.recebidos(jogador);
			JogadorDeTeste.recebidos(vizinho);
			JogadorDeTeste.esquecerSons(jogador);
			JogadorDeTeste.esquecerSons(vizinho);
			jogador.lookAt(EntityAnchorArgument.Anchor.EYES, h[0].position().add(0, 1.8, 0));
		});
		helper.runAfterDelay(90, () -> {
			JogadorDeTeste.recebidos(jogador);
			JogadorDeTeste.recebidos(vizinho);
			helper.assertTrue(h[0].isRemoved(), "vista, ela não está mais lá");
			helper.assertTrue(Ocupado.portaMiragensParaTeste(jogador) == 2, "a porta mudou para ele (as duas metades): "
					+ Ocupado.portaMiragensParaTeste(jogador));
			helper.assertTrue(Conferir.pendenteParaTeste(jogador), "e é uma diferença da casa, que ele pode ir ver");
			Vec3 centro = Vec3.atCenterOf(porta);
			helper.assertTrue(JogadorDeTeste.sonsVindosDe(jogador, centro, 2.0, "minecraft:block.wooden_door.open") >= 1,
					"ele ouviu a porta: " + JogadorDeTeste.ultimosSons(jogador));
			helper.assertTrue(JogadorDeTeste.sonsVindosDe(vizinho, centro, 2.0, "minecraft:block.wooden_door.open") == 0,
					"o vizinho não ouviu");
			for (Map.Entry<BlockPos, BlockState> b : antes[0].entrySet()) {
				helper.assertTrue(level.getBlockState(b.getKey()).equals(b.getValue()), "o mundo não muda: "
						+ b.getKey().subtract(canto).toShortString());
			}
			helper.assertTrue(!level.getBlockState(porta).getValue(DoorBlock.OPEN), "a porta de verdade continua fechada");
			// Ele vai ver.
			jogador.snapTo(porta.getX() + 0.5, porta.getY() + 0.1, porta.getZ() + 2.5, 180.0F, 0.0F);
		});
		helper.runAfterDelay(160, () -> {
			helper.assertTrue(Ocupado.portaMiragensParaTeste(jogador) == 0 && !Conferir.pendenteParaTeste(jogador),
					"foi ver: a porta é a de sempre");
			helper.assertTrue(Ocupado.emCursoParaTeste(jogador) == null && "VISTO".equals(Ocupado.ultimoFimParaTeste(jogador)),
					"acabou, visto: " + Ocupado.ultimoFimParaTeste(jogador));
			JogadorDeTeste.remover(jogador);
			JogadorDeTeste.remover(vizinho);
			helper.succeed();
		});
	}

	/** Sem lugar, ele não tenta de novo no segundo seguinte (0.9.0-alpha44: no dia 19/12 eram 39 tentativas seguidas). */
	@GameTest(maxTicks = 100)
	public void semLugarNaPortaEsperaAntesDeTentarDeNovo(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -13000);
		BlockPos canto = TestesDeAlguem.casinha(level, chao);
		BlockPos porta = canto.offset(3, 1, 6);
		// Pedra do lado de fora da porta, a um e a dois blocos, do chão até acima da cabeça: não cabe ninguém.
		for (int afasta = 1; afasta <= 2; afasta++) {
			for (int dy = -1; dy <= 3; dy++) {
				level.setBlock(porta.south(afasta).above(dy), Blocks.STONE.defaultBlockState(), 2);
			}
		}
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -13000, 0);
		Diretor.esquecer(jogador);
		camaEm(jogador, canto.offset(2, 1, 2));
		jogador.snapTo(porta.getX() + 0.5, porta.getY() + 0.1, porta.getZ() + 30.5, 180.0F, 0.0F);
		helper.runAfterDelay(20, () -> {
			helper.assertTrue(Ocupado.esperaParaTeste(jogador) == 0, "antes, pode tentar");
			helper.assertFalse(Ocupado.portaParaTeste(jogador), "a porta está tapada: não cabe");
			helper.assertTrue(Ocupado.esperaParaTeste(jogador) == 0, "o pedido forçado não mexe na espera");
			helper.assertFalse(Ocupado.portaComoODiretorParaTeste(jogador), "nem como o Diretor tentaria");
			helper.assertTrue(Ocupado.criaturaParaTeste(jogador) == null && Ocupado.emCursoParaTeste(jogador) == null, "e ninguém nasce");
			long espera = Ocupado.esperaParaTeste(jogador);
			helper.assertTrue(espera >= 15 && espera <= 20, "não coube: espera antes de tentar de novo: " + espera);
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 300)
	public void noCampoAtravessaSemOlharEParaQuandoVisto(GameTestHelper helper) {
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 0, -12800, 0);
		Diretor.esquecer(jogador);
		jogador.snapTo(jogador.getX(), jogador.getY(), jogador.getZ(), 180.0F, 0.0F);
		jogador.lookAt(EntityAnchorArgument.Anchor.EYES, jogador.getEyePosition().add(0, 0, -10));
		HospedeEntity[] h = new HospedeEntity[1];
		Vec3[] inicio = new Vec3[1];
		helper.runAfterDelay(20, () -> {
			helper.assertTrue(Ocupado.campoParaTeste(jogador), "deveria caber alguém atravessando o campo");
			h[0] = Ocupado.criaturaParaTeste(jogador);
			helper.assertTrue(h[0] != null && h[0].getModo() == HospedeEntity.Modo.OCUPADO, "a criatura, ocupada");
			double d = Math.sqrt(h[0].distanceToSqr(jogador));
			helper.assertTrue(d >= 26 && d <= 46, "longe, a trinta e tantos blocos: " + d);
			helper.assertTrue(!Ocupado.naTelaParaTeste(jogador, h[0].blockPosition()), "nasce fora da tela");
			inicio[0] = h[0].position();
		});
		helper.runAfterDelay(70, () -> {
			helper.assertTrue(!h[0].isRemoved() && !h[0].ocupadoFoiVisto(), "sem ser visto, ele segue");
			double andou = Math.sqrt(h[0].position().distanceToSqr(inicio[0]));
			helper.assertTrue(andou > 2.0, "ele anda: " + andou);
			helper.assertTrue(desvio(h[0], jogador.position()) > 40, "sem olhar para ele: " + desvio(h[0], jogador.position()));
			jogador.lookAt(EntityAnchorArgument.Anchor.EYES, h[0].position().add(0, 1.8, 0));
		});
		helper.runAfterDelay(84, () -> {
			helper.assertTrue(h[0].ocupadoFoiVisto(), "visto, ele para");
			helper.assertTrue(desvio(h[0], jogador.position()) < 25, "e vira a cabeça para ele: " + desvio(h[0], jogador.position()));
		});
		helper.runAfterDelay(140, () -> {
			helper.assertTrue(h[0].isRemoved(), "e não está mais lá");
			helper.assertTrue(Ocupado.emCursoParaTeste(jogador) == null && "VISTO".equals(Ocupado.ultimoFimParaTeste(jogador)),
					"acabou, visto: " + Ocupado.ultimoFimParaTeste(jogador));
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 400)
	public void asLuzesDoComodoApagamDeLongeParaPertoEVoltam(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -12900);
		BlockPos canto = TestesDeAlguem.casinha(level, chao);
		BlockPos[] tochas = {canto.offset(5, 1, 1), canto.offset(1, 1, 5), canto.offset(5, 1, 5), canto.offset(4, 1, 1)};
		for (BlockPos t : tochas) {
			level.setBlock(t, Blocks.TORCH.defaultBlockState(), 2);
		}
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -12900, 0);
		ServerPlayer vizinho = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 24, -12900, 0);
		Diretor.esquecer(jogador);
		Diretor.esquecer(vizinho);
		camaEm(jogador, canto.offset(2, 1, 2));
		// Dentro da casa, perto da porta, olhando para o fundo.
		jogador.snapTo(canto.getX() + 3.5, canto.getY() + 1.1, canto.getZ() + 4.5, 180.0F, 0.0F);
		Map<BlockPos, BlockState>[] antes = new Map[1];
		helper.runAfterDelay(20, () -> {
			antes[0] = TestesDeAlguem.fotografar(level, canto.offset(-1, 0, -1), canto.offset(7, 5, 8));
			JogadorDeTeste.recebidos(jogador);
			JogadorDeTeste.recebidos(vizinho);
			JogadorDeTeste.esquecerSons(jogador);
			JogadorDeTeste.esquecerSons(vizinho);
			helper.assertTrue(Ocupado.comodoParaTeste(jogador), "quatro luzes no cômodo: deveria caber");
			helper.assertTrue(!Ocupado.comodoParaTeste(jogador), "um de cada vez");
		});
		// A primeira apaga em COMODO_ANTES (30 ticks), as outras a cada 26.
		helper.runAfterDelay(20 + 30 + 10, () -> helper.assertTrue(Ocupado.luzesApagadasParaTeste(jogador) == 1,
				"uma: " + Ocupado.luzesApagadasParaTeste(jogador)));
		helper.runAfterDelay(20 + 30 + 26 + 10, () -> helper.assertTrue(Ocupado.luzesApagadasParaTeste(jogador) == 2,
				"duas: " + Ocupado.luzesApagadasParaTeste(jogador)));
		helper.runAfterDelay(20 + 30 + 3 * 26 + 10, () -> {
			JogadorDeTeste.recebidos(jogador);
			JogadorDeTeste.recebidos(vizinho);
			helper.assertTrue(Ocupado.luzesApagadasParaTeste(jogador) == 4, "todas: " + Ocupado.luzesApagadasParaTeste(jogador));
			Vec3 meio = Vec3.atCenterOf(canto.offset(3, 1, 3));
			helper.assertTrue(JogadorDeTeste.sonsVindosDe(jogador, meio, 5.0, "minecraft:block.fire.extinguish") == 4,
					"um chiado por luz, para ele: " + JogadorDeTeste.ultimosSons(jogador));
			helper.assertTrue(JogadorDeTeste.sonsVindosDe(vizinho, meio, 5.0, "minecraft:block.fire.extinguish") == 0,
					"o vizinho não ouve");
			for (BlockPos t : tochas) {
				helper.assertTrue(level.getBlockState(t).is(Blocks.TORCH), "a tocha de verdade continua lá");
			}
		});
		// E voltam de uma vez: COMODO_VOLTA (130) depois da última, no meio de uma piscada.
		helper.runAfterDelay(20 + 30 + 3 * 26 + 130 + 20, () -> {
			helper.assertTrue(Ocupado.luzesApagadasParaTeste(jogador) == 0, "voltaram todas: " + Ocupado.luzesApagadasParaTeste(jogador));
			helper.assertTrue(Ocupado.emCursoParaTeste(jogador) == null && "VOLTOU".equals(Ocupado.ultimoFimParaTeste(jogador)),
					"acabou: " + Ocupado.ultimoFimParaTeste(jogador));
			for (Map.Entry<BlockPos, BlockState> b : antes[0].entrySet()) {
				helper.assertTrue(level.getBlockState(b.getKey()).equals(b.getValue()), "o mundo não muda: "
						+ b.getKey().subtract(canto).toShortString());
			}
			JogadorDeTeste.remover(jogador);
			JogadorDeTeste.remover(vizinho);
			helper.succeed();
		});
	}
}
