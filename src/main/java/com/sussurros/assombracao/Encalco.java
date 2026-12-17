package com.sussurros.assombracao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import com.sussurros.rede.Rede;
import com.sussurros.registro.ModSons;

/**
 * O encalço (0.9.0-alpha40): a perseguição sem corpo. Ideia do dono em 15/12/2026, depois da sessão em que o
 * melhor momento foi uma caçada em que ele nunca viu a criatura ("os sons podem ficar dentro da cabeça do player,
 * e vai aumentando, dando a sensação de que está se aproximando, e o jogador fica tenso e corre, e enquanto ele vai
 * correndo coisas vão acontecendo"). Ver pesquisa/2026-12-15-sessao-e-ideias.md, 3.3.
 *
 * Não há criatura. Há um ponto, atrás do jogador, que vem na direção dele em linha reta (não anda pelo mundo, então
 * não trava em desnível nenhum). O som é a criatura: o batimento e a respiração na cabeça, mais rápidos e mais
 * altos quanto mais perto o ponto está; os passos, com lugar, vindos do ponto, só quando ele está perto. E o mundo
 * reage no caminho, uma coisa por vez: tochas apagando atrás, tochas ficando pálidas, uma tocha que aparece onde
 * não havia, um pedaço de parede que some. Tudo por miragem: só ele vê, nada do mundo muda, tudo volta.
 *
 * As regras de forma (não são número a ajustar):
 *   - o ponto é mais lento que o jogador correndo (5,3 contra 5,6 b/s) e mais rápido que ele andando (4,3): correr
 *     segura a distância, parar ou andar perde;
 *   - olhar para trás não encerra nada (é o contrário da caçada, de propósito: não há nada para olhar);
 *   - a luz forte encerra: fogo de verdade a dois blocos (fogueira acesa, lanterna, abóbora acesa: o bloco que dá
 *     luz 15), ou estar em casa. Tocha não serve, como na página 22. A página 31 ensina isto, e a margem dela tem de
 *     continuar verdadeira;
 *   - alcançado: silêncio absoluto e um sopro, e então (quando foi o golpe da ameaça) ele está ali atrás, de
 *     verdade, por um instante: a aparição atrás de sempre (Diretor.conduzirAmeaca). Não há captura nem dano, mas
 *     o encalço se cumpre, para não ensinar que é seguro (pesquisa/2026-12-15-o-medo-que-dura.md, 3A).
 *   - nunca por comando conta para a memória; nunca começa em casa nem colado num amigo (as mesmas travas da
 *     caçada, em Diretor.podeComecarCacada).
 *
 * Quando vem: é o golpe da sequência de ameaça (Diretor.conduzirAmeaca), no lugar da aparição atrás (fase 3) ou da
 * caçada (fase 4). A primeira vez vem no primeiro golpe da fase 3 em diante; depois, no máximo uma a cada dois dias
 * do jogo, e por sorteio (ver vez).
 *
 * O tick roda fora do tick do Diretor (os sons precisam de ritmo de tick), então ele não escreve na Memoria: quem
 * guarda o resultado é segundo, dentro do tick (ver a armadilha "Memoria dentro do tick" no CLAUDE.md).
 */
public final class Encalco {
	static final String MOTIVO = "ENCALCO";
	/** Quantos encalços terminaram (fora os de comando). É o que pede a página. */
	static final String VEZES = "encalcos";
	/** O dia do jogo em que o último começou. */
	static final String DIA = "encalco_dia";
	/** Quantos terminaram com ele alcançado. */
	static final String ALCANCADO = "encalco_alcancado";

	/** Onde o ponto começa, atrás dele. */
	static final double DISTANCIA_INICIAL = 30.0;
	/** Segundos parado no começo: é o aviso, com o batimento lento e de longe. */
	static final double AVISO_SEG = 4.0;
	static final double VELOCIDADE_INICIAL = 3.2;
	static final double ACELERACAO = 0.06;
	/** Mais rápido que andar (4,3) e mais lento que correr (5,6). */
	static final double VELOCIDADE_MAXIMA = 5.3;
	static final double ALCANCE = 1.5;
	static final double LONGE = 48.0;
	static final int DURACAO_MAXIMA = 20 * 75;
	/** A luz que o bloco dá, a partir da qual "a luz" encerra. Tocha dá 14: não chega. */
	static final int LUZ_FORTE = 15;
	static final int RAIO_DA_LUZ = 2;

