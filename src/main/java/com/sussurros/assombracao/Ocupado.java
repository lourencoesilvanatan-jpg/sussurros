package com.sussurros.assombracao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.sussurros.assombracao.manifestacao.PedidoManifestacao;
import com.sussurros.entidade.HospedeEntity;
import com.sussurros.rede.PacoteEfeito;
import com.sussurros.rede.Rede;
import com.sussurros.registro.ModSons;

/**
 * Ocupado (0.9.0-alpha43): a criatura fazendo alguma coisa, e a casa dele respondendo. Ideias do dono em 15/12/2026
 * ("mais interações com as construções"; "quero deixar a criatura um pouco mais ativa do que apenas fazer um barulho
 * e ela aparecer ao longe"). Ver pesquisa/2026-12-15-sessao-e-ideias.md, 3.1 e 3.4, e o DESIGN-SPOILERS.
 *
 * Até aqui toda aparição fora da caçada era a mesma coisa: parado, olhando para ele. Três momentos novos:
 *
 *   PORTA  - De noite, ele volta para casa de longe. Na porta da casa dele há alguém de pé, de costas, virado para
 *            a porta. Visto, a porta abre (ou fecha, se estava aberta) e ele não está mais lá, como quem entrou. A
 *            porta é miragem, só dele, e fica como a diferença do Conferir: ir ver desfaz, e deitar sem ir ver
 *            marca a noite (a margem da página 2 continua verdadeira).
 *   CAMPO  - De dia, em campo aberto, a trinta e tantos blocos, na borda da vista, ele atravessa andando, sem olhar
 *            para o jogador. Visto, para e vira a cabeça para ele; um instante depois, dissolve. Sem ser visto,
 *            chega do outro lado e não está mais lá.
 *   COMODO - De noite, em casa, depois da primeira ida ao outro lado: as luzes do cômodo em que ele está apagam uma
 *            por uma, da mais longe para a mais perto dele, cada uma com o seu chiado, só para ele. Com a última,
 *            silêncio e um fôlego na cabeça; depois de uma piscada, voltam todas de uma vez. Sem corpo.
 *
 * Regras de forma: da fase 2 em diante (porta e campo esperam o primeiro contato; o cômodo, a primeira ida ao outro
 * lado); no máximo um por dia do jogo, e o primeiro dia é certo (depois, 60% dos dias, tirado do UUID e do dia, sem
 * gerador); o mesmo tipo não repete em dois dias seguidos; nunca com a criatura presente, numa cena, na ameaça, no
 * encalço, no relance, no Véu, na trégua ou na zona da vela. Passa pelo saldo do Diretor (Atencao); a tentativa que
 * ele não viu não gasta nada e só tenta de novo em quatro minutos (como a cota). Nada no mundo muda: a porta e as
 * luzes são miragem, e a criatura é a de sempre (nasce fora da tela, ou atrás de alguma coisa). Andando, nunca a
 * menos de dezoito blocos.
 */
public final class Ocupado {
	public enum Tipo {
		PORTA, CAMPO, COMODO,
		/** 0.9.0-alpha50: de noite, com ele em casa, ela lá fora, parada, virada para a casa. */
		OLHA
	}

	static final String DECIDIDO = "ocupado_decidido"; // dia + 1 do dia já decidido
	static final String VEZ = "ocupado_vez";           // 1: este dia tem um
	static final String DIA = "ocupado_dia";           // dia + 1 do último que aconteceu
	static final String VEZES = "ocupado_vezes";       // quantos aconteceram (fora os de teste)
	static final String MOTIVO_COMODO = "OCUPADO_COMODO";

	static final int INTENSIDADE = 22;
	static final float CHANCE_DIA = 0.6F;
	/** Segundos até tentar de novo quando ninguém viu. */
	static final int ESPERA_SEM_VER = 240;
	/**
	 * Segundos até tentar de novo quando não coube (0.9.0-alpha44). Na sessão de 19/12/2026 o campo, numa floresta,
	 * procurou lugar a cada segundo por 39 segundos seguidos: nada no jogo, mas o log cheio e a procura à toa.
	 */
	static final int ESPERA_SEM_LUGAR = 20;

	// A porta
	/** A até quantos blocos (no plano) da cama fica a porta da casa. */
	static final int RAIO_PORTA = 8;
	static final double PORTA_PERTO = 22.0;
	static final double PORTA_LONGE = 56.0;
	/** Segundos seguidos chegando mais perto da porta para valer como "voltando para casa". */
	static final int CHEGANDO = 3;
	static final double PORTA_SOME = 12.0;

	// O campo
	static final double CAMPO_PERTO = 30.0;
	static final double CAMPO_LONGE = 42.0;
	static final double CAMPO_SOME = 18.0;

