package com.sussurros.assombracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O que fica (0.9.0-alpha37): depois de uma visita ao outro lado, uma coisa pequena aparece **dentro** da casa, que
 * não estava lá. Ver o DESIGN-SPOILERS, "O que fica", e a `pesquisa/2026-12-09-o-outro-lado-a-serio.md`, 3.6.
 *
 * O dono autorizou em 09/12/2026 ("acho que sim"): só acréscimo, num lugar vazio, que dá para tirar com a mão; nunca
 * trocar, tapar ou quebrar o que ele construiu. São duas coisas, em rodízio: uma vela apagada e um vaso com um galho
 * seco. Pequenas, comuns no jogo, e erradas ali (ninguém pôs).
 *
 * Onde: num vazio de dentro da casa (debaixo de teto) a até oito blocos da cama, encostado numa parede, sobre um bloco
 * cheio que não é baú, cama nem nada com conteúdo, longe de porta, e fora da vista dele. Quando: na volta de uma visita,
 * da segunda em diante, nunca por comando, e não na mesma volta em que algo foi levado (uma mudança por visita). Se já
 * há três de pé, nenhuma a mais: ele precisa tirar alguma.
 *
 * Usa a memória das coisas postas do `AlguemEsteveAqui` (para saber quando ele acha) e o gerador do jogador.
 */
public final class OQueFica {
	static final String PROXIMA = "fica_proxima";
	/** A até quantos blocos (no plano) da cama. */
	static final int RAIO = 8;
	/** Com tantas de pé, nenhuma a mais. */
	static final int MAX_DE_PE = 3;

	private static final AlguemEsteveAqui.Tipo[] COISAS = {AlguemEsteveAqui.Tipo.VELA_DENTRO, AlguemEsteveAqui.Tipo.VASO_DENTRO};
	private static final Set<AlguemEsteveAqui.Tipo> TIPOS = EnumSet.of(AlguemEsteveAqui.Tipo.VELA_DENTRO, AlguemEsteveAqui.Tipo.VASO_DENTRO);

	private OQueFica() {
	}

	/** Fica algo nesta volta? Função pura. */
	static boolean ficaNaVolta(int visitasDepois, boolean teste, boolean levouAlgo, boolean temCasa, int dePe) {
		return !teste && visitasDepois >= 2 && !levouAlgo && temCasa && dePe < MAX_DE_PE;
	}

	private static BlockState bloco(AlguemEsteveAqui.Tipo tipo) {
		return tipo == AlguemEsteveAqui.Tipo.VELA_DENTRO ? Blocks.CANDLE.defaultBlockState() : Blocks.POTTED_DEAD_BUSH.defaultBlockState();
	}

	/**
	 * Na volta de uma visita (depois de a volta salvar a sua Memoria): põe a coisa, se as regras deixam. Abre e salva
	 * a Memoria. Devolve onde pôs, ou null.
	 */
	@Nullable
	static BlockPos naVolta(ServerLevel mundo, ServerPlayer p, boolean teste, boolean levouAlgo) {
		Memoria m = Memoria.de(p);
		boolean temCasa = m.get(Memoria.TEM_CAMA) == 1;
		int dePe = AlguemEsteveAqui.dePe(mundo, m, TIPOS, bloco(COISAS[0]), bloco(COISAS[1]));
		if (!ficaNaVolta(m.get(Avesso.VISITAS), teste, levouAlgo, temCasa, dePe)) {
			return null;
		}
		AlguemEsteveAqui.Tipo tipo = COISAS[Math.floorMod(m.get(PROXIMA), COISAS.length)];
		BlockPos cama = new BlockPos(m.get(Memoria.CAMA_X), m.get(Memoria.CAMA_Y), m.get(Memoria.CAMA_Z));
		BlockState coisa = bloco(tipo);
		BlockPos lugar = lugar(mundo, p, cama, coisa, p.getRandom());
		long seg = mundo.getGameTime() / 20;
		if (lugar == null) {
			Depuracao.log(p, seg, "ALGUEM sem_lugar onde=DENTRO tipo=" + tipo);
			return null;
		}
		mundo.setBlockAndUpdate(lugar, coisa);
		m.set(PROXIMA, m.get(PROXIMA) + 1);
		AlguemEsteveAqui.anotar(p, m, tipo, lugar, seg, String.format(Locale.ROOT, "depois_do_outro_lado de_pe=%d", dePe + 1));
		m.salvar();
		return lugar;
	}

	/** Um vazio de dentro da casa que sirva, sorteado com o gerador do jogador, ou null. */
	@Nullable
	static BlockPos lugar(ServerLevel mundo, ServerPlayer p, BlockPos cama, BlockState coisa, RandomSource sorte) {
		List<BlockPos> bons = new ArrayList<>();
		for (BlockPos c : BlockPos.betweenClosed(cama.offset(-RAIO, -1, -RAIO), cama.offset(RAIO, 2, RAIO))) {
			if (serve(mundo, p, c, coisa)) {
				bons.add(c.immutable());
			}
		}
		return bons.isEmpty() ? null : bons.get(sorte.nextInt(bons.size()));
	}

	/** Este vazio serve? Debaixo de teto, encostado numa parede, sobre um bloco cheio e sem conteúdo, longe de porta, fora da vista. */
	static boolean serve(ServerLevel mundo, ServerPlayer p, BlockPos c, BlockState coisa) {
		if (!mundo.isLoaded(c) || !mundo.getBlockState(c).isAir() || !mundo.getBlockState(c.above()).isAir()) {
			return false;
		}
		if (mundo.canSeeSky(c)) {
			return false;
		}
		BlockPos baixo = c.below();
		BlockState chao = mundo.getBlockState(baixo);
		if (!chao.isSolidRender() || mundo.getBlockEntity(baixo) != null || chao.getBlock() instanceof BedBlock || !coisa.canSurvive(mundo, c)) {
			return false;
		}
		boolean parede = false;
		for (Direction d : Direction.Plane.HORIZONTAL) {
			if (mundo.getBlockState(c.relative(d)).isSolidRender()) {
				parede = true;
			}
		}
		if (!parede) {
			return false;
		}
		// Longe de porta, alçapão e cancela, e de cama: nada no caminho de passar ou de deitar.
		for (BlockPos v : BlockPos.betweenClosed(c.offset(-1, -1, -1), c.offset(1, 1, 1))) {
			var b = mundo.getBlockState(v).getBlock();
			if (b instanceof DoorBlock || b instanceof TrapDoorBlock || b instanceof FenceGateBlock || b instanceof BedBlock) {
				return false;
			}
		}
		return !AlguemEsteveAqui.enxerga(mundo, p, c) && !AlguemEsteveAqui.naTela(p, c);
	}

	// =====================================================================
	// Para os testes
	// =====================================================================

	/** A volta de uma visita, como se tivesse acontecido, sem a dimensão (nada levado nesta volta). */
	@Nullable
	public static BlockPos naVoltaParaTeste(ServerPlayer p) {
		return naVolta(p.level(), p, false, false);
	}
}