	public enum Fim {
		LUZ, ALCANCOU, LONGE, TEMPO, CANCELADO
	}

	enum Reacao {
		APAGA, PALIDA, TOCHA, PAREDE
	}

	/** Um encalço em andamento. Vive no EstadoJogador, que não é salvo: fechar o mundo encerra. */
	static final class Ativo {
		final String id;
		final boolean forcado;
		double x;
		double z;
		int idade;
		int batimento;
		int respiracao = 40;
		int passo;
		int reacao = 20 * 6;
		double menor = Double.MAX_VALUE;
		long ultimoTick = -1;
		final List<String> reacoes = new ArrayList<>();

		Ativo(String id, boolean forcado, double x, double z) {
			this.id = id;
			this.forcado = forcado;
			this.x = x;
			this.z = z;
		}
	}

	private static int contador;

	private Encalco() {
	}

	// ===== As contas, sem mundo (EncalcoTest) =====

	/**
	 * Se o golpe desta sequência de ameaça é o encalço. A primeira vez é certa, da fase 3 em diante; depois, com
	 * dois dias do jogo desde o último, metade das vezes na fase 3 e um terço na 4 (lá ele divide a vez com a caçada).
	 */
	public static boolean vez(int fase, int vezes, int diasDesde, float sorteio) {
		if (fase < 3) {
			return false;
		}
		if (vezes <= 0) {
			return true;
		}
		if (diasDesde < 2) {
			return false;
		}
		return sorteio < (fase >= 4 ? 0.35F : 0.5F);
	}

	/** Blocos por segundo do ponto, pelos segundos desde o começo. Parado no aviso, depois acelera até o teto. */
	public static double velocidade(double segundos) {
		if (segundos < AVISO_SEG) {
			return 0.0;
		}
		return Math.min(VELOCIDADE_MAXIMA, VELOCIDADE_INICIAL + ACELERACAO * (segundos - AVISO_SEG));
	}

	/** 0 colado, 1 na distância do começo ou mais. */
	static double proximidade(double dist) {
		return Math.max(0.0, Math.min(1.0, (dist - 2.0) / (DISTANCIA_INICIAL - 2.0)));
	}

	/** Ticks entre um batimento e o seguinte: de 24 (longe) a 8 (colado). */
	public static int intervaloBatimento(double dist) {
		return (int) Math.round(8 + 16 * proximidade(dist));
	}

	/** Volume do batimento: de 0,35 (longe) a 0,9 (colado). Nunca alto: o teto é o da voz da caçada. */
	public static float volumeBatimento(double dist) {
		return (float) (0.9 - 0.55 * proximidade(dist));
	}

	/** Como termina agora, ou null se continua. A luz vem antes de tudo: quem chegou nela, chegou. */
	@Nullable
	public static Fim fim(double dist, int ticks, boolean luzForte, boolean emCasa) {
		if (luzForte || emCasa) {
			return Fim.LUZ;
		}
		if (dist < ALCANCE) {
			return Fim.ALCANCOU;
		}
		if (dist >= LONGE) {
			return Fim.LONGE;
		}
		if (ticks >= DURACAO_MAXIMA) {
			return Fim.TEMPO;
		}
		return null;
	}

	// ===== No mundo =====

	/**
	 * Começa (chamado pelo Diretor, dentro do tick, com a Memoria dele). Devolve false se não dá: modo criativo,
	 * outra dimensão, ou um encalço já em andamento.
	 */
	static boolean comecar(ServerLevel level, ServerPlayer p, Memoria m, EstadoJogador e, long seg, boolean forcado) {
		if (e.encalco != null || p.isCreative() || p.isSpectator() || level.dimension() != Level.OVERWORLD) {
			return false;
		}
		Vec3 atras = Diretor.pontoRelativo(p, 180, DISTANCIA_INICIAL);
		Ativo a = new Ativo("E" + String.format(Locale.ROOT, "%03d", ++contador), forcado, atras.x, atras.z);
		a.batimento = 10;
		e.encalco = a;
		e.encalcoUltimoFim = null;
		Diretor.emudecer(level, p, 8, MOTIVO);
		if (Rede.temCliente(p)) {
			// A neblina fecha enquanto durar (e abre devagar quando acaba): o que vem de trás não se vê de longe.
			e.neblinaAte = Math.max(e.neblinaAte, level.getGameTime() + DURACAO_MAXIMA);
			e.neblinaForca = Math.max(e.neblinaForca, 0.4F);
		}
		if (!forcado) {
			m.set(DIA, (int) (level.getDefaultClockTime() / 24000L));
		}
		Depuracao.log(p, seg, String.format(Locale.ROOT, "ENCALCO id=%s inicio dist=%.0f forcado=%s contexto=%s",
				a.id, DISTANCIA_INICIAL, forcado ? "sim" : "nao", e.contexto));
		return true;
	}