	// O cômodo
	static final int RAIO_COMODO = 7;
	static final int LUZES_MINIMO = 3;
	static final int LUZES_MAXIMO = 8;
	/** Ticks: antes da primeira luz, entre uma e outra, e da última até a volta. */
	static final int COMODO_ANTES = 30;
	static final int COMODO_PASSO = 26;
	static final int COMODO_FOLEGO = 40;
	static final int COMODO_VOLTA = 130;
	static final int PISCADA = 12;

	private static int contador;

	private Ocupado() {
	}

	// ===== As contas, sem mundo (OcupadoTest) =====

	/** Este dia tem um? O primeiro é certo; depois, 60% dos dias. */
	public static boolean vezDoDia(int vezes, float sorteio) {
		return vezes <= 0 || sorteio < CHANCE_DIA;
	}

	/** Este tipo já descansou? Nunca o mesmo em dois dias seguidos. ultimo: dia + 1 da última vez (0: nunca). */
	public static boolean descansou(int ultimo, int dia) {
		return ultimo <= 0 || dia - (ultimo - 1) >= 2;
	}

	/** Quantos segundos seguidos ele vem chegando mais perto de casa. */
	public static int chegando(double antes, double agora, int seguidos) {
		if (antes < 0) {
			return 0;
		}
		if (agora < antes - 0.6) {
			return seguidos + 1;
		}
		return agora > antes + 0.3 ? 0 : seguidos;
	}

	/** A ordem em que as luzes apagam: da mais longe dele para a mais perto. Devolve os índices. */
	public static List<Integer> ordemDeApagar(double[] distancias) {
		List<Integer> ordem = new ArrayList<>();
		for (int i = 0; i < distancias.length; i++) {
			ordem.add(i);
		}
		ordem.sort(Comparator.comparingDouble((Integer i) -> distancias[i]).reversed());
		return ordem;
	}

	// ===== No mundo =====

	/** Uma vez por segundo, dentro do tick do Diretor, com a Memoria dele. */
	static void segundo(ServerLevel level, ServerPlayer p, Memoria m, EstadoJogador e, int fase, boolean noite,
			boolean calma, long seg, long tick) {
		if (e.ocupadoTipo != null) {
			acompanhar(level, p, m, e, seg, tick);
			return;
		}
		if (level.dimension() != Level.OVERWORLD) {
			e.ocupadoChegando = 0;
			e.ocupadoDistCasa = -1;
			return;
		}
		olharACasa(level, p, m, e, seg);
		if (fase < 2 || e.forcando || seg < e.ocupadoProximo) {
			return;
		}
		int dia = dia(level);
		if (m.get(DIA) == dia + 1) {
			return;
		}
		if (m.get(DECIDIDO) != dia + 1) {
			boolean sim = vezDoDia(m.get(VEZES), Relance.sorteioDaNoite(p.getUUID(), dia * 31 + 7));
			m.set(DECIDIDO, dia + 1);
			m.set(VEZ, sim ? 1 : 0);
			Depuracao.log(p, seg, "OCUPADO dia=" + dia + " vez=" + (sim ? "sim" : "nao"));
		}
		if (m.get(VEZ) != 1 || !livre(level, p, e, calma, tick) || !Atencao.podeGastar(e, Atencao.custo(INTENSIDADE), seg)) {
			return;
		}
		boolean contato = PrimeiroContato.liberado(m);
		if (noite && contato && podeTipo(m, Tipo.PORTA, dia) && e.ocupadoChegando >= CHEGANDO) {
			porta(level, p, e, seg, tick, false);
		} else if (noite && contato && fase >= 3 && e.contexto == ContextoMundo.Tipo.CASA && podeTipo(m, Tipo.OLHA, dia)
				&& olha(level, p, e, seg, tick, false)) {
			// Começou: o fim (visto ou não) é contado em acompanhar.
		} else if (noite && e.contexto == ContextoMundo.Tipo.CASA && m.get(Avesso.VISITAS) >= 1 && podeTipo(m, Tipo.COMODO, dia)) {
			if (comodo(level, p, e, seg, tick, false)) {
				m.set(DIA, dia + 1);
				m.set(chaveTipo(Tipo.COMODO), dia + 1);
				m.add(VEZES, 1);
			}
		} else if (!noite && contato && podeTipo(m, Tipo.CAMPO, dia) && level.canSeeSky(p.blockPosition().above())
				&& (e.contexto == ContextoMundo.Tipo.ABERTO || e.contexto == ContextoMundo.Tipo.FLORESTA)) {
			campo(level, p, e, seg, tick, false);
		}
	}

	private static boolean podeTipo(Memoria m, Tipo tipo, int dia) {
		return descansou(m.get(chaveTipo(tipo)), dia);
	}

	static String chaveTipo(Tipo tipo) {
		return "ocupado_" + tipo.name().toLowerCase(Locale.ROOT) + "_dia";
	}

	private static int dia(ServerLevel level) {
		return (int) (level.getDefaultClockTime() / 24000L);
	}

