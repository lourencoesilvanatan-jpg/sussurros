package com.sussurros.assombracao;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

/**
 * Conferir (0.9.0-alpha39): o verbo do The Exit 8 na casa do jogador. Ver o DESIGN-SPOILERS, "Conferir a casa", e a
 * `pesquisa/2026-12-09-o-mod-por-partes.md`, 4.1 (trilho B, passo 2).
 *
 * Em parte dos dias, com ele fora de casa e sem olhar, uma coisa dele fica diferente: a porta que estava fechada
 * aparece aberta (ou o contrário), uma luz dele aparece apagada (sumida), um baú aparece virado para outro lado. É
 * miragem: só ele vê, o mundo não muda, e se desfaz quando ele chega perto (é "ir ver"). A margem da página 2 diz a
 * regra: quem deita sem ir ver o que mudou não acorda na própria cama. E é verdade, depois da primeira ida ao outro
 * lado: deitar com uma diferença que ele não foi ver marca a noite (`Avesso.MARCADO`), e ele é levado.
 *
 * Nunca troca, tapa ou quebra nada (é miragem); não gasta saldo de atenção (só se acha olhando); usa o gerador do
 * jogador; nunca por comando.
 */
public final class Conferir {
	static final String MOTIVO = "CONFERIR";
	static final String DIA = "conferir_dia";
	/** Por dia do jogo, da fase 2 em diante. */
	static final float CHANCE = 0.35F;
	/** A até quantos blocos (no plano) da cama ficam as coisas que podem mudar. */
	static final int RAIO = 8;
	/** Ele tem de estar fora de casa: a esta distância da cama, ou mais. */
	static final double LONGE = 14.0;
	/** E não longe demais: a casa tem de estar carregada e ele, voltando a ela no mesmo dia. */
	static final double MUITO_LONGE = 96.0;
	/** A esta distância da coisa diferente, ele foi ver (o alcance da mão: clicar nela também desfaz a miragem). */
	static final double FOI_VER = 4.0;

	private Conferir() {
	}

	/** Deitar sem ter ido ver marca a noite? Função pura. */
	static boolean marcaANoite(boolean pendente, int visitas) {
		return pendente && visitas >= 1;
	}

	/** Uma vez por segundo, dentro do tick do Diretor (recebe a Memoria do tick). */
	static void segundo(ServerLevel level, ServerPlayer p, Memoria m, EstadoJogador e, int fase, long seg) {
		if (!e.conferirPos.isEmpty()) {
			if (Miragem.ativas(p, MOTIVO) == 0) {
				// A miragem se desfez sem ele ir ver (mudou de dimensão, o chunk recarregou): não há mais o que ver, nem dívida.
				Depuracao.log(p, seg, "CONFERIR sumiu");
				e.conferirPos.clear();
				return;
			}
			for (BlockPos pos : e.conferirPos) {
				if (p.level() == level && p.distanceToSqr(Vec3.atCenterOf(pos)) < FOI_VER * FOI_VER) {
					Depuracao.log(p, seg, "CONFERIR foi_ver pos=" + pos(pos) + " depois=" + (seg - e.conferirDesde) + "s");
					Familias.registrar(p, e, Familias.Familia.MARCA, "CONFERIR", seg);
					limpar(level, p, e);
					return;
				}
			}
			return;
		}
		if (fase < 2 || e.forcando || level.dimension() != Level.OVERWORLD || m.get(Memoria.TEM_CAMA) != 1) {
			return;
		}
		int dia = (int) (level.getDefaultClockTime() / 24000L);
		if (m.get(DIA) == dia + 1) {
			return;
		}
		BlockPos cama = new BlockPos(m.get(Memoria.CAMA_X), m.get(Memoria.CAMA_Y), m.get(Memoria.CAMA_Z));
		double d = Math.sqrt(p.distanceToSqr(Vec3.atCenterOf(cama)));
		if (d < LONGE || d > MUITO_LONGE || !level.isLoaded(cama)) {
			return;
		}
		// O dia é decidido uma vez: na primeira vez que ele está fora de casa.
		m.set(DIA, dia + 1);
		if (p.getRandom().nextFloat() >= CHANCE) {
			return;
		}
		mostrar(level, p, cama, p.getRandom(), seg);
	}

