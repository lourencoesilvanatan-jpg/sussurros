package com.sussurros.assombracao;

import java.util.Locale;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;

import com.sussurros.registro.ModSons;

/**
 * A casa é dela (0.9.0-alpha50, o pedido do dono de 20/12: "o jogador ser impedido de quebrar a própria casa pela
 * criatura, como se a casa fosse dela"). Ver `pesquisa/2026-12-20-a-casa-dela.md`, 4.1.
 *
 * Ele tenta quebrar um bloco da própria casa e o bloco não quebra. Regras de forma (não números a ajustar):
 * - só bloco de construção (nada de terra, pedra natural, areia, folha, planta, minério, tronco), sem conteúdo (baú,
 *   fornalha), nunca porta, alçapão ou cama; a até doze blocos da cama da casa, no plano;
 * - da fase 3 em diante, depois da primeira ida ao outro lado, em sobrevivência, no mundo normal, nunca por comando;
 * - quando: com ela a 48 blocos, ou vista há menos de dois minutos (verdade, como a cama), ou de noite numa noite em
 *   três (hash do UUID e do dia). Quem aprende, aprende "de noite, a casa é dela";
 * - **a segunda tentativa no mesmo bloco, em até um minuto, sempre quebra** (como a cama: nunca prende);
 * - uma resposta só: o bloco fica, sem som do mod; uma vez em três, uma batida baixa do outro lado do bloco; e da
 *   primeira vez na vida do mundo, a frase na barra de ação.
 * Não soma na afronta (a casa é dele) e não gasta atenção (é resposta a uma ação dele). Família CABECA.
 */
public final class CasaDela {
	private CasaDela() {
	}

	static final String FRASE = "casa_dela_frase";
	static final String VEZES = "casa_dela_vezes";
	static final int RAIO = 12;
	static final int SEGUNDA = 60;            // segundos para a segunda tentativa valer
	static final float CHANCE_NOITE = 0.34F;

	/** Este bloco é de construção (pode ser da casa)? Função pura sobre o que o bloco é. */
	public static boolean deConstrucao(boolean natural, boolean temConteudo, boolean portaOuCama, boolean semCorpo) {
		return !natural && !temConteudo && !portaOuCama && !semCorpo;
	}

	/** Nega? Função pura. alguem: ela por perto ou vista há pouco; noiteDela: de noite, numa noite das dela. */
	public static boolean nega(int fase, int visitas, boolean alguem, boolean noiteDela, boolean segundaTentativa) {
		if (fase < 3 || visitas < 1 || segundaTentativa) {
			return false;
		}
		return alguem || noiteDela;
	}

	public static boolean noiteDela(java.util.UUID id, int dia) {
		return Relance.sorteioDaNoite(id, dia * 53 + 11) < CHANCE_NOITE;
	}

