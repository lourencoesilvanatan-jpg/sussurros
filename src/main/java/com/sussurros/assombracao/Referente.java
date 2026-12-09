package com.sussurros.assombracao;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import com.sussurros.bloco.Mostruario;

/**
 * O sinal que deixa algo no lugar (0.9.0-alpha32).
 *
 * Os sons que apontam um lugar (o eco, o sinal, o sinal distante, o ruído que volta, a cantiga, os passos no rastro)
 * não deixavam nada lá: quem ia ver achava o lugar vazio, e aprendia que ir ver não dá em nada. A sessão de 11/10
 * contou 0 de 4 (pesquisa/2026-10-11-sessao-e-interacoes.md). Terror que se lê é o que cumpre o que anunciou de vez em
 * quando: a bomba debaixo da mesa só assusta porque às vezes explode (análise de 09/12/2026, seção 7.3).
 *
 * Agora, em média um sinal com lugar em cada três (o próximo que deixa é sorteado entre o 2º e o 4º), fica ali, no
 * chão a até três blocos de onde o som veio, uma coisa dele: um item da barra do jogador, o mesmo tipo, deitado,
 * que não dá para pegar (é uma exibição, não um item de verdade). Quem ouviu e foi ver acha o seu próprio objeto onde
 * não o deixou. É o tema do mod (ele aprende a ser você) e não é mais uma tocha.
 *
 * Regras:
 *  - nunca à vista: só é posto com o lugar fora da tela; se o lugar está na tela, espera até vinte segundos;
 *  - nunca na zona da vela, nunca durante a sequência de ameaça, nunca por comando;
 *  - nada do mundo muda (é uma entidade de exibição, como os ossos caídos) e nada do inventário sai;
 *  - um de cada vez; sai sozinho fora da vista, oito minutos depois ou quando ele, tendo achado, vai embora;
 *  - é coisa que ele só encontra se olhar: não gasta saldo de atenção. Achado, conta como objeto para as famílias;
 *  - usa o gerador do jogador, nunca o do mundo (não muda os sorteios do Diretor);
 *  - a exibição que sobrar de outra execução (o jogo caiu) é tirada ao ser carregada.
 */
public final class Referente {
	public static final String ETIQUETA = "sussurros_referente";

	/** O próximo sinal que deixa algo é sorteado entre estes (média de um em três). */
	static final int ALVO_MIN = 2;
	static final int ALVO_MAX = 4;
	/** Distância do jogador ao lugar: perto demais ele vê aparecer; longe demais o mundo não está carregado. */
	static final double DIST_MIN = 8;
	static final double DIST_MAX = 48;
	/** Quanto tempo o lugar pode ficar na tela antes de desistir (segundos). */
	static final int ESPERA_FORA_DA_TELA = 20;
	/** Quanto tempo a coisa fica, no máximo (segundos). */
	static final int DURACAO = 480;
	/** Perto assim, com ela na tela, ele achou. */
	static final double ACHOU = 4;
	/** Tendo achado, a esta distância ela pode sair (fora da vista). */
	static final double FOI_EMBORA = 16;

	/** Os lugares com uma coisa posta agora (de todos os jogadores): o que tiver a etiqueta e não estiver aqui sobrou. */
	private static final List<Vec3> ATIVOS = new ArrayList<>();
	private static final List<Entity> SOBRAS = new ArrayList<>();

	/** O que este jogador tem: a contagem de sinais, o lugar esperando sair da tela e a coisa posta. */
	static final class Estado {
		int sinais;
		int alvo;
		@Nullable BlockPos pendente;
		@Nullable Evento pendenteDe;
		long pendenteAte;
		@Nullable Vec3 posto;
		@Nullable String postoDe;
		long postoSeg;
		long achadoSeg = -1;
	}

	private Referente() {
	}