	/** O vazio que o mod escolhe e o que já está em curso: nada disto começa por cima. */
	private static boolean livre(ServerLevel level, ServerPlayer p, EstadoJogador e, boolean calma, long tick) {
		boolean criatura = e.criatura != null && !e.criatura.isRemoved();
		return !calma && !criatura && e.estado != EstadoDiretor.AMEACANDO && e.estado != EstadoDiretor.RECUANDO
				&& e.cena == EstadoJogador.Cena.NENHUMA && "-".equals(Diretor.cenaAtiva(e))
				&& e.encalco == null && e.relance == EstadoJogador.Relance.NENHUM
				&& tick >= e.veuAte && tick >= e.treguaAte && !Oferenda.emTregua(e, tick)
				&& !Diretor.bloqueado(p, e, tick);
	}

	/** De tempos em tempos acha a porta da casa, e a cada segundo mede se ele vem chegando. */
	private static void olharACasa(ServerLevel level, ServerPlayer p, Memoria m, EstadoJogador e, long seg) {
		if (m.get(Memoria.TEM_CAMA) != 1) {
			e.ocupadoPorta = null;
			return;
		}
		BlockPos cama = new BlockPos(m.get(Memoria.CAMA_X), m.get(Memoria.CAMA_Y), m.get(Memoria.CAMA_Z));
		double dCama = Math.sqrt(p.distanceToSqr(Vec3.atCenterOf(cama)));
		if (dCama > 96 || !level.isLoaded(cama)) {
			e.ocupadoChegando = 0;
			e.ocupadoDistCasa = -1;
			return;
		}
		if (e.ocupadoPorta == null || e.ocupadoPortaEm < 0 || seg - e.ocupadoPortaEm >= 30) {
			e.ocupadoPorta = portaDaCasa(level, cama);
			e.ocupadoPortaEm = seg;
		}
		if (e.ocupadoPorta == null) {
			e.ocupadoChegando = 0;
			e.ocupadoDistCasa = -1;
			return;
		}
		double d = Math.sqrt(p.distanceToSqr(Vec3.atCenterOf(e.ocupadoPorta)));
		e.ocupadoChegando = chegando(e.ocupadoDistCasa, d, e.ocupadoChegando);
		e.ocupadoDistCasa = d;
	}

	/** A porta (a metade de baixo) mais perto da cama, a até oito blocos dela. Porta de ferro não conta. */
	@Nullable
	static BlockPos portaDaCasa(ServerLevel level, BlockPos cama) {
		BlockPos melhor = null;
		double melhorD = Double.MAX_VALUE;
		for (BlockPos c : BlockPos.betweenClosed(cama.offset(-RAIO_PORTA, -2, -RAIO_PORTA), cama.offset(RAIO_PORTA, 3, RAIO_PORTA))) {
			BlockState s = level.getBlockState(c);
			if (s.getBlock() instanceof DoorBlock && !s.is(Blocks.IRON_DOOR) && s.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) {
				double d = c.distSqr(cama);
				if (d < melhorD) {
					melhorD = d;
					melhor = c.immutable();
				}
			}
		}
		return melhor;
	}

	// ----- A porta -----

	/** Põe a criatura de pé na porta, do lado de fora, virada para ela. Devolve se coube. */
	private static boolean porta(ServerLevel level, ServerPlayer p, EstadoJogador e, long seg, long tick, boolean forcado) {
		BlockPos porta = e.ocupadoPorta;
		if (porta == null || !e.conferirPos.isEmpty()) {
			return false;
		}
		BlockState s = level.getBlockState(porta);
		if (!(s.getBlock() instanceof DoorBlock)) {
			return false;
		}
		BlockPos cama = camaDe(p);
		Direction frente = s.getValue(DoorBlock.FACING);
		// O lado de fora é o lado da porta mais longe da cama.
		Direction fora = cama == null || porta.relative(frente).distSqr(cama) >= porta.relative(frente.getOpposite()).distSqr(cama)
				? frente : frente.getOpposite();
		for (int afasta : new int[] {1, 2}) {
			BlockPos lugar = porta.relative(fora, afasta);
			BlockPos chao = chaoDePe(level, lugar);
			if (chao == null) {
				continue;
			}
			double d = Math.sqrt(p.distanceToSqr(Vec3.atCenterOf(chao)));
			boolean escondido = !enxerga(level, p, chao.above());
			if (!forcado && (d < PORTA_PERTO || d > PORTA_LONGE || (Diretor.naTela(p, chao) && !escondido)
					|| Diretor.emZonaCalma(p, chao.getX(), chao.getY(), chao.getZ()) || !Diretor.temLuzParaVer(level, chao)
					|| !level.isPositionEntityTicking(chao))) {
				continue;
			}
			String id = novoId();
			PedidoManifestacao pedido = (forcado ? PedidoManifestacao.deComando(null) : PedidoManifestacao.doDiretor(null))
					.comNota("OCUPADO_PORTA");
			Diretor.criar(level, p, e, chao, HospedeEntity.Modo.OCUPADO, 20 * 45, 1.0, PORTA_SOME, pedido);
			HospedeEntity h = e.criatura;
			if (h == null) {
				return false;
			}
			h.definirOcupado(Vec3.atBottomCenterOf(porta), false, false, () -> portaVista(level, p, e, id, porta));
			iniciar(p, e, Tipo.PORTA, id, h, tick + 20 * 50, forcado, seg, String.format(Locale.ROOT,
					"dist=%.0f porta=%s escondido=%s", d, pos(porta), escondido ? "sim" : "nao"));
			return true;
		}
		if (!forcado) {
			e.ocupadoProximo = Math.max(e.ocupadoProximo, seg + ESPERA_SEM_LUGAR);
		}
		Depuracao.log(p, seg, "OCUPADO porta sem_lugar porta=" + pos(porta));
		return false;
	}

