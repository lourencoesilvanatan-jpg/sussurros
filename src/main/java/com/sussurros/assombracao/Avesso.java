package com.sussurros.assombracao;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

import com.sussurros.Sussurros;
import com.sussurros.assombracao.manifestacao.PedidoManifestacao;
import com.sussurros.entidade.HospedeEntity;
import com.sussurros.rede.PacoteEfeito;
import com.sussurros.registro.ModSons;
import com.sussurros.rede.PacoteSentidos;
import com.sussurros.rede.Rede;

/**
 * O Avesso (0.9): o mesmo lugar, do outro lado.
 *
 * É uma dimensão com o mesmo terreno do mundo normal (a mesma semente, o mesmo ruído), mas com um bioma só,
 * morto: os mesmos morros, rios e cavernas nas mesmas coordenadas, sem árvore, sem bicho, sem minério, com um
 * céu parado. O jogador nunca escolhe ir. Ele é levado, fica pouco, e volta para o ponto de onde saiu.
 *
 * A CÓPIA. Na chegada, a região em volta dele (29 x 16 x 29 blocos) é copiada do mundo normal para as mesmas
 * coordenadas: é a casa dele, vazia e apagada. Luzes somem, portas ficam abertas, baús vêm vazios, nada de
 * entidade é copiado. A cada visita a cópia tem mais coisa errada: blocos de parede faltando.
 *
 * A PRIMEIRA IDA É GARANTIDA (0.9.0-alpha21): da fase 3 em diante, se o sorteio não o levou antes, a terceira
 * noite em que ele deita leva. Só a primeira visita; as seguintes continuam sendo sorteio, carta ou captura.
 *
 * LÁ DENTRO não se quebra nem se põe bloco e não se abre baú (senão a cópia viraria fábrica de itens). Portas
 * funcionam. A primeira visita é só o lugar. Da segunda em diante, depois de uns vinte segundos, ele está lá.
 *
 * SAIR: o tempo acaba (de 45 s a 2,5 min), ele se afasta mais de 40 blocos, deita na cópia da própria cama,
 * ou leva um dano que mataria. Em todos os casos é "acordar": apagão, e ele está de volta onde estava, com
 * tudo o que tinha. Por alguns minutos, uma ou duas luzes da casa de verdade aparecem apagadas.
 *
 * A VIRADA (0.9.0-alpha35): o terceiro jeito de atravessar, a ideia do dono ("ele virar, e estar tudo
 * diferente"). Um Véu que abre com ele dentro de casa, debaixo de teto, já copia a casa do outro lado, com a tela
 * fechada. Se ele ainda estiver em casa quando o Véu fechar, a piscada do fim não devolve o mundo: ele está do outro
 * lado, no mesmo ponto e de frente para o mesmo lado. Sair da casa (pôr a cabeça debaixo do céu) é voltar, numa
 * piscada, e estar tudo normal do lado de fora. Só depois da primeira ida (que é sempre pela cama), com ele sozinho,
 * e no mesmo intervalo de dias das visitas pelo sono. A tela de carregamento da troca de dimensão o cliente cobre
 * de preto (SentidosCliente.olhosFechadosNaTroca). Ver o DESIGN-SPOILERS, "A virada".
 *
 * O Diretor normal só cuida do mundo normal; aqui quem conduz é esta classe.
 */
public final class Avesso {
	public static final ResourceKey<Level> DIMENSAO = ResourceKey.create(Registries.DIMENSION, Sussurros.id("avesso"));

	static final String DENTRO = "avesso_dentro";     // 1 enquanto ele está lá; sobrevive a fechar o jogo
	static final String VOLTA_X = "avesso_volta_x";
	static final String VOLTA_Y = "avesso_volta_y";
	static final String VOLTA_Z = "avesso_volta_z";
	static final String VISITAS = "avesso_visitas";
	static final String ULTIMO_DIA = "avesso_dia";
	static final String MARCADO = "avesso_marcado";   // uma carta do baralho: na próxima vez que deitar, ele é levado
	static final String NOITES = "avesso_noites";     // noites em que deitou, da fase 3 em diante, sem nunca ter ido
	static final String NOITE_DIA = "avesso_noite_dia"; // o dia de jogo (mais um) da última noite contada

	/** Se o sorteio não o levou antes, a noite de número tal em que ele deita leva. Só a primeira visita. */
	static final int NOITES_ATE_A_PRIMEIRA = 3;
	private static final float CHANCE_PRIMEIRA = 0.15F;
	private static final float CHANCE_SEGUINTES = 0.08F;
	/** Dias de jogo, no mínimo, entre uma visita pelo sono e a seguinte. */
	private static final int DIAS_ENTRE_VISITAS = 3;

	static final int RAIO = 14;
	static final int ABAIXO = 5;
	static final int ACIMA = 10;
	/** Segundos de visita até ele estar lá (da segunda visita em diante) e até ele vir (da terceira). */
	static final int VULTO_AOS = 20;
	static final int VEM_AOS = 45;
	private static final int LONGE_DEMAIS = 40;

	/** A virada: até quantos blocos da âncora da cópia ele pode ter andado durante o Véu. */
	static final int VIRADA_FOLGA = 6;
	/** A virada é de um só: nenhum outro jogador a menos disto (o amigo veria ele sumir no meio da sala). */
	static final int VIRADA_SOZINHO = 24;
	/** Ticks lá dentro antes que pôr a cabeça debaixo do céu conte como sair da casa. */
	static final int VIRADA_SAIDA_APOS = 40;

	private Avesso() {
	}

