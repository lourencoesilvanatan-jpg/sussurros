# A cama, os bichos, a trapaça e o outro lado (SPOILERS)

20/12/2026. As ideias que o dono deu depois da sessão de 19/12, conferidas contra o código e contra referências, com propostas. Não é plano fechado: a seção 8 diz o que precisa dele antes de qualquer código.

## 1. O pedido

Em resumo, nas palavras dele:

- **Dormir em outra cama, fora de casa**, ter consequência: "a criatura aparecer logo à frente da cama", porque "a casa do jogador não é segura, mas outros lugares são ainda piores".
- **Uma mecânica para quando o jogador usa cheat**, "e vai escalonando".
- **Bichos e criaturas estranhos**: "às vezes encarando o jogador ou tomando padrões completamente diferentes", pela noção de estranheza.
- **Uma mensagem como se fosse do próprio Minecraft** ao clicar na cama, com o mod avançado: "Você não pode dormir, você está sendo observado".
- **Muito mais coisa na dimensão.**
- O pedido de fundo: aumentar o terror **gradativamente**.

## 2. O que já existe (conferido no código em 20/12)

**A cama.** Qualquer cama em que ele clica vira "a casa" (`Diretor`, `UseBlockCallback` chama `registrarCasa`; `Memoria.CAMA_X/Y/Z`). Hoje, dormir fora só muda a casa de lugar: a porta do `Ocupado`, o `AlguemEsteveAqui`, o `OQueFica`, o `Conferir` e a cópia do `Avesso` passam a usar a cama nova. **Não existe "cama de fora".** Para a ideia do dono é preciso separar as duas coisas (4.1).

Ao deitar, rodam `Diretor.aoDormir`, `Conferir.aoDeitar` (deitar sem ir ver marca a noite, margem da página 2) e `Avesso.aoDeitar` (a primeira ida é garantida na terceira noite da fase 3).

**O que a Fabric oferece** (conferido no jar `fabric-entity-events-v1` 5.0.5 e no jogo 26.2):

| Evento | O que permite |
|---|---|
| `EntitySleepEvents.ALLOW_SLEEPING` | recusar o sono devolvendo um `Player.BedSleepingProblem`. Na 26.2 é um `record` com um `Component`: **dá para criar a recusa com texto próprio**, que aparece no mesmo lugar e no mesmo formato da recusa do jogo ("há monstros por perto") |
| `ALLOW_RESETTING_TIME` | deixar dormir sem a noite passar |
| `MODIFY_WAKE_UP_POSITION` | escolher onde ele acorda |
| `ALLOW_SETTING_SPAWN` | não marcar o renascimento numa cama |
| `ALLOW_NEARBY_MONSTERS` | ignorar ou forçar a regra dos monstros por perto |

**Os bichos.** Já há quatro presságios e um evento: `ANIMAIS_VAZIO` (olham para um ponto vazio), `ANIMAIS_JOGADOR` (olham para ele), `ANIMAIS_MOVIMENTO`, `TODOS_OLHANDO`, `HA_ALGO_NO_CURRAL`, e o evento `ANIMAIS` (`Atmosfera`, lista `OLHARES`: para a navegação e vira a cabeça). Tudo é instante: nada se acumula, nada tem padrão, e o bicho nunca diz nada de verdade. A ideia "os bichos da base virados para o lado de onde ele costuma vir" está proposta desde 08/10 (`2026-10-08-itens-e-sentidos.md`, linha 416) e nunca foi feita.

**A trapaça.** O mod não lembra de nada. O que há: o encalço e o Avesso não acontecem com ele em criativo ou espectador, e a caçada continua caçando e capturando em criativo (`2026-10-10-a-cacada.md`). O `/sussurros` precisa de cheats ligados, e o dono usa comandos: o `run/command_history.txt` tem `/gamemode creative`.