	/** De onde vem, agora (para o Diretor, que guarda a fonte do evento). */
	@Nullable
	static Vec3 ponto(ServerPlayer p, EstadoJogador e) {
		Ativo a = e.encalco;
		return a == null ? null : new Vec3(a.x, p.getY(), a.z);
	}

	/** A cada tick, para cada jogador com um encalço andando. */
	static void tick(ServerLevel level, long tick) {
		for (ServerPlayer p : level.players()) {
			EstadoJogador e = Diretor.estado(p);
			if (e.encalco != null) {
				tickDe(level, p, e, tick);
			}
		}
	}

	private static void tickDe(ServerLevel level, ServerPlayer p, EstadoJogador e, long tick) {
		Ativo a = e.encalco;
		// Quem foi para outra dimensão não é visto por este tick (ele só percorre os jogadores do mundo normal): ao
		// voltar, o buraco no relógio encerra. Sem isso o encalço ficava pendurado, e a ameaça esperando por ele.
		boolean sumiu = a.ultimoTick >= 0 && tick - a.ultimoTick > 40;
		a.ultimoTick = tick;
		if (sumiu || p.isRemoved() || !p.isAlive() || p.isCreative() || p.isSpectator() || p.isSleeping() || p.level() != level) {
			terminar(level, p, e, Fim.CANCELADO, tick);
			return;
		}
		a.idade++;
		double segundos = a.idade / 20.0;
		// Anda em linha reta na direção dele: não procura caminho, então nada o prende.
		double dx = p.getX() - a.x;
		double dz = p.getZ() - a.z;
		double dist = Math.sqrt(dx * dx + dz * dz);
		double passoDoTick = velocidade(segundos) / 20.0;
		if (dist > 1.0E-4 && passoDoTick > 0) {
			double anda = Math.min(passoDoTick, dist);
			a.x += dx / dist * anda;
			a.z += dz / dist * anda;
			dist -= anda;
		}
		a.menor = Math.min(a.menor, dist);
		Fim fim = fim(dist, a.idade, luzForte(level, p), e.contexto == ContextoMundo.Tipo.CASA);
		if (fim != null) {
			terminar(level, p, e, fim, tick);
			return;
		}
		sons(level, p, a, dist, segundos);
		if (segundos >= AVISO_SEG && --a.reacao <= 0) {
			a.reacao = 20 * 5 + p.getRandom().nextInt(41);
			reagir(level, p, e, a, tick);
		}
	}

	/**
	 * Fogo de verdade de perto: um bloco que dá luz 15 (fogueira acesa, lanterna, abóbora acesa, pedra luminosa,
	 * fogo, lava) a até dois blocos dele. Tocha dá 14 e não conta, nem com ele em cima dela: é a página 22.
	 */
	static boolean luzForte(ServerLevel level, ServerPlayer p) {
		BlockPos pes = p.blockPosition();
		for (BlockPos pos : BlockPos.betweenClosed(pes.offset(-RAIO_DA_LUZ, -1, -RAIO_DA_LUZ), pes.offset(RAIO_DA_LUZ, 2, RAIO_DA_LUZ))) {
			if (level.getBlockState(pos).getLightEmission() >= LUZ_FORTE) {
				return true;
			}
		}
		return false;
	}

