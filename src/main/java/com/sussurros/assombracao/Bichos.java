package com.sussurros.assombracao;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Os bichos que ficam estranhos, aos poucos (0.9.0-alpha47, a ideia do dono de 20/12: "animais e criaturas ficassem
 * estranhos, às vezes encarando o jogador ou tomando padrões completamente diferentes"). Proposta 4.4 de
 * `pesquisa/2026-12-20-cama-bichos-trapaca-e-o-outro-lado.md`; o encarar o jogador já existia (perturbação da Atmosfera).
 *
 * Duas coisas:
 *
 * - O bicho que avisa de verdade: o gato ou o lobo dele (domado, a até 24 blocos) para e encara o lugar onde uma
 *   presença de verdade acabou de nascer. Nunca sem nada. Chamado de `Diretor.criar`.
 * - O cercado: ao acordar em casa depois de uma noite inteira, da fase 2 em diante, uma manhã em cada três ou quatro
 *   (a primeira é certa), os bichos do cercado mais perto da cama dele amanhecem arrumados, parados, virados para a
 *   cama: todos do lado mais perto dela (fase 2), em fila (fase 3), e na fase 4, uma manhã em duas, um deles dentro da
 *   casa, no meio do cômodo, virado para a cama. Ficam parados (sem IA) até ele chegar perto ou dez minutos passarem.
 *
 * Regras de forma: só bicho de criação (não domado) dentro de um cercado fechado (uma área de chão cercada que não
 * vaza: até 300 lugares a 16 blocos); nunca solta, nunca fere, nunca tira do cercado de vez; o de dentro da casa só se
 * a casa tem porta (como ter entrado) e nunca num bloco, perto da porta ou ao lado da cama. Bicho parado leva a
 * etiqueta `sussurros_parado` e volta a andar ao fechar o mundo e ao carregar. Sem o sorteio do mundo; não gasta
 * atenção (ele só acha se olhar); registra a família OBJETO. Nada por comando conta para a memória.
 */
public final class Bichos {
	private Bichos() {
	}

	public enum Forma {
		LADO, FILA, DENTRO
	}

	static final String ETIQUETA = "sussurros_parado";
	static final String DIA = "cercado_dia";      // o último dia arrumado, mais um
	static final String VEZES = "cercado_vezes";
	static final double CHANCE = 0.3;
	private static final int RAIO_CASA = 24;
	private static final int MAX_LUGARES = 300;
	private static final int RAIO_CERCADO = 16;
	private static final int MAX_BICHOS = 12;
	private static final double SOLTA_PERTO = 8;
	private static final double SOLTA_DENTRO = 4;
	private static final int PARADO_TICKS = 20 * 60 * 10;

	private record Parado(ResourceKey<Level> dimensao, UUID bicho, UUID jogador, long ateTick, double raio) {
	}

	private static final List<Parado> PARADOS = new ArrayList<>();

	static void inicializar() {
		ServerEntityEvents.ENTITY_LOAD.register((entidade, level) -> {
			if (entidade instanceof Animal a && a.entityTags().contains(ETIQUETA) && !estaNaLista(a.getUUID())) {
				soltar(a); // sobrou de uma sessão anterior
			}
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(Bichos::aoParar);
	}

	private static boolean estaNaLista(UUID id) {
		for (Parado p : PARADOS) {
			if (p.bicho().equals(id)) {
				return true;
			}
		}
		return false;
	}

	private static void soltar(Animal a) {
		a.setNoAi(false);
		a.removeTag(ETIQUETA);
	}

	private static void aoParar(MinecraftServer server) {
		for (Parado p : PARADOS) {
			ServerLevel level = server.getLevel(p.dimensao());
			if (level != null && level.getEntity(p.bicho()) instanceof Animal a) {
				soltar(a);
			}
		}
		PARADOS.clear();
	}

	// =====================================================================
	// Regras (puras)
	// =====================================================================

	/** Arruma nesta manhã? `vezes`: quantas manhãs já foram arrumadas. */
	public static boolean arruma(int fase, boolean emCasa, boolean noiteInteira, boolean ontemArrumou, int vezes, double sorteio) {
		if (fase < 2 || !emCasa || !noiteInteira || ontemArrumou) {
			return false;
		}
		return vezes == 0 || sorteio < CHANCE;
	}

	/** Que forma. `sorteio` em [0, 1). */
	public static Forma forma(int fase, double sorteio) {
		if (fase >= 4 && sorteio < 0.5) {
			return Forma.DENTRO;
		}
		return fase >= 3 ? Forma.FILA : Forma.LADO;
	}

	// =====================================================================
	// O bicho que avisa
	// =====================================================================

	/** Uma presença de verdade nasceu em `chao`: os bichos dele param e olham para lá. */
	static void avisar(ServerLevel level, ServerPlayer p, BlockPos chao) {
		if (level.dimension() != Level.OVERWORLD) {
			return;
		}
		Vec3 ponto = Vec3.atBottomCenterOf(chao).add(0, 1.4, 0);
		List<TamableAnimal> deles = level.getEntitiesOfClass(TamableAnimal.class, p.getBoundingBox().inflate(RAIO_CASA, 8, RAIO_CASA),
				a -> a.isAlive() && a.isTame() && a.isOwnedBy(p) && a.distanceToSqr(ponto) < 48 * 48);
		for (TamableAnimal a : deles) {
			Atmosfera.fazerOlhar(level, a, p, ponto, 20 * 5);
		}
		if (!deles.isEmpty()) {
			Depuracao.log(p, level.getGameTime() / 20, "BICHO avisou n=" + deles.size() + " pos=" + chao.toShortString());
		}
	}

	// =====================================================================
	// O cercado
	// =====================================================================

	/** De dentro do `Diretor.aoAcordar`, com a Memoria dele. */
	static void aoAcordar(ServerLevel level, ServerPlayer p, Memoria m, BlockPos cama) {
		if (level.dimension() != Level.OVERWORLD || p.isCreative() || p.isSpectator() || !PrimeiroContato.liberado(m)) {
			return;
		}
		int dia = (int) (level.getDefaultClockTime() / 24000L);
		boolean noiteInteira = p.isSleepingLongEnough() && !Diretor.ehNoite(level);
		boolean emCasa = m.get(Memoria.TEM_CAMA) == 1 && !Casa.deFora(m, cama);
		float sorteio = Relance.sorteioDaNoite(p.getUUID(), dia * 37 + 5);
		if (!arruma(m.get(Memoria.FASE), emCasa, noiteInteira, m.get(DIA) == dia, m.get(VEZES), sorteio)) {
			return;
		}
		Forma f = forma(m.get(Memoria.FASE), Relance.sorteioDaNoite(p.getUUID(), dia * 41 + 17));
		if (arrumar(level, p, cama, f, false)) {
			m.set(DIA, dia + 1);
			m.add(VEZES, 1);
		}
	}

	/** Arruma o cercado mais perto da cama. Devolve se arrumou. */
	static boolean arrumar(ServerLevel level, ServerPlayer p, BlockPos cama, Forma forma, boolean forcado) {
		long seg = level.getGameTime() / 20;
		AABB volta = new AABB(cama).inflate(RAIO_CASA, 8, RAIO_CASA);
		List<Animal> todos = level.getEntitiesOfClass(Animal.class, volta,
				a -> a.isAlive() && !(a instanceof TamableAnimal) && !a.isPassenger() && !a.isLeashed() && !estaNaLista(a.getUUID()));
		todos.sort(Comparator.comparingDouble((Animal a) -> a.distanceToSqr(Vec3.atCenterOf(cama))).thenComparing(Animal::getUUID));
		Set<BlockPos> cercado = null;
		List<Animal> dentro = new ArrayList<>();
		for (Animal a : todos) {
			Set<BlockPos> area = areaCercada(level, a.blockPosition());
			if (area == null) {
				continue;
			}
			for (Animal b : todos) {
				if (area.contains(b.blockPosition()) && dentro.size() < MAX_BICHOS) {
					dentro.add(b);
				}
			}
			if (dentro.size() >= 2) {
				cercado = area;
				break;
			}
			dentro.clear();
		}
		if (cercado == null) {
			Depuracao.log(p, seg, "CERCADO sem_cercado bichos=" + todos.size());
			return false;
		}
		Vec3 alvo = Vec3.atCenterOf(cama);
		List<BlockPos> lugares = new ArrayList<>(cercado);
		lugares.sort(Comparator.comparingDouble((BlockPos b) -> b.distToCenterSqr(alvo)).thenComparingLong(BlockPos::asLong));
		List<BlockPos> ordem = forma == Forma.LADO ? lugares : fila(lugares, dentro.size());
		Animal deDentro = null;
		BlockPos lugarDentro = null;
		if (forma == Forma.DENTRO) {
			lugarDentro = lugarNaCasa(level, p, cama);
			if (lugarDentro != null) {
				deDentro = dentro.remove(dentro.size() - 1);
			}
		}
		for (int i = 0; i < dentro.size() && i < ordem.size(); i++) {
			parar(level, p, dentro.get(i), ordem.get(i), alvo, SOLTA_PERTO);
		}
		if (deDentro != null) {
			parar(level, p, deDentro, lugarDentro, alvo, SOLTA_DENTRO);
		}
		if (!forcado) {
			Familias.registrar(p, Diretor.estado(p), Familias.Familia.OBJETO, "CERCADO_" + forma, seg);
		}
		Depuracao.log(p, seg, String.format(Locale.ROOT, "CERCADO arrumou forma=%s n=%d lugares=%d dentro=%s forcado=%s",
				forma, dentro.size(), cercado.size(), lugarDentro == null ? "nao" : lugarDentro.toShortString(), forcado ? "sim" : "nao"));
		return true;
	}

	/** Os lugares numa linha reta (a mais comprida, em x ou em z), a partir do mais perto da cama. */
	private static List<BlockPos> fila(List<BlockPos> porPerto, int quantos) {
		Set<BlockPos> todos = new HashSet<>(porPerto);
		List<BlockPos> melhor = List.of();
		for (BlockPos ini : porPerto) {
			for (Direction d : Direction.Plane.HORIZONTAL) {
				List<BlockPos> linha = new ArrayList<>();
				BlockPos b = ini;
				while (todos.contains(b) && linha.size() < quantos) {
					linha.add(b);
					b = b.relative(d, 1);
				}
				if (linha.size() > melhor.size()) {
					melhor = linha;
				}
			}
			if (melhor.size() >= quantos) {
				break;
			}
		}
		List<BlockPos> ordem = new ArrayList<>(melhor);
		for (BlockPos b : porPerto) {
			if (!ordem.contains(b)) {
				ordem.add(b);
			}
		}
		return ordem;
	}

	/** O chão que se alcança dali a pé sem pular (um degrau), se for fechado; senão null. */
	@Nullable
	static Set<BlockPos> areaCercada(ServerLevel level, BlockPos inicio) {
		BlockPos ini = pe(level, inicio);
		if (ini == null) {
			return null;
		}
		Set<BlockPos> vistos = new HashSet<>();
		ArrayDeque<BlockPos> fila = new ArrayDeque<>();
		vistos.add(ini);
		fila.add(ini);
		while (!fila.isEmpty()) {
			BlockPos b = fila.poll();
			if (Math.abs(b.getX() - ini.getX()) > RAIO_CERCADO || Math.abs(b.getZ() - ini.getZ()) > RAIO_CERCADO) {
				return null; // vaza
			}
			for (Direction d : Direction.Plane.HORIZONTAL) {
				BlockPos ao = b.relative(d);
				for (int dy = 1; dy >= -1; dy--) { // um degrau para cima (pulo) ou para baixo
					BlockPos c = ao.offset(0, dy, 0);
					if (!vistos.contains(c) && andavel(level, c)) {
						vistos.add(c);
						fila.add(c);
						if (vistos.size() > MAX_LUGARES) {
							return null;
						}
						break;
					}
				}
			}
		}
		return vistos.size() >= 3 ? vistos : null;
	}

	@Nullable
	private static BlockPos pe(ServerLevel level, BlockPos b) {
		for (int dy = 0; dy >= -1; dy--) {
			if (andavel(level, b.offset(0, dy, 0))) {
				return b.offset(0, dy, 0);
			}
		}
		return null;
	}

	/** Um bicho fica de pé ali: chão inteiro, dois de altura livres (a cerca tem um e meio de colisão), sem líquido. */
	private static boolean andavel(ServerLevel level, BlockPos b) {
		BlockState chao = level.getBlockState(b.below());
		return chao.isFaceSturdy(level, b.below(), Direction.UP) && Diretor.livre(level, b) && Diretor.livre(level, b.above())
				&& level.getFluidState(b).isEmpty() && !(level.getBlockState(b).getBlock() instanceof DoorBlock);
	}

	/**
	 * Um lugar no meio do cômodo da cama: andável, debaixo de teto, a três a cinco blocos da cama, a mais de um bloco
	 * de qualquer porta, fora da tela. Só se a casa tem porta (alcançada andando do lado da cama).
	 */
	@Nullable
	static BlockPos lugarNaCasa(ServerLevel level, @Nullable ServerPlayer p, BlockPos cama) {
		Set<BlockPos> vistos = new HashSet<>();
		ArrayDeque<BlockPos> fila = new ArrayDeque<>();
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos b = pe(level, cama.relative(d));
			if (b != null && vistos.add(b)) {
				fila.add(b);
			}
		}
		List<BlockPos> portas = new ArrayList<>();
		while (!fila.isEmpty() && vistos.size() < 200) {
			BlockPos b = fila.poll();
			for (Direction d : Direction.Plane.HORIZONTAL) {
				BlockPos c = b.relative(d);
				if (level.getBlockState(c).getBlock() instanceof DoorBlock) {
					if (!portas.contains(c)) {
						portas.add(c);
					}
					continue; // a porta é o fim do cômodo
				}
				BlockPos q = pe(level, c);
				if (q != null && !level.canSeeSky(q) && vistos.add(q)) {
					fila.add(q);
				}
			}
		}
		if (portas.isEmpty()) {
			return null;
		}
		List<BlockPos> bons = new ArrayList<>();
		for (BlockPos b : vistos) {
			double d = Math.sqrt(b.distSqr(cama));
			if (d < 3 || d > 5.5) {
				continue;
			}
			boolean pertoDaPorta = false;
			for (BlockPos porta : portas) {
				if (b.distSqr(porta) <= 4) {
					pertoDaPorta = true;
				}
			}
			if (!pertoDaPorta && (p == null || !Diretor.naTela(p, b))) {
				bons.add(b);
			}
		}
		bons.sort(Comparator.comparingDouble((BlockPos b) -> Math.abs(Math.sqrt(b.distSqr(cama)) - 4)).thenComparingLong(BlockPos::asLong));
		return bons.isEmpty() ? null : bons.get(0);
	}

	private static void parar(ServerLevel level, ServerPlayer p, Animal a, BlockPos onde, Vec3 olhaPara, double raio) {
		double dx = olhaPara.x - (onde.getX() + 0.5);
		double dz = olhaPara.z - (onde.getZ() + 0.5);
		float yaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
		a.getNavigation().stop();
		a.snapTo(onde.getX() + 0.5, onde.getY(), onde.getZ() + 0.5, yaw, 0.0F);
		a.setYHeadRot(yaw);
		a.setYBodyRot(yaw);
		a.setDeltaMovement(Vec3.ZERO);
		a.setNoAi(true);
		a.addTag(ETIQUETA);
		PARADOS.add(new Parado(level.dimension(), a.getUUID(), p.getUUID(), level.getGameTime() + PARADO_TICKS, raio));
	}

	/** Da Atmosfera, a cada cinco ticks: quem ele chegou perto, ou cujo tempo passou, volta a andar. */
	static void tick(ServerLevel level, long tick) {
		if (PARADOS.isEmpty()) {
			return;
		}
		Iterator<Parado> it = PARADOS.iterator();
		while (it.hasNext()) {
			Parado p = it.next();
			if (!p.dimensao().equals(level.dimension())) {
				continue;
			}
			Entity e = level.getEntity(p.bicho());
			if (!(e instanceof Animal a) || !a.isAlive()) {
				it.remove();
				continue;
			}
			Entity jogador = level.getEntity(p.jogador());
			boolean perto = jogador != null && jogador.distanceToSqr(a) < p.raio() * p.raio();
			if (perto || tick >= p.ateTick() || jogador == null) {
				soltar(a);
				it.remove();
				if (jogador instanceof ServerPlayer sp) {
					Depuracao.log(sp, tick / 20, "CERCADO solto motivo=" + (perto ? "PERTO" : "TEMPO"));
				}
			}
		}
	}

	// --- Para os testes de servidor ---

	public static boolean arrumarParaTeste(ServerPlayer p, BlockPos cama, Forma forma) {
		return arrumar(p.level(), p, cama, forma, true);
	}

	public static boolean paradoParaTeste(Animal a) {
		return a.isNoAi() && a.entityTags().contains(ETIQUETA) && estaNaLista(a.getUUID());
	}

	public static void avisarParaTeste(ServerPlayer p, BlockPos chao) {
		avisar(p.level(), p, chao);
	}
}