**O outro lado.** Feito: a cópia apagada da casa, que perde blocos a cada visita; ele lá da segunda visita, vindo da terceira; a virada (alpha35); o que ele leva (alpha36); o que fica (alpha37). **Não feito**, do `2026-12-09-o-outro-lado-a-serio.md`: a casa que cresce (3.3), as portas que trancam, a placa e a cama desfeita (3.4), as regras de lá (3.5), a sirene (3.2) e a caçada lá dentro. Do `2026-12-15-sessao-e-ideias.md` (3.5): o espelho e a criatura ativa lá. O dono esteve lá pela primeira vez em 19/12 (40 s, `SONO_GARANTIDO`, saiu por `LONGE`).

## 3. O que a pesquisa diz

- **O lugar seguro existe para ser invadido, mas devagar.** O quarto de *Silent Hill 4* é o lugar de salvar e o centro do jogo, e deixa de ser seguro ao longo dele. Uma palestra da GDC de 2021 resume: ache os lugares que o jogador considera seguros e invada-os. Os diretores de *Resident Evil 2* (2019) dizem o outro lado: tensão sem respiro cansa. **Para o Sussurros:** a casa já é "quase segura" (o mod recua em casa). A ideia do dono acerta a direção: a casa perde a segurança aos poucos, e fora dela é pior. As duas coisas cabem juntas. (PC Gamer, Game Developer, Superjump.)
- **A mentira da interface funciona quando não estraga o progresso.** *Eternal Darkness* finge desligar o som da TV e apagar o save, e devolve tudo intacto; *Pony Island*, *Inscryption* e *IMSCARED* fingem erros do sistema. A crítica que aparece em todos: a mentira gasta a confiança do jogador, não a vida do personagem. **Para o Sussurros:** a recusa da cama no formato do jogo é exatamente isso, e o limite é o mesmo: nunca parecer defeito a ponto de ele reinstalar o mod, nunca prender ele num lugar, e sempre apontar para algo que existe.
- **O jogo que lembra.** *Undertale* trata salvar e recarregar como parte da história: quem recarrega para desfazer uma escolha ouve, depois, que alguém sabe. O efeito vem de ser uma frase só, na hora certa, e de não punir. **Para o Sussurros:** a trapaça como coisa que ele **nota** e devolve, não como castigo.
- **Bichos que encaram.** Vários mods de terror já fazem isso: *TheWatcher* troca a cabeça dos bichos pacíficos inteira; *More Paranoia* põe bichos e até peixes olhando tempo demais; *Something Isn't Right* junta os bichos de noite do lado de fora da janela. É a ideia mais copiada do gênero. **Para o Sussurros:** não basta olhar (já existe). O que nenhum desses faz e cabe aqui: o bicho que **diz uma coisa verdadeira** (um sinal que se aprende, como na caçada) e o padrão que **cresce com os dias**.
- **A figura ao pé da cama.** É do folclore da paralisia do sono: na maior parte dos relatos a figura só olha. Os jogos sobre isso (*Silent Still*, *While Sleeping*, *The Hat Man*) funcionam pela contenção e pela figura no canto do olho, não pelo salto. **Para o Sussurros:** a ideia do dono ("aparecer logo à frente da cama") já tem a forma certa: acordar, e ele estar lá parado, por um instante.
- **A casa que muda.** No *P.T.*, passar pela porta do fim do corredor é voltar ao começo, e cada volta muda um pouco; até o corredor igual preocupa. Em *Layers of Fear*, a porta que dava num quarto dá num corredor, numa escada ou numa parede. **Para o Sussurros:** é o 3.3 do outro lado, que nunca foi feito, e o espelho.
- **Noites seguras ficam chatas.** Uma crítica de *Darkwood* diz que, quando o jogador está seguro, as noites ficam sem graça. Bate com os J que o dono apertou em casa (15/12 e 19/12).

## 4. Propostas

Cada uma diz o que ele vive, as regras e onde mexe. As três regras de sempre valem para todas: nunca alto, nunca matar, nunca estragar o que ele construiu.

