package com.sussurros.assombracao;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import com.sussurros.rede.PacoteMarca;

/**
 * As marcas de quem joga (0.9.0-alpha32): duas teclas, "isso me assustou" e "tá parado", que só escrevem uma linha
 * no log de decisões.
 *
 * Até aqui o mod media quantidade (quantas saídas por hora, quantas aparições na mira), e o que se queria saber era
 * outra coisa: o que assusta, e quando a espera vira tédio. A resposta do dono depois da sessão ("demorou", "cadê o
 * bicho?") chega horas depois, sem hora nem lugar. A marca chega na hora, e o analisador cruza com o que tinha
 * acabado de acontecer (ver "O que ele marcou" em ferramentas/log/analisar.py). A ideia vem da análise de
 * 09/12/2026 (pesquisa/2026-12-09-analise-de-fundo.md, seção 7.11).
 *
 * Regras: não muda nenhuma decisão (nem a do Diretor, nem a de quem pressiona), não sorteia nada, não fala com o
 * jogador além do "anotado" que o próprio cliente mostra. Se um dia a marca passar a mudar o jogo, ela deixa de
 * medir: o jogador aprende a apertá-la.
 */
public final class Marcas {
	/** Duas marcas iguais a menos disto (ticks) são uma só: dedo nervoso no teclado. */
	static final long INTERVALO_MINIMO = 40;

	private static final Map<UUID, long[]> ULTIMAS = new HashMap<>();

	private Marcas() {
	}

	/** Chamado pela rede, já na linha do servidor. */
	public static void anotar(ServerPlayer p, int tipo) {
		if (tipo != PacoteMarca.SUSTO && tipo != PacoteMarca.PARADO) {
			return;
		}
		if (!(p.level() instanceof ServerLevel level)) {
			return;
		}
		long tick = level.getGameTime();
		long[] ultimas = ULTIMAS.computeIfAbsent(p.getUUID(), id -> new long[] {Long.MIN_VALUE / 2, Long.MIN_VALUE / 2});
		int i = tipo == PacoteMarca.SUSTO ? 0 : 1;
		if (tick - ultimas[i] < INTERVALO_MINIMO) {
			return;
		}
		ultimas[i] = tick;
		long seg = tick / 20;
		EstadoJogador e = Diretor.estadoParaTeste(p);
		Memoria m = Memoria.de(p);
		boolean criatura = e.criatura != null && !e.criatura.isRemoved();
		Depuracao.log(p, seg, String.format(Locale.ROOT,
				"MARCA tipo=%s estado=%s fase=%d contexto=%s ultimoEvento=%s haEvento=%s haSaida=%s criatura=%s noite=%s dim=%s pos=%s",
				tipo == PacoteMarca.SUSTO ? "SUSTO" : "PARADO", e.estado, m.get(Memoria.FASE), e.contexto,
				e.ultimoEvento == null ? "-" : e.ultimoEvento.name(),
				e.ultimoEventoSeg < 0 ? "-" : (seg - e.ultimoEventoSeg) + "s",
				e.ultimaSaida < 0 ? "-" : (seg - e.ultimaSaida) + "s",
				criatura ? "sim" : "nao", Diretor.ehNoite(level) ? "sim" : "nao",
				level.dimension() == Level.OVERWORLD ? "normal" : "outro", Diretor.pos(p.getX(), p.getY(), p.getZ())));
	}
}
