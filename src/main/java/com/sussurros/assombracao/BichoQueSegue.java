package com.sussurros.assombracao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * O bicho que segue (0.9.0-alpha50, o item 3 da proposta 4.4 de 20/12 que tinha ficado para depois, e o pedido de
 * 20/12 à tarde: "as criaturas em volta cada vez mais estranhas"). Ver `pesquisa/2026-12-20-a-casa-dela.md`, 4.3.
 *
 * Um bicho de criação que não é dele (não domado, sem guia, sem cavaleiro, longe da casa) passa a segui-lo de longe,
 * a uns doze blocos, e **para quando é olhado**: na tela dele, fica sem IA, virado para ele; fora da tela, anda de novo
 * atrás dele. Dois minutos, e volta a ser bicho. Da fase 3 em diante, um dia em dois (hash do UUID e do dia, sem o
 * sorteio do mundo); na fase 4, dois bichos ao mesmo tempo. Nunca no outro lado, nunca com a caçada ou o encalço.
 *
 * Os bichos são de verdade: todos veem. A receita é a dos bichos parados: etiqueta `sussurros_segue`, lista do que está
 * ativo, solta ao fechar o mundo e ao carregar, e por tempo. Não gasta atenção (ele só nota se olhar para trás); família
 * CORPO quando começa. Nada por comando conta para a memória.
 */
public final class BichoQueSegue {
	private BichoQueSegue() {
	}

	static final String ETIQUETA = "sussurros_segue";
	static final String DIA = "segue_dia";       // dia + 1 do último
	static final String VEZES = "segue_vezes";
	static final float CHANCE = 0.5F;
	static final int DURACAO = 20 * 120;
	static final double DISTANCIA = 12.0;
	static final double PERTO = 7.0;
	static final double LONGE_DEMAIS = 64.0;
	private static final double PROCURA_MIN = 14.0;
	private static final double PROCURA_MAX = 40.0;
	private static final double LONGE_DA_CASA = 32.0;
	static final int SEM_BICHO = 60;

	/** Só bicho de criação: o que se cria num cercado (nada de cavalo-zumbi, que também é Animal para o jogo; nada de montaria, que pode ser dele). */
	static boolean deCriacao(Animal a) {
		var t = a.getType();
		return t == EntityTypes.COW || t == EntityTypes.SHEEP || t == EntityTypes.PIG || t == EntityTypes.CHICKEN
				|| t == EntityTypes.GOAT || t == EntityTypes.RABBIT || t == EntityTypes.MOOSHROOM;
	}

	private record Seguidor(ResourceKey<Level> dimensao, UUID bicho, UUID jogador, long ateTick) {
	}

	private static final List<Seguidor> ATIVOS = new ArrayList<>();