	static void registrar() {
		PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
			if (!(player instanceof ServerPlayer p) || !(world instanceof ServerLevel level)) {
				return true;
			}
			try {
				return !decidir(level, p, pos, state, blockEntity != null, false);
			} catch (Exception ex) {
				com.sussurros.Sussurros.LOGGER.error("Erro na casa dela", ex);
				return true;
			}
		});
	}

	/** Devolve se nega a quebra. qualquerHora: só o teste. */
	static boolean decidir(ServerLevel level, ServerPlayer p, BlockPos pos, BlockState state, boolean temConteudo, boolean qualquerHora) {
		if (level.dimension() != Level.OVERWORLD || p.isCreative() || p.isSpectator()) {
			return false;
		}
		Memoria m = Memoria.de(p);
		if (m.get(Memoria.TEM_CAMA) != 1 || m.get(Avesso.DENTRO) == 1) {
			return false;
		}
		BlockPos cama = new BlockPos(m.get(Memoria.CAMA_X), m.get(Memoria.CAMA_Y), m.get(Memoria.CAMA_Z));
		int dx = pos.getX() - cama.getX();
		int dz = pos.getZ() - cama.getZ();
		int dy = pos.getY() - cama.getY();
		if (dx * dx + dz * dz > RAIO * RAIO || dy < -4 || dy > 10) {
			return false;
		}
		if (!deConstrucao(natural(state), temConteudo, portaOuCama(state), state.getCollisionShape(level, pos).isEmpty())) {
			return false;
		}
		EstadoJogador e = Diretor.estado(p);
		long seg = level.getGameTime() / 20;
		int dia = (int) (level.getDefaultClockTime() / 24000L);
		boolean segunda = pos.equals(e.casaDelaPos) && seg - e.casaDelaEm <= SEGUNDA;
		boolean perto = e.criatura != null && !e.criatura.isRemoved() && e.criatura.level() == level
				&& e.criatura.distanceToSqr(p) <= 48.0 * 48.0 && !e.criatura.ehTeste();
		boolean visto = e.criaturaVistaEm >= 0 && seg - e.criaturaVistaEm <= CamaQueRecusa.VISTO_HA;
		boolean noite = (qualquerHora || Diretor.ehNoite(level)) && noiteDela(p.getUUID(), dia);
		int fase = m.get(Memoria.FASE);
		if (!nega(fase, m.get(Avesso.VISITAS), perto || visto, noite, segunda)) {
			if (segunda) {
				Depuracao.log(p, seg, "CASA_DELA deixou segunda=sim pos=" + pos.toShortString());
				e.casaDelaPos = null;
			}
			return false;
		}
		e.casaDelaPos = pos.immutable();
		e.casaDelaEm = seg;
		m.add(VEZES, 1);
		boolean frase = m.get(FRASE) == 0;
		if (frase) {
			m.set(FRASE, 1);
			p.sendOverlayMessage(Component.translatable("message.sussurros.casa_dela").withStyle(s -> s.withColor(0x8A8A8A).withItalic(true)));
		}
		m.salvar();
		boolean batida = Relance.sorteioDaNoite(p.getUUID(), (int) (seg % 100000) * 7 + m.get(VEZES)) < 0.34F;
		if (batida) {
			// Do outro lado do bloco: o lado oposto ao dele.
			double bx = pos.getX() + 0.5 + Math.signum(pos.getX() + 0.5 - p.getX()) * 0.9;
			double bz = pos.getZ() + 0.5 + Math.signum(pos.getZ() + 0.5 - p.getZ()) * 0.9;
			double by = pos.getY() + 0.5;
			ModSons.tocarEventoPara(p, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.BLOCKS, bx, by, bz, 0.25F, 0.6F);
		}
		Familias.registrar(p, e, Familias.Familia.CABECA, "CASA_DELA", seg);
		Depuracao.log(p, seg, String.format(Locale.ROOT, "CASA_DELA negou pos=%s bloco=%s porque=%s frase=%s batida=%s fase=%d",
				pos.toShortString(), state.getBlock().getDescriptionId(), perto ? "criatura" : visto ? "visto" : "noite",
				frase ? "sim" : "nao", batida ? "sim" : "nao", fase));
		return true;
	}

	static boolean natural(BlockState s) {
		return s.is(BlockTags.DIRT) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.SAND) || s.is(BlockTags.LEAVES)
				|| s.is(BlockTags.LOGS) || s.is(BlockTags.SNOW) || s.getBlock().getDescriptionId().endsWith("_ore")
				|| s.is(BlockTags.TERRACOTTA) && !s.is(BlockTags.GLAZED_TERRACOTTA) && s.is(BlockTags.BADLANDS_TERRACOTTA)
				|| s.is(net.minecraft.world.level.block.Blocks.GRAVEL) || s.is(net.minecraft.world.level.block.Blocks.CLAY)
				|| s.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK) || s.is(net.minecraft.world.level.block.Blocks.MYCELIUM)
				|| s.is(net.minecraft.world.level.block.Blocks.PODZOL) || s.is(net.minecraft.world.level.block.Blocks.ICE)
				|| s.is(net.minecraft.world.level.block.Blocks.BEDROCK);
	}

	static boolean portaOuCama(BlockState s) {
		return s.getBlock() instanceof DoorBlock || s.getBlock() instanceof TrapDoorBlock || s.getBlock() instanceof BedBlock;
	}

	// ===== Para os testes de servidor =====

	/** Ele terminou de quebrar este bloco agora: o jogo deixaria? (a qualquer hora) */
	public static boolean negaParaTeste(ServerPlayer p, BlockPos pos) {
		ServerLevel level = p.level();
		return decidir(level, p, pos, level.getBlockState(pos), level.getBlockEntity(pos) != null, true);
	}

	public static void esquecerParaTeste(ServerPlayer p) {
		EstadoJogador e = Diretor.estado(p);
		e.casaDelaPos = null;
		e.casaDelaEm = -1;
		Memoria m = Memoria.de(p);
		m.set(FRASE, 0);
		m.set(VEZES, 0);
		m.salvar();
	}

	/** Como se ele a tivesse visto agora. */
	public static void vistaAgoraParaTeste(ServerPlayer p) {
		Diretor.estado(p).criaturaVistaEm = p.level().getGameTime() / 20;
	}

	@Nullable
	static BlockPos ultimaNegada(ServerPlayer p) {
		return Diretor.estado(p).casaDelaPos;
	}
}