	/** Escolhe e mostra a diferença. Devolve as posições mudadas (duas, numa porta), vazia se não havia o que mudar. */
	static List<BlockPos> mostrar(ServerLevel level, ServerPlayer p, BlockPos cama, RandomSource sorte, long seg) {
		List<BlockPos> candidatos = new ArrayList<>();
		for (BlockPos c : BlockPos.betweenClosed(cama.offset(-RAIO, -2, -RAIO), cama.offset(RAIO, 3, RAIO))) {
			if (falso(level, c) != null && !AlguemEsteveAqui.naTela(p, c) && !AlguemEsteveAqui.enxerga(level, p, c)) {
				candidatos.add(c.immutable());
			}
		}
		if (candidatos.isEmpty()) {
			Depuracao.log(p, seg, "CONFERIR sem_lugar");
			return List.of();
		}
		BlockPos alvo = candidatos.get(sorte.nextInt(candidatos.size()));
		BlockState real = level.getBlockState(alvo);
		BlockState falso = falso(level, alvo);
		List<BlockPos> mudadas = new ArrayList<>();
		long dura = 24000L;
		if (Miragem.mostrar(level, p, alvo, falso, dura, 0, MOTIVO)) {
			mudadas.add(alvo);
		}
		if (real.getBlock() instanceof DoorBlock) {
			BlockPos cima = alvo.above();
			BlockState c = level.getBlockState(cima);
			if (c.getBlock() instanceof DoorBlock && Miragem.mostrar(level, p, cima, c.setValue(DoorBlock.OPEN, !c.getValue(DoorBlock.OPEN)), dura, 0, MOTIVO)) {
				mudadas.add(cima);
			}
		}
		if (mudadas.isEmpty()) {
			return mudadas;
		}
		EstadoJogador e = Diretor.estadoParaTeste(p);
		e.conferirPos.clear();
		e.conferirPos.addAll(mudadas);
		e.conferirDesde = (int) seg;
		Depuracao.log(p, seg, String.format(Locale.ROOT, "CONFERIR mostrou tipo=%s pos=%s dist=%.0f",
				tipo(real), pos(alvo), Math.sqrt(p.distanceToSqr(Vec3.atCenterOf(alvo)))));
		return mudadas;
	}

	/** O que ele veria no lugar deste bloco, se este bloco for uma das coisas que podem mudar; senão null. */
	@Nullable
	static BlockState falso(ServerLevel level, BlockPos c) {
		BlockState s = level.getBlockState(c);
		var b = s.getBlock();
		if (b instanceof DoorBlock && s.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) {
			return s.setValue(DoorBlock.OPEN, !s.getValue(DoorBlock.OPEN));
		}
		if (b instanceof TorchBlock || b instanceof WallTorchBlock || b instanceof LanternBlock) {
			return Blocks.AIR.defaultBlockState();
		}
		if (b instanceof ChestBlock && s.getValue(ChestBlock.TYPE) == ChestType.SINGLE) {
			return s.setValue(ChestBlock.FACING, s.getValue(ChestBlock.FACING).getOpposite());
		}
		if (b instanceof BarrelBlock && s.getValue(BarrelBlock.FACING).getAxis() != Direction.Axis.Y) {
			return s.setValue(BarrelBlock.FACING, s.getValue(BarrelBlock.FACING).getOpposite());
		}
		return null;
	}

	private static String tipo(BlockState s) {
		var b = s.getBlock();
		if (b instanceof DoorBlock) return "PORTA";
		if (b instanceof ChestBlock || b instanceof BarrelBlock) return "BAU";
		return "LUZ";
	}

	/** Ele deitou (antes de o Avesso decidir): se havia diferença que ele não foi ver, a noite fica marcada. Abre e salva a Memoria. */
	static void aoDeitar(ServerPlayer p) {
		if (!(p.level() instanceof ServerLevel level)) {
			return;
		}
		EstadoJogador e = Diretor.estadoParaTeste(p);
		boolean pendente = !e.conferirPos.isEmpty();
		if (!pendente) {
			return;
		}
		Memoria m = Memoria.de(p);
		boolean marca = marcaANoite(true, m.get(Avesso.VISITAS));
		long seg = level.getGameTime() / 20;
		if (marca) {
			m.set(Avesso.MARCADO, 1);
			m.salvar();
		}
		Depuracao.log(p, seg, "CONFERIR deitou_sem_ir_ver marcou=" + (marca ? "sim" : "nao"));
		limpar(level, p, e);
	}

	private static void limpar(ServerLevel level, ServerPlayer p, EstadoJogador e) {
		e.conferirPos.clear();
		Miragem.encerrar(level, p, MOTIVO);
	}

	private static String pos(BlockPos b) {
		return "(" + b.getX() + "," + b.getY() + "," + b.getZ() + ")";
	}

	// =====================================================================
	// Para os testes
	// =====================================================================

	/** Mostra uma diferença agora, sem as travas de dia e de sorte. */
	public static List<BlockPos> mostrarParaTeste(ServerPlayer p) {
		Memoria m = Memoria.de(p);
		BlockPos cama = new BlockPos(m.get(Memoria.CAMA_X), m.get(Memoria.CAMA_Y), m.get(Memoria.CAMA_Z));
		return mostrar(p.level(), p, cama, p.getRandom(), p.level().getGameTime() / 20);
	}

	/** Há diferença esperando que ele vá ver? */
	public static boolean pendenteParaTeste(ServerPlayer p) {
		return !Diretor.estadoParaTeste(p).conferirPos.isEmpty();
	}

	/** Quantas miragens desta classe ele tem agora. */
	public static int miragensParaTeste(ServerPlayer p) {
		return Miragem.ativas(p, MOTIVO);
	}

	/** Ele deitou: a noite ficou marcada? */
	public static boolean aoDeitarParaTeste(ServerPlayer p) {
		aoDeitar(p);
		return Memoria.de(p).get(Avesso.MARCADO) == 1;
	}
}