	private static void sons(ServerLevel level, ServerPlayer p, Ativo a, double dist, double segundos) {
		RandomSource sorte = p.getRandom();
		if (--a.batimento <= 0) {
			boolean aviso = segundos < AVISO_SEG;
			a.batimento = aviso ? 30 : intervaloBatimento(dist);
			ModSons.tocarNaCabeca(p, ModSons.Som.BATIMENTO, aviso ? 0.3F : volumeBatimento(dist), 0.97F + sorte.nextFloat() * 0.06F);
		}
		if (dist < 14 && --a.respiracao <= 0) {
			a.respiracao = 50 + sorte.nextInt(21);
			float perto = (float) (1.0 - dist / 14.0);
			ModSons.tocarNaCabeca(p, ModSons.Som.RESPIRACAO, 0.25F + 0.35F * perto, 0.82F + sorte.nextFloat() * 0.08F);
		}
		double v = velocidade(segundos);
		if (dist < 12 && v > 0 && --a.passo <= 0) {
			// Uma passada a cada 1,6 bloco andado, com o som do chão de onde ele está.
			a.passo = Math.max(5, (int) Math.round(20 * 1.6 / v));
			double y = p.getY();
			BlockPos chao = BlockPos.containing(a.x, y - 0.5, a.z);
			BlockState debaixo = level.getBlockState(chao);
			SoundEvent som = debaixo.isAir() ? SoundEvents.STONE_STEP : debaixo.getSoundType().getStepSound();
			ModSons.tocarEventoPara(p, som, SoundSource.HOSTILE, a.x, y, a.z, 0.55F, 0.8F + sorte.nextFloat() * 0.1F);
		}
	}

	/** Uma coisa no mundo, por miragem. Tenta as quatro numa ordem sorteada e fica na primeira que coube. */
	private static void reagir(ServerLevel level, ServerPlayer p, EstadoJogador e, Ativo a, long tick) {
		List<Reacao> ordem = new ArrayList<>(List.of(Reacao.values()));
		// Gerador do jogador, não o do mundo: é apresentação e não pode mexer nos sorteios do Diretor.
		Collections.shuffle(ordem, new java.util.Random(p.getRandom().nextLong()));
		for (Reacao r : ordem) {
			if (reagir(level, p, e, a, r, tick)) {
				return;
			}
		}
	}

