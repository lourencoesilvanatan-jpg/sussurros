package com.sussurros.assombracao;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;

import com.sussurros.entidade.HospedeEntity;
import com.sussurros.rede.PacoteSentidos;

/**
 * Tudo o que o Diretor sabe sobre um jogador NESTA sessão (não é salvo no disco).
 * O que precisa sobreviver entre sessões fica em {@link Memoria}, {@link Lugares} e {@link Perfil}.
 */
final class EstadoJogador {
	// --- Criatura ---
	@Nullable HospedeEntity criatura;

	// --- Obsessão: escalada LENTA (a pressão é a tensão do momento) (v0.4.2) ---
	double obsessao;
	boolean obsessaoCarregada;

	// --- Sequência de ameaça (estado AMEACANDO) (v0.4.2) ---
	enum Cena {
		NENHUMA, PRESENCA, ESPREITANDO, PAUSA, GOLPE
	}

	Cena cena = Cena.NENHUMA;
	long cenaDesde;
	long cenaAte;
	boolean golpeDado;
	long ameacaLiberadaEm;
	/** 0.9.0-alpha40: o golpe desta sequência é o encalço (decidido uma vez, ao chegar ao golpe). */
	boolean golpeEncalco;
	/** O encalço desta sequência alcançou e a aparição atrás já foi tentada (uma vez só). */
	boolean encalcoCumprido;

	// --- O encalço (0.9.0-alpha40, ver Encalco) ---
	Encalco.@Nullable Ativo encalco;
	/** Terminou e ainda não foi guardado na Memoria (o tick do Diretor guarda). */
	Encalco.@Nullable Fim encalcoTerminou;
	/** Como terminou o último, para o log e os testes. */
	Encalco.@Nullable Fim encalcoUltimoFim;

	// --- O relance colado (0.9.0-alpha41, ver assombracao.Relance) ---
	enum Relance {
		NENHUM, PREPARO, ARMADO
	}

	Relance relance = Relance.NENHUM;
	@Nullable String relanceId;
	boolean relanceForcado;
	/** Até quando (tick) se espera a resposta do cliente. */
	long relanceAte;
	/** O que o cliente contou (PacoteRelance), ou 0. */
	int relanceResposta;
	@Nullable String relanceUltimoFim;

	// --- Ocupado (0.9.0-alpha43, ver assombracao.Ocupado) ---
	/** O que está em curso, ou null. */
	Ocupado.@Nullable Tipo ocupadoTipo;
	@Nullable String ocupadoId;
	boolean ocupadoForcado;
	/** A criatura da vez (porta e campo). */
	com.sussurros.entidade.@Nullable HospedeEntity ocupadoCriatura;
	/** Ele a viu de verdade (marcado pela própria criatura, fora do tick do Diretor). */
	boolean ocupadoVisto;
	/** Até quando (tick) o que está em curso pode durar, no máximo. */
	long ocupadoAte;
	/** Antes deste segundo não tenta de novo (a última tentativa ninguém viu). */
	long ocupadoProximo;
	/** A porta da casa dele, procurada de tempos em tempos. */
	net.minecraft.core.@Nullable BlockPos ocupadoPorta;
	long ocupadoPortaEm = -1;
	/** A distância dele à porta no segundo anterior, e há quantos segundos seguidos ele vem chegando. */
	double ocupadoDistCasa = -1;
	int ocupadoChegando;
	/** Como terminou o último, para o log e os testes. */
	@Nullable String ocupadoUltimoFim;

	// --- A cama que recusa (0.9.0-alpha45, ver assombracao.CamaQueRecusa) ---
	/** O segundo em que ele viu a criatura de verdade pela última vez (as de comando não contam), ou -1. */
	long criaturaVistaEm = -1;
	/** O dia do jogo da última recusa, ou -1: na mesma noite a segunda tentativa sempre deixa dormir. */
	int camaRecusouDia = -1;