	/** Ele viu a criatura na porta: a porta abre (ou fecha), só para ele, e ele não está mais lá. */
	private static void portaVista(ServerLevel level, ServerPlayer p, EstadoJogador e, String id, BlockPos porta) {
		if (p.isRemoved() || !id.equals(e.ocupadoId)) {
			return;
		}
		visto(p, e);
		BlockState s = level.getBlockState(porta);
		if (!(s.getBlock() instanceof DoorBlock portaBloco)) {
			return;
		}
		boolean abre = !s.getValue(DoorBlock.OPEN);
		List<BlockPos> mudadas = new ArrayList<>();
		// A diferença é a do Conferir: dura até ele ir ver, e deitar sem ir ver marca a noite.
		if (Miragem.mostrar(level, p, porta, s.setValue(DoorBlock.OPEN, abre), 24000L, 0, Conferir.MOTIVO)) {
			mudadas.add(porta);
		}
		BlockState cima = level.getBlockState(porta.above());
		if (cima.getBlock() instanceof DoorBlock
				&& Miragem.mostrar(level, p, porta.above(), cima.setValue(DoorBlock.OPEN, abre), 24000L, 0, Conferir.MOTIVO)) {
			mudadas.add(porta.above());
		}
		// O volume acima de 1 só aumenta o alcance: ele está a vinte e tantos blocos, e tem de ouvir.
		double px = porta.getX() + 0.5;
		double py = porta.getY() + 0.5;
		double pz = porta.getZ() + 0.5;
		ModSons.tocarEventoPara(p, abre ? portaBloco.type().doorOpen() : portaBloco.type().doorClose(), SoundSource.BLOCKS,
				px, py, pz, Diretor.volumePara(p, px, py, pz, 1.0F), 0.9F);
		if (!mudadas.isEmpty()) {
			e.conferirPos.addAll(mudadas);
			if (e.conferirDesde < 0) {
				e.conferirDesde = (int) (level.getGameTime() / 20);
			}
		}
		Depuracao.log(p, level.getGameTime() / 20, "OCUPADO id=" + id + " porta=" + (abre ? "ABRIU" : "FECHOU")
				+ " miragens=" + mudadas.size());
	}

	@Nullable
	private static BlockPos camaDe(ServerPlayer p) {
		Memoria m = Memoria.de(p);
		if (m.get(Memoria.TEM_CAMA) != 1) {
			return null;
		}
		return new BlockPos(m.get(Memoria.CAMA_X), m.get(Memoria.CAMA_Y), m.get(Memoria.CAMA_Z));
	}

	/** Chão para ele de pé (dois blocos livres bastam: abaixado ele cabe numa porta) perto da altura deste bloco. */
	@Nullable
	private static BlockPos chaoDePe(ServerLevel level, BlockPos lugar) {
		for (int dy : new int[] {0, 1, -1}) {
			BlockPos pos = lugar.above(dy);
			BlockPos baixo = pos.below();
			if (Diretor.livre(level, pos) && Diretor.livre(level, pos.above())
					&& !level.getBlockState(baixo).getCollisionShape(level, baixo).isEmpty()) {
				return pos;
			}
		}
		return null;
	}

	// ----- O campo -----

