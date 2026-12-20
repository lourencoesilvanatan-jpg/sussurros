package com.sussurros.assombracao;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

import com.sussurros.Sussurros;
import com.sussurros.bloco.Mostruario;
import com.sussurros.registro.ModSons;

/**
 * O que ele leva (0.9.0-alpha36): perder pouco e ir buscar do outro lado. Ver o DESIGN-SPOILERS, "O que ele leva",
 * e as regras da pesquisa aprofundada, 5.5.
 *
 * Na volta de uma visita (da segunda em diante, nunca por comando), uma pilha comum some do baú que o jogador
 * mais abre perto de onde dorme. Não é destruída: fica guardada na Memoria (o tipo e a quantidade), e na próxima
 * visita está do outro lado, deitada em cima da cópia daquele baú. Chegar perto devolve. É a única saída; até lá
 * ela espera, uma visita depois da outra. Um item por vez.
 *
 * Só some o que se repõe: empilhável, sem nome, sem encantamento, sem nada próprio, que não seja valioso nem do mod,
 * e nunca o último (se for a única pilha daquele tipo no baú, vai a metade). Nunca com ele olhando: a volta é de
 * olhos fechados, ou ele está do lado de fora, longe do baú fechado.
 *
 * Não gasta saldo de atenção e não usa o sorteio do mundo (o gerador é o do jogador).
 */
public final class Levado {
	/** "levado:<id do item>" vale a quantidade guardada. Só existe uma chave dessas por vez. */
	static final String PREFIXO = "levado:";
	static final String BAU_X = "levado_bau_x";
	static final String BAU_Y = "levado_bau_y";
	static final String BAU_Z = "levado_bau_z";
	static final String QUANTOS = "levados";
	/** "bau@x,y,z" vale quantas vezes ele abriu aquele baú (os seis mais abertos ficam). */
	static final String BAU = "bau@";
	static final int BAUS_LEMBRADOS = 6;
	/** Até quantos blocos (no plano) do ponto da volta um baú dele conta. */
	static final int PERTO = 24;
	/** Perto assim da coisa, do outro lado, ele pega. */
	static final double PEGA = 2.2;
	static final String ETIQUETA = "sussurros_levado";

	/**
	 * O que nunca some, mesmo sendo empilhável e sem nada próprio. Numa classe à parte para só carregar os itens do
	 * jogo quando for usada (o JUnit das regras puras não tem os itens do jogo).
	 */
	private static final class Valiosos {
		static final Set<Item> TODOS = Set.of(Items.DIAMOND, Items.EMERALD, Items.NETHERITE_INGOT, Items.NETHERITE_SCRAP,
			Items.ANCIENT_DEBRIS, Items.DIAMOND_BLOCK, Items.EMERALD_BLOCK, Items.NETHERITE_BLOCK, Items.GOLD_BLOCK,
			Items.IRON_BLOCK, Items.LAPIS_BLOCK, Items.ENDER_PEARL, Items.ENDER_EYE, Items.BLAZE_ROD, Items.NETHER_STAR,
			Items.EXPERIENCE_BOTTLE, Items.ECHO_SHARD, Items.HEART_OF_THE_SEA, Items.NAME_TAG, Items.GOLDEN_APPLE,
			Items.ENCHANTED_GOLDEN_APPLE, Items.TOTEM_OF_UNDYING);
	}

	/** Onde há uma coisa posta agora, do outro lado (de todos os jogadores): o que tiver a etiqueta e não estiver aqui sobrou. */
	private static final List<Vec3> ATIVOS = new ArrayList<>();
	private static final List<Entity> SOBRAS = new ArrayList<>();

	private Levado() {
	}

