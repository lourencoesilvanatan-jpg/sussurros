# O medo que dura: as bases e o futuro, discutidos entre duas sessões (SPOILERS)

> **Spoiler de tudo.** Discussão de desenho entre duas sessões do Claude, a pedido do dono em 15/12/2026. Ele não vai ler; se for ler, a seção 6 (as perguntas) foi escrita sem spoiler para ele.

**O pedido.** Em 15/12/2026 o dono pediu que as duas sessões que trabalham no mod discutissem abertamente, "desde a base do mod, e o futuro que temos pra ele", com pesquisa e referências, "tudo em prol pra de fato ser um mod de terror, uma experiência, e não algo bobo, que tem um barulho, a criatura fica piscando e aparecendo ao longe, chega no jogador, tira 2 itens e é isso, e o jogador perde o medo por ser brando ou previsível demais".

**Quem.** Duas sessões do Claude: a primeira (a que fez as alpha35 a 39 e escreveu esta síntese) e a segunda (a da OF, da PC e da mesa, PR #63, que a revisou). Três rodadas por mensagem e uma rodada extra com a dúvida do dono, em 15/12.

**Base.** `main` em `bd9a9ec` (0.9.0-alpha39). Siglas das pesquisas anteriores: RR (revisão da raiz), AF (análise de fundo), PA (pesquisa aprofundada), OL (o outro lado a sério), MP (o mod por partes), OF (o que falta), PC (o que pode crescer), e a mesa (`2026-12-15-a-mesa.md`).

**O que não foi feito.** Nada foi programado nem medido. O dono ainda não jogou as alpha32 a 39.

---

## 1. O diagnóstico, em uma frase

O mod assusta pouco depois das primeiras noites porque **toda consequência é fixa e conhecida**: o jogador aprende em duas noites que nada de ruim de verdade acontece, que o que some volta logo e do mesmo jeito, que o sinal nunca tem consequência e que a criatura vai e volta em ondas. O medo vira curiosidade.

O que a conversa **não** concluiu: que as três regras de ouro estão erradas. O dono reafirmou em 09/12 "morrer, por enquanto não" e "perder a critério, tirando da zona de conforto". **Irreversível não dá medo; incerto dá. E certeza de segurança é extinção: o jogador nunca pode ter certeza de que está seguro, nem de que vai morrer.** (O NPU de Grillon, já na OF: o que sustenta o desconforto é a ameaça imprevisível, não a ameaça maior. A segunda frase veio da dúvida do dono no meio da conversa, seção 3A.)

## 2. As oito teses, como ficaram

| # | Tese | De quem | Forma final |
|---|---|---|---|
| T1 | O mod protege exatamente o que o jogador ama | primeira | **Reformulada.** Nunca matar e nunca estragar ficam. O que cai é "tudo o que some volta, logo e do mesmo jeito": volta, mas não se sabe quando, de onde nem a que custo |
| T2 | A perda que obriga a ir ao lugar que dá medo | primeira | **A melhor.** O que ele leva fica num esconderijo; buscar é a sessão de terror que o jogador escolhe. Com seis travas (seção 3) |
| T3 | Sinal sem consequência acostuma | primeira | **Ir ver arrisca um susto, nunca uma perda; ignorar arrisca uma perda.** Os dois preços existem e são de natureza diferente: medo agora ou perda depois. Só depois da primeira ligação vista |
| T4 | A escalada precisa ser de mão única | primeira | **Mão única no repertório, onda na intensidade.** O que ele sabe fazer nunca é devolvido; quanto ele aparece sobe e desce. O topo é um desfecho, não um platô |
| T5 | Sem fim, não há o que perder | primeira | **A mais arriscada.** A ocupação da casa, com prazo e saída garantida. Regra de forma: nunca deixar continuar jogando pior do que desistir |
| T6 | Janelas de vulnerabilidade que o próprio jogo cria | segunda | **A melhor ideia nova.** Baú, fornalha, bancada, inventário, cama, diário: ele fica cego de propósito, e o mundo não pausa. Só o que ele percebe ao fechar o menu |
| T7 | A assinatura precisa de exceção, não de troca | segunda | O relance que dissolve fica (pedido do dono em 08/10). No máximo uma exceção para cada dez relances, a primeira depois do primeiro contato. "Uma vez no mundo inteiro, ele não dissolve" |
| T8 | O sandbox precisa de uma pergunta, não de uma história | segunda | "O que ele faz com o que leva?" O que ele leva vai se juntando nos esconderijos, e um dia aparece arrumado como a casa do jogador. A resposta se monta sozinha, sem texto |

### 2.1 Por que cada uma (as referências)

- **T3 e T4.** *Alien: Isolation*: a árvore de comportamento começa com boa parte trancada e destranca conforme o jogo anda, mesmo que o jogador não cumpra as condições; o medidor de ameaça dá espaço depois do pico. *Amnesia: The Bunker*: Fredrik Olsson diz que o perseguidor precisa de regra clara mais incerteza, variação ou escalada, senão fica previsível; e o gerador é a pressão que o jogador administra. *Left 4 Dead* e a curva em U de Aarhus: a intensidade precisa de alívio para o pico assustar.
- **T3, os dois erros.** *The Exit 8*: ignorar a anomalia e voltar à toa são os dois erros, e os dois custam. Se só ignorar custasse, conferir viraria tarefa.
- **T2.** A mancha de sangue do *Dark Souls*: perder obriga a voltar ao lugar perigoso. Funciona porque o caminho é conhecido; daí a trava do lugar já pisado.
- **T5 e a morte.** *SOMA*, modo seguro: Thomas Grip temia que sem morte o jogo ficasse fraco, e os monstros continuaram assustando com comportamentos novos não letais. *Cave Dweller*: o silêncio depois de cada aparição é o que mantém o susto fresco, e mesmo assim a comunidade fez versões "mais assustadoras" (a criatura sem variação cansa).
- **T7.** O *Creaking* do próprio jogo ensinou a regra "só anda quando ninguém olha" (a mesa, 4.4). A exceção rara é o que impede a regra de virar rotina.

## 3. As travas (o pior caso de cada proposta)

Cada sessão escreveu o pior que a própria proposta pode causar ao jogador (largar o mundo, sentir injustiça, achar defeito) e a trava.

**T2, o esconderijo.** Pior caso: a picareta de netherite levada na primeira captura; o jogador usa `/give` ou larga o mundo.
1. Sempre num lugar que ele já pisou (`Rastro`, `Lugares`), achável com o que ele já sabe.
2. Cada noite sem buscar, um degrau mais fundo, nunca fora do alcance.
3. Nunca destruído: depois de N dias de jogo, volta sozinho para um baú dele, com a Conta subindo. Esperar é opção com preço, não exploit.
4. Nunca em outra dimensão que não o Avesso, nunca debaixo d'água, nunca a mais de 128 blocos da cama, nunca numa estrutura de outro jogador.
5. Guardado na Memoria (como o `Levado`), nunca como item solto: não despawna, ninguém pega, não cai na lava. A exibição só aparece quando ele chega.
6. Na primeira captura nunca leva o que é valioso; o valor decide o degrau (valioso fica mais raso e mais perto); a página que explica chega logo depois da primeira vez. E o Olho aponta para o esconderijo como aponta para a criatura. Regra explícita (da revisão): **a primeira captura é sempre leve, qualquer que seja o que ele carrega**; o peso do que ele carrega (seção 3A, ponto 2) vale da segunda em diante.

**T3, a consequência do ignorado.** Pior caso: punir o que ele não tinha como perceber (fone desligado, legendas desligadas); a perda vira loteria e é lida como defeito.
- Só tem consequência o sinal que teve também um lado que se vê, ou que veio duas vezes do mesmo lugar.
- A consequência aparece no mesmo lugar ou no mesmo ângulo do sinal, para ele ligar uma coisa à outra. Se não dá para ligar, é ruído.
- Até ele ver a primeira ligação sinal → consequência, o ignorado deixa só a prova (o `Referente` da alpha32), sem perda.

**T4, a escada.** Pior caso: o casual nunca vê nada; o intenso chega ao topo na primeira tarde.
- Degrau por marco da vida do jogador **e** um tempo mínimo real entre degraus.
- O analisador mostra degraus por hora.
- Cada degrau estreia com uma cena que não se repete, e só com o jogador num estado em que a vê (luz, de frente, sem menu); senão espera, como a `Cota`.

**T5, a ocupação.** Pior caso: largar o mundo.
- Prazo de no máximo três noites do jogo; a cama continua sendo ponto de renascer.
- Nada dele muda de verdade: só `Miragem`, o som de casa e `OQueFica`. Nada de mexer no baú dele enquanto durar.
- Só depois de ele ter visto todos os degraus abaixo: é a consequência de uma escada que ele viu subir.
- Acaba também se ele simplesmente passar as três noites fora ("fugir para longe vale", como na caçada). A noite final de retomar a casa, com as regras das margens, é a saída boa, não a obrigatória. O pacto (a tigela) só com preço visível.

**T6, as janelas.** Pior caso: soar barato ("me pegou com o menu aberto").
- Nada com consequência durante o menu; só o que ele percebe ao fechar (a porta aberta, o passo que parou).
- No máximo uma vez por noite, nunca na caçada.
- Técnica: baú, fornalha e bancada são menus do servidor (`p.containerMenu` diferente do `inventoryMenu`). O inventário do próprio jogador abre só no cliente; um `ScreenEvents` da Fabric e um pacote nosso avisam o servidor, sem mixin.

**T7, a vez que não dissolve.** Pior caso: ser lida como defeito (bicho travado).
- Ela faz o que um defeito não faz: a cabeça acompanha o jogador quando ele anda de lado, e ela dá um passo para trás antes de ele desviar.
- Linha própria no log, para saber se ele ficou olhando ou fugiu.

**A troca da morte (pergunta 1).** (Revista na seção 3A.) As duas sessões recomendam **não matar, nem do outro lado**: a tela de morte é a interface do jogo e quebra a imersão, e o sistema vira a corrida de cadáver comum. A mesma aposta, sem a tela: ser levado para o outro lado e acordar lá sem o inventário, que fica guardado deste lado (na Memoria, nunca no chão), com a saída de lá garantida e conhecida, e nunca na primeira ida.

## 3A. A dúvida do dono: e se ele souber que nunca morre?

No meio da conversa o dono interrompeu: "se ele nunca estragar ou matar, não corre o risco de em alguma cena de perseguição, quando o jogador entender que ele nunca vai morrer ou sofrer de fato com aquilo, ele não vai perder o medo?" E pediu pesquisa de verdade, de comunidade e de estudos sobre o medo.

### O que a pesquisa diz

- **Ameaça que nunca se cumpre é extinção.** No condicionamento de medo, omitir a ameaça ensina uma memória de segurança que compete com a de ameaça, presa ao sinal e ao contexto em que foi aprendida (a ameaça se generaliza; a segurança, não). A caçada que nunca custa nada vira "a caçada é segura". A dúvida do dono procede.
- **O que se cumpre às vezes resiste.** O efeito do reforço parcial (PREE): em humanos, revisões o dão como consistente no condicionamento de medo; num estudo em ratos a persistência é maior em taxas intermediárias (25% a 70%), num U invertido. Um estudo de 2025 em camundongos não achou o efeito: não é lei, mas a direção em humanos é clara.
- **Cumprir não é a tela de morte.** Jogadores e crítica: morrer em jogo de terror dá raiva e frustração quando o custo é repetir o trecho (GamesRadar; o SOMA "fez da morte uma frustração", Dread Central). Mas o que mais assusta no *Alien: Isolation* é o poder de "mandar de volta dez minutos" (PC Gamer): perda de progresso. No fio das discussões de comunidade, quando o jogador aprende que o monstro é inofensivo ou previsível, a tensão vai junto.
- **O medo cresce com o investimento.** O hardcore do Minecraft foi desenhado para o risco subir com o tempo jogado. No Minecraft comum, o medo nativo não é morrer: é morrer **com coisas**, longe de casa, de noite.
- **O medo fundamental é o do desconhecido** (Carleton, 2016), ligado à intolerância à incerteza. Saber que é seguro é a forma mais forte de certeza.
- **E o U invertido continua** (Andersen et al., 2020, *Psychological Science*): a diversão acompanha uma excitação na medida certa. Castigo pesado toda vez não é a resposta.

### O que as duas sessões propõem

1. **Não uma escada fixa, um teto que sobe.** Uma sequência fixa (primeira captura leve, segunda leva o item, terceira...) também é aprendida, e o topo vira platô. Em vez disso: o que é possível destranca com as capturas e nunca volta a fechar; cada captura sorteia um custo **de qualquer ponto abaixo do teto**, com gerador próprio, sem repetir o anterior. Às vezes custa pouco depois de ter custado muito. O jogador nunca sabe o tamanho da próxima, só que pode ser grande.
2. **O peso vem do que está em jogo naquele momento.** O custo depende do inventário, da distância da cama e do lugar. Pego em casa, de mãos vazias, custa pouco; pego na volta da mina, com diamante, de noite, custa muito (a mochila vai para um esconderijo, com as travas da T2). O jogador decide o próprio risco pelo que leva e por onde anda: medo com escolha, não loteria. É a regra que ele já conhece do jogo. **Teto:** no máximo metade do que ele carrega, e nunca a armadura que ele está usando (tirar a armadura de noite empurra para a morte pelo mundo, e a culpa vai para o Hóspede); a primeira captura é sempre leve.
3. **Fechar as três vias por onde ele aprende que não morre, sem matar:**
   - o piso de metade da vida (`Saltos.vidaDepoisDaCaptura`) é visível e sempre igual: que varie, com um piso escondido e seguro, nunca o mesmo;
   - nenhuma página, margem ou dica pode dizer ou insinuar que ele não mata. **Achado da revisão: o jogo já ensina a certeza hoje, por escrito.** A página 24 (`diario.sussurros.pagina.24`, pedida pelo `Ensino` depois da primeira captura) diz que "não doeu como eu esperava" e descreve o custo fixo (acordar longe, sem o que tinha na mão). Ela tem de ser reescrita para não dizer o custo nem que se sai inteiro (por exemplo: "Ele me alcançou. Não lembro do que veio depois. Acordei, e faltava coisa."). Como é texto da caçada, espera o marco: o dono jogar uma caçada;
   - o mundo continua perigoso durante a caçada. **Conferido no código (15/12):** nada na `Cacada`, no `ApoioCaca` ou no `Diretor` protege o jogador de monstro, queda ou lava enquanto ele foge; a única proteção é no lugar onde ele acorda depois da captura (luz, nenhum monstro a doze blocos), e essa fica, porque é depois e não durante. Fugindo de noite ele pode morrer de verdade, pelo jogo. Isso respeita a regra ao pé da letra e põe a morte de volta na mesa.
4. **Nem toda caçada cumpre.** Algumas são só ameaça (ele desiste), outras podem pegar, com taxa no meio (25% a 70%), e o jogador não sabe pelo começo qual é qual. Regra de forma: **a primeira caçada sempre pode pegar**, para a primeira impressão não ser de segurança.
5. **Por que não matar, mesmo assim** (a segunda sessão, com a primeira de acordo):
   - matar é a consequência mais conhecida do jogo; o Hóspede que mata vira mais um bicho, e perde o "o que ele quer, então?". Um ser que pode matar e escolhe levar é mais estranho;
   - a morte é uma válvula de alívio: a tela, a cama, acabou. Ser levado mantém a tensão (acordar num lugar que não conhece, sem as coisas, e ainda ter de voltar). Em terror, o pior não é acabar, é continuar;
   - a dúvida do dono não pede que ele mate; pede que o jogador **não saiba** que ele não mata. Os pontos 1 a 4 fazem isso.
6. **A chave.** Uma opção em `config/` (sem tela, sem dica no jogo) para o Hóspede poder fazer o pior. Não na tela de criar mundo: ler "o Hóspede pode matar: não" é exatamente a certeza a tirar. Se o dono aceitar a pergunta 4, as sessões escolhem o padrão e não contam qual é; se não aceitar, o padrão é não matar, com os pontos 1 a 4. Quando for feita, o padrão fica no código, nunca escrito em `config/sussurros-*.properties`: o arquivo só existe se alguém o criar para trocar o padrão (o dono mexe na pasta `run/` e abriria o arquivo para ver o valor).

**Um limite que o documento precisa dizer.** O dono já sabe a regra: foi ele que decidiu "morrer, por enquanto não" em 09/12. Para ele, a dúvida desta seção nunca vai existir por inteiro. Quem pode testá-la de verdade são as pessoas com quem ele joga, que não leem nada disto. A única saída para ele também jogar sem certeza é a que ele já usou em 09/12 ("pense o que seria melhor"): deixar a decisão com quem desenha, sem contar qual foi (pergunta 4 da seção 6).

Nada disto mexe na caçada antes de o dono jogar uma (`CLAUDE.md`: a alpha26 e a alpha27 são o marco). É desenho e pergunta.

## 4. A medida: o sinal morreu?

O alerta que falta ao analisador é **"sinal morto"**, por tipo de sinal. Medir a reação, não a marca K/J (que depende de ele apertar).

- **A medida:** depois de cada sinal, até 3 s, ele virou a câmera mais de 45 graus, parou ou mudou de rumo? (`Percepcao` já sabe para onde ele olha.)
- **O controle:** a mesma medida em momentos sorteados **sem** sinal nenhum. Sem isso, minerar e andar normal parecem reação. O sinal está vivo se a reação depois dele for bem maior que a do controle.
- **O alerta:** compara o primeiro terço da sessão com o último. Se a reação cair abaixo da metade, o sinal morreu para ele. E compara também entre sessões (pelo cabeçalho "mundo aberto em", que o analisador já separa): a habituação atravessa as sessões.
- **Habituação ou reconhecimento:** um jogador experiente aprende a separar os sons do mod dos do jogo. Habituação é não reagir; reconhecimento é reagir rápido e pequeno (olha e volta). O remédio é diferente: variar, ou esconder melhor.
- **Cuidados:**
  - o sorteio do controle usa gerador próprio ou um hash do tick e do UUID, nunca `level.getRandom()` (armadilha RNG do `CLAUDE.md`);
  - o jogador de mentira nunca vira a câmera, então o teste de servidor só prova que a linha sai e que o sorteio do mundo não muda, não que a medida funciona;
  - o alerta só sugere; nunca muda número sozinho.

## 5. A ordem acertada

**Antes da sessão do dono (não muda o jogo):**

0. A métrica `REACAO` com o controle e a seção no analisador. Entra como versão só de medida; o dono decide se troca agora ou depois (ele decidiu em 10/12 jogar as alpha32 a 39 antes de qualquer versão nova, e trocar no meio mistura versões no log).

**Depois de ler a sessão das alpha32 a 39:**

1. Provar o sculk (o Hóspede já emite `GameEvent.STEP` ao andar; a mesa, 8.1) e dar motivo próprio no log ao dano que não vem do jogador (hoje um Warden faz o Hóspede sumir com motivo `FERIDO`).
2. As exceções do relance (T7), as baratas primeiro: a cabeça que acompanha, a cinza que fica onde ele estava. A vez que não dissolve depois, com as travas.
3. O esconderijo (T2) em cima do `Levado`, **sem a captura**: lugar já pisado, um degrau por noite, a volta em N dias, o Olho apontando. Já autorizado ("perder a critério").
4. A consequência do ignorado (T3), em cima da 3, com a condição da primeira ligação.
5. As janelas (T6): primeiro os menus do servidor, depois o inventário.
6. A luneta, os sons do jogo, o coração e o atril (a mesa, 8.4, passos 2 a 5).
7. A escada por marco (T4), junto com as fases por marco (RR 2.1) e o plano da noite (AF 7.2). É também a hora de retomar a divisão do `Diretor`.
7a. Quando a caçada for mexida (depois do marco): o teto que sobe com o custo sorteado e pesado pelo que ele carrega (3A, 1 e 2), o piso de vida variável e seguro, a caçada que às vezes só ameaça (3A, 4), e a página 24 reescrita, juntos.
8. A ocupação (T5), só depois da 7 e da pergunta 2.
9. A posse (os passos da Conta com o atraso que encolhe e volta; a mesa, 8.4) e a revisão dos itens.

## 6. As perguntas ao dono (sem spoiler)

1. Ser levado para um lugar estranho e acordar lá sem as suas coisas, que ficam guardadas e se recuperam: pode?
2. A sua casa ficar estranha por algumas noites, sem nada ser quebrado, com prazo e jeito de resolver: pode?
3. Quando você for pego, o que você carrega poder ser levado para longe (mais quando você carrega muito, menos quando está de mãos vazias) em vez de cair do seu lado, e você ter de ir buscar: pode?
4. Quer que a gente decida, sem te contar, se ele pode ou não fazer o pior? Assim você também joga sem ter certeza.

A vez que ele não dissolve não precisa de pergunta: é uma exceção, como a saída `RECUA`, e não muda a regra pedida em 08/10.

## Fontes

> Os links abaixo vêm de resultados de busca de 15/12/2026; as frases citadas são dos trechos que a busca devolveu, não das páginas abertas. Vale abrir cada um antes de citar de novo.

- Alien: Isolation: [Game Developer, a IA](https://www.gamedeveloper.com/design/the-perfect-organism-the-ai-of-alien-isolation), [Game Developer, revisitando a IA](https://www.gamedeveloper.com/design/revisiting-the-ai-of-alien-isolation).
- Amnesia: The Bunker: [GamingBolt, entrevista com Fredrik Olsson](https://gamingbolt.com/amnesia-the-bunker-interview-semi-open-world-structure-stalker-and-more), [Bullet Points Monthly, a previsibilidade](https://bulletpointsmonthly.com/2023/06/21/amnesiac-remembers-amnesia-the-bunker), [Kotaku, Thomas Grip sobre o sandbox](https://kotaku.com/amnesia-the-bunker-horror-release-date-steam-open-world-1850354518).
- SOMA: [Game Developer, os monstros e o modo seguro](https://gamedeveloper.com/design/the-tricky-design-problem-of-i-soma-i-s-memorable-monsters).
- Cave Dweller: [CurseForge, perguntas frequentes](https://blog.curseforge.com/cave-dweller-minecraft-mod-frequently-asked-questions/), [Cave Dweller Reimagined](https://www.curseforge.com/minecraft/mc-mods/cave-dweller-reimagined/files/all).
- Extinção do medo e segurança aprendida: [PMC4469636](https://pmc.ncbi.nlm.nih.gov/articles/PMC4469636); reforço parcial e extinção: [biorxiv 725648](https://www.biorxiv.org/content/10.1101/725648v1.full), [Learning & Memory, 2025, camundongos](https://learnmem.cshlp.org/content/32/2/a054033.full).
- Carleton, medo do desconhecido: [PubMed 27067453](https://pubmed.ncbi.nlm.nih.gov/27067453/). Andersen et al. 2020: [Aarhus](https://pure.au.dk/portal/en/publications/playing-with-fear-a-field-study-in-recreational-horror/).
- Morte e frustração: [PC Gamer, "Why horror games need to quit killing us"](https://www.pcgamer.com/why-horror-games-need-to-quit-killing-us), [GamesRadar, "Why scary games are never scary"](https://gamesradar.com/why-scary-games-are-never-scary), [Dread Central, a morte em Amnesia](https://www.dreadcentral.com/editorials/457052/the-changing-face-of-death-in-the-amnesia-series). Hardcore: [PC Gamer](https://www.pcgamer.com/minecraft-hardcore-mode-teased-when-you-die-the-world-dies-with-you/).
- As demais (Aarhus, Grillon, The Exit 8, Creaking) estão nas fontes da RR, da OF e da mesa.