	/** Põe a criatura na borda da vista, a trinta e tantos blocos, e a manda atravessar. Devolve se coube. */
	private static boolean campo(ServerLevel level, ServerPlayer p, EstadoJogador e, long seg, long tick, boolean forcado) {
		RandomSource sorte = p.getRandom();
		int lado = sorte.nextBoolean() ? 1 : -1;
		for (int tentativa = 0; tentativa < 6; tentativa++, lado = -lado) {
			double dist = CAMPO_PERTO + sorte.nextDouble() * (CAMPO_LONGE - CAMPO_PERTO);
			// Começa fora da tela, na borda, e vem na direção do meio dela.
			Vec3 ini = Diretor.pontoRelativo(p, lado * (70 + sorte.nextInt(10)), dist);
			Vec3 fim = Diretor.pontoRelativo(p, lado * (36 + sorte.nextInt(6)), dist);
			BlockPos chaoIni = Retirada.chaoPerto(level, ini.x, p.getY(), ini.z, 4);
			if (chaoIni == null || Diretor.naTela(p, chaoIni) || Diretor.emZonaCalma(p, chaoIni.getX(), chaoIni.getY(), chaoIni.getZ())
					|| !Diretor.temLuzParaVer(level, chaoIni) || !level.isPositionEntityTicking(chaoIni)) {
				continue;
			}
			BlockPos chaoFim = caminhoPeloChao(level, chaoIni, fim);
			if (chaoFim == null) {
				continue;
			}
			String id = novoId();
			PedidoManifestacao pedido = (forcado ? PedidoManifestacao.deComando(null) : PedidoManifestacao.doDiretor(null))
					.comNota("OCUPADO_CAMPO");
			Diretor.criar(level, p, e, chaoIni, HospedeEntity.Modo.OCUPADO, 20 * 40, 1.0, CAMPO_SOME, pedido);
			HospedeEntity h = e.criatura;
			if (h == null) {
				return false;
			}
			h.definirOcupado(Vec3.atBottomCenterOf(chaoFim), true, true, () -> {
				if (!p.isRemoved() && id.equals(e.ocupadoId)) {
					visto(p, e);
					Depuracao.log(p, level.getGameTime() / 20, "OCUPADO id=" + id + " parou_e_olhou dist="
							+ String.format(Locale.ROOT, "%.0f", Math.sqrt(h.distanceToSqr(p))));
				}
			});
			iniciar(p, e, Tipo.CAMPO, id, h, tick + 20 * 45, forcado, seg, String.format(Locale.ROOT,
					"dist=%.0f de=%s para=%s", Math.sqrt(p.distanceToSqr(Vec3.atCenterOf(chaoIni))), pos(chaoIni), pos(chaoFim)));
			return true;
		}
		if (!forcado) {
			e.ocupadoProximo = Math.max(e.ocupadoProximo, seg + ESPERA_SEM_LUGAR);
		}
		Depuracao.log(p, seg, "OCUPADO campo sem_lugar");
		return false;
	}

	/** Dá para andar de um ponto ao outro pelo chão, sem degrau de mais de um bloco? Devolve o chão do fim, ou null. */
	@Nullable
	private static BlockPos caminhoPeloChao(ServerLevel level, BlockPos de, Vec3 para) {
		double dx = para.x - (de.getX() + 0.5);
		double dz = para.z - (de.getZ() + 0.5);
		double total = Math.sqrt(dx * dx + dz * dz);
		if (total < 6) {
			return null;
		}
		int passos = (int) Math.ceil(total / 2.0);
		BlockPos atual = de;
		for (int i = 1; i <= passos; i++) {
			double f = (double) i / passos;
			BlockPos chao = Retirada.chaoPerto(level, de.getX() + 0.5 + dx * f, atual.getY(), de.getZ() + 0.5 + dz * f, 1);
			if (chao == null) {
				return null;
			}
			atual = chao;
		}
		return atual;
	}

	// ----- Ela olha a casa (0.9.0-alpha50) -----

	static final double OLHA_PERTO = 22.0;
	static final double OLHA_LONGE = 45.0;
	static final double OLHA_SOME = 18.0;