### 4.1 A casa de verdade e a cama de fora (a base de tudo)

**O dado.** A casa passa a ser a cama em que ele **dormiu mais noites** (conta nova na Memoria: noites por cama, as três últimas camas). Clicar numa cama não muda mais a casa na hora; muda quando a cama nova passa a de antes em noites, ou quando a de antes deixa de existir. "Cama de fora" é qualquer cama a mais de 64 blocos da casa.

**Por que primeiro.** Sem isso, a ideia do dono é impossível (a cama de fora vira a casa no clique), e de quebra resolve um problema que ninguém viu: dormir uma noite na caverna hoje leva a porta, o cômodo, o que fica e a cópia do outro lado para a caverna.

**Risco.** Tudo o que lê `CAMA_X` muda de comportamento numa base nova. Precisa de teste: duas camas, dormir três noites numa, uma na outra, conferir para onde vão a porta e a cópia.

### 4.2 Dormir fora é pior

Uma escada, pela fase e pelo número de noites dormidas fora (nunca na primeira noite fora de cada lugar):

1. **Acorda fora do lugar** (fase 2+): ele acorda de pé, a um ou dois blocos da cama, virado para o escuro (`MODIFY_WAKE_UP_POSITION`). Só se o lugar for seguro (chão, sem líquido, sem queda). Nada mais.
2. **Ao pé da cama** (fase 3+, a ideia do dono): ao acordar, a criatura está de pé, a dois ou três blocos, de frente para a cama. Some no primeiro instante em que ele a olha de verdade, ou em dois segundos. É um relance, com as regras do relance (dissolve visto). Pode ser feita no servidor (ela não precisa acompanhar um giro de câmera; o relance colado precisa do cliente, este não).
3. **A noite que não passa** (fase 4, rara): ele dorme e acorda ainda de noite (`ALLOW_RESETTING_TIME`), e ouve passos de alguém que saiu dali. Só com ele sozinho no mundo (com mais gente, a noite é de todos). **Conferir antes:** se o jogo zera a contagem de noites sem dormir (a dos fantasmas) mesmo sem a noite passar; se não zerar, isto traz fantasmas, e não pode.
4. **O outro lado de um lugar que não é a casa**: as visitas que começam numa cama de fora copiam aquele lugar, não a casa. A mina, a tenda, a cabana: o "outro lugar seu" do 3.3, por outra porta.

**Em casa,** a escada é mais curta e mais lenta: só o 1 e o 2, e o 2 só depois de várias noites com ele marcado (o `Conferir` já marca a noite). Assim "a casa não é segura" e "fora é pior" ficam verdadeiros os dois.

**Uma margem do diário** (regra verdadeira): "durma onde dormiu ontem".

### 4.3 A cama que recusa

A ideia do dono, quase como ele disse. Ao clicar na cama, em vez de dormir, a linha do jogo aparece: **"Você não pode dormir agora: está sendo observado."** No mesmo lugar e formato da recusa do jogo.

**Quando é verdade** (a regra principal): a criatura existe por perto agora (uma aparição ativa, uma cena com presença, o ocupado na porta), ou ele a viu de verdade nos últimos dois minutos. Então a recusa **informa**, como a dos monstros. Ele aprende: se a cama recusou, há alguém.

**Quando mente** (rara, da fase 4, uma noite em dez, no máximo uma por noite): ninguém por perto. Só depois de ele ter visto a recusa verdadeira pelo menos uma vez; a mentira só funciona contra uma regra aprendida.

**Sempre deixa dormir na segunda vez**, ou depois que ele olha em volta (virar o rosto 180° ou andar até a porta). Recusar de verdade e sem saída é prender um verbo dele, e três noites sem dormir trazem os fantasmas do jogo.

**Variações** (no `lang/en_us.json`, em português): "você está sendo observado"; "alguém já está deitado aqui" (só na cama de fora); "não agora".