	static void inicializar() {
		ServerEntityEvents.ENTITY_LOAD.register((entidade, level) -> {
			if (entidade instanceof Animal a && a.entityTags().contains(ETIQUETA) && !ativo(a.getUUID())) {
				soltar(a);
			}
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(BichoQueSegue::aoParar);
	}

	// ===== Contas puras (JUnit) =====

	/** Hoje tem? Da fase 3, um dia em dois; nunca dois dias seguidos. */
	public static boolean hoje(int fase, int ultimoDia, int dia, float sorteio) {
		return fase >= 3 && (ultimoDia <= 0 || dia - (ultimoDia - 1) >= 2) && sorteio < CHANCE;
	}

	/** Quantos ao mesmo tempo. */
	public static int quantos(int fase) {
		return fase >= 4 ? 2 : 1;
	}

	// ===== No mundo =====

	private static boolean ativo(UUID id) {
		for (Seguidor s : ATIVOS) {
			if (s.bicho().equals(id)) {
				return true;
			}
		}
		return false;
	}

	private static void soltar(Animal a) {
		a.setNoAi(false);
		a.removeTag(ETIQUETA);
		a.getNavigation().stop();
	}

	private static void aoParar(MinecraftServer server) {
		for (Seguidor s : ATIVOS) {
			ServerLevel level = server.getLevel(s.dimensao());
			if (level != null && level.getEntity(s.bicho()) instanceof Animal a) {
				soltar(a);
			}
		}
		ATIVOS.clear();
	}

	/** Uma vez por segundo, de dentro do tick do Diretor, com a Memoria dele. */
	static void segundo(ServerLevel level, ServerPlayer p, Memoria m, EstadoJogador e, int fase, long seg) {
		if (level.dimension() != Level.OVERWORLD || e.forcando || p.isCreative() || p.isSpectator() || seg % 5 != 0 || seg < e.segueProximo) {
			return;
		}
		for (Seguidor s : ATIVOS) {
			if (s.jogador().equals(p.getUUID())) {
				return;
			}
		}
		int dia = (int) (level.getDefaultClockTime() / 24000L);
		if (m.get(DIA) == dia + 1 || !PrimeiroContato.liberado(m) || e.encalco != null || e.estado == EstadoDiretor.AMEACANDO
				|| e.avessoAte != 0 || e.cena != EstadoJogador.Cena.NENHUMA) {
			return;
		}
		if (!hoje(fase, m.get(DIA), dia, Relance.sorteioDaNoite(p.getUUID(), dia * 59 + 23))) {
			return;
		}
		int n = comecar(level, p, m, quantos(fase), false, seg);
		if (n == 0) {
			e.segueProximo = seg + SEM_BICHO; // sem bicho em volta: procura de novo daqui a um minuto, não a cada cinco segundos
		}
		if (n > 0) {
			m.set(DIA, dia + 1);
			m.add(VEZES, 1);
			Familias.registrar(p, e, Familias.Familia.CORPO, "BICHO_SEGUE", seg);
		}
	}

	/** Escolhe os bichos e começa. Devolve quantos. */
	static int comecar(ServerLevel level, ServerPlayer p, Memoria m, int quantos, boolean forcado, long seg) {
		Vec3 casa = m.get(Memoria.TEM_CAMA) == 1 ? new Vec3(m.get(Memoria.CAMA_X), m.get(Memoria.CAMA_Y), m.get(Memoria.CAMA_Z)) : null;
		List<Animal> candidatos = level.getEntitiesOfClass(Animal.class, new AABB(p.blockPosition()).inflate(PROCURA_MAX, 12, PROCURA_MAX),
				a -> a.isAlive() && deCriacao(a) && !(a instanceof TamableAnimal t && t.isTame()) && !a.isLeashed() && !a.isVehicle()
						&& !a.isPassenger() && !a.isNoAi() && !a.entityTags().contains(Bichos.ETIQUETA) && !a.entityTags().contains(ETIQUETA)
						&& a.distanceTo(p) >= (forcado ? 4.0 : PROCURA_MIN)
						&& (casa == null || forcado || a.position().distanceTo(casa) > LONGE_DA_CASA)
						&& (forcado || !Diretor.naTela(p, a.blockPosition())));
		candidatos.sort(Comparator.comparingDouble((Animal a) -> a.distanceToSqr(p)).thenComparing(Animal::getStringUUID));
		int n = 0;
		for (Animal a : candidatos) {
			if (n >= quantos) {
				break;
			}
			a.addTag(ETIQUETA);
			ATIVOS.add(new Seguidor(level.dimension(), a.getUUID(), p.getUUID(), level.getGameTime() + DURACAO));
			n++;
			Depuracao.log(p, seg, String.format(Locale.ROOT, "BICHO_SEGUE comecou bicho=%s dist=%.0f forcado=%s",
					a.getType().getDescriptionId(), a.distanceTo(p), forcado ? "sim" : "nao"));
		}
		if (n == 0 && !forcado) {
			Depuracao.log(p, seg, "BICHO_SEGUE sem_bicho");
		}
		return n;
	}

	/** Da Atmosfera, a cada cinco ticks: na tela, parado e virado para ele; fora, andando atrás dele. */
	static void tick(ServerLevel level, long tick) {
		if (ATIVOS.isEmpty()) {
			return;
		}
		Iterator<Seguidor> it = ATIVOS.iterator();
		while (it.hasNext()) {
			Seguidor s = it.next();
			if (!s.dimensao().equals(level.dimension())) {
				continue;
			}
			Entity ent = level.getEntity(s.bicho());
			if (!(ent instanceof Animal a) || !a.isAlive()) {
				it.remove();
				continue;
			}
			Entity j = level.getEntity(s.jogador());
			boolean fim = !(j instanceof ServerPlayer p) || p.level() != level || tick >= s.ateTick()
					|| p.distanceTo(a) > LONGE_DEMAIS || a.isLeashed() || a.isVehicle();
			if (fim) {
				soltar(a);
				it.remove();
				if (j instanceof ServerPlayer sp) {
					Depuracao.log(sp, tick / 20, "BICHO_SEGUE fim motivo=" + (tick >= s.ateTick() ? "TEMPO" : "LONGE"));
				}
				continue;
			}
			ServerPlayer p = (ServerPlayer) j;
			if (Diretor.naTela(p, a.blockPosition())) {
				if (!a.isNoAi()) {
					a.getNavigation().stop();
					a.setDeltaMovement(Vec3.ZERO);
					a.setNoAi(true);
				}
				double dx = p.getX() - a.getX();
				double dz = p.getZ() - a.getZ();
				float yaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
				a.setYRot(yaw);
				a.setYHeadRot(yaw);
				a.setYBodyRot(yaw);
			} else {
				if (a.isNoAi()) {
					a.setNoAi(false);
				}
				double d = a.distanceTo(p);
				if (d > DISTANCIA) {
					Vec3 para = p.position().add(a.position().subtract(p.position()).normalize().scale(DISTANCIA - 1));
					a.getNavigation().moveTo(para.x, para.y, para.z, 1.15);
				} else if (d < PERTO) {
					a.getNavigation().stop();
				}
			}
		}
	}

	// ===== Para os testes de servidor =====

	public static int comecarParaTeste(ServerPlayer p, int quantos) {
		return comecar(p.level(), p, Memoria.de(p), quantos, true, p.level().getGameTime() / 20);
	}

	public static boolean seguindoParaTeste(Animal a) {
		return a.entityTags().contains(ETIQUETA) && ativo(a.getUUID());
	}

	public static void tickParaTeste(ServerPlayer p) {
		tick(p.level(), p.level().getGameTime());
	}
}