	/**
	 * O que o dono viu por acaso em 20/12 (ela parada perto da casa, "observando a casa naturalmente", sem som) como um
	 * momento próprio: de noite, com ele em casa, ela lá fora, de pé, a 22-45 blocos da cama, virada para a casa e não
	 * para ele. Não anda. Vista, continua olhando a casa um instante e dissolve; sem ser vista, some em um minuto; ele
	 * chegando a dezoito blocos, some. Prefere um lugar que ele enxerga de onde está (uma janela, a porta aberta) e com
	 * luz; sem nenhum, qualquer um fora da tela (ele a acha se sair). Devolve se coube.
	 */
	private static boolean olha(ServerLevel level, ServerPlayer p, EstadoJogador e, long seg, long tick, boolean forcado) {
		BlockPos cama = camaDe(p);
		if (cama == null) {
			return false;
		}
		RandomSource sorte = p.getRandom();
		BlockPos melhor = null;
		int melhorNota = -1;
		double giro = sorte.nextDouble() * Math.PI * 2;
		for (int i = 0; i < 24; i++) {
			double ang = giro + i * (Math.PI * 2 / 24);
			double dist = OLHA_PERTO + sorte.nextDouble() * (OLHA_LONGE - OLHA_PERTO);
			BlockPos chao = Retirada.chaoPerto(level, cama.getX() + 0.5 + Math.cos(ang) * dist, cama.getY(),
					cama.getZ() + 0.5 + Math.sin(ang) * dist, 5);
			if (chao == null || !level.canSeeSky(chao.above()) || !level.isPositionEntityTicking(chao)
					|| Diretor.naTela(p, chao) || Diretor.emZonaCalma(p, chao.getX(), chao.getY(), chao.getZ())
					|| p.distanceToSqr(Vec3.atCenterOf(chao)) < OLHA_SOME * OLHA_SOME + 16) {
				continue;
			}
			int nota = (enxerga(level, p, chao.above()) ? 2 : 0) + (Diretor.temLuzParaVer(level, chao) ? 1 : 0);
			if (nota > melhorNota) {
				melhorNota = nota;
				melhor = chao;
			}
		}
		if (melhor == null) {
			if (!forcado) {
				e.ocupadoProximo = Math.max(e.ocupadoProximo, seg + ESPERA_SEM_LUGAR);
			}
			Depuracao.log(p, seg, "OCUPADO olha sem_lugar cama=" + pos(cama));
			return false;
		}
		String id = novoId();
		PedidoManifestacao pedido = (forcado ? PedidoManifestacao.deComando(null) : PedidoManifestacao.doDiretor(null))
				.comNota("OCUPADO_OLHA");
		Diretor.criar(level, p, e, melhor, HospedeEntity.Modo.OCUPADO, 20 * 60, 1.0, OLHA_SOME, pedido);
		HospedeEntity h = e.criatura;
		if (h == null) {
			return false;
		}
		BlockPos lugar = melhor;
		h.definirOcupado(Vec3.atBottomCenterOf(cama), false, false, () -> {
			if (!p.isRemoved() && id.equals(e.ocupadoId)) {
				visto(p, e);
				Depuracao.log(p, level.getGameTime() / 20, "OCUPADO id=" + id + " olha visto dist="
						+ String.format(Locale.ROOT, "%.0f", Math.sqrt(p.distanceToSqr(Vec3.atCenterOf(lugar)))));
			}
		});
		iniciar(p, e, Tipo.OLHA, id, h, tick + 20 * 65, forcado, seg, String.format(Locale.ROOT,
				"dist=%.0f daCama=%.0f pos=%s nota=%d", Math.sqrt(p.distanceToSqr(Vec3.atCenterOf(melhor))),
				Math.sqrt(melhor.distSqr(cama)), pos(melhor), melhorNota));
		return true;
	}

	// ----- O cômodo -----

	/** Apaga as luzes do cômodo, da mais longe para a mais perto, e as devolve numa piscada. Devolve se coube. */
	private static boolean comodo(ServerLevel level, ServerPlayer p, EstadoJogador e, long seg, long tick, boolean forcado) {
		BlockPos c = p.blockPosition();
		List<BlockPos> luzes = new ArrayList<>();
		for (BlockPos pos : BlockPos.betweenClosed(c.offset(-RAIO_COMODO, -2, -RAIO_COMODO), c.offset(RAIO_COMODO, 3, RAIO_COMODO))) {
			if (ApoioCaca.ehLuzQueApaga(level.getBlockState(pos)) && enxerga(level, p, pos)) {
				luzes.add(pos.immutable());
			}
		}
		if (luzes.size() < LUZES_MINIMO) {
			return false;
		}
		double[] dist = new double[luzes.size()];
		for (int i = 0; i < dist.length; i++) {
			dist[i] = p.distanceToSqr(Vec3.atCenterOf(luzes.get(i)));
		}
		List<BlockPos> ordem = new ArrayList<>();
		for (int i : ordemDeApagar(dist)) {
			ordem.add(luzes.get(i));
		}
		// Muitas luzes: ficam as mais perto dele (as últimas da ordem).
		if (ordem.size() > LUZES_MAXIMO) {
			ordem = new ArrayList<>(ordem.subList(ordem.size() - LUZES_MAXIMO, ordem.size()));
		}
		int n = ordem.size();
		int ultima = COMODO_ANTES + (n - 1) * COMODO_PASSO;
		int volta = ultima + COMODO_VOLTA;
		String id = novoId();
		iniciar(p, e, Tipo.COMODO, id, null, tick + volta + 60, forcado, seg, "luzes=" + n);
		e.ocupadoVisto = true; // está no cômodo com ele: não há como não ver
		if (!forcado) {
			Atencao.gastar(p, e, "ocupado:comodo", Atencao.custo(INTENSIDADE), seg);
			Familias.registrar(p, e, Familias.Familia.LUZ, "OCUPADO_COMODO", seg);
		}
		// O Diretor fica quieto até o fim, para nada mais sair por cima.
		e.proximoEvento = Math.max(e.proximoEvento, seg + volta / 20 + 30);
		Diretor.emudecer(level, p, volta / 20 + 4, "OCUPADO");
		for (int i = 0; i < n; i++) {
			BlockPos luz = ordem.get(i);
			Diretor.agendar(level, COMODO_ANTES + i * COMODO_PASSO, () -> {
				if (!p.isRemoved() && id.equals(e.ocupadoId) && p.level() == level
						&& Miragem.mostrar(level, p, luz, Blocks.AIR.defaultBlockState(), volta + 80, 0, MOTIVO_COMODO)) {
					ModSons.tocarEventoPara(p, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS,
							luz.getX() + 0.5, luz.getY() + 0.5, luz.getZ() + 0.5, 0.35F, 0.6F);
				}
			});
		}
		Diretor.agendar(level, ultima + COMODO_FOLEGO, () -> {
			if (!p.isRemoved() && id.equals(e.ocupadoId)) {
				ModSons.tocarNaCabeca(p, ModSons.Som.RESPIRACAO, 0.35F, 0.85F);
			}
		});
		// De olhos fechados: o cliente pula direto para o valor novo enquanto a tela está preta.
		Diretor.agendar(level, volta, () -> {
			if (!p.isRemoved() && id.equals(e.ocupadoId)) {
				Rede.efeito(p, PacoteEfeito.Tipo.PISCAR, PISCADA, 1.0F);
			}
		});
		Diretor.agendar(level, volta + PISCADA / 2 - 1, () -> {
			if (!p.isRemoved() && id.equals(e.ocupadoId) && p.level() == level) {
				int voltaram = Miragem.encerrar(level, p, MOTIVO_COMODO);
				Depuracao.log(p, level.getGameTime() / 20, "OCUPADO id=" + id + " luzes_voltaram=" + voltaram);
				terminar(p, e, "VOLTOU", level.getGameTime() / 20);
			}
		});
		return true;
	}

