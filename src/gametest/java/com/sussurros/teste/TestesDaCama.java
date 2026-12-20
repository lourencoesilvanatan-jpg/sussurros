package com.sussurros.teste;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Avesso;
import com.sussurros.assombracao.CamaQueRecusa;
import com.sussurros.assombracao.Casa;
import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.Memoria;
import com.sussurros.assombracao.PrimeiroContato;
import com.sussurros.entidade.HospedeEntity;

/**
 * A cama (0.9.0-alpha45): a casa é a cama em que ele mais dorme, e a cama que recusa. As noites são contadas por
 * dia do jogo, passado pelo teste (ninguém espera a noite passar); a recusa é perguntada direto, a qualquer hora (o
 * mundo de teste é um só, e a hora dele não é de nenhum teste). A regra da recusa, caso por caso, está no JUnit.
 */
public class TestesDaCama {
	private static BlockPos cama(ServerLevel level, BlockPos cabeceira) {
		BlockState cama = Blocks.BED.pick(DyeColor.RED).defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
		level.setBlock(cabeceira, cama.setValue(BedBlock.PART, BedPart.HEAD), 2);
		level.setBlock(cabeceira.south(), cama.setValue(BedBlock.PART, BedPart.FOOT), 2);
		return cabeceira;
	}

	@GameTest(maxTicks = 100)
	public void aCasaEACamaEmQueEleMaisDorme(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -13100);
		BlockPos a = cama(level, chao.above());
		BlockPos b = cama(level, chao.above().east(10));
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -13100, 0);
		Diretor.esquecer(jogador);
		Casa.esquecerParaTeste(jogador);
		helper.runAfterDelay(10, () -> {
			Casa.clicouParaTeste(jogador, a);
			helper.assertTrue(a.equals(Casa.casaParaTeste(jogador)), "a primeira cama clicada é a casa");
			for (int dia = 1; dia <= 3; dia++) {
				Casa.dormiuParaTeste(jogador, a, dia);
			}
			Casa.clicouParaTeste(jogador, b);
			helper.assertTrue(a.equals(Casa.casaParaTeste(jogador)), "clicar em outra cama não muda a casa");
			Casa.dormiuParaTeste(jogador, b, 4);
			Casa.dormiuParaTeste(jogador, b, 4);
			Casa.dormiuParaTeste(jogador, b, 5);
			Casa.dormiuParaTeste(jogador, b, 6);
			helper.assertTrue(a.equals(Casa.casaParaTeste(jogador)),
					"três noites em cada (deitar duas vezes na mesma noite conta uma): no empate fica a de antes");
			Casa.dormiuParaTeste(jogador, b, 7);
			helper.assertTrue(b.equals(Casa.casaParaTeste(jogador)), "a quarta noite na outra: ela vira a casa");
			// A casa quebrada: clicar na outra muda na hora.
			level.setBlock(b, Blocks.AIR.defaultBlockState(), 2);
			level.setBlock(b.south(), Blocks.AIR.defaultBlockState(), 2);
			Casa.clicouParaTeste(jogador, a);
			helper.assertTrue(a.equals(Casa.casaParaTeste(jogador)), "sem a cama da casa, a cama clicada vira a casa");

			// Mundo antigo: a casa de antes entra com as noites que já tinha.
			cama(level, b);
			Casa.esquecerParaTeste(jogador);
			Memoria m = Memoria.de(jogador);
			m.set(Memoria.TEM_CAMA, 1);
			m.set(Memoria.CAMA_X, a.getX());
			m.set(Memoria.CAMA_Y, a.getY());
			m.set(Memoria.CAMA_Z, a.getZ());
			m.set(Memoria.CAMA_VEZES, 5);
			m.salvar();
			for (int dia = 1; dia <= 5; dia++) {
				Casa.dormiuParaTeste(jogador, b, dia);
			}
			helper.assertTrue(a.equals(Casa.casaParaTeste(jogador)), "mundo antigo: cinco noites fora não tiram a casa de cinco");
			Casa.dormiuParaTeste(jogador, b, 6);
			helper.assertTrue(b.equals(Casa.casaParaTeste(jogador)), "mundo antigo: a sexta tira");

			helper.assertFalse(Casa.deFora(Memoria.de(jogador), a), "a dez blocos não é fora");
			helper.assertTrue(Casa.deFora(Memoria.de(jogador), b.east(Casa.LONGE + 1)), "a mais de sessenta e quatro é fora");
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 120)
	public void aCamaRecusaComEleAquiEDeixaNaSegunda(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -13200);
		BlockPos a = cama(level, chao.above());
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -13200, 0);
		Diretor.esquecer(jogador);
		Casa.esquecerParaTeste(jogador);
		HospedeEntity[] ele = new HospedeEntity[1];
		helper.runAfterDelay(10, () -> {
			Diretor.definirFase(jogador, 3);
			PrimeiroContato.darPorFeitoParaTeste(jogador);
			CamaQueRecusa.esquecerParaTeste(jogador);
			helper.assertTrue(CamaQueRecusa.recusaParaTeste(jogador, a) == null, "sem ninguém, a cama deixa");
			helper.assertTrue(Avesso.criaturaParaTeste(jogador, false), "deveria haver lugar para ele");
			ele[0] = Diretor.criatura(jogador);
			Component recusa = CamaQueRecusa.recusaParaTeste(jogador, a);
			helper.assertTrue(recusa != null, "com ele aqui, a cama recusa");
			helper.assertTrue(recusa.getContents() instanceof TranslatableContents t && t.getKey().equals("message.sussurros.cama.recusa.0"),
					"a primeira recusa diz que ele está sendo observado: " + recusa);
			helper.assertTrue(CamaQueRecusa.recusaParaTeste(jogador, a) == null, "a segunda tentativa na mesma noite sempre deixa");
			helper.assertTrue(Memoria.de(jogador).get("cama_recusas") == 0, "a recusa com criatura de comando não conta para a mentira");
			Diretor.definirFase(jogador, 1);
			CamaQueRecusa.esquecerParaTeste(jogador);
			helper.assertTrue(CamaQueRecusa.recusaParaTeste(jogador, a) == null, "na fase 1, nunca recusa");
			// (Em criativo ela nunca recusa: o jogador de mentira não troca de modo no meio do teste, e isso fica sem teste.)
			if (ele[0] != null) {
				ele[0].discard();
			}
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