	// --- Dormir fora (0.9.0-alpha46, ver assombracao.DormirFora) ---
	DormirFora.Degrau foraDegrau = DormirFora.Degrau.NADA;
	net.minecraft.core.BlockPos foraCama; // a cama em que ele deitou com um degrau decidido, ou null
	int foraNoiteDia = -1;

	// --- A casa dela (0.9.0-alpha50) ---
	net.minecraft.core.BlockPos casaDelaPos;  // o último bloco negado
	long casaDelaEm = -1;
	long segueProximo;               // o bicho que segue: segundo em que procura de novo

	// --- A trapaça (0.9.0-alpha49): o que o observador viu, e o que espera para acontecer ---
	int trapacaModo = -1;                 // -1 não visto; 0 sobrevivência/aventura; 1 criativo/espectador
	net.minecraft.world.phys.Vec3 trapacaPos;
	net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> trapacaDim;
	int trapacaEntidade = -1;
	int trapacaPendentes;                 // notas que ainda não foram para a Memoria (quem grava é o tick do Diretor)
	String trapacaTipo = "-";
	long trapacaUltimaNota = -1;          // segundo do mundo
	net.minecraft.core.BlockPos trapacaLugar;   // onde ele trapaceou (degrau 2)
	long trapacaLugarDesde = -1;
	boolean trapacaNoite;                 // a noite foi pulada (degrau 3)
	long trapacaCriativoDesde = -1;
	boolean trapacaCriativoFeito;         // nesta ida ao criativo ele já apareceu (degrau 4)
	boolean trapacaFraseDevida;           // degrau 5, na volta

	// --- Cena "Ele voltou com você" (v0.4.2a) ---
	enum CenaCasa {
		NENHUMA, ESPERA, SOM_FORA, PORTA, ESPERA_DENTRO, PRESENCA, ESPREITANDO, SILENCIO
	}

	CenaCasa cenaCasa = CenaCasa.NENHUMA;
	long cenaCasaAte;
	long cenaCasaDesde;
	boolean cenaCasaTeste;
	long cenaCasaLiberadaEm;
	int cenasCasaFeitas;
	long longeDesde = -1;
	boolean voltaPendente;

	// --- Cena "Algo no túnel" (0.4.3-exp1) ---
	enum CenaTunel {
		NENHUMA, ESPERA, ECO, RUIDO, PRESENCA, ESPREITANDO, SILENCIO
	}

	CenaTunel cenaTunel = CenaTunel.NENHUMA;
	long cenaTunelDesde;
	long cenaTunelAte;
	long cenaTunelLiberadaEm;
	int cenasTunelFeitas;
	long subsoloDesde = -1;
	/** 0.9.0-alpha28: a descida (o subsoloDesde dela) em que alguém já esteve na caverna (ver AlguemEsteveAqui). Uma por descida. */
	long alguemNaDescida = Long.MIN_VALUE;
	boolean tentouCenaTunel;
	boolean cenaTunelTeste;


	// --- Contexto do mundo (0.5-alpha): casa, subsolo, area aberta ou outro ---
	ContextoMundo.Tipo contexto = ContextoMundo.Tipo.OUTRO;
	long contextoDesde = -1;
	ContextoMundo.Tipo contextoCandidato = ContextoMundo.Tipo.OUTRO;
	long contextoCandidatoDesde = -1;
	final Atmosfera.Estado atmosfera = new Atmosfera.Estado();
	long abertoDesde = -1;
	boolean tentouCenaCampo;

	// --- Cena "Do outro lado do vidro" (0.5.0-alpha4): manifestação doméstica junto a uma janela ---
	enum CenaJanela {
		NENHUMA, ESPERA, APARICAO, OBSERVANDO, TOQUE, SILENCIO
	}

	CenaJanela cenaJanela = CenaJanela.NENHUMA;
	long cenaJanelaDesde;
	long cenaJanelaAte;
	long cenaJanelaLiberadaEm;
	long cenaJanelaVistaDesde = -1;
	int cenasJanelaFeitas;
	boolean cenaJanelaTeste;
	@Nullable BlockPos cenaJanelaPos;

