package com.sussurros.assombracao;

import java.util.Map;
import java.util.TreeMap;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import com.sussurros.rede.PacoteEfeito;

/**
 * Comando de TESTE (precisa de cheats ligados):
 *   /sussurros fase <0-4>        pula para uma fase (subindo, entrega os itens das fases puladas)
 *   /sussurros evento <nome>     força um evento agora (não conta para o aprendizado)
 *   /sussurros obsessao <0-100>  ajusta a obsessão (testar a sequência de ameaça sem esperar)
 *   /sussurros cena casa         começa a cena "Ele voltou com você" (teste: não aprende)
 *   /sussurros cena tunel        começa a cena "Algo no túnel" (teste: não aprende)
 *   /sussurros cena campo        começa a cena "Na linha das árvores" (teste: não aprende)
 *   /sussurros cena marco        começa a cena "Foi aqui" (teste: não aprende)
 *   /sussurros cena janela       começa a cena "Do outro lado do vidro" (teste: não aprende)
 *   /sussurros cena eco          toca um eco de ação do lugar onde você fez / do rastro (teste: não aprende)
 *   /sussurros cena parar        interrompe a cena em andamento (inclusive o silêncio do fim) e tira o Hóspede
 *   /sussurros teste sussurro estereo|cabeca|folego|lado   experimento: som sem direção (ver ROTEIRO-DE-TESTE.md)
 *   /sussurros teste sussurro tudo                         os três sons em sequência, numerados no chat
 *   /sussurros teste miragem [apagar|vermelha]             experimento: bloco que só você vê
 *   /sussurros cena luzfim                                 a luz no fim do túnel (miragem)
 *   /sussurros teste sosia <jogador> [agachado|deitado]    experimento: manequim com a pele de um jogador
 *   /sussurros memoria           mostra o que o mod lembra sobre você (SPOILER)
 *   /sussurros esquecer          apaga tudo e recomeça do zero
 *   /sussurros debug [on|off]    grava as decisões do Diretor em sussurros-debug.log (SPOILER). Começa ligado (0.9.0-alpha30); a escolha fica guardada
 */
public final class ComandoSussurros {
	private ComandoSussurros() {
	}