**Atenção.** É resposta a uma ação dele (o clique), então não passa pelo saldo. Mas registra a família `CABECA`, para as contas de mistura.

### 4.4 Os bichos que ficam estranhos, aos poucos

Em vez de mais um tipo de olhar, três coisas que nenhum dos mods vistos faz:

1. **O bicho que avisa de verdade** (fase 2+). O gato ou o lobo dele (domado) eriça e encara um ponto **antes** de uma presença real nascer ali (quando o Diretor já escolheu o lugar, segundos antes). Nunca antes de nada. É um sinal que se aprende, como o aviso da caçada: verdadeiro e honesto. Os bichos de criação (vaca, ovelha) não avisam: só os dele.
2. **O padrão que cresce com os dias** (o "padrões completamente diferentes" do dono). Os bichos do cercado dele, de uma noite para outra:
   - fase 2: amanhecem todos de um lado do cercado, virados para o mesmo ponto (o lugar de onde a criatura costuma vir, o `Rastro` dela);
   - fase 3: em fila, ou em roda, parados, e só voltam a andar quando ele chega a oito blocos;
   - fase 4: um bicho fora do lugar, sem ter fugido: dentro da casa dele, parado no meio do cômodo, virado para a cama (só se houver como ter entrado, porta ou vão; e nunca dentro de um bloco).
   Nunca tira o bicho do cercado de vez, nunca fere, nunca põe onde ele não tem como sair.
3. **O bicho que segue a regra dele** (fase 3+, raro): um bicho comum segue o jogador de longe, a uns vinte blocos, e para quando é olhado. Passa a regra da criatura para uma coisa que não é ela. Some numa curva.

**Riscos.** Bichos são entidades de verdade: num mundo com outros jogadores, todos veem. Com o padrão do cercado tudo bem (todos veem que está estranho). O bicho que segue é só para jogador sozinho. Mexer em bicho conta como saída do ambiente (`gastarAmbiente`) e registra a família `OBJETO` (é uma coisa no mundo que se toca).

### 4.5 A trapaça que ele nota, e que escala

**O que conta:** mudar para criativo ou espectador; pular a hora (`/time`: o relógio do mundo salta mais de mil ticks num segundo sem ninguém dormindo); teletransporte (mais de cem blocos num tick, que não foi portal, pérola, Avesso nem captura). **Não conta nunca:** o `/sussurros` (é o teste dele), a primeira vez que o mundo é aberto em criativo, um mundo que está sempre em criativo. Não há como saber de dentro do servidor que comando ele digitou sem um mixin; medir pelos efeitos basta e não cria um segundo mixin.

**A escada** (uma marca na Memoria, `trapaca`, que sobe e não desce):

1. **Ele nota.** Nada acontece. Linha `TRAPACA` no log.
2. **Ele estava lá.** Na volta para o sobrevivência, ou na chegada do teletransporte, a próxima aparição comum nasce no lugar onde ele trapaceou (onde mudou de modo, de onde saiu).
3. **A noite pulada volta.** Depois de um `/time` que pulou a noite, a noite seguinte começa com a sequência de ameaça liberada (sem esperar o descanso). Não é castigo: é a noite que ele não viveu.
4. **Em criativo ele fica.** Com ele em criativo ou espectador, voando, a criatura aparece parada, longe, e não some quando é olhada: só olha. A cada troca de modo, mais perto. Não caça (hoje caça: trocar isso também).
5. **Uma frase.** Uma vez só, na volta ao sobrevivência depois do degrau 4: na barra de ação, sem nome, "você voltou". É a frase do *Undertale*, dita uma vez.

**Riscos.** O dono testa com comandos. Se ele usar `/gamemode` para testar, o mod se volta contra ele por uma coisa que ele fez para ajudar. Por isso a seção 8 pergunta antes, e por isso a escada começa por "nada acontece".

### 4.6 Mensagens no formato do jogo, além da cama

Duas, raras, as duas verdadeiras ou ligadas a algo verdadeiro:

- **"Ponto de renascimento definido"** ao deitar numa cama de fora, quando ele **não** marcou ali (`ALLOW_SETTING_SPAWN` recusa, e a mensagem do jogo aparece assim mesmo). Ele não sabe onde vai renascer. Conferir que o renascimento de verdade não muda: a mentira é só a frase.
- **A conquista que não existe** (cliente, a notificação do canto): só uma vez no mundo, na primeira vez que ele vê a criatura de perto com luz, com um título curto. Precisa do teste de fotos.

Não mais que isso: a mentira gasta a confiança, e o mod já mente com o som.

### 4.7 O outro lado, mais

Agora que ele foi uma vez, o trilho do `o-outro-lado-a-serio.md` pode andar. Em ordem:

1. **O espelho** (do 15/12): a cópia da casa com esquerda e direita trocadas. É a mesma cópia de hoje, com uma transformação por bloco (escada, porta e cama têm direção: virar o estado junto). Ele entra e a casa é a dele, e a porta está do lado errado. É o mais barato e o mais "familiar e errado".
2. **A casa que cresce** (3.3): a porta que dava para fora dá num corredor; da terceira visita, o corredor leva a um pedaço de outro lugar dele (a mina, o cercado, o lugar onde ele morreu), copiado e costurado. É o *P.T.* e o *Layers of Fear*, feito dos lugares do próprio jogador.
3. **Os bichos de lá:** cópias paradas dos bichos dele, sem cabeça mexendo, todos virados para onde ele está, em qualquer lugar da casa. Não andam. Não fazem som. Somem quando ele sai do cômodo. (Hoje o outro lado não tem bicho nenhum; a cópia não copia entidade.)
4. **A criatura ativa lá** (do 15/12): do lado de lá, ela não segue as regras de cá. Anda à vista, abre as portas da cópia, mexe no que está na mesa. Lá é o lugar da "criatura mais ativa" sem estragar o relance daqui.
5. **O macabro, com cuidado** (o dono pediu "até macabras"): a mesa posta para dois; a cama de lá desfeita, e na quinta visita com alguém deitado de costas; a placa da casa de lá com a última coisa que ele escreveu no chat; o lugar onde ele morreu, copiado, com uma marca no chão.
6. **As regras de lá** (3.5): "ele não entra num cômodo enquanto você segura a porta"; e a página "do outro lado, não durma".
7. **A caçada lá dentro**, por último.

## 5. Como escala (o "gradativamente" do dono)

| Fase | Em casa | Fora de casa | Bichos | A cama | Trapaça |
|---|---|---|---|---|---|
| 1 | nada novo | nada novo | o que já existe (olhar) | nada | anota |
| 2 | o padrão do cercado começa | acorda fora do lugar | o bicho dele avisa | recusa só verdadeira | aparece onde trapaceou |
| 3 | o mesmo, mais forte | a figura ao pé da cama | a fila, a roda; o bicho que segue | recusa verdadeira, com variações | a noite pulada volta |
| 4 | a figura ao pé da cama, depois de noites marcadas | a noite que não passa; o outro lado de outro lugar | o bicho dentro de casa | a recusa que mente, rara | em criativo ele fica; "você voltou" |

## 6. Regras para quem for fazer

- Tudo o que fala com ele por conta própria passa por `Atencao` (o saldo do ambiente para os bichos e a cama de fora; o do Diretor para a figura ao pé da cama) e registra a família.
- Nada usa o sorteio do mundo. Decisões por hash do UUID e do dia, como o `Relance` e o `Ocupado`.
- Nada por comando conta para a memória, a escada da cama de fora ou a trapaça.
- Toda mensagem nova no `lang/en_us.json`, em português.
- Margem nova do diário: a regra tem de ser verdadeira, se protege na caçada ou ensina um item.
- Bicho mexido é entidade de verdade: nunca ferir, nunca soltar, nunca prender.

## 7. Ordem sugerida