	// --- Cena "Foi aqui" (0.5-alpha2): revisita um marco persistente de uma reação forte ---
	enum CenaMarco {
		NENHUMA, ESPERA, ECO, PRESENCA, OBSERVANDO, SILENCIO
	}

	CenaMarco cenaMarco = CenaMarco.NENHUMA;
	long cenaMarcoDesde;
	long cenaMarcoAte;
	long cenaMarcoLiberadaEm;
	boolean cenaMarcoTeste;
	long marcoPendente = Long.MIN_VALUE;
	@Nullable BlockPos cenaMarcoPos;
	final Set<Long> marcosUsadosSessao = new HashSet<>();

	// --- Cena "Na linha das arvores" (0.5-alpha) ---
	enum CenaCampo {
		NENHUMA, ESPERA, PRIMEIRA, OBSERVANDO_1, PAUSA, SEGUNDA, OBSERVANDO_2, SILENCIO
	}

	CenaCampo cenaCampo = CenaCampo.NENHUMA;
	long cenaCampoDesde;
	long cenaCampoAte;
	long cenaCampoLiberadaEm;
	int cenasCampoFeitas;
	boolean cenaCampoTeste;
	int cenaCampoLado = 1;

	// --- Telemetria (0.4.2a-test+): só para o log, não muda nada ---
	String cenaCasaId = "-";
	String cenaTunelId = "-";
	String cenaCampoId = "-";
	String cenaMarcoId = "-";
	String cenaJanelaId = "-";
	String ameacaId = "-";
	/** Como a última sequência de ameaça acabou ("-" se nenhuma acabou ainda). Para os testes. */
	String ameacaUltimoFim = "-";
	String silencioMotivo = "";
	String silencioCena = "-";

	// --- Intensidade-alvo: abatimento depois de algo forte (v0.4.2a) ---
	long ultimoForteSeg = -100000;

	// --- Rastro e âncoras (v0.4.2) ---
	final Rastro rastro = new Rastro();
	final Map<String, Integer> usosPortas = new HashMap<>();

	// --- Agenda ---
	long proximoEvento = -1;
	long ultimoEventoSeg = -1;
	long esperandoDesde = -1;
	/** Eventos sorteados neste segundo que não couberam no mundo: ficam fora do próximo sorteio do mesmo segundo. */
	final EnumSet<Evento> falhasAgora = EnumSet.noneOf(Evento.class);
	/** Depois de um segundo em que nada coube, ele só volta a tentar a partir daqui. */
	long semLugarAte = -1;
	/** Só para o log: por que as procuras de lugar falharam desde a última linha "LUGAR falhou". */
	final Aparicao.Falhas falhasDeLugar = new Aparicao.Falhas();
	/** O tick em que a procura de lugar apertado falhou por último: no mesmo tick ela daria a mesma resposta. */
	long dePertoFalhouEm = -1;

	// --- O plano B (0.9.0-alpha20, ver PlanoB): o que acontece quando uma construção acaba sem ninguém ---
	/** Onde a última procura que falhou quis pô-lo e não pôde. */
	Aparicao.@Nullable Quase quaseLugar;
	/** O último sinal que saiu: o seguinte, havendo escolha, é outro. */
	PlanoB.@Nullable Tipo planoBUltimo;
	/** Só para os testes: o que o último plano B fez ("-" se não houve nenhum). */
	String planoBResumo = "-";
	/** O vulto deste Véu não coube e o plano B já saiu no lugar dele. */
	boolean veuPlanoB;

	// --- A cota de corpo (0.9.0-alpha20, ver Cota) ---
	/** Uma aparição foi vista de verdade (ou houve caçada). Quem zera o relógio na Memoria é o tick do Diretor. */
	boolean cotaVisto;
	/** Segundo a partir do qual a cota pode tentar por conta própria de novo. */
	long cotaProximaTentativa;