	private static boolean reagir(ServerLevel level, ServerPlayer p, EstadoJogador e, Ativo a, Reacao r, long tick) {
		RandomSource sorte = p.getRandom();
		double cone = Percepcao.coneSeguro(p);
		BlockPos feito = null;
		Familias.Familia familia = Familias.Familia.LUZ;
		switch (r) {
			case APAGA -> {
				// As tochas por onde ele passou apagam atrás dele, só para ele (até duas).
				Diretor.atualizarCacheAmbiente(level, p, e);
				int n = 0;
				for (BlockPos pos : e.tochas) {
					Vec3 centro = Vec3.atCenterOf(pos);
					BlockState st = level.getBlockState(pos);
					if (n >= 2 || !(st.is(Blocks.TORCH) || st.is(Blocks.WALL_TORCH)) || p.distanceToSqr(centro) > 14 * 14
							|| Diretor.pontoNaFrente(p, centro, cone) || Miragem.tem(p, pos)) {
						continue;
					}
					if (Miragem.mostrar(level, p, pos, Blocks.AIR.defaultBlockState(), 20L * (30 + sorte.nextInt(16)), 0, MOTIVO)) {
						ModSons.tocarEventoPara(p, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, centro.x, centro.y, centro.z, 0.4F, 0.85F);
						feito = pos;
						n++;
					}
				}
			}
			case PALIDA -> {
				Diretor.atualizarCacheAmbiente(level, p, e);
				for (BlockPos pos : e.tochas) {
					Vec3 centro = Vec3.atCenterOf(pos);
					BlockState real = level.getBlockState(pos);
					if (!(real.is(Blocks.TORCH) || real.is(Blocks.WALL_TORCH)) || p.distanceToSqr(centro) > 20 * 20
							|| Diretor.pontoNaFrente(p, centro, cone) || Miragem.tem(p, pos)) {
						continue;
					}
					BlockState palida = real.is(Blocks.WALL_TORCH)
							? Blocks.SOUL_WALL_TORCH.defaultBlockState()
									.setValue(BlockStateProperties.HORIZONTAL_FACING, real.getValue(BlockStateProperties.HORIZONTAL_FACING))
							: Blocks.SOUL_TORCH.defaultBlockState();
					if (Miragem.mostrar(level, p, pos, palida, 20L * (60 + sorte.nextInt(61)), 0, MOTIVO)) {
						feito = pos;
						break;
					}
				}
			}
			case TOCHA -> {
				// Uma tocha onde não havia, ao lado de para onde ele está indo, fora da tela: ele a acha correndo.
				for (int i = 0; i < 8 && feito == null; i++) {
					double angulo = (sorte.nextBoolean() ? 1 : -1) * (50 + sorte.nextInt(31));
					Vec3 alvo = Diretor.pontoRelativo(p, angulo, 8 + sorte.nextInt(6));
					BlockPos pos = lugarDeTocha(level, BlockPos.containing(alvo.x, p.getY(), alvo.z));
					if (pos != null && !Diretor.pontoNaFrente(p, Vec3.atCenterOf(pos), cone) && !Miragem.tem(p, pos)
							&& Miragem.mostrar(level, p, pos, Blocks.TORCH.defaultBlockState(), 20L * (40 + sorte.nextInt(21)), 0, MOTIVO)) {
						feito = pos;
					}
				}
			}
			case PAREDE -> {
				// Um pedaço de parede que some atrás dele (na altura da cabeça e acima, nunca o chão nem a altura dos
				// pés: não abre passagem, abre uma janela que não existia). O caminho por onde ele veio fica diferente.
				familia = Familias.Familia.OBJETO;
				for (int i = 0; i < 10 && feito == null; i++) {
					double angulo = 150 + sorte.nextInt(61);
					Vec3 alvo = Diretor.pontoRelativo(p, angulo, 4 + sorte.nextInt(6));
					BlockPos base = BlockPos.containing(alvo.x, p.getY() + 1, alvo.z);
					if (parede(level, p, base) && parede(level, p, base.above())
							&& !Diretor.pontoNaFrente(p, Vec3.atCenterOf(base), cone)) {
						long dura = 20L * (30 + sorte.nextInt(16));
						if (Miragem.mostrar(level, p, base, Blocks.AIR.defaultBlockState(), dura, 0, MOTIVO)) {
							Miragem.mostrar(level, p, base.above(), Blocks.AIR.defaultBlockState(), dura, 0, MOTIVO);
							feito = base;
						}
					}
				}
			}
		}
		if (feito == null) {
			return false;
		}
		a.reacoes.add(r.name());
		long seg = tick / 20;
		Depuracao.log(p, seg, String.format(Locale.ROOT, "ENCALCO id=%s reage tipo=%s pos=(%d,%d,%d)",
				a.id, r, feito.getX(), feito.getY(), feito.getZ()));
		if (!a.forcado) {
			Familias.registrar(p, e, familia, MOTIVO + "_" + r, seg);
		}
		return true;
	}

	/** Um lugar de ar com chão firme, de dois blocos abaixo a dois acima do ponto. */
	@Nullable
	private static BlockPos lugarDeTocha(ServerLevel level, BlockPos perto) {
		for (int dy = 2; dy >= -2; dy--) {
			BlockPos pos = perto.above(dy);
			if (level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
				return pos;
			}
		}
		return null;
	}