1. **A casa de verdade (4.1)** e **a cama que recusa (4.3)**, juntas: a primeira é a base, a segunda é a ideia mais clara do dono e é barata (um evento da Fabric, uma linha de texto, a condição "há alguém").
2. **Dormir fora é pior (4.2)**, degraus 1, 2 e 4. O 3 só depois de conferir os fantasmas.
3. **Os bichos (4.4)**: o que avisa, depois o padrão do cercado.
4. **O outro lado (4.7)**: o espelho, depois a casa que cresce, uma etapa por versão.
5. **A trapaça (4.5)**, só depois da resposta do dono (seção 8).
6. **As mensagens (4.6)**, por último, e só se a cama que recusa funcionar.

## 8. O que precisa do dono

1. **Trapaça.** Quando você usa `/gamemode` ou `/time` para testar alguma coisa, isso deveria contar? Proposta: conta, mas a escada começa por "nada acontece", e um arquivo de configuração desliga.
2. **A cama que recusa.** Ela pode impedir de dormir de verdade (sempre deixando na segunda tentativa), ou deve só mostrar a frase e deixar dormir?
3. **Os bichos do seu cercado.** O mod pode mudar eles de lugar **dentro** do cercado (nunca soltar, nunca ferir), e, raramente, pôr um dentro de casa?
4. **A casa.** Hoje qualquer cama em que você clica vira a casa. Pode passar a ser a cama em que você dorme mais?

## Fontes

- PC Gamer, "The art of crafting the perfect videogame safe room": https://www.pcgamer.com/the-art-of-crafting-the-perfect-videogame-safe-room
- Superjump, "Fear and Hunger and safe rooms": https://www.superjumpmagazine.com/fear-and-hunger-and-safe-rooms/
- Game Developer, "The key to designing an effectively tense survival horror experience": https://gamedeveloper.com/design/the-key-to-designing-an-effectively-tense-survival-horror-experience
- Fiction Horizon, "Games that broke the fourth wall and terrified players": https://fictionhorizon.com/games-that-broke-the-fourth-wall-and-terrified-players/
- WhatCulture, "8 games that scare you with lies": https://whatculture.com/gaming/8-games-that-scare-you-with-lies?page=8
- IMSCARED (Wikipedia): https://wikipedia.com/wiki/IMSCARED
- RIT Reporter, "Undertale and permanent consequences in video games": https://reporter.rit.edu/5437/culture/undertale-and-permanent-consequences-in-video-games
- AV Club, "Undertale dares players to make a mistake they can never take back": https://avclub.com/undertale-dares-players-to-make-a-mistake-they-can-neve-1798287299
- TheWatcher (CurseForge): https://www.curseforge.com/minecraft/mc-mods/thewatcher
- More Paranoia (CurseForge): https://www.curseforge.com/minecraft/mc-mods/more-paranoia
- Something Isn't Right (CurseForge): https://www.curseforge.com/minecraft/mc-mods/something-isnt-right
- TV Tropes, "Sleep Paralysis Demon": https://tvtropes.org/pmwiki/pmwiki.php/Main/SleepParalysisDemon
- Gfinity, sobre *Silent Still*: https://www.gfinityesports.com/article/trying-this-sleep-paralysis-horror-game-to-see-if-it-feels-just-like-i-remember
- Game Developer, análise do *P.T.*: https://gamedeveloper.com/design/p-t-silent-hills-teaser-game-analysis
- Kill Screen, "The corridor and the corner": https://killscreen.com/pt-turns-corner-horror
- Game Developer, "Terrifying players with unstable level design in Layers of Fear": https://gamedeveloper.com/audio/terrifying-players-with-unstable-level-design-in-i-layers-of-fear-i-
- Destructoid, análise de *Darkwood*: https://www.destructoid.com/reviews/review-darkwood/

Lidas só pelo resumo da busca, sem abrir a página inteira: todas as acima. Os números e citações vêm desses resumos.