	public static void inicializar() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			LiteralArgumentBuilder<CommandSourceStack> raiz = Commands.literal("sussurros")
					.requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER));

			raiz.then(Commands.literal("fase")
					.then(Commands.argument("numero", IntegerArgumentType.integer(0, 4))
							.executes(ctx -> {
								ServerPlayer p = ctx.getSource().getPlayerOrException();
								int fase = IntegerArgumentType.getInteger(ctx, "numero");
								String msg = Diretor.definirFase(p, fase);
								ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
								return 1;
							})));

			raiz.then(Commands.literal("obsessao")
					.then(Commands.argument("valor", IntegerArgumentType.integer(0, 100))
							.executes(ctx -> {
								ServerPlayer p = ctx.getSource().getPlayerOrException();
								String msg = Diretor.definirObsessao(p, IntegerArgumentType.getInteger(ctx, "valor"));
								ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
								return 1;
							})));

			raiz.then(Commands.literal("cena")
					.then(Commands.literal("parar").executes(ctx -> {
						String msg = Diretor.pararCenas(ctx.getSource().getPlayerOrException());
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("casa").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarCenaCasa(p);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("tunel").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarCenaTunel(p);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("campo").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarCenaCampo(p);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("marco").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarCenaMarco(p);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("janela").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarCenaJanela(p);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("eco").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarEcoDeAcao(p);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("animais").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarPerturbacao(p, Perturbacao.TODOS_OLHANDO);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("luzfim").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarPerturbacao(p, Perturbacao.LUZ_NO_FIM);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("luz").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarPerturbacao(p, Perturbacao.PASSOU_PELA_MINA);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("caminho").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarPerturbacao(p, Perturbacao.O_CAMINHO_MUDOU);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("curral").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarPerturbacao(p, Perturbacao.HA_ALGO_NO_CURRAL);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					// 0.9.0-alpha22: as três coisas da caverna (ver Caverna).
					.then(Commands.literal("pedrinha").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarPerturbacao(p, Perturbacao.PEDRINHA);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("morcegos").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarPerturbacao(p, Perturbacao.MORCEGOS);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("rachadura").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarRachadura(p);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					// 0.9.0-alpha23.
					.then(Commands.literal("tampa").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarPerturbacao(p, Perturbacao.TAMPA);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("passagem").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarPerturbacao(p, Perturbacao.PASSAGEM_FECHADA);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					})));

			raiz.then(Commands.literal("pressagio").executes(ctx -> {
				ServerPlayer p = ctx.getSource().getPlayerOrException();
				String msg = Diretor.testarPressagio(p);
				ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
				return 1;
			}));

			raiz.then(Commands.literal("estrutura")
					.then(Commands.literal("marco").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarEstrutura(p, "marco");
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("posto").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarEstrutura(p, "posto");
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("nicho").executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						String msg = Diretor.testarEstrutura(p, "nicho");
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					})));

			LiteralArgumentBuilder<CommandSourceStack> evento = Commands.literal("evento");
			for (Evento ev : Evento.values()) {
				evento.then(Commands.literal(ev.name().toLowerCase()).executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					String falha = Diretor.forcarEvento(p, ev);
					String msg = falha == null
							? "[Sussurros] Evento: " + ev.name() + " (forçado: não conta para o aprendizado)"
							: "[Sussurros] " + ev.name() + " não pôde acontecer: " + falha;
					ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
					return 1;
				}));
			}
			raiz.then(evento);

			// O ritmo: sem spoiler, é o único "ajuste" que o dono mexe.
			LiteralArgumentBuilder<CommandSourceStack> ritmo = Commands.literal("ritmo").executes(ctx -> {
				ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] Ritmo atual: " + Diretor.definirRitmo(null)
						+ ". Opções: calmo, padrao, intenso."), false);
				return 1;
			});
			for (String nome : new String[] {"calmo", "padrao", "intenso"}) {
				ritmo.then(Commands.literal(nome).executes(ctx -> {
					ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] Ritmo: " + Diretor.definirRitmo(nome) + "."), false);
					return 1;
				}));
			}
			raiz.then(ritmo);

			raiz.then(Commands.literal("memoria").executes(ctx -> {
				ServerPlayer p = ctx.getSource().getPlayerOrException();
				Map<String, Integer> dados = new TreeMap<>(Memoria.de(p).copia());
				ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + dados), false);
				ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] agora: " + Diretor.resumo(p)), false);
				return 1;
			}));

			raiz.then(Commands.literal("debug")
					.executes(ctx -> {
						String estadoLog = Diretor.depuracaoLigada() ? "ligado" : "desligado";
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] Log " + estadoLog
								+ ". Use /sussurros debug on ou /sussurros debug off."), false);
						return 1;
					})
					.then(Commands.literal("on").executes(ctx -> {
						Depuracao.definir(true);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] Log ligado: " + Diretor.arquivoDepuracao()
								+ ". Fica ligado nas próximas vezes que você abrir o jogo."), false);
						return 1;
					}))
					.then(Commands.literal("off").executes(ctx -> {
						Depuracao.definir(false);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] Log desligado. Fica desligado até você usar /sussurros debug on."), false);
						return 1;
					})));

			// Experimentos do PLANO-MECANICAS.md: cada um responde a uma pergunta que só dá para ver jogando.
			LiteralArgumentBuilder<CommandSourceStack> teste = Commands.literal("teste");
			LiteralArgumentBuilder<CommandSourceStack> testeSussurro = Commands.literal("sussurro");
			for (String modo : new String[] {"tudo", "estereo", "cabeca", "folego", "lado"}) {
				testeSussurro.then(Commands.literal(modo).executes(ctx -> {
					String msg = Experimentos.sussurro(ctx.getSource().getPlayerOrException(), modo);
					ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
					return 1;
				}));
			}
			teste.then(testeSussurro);
			// Uma presença comum que, vista, vai embora andando em vez de sumir (para as fotos do teste de cliente).
			teste.then(Commands.literal("saida").executes(ctx -> {
				boolean ok = Retirada.presencaParaTeste(ctx.getSource().getPlayerOrException(), true);
				ctx.getSource().sendSuccess(() -> Component.literal(ok
						? "[Sussurros] Ele está por perto, fora da tela. Olhe para ele: em vez de sumir, vai embora andando."
						: "[Sussurros] Não achei lugar para ele aparecer."), false);
				return 1;
			}));
			// A aparição de perto, num lugar apertado (para as fotos do teste de cliente).
			LiteralArgumentBuilder<CommandSourceStack> dePerto = Commands.literal("deperto");
			for (boolean parado : new boolean[] {false, true}) {
				com.mojang.brigadier.Command<CommandSourceStack> acao = ctx -> {
					String achado = Diretor.dePertoParaTeste(ctx.getSource().getPlayerOrException(), parado);
					ctx.getSource().sendSuccess(() -> Component.literal(achado != null
							? "[Sussurros] Ele está perto, fora da tela (" + achado + ")."
							: "[Sussurros] Não achei lugar apertado para ele aqui. O log diz o que faltou."), false);
					return 1;
				};
				if (parado) {
					dePerto.then(Commands.literal("parado").executes(acao));
				} else {
					dePerto.executes(acao);
				}
			}
			teste.then(dePerto);
			// O sinal que fecha uma construção que acabou sem ninguém (para as fotos do teste de cliente).
			teste.then(Commands.literal("planob").executes(ctx -> {
				String saiu = Diretor.testarPlanoB(ctx.getSource().getPlayerOrException());
				ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] Plano B: " + saiu + "."), false);
				return 1;
			}));
			teste.then(Commands.literal("miragem")
					.executes(ctx -> {
						String msg = Experimentos.miragem(ctx.getSource().getPlayerOrException(), false);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					})
					.then(Commands.literal("apagar").executes(ctx -> {
						String msg = Experimentos.miragem(ctx.getSource().getPlayerOrException(), true);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("vermelha").executes(ctx -> {
						String msg = Experimentos.miragem(ctx.getSource().getPlayerOrException(), "vermelha");
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					})));
			RequiredArgumentBuilder<CommandSourceStack, String> testeSosia = Commands.argument("jogador", StringArgumentType.word())
					.executes(ctx -> {
						String msg = Experimentos.sosia(ctx.getSource().getPlayerOrException(),
								StringArgumentType.getString(ctx, "jogador"), "standing");
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					});
			for (String[] pose : new String[][] {{"agachado", "crouching"}, {"deitado", "sleeping"}}) {
				testeSosia.then(Commands.literal(pose[0]).executes(ctx -> {
					String msg = Experimentos.sosia(ctx.getSource().getPlayerOrException(),
							StringArgumentType.getString(ctx, "jogador"), pose[1]);
					ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
					return 1;
				}));
			}
			teste.then(Commands.literal("sosia")
					.executes(ctx -> {
						ctx.getSource().sendSuccess(() -> Component.literal(
								"[Sussurros] Falta o nome: /sussurros teste sosia <jogador> [agachado|deitado]. No jogo de teste o seu nome é Jogador."), false);
						return 1;
					})
					.then(testeSosia));
			// Sentidos (0.9): impõe o que o cliente mostra e toca, para conferir cada efeito isolado.
			teste.then(Commands.literal("sentidos")
					.then(Commands.argument("peso", FloatArgumentType.floatArg(0, 1))
							.then(Commands.argument("vigia", FloatArgumentType.floatArg(0, 1))
									.then(Commands.argument("caca", FloatArgumentType.floatArg(0, 1))
											.then(Commands.argument("neblina", FloatArgumentType.floatArg(0, 1))
													.executes(ctx -> {
														String msg = Diretor.testarSentidos(ctx.getSource().getPlayerOrException(),
																FloatArgumentType.getFloat(ctx, "peso"), FloatArgumentType.getFloat(ctx, "vigia"),
																FloatArgumentType.getFloat(ctx, "caca"), FloatArgumentType.getFloat(ctx, "neblina"), 0);
														ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
														return 1;
													})
													.then(Commands.argument("flags", IntegerArgumentType.integer(0, 7))
															.executes(ctx -> {
																String msg = Diretor.testarSentidos(ctx.getSource().getPlayerOrException(),
																		FloatArgumentType.getFloat(ctx, "peso"), FloatArgumentType.getFloat(ctx, "vigia"),
																		FloatArgumentType.getFloat(ctx, "caca"), FloatArgumentType.getFloat(ctx, "neblina"),
																		IntegerArgumentType.getInteger(ctx, "flags"));
																ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
																return 1;
															})))))));
			// Itens (0.9)
			LiteralArgumentBuilder<CommandSourceStack> testeOssos = Commands.literal("ossos");
			for (String d : new String[] {"nada", "silencio", "tregua", "apontam", "presenca", "amigo", "conta"}) {
				testeOssos.then(Commands.literal(d).executes(ctx -> {
					String msg = Diretor.testarOssos(ctx.getSource().getPlayerOrException(), d);
					ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
					return 1;
				}));
			}
			teste.then(testeOssos);
			teste.then(Commands.literal("oferenda")
					.then(Commands.literal("aceitar").executes(ctx -> {
						String msg = Diretor.testarOferenda(ctx.getSource().getPlayerOrException(), true);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					}))
					.then(Commands.literal("recusar").executes(ctx -> {
						String msg = Diretor.testarOferenda(ctx.getSource().getPlayerOrException(), false);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					})));
			LiteralArgumentBuilder<CommandSourceStack> testeLugar = Commands.literal("lugar");
			for (String qual : new String[] {"soleira", "boneco", "casa"}) {
				testeLugar.then(Commands.literal(qual).executes(ctx -> {
					String msg = Diretor.testarLugar(ctx.getSource().getPlayerOrException(), qual);
					ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
					return 1;
				}));
			}
			teste.then(testeLugar);
			teste.then(Commands.literal("avesso")
					.executes(ctx -> {
						String msg = Diretor.testarAvesso(ctx.getSource().getPlayerOrException(), true);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					})
					.then(Commands.literal("voltar").executes(ctx -> {
						String msg = Diretor.testarAvesso(ctx.getSource().getPlayerOrException(), false);
						ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
						return 1;
					})));
			teste.then(Commands.literal("baralho").executes(ctx -> {
				String msg = Diretor.testarBaralho(ctx.getSource().getPlayerOrException());
				ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] Carta: " + msg), false);
				return 1;
			}));
			teste.then(Commands.literal("conta").executes(ctx -> {
				String msg = Diretor.resumoDaConta(ctx.getSource().getPlayerOrException());
				ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
				return 1;
			}));
			LiteralArgumentBuilder<CommandSourceStack> testeEfeito = Commands.literal("efeito");
			for (PacoteEfeito.Tipo tipo : PacoteEfeito.Tipo.values()) {
				testeEfeito.then(Commands.literal(tipo.name().toLowerCase())
						.executes(ctx -> {
							String msg = Diretor.testarEfeito(ctx.getSource().getPlayerOrException(), tipo, 40);
							ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
							return 1;
						})
						.then(Commands.argument("ticks", IntegerArgumentType.integer(1, 2400))
								.executes(ctx -> {
									String msg = Diretor.testarEfeito(ctx.getSource().getPlayerOrException(), tipo,
											IntegerArgumentType.getInteger(ctx, "ticks"));
									ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] " + msg), false);
									return 1;
								})));
			}
			teste.then(testeEfeito);
			raiz.then(teste);

			raiz.then(Commands.literal("esquecer").executes(ctx -> {
				ServerPlayer p = ctx.getSource().getPlayerOrException();
				Diretor.esquecer(p);
				ctx.getSource().sendSuccess(() -> Component.literal("[Sussurros] Memória apagada."), false);
				return 1;
			}));

			dispatcher.register(raiz);
		});
	}
}