	// --- A caverna com corpo (0.9.0-alpha22) ---
	/** As famílias do que saiu com ele debaixo da terra, e o relógio do subsolo sem nada que se toque (ver Familias). */
	final Familias.Estado familias = new Familias.Estado();
	/** A rachadura, a pedrinha e os morcegos (ver Caverna). */
	final Caverna.Estado caverna = new Caverna.Estado();
	/** O sinal que deixa algo no lugar (ver Referente, 0.9.0-alpha32). */
	final Referente.Estado referente = new Referente.Estado();

	// --- Ritmo e estados ---
	double pressao;
	EstadoDiretor estado = EstadoDiretor.CALMO;
	long estadoDesde = -1;
	int duracaoEstado = 60;
	int testesSemReacao;
	final EnumSet<Evento.Categoria> testadasNoTeste = EnumSet.noneOf(Evento.Categoria.class);
	boolean contato;
	double ultimaConfianca;
	long ultimaConfiancaSeg = -100000; // quando a última reação válida foi lida
	int testesFrustrados; // rodadas de TESTANDO que terminaram sem reação nenhuma (v0.4.1)
	/** Segundos deste ESCALANDO com tudo pronto para a ameaça menos o momento (ver PicoDaNoite, 0.9.0-alpha32). */
	long esperaDoEscuro;
	boolean forcando; // true enquanto um evento roda por COMANDO: não conta para nada (v0.4.1)
	final ArrayDeque<Double> confiancasRecentes = new ArrayDeque<>();
	int ultimoV;

	// --- Anti-repetição e cadeias ---
	final ArrayDeque<Evento> recentes = new ArrayDeque<>();
	// Chunks usados por aparições recentes: memória curta de posicionamento, só na sessão.
	final ArrayDeque<Long> aparicoesRecentes = new ArrayDeque<>();
	final ArrayDeque<String> pares = new ArrayDeque<>(); // "SOM>VISAO": sequências de tipos de medo
	@Nullable Evento ultimoEvento;
	@Nullable Evento sequencia;
	int elosCadeia;
	long carenciaAte = -1;
	boolean ecoPerto;

	// --- Aprendizado curto (volta ao neutro com o tempo) ---
	final EnumMap<Evento, Double> curtoEv = new EnumMap<>(Evento.class);
	final EnumMap<Evento.Categoria, Double> curtoCat = new EnumMap<>(Evento.Categoria.class);
	final EnumMap<Evento.Categoria, Double> interesse = new EnumMap<>(Evento.Categoria.class);

	// --- Leitura das reações ---
	final Leitura leitura = new Leitura();

	// --- Percepção atrasada (coisas que ele só nota depois) ---
	record Atrasado(Evento evento, Vec3 pos, long expira) {
	}

	final List<Atrasado> atrasados = new ArrayList<>();

	// --- Movimento por segundo ---
	boolean temUltimo;
	double ultX;
	double ultZ;
	float ultYaw;
	double velocidade;

	// --- Acumuladores do minuto (perfil) ---
	int minEscuro;
	int minEscuroCauteloso;
	int minNoiteOuSubsolo;
	int minComLuz;
	int minNoite;
	int minEmCasa;
	int minOlhadas;
	int minChunksNovos;

	// --- Memória sensorial ---
	// Ações recentes: O QUE você fez, ONDE e QUANDO (v0.4.2a; 0.4.2 guardava só o som).
	enum TipoAcao {
		QUEBRA, PORTA
	}

	record Acao(TipoAcao tipo, SoundEvent som, double x, double y, double z, long seg) {
	}

	final ArrayDeque<Acao> acoes = new ArrayDeque<>();
	final ArrayDeque<String> falas = new ArrayDeque<>();
	final ArrayDeque<Long> quebrasRecentes = new ArrayDeque<>();
	long ultimoDanoTick = -100000;

	// --- Vela ---
	double zonaX;
	double zonaY;
	double zonaZ;
	double zonaRaio = 8;
	long zonaAteTick = -1;

	// --- Isca Pálida (0.5.0-alpha4): tenta puxar a próxima PRESENCA para um ponto escolhido ---
	double iscaX;
	double iscaY;
	double iscaZ;
	long iscaAteTick = -1;
	boolean iscaAtiva;