	public static void inicializar() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level.dimension() == DIMENSAO) {
				boolean segundoCheio = level.getGameTime() % 20 == 0;
				for (ServerPlayer p : List.copyOf(level.players())) {
					// A saída pela porta é conferida a cada tick: num segundo cheio ele já estaria lá fora há tempo.
					conferirSaidaDaCasa(level, p);
					if (segundoCheio) {
						segundo(level, p);
					}
				}
			}
		});
		// Nada se quebra, nada se põe, nenhum baú se abre: a cópia não pode virar fonte de itens.
		PlayerBlockBreakEvents.BEFORE.register((level, jogador, pos, estado, entidadeDeBloco) ->
				level.dimension() != DIMENSAO || jogador.isCreative());
		UseBlockCallback.EVENT.register((jogador, level, mao, acerto) -> {
			if (level.dimension() != DIMENSAO || jogador.isCreative() || jogador.isSpectator()) {
				return InteractionResult.PASS;
			}
			Block bloco = level.getBlockState(acerto.getBlockPos()).getBlock();
			if (bloco instanceof BedBlock) {
				if (jogador instanceof ServerPlayer p) {
					voltar(p, "CAMA");
				}
				return InteractionResult.SUCCESS;
			}
			return bloco instanceof DoorBlock || bloco instanceof TrapDoorBlock || bloco instanceof FenceGateBlock
					? InteractionResult.PASS : InteractionResult.FAIL;
		});
		// Morrer lá é acordar.
		ServerLivingEntityEvents.ALLOW_DEATH.register((entidade, fonte, dano) -> {
			if (entidade instanceof ServerPlayer p && p.level().dimension() == DIMENSAO) {
				p.setHealth(4.0F);
				voltar(p, "MORTE");
				return false;
			}
			return true;
		});
	}

	static boolean existe(MinecraftServer server) {
		return server.getLevel(DIMENSAO) != null;
	}

	// =====================================================================
	// Ir
	// =====================================================================

	/** O que acontece quando ele deita: nada, ou ele é levado, e por quê. */
	enum AoDeitar {
		NADA, SORTEIO, CARTA, GARANTIDA
	}

	/**
	 * A decisão de quando ele deita. Função pura, para ser testada sem mundo.
	 *
	 * A carta do baralho passa por cima de tudo, uma vez. Quem nunca foi e já deitou três noites vai (a primeira
	 * ida garantida). Depois de uma visita, pelo menos três dias de jogo até a seguinte. No resto é sorteio, e a
	 * primeira é mais provável que as seguintes. "noites" já conta a noite de agora.
	 */
	static AoDeitar decidir(int visitas, boolean marcado, int diasDesdeAUltima, int noites, float sorteio) {
		if (marcado) {
			return AoDeitar.CARTA;
		}
		if (visitas == 0 && noites >= NOITES_ATE_A_PRIMEIRA) {
			return AoDeitar.GARANTIDA;
		}
		if (visitas > 0 && diasDesdeAUltima < DIAS_ENTRE_VISITAS) {
			return AoDeitar.NADA;
		}
		return sorteio < (visitas == 0 ? CHANCE_PRIMEIRA : CHANCE_SEGUINTES) ? AoDeitar.SORTEIO : AoDeitar.NADA;
	}

	/** A decisão acima chega a olhar o sorteio? (Para só gastar um número do jogador quando ele vale.) */
	static boolean dependeDoSorteio(int visitas, boolean marcado, int diasDesdeAUltima, int noites) {
		return decidir(visitas, marcado, diasDesdeAUltima, noites, 0.0F) == AoDeitar.SORTEIO;
	}

	/**
	 * Conta a noite e decide. Enquanto ele nunca foi, cada dia de jogo em que deita conta uma noite (deitar duas
	 * vezes na mesma noite conta uma só), e o log diz em que noite está. Mexe na Memoria que recebe; quem chama salva.
	 * sorteioFixo: só para os testes; no jogo o número vem do gerador do jogador, e só quando a decisão depende dele.
	 */
	private static AoDeitar avaliar(ServerPlayer p, Memoria m, int dia, long seg, @Nullable Float sorteioFixo) {
		int visitas = m.get(VISITAS);
		boolean marcado = m.get(MARCADO) == 1;
		if (visitas == 0 && m.get(NOITE_DIA) != dia + 1) {
			m.set(NOITE_DIA, dia + 1);
			m.add(NOITES, 1);
		}
		int noites = m.get(NOITES);
		int dias = dia - m.get(ULTIMO_DIA);
		float sorteio = sorteioFixo != null ? sorteioFixo
				: dependeDoSorteio(visitas, marcado, dias, noites) ? p.getRandom().nextFloat() : 1.0F;
		AoDeitar decisao = decidir(visitas, marcado, dias, noites, sorteio);
		if (visitas == 0) {
			Depuracao.log(p, seg, "AVESSO deitou noite=" + noites + "/" + NOITES_ATE_A_PRIMEIRA + " decisao=" + decisao);
		}
		return decisao;
	}

	/** Ele deitou. Da fase 3 em diante, em vez de dormir ele pode ser levado; a primeira ida é garantida. */
	static void aoDeitar(ServerPlayer p) {
		ServerLevel mundo = p.level();
		Memoria m = Memoria.de(p);
		if (mundo.dimension() != Level.OVERWORLD || !existe(mundo.getServer()) || !Rede.temCliente(p)
				|| m.get(Memoria.FASE) < 3 || m.get(DENTRO) == 1) {
			return;
		}
		int dia = (int) (mundo.getDefaultClockTime() / 24000L);
		long seg = mundo.getGameTime() / 20;
		AoDeitar decisao = avaliar(p, m, dia, seg, null);
		// A garantia não é saída de graça de uma caçada: com ele sendo caçado, fica para a próxima vez que deitar.
		// (O sorteio e a carta continuam como eram; deitar no meio da caçada é decisão de desenho ainda aberta.)
		EstadoJogador e = Diretor.estadoParaTeste(p);
		if (decisao == AoDeitar.GARANTIDA && e.criatura != null && !e.criatura.isRemoved()
				&& e.criatura.getModo() == HospedeEntity.Modo.CACAR) {
			Depuracao.log(p, seg, "AVESSO garantia adiada motivo=CACADA");
			decisao = AoDeitar.NADA;
		}
		if (decisao == AoDeitar.CARTA) {
			m.set(MARCADO, 0);
		}
		m.salvar();
		if (decisao == AoDeitar.NADA) {
			return;
		}
		String origem = decisao == AoDeitar.GARANTIDA ? "SONO_GARANTIDO" : "SONO";
		// Dois segundos de olhos fechados na cama, e então não é sono.
		Diretor.agendar(mundo, 40, () -> {
			if (!p.isRemoved() && p.isSleeping() && p.level() == mundo) {
				levar(p, origem, false);
			}
		});
	}

	/**
	 * Só para os testes: conta a noite e decide como aoDeitar, sem levar ninguém e sem precisar da dimensão
	 * (que o servidor de teste não carrega). Devolve "FORA" antes da fase 3, ou a decisão e a noite: "NADA noite=2".
	 */
	public static String aoDeitarParaTeste(ServerPlayer p, int dia, float sorteio) {
		Memoria m = Memoria.de(p);
		if (m.get(Memoria.FASE) < 3 || m.get(DENTRO) == 1) {
			return "FORA";
		}
		AoDeitar decisao = avaliar(p, m, dia, p.level().getGameTime() / 20, sorteio);
		m.salvar();
		return decisao + " noite=" + m.get(NOITES);
	}

	/** Só para os testes: a próxima captura leva para lá, sem sorteio (e sem exigir uma visita anterior). */
	public static boolean forcarNaProximaCaptura;

	/**
	 * Ele foi pego. Em parte das vezes, em vez de acordar deslocado, acorda do outro lado. Só depois de já ter
	 * estado lá uma vez (a primeira é sempre pela cama), e no máximo uma vez por dia de jogo.
	 */
	static boolean sorteiaCaptura(ServerLevel mundo, ServerPlayer p, boolean teste) {
		if (mundo.dimension() != Level.OVERWORLD || !existe(mundo.getServer())) {
			return false;
		}
		if (forcarNaProximaCaptura) {
			forcarNaProximaCaptura = false;
			return true;
		}
		Memoria m = Memoria.de(p);
		if (teste || !Rede.temCliente(p) || m.get(VISITAS) < 1 || m.get(DENTRO) == 1) {
			return false;
		}
		int dia = (int) (mundo.getDefaultClockTime() / 24000L);
		return dia - m.get(ULTIMO_DIA) >= 1 && p.getRandom().nextFloat() < 0.35F;
	}

	/**
	 * A tela já está preta (é o apagão da captura): atravessa agora, e a tela só abre três segundos depois,
	 * como na captura comum. Ele volta para o ponto onde foi pego.
	 */
	static void atravessarNaCaptura(ServerLevel mundo, ServerPlayer p, boolean teste) {
		ServerLevel avesso = mundo.getServer().getLevel(DIMENSAO);
		if (avesso == null) {
			return;
		}
		Memoria m = Memoria.de(p);
		m.set(DENTRO, 1);
		m.salvar();
		Depuracao.log(p, mundo.getGameTime() / 20, "AVESSO levado origem=CAPTURA visita=" + (m.get(VISITAS) + 1)
				+ " teste=" + (teste ? "sim" : "nao"));
		atravessar(mundo, avesso, p, teste, 60);
	}

	/** Leva o jogador agora. Abre e salva a Memoria: chamar de fora do tick do Diretor. */
	static boolean levar(ServerPlayer p, String origem, boolean teste) {
		ServerLevel mundo = p.level();
		ServerLevel avesso = mundo.getServer().getLevel(DIMENSAO);
		Memoria m = Memoria.de(p);
		EstadoJogador e = Diretor.estadoParaTeste(p);
		if (avesso == null || mundo.dimension() != Level.OVERWORLD || m.get(DENTRO) == 1 || e.avessoSaindo) {
			return false;
		}
		if (e.criatura != null && !e.criatura.isRemoved()) {
			e.criatura.sumir(mundo, false, "AVESSO");
		}
		m.set(DENTRO, 1);
		m.salvar();
		Rede.efeito(p, PacoteEfeito.Tipo.APAGAO, 40, 1.0F);
		Diretor.emudecer(mundo, p, 6, "AVESSO");
		Depuracao.log(p, mundo.getGameTime() / 20, "AVESSO levado origem=" + origem + " visita=" + (m.get(VISITAS) + 1)
				+ " teste=" + (teste ? "sim" : "nao"));
		Diretor.agendar(mundo, 16, () -> atravessar(mundo, avesso, p, teste, 0));
		return true;
	}

	private static void atravessar(ServerLevel mundo, ServerLevel avesso, ServerPlayer p, boolean teste, int esperaParaAbrir) {
		Memoria m = Memoria.de(p);
		if (p.isRemoved() || p.hasDisconnected() || p.level() != mundo) {
			m.set(DENTRO, 0);
			m.salvar();
			return;
		}
		if (p.isSleeping()) {
			p.stopSleepInBed(true, false);
		}
		EstadoJogador e = Diretor.estadoParaTeste(p);
		RandomSource sorte = p.getRandom();
		int visita = m.get(VISITAS) + 1;
		BlockPos ancora = p.blockPosition();
		m.set(VOLTA_X, ancora.getX());
		m.set(VOLTA_Y, ancora.getY());
		m.set(VOLTA_Z, ancora.getZ());
		m.salvar();

		boolean espelho = espelhada(p.getUUID(), visita);
		int erros = copiar(mundo, avesso, ancora, visita, sorte, espelho);

		long tick = mundo.getGameTime();
		e.avessoAncora = ancora;
		e.avessoDesde = tick;
		e.avessoAte = tick + 20L * (visita == 1 ? 45 + sorte.nextInt(31) : 60 + sorte.nextInt(91));
		e.avessoVisita = visita;
		e.avessoVulto = false;
		e.avessoVem = false;
		e.avessoTeste = teste;
		e.levadoPosto = Levado.mostrar(avesso, p, ancora, visita, RAIO, espelho);
		p.teleportTo(avesso, p.getX(), p.getY(), p.getZ(), Set.of(), p.getYRot(), p.getXRot(), false);
		p.fallDistance = 0;
		sentir(p, e, 0.0F);
		if (espelho) {
			Depuracao.log(p, tick / 20, "AVESSO espelho visita=" + visita);
		}
		if (esperaParaAbrir <= 0) {
			Rede.efeito(p, PacoteEfeito.Tipo.ACORDAR, 60, 1.0F);
		} else {
			Diretor.agendar(mundo, esperaParaAbrir, () -> {
				if (!p.isRemoved()) {
					Rede.efeito(p, PacoteEfeito.Tipo.ACORDAR, 60, 1.0F);
					ModSons.tocarNaCabeca(p, ModSons.Som.DESPERTAR, 0.6F, 1.0F);
				}
			});
		}
		Depuracao.log(p, tick / 20, String.format(Locale.ROOT, "AVESSO chegou visita=%d ancora=%s duracao=%ds erros=%d",
				visita, ancora.toShortString(), (e.avessoAte - tick) / 20, erros));
	}

	/**
	 * Copia a região em volta da âncora para as mesmas coordenadas do Avesso, apagada e vazia. Sobrescreve o que
	 * houver lá (inclusive o que sobrou da visita anterior). Devolve quantos blocos "errados" a visita ganhou.
	 */
	static int copiar(ServerLevel mundo, ServerLevel avesso, BlockPos ancora, int visita, RandomSource sorte) {
		return copiar(mundo, avesso, ancora, visita, sorte, false);
	}

	/**
	 * O espelho (0.9.0-alpha48, do 15/12 e da proposta 4.7 de 20/12): a cópia com leste e oeste trocados em volta da
	 * âncora. Ele acorda no mesmo lugar (a âncora é o eixo), e a casa é a dele, com a porta do lado errado. A segunda
	 * visita pelo sono é sempre espelhada; a terceira nunca (ela tem o seu erro, a fatia repetida); da quarta em diante,
	 * metade (hash do UUID e da visita, sem gerador). Só
	 * nas visitas pelo sono: na virada do Véu ele não está na âncora, e no espelho o lugar dele seria outro (podia ser
	 * dentro de uma parede).
	 */
	public static boolean espelhada(java.util.UUID id, int visita) {
		return visita == 2 || (visita >= 4 && Relance.sorteioDaNoite(id, visita * 97 + 3) < 0.5F);
	}

	/** De onde vem o bloco da cópia em `pos`: o espelho (se houver) e depois a fatia repetida da terceira visita. */
	public static BlockPos origem(BlockPos pos, BlockPos ancora, int visita, boolean espelho) {
		BlockPos p = espelho ? new BlockPos(2 * ancora.getX() - pos.getX(), pos.getY(), pos.getZ()) : pos;
		return fonte(p, ancora, visita);
	}

	/** O bloco que a cópia põe em `pos`. */
	public static BlockState copiaDe(ServerLevel mundo, BlockPos pos, BlockPos ancora, int visita, boolean espelho) {
		BlockState s = apagado(mundo.getBlockState(origem(pos, ancora, visita, espelho)));
		return espelho ? s.mirror(net.minecraft.world.level.block.Mirror.FRONT_BACK) : s;
	}

	static int copiar(ServerLevel mundo, ServerLevel avesso, BlockPos ancora, int visita, RandomSource sorte, boolean espelho) {
		BlockPos de = ancora.offset(-RAIO, -ABAIXO, -RAIO);
		BlockPos ate = ancora.offset(RAIO, ACIMA, RAIO);
		// Gera os chunks de lá antes de escrever neles.
		for (int cx = de.getX() >> 4; cx <= ate.getX() >> 4; cx++) {
			for (int cz = de.getZ() >> 4; cz <= ate.getZ() >> 4; cz++) {
				avesso.getChunk(cx, cz);
			}
		}
		// O que ficou caído da outra vez não volta.
		for (ItemEntity item : avesso.getEntitiesOfClass(ItemEntity.class, AABB.encapsulatingFullBlocks(de, ate))) {
			item.discard();
		}
		int sinal = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
		List<BlockPos> paredes = new ArrayList<>();
		int minY = Math.max(mundo.getMinY(), de.getY());
		int maxY = Math.min(mundo.getMaxY() - 1, ate.getY());
		for (BlockPos pos : BlockPos.betweenClosed(de.getX(), minY, de.getZ(), ate.getX(), maxY, ate.getZ())) {
			BlockState copia = copiaDe(mundo, pos, ancora, visita, espelho);
			if (!avesso.getBlockState(pos).equals(copia)) {
				avesso.setBlock(pos, copia, sinal);
			}
			// Parede: bloco cheio, feito por gente (não é o chão do mundo), com ar de um lado.
			BlockPos de0 = origem(pos, ancora, visita, espelho);
			if (visita >= 2 && copia.isSolidRender() && pos.getY() >= ancora.getY() && pos.getY() <= ancora.getY() + 2
					&& mundo.getBlockState(de0.north()).isAir() != mundo.getBlockState(de0.south()).isAir()) {
				paredes.add(pos.immutable());
			}
		}
		// Da segunda visita em diante, a cópia erra: blocos de parede faltando, dois a mais por visita.
		int erros = 0;
		for (int i = 0; i < Math.min(6, 2 * (visita - 1)) && !paredes.isEmpty(); i++) {
			avesso.setBlock(paredes.remove(sorte.nextInt(paredes.size())), Blocks.AIR.defaultBlockState(), sinal);
			erros++;
		}
		return erros;
	}

	/**
	 * De onde vem cada bloco da cópia. Até a segunda visita, do mesmo lugar. Da terceira em diante a medida
	 * está errada: dois blocos a leste do jogador há uma fatia repetida, e tudo depois dela está um bloco mais
	 * longe. A sala em que ele está ficou um bloco mais comprida, e nada mais mudou.
	 */
	public static BlockPos fonte(BlockPos pos, BlockPos ancora, int visita) {
		return visita >= 3 && pos.getX() > ancora.getX() + 2 ? pos.west() : pos;
	}

	/** O mesmo bloco, sem luz e sem vida: é assim que ele existe do outro lado. */
	public static BlockState apagado(BlockState s) {
		if (s.isAir()) {
			return s;
		}
		if (s.is(Blocks.SPAWNER) || s.is(Blocks.FIRE) || s.is(Blocks.SOUL_FIRE)) {
			return Blocks.AIR.defaultBlockState();
		}
		if (s.getFluidState().is(Fluids.LAVA) || s.getFluidState().is(Fluids.FLOWING_LAVA)) {
			return s.getFluidState().isSource() ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.AIR.defaultBlockState();
		}
		if (s.hasProperty(BlockStateProperties.LIT) && s.getValue(BlockStateProperties.LIT)) {
			s = s.setValue(BlockStateProperties.LIT, false);
		}
		if (s.getLightEmission() > 0) {
			return s.isSolidRender() ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : Blocks.AIR.defaultBlockState();
		}
		if (s.getBlock() instanceof DoorBlock && !s.is(Blocks.IRON_DOOR) && s.hasProperty(BlockStateProperties.OPEN)) {
			return s.setValue(BlockStateProperties.OPEN, true);
		}
		return s;
	}

	// =====================================================================
	// A virada (0.9.0-alpha35)
	// =====================================================================

	/**
	 * Um Véu que fecha com ele aqui vira? Função pura. Em casa e debaixo de teto (é a casa dele que vira, não o
	 * campo), da fase 3 em diante, só depois da primeira ida (que é sempre pela cama), no mesmo intervalo de dias
	 * das visitas pelo sono, sozinho, e não estando lá já.
	 */
	static boolean viraNoVeu(boolean emCasa, boolean comTeto, int fase, int visitas, int diasDesdeAUltima,
			boolean sozinho, boolean jaDentro) {
		return emCasa && comTeto && fase >= 3 && visitas >= 1 && diasDesdeAUltima >= DIAS_ENTRE_VISITAS && sozinho && !jaDentro;
	}

	/** Numa visita que começou virando, ele saiu da casa? Função pura: debaixo do céu, depois dos dois primeiros segundos. */
	static boolean saiuDaCasa(long ticksLaDentro, boolean ceuAberto) {
		return ticksLaDentro >= VIRADA_SAIDA_APOS && ceuAberto;
	}

	private static boolean podeVirar(ServerPlayer p, Memoria m, EstadoJogador e) {
		ServerLevel mundo = p.level();
		if (mundo.dimension() != Level.OVERWORLD || !existe(mundo.getServer()) || !Rede.temCliente(p) || e.avessoSaindo) {
			return false;
		}
		return podeVirarAqui(mundo, p, m, e);
	}

	/** As condições da virada que não dependem da dimensão nem do cliente (é o que o teste de servidor alcança). */
	private static boolean podeVirarAqui(ServerLevel mundo, ServerPlayer p, Memoria m, EstadoJogador e) {
		boolean comTeto = !mundo.canSeeSky(BlockPos.containing(p.getX(), p.getEyeY(), p.getZ()));
		boolean sozinho = true;
		for (ServerPlayer outro : mundo.players()) {
			if (outro != p && !outro.isSpectator() && outro.distanceToSqr(p) < VIRADA_SOZINHO * VIRADA_SOZINHO) {
				sozinho = false;
			}
		}
		int dia = (int) (mundo.getDefaultClockTime() / 24000L);
		return viraNoVeu(e.contexto == ContextoMundo.Tipo.CASA, comTeto, m.get(Memoria.FASE), m.get(VISITAS),
				dia - m.get(ULTIMO_DIA), sozinho, m.get(DENTRO) == 1);
	}

	/** Só para os testes de servidor: as condições da virada aqui e agora, sem a dimensão e sem cliente. */
	public static boolean podeVirarParaTeste(ServerPlayer p) {
		return podeVirarAqui(p.level(), p, Memoria.de(p), Diretor.estadoParaTeste(p));
	}

	/** Só para os testes: o que a saída pela porta está vendo agora (para a mensagem de um teste que falha). */
	public static String saidaParaTeste(ServerPlayer p) {
		EstadoJogador e = Diretor.estadoParaTeste(p);
		ServerLevel level = p.level();
		BlockPos acima = null;
		for (int y = Mth.floor(p.getEyeY()) + 1; y < Mth.floor(p.getEyeY()) + 40 && acima == null; y++) {
			BlockPos pos = new BlockPos(p.getBlockX(), y, p.getBlockZ());
			if (!level.getBlockState(pos).isAir()) {
				acima = pos;
			}
		}
		return String.format(Locale.ROOT, "virada=%s saindo=%s ate=%d desde=%d agora=%d altura=%d olho=%.2f pos=%s acima=%s %s",
				e.avessoVirada, e.avessoSaindo, e.avessoAte, e.avessoDesde, level.getGameTime(),
				level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getBlockX(), p.getBlockZ()), p.getEyeY(),
				p.blockPosition().toShortString(), acima == null ? "nada" : acima.toShortString(),
				acima == null ? "" : level.getBlockState(acima).toString());
	}

	/** Só para os testes: o Véu aberto agora já deixou a casa copiada do outro lado? */
	public static boolean viradaPreparadaParaTeste(ServerPlayer p) {
		return Diretor.estadoParaTeste(p).veuVirada;
	}

	/**
	 * O Véu está abrindo, com a tela fechada: se ele pode virar, a casa já é copiada do outro lado agora, para que
	 * no fim do Véu a troca seja só a troca. Devolve se ficou preparada. Usa o gerador do jogador (apresentação).
	 */
	static boolean prepararVirada(ServerLevel mundo, ServerPlayer p, Memoria m, EstadoJogador e, boolean teste) {
		e.veuVirada = false;
		e.veuViradaTeste = teste;
		e.veuViradaAncora = null;
		ServerLevel avesso = mundo.getServer().getLevel(DIMENSAO);
		if (avesso == null || !podeVirar(p, m, e)) {
			return false;
		}
		BlockPos ancora = p.blockPosition();
		int visita = m.get(VISITAS) + 1;
		int erros = copiar(mundo, avesso, ancora, visita, p.getRandom());
		e.veuVirada = true;
		e.veuViradaAncora = ancora;
		Depuracao.log(p, mundo.getGameTime() / 20, String.format(Locale.ROOT, "VIRADA preparada ancora=%s visita=%d erros=%d",
				ancora.toShortString(), visita, erros));
		return true;
	}

	/**
	 * O Véu está fechando pelo tempo, com a tela fechada. Se a virada foi preparada e ele continua em casa, perto da
	 * cópia, ele vira e o método devolve true (o Véu não devolve o mundo). Senão o Véu passa como sempre.
	 */
	static boolean virarNoFimDoVeu(ServerLevel mundo, ServerPlayer p, EstadoJogador e) {
		boolean teste = e.veuViradaTeste;
		boolean preparada = e.veuVirada;
		BlockPos ancora = e.veuViradaAncora;
		e.veuVirada = false;
		e.veuViradaAncora = null;
		if (!preparada || ancora == null || p.isRemoved() || p.level() != mundo) {
			return false;
		}
		ServerLevel avesso = mundo.getServer().getLevel(DIMENSAO);
		Memoria m = Memoria.de(p);
		long seg = mundo.getGameTime() / 20;
		if (avesso == null || !podeVirar(p, m, e)) {
			Depuracao.log(p, seg, "VIRADA desfeita motivo=SAIU_DE_CASA");
			return false;
		}
		if (p.blockPosition().distSqr(ancora) > VIRADA_FOLGA * VIRADA_FOLGA) {
			Depuracao.log(p, seg, "VIRADA desfeita motivo=LONGE_DA_COPIA");
			return false;
		}
		virar(mundo, avesso, p, e, ancora, teste);
		return true;
	}

	private static void virar(ServerLevel mundo, ServerLevel avesso, ServerPlayer p, EstadoJogador e, BlockPos ancora, boolean teste) {
		Memoria m = Memoria.de(p);
		if (e.criatura != null && !e.criatura.isRemoved()) {
			e.criatura.sumir(mundo, false, "VIRADA");
		}
		if (p.isSleeping()) {
			p.stopSleepInBed(true, false);
		}
		int visita = m.get(VISITAS) + 1;
		BlockPos aqui = p.blockPosition();
		m.set(DENTRO, 1);
		m.set(VOLTA_X, aqui.getX());
		m.set(VOLTA_Y, aqui.getY());
		m.set(VOLTA_Z, aqui.getZ());
		m.salvar();
		long tick = mundo.getGameTime();
		e.avessoAncora = ancora;
		e.avessoDesde = tick;
		e.avessoAte = tick + 20L * (60 + p.getRandom().nextInt(91));
		e.avessoVisita = visita;
		e.avessoVulto = false;
		e.avessoVem = false;
		e.avessoTeste = teste;
		e.avessoVirada = true;
		e.levadoPosto = Levado.mostrar(avesso, p, ancora, visita, RAIO, false);
		p.teleportTo(avesso, p.getX(), p.getY(), p.getZ(), Set.of(), p.getYRot(), p.getXRot(), false);
		p.fallDistance = 0;
		sentir(p, e, 0.0F);
		Depuracao.log(p, tick / 20, "AVESSO levado origem=VIRADA visita=" + visita + " teste=" + (teste ? "sim" : "nao"));
		Depuracao.log(p, tick / 20, String.format(Locale.ROOT, "AVESSO chegou visita=%d ancora=%s duracao=%ds erros=0 virada=sim",
				visita, ancora.toShortString(), (e.avessoAte - tick) / 20));
	}

	/** A cada tick, lá dentro: numa visita que começou virando, pôr a cabeça debaixo do céu é sair da casa. */
	private static void conferirSaidaDaCasa(ServerLevel avesso, ServerPlayer p) {
		EstadoJogador e = Diretor.estadoParaTeste(p);
		if (!e.avessoVirada || e.avessoSaindo || e.avessoAte == 0) {
			return;
		}
		boolean ceu = semTetoNaCopia(avesso, p, e.avessoAncora);
		if (saiuDaCasa(avesso.getGameTime() - e.avessoDesde, ceu)) {
			sairPelaPorta(p);
		}
	}

	/**
	 * Nada que tenha corpo cobre a cabeça dele dentro da altura da cópia? É o "debaixo do céu" da saída pela porta.
	 * Pela forma, não pela luz: lá a luz do céu nunca chega a 15 (o céu é escuro de propósito), e o canSeeSky do jogo
	 * é "luz do céu 15". E só dentro da cópia: acima dela o terreno é o de lá, que num mundo plano (o dos testes de
	 * cliente) é rocha até o Y 63.
	 */
	private static boolean semTetoNaCopia(ServerLevel avesso, ServerPlayer p, @Nullable BlockPos ancora) {
		int topo = ancora != null ? ancora.getY() + ACIMA : Mth.floor(p.getEyeY()) + ACIMA;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int y = Mth.floor(p.getEyeY()) + 1; y <= topo; y++) {
			pos.set(p.getBlockX(), y, p.getBlockZ());
			if (avesso.getBlockState(pos).blocksMotion()) {
				return false;
			}
		}
		return true;
	}

	/** Saiu da casa do outro lado: uma piscada, e ele está do lado de fora da casa de verdade, no mesmo ponto. */
	private static void sairPelaPorta(ServerPlayer p) {
		ServerLevel mundo = p.level().getServer().overworld();
		EstadoJogador e = Diretor.estadoParaTeste(p);
		e.avessoSaindo = true;
		Rede.efeito(p, PacoteEfeito.Tipo.PISCAR, 12, 1.0F);
		Depuracao.log(p, mundo.getGameTime() / 20, "AVESSO saindo motivo=PORTA");
		Diretor.agendar(mundo, 5, () -> chegarPelaPorta(mundo, p, e));
	}

	private static void chegarPelaPorta(ServerLevel mundo, ServerPlayer p, EstadoJogador e) {
		e.avessoSaindo = false;
		e.avessoVirada = false;
		if (p.isRemoved() || p.hasDisconnected()) {
			e.avessoAte = 0;
			return;
		}
		Memoria m = Memoria.de(p);
		long tick = mundo.getGameTime();
		if (e.criatura != null && !e.criatura.isRemoved() && e.criatura.level().dimension() == DIMENSAO) {
			e.criatura.discard();
		}
		boolean teste = e.avessoTeste;
		long ficou = e.avessoDesde > 0 ? (tick - e.avessoDesde) / 20 : 0;
		p.teleportTo(mundo, p.getX(), p.getY(), p.getZ(), Set.of(), p.getYRot(), p.getXRot(), false);
		p.fallDistance = 0;
		m.set(DENTRO, 0);
		if (!teste && e.avessoAte != 0) {
			m.add(VISITAS, 1);
			m.set(ULTIMO_DIA, (int) (mundo.getDefaultClockTime() / 24000L));
		}
		m.salvar();
		Levado.tirar(mundo.getServer().getLevel(DIMENSAO), e.levadoPosto);
		e.levadoPosto = null;
		if (e.avessoAte != 0 && e.avessoAncora != null) {
			// Ele está do lado de fora, e o baú, fechado lá dentro.
			String levou = Levado.naVolta(mundo, p, e.avessoAncora, teste);
			OQueFica.naVolta(mundo, p, teste, !"nada".equals(levou));
		}
		e.avessoAte = 0;
		e.avessoAncora = null;
		e.sentidos = PacoteSentidos.NEUTRO;
		Rede.enviar(p, PacoteSentidos.NEUTRO);
		// Do lado de fora está tudo normal: nada apagado, nenhum resíduo. Só o Diretor o deixa em paz um pouco.
		e.treguaAte = Math.max(e.treguaAte, tick + 20L * 120);
		Depuracao.log(p, tick / 20, String.format(Locale.ROOT, "AVESSO voltou motivo=PORTA ficou=%ds visitas=%d residuo=0 pos=%s",
				ficou, m.get(VISITAS), p.blockPosition().toShortString()));
	}

	// =====================================================================
	// Lá dentro
	// =====================================================================

	private static void segundo(ServerLevel avesso, ServerPlayer p) {
		EstadoJogador e = Diretor.estadoParaTeste(p);
		long tick = avesso.getGameTime();
		if (e.avessoSaindo) {
			return;
		}
		if (e.levadoPosto != null && Levado.conferirAchado(avesso, p, e.levadoPosto)) {
			e.levadoPosto = null;
		}
		if (e.avessoAte == 0 || e.avessoAncora == null) {
			// Está aqui sem visita em curso (o servidor reiniciou com ele dentro, ou veio por comando): devolve.
			if (!p.isCreative() && !p.isSpectator()) {
				voltar(p, "SEM_VISITA");
			}
			return;
		}
		double longe = Math.sqrt(p.blockPosition().distSqr(e.avessoAncora));
		if (tick >= e.avessoAte) {
			voltar(p, "TEMPO");
			return;
		}
		if (longe > LONGE_DEMAIS) {
			voltar(p, "LONGE");
			return;
		}
		// Da segunda visita em diante, depois de vinte segundos, ele está lá: de lado, parado. Lá, olhar para
		// ele não o faz sumir.
		if (e.avessoVisita >= 2 && !e.avessoVulto && tick - e.avessoDesde >= 20 * VULTO_AOS) {
			e.avessoVulto = true;
			int resta = (int) Math.max(60, e.avessoAte - tick + 40);
			boolean veio = Diretor.invocar(avesso, p, e, HospedeEntity.Modo.AVESSO, 75, 130, 10, 16, resta, 1.0, false,
					PedidoManifestacao.deOrigem(HospedeEntity.Origem.OLHO, null));
			Depuracao.log(p, tick / 20, "AVESSO vulto=" + (veio ? "sim" : "nao_coube"));
		}
		HospedeEntity h = e.criatura;
		boolean olhando = h != null && !h.isRemoved() && h.level() == avesso;
		// Da terceira em diante, aos quarenta e cinco segundos ele vem. Devagar, sem parar, olhado ou não.
		if (e.avessoVisita >= 3 && olhando && !e.avessoVem && tick - e.avessoDesde >= 20 * VEM_AOS) {
			e.avessoVem = true;
			h.virNoAvesso();
			Depuracao.log(p, tick / 20, String.format(Locale.ROOT, "AVESSO ele vem dist=%.0f", Math.sqrt(h.distanceToSqr(p))));
		}
		sentir(p, e, olhando ? 0.6F : 0.0F);
	}

	/** O que o cliente mostra lá: a cor e o som do Avesso, a neblina perto, nenhuma música. */
	private static void sentir(ServerPlayer p, EstadoJogador e, float vigia) {
		e.sentidos = new PacoteSentidos(0.9F, vigia, 0.0F, 0.6F, PacoteSentidos.FLAG_AVESSO | PacoteSentidos.FLAG_SEM_MUSICA);
		Rede.enviar(p, e.sentidos);
	}

	// =====================================================================
	// Voltar
	// =====================================================================

	/** Ele encostou no jogador (chamado pela criatura). Do outro lado isso é acordar, e mais nada. */
	public static void tocado(ServerPlayer p) {
		if (p.level().dimension() == DIMENSAO) {
			voltar(p, "TOCADO");
		}
	}

	/** Só para os testes: põe ao lado do jogador a criatura como ela é do outro lado, parada ou já vindo. */
	public static boolean criaturaParaTeste(ServerPlayer p, boolean vem) {
		EstadoJogador e = Diretor.estadoParaTeste(p);
		boolean veio = Diretor.invocar(p.level(), p, e, HospedeEntity.Modo.AVESSO, 75, 130, 10, 16, 20 * 120, 1.0, false,
				PedidoManifestacao.deOrigem(HospedeEntity.Origem.COMANDO, null));
		if (veio && vem && e.criatura != null) {
			e.criatura.virNoAvesso();
		}
		return veio;
	}

	/** "Acordar": apagão, e ele está de volta no ponto de onde saiu. */
	static void voltar(ServerPlayer p, String motivo) {
		MinecraftServer server = p.level().getServer();
		ServerLevel mundo = server.overworld();
		EstadoJogador e = Diretor.estadoParaTeste(p);
		if (e.avessoSaindo) {
			return;
		}
		e.avessoSaindo = true;
		Rede.efeito(p, PacoteEfeito.Tipo.APAGAO, 30, 1.0F);
		Depuracao.log(p, mundo.getGameTime() / 20, "AVESSO saindo motivo=" + motivo);
		Diretor.agendar(mundo, 12, () -> chegarDeVolta(mundo, p, e, motivo));
	}

	private static void chegarDeVolta(ServerLevel mundo, ServerPlayer p, EstadoJogador e, String motivo) {
		e.avessoSaindo = false;
		e.avessoVirada = false;
		if (p.isRemoved() || p.hasDisconnected()) {
			// Saiu do jogo no meio do apagão: ao voltar, cai em "sem visita em curso" e é devolvido.
			e.avessoAte = 0;
			return;
		}
		Memoria m = Memoria.de(p);
		long tick = mundo.getGameTime();
		if (e.criatura != null && !e.criatura.isRemoved() && e.criatura.level().dimension() == DIMENSAO) {
			e.criatura.discard();
		}
		boolean temVolta = m.get(DENTRO) == 1;
		BlockPos volta = temVolta ? new BlockPos(m.get(VOLTA_X), m.get(VOLTA_Y), m.get(VOLTA_Z)) : mundo.getRespawnData().pos();
		boolean teste = e.avessoTeste;
		long ficou = e.avessoDesde > 0 ? (tick - e.avessoDesde) / 20 : 0;
		p.teleportTo(mundo, volta.getX() + 0.5, volta.getY(), volta.getZ() + 0.5, Set.of(), p.getYRot(), p.getXRot(), false);
		p.fallDistance = 0;
		p.clearFire();
		if (p.getHealth() < 4.0F) {
			p.setHealth(4.0F);
		}
		m.set(DENTRO, 0);
		if (!teste && e.avessoAte != 0) {
			m.add(VISITAS, 1);
			m.set(ULTIMO_DIA, (int) (mundo.getDefaultClockTime() / 24000L));
		}
		m.salvar();
		// O que ele não pegou sai de lá (continua guardado). E, de olhos ainda fechados, pode ir outra coisa.
		Levado.tirar(mundo.getServer().getLevel(DIMENSAO), e.levadoPosto);
		e.levadoPosto = null;
		if (e.avessoAte != 0) {
			String levou = Levado.naVolta(mundo, p, e.avessoAncora != null ? e.avessoAncora : volta, teste);
			OQueFica.naVolta(mundo, p, teste, !"nada".equals(levou));
		}
		e.avessoAte = 0;
		e.avessoAncora = null;
		e.sentidos = PacoteSentidos.NEUTRO;
		Rede.enviar(p, PacoteSentidos.NEUTRO);
		Rede.efeito(p, PacoteEfeito.Tipo.ACORDAR, 60, 1.0F);
		// O que ele traz de volta é dúvida: por alguns minutos, uma ou duas luzes da casa de verdade estão apagadas.
		// E o Diretor o deixa em paz por dois minutos.
		int residuo = ApoioCaca.apagarLuzPerto(mundo, p, volta, 10, 20 * (120 + p.getRandom().nextInt(181)), 1 + p.getRandom().nextInt(2));
		e.treguaAte = Math.max(e.treguaAte, tick + 20L * 120);
		Depuracao.log(p, tick / 20, String.format(Locale.ROOT, "AVESSO voltou motivo=%s ficou=%ds visitas=%d residuo=%d pos=%s",
				motivo, ficou, m.get(VISITAS), residuo, volta.toShortString()));
	}

	// =====================================================================
	// Testes
	// =====================================================================

	/** Comando de teste e testes automáticos: leva agora (não conta como visita) ou traz de volta. */
	public static String testar(ServerPlayer p, boolean ir) {
		if (!existe(p.level().getServer())) {
			return "a dimensão não existe neste mundo.";
		}
		if (ir) {
			return levar(p, "COMANDO", true) ? "Levado." : "não dá para levar agora (já está lá, ou não está no mundo normal).";
		}
		if (p.level().dimension() != DIMENSAO) {
			return "você não está lá.";
		}
		voltar(p, "COMANDO");
		return "De volta.";
	}

	/** Para os testes: de qual visita é a cópia em que ele está (0 fora de lá). */
	public static int visitaAtual(ServerPlayer p) {
		EstadoJogador e = Diretor.estadoParaTeste(p);
		return e.avessoAte == 0 ? 0 : e.avessoVisita;
	}

	/** Só para os testes: finge que este jogador já esteve lá tantas vezes. Com zero, também nunca deitou. */
	public static void definirVisitas(ServerPlayer p, int visitas) {
		Memoria m = Memoria.de(p);
		m.set(VISITAS, visitas);
		if (visitas == 0) {
			m.set(NOITES, 0);
			m.set(NOITE_DIA, 0);
		}
		m.salvar();
	}
}