	static void inicializar() {
		// Só contagem: o baú abre como sempre.
		UseBlockCallback.EVENT.register((jogador, level, mao, acerto) -> {
			if (jogador instanceof ServerPlayer p && level.dimension() == Level.OVERWORLD && !p.isSpectator()) {
				Block bloco = level.getBlockState(acerto.getBlockPos()).getBlock();
				if (bloco instanceof ChestBlock || bloco instanceof BarrelBlock) {
					anotarBau(p, acerto.getBlockPos());
				}
			}
			return net.minecraft.world.InteractionResult.PASS;
		});
		ServerEntityEvents.ENTITY_LOAD.register((entidade, level) -> {
			if (entidade instanceof Display.ItemDisplay && entidade.entityTags().contains(ETIQUETA) && !ativoPerto(entidade.position())) {
				SOBRAS.add(entidade);
			}
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(Levado::aoParar);
	}

	// =====================================================================
	// Regras (puras)
	// =====================================================================

	/** Some? Só o que se repõe. Função pura, para o JUnit. */
	static boolean comum(boolean empilhavel, boolean temAlgoProprio, boolean valioso, boolean doMod) {
		return empilhavel && !temAlgoProprio && !valioso && !doMod;
	}

	/** Quanto vai: a pilha inteira se houver outra igual no baú, senão a metade (e nada, se só houver um). */
	static int quanto(int naPilha, boolean temOutraIgual) {
		return temOutraIgual ? naPilha : naPilha / 2;
	}

	/** Na volta desta visita, leva? Da segunda volta em diante, nunca por comando, e só se não houver outro esperando. */
	static boolean levaNaVolta(int visitasDepois, boolean teste, boolean jaHaUmEsperando) {
		return !teste && visitasDepois >= 2 && !jaHaUmEsperando;
	}

	/** Onde o baú de cá está na cópia de lá: da terceira visita em diante, o que fica depois da fatia repetida está um bloco a leste. */
	static BlockPos naCopia(BlockPos bau, BlockPos ancora, int visita) {
		return visita >= 3 && bau.getX() + 1 > ancora.getX() + 2 ? bau.east() : bau;
	}

	/** O mesmo, com o espelho (0.9.0-alpha48): a cópia fica do outro lado da âncora, de leste para oeste. */
	static BlockPos naCopia(BlockPos bau, BlockPos ancora, int visita, boolean espelho) {
		BlockPos b = naCopia(bau, ancora, visita);
		return espelho ? new BlockPos(2 * ancora.getX() - b.getX(), b.getY(), b.getZ()) : b;
	}

	// =====================================================================
	// Os baús que ele abre
	// =====================================================================

	static void anotarBau(ServerPlayer p, BlockPos pos) {
		Memoria m = Memoria.de(p);
		String chave = BAU + pos.getX() + "," + pos.getY() + "," + pos.getZ();
		m.add(chave, 1);
		// Fica com os seis mais abertos: o que entra novo empurra o menos aberto.
		List<Map.Entry<String, Integer>> baus = new ArrayList<>();
		for (Map.Entry<String, Integer> en : m.copia().entrySet()) {
			if (en.getKey().startsWith(BAU)) {
				baus.add(en);
			}
		}
		if (baus.size() > BAUS_LEMBRADOS) {
			Map.Entry<String, Integer> menor = null;
			for (Map.Entry<String, Integer> en : baus) {
				if (!en.getKey().equals(chave) && (menor == null || en.getValue() < menor.getValue())) {
					menor = en;
				}
			}
			if (menor != null) {
				remover(m, menor.getKey());
			}
		}
		m.salvar();
	}

	private static void remover(Memoria m, String chave) {
		Map<String, Integer> tudo = m.copia();
		tudo.remove(chave);
		m.limpar();
		for (Map.Entry<String, Integer> en : tudo.entrySet()) {
			m.set(en.getKey(), en.getValue());
		}
	}

	/** O baú que ele mais abre a até PERTO blocos do ponto, que ainda exista. */
	@Nullable
	static BlockPos bauMaisAberto(ServerLevel mundo, Memoria m, BlockPos perto) {
		BlockPos melhor = null;
		int vezes = 0;
		for (Map.Entry<String, Integer> en : m.copia().entrySet()) {
			if (!en.getKey().startsWith(BAU) || en.getValue() <= vezes) {
				continue;
			}
			String[] xyz = en.getKey().substring(BAU.length()).split(",");
			if (xyz.length != 3) {
				continue;
			}
			BlockPos pos;
			try {
				pos = new BlockPos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]));
			} catch (NumberFormatException ex) {
				continue;
			}
			double dx = pos.getX() - perto.getX();
			double dz = pos.getZ() - perto.getZ();
			if (dx * dx + dz * dz > PERTO * PERTO || Math.abs(pos.getY() - perto.getY()) > 8 || !mundo.isLoaded(pos)
					|| !(mundo.getBlockEntity(pos) instanceof Container)) {
				continue;
			}
			melhor = pos;
			vezes = en.getValue();
		}
		return melhor;
	}

	// =====================================================================
	// Levar (na volta)
	// =====================================================================

	/** O que está esperando do outro lado, ou null. */
	@Nullable
	static String esperando(Memoria m) {
		for (Map.Entry<String, Integer> en : m.copia().entrySet()) {
			if (en.getKey().startsWith(PREFIXO) && en.getValue() > 0) {
				return en.getKey().substring(PREFIXO.length());
			}
		}
		return null;
	}

	/**
	 * Na volta de uma visita: leva uma pilha comum do baú que ele mais abre, se as regras deixam. Abre e salva a
	 * Memoria (é chamado depois de a volta salvar a sua). Devolve o que levou, para o log, ou "nada".
	 */
	static String naVolta(ServerLevel mundo, ServerPlayer p, BlockPos volta, boolean teste) {
		Memoria m = Memoria.de(p);
		if (!levaNaVolta(m.get(Avesso.VISITAS), teste, esperando(m) != null)) {
			return "nada";
		}
		BlockPos bau = bauMaisAberto(mundo, m, volta);
		if (bau == null || ChestBlockEntity.getOpenCount(mundo, bau) > 0 || !(mundo.getBlockEntity(bau) instanceof Container c)) {
			return "nada";
		}
		List<Integer> candidatos = new ArrayList<>();
		for (int i = 0; i < c.getContainerSize(); i++) {
			ItemStack s = c.getItem(i);
			if (!s.isEmpty() && s.getCount() >= 2 && comum(s))
				candidatos.add(i);
		}
		if (candidatos.isEmpty()) {
			return "nada";
		}
		int slot = candidatos.get(p.getRandom().nextInt(candidatos.size()));
		ItemStack pilha = c.getItem(slot);
		boolean outra = false;
		for (int i = 0; i < c.getContainerSize(); i++) {
			if (i != slot && c.getItem(i).is(pilha.getItem())) {
				outra = true;
			}
		}
		int n = quanto(pilha.getCount(), outra);
		if (n <= 0) {
			return "nada";
		}
		Identifier id = BuiltInRegistries.ITEM.getKey(pilha.getItem());
		c.removeItem(slot, n);
		c.setChanged();
		m.set(PREFIXO + id, n);
		m.set(BAU_X, bau.getX());
		m.set(BAU_Y, bau.getY());
		m.set(BAU_Z, bau.getZ());
		m.add(QUANTOS, 1);
		m.salvar();
		String resumo = id + " x" + n;
		Depuracao.log(p, mundo.getGameTime() / 20, String.format(Locale.ROOT, "LEVADO levou item=%s n=%d bau=%s pilha=%s",
				id, n, bau.toShortString(), outra ? "inteira" : "metade"));
		return resumo;
	}

	static boolean comum(ItemStack s) {
		Identifier id = BuiltInRegistries.ITEM.getKey(s.getItem());
		return comum(s.isStackable() && s.getMaxStackSize() > 1, !s.getComponentsPatch().isEmpty(),
				Valiosos.TODOS.contains(s.getItem()) || s.getRarity() != Rarity.COMMON, Sussurros.MOD_ID.equals(id.getNamespace()));
	}

	// =====================================================================
	// Do outro lado
	// =====================================================================

	/**
	 * Chegou do outro lado, com a cópia feita: se há algo esperando e o baú de onde saiu está na cópia, ele está
	 * deitado em cima da cópia do baú. Devolve onde, ou null.
	 */
	@Nullable
	static Vec3 mostrar(ServerLevel la, ServerPlayer p, BlockPos ancora, int visita, int raio, boolean espelho) {
		Memoria m = Memoria.de(p);
		String id = esperando(m);
		if (id == null) {
			return null;
		}
		BlockPos bau = naCopia(new BlockPos(m.get(BAU_X), m.get(BAU_Y), m.get(BAU_Z)), ancora, visita, espelho);
		if (Math.abs(bau.getX() - ancora.getX()) > raio || Math.abs(bau.getZ() - ancora.getZ()) > raio) {
			Depuracao.log(p, la.getGameTime() / 20, "LEVADO fora_da_copia item=" + id);
			return null;
		}
		Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
		if (item == Items.AIR) {
			return null;
		}
		Vec3 v = new Vec3(bau.getX() + 0.5, bau.getY() + 0.95, bau.getZ() + 0.5);
		Mostruario.limpar(la, v, 0.75, ETIQUETA);
		ATIVOS.add(v);
		Mostruario.mostrar(la, v.x, v.y, v.z, new ItemStack(item), 0.6F, 90.0F, p.getRandom().nextInt(360), ETIQUETA);
		Depuracao.log(p, la.getGameTime() / 20, String.format(Locale.ROOT, "LEVADO posto item=%s pos=%s", id, bau.toShortString()));
		return v;
	}

	/** A cada segundo lá dentro: chegou perto da coisa? Devolve ao inventário (ou aos pés dele, se não couber). */
	static boolean conferirAchado(ServerLevel la, ServerPlayer p, @Nullable Vec3 v) {
		if (v == null || p.position().distanceTo(v) > PEGA) {
			return false;
		}
		Memoria m = Memoria.de(p);
		String id = esperando(m);
		tirar(la, v);
		if (id == null) {
			return true;
		}
		int n = m.get(PREFIXO + id);
		remover(m, PREFIXO + id);
		m.salvar();
		Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
		ItemStack devolvido = new ItemStack(item, n);
		if (!p.getInventory().add(devolvido) && !devolvido.isEmpty()) {
			p.drop(devolvido, false);
		}
		ModSons.tocarEventoPara(p, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, v.x, v.y, v.z, 0.5F, 0.6F);
		Depuracao.log(p, la.getGameTime() / 20, String.format(Locale.ROOT, "LEVADO achado item=%s n=%d", id, n));
		return true;
	}

	/** A visita acabou sem ele pegar: a coisa sai de lá (continua guardada; volta na próxima visita). */
	static void tirar(ServerLevel la, @Nullable Vec3 v) {
		if (v == null) {
			return;
		}
		Mostruario.limpar(la, v, 0.75, ETIQUETA);
		ATIVOS.removeIf(a -> a.distanceToSqr(v) < 1.0E-6);
	}

	/** Todo tick do servidor: tira as exibições que sobraram de outra execução. */
	static void tick() {
		if (SOBRAS.isEmpty()) {
			return;
		}
		for (Entity sobra : SOBRAS) {
			if (!sobra.isRemoved()) {
				sobra.discard();
			}
		}
		SOBRAS.clear();
	}

	private static boolean ativoPerto(Vec3 pos) {
		for (Vec3 v : ATIVOS) {
			if (v.distanceToSqr(pos) < 1.0) {
				return true;
			}
		}
		return false;
	}

	private static void aoParar(MinecraftServer server) {
		ServerLevel la = server.getLevel(Avesso.DIMENSAO);
		if (la != null) {
			for (Vec3 v : ATIVOS) {
				Mostruario.limpar(la, v, 0.75, ETIQUETA);
			}
		}
		ATIVOS.clear();
		SOBRAS.clear();
	}

	// =====================================================================
	// Testes
	// =====================================================================

	/** Para os testes de servidor: a volta de uma visita, como se tivesse acontecido, sem a dimensão. */
	public static String naVoltaParaTeste(ServerPlayer p, BlockPos volta) {
		return naVolta(p.level(), p, volta, false);
	}

	/** Para os testes de servidor: o que está esperando e quanto ("id xN"), ou null. */
	@Nullable
	public static String esperandoParaTeste(ServerPlayer p) {
		Memoria m = Memoria.de(p);
		String id = esperando(m);
		return id == null ? null : id + " x" + m.get(PREFIXO + id);
	}

	/** Para os testes de servidor: põe a coisa num mundo qualquer (o de cá, já que lá não carrega) e devolve onde. */
	@Nullable
	public static Vec3 mostrarParaTeste(ServerPlayer p, BlockPos ancora, int visita) {
		return mostrar(p.level(), p, ancora, visita, 14, false);
	}

	public static boolean conferirAchadoParaTeste(ServerPlayer p, Vec3 v) {
		return conferirAchado(p.level(), p, v);
	}

	/** Para o teste de cliente: deixa uma coisa esperando do outro lado, como se tivesse sido levada deste baú. */
	public static void guardarParaTeste(ServerPlayer p, Item item, int n, BlockPos bau) {
		Memoria m = Memoria.de(p);
		m.set(PREFIXO + BuiltInRegistries.ITEM.getKey(item), n);
		m.set(BAU_X, bau.getX());
		m.set(BAU_Y, bau.getY());
		m.set(BAU_Z, bau.getZ());
		m.salvar();
	}

	public static void anotarBauParaTeste(ServerPlayer p, BlockPos pos, int vezes) {
		for (int i = 0; i < vezes; i++) {
			anotarBau(p, pos);
		}
	}
}