	// --- Fio de Vigília (0.5.0-alpha3): detector local, não é zona segura ---
	double vigiaX;
	double vigiaY;
	double vigiaZ;
	double vigiaRaio = 6;
	long vigiaAteTick = -1;
	boolean vigiaAtiva;

	// --- Olho Sussurrante (0.8.1): usar muito não pode virar um botão de chamar a criatura ---
	/** Momentos (em segundos) dos usos recentes do Olho sem criatura por perto. */
	final ArrayDeque<Long> olhoUsos = new ArrayDeque<>();
	/** Depois de o Olho chamar uma aparição, ele só pode chamar outra a partir daqui. */
	long olhoRecargaAte = -1;

	/** Segundo em que o jogador olhou direto para a criatura pela última vez (para a leitura do avistamento). */
	long encarouSeg = -1000;

	// --- Cache do ambiente (portas e tochas por perto) ---
	long cacheTick = -100000;
	double cacheX;
	double cacheZ;
	final List<BlockPos> portas = new ArrayList<>();
	final List<BlockPos> tochas = new ArrayList<>();
	final List<BlockPos> janelas = new ArrayList<>();
	final List<BlockPos> baus = new ArrayList<>();

	// --- Sentidos (0.9): o que o cliente deste jogador mostra e toca. Só apresentação. ---
	/** O último pacote calculado. Os testes leem daqui, porque jogador de teste não recebe pacote. */
	PacoteSentidos sentidos = PacoteSentidos.NEUTRO;
	/** Valores impostos por comando de teste, enquanto durar. */
	@Nullable PacoteSentidos sentidosForcados;
	long sentidosForcadosAte = -1;
	/** Sensação de estar sendo olhado sem ninguém ali (o aviso que mente). */
	long vigiaFalsaAte = -1;
	float vigiaFalsaForca;
	long neblinaAte = -1;
	float neblinaForca;
	/** Janela em que os próprios passos ecoam. */
	long ecoPassoAte = -1;
	long semMusicaAte = -1;
	// --- O Véu (0.9) ---
	long veuDesde;
	long veuAte;
	long veuProximoEm;
	long veuVultoEm = -1;
	/** Quantas vezes o vulto deste Véu foi tentado sem caber. */
	int veuVultoTentativas;
	boolean veuFechou;
	/**
	 * A virada (0.9.0-alpha35): este Véu abriu com ele dentro de casa, a casa já foi copiada do outro lado, e se
	 * ele ainda estiver lá quando o Véu fechar, ele não volta: está do outro lado. A âncora é o ponto da cópia.
	 */
	boolean veuVirada;
	@Nullable
	BlockPos veuViradaAncora;
	/** A virada preparada veio de um Véu de comando: a visita não conta. */
	boolean veuViradaTeste;
	// --- O Avesso (0.9): a visita em curso. Não é salvo: o que sobrevive a fechar o jogo está na Memoria ---
	@Nullable
	BlockPos avessoAncora;
	long avessoDesde;
	long avessoAte;
	int avessoVisita;
	boolean avessoVulto;
	boolean avessoVem;
	boolean avessoTeste;
	boolean avessoSaindo;
	/** O que ele levou, posto do outro lado nesta visita (Levado), ou null. */
	net.minecraft.world.phys.@Nullable Vec3 levadoPosto;
	/** O que ficou diferente na casa e ele ainda não foi ver (Conferir, 0.9.0-alpha39). Some ao relogar, junto com a miragem. */
	java.util.List<net.minecraft.core.BlockPos> conferirPos = new java.util.ArrayList<>();
	int conferirDesde = -1;
	/** Esta visita começou numa virada: sair da casa (para debaixo do céu) é voltar, sem apagão. */
	boolean avessoVirada;
	// --- A Soleira (0.9): de que lado da porta ele estava na última olhada ---
	double soleiraFrente = Double.NaN;
	double soleiraLado;
	/** O aviso de uma caçada: a trilha sobe um pouco antes de ele aparecer (ou de não aparecer). */
	long cacaAvisoAte = -1;
	// --- A atenção (0.9): o orçamento único de tudo o que o mod empurra para este jogador (ver Atencao) ---
	double atencaoSaldo = Atencao.CAPACIDADE / 2;
	double ambienteSaldo = Atencao.CAPACIDADE_AMBIENTE / 2;
	long atencaoLivreEm;
	int atencaoFase;
	/** Segundo da última saída que passou por Atencao, de qualquer sistema (0.9.0-alpha31, ver Lacuna). -1: ainda nenhuma. */
	long ultimaSaida = -1;
	/** Uma carta do baralho deixou mais tochas empalidecerem até este segundo. */
	long chamasExtraAteSeg;
	/** A próxima tocha só empalidece a partir deste segundo (ver ChamasPalidas). */
	long chamaPalidaLiberadaEm;
	/** Vigia da criatura parada no tempo: o tickCount dela na última olhada, e há quantos segundos não muda. */
	int criaturaTickVisto = -1;
	int criaturaParadaSeg;
	/** A caçada devida só é cobrada depois deste segundo (um ou dois minutos depois de entrar ou de fugir). */
	long cacaDevidaApos;