	// ----- Comum -----

	private static String novoId() {
		return "O" + String.format(Locale.ROOT, "%03d", ++contador);
	}

	private static void iniciar(ServerPlayer p, EstadoJogador e, Tipo tipo, String id, @Nullable HospedeEntity h, long ate,
			boolean forcado, long seg, String detalhe) {
		e.ocupadoTipo = tipo;
		e.ocupadoId = id;
		e.ocupadoForcado = forcado;
		e.ocupadoCriatura = h;
		e.ocupadoVisto = false;
		e.ocupadoAte = ate;
		Depuracao.log(p, seg, "OCUPADO id=" + id + " comecou tipo=" + tipo + " " + detalhe + " contexto=" + e.contexto
				+ " forcado=" + (forcado ? "sim" : "nao"));
	}

	/** Ele viu (chamado de dentro do tick da criatura: aqui não se mexe na Memoria). Paga a atenção agora. */
	private static void visto(ServerPlayer p, EstadoJogador e) {
		if (e.ocupadoVisto) {
			return;
		}
		e.ocupadoVisto = true;
		if (!e.ocupadoForcado) {
			Atencao.gastar(p, e, "ocupado:" + (e.ocupadoTipo == null ? "?" : e.ocupadoTipo.name().toLowerCase(Locale.ROOT)),
					Atencao.custo(INTENSIDADE), p.level().getGameTime() / 20);
		}
	}

	/** Dentro do tick do Diretor: a criatura da vez acabou? Então guarda na Memoria o que houve. */
	private static void acompanhar(ServerLevel level, ServerPlayer p, Memoria m, EstadoJogador e, long seg, long tick) {
		if (e.ocupadoTipo == Tipo.COMODO) {
			if (tick > e.ocupadoAte) {
				// Rede de segurança: a piscada não chegou a acontecer (ele saiu do mundo no meio, por exemplo).
				Miragem.encerrar(level, p, MOTIVO_COMODO);
				terminar(p, e, "PRAZO", seg);
			}
			return;
		}
		HospedeEntity h = e.ocupadoCriatura;
		boolean ainda = h != null && !h.isRemoved() && tick <= e.ocupadoAte;
		if (ainda) {
			return;
		}
		if (h != null && !h.isRemoved()) {
			h.sumir(level, false, "OCUPADO_PRAZO");
		}
		Tipo tipo = e.ocupadoTipo;
		boolean visto = e.ocupadoVisto;
		if (!e.ocupadoForcado && tipo != null) {
			if (visto) {
				int dia = dia(level);
				m.set(DIA, dia + 1);
				m.set(chaveTipo(tipo), dia + 1);
				m.add(VEZES, 1);
			} else {
				e.ocupadoProximo = seg + ESPERA_SEM_VER;
			}
		}
		terminar(p, e, visto ? "VISTO" : "NAO_VISTO", seg);
	}

	private static void terminar(ServerPlayer p, EstadoJogador e, String fim, long seg) {
		Depuracao.log(p, seg, "OCUPADO id=" + e.ocupadoId + " resumo tipo=" + e.ocupadoTipo + " fim=" + fim
				+ " visto=" + (e.ocupadoVisto ? "sim" : "nao") + " forcado=" + (e.ocupadoForcado ? "sim" : "nao"));
		e.ocupadoUltimoFim = fim;
		e.ocupadoTipo = null;
		e.ocupadoCriatura = null;
		e.ocupadoVisto = false;
	}

	/** O jogador enxerga este bloco de onde está? Pela forma que se vê; o próprio bloco não tampa a si mesmo. */
	private static boolean enxerga(ServerLevel level, ServerPlayer p, BlockPos alvo) {
		BlockHitResult r = level.clip(new ClipContext(p.getEyePosition(), Vec3.atCenterOf(alvo), ClipContext.Block.VISUAL,
				ClipContext.Fluid.NONE, p));
		return r.getType() == HitResult.Type.MISS || r.getBlockPos().equals(alvo);
	}