	static void inicializar() {
		ServerEntityEvents.ENTITY_LOAD.register((entidade, level) -> {
			if (entidade instanceof Display.ItemDisplay && entidade.entityTags().contains(ETIQUETA) && !ativoPerto(entidade.position())) {
				SOBRAS.add(entidade);
			}
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(Referente::aoParar);
	}

	/** Os sons que apontam um lugar: os mesmos que o analisador conta como "sinais com lugar". */
	static boolean apontaLugar(Evento ev) {
		return switch (ev) {
			case ECO, SINAL, SINAL_DISTANTE, RUIDO_RETORNO, CANTIGA, SEGUIDOR -> true;
			default -> false;
		};
	}

	/** Conta o sinal e diz se este é o que deixa algo. Pura: a contagem e o próximo alvo ficam no estado. */
	static boolean contar(Estado r, RandomSource sorte) {
		if (r.alvo <= 0) {
			r.alvo = ALVO_MIN + sorte.nextInt(ALVO_MAX - ALVO_MIN + 1);
		}
		r.sinais++;
		if (r.sinais < r.alvo) {
			return false;
		}
		r.sinais = 0;
		r.alvo = ALVO_MIN + sorte.nextInt(ALVO_MAX - ALVO_MIN + 1);
		return true;
	}

	/** Chamado em Diretor.posEvento: um evento acabou de sair, com a fonte que o jogador pôde perceber. */
	static void depoisDoEvento(ServerPlayer p, EstadoJogador e, Evento ev, @Nullable Vec3 fonte, long seg) {
		if (fonte == null || e.forcando || !apontaLugar(ev) || e.estado == EstadoDiretor.AMEACANDO) {
			return;
		}
		if (!(p.level() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) {
			return;
		}
		Estado r = e.referente;
		if (r.posto != null || r.pendente != null) {
			return; // um de cada vez; a contagem não anda enquanto há um
		}
		if (!contar(r, p.getRandom())) {
			return;
		}
		BlockPos lugar = chaoPerto(level, p, fonte);
		if (lugar == null) {
			Depuracao.log(p, seg, "REFERENTE sem_lugar de=" + ev + " fonte=" + Diretor.pos(fonte.x, fonte.y, fonte.z));
			return;
		}
		r.pendente = lugar;
		r.pendenteDe = ev;
		r.pendenteAte = seg + ESPERA_FORA_DA_TELA;
		tentarPor(level, p, e, seg);
	}

	/** A cada segundo, para todo jogador: põe o que espera sair da tela, vê se ele achou, tira o que venceu. */
	static void segundo(ServerLevel level, ServerPlayer p, EstadoJogador e, long seg) {
		Estado r = e.referente;
		if (r.pendente != null) {
			if (p.level().dimension() != Level.OVERWORLD || seg > r.pendenteAte) {
				Depuracao.log(p, seg, "REFERENTE sem_lugar de=" + r.pendenteDe + " motivo=" + (seg > r.pendenteAte ? "NA_TELA" : "OUTRO_MUNDO"));
				r.pendente = null;
			} else {
				tentarPor(level, p, e, seg);
			}
		}
		if (r.posto == null) {
			return;
		}
		Vec3 v = r.posto;
		boolean outroMundo = p.level().dimension() != Level.OVERWORLD;
		double dist = outroMundo ? Double.MAX_VALUE : p.position().distanceTo(v);
		boolean naTela = !outroMundo && Diretor.pontoNaFrente(p, v.add(0, 0.2, 0), Percepcao.coneSeguro(p));
		if (r.achadoSeg < 0 && dist <= ACHOU && naTela) {
			r.achadoSeg = seg;
			Depuracao.log(p, seg, String.format(Locale.ROOT, "REFERENTE achado de=%s depois=%ds pos=%s",
					r.postoDe, seg - r.postoSeg, Diretor.pos(v.x, v.y, v.z)));
			Familias.registrar(p, e, Familias.Familia.OBJETO, "REFERENTE", seg);
		}
		String motivo = null;
		if (outroMundo) {
			motivo = "OUTRO_MUNDO";
		} else if (!naTela && r.achadoSeg >= 0 && dist >= FOI_EMBORA) {
			motivo = "FOI_EMBORA";
		} else if (!naTela && seg - r.postoSeg >= DURACAO) {
			motivo = "TEMPO";
		}
		if (motivo != null) {
			tirar(level.getServer(), r);
			Depuracao.log(p, seg, String.format(Locale.ROOT, "REFERENTE fim motivo=%s achado=%s ficou=%ds",
					motivo, r.achadoSeg >= 0 ? "sim" : "nao", seg - r.postoSeg));
			r.posto = null;
			r.postoDe = null;
			r.achadoSeg = -1;
		}
	}

	private static void tentarPor(ServerLevel level, ServerPlayer p, EstadoJogador e, long seg) {
		Estado r = e.referente;
		BlockPos lugar = r.pendente;
		if (lugar == null) {
			return;
		}
		Vec3 v = new Vec3(lugar.getX() + 0.5, lugar.getY() + 0.02, lugar.getZ() + 0.5);
		if (Diretor.pontoNaFrente(p, v.add(0, 0.2, 0), Percepcao.coneSeguro(p))) {
			return; // espera ele olhar para outro lado
		}
		r.pendente = null;
		ItemStack item = itemDele(p);
		if (item.isEmpty()) {
			Depuracao.log(p, seg, "REFERENTE sem_item de=" + r.pendenteDe);
			return;
		}
		r.posto = v;
		r.postoDe = String.valueOf(r.pendenteDe);
		r.postoSeg = seg;
		r.achadoSeg = -1;
		// Antes de criar: a exibição nova passa pelo ENTITY_LOAD, que tira o que não está na lista.
		ATIVOS.add(v);
		float giro = p.getRandom().nextInt(360);
		Mostruario.mostrar(level, v.x, v.y, v.z, item, 0.6F, 90.0F, giro, ETIQUETA);
		Depuracao.log(p, seg, String.format(Locale.ROOT, "REFERENTE posto de=%s item=%s pos=%s dist=%.0f",
				r.postoDe, BuiltInRegistries.ITEM.getKey(item.getItem()).getPath(), Diretor.pos(v.x, v.y, v.z),
				p.position().distanceTo(v)));
	}

	/** Um chão perto da fonte (até três blocos para os lados), com espaço em cima, fora da zona da vela. */
	@Nullable
	static BlockPos chaoPerto(ServerLevel level, ServerPlayer p, Vec3 fonte) {
		BlockPos base = BlockPos.containing(fonte);
		RandomSource sorte = p.getRandom();
		for (int tentativa = 0; tentativa < 12; tentativa++) {
			int dx = tentativa == 0 ? 0 : sorte.nextInt(7) - 3;
			int dz = tentativa == 0 ? 0 : sorte.nextInt(7) - 3;
			for (int dy = 3; dy >= -4; dy--) {
				BlockPos c = base.offset(dx, dy, dz);
				if (!level.isLoaded(c)) {
					break;
				}
				BlockPos baixo = c.below();
				if (!Diretor.livre(level, c) || !level.getFluidState(c).isEmpty()
						|| !level.getBlockState(baixo).isFaceSturdy(level, baixo, Direction.UP)) {
					continue;
				}
				double dist = Math.sqrt(p.distanceToSqr(Vec3.atCenterOf(c)));
				if (dist < DIST_MIN || dist > DIST_MAX || Diretor.emZonaCalma(p, c.getX() + 0.5, c.getY(), c.getZ() + 0.5)) {
					break;
				}
				return c;
			}
		}
		return null;
	}

	/** Um item da barra dele, do jogo (nada do mod), sem nome, encantamento nem conteúdo: só o tipo. */
	static ItemStack itemDele(ServerPlayer p) {
		List<ItemStack> candidatos = new ArrayList<>();
		for (int i = 0; i < 9; i++) {
			ItemStack s = p.getInventory().getItem(i);
			if (!s.isEmpty() && !BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("sussurros")) {
				candidatos.add(s);
			}
		}
		if (candidatos.isEmpty()) {
			return ItemStack.EMPTY;
		}
		return new ItemStack(candidatos.get(p.getRandom().nextInt(candidatos.size())).getItem());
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

	private static void tirar(MinecraftServer server, Estado r) {
		Vec3 v = r.posto;
		if (v == null) {
			return;
		}
		ServerLevel mundo = server.overworld();
		Mostruario.limpar(mundo, v, 0.75, ETIQUETA);
		Iterator<Vec3> it = ATIVOS.iterator();
		while (it.hasNext()) {
			if (it.next().distanceToSqr(v) < 1.0E-6) {
				it.remove();
				break;
			}
		}
	}

	private static void aoParar(MinecraftServer server) {
		ServerLevel mundo = server.overworld();
		for (Vec3 v : ATIVOS) {
			Mostruario.limpar(mundo, v, 0.75, ETIQUETA);
		}
		ATIVOS.clear();
		SOBRAS.clear();
	}

	// ===== Para os testes =====

	/** Só para os testes: força o próximo sinal com lugar a deixar algo (a contagem chega ao alvo nele). */
	public static void proximoDeixaParaTeste(ServerPlayer p) {
		Estado r = Diretor.estadoParaTeste(p).referente;
		r.alvo = 1;
		r.sinais = 0;
	}

	/** Só para os testes: onde está a coisa posta agora (ou null). */
	public static @Nullable Vec3 postoParaTeste(ServerPlayer p) {
		return Diretor.estadoParaTeste(p).referente.posto;
	}

	/** Só para os testes: o que espera sair da tela (ou null). */
	public static @Nullable BlockPos pendenteParaTeste(ServerPlayer p) {
		return Diretor.estadoParaTeste(p).referente.pendente;
	}

	/** Só para os testes: o mesmo caminho de um evento que acabou de sair, com a fonte dada. */
	public static void depoisDoEventoParaTeste(ServerPlayer p, Evento ev, Vec3 fonte) {
		EstadoJogador e = Diretor.estadoParaTeste(p);
		depoisDoEvento(p, e, ev, fonte, p.level().getGameTime() / 20);
	}
}