	/**
	 * Um bloco que pode sumir por miragem: inteiro, sem conteúdo (baú, fornalha), sem nada pendurado nele, com ar de
	 * um lado (é parede, não o meio da rocha) e longe dos pés dele.
	 */
	private static boolean parede(ServerLevel level, ServerPlayer p, BlockPos pos) {
		BlockState st = level.getBlockState(pos);
		if (st.isAir() || !st.isCollisionShapeFullBlock(level, pos) || level.getBlockEntity(pos) != null
				|| Miragem.tem(p, pos) || p.distanceToSqr(Vec3.atCenterOf(pos)) < 3 * 3 || pos.getY() < p.getBlockY() + 1) {
			return false;
		}
		boolean ar = false;
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockState lado = level.getBlockState(pos.relative(d));
			if (lado.isAir()) {
				ar = true;
			} else if (lado.getBlock() instanceof net.minecraft.world.level.block.TorchBlock
					|| lado.getBlock() instanceof net.minecraft.world.level.block.WallTorchBlock
					|| lado.hasProperty(BlockStateProperties.ATTACH_FACE)) {
				return false; // tem coisa presa nele: a tocha flutuaria
			}
		}
		return ar;
	}

	private static void terminar(ServerLevel level, ServerPlayer p, EstadoJogador e, Fim fim, long tick) {
		Ativo a = e.encalco;
		e.encalco = null;
		e.encalcoUltimoFim = fim;
		long seg = tick / 20;
		if (fim == Fim.ALCANCOU) {
			// Nada acontece: silêncio absoluto e um sopro, como quem apaga uma vela. O resto é com ele.
			Diretor.emudecer(level, p, 15, MOTIVO + "_ALCANCOU");
			ModSons.tocarNaCabeca(p, ModSons.Som.SOPRO, 0.7F, 0.8F);
		}
		// A neblina abre devagar, em três segundos.
		e.neblinaAte = Math.min(e.neblinaAte, level.getGameTime() + 60);
		Depuracao.log(p, seg, String.format(Locale.ROOT,
				"ENCALCO id=%s resumo fim=%s duracao=%ds menor=%.1f reacoes=%d tipos=%s forcado=%s",
				a.id, fim, a.idade / 20, a.menor == Double.MAX_VALUE ? -1.0 : a.menor, a.reacoes.size(),
				a.reacoes.isEmpty() ? "-" : String.join(",", a.reacoes), a.forcado ? "sim" : "nao"));
		if (!a.forcado && fim != Fim.CANCELADO) {
			e.encalcoTerminou = fim;
		}
	}

	/** Uma vez por segundo, dentro do tick do Diretor: guarda na Memoria do tick o que terminou. */
	static void segundo(ServerPlayer p, Memoria m, EstadoJogador e) {
		Fim fim = e.encalcoTerminou;
		if (fim == null) {
			return;
		}
		e.encalcoTerminou = null;
		m.set(VEZES, m.get(VEZES) + 1);
		if (fim == Fim.ALCANCOU) {
			m.set(ALCANCADO, m.get(ALCANCADO) + 1);
		}
	}

	/** Dias do jogo desde o último (muitos, se nunca houve). */
	static int diasDesde(ServerLevel level, Memoria m) {
		if (m.get(VEZES) <= 0 && m.get(DIA) == 0) {
			return Integer.MAX_VALUE / 2;
		}
		return (int) (level.getDefaultClockTime() / 24000L) - m.get(DIA);
	}

	// ===== Para os testes de servidor =====

	/** Começa um encalço como se fosse do Diretor (conta para a memória), com ele onde está. */
	public static boolean comecarParaTeste(ServerPlayer p) {
		EstadoJogador e = Diretor.estado(p);
		Memoria m = Memoria.de(p);
		boolean ok = comecar((ServerLevel) p.level(), p, m, e, p.level().getGameTime() / 20, false);
		m.salvar();
		return ok;
	}

	/** Força uma reação agora (APAGA, PALIDA, TOCHA ou PAREDE). Devolve se coube. */
	public static boolean reagirParaTeste(ServerPlayer p, String tipo) {
		EstadoJogador e = Diretor.estado(p);
		Ativo a = e.encalco;
		return a != null && reagir((ServerLevel) p.level(), p, e, a, Reacao.valueOf(tipo), p.level().getGameTime());
	}

	public static boolean ativoParaTeste(ServerPlayer p) {
		return Diretor.estado(p).encalco != null;
	}

	/** Onde estão as miragens do encalço deste jogador. */
	public static List<BlockPos> miragensParaTeste(ServerPlayer p) {
		return Miragem.posicoes(p, MOTIVO);
	}

	/** Como o último terminou, ou null se nenhum terminou nesta sessão. */
	@Nullable
	public static Fim ultimoFimParaTeste(ServerPlayer p) {
		return Diretor.estado(p).encalcoUltimoFim;
	}

	/**
	 * Como se ele tivesse tido um hoje: o golpe da ameaça volta a ser o de corpo pelos próximos dois dias do jogo.
	 * Para os testes que precisam da aparição no golpe.
	 */
	public static void jaTeveParaTeste(ServerPlayer p) {
		Memoria m = Memoria.de(p);
		m.set(VEZES, Math.max(1, m.get(VEZES)));
		m.set(DIA, (int) (((ServerLevel) p.level()).getDefaultClockTime() / 24000L));
		m.salvar();
	}

	/** Quantos encalços a Memoria dele conta (o que pede a página). */
	public static int vezesParaTeste(ServerPlayer p) {
		return Memoria.de(p).get(VEZES);
	}
}
