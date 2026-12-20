package com.sussurros.teste;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.sussurros.assombracao.Casa;
import com.sussurros.assombracao.Diretor;
import com.sussurros.assombracao.DormirFora;
import com.sussurros.assombracao.Memoria;
import com.sussurros.assombracao.PrimeiroContato;
import com.sussurros.entidade.HospedeEntity;

/**
 * Dormir fora é pior (0.9.0-alpha46). Os dias são passados pelo teste; o acordar e o "a noite não passa" são
 * perguntados direto (o mundo de teste não tem noite própria). Quem decide qual degrau sai em cada caso é o JUnit.
 */
public class TestesDeDormirFora {
	private static BlockPos cama(ServerLevel level, BlockPos cabeceira) {
		BlockState cama = Blocks.BED.pick(DyeColor.BLUE).defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
		level.setBlock(cabeceira, cama.setValue(BedBlock.PART, BedPart.HEAD), 2);
		level.setBlock(cabeceira.south(), cama.setValue(BedBlock.PART, BedPart.FOOT), 2);
		return cabeceira;
	}

	private static void casaEm(ServerPlayer p, BlockPos casa) {
		Memoria m = Memoria.de(p);
		m.set(Memoria.TEM_CAMA, 1);
		m.set(Memoria.CAMA_X, casa.getX());
		m.set(Memoria.CAMA_Y, casa.getY());
		m.set(Memoria.CAMA_Z, casa.getZ());
		m.salvar();
	}

	@GameTest(maxTicks = 100)
	public void longeDeCasaAEscadaSobe(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -13300);
		BlockPos b = cama(level, chao.above().west(6));
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -13300, 0);
		Diretor.esquecer(jogador);
		Casa.esquecerParaTeste(jogador);
		DormirFora.esquecerParaTeste(jogador);
		helper.runAfterDelay(10, () -> {
			Diretor.definirFase(jogador, 3);
			PrimeiroContato.darPorFeitoParaTeste(jogador);
			casaEm(jogador, b.east(200));
			DormirFora.deitouParaTeste(jogador, b, 1);
			helper.assertTrue(DormirFora.degrauParaTeste(jogador) == DormirFora.Degrau.NADA, "a primeira noite fora é só a primeira");
			DormirFora.deitouParaTeste(jogador, b, 1);
			helper.assertTrue(Memoria.de(jogador).get("fora_noites") == 1, "deitar duas vezes na mesma noite conta uma");
			DormirFora.deitouParaTeste(jogador, b, 2);
			helper.assertTrue(DormirFora.degrauParaTeste(jogador) == DormirFora.Degrau.PE_DA_CAMA,
					"fase 3, a segunda noite fora: ela ao pé da cama (a primeira vez é certa)");

			Diretor.definirFase(jogador, 2);
			DormirFora.deitouParaTeste(jogador, b, 3);
			helper.assertTrue(DormirFora.degrauParaTeste(jogador) == DormirFora.Degrau.ACORDA_FORA, "fase 2: ele acorda fora do lugar");
			Vec3 normal = Vec3.atBottomCenterOf(b.east());
			Vec3 acorda = DormirFora.ondeAcordaParaTeste(jogador, b, normal);
			double d = Math.sqrt(Math.pow(acorda.x - (b.getX() + 0.5), 2) + Math.pow(acorda.z - (b.getZ() + 0.5), 2));
			helper.assertTrue(!acorda.equals(normal) && d >= 1.9 && d <= 3.2, "acorda a dois ou três blocos da cama: " + acorda);
			BlockPos pe = BlockPos.containing(acorda);
			helper.assertTrue(Diretor.livre(level, pe) && Diretor.livre(level, pe.above())
					&& level.getBlockState(pe.below()).isFaceSturdy(level, pe.below(), Direction.UP), "de pé, num lugar seguro");
			helper.assertTrue(DormirFora.ondeAcordaParaTeste(jogador, b.east(1), normal).equals(normal), "noutra cama, nada muda");

			Diretor.definirFase(jogador, 1);
			DormirFora.deitouParaTeste(jogador, b, 4);
			helper.assertTrue(DormirFora.degrauParaTeste(jogador) == DormirFora.Degrau.NADA, "fase 1: nada");
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 120)
	public void elaAoPeDaCamaForaDaTela(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos chao = JogadorDeTeste.chao(helper, 4, -13400);
		BlockPos b = cama(level, chao.above().west(5));
		ServerPlayer jogador = JogadorDeTeste.criarNoChao(helper, GameType.SURVIVAL, 4, -13400, 0);
		Diretor.esquecer(jogador);
		DormirFora.esquecerParaTeste(jogador);
		helper.runAfterDelay(10, () -> {
			Diretor.definirFase(jogador, 3);
			PrimeiroContato.darPorFeitoParaTeste(jogador);
			// De costas para a cama: ela só pode estar onde ele não vê.
			jogador.lookAt(EntityAnchorArgument.Anchor.EYES, jogador.getEyePosition().add(20, 0, 0));
			helper.assertTrue(DormirFora.peDaCamaParaTeste(jogador, b), "deveria haver lugar ao pé da cama");
			HospedeEntity h = Diretor.criatura(jogador);
			helper.assertTrue(h != null && h.getModo() == HospedeEntity.Modo.OCUPADO, "ela, parada, virada para a cama");
			double d = Math.sqrt(Math.pow(h.getX() - (b.getX() + 0.5), 2) + Math.pow(h.getZ() - (b.getZ() + 0.5), 2));
			helper.assertTrue(d >= 1.9 && d <= 3.2, "a dois ou três blocos da cama: " + d);
			Vec3 olhar = jogador.getViewVector(1.0F);
			Vec3 paraEla = h.position().add(0, 1.2, 0).subtract(jogador.getEyePosition()).normalize();
			helper.assertTrue(olhar.dot(paraEla) < 0.5, "fora da tela dele");
			helper.assertFalse(DormirFora.peDaCamaParaTeste(jogador, b), "uma de cada vez");
			h.discard();
			JogadorDeTeste.remover(jogador);
			helper.succeed();
		});
	}
}