	// --- Itens da 0.9 ---
	/** A Caixa de Música: onde está tocando e até quando. */
	double caixaX;
	double caixaY;
	double caixaZ;
	long caixaDesdeTick;
	long caixaAteTick = -1;
	boolean caixaCantarolou;
	/** Trégua comprada pelos ossos: nenhum acontecimento até aqui. */
	long treguaAte = -1;
	/** Trégua da oferenda aceita: dentro de casa, nada até aqui. */
	long treguaCasaAte = -1;
	/** Ele veio cobrar a oferenda que faltou (ou a afronta): as batidas na porta ganham peso até aqui. */
	long desfeitaAte = -1;
	// --- O primeiro contato (0.9.0-alpha14, ver PrimeiroContato) ---
	/** A criatura do contato foi vista. Quem grava isto na Memoria é o tick do Diretor. */
	boolean contatoVisto;
	/** Segundo a partir do qual o contato pode ser tentado de novo. */
	long contatoProximaTentativa;
	// --- O que o jogador já teve na mão (0.9.0-alpha14, ver Ensino) ---
	/** A última presença comum deste jogador foi das que vão embora andando: a seguinte não é. */
	boolean ultimaPresencaRecuou;
	/** Há uma página de item para entregar a partir deste segundo; -1 se não há. */
	long paginaDeItemApos = -1;
	/** Quantas páginas de item foram deixadas desde a última leitura dele: nunca mais do que as pedidas. */
	int paginasDeItemSemLer;
	/** Quantas páginas ele tinha lido na última olhada (para notar que leu mais uma). */
	int paginasLidasVistas = -1;
	/** Ossos de Agouro: quantas vezes jogou hoje (o dia do relógio do mundo). */
	long ossosDia = -1;
	int ossosNoDia;
	/** Onde está a vela de verdade da zona de calma, se coube colocar uma. */
	@Nullable BlockPos velaBloco;
	// --- A afronta (0.9.0-alpha25, ver Afronta) ---
	/** O que o jogador fez a ele desde o último segundo do Diretor: o número muda lá, com a Memoria do tick. */
	final java.util.List<Afronta.Motivo> afrontasPendentes = new java.util.ArrayList<>();
	/** Só para o log: qual foi a resposta na hora da última afronta. */
	String afrontaResposta = "-";
	/** O tick da última resposta na hora: duas seguidas em menos de dois segundos viram uma. */
	long afrontaRespostaTick = -1000;
	/** A aparição diante da qual ele já fechou a passagem (uma vez por aparição). */
	String afrontaFechouEm = "";
	/** A aparição em que ele bateu ou investiu: essa não conta como "deixou em paz". */
	String afrontaNaAparicao = "";

	// --- Lugar atual ---
	long ultimoChunk = Long.MIN_VALUE;
	boolean chunkEhMarco;
}