	private static String pos(BlockPos b) {
		return "(" + b.getX() + "," + b.getY() + "," + b.getZ() + ")";
	}

	// ===== Para os testes de servidor =====

	/** A criatura na porta da casa dele, agora, sem as travas de hora, distância e tela. Não conta para a memória. */
	public static boolean portaParaTeste(ServerPlayer p) {
		ServerLevel level = p.level();
		EstadoJogador e = Diretor.estado(p);
		BlockPos cama = camaDe(p);
		if (cama == null || e.ocupadoTipo != null) {
			return false;
		}
		e.ocupadoPorta = portaDaCasa(level, cama);
		e.ocupadoPortaEm = level.getGameTime() / 20;
		return porta(level, p, e, level.getGameTime() / 20, level.getGameTime(), true);
	}

	/**
	 * A porta como o Diretor tentaria (não forçada), só para o teste da falta de lugar: o pedido forçado não mexe na
	 * espera (comando não conta para a agenda). Use só onde não cabe ninguém: se couber, conta como do Diretor.
	 */
	public static boolean portaComoODiretorParaTeste(ServerPlayer p) {
		ServerLevel level = p.level();
		EstadoJogador e = Diretor.estado(p);
		BlockPos cama = camaDe(p);
		if (cama == null || e.ocupadoTipo != null) {
			return false;
		}
		e.ocupadoPorta = portaDaCasa(level, cama);
		e.ocupadoPortaEm = level.getGameTime() / 20;
		return porta(level, p, e, level.getGameTime() / 20, level.getGameTime(), false);
	}

	/** A criatura atravessando o campo, agora. Não conta para a memória. */
	public static boolean campoParaTeste(ServerPlayer p) {
		ServerLevel level = p.level();
		EstadoJogador e = Diretor.estado(p);
		return e.ocupadoTipo == null && campo(level, p, e, level.getGameTime() / 20, level.getGameTime(), true);
	}

	/** Hoje já teve: o Diretor não começa nenhum (para o teste que precisa de nada em volta, em casa, de noite). */
	public static void descansarHojeParaTeste(ServerPlayer p) {
		Memoria m = Memoria.de(p);
		m.set(DIA, dia(p.level()) + 1);
		m.salvar();
	}

	/** Ela lá fora olhando a casa, agora. Não conta para a memória. */
	public static boolean olhaParaTeste(ServerPlayer p) {
		ServerLevel level = p.level();
		EstadoJogador e = Diretor.estado(p);
		return e.ocupadoTipo == null && olha(level, p, e, level.getGameTime() / 20, level.getGameTime(), true);
	}

	/** As luzes do cômodo, agora. Não conta para a memória. */
	public static boolean comodoParaTeste(ServerPlayer p) {
		ServerLevel level = p.level();
		EstadoJogador e = Diretor.estado(p);
		return e.ocupadoTipo == null && comodo(level, p, e, level.getGameTime() / 20, level.getGameTime(), true);
	}

	/** Este chão está na tela dele? (A mesma conta de toda aparição.) */
	public static boolean naTelaParaTeste(ServerPlayer p, BlockPos chao) {
		return Diretor.naTela(p, chao);
	}

	/** O que está em curso, ou null. */
	public static @Nullable Tipo emCursoParaTeste(ServerPlayer p) {
		return Diretor.estado(p).ocupadoTipo;
	}

	/** Quantos segundos faltam para ele poder tentar de novo (0: já pode). */
	public static long esperaParaTeste(ServerPlayer p) {
		return Math.max(0, Diretor.estado(p).ocupadoProximo - p.level().getGameTime() / 20);
	}

	/** Como terminou o último. */
	public static @Nullable String ultimoFimParaTeste(ServerPlayer p) {
		return Diretor.estado(p).ocupadoUltimoFim;
	}

	/** A criatura da vez, ou null. */
	public static @Nullable HospedeEntity criaturaParaTeste(ServerPlayer p) {
		return Diretor.estado(p).ocupadoCriatura;
	}

	/** Quantas luzes ele vê apagadas agora. */
	public static int luzesApagadasParaTeste(ServerPlayer p) {
		return Miragem.ativas(p, MOTIVO_COMODO);
	}

	/** Quantas miragens de porta (as do Conferir) ele tem agora. */
	public static int portaMiragensParaTeste(ServerPlayer p) {
		return Miragem.ativas(p, Conferir.MOTIVO);
	}

	/** Roda o acompanhamento agora (o tick do Diretor não roda para o jogador de mentira em todos os testes). */
	public static void acompanharParaTeste(ServerPlayer p) {
		Memoria m = Memoria.de(p);
		acompanhar(p.level(), p, m, Diretor.estado(p), p.level().getGameTime() / 20, p.level().getGameTime());
		m.salvar();
	}
}
