package com.sussurros.assombracao;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * O diário de quem morou neste mundo antes de você.
 * O texto de cada página está no arquivo de textos (lang/en_us.json, que está em português de propósito).
 *
 * Até a alpha13 as páginas saíam em ordem fixa, qualquer que fosse a página achada: a que explica um item
 * podia chegar dezenas de páginas depois do item. Desde a alpha14 uma página pode ser PEDIDA (ver Ensino):
 * a próxima leitura mostra a pedida, e só depois volta à ordem. O cabeçalho mostra o número de verdade da
 * página, então quem lê a 11 antes da 2 vê que há páginas faltando.
 */
public final class Diario {
	public static final int TOTAL_PAGINAS = 31;
	/**
	 * Quantas páginas saem na ordem, uma depois da outra (as Páginas Rasgadas que o mundo deixa). As de depois destas
	 * só chegam pedidas, depois de vividas: a 31 (0.9.0-alpha40) é a do encalço, e lida antes dele ensinaria o que ainda
	 * não aconteceu.
	 */
	public static final int NA_ORDEM = 30;
	private static final int SO_PEDIDA = ~((1 << NA_ORDEM) - 1);

	/** Bit N ligado: a página N (contando do zero) já foi lida. */
	static final String MASCARA = "paginas_mascara";
	/** Bit N ligado: a página N foi pedida e ainda não foi lida; passa na frente da ordem. */
	static final String PEDIDAS = "paginas_pedidas";

	private static final int TODAS = (1 << TOTAL_PAGINAS) - 1;

	/**
	 * As margens (0.9.0-alpha38): regras curtas, com a forma de uma lenda, escritas na margem de algumas páginas com
	 * outra letra (`pesquisa/2026-12-09-o-mod-por-partes.md`, 3.8). A da página 2 (0.9.0-alpha39) é a regra de `Conferir`. O jogador sabe, como se sabe uma lenda, o que pode
	 * fazer; não sabe a hora nem a intenção. Duas das onze estão erradas de propósito (a da 18 e a da 19), e nenhuma
	 * das que protegem na caçada é errada. Ver o DESIGN-SPOILERS, "As margens".
	 *
	 * Bit N ligado: a página N tem margem. O texto é `diario.sussurros.margem.N`.
	 */
	static final int COM_MARGEM = 1 << 1 | 1 << 4 | 1 << 5 | 1 << 9 | 1 << 18 | 1 << 19 | 1 << 22 | 1 << 23 | 1 << 26 | 1 << 28 | 1 << 29
			| 1 << 30;
	/** Bit N ligado: a margem da página N já foi mostrada. */
	static final String MARGENS = "paginas_margens";

	private Diario() {
	}

	/** As páginas já lidas, como máscara. Quem vem de uma versão anterior tinha só a contagem: leu as N primeiras. */
	static int lidas(Memoria m) {
		int mascara = m.get(MASCARA);
		int contagem = m.get(Memoria.PAGINAS_LIDAS);
		if (mascara == 0 && contagem > 0) {
			mascara = (1 << Math.min(contagem, NA_ORDEM)) - 1;
			m.set(MASCARA, mascara);
		}
		return mascara & TODAS;
	}

	static boolean foiLida(Memoria m, int pagina) {
		return (lidas(m) >> pagina & 1) == 1;
	}

	/** Pede uma página: se ainda não foi lida, é ela que a próxima Página Rasgada mostra. */
	static void pedir(Memoria m, int pagina) {
		if (pagina < 0 || pagina >= TOTAL_PAGINAS || foiLida(m, pagina)) {
			return;
		}
		m.set(PEDIDAS, m.get(PEDIDAS) | (1 << pagina));
	}

	/** Há página pedida esperando para ser lida? */
	static boolean temPedida(Memoria m) {
		return quantasPedidas(m) != 0;
	}

	/** Quantas páginas pedidas esperam para ser lidas. */
	static int quantasPedidas(Memoria m) {
		return Integer.bitCount(m.get(PEDIDAS) & ~lidas(m) & TODAS);
	}

	/** A página que a próxima leitura mostra: a pedida mais antiga na ordem do diário, senão a primeira não lida. -1 se acabou. */
	static int proxima(Memoria m) {
		return proxima(lidas(m), m.get(PEDIDAS));
	}

	/** A mesma conta, sem a Memoria (MargensTest). */
	static int proxima(int lidas, int pedidasTodas) {
		int pedidas = pedidasTodas & ~lidas & TODAS;
		if (pedidas != 0) {
			return Integer.numberOfTrailingZeros(pedidas);
		}
		int faltam = ~lidas & ~SO_PEDIDA & TODAS;
		return faltam == 0 ? -1 : Integer.numberOfTrailingZeros(faltam);
	}

	/**
	 * Que margem mostrar junto da leitura desta página (-1 se nenhuma). Função pura. A da própria página, se ela tem;
	 * senão, a mais antiga de uma página já lida que ainda não foi mostrada (quem leu antes desta versão também as
	 * recebe, uma por leitura). Com pagina -1 (o diário acabou), só a segunda regra vale.
	 */
	static int margem(int lidas, int mostradas, int pagina) {
		if (pagina >= 0 && (COM_MARGEM >> pagina & 1) == 1 && (mostradas >> pagina & 1) == 0) {
			return pagina;
		}
		int devidas = COM_MARGEM & lidas & ~mostradas & TODAS;
		if (pagina >= 0) {
			devidas &= ~(1 << pagina);
		}
		return devidas == 0 ? -1 : Integer.numberOfTrailingZeros(devidas);
	}

	/** Mostra a próxima página. Retorna true se uma página foi lida (e deve ser consumida). */
	public static boolean lerProxima(ServerPlayer p) {
		Memoria m = Memoria.de(p);
		int pagina = proxima(m);

		if (pagina < 0) {
			int folha = margem(lidas(m), m.get(MARGENS), -1);
			if (folha >= 0) {
				// O diário acabou, mas ainda há margem por ler: uma folha solta, com a outra letra.
				p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 0.8F);
				p.sendSystemMessage(Component.literal(""));
				mostrarMargem(p, m, folha, true);
				p.sendSystemMessage(Component.literal(""));
				m.salvar();
				return true;
			}
			p.sendOverlayMessage(Component.translatable("message.sussurros.diario.em_branco").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
			return false;
		}

		p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 0.8F);

		p.sendSystemMessage(Component.literal(""));
		p.sendSystemMessage(Component.translatable("diario.sussurros.cabecalho", pagina + 1, TOTAL_PAGINAS)
				.withStyle(ChatFormatting.DARK_GRAY));
		p.sendSystemMessage(Component.translatable("diario.sussurros.pagina." + pagina, p.getName())
				.withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		int nota = margem(lidas(m), m.get(MARGENS), pagina);
		if (nota >= 0) {
			mostrarMargem(p, m, nota, nota != pagina);
		}
		p.sendSystemMessage(Component.literal(""));

		int lidas = lidas(m) | (1 << pagina);
		m.set(MASCARA, lidas);
		m.set(PEDIDAS, m.get(PEDIDAS) & ~(1 << pagina));
		m.set(Memoria.PAGINAS_LIDAS, Integer.bitCount(lidas));
		// Ler sobre ele... atrai a atenção dele.
		m.add(Memoria.TEMPO, 60);
		m.salvar();
		Depuracao.log(p, p.level().getGameTime() / 20, "DIARIO pagina=" + (pagina + 1) + " lidas=" + Integer.bitCount(lidas));
		return true;
	}

	/** Escreve a margem desta página (com o número dela, se veio junto de outra) e a marca como mostrada. Usa a Memoria de quem chamou. */
	private static void mostrarMargem(ServerPlayer p, Memoria m, int pagina, boolean deOutra) {
		Component cabeca = deOutra
				? Component.translatable("diario.sussurros.margem.de", pagina + 1)
				: Component.translatable("diario.sussurros.margem");
		p.sendSystemMessage(cabeca.copy().withStyle(ChatFormatting.DARK_GRAY));
		p.sendSystemMessage(Component.translatable("diario.sussurros.margem." + pagina).withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
		m.set(MARGENS, m.get(MARGENS) | (1 << pagina));
		Depuracao.log(p, p.level().getGameTime() / 20, "DIARIO margem=" + (pagina + 1) + (deOutra ? " atrasada" : ""));
	}

	/** Para os testes: quais margens já foram mostradas. */
	public static int margensParaTeste(ServerPlayer p) {
		return Memoria.de(p).get(MARGENS);
	}

	/** Para os testes: dá estas páginas por lidas. */
	public static void darPorLidasParaTeste(ServerPlayer p, int mascara) {
		Memoria m = Memoria.de(p);
		m.set(MASCARA, mascara & TODAS);
		m.set(Memoria.PAGINAS_LIDAS, Integer.bitCount(mascara & TODAS));
		m.salvar();
	}
}
