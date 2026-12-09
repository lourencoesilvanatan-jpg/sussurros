# O outro lado, a sério (SPOILERS)

> **Spoiler de tudo.** Detalha o Avesso, o Véu e propostas para eles e para o resto do mod. O dono pediu, em 08/10/2026, para não saber o que o mod faz; em 09/12 pediu "spoiler leve" para entender o contexto. Este arquivo não é leve.

Escrita em 09/12/2026, sobre a `main` em `96ebd01` (0.9.0-alpha32), depois da `pesquisa/2026-12-09-revisao-da-raiz.md`.

**O que o dono disse (09/12), resumido:**

- gosta muito da "vibe Silent Hill" e acha a dimensão interessante, mas não sabe se tem muita coisa nela;
- pediu ideias para levar o terror mais a sério, e pediu também para mudar o que já existe: objetos, construções, mecânicas, eventos, sistemas e a criatura;
- concorda com "perder pouco e recuperar fácil";
- quer que o jogador tenha medo do que pode acontecer, "sem necessariamente matar todas as vezes";
- ideia dele: dentro de uma construção ou da própria casa, o jogador vira e está tudo diferente, **com interações**, a estrutura mudando e crescendo; depois tudo volta, ou ele sai e está tudo normal. Algumas mudanças voltam e outras ficam.

**O que foi lido:** as seções do Véu, da Soleira, do Boneco, do Avesso (alpha5, alpha6, alpha21) no `DESIGN-SPOILERS.md`; `Avesso.java` (como ele leva e traz o jogador); a `LevelLoadingScreen` do jogo 26.2; o `fabric-screen-api` da versão que o mod usa. **Pesquisa nova:** Silent Hill (o Outro Mundo e a sirene, Silent Hill f), Layers of Fear, Anatomy, The Medium, e o que a Frictional fez com a morte em Amnesia.

**O que não foi feito:** nada foi programado nem testado. A parte técnica (seção 4) foi conferida só lendo código.

---

## 1. Resposta curta

1. **O dono tem razão sobre a dimensão: hoje ela tem pouco.** A primeira visita é só o lugar, de 45 a 75 segundos. Da segunda em diante ele está parado lá; da terceira em diante ele vem andando. Não dá para fazer nada lá dentro além de andar e abrir porta. Num Silent Hill, o Outro Mundo é onde o jogo acontece; aqui ele é uma sala de espera.
2. **A ideia dele da casa que muda é a melhor proposta para o outro lado,** e tem parentes fortes: a transição do Silent Hill, as salas que mudam pelas costas em Layers of Fear, a casa que piora a cada reinício em Anatomy. **E dá para fazer** com o que o mod já tem: o Avesso já copia a casa nas mesmas coordenadas, e a troca pode acontecer numa piscada (seção 4).
3. **"Algumas mudanças voltam, outras ficam" funciona** se o que fica for sempre **acréscimo** (algo que aparece num lugar vazio), nunca troca do que ele construiu. É a regra que o `AlguemEsteveAqui` já segue.
4. **"Perder pouco e recuperar" encaixa no outro lado:** o que ele leva fica lá, e quem quer de volta tem de ir buscar. Isso dá ao Avesso o motivo de existir que falta hoje.
5. **Sobre matar:** a Frictional tirou a morte de verdade de Amnesia porque repetir o mesmo trecho reduzia muito o medo; no lugar, o jogador "acorda" um pouco antes e algo mudou em volta. A captura do Sussurros já é isso. A proposta é continuar sem matar e fazer o "acordar" doer mais, mantendo a opção de matar como escolha do dono (seção 6).

---

## 2. O que o Avesso e o Véu são hoje

| | Véu | Avesso |
|---|---|---|
| Onde | no mundo normal, no lugar | uma dimensão, com a casa copiada nas mesmas coordenadas |
| Quanto dura | 30 a 60 s | 45 a 150 s |
| Como entra | sorteado (de 30 a 50 min entre um e outro), ou atravessando a Soleira três vezes | dormindo (garantido na terceira noite da fase 3) ou em 35% das capturas |
| O que muda | a cor, a neblina, o som; somem as entidades; luzes apagadas, uma porta aberta, um vidro faltando (miragem) | tudo apagado, baús vazios, portas abertas; da segunda visita em diante faltam blocos de parede; da terceira, uma fatia da casa se repete |
| A criatura | metade das vezes, parada de lado; some se vista | visita 1: não está; 2: parada, olhando; 3+: vem andando devagar; encostar é acordar |
| O que se faz | nada; a vela rasga o Véu | andar e abrir porta; não quebra, não põe, não abre baú |
| O que fica depois | nada | uma ou duas luzes da casa apagadas por uns minutos |

**Leitura:** os dois têm a imagem certa (a sua casa, errada) e quase nada para **fazer** nem para **achar**. O Silent Hill não assusta só pela ferrugem: o Outro Mundo é onde estão as portas trancadas, os itens que você precisa, os monstros mais fortes e as regras que mudaram. A ferrugem só avisa que as regras mudaram.

E há uma pergunta que o dono já fez em 11/10 ("a dimensão é isso?", sobre o Véu) e continua sem resposta clara: o jogador não sabe a diferença entre os dois. A proposta abaixo dá a cada um um papel diferente.

---

## 3. A proposta: o outro lado com motivo, regras e interação

### 3.1 Três jeitos de atravessar

| Jeito | O que é | Para quê |
|---|---|---|
| **A virada** (nova, a ideia do dono) | dentro de uma construção do jogador, ele vira o rosto e já está do outro lado, sem tela de carregamento, no mesmo lugar e de frente para o mesmo lado | o susto: o lugar seguro deixa de ser seguro |
| **O sono** (já existe) | deitar e acordar lá | a visita longa, de noite |
| **A captura** (já existe) | ser pego e acordar lá | a consequência |

O **Véu** deixa de ser "um Avesso pequeno" e vira **o aviso de que a virada vem**: o mundo desbota, os bichos somem, e, se o jogador estiver dentro de casa quando o Véu fecha, ele está do outro lado. Fora de casa, o Véu passa sem nada, como hoje. Isto responde ao "a dimensão é isso?": o Véu é a porta, não a sala.

### 3.2 A sirene: um aviso que se aprende

No primeiro Silent Hill, a primeira transição vem com a sirene de ataque aéreo e uma batida industrial que cresce. Depois de uma vez, o jogador sabe: ouviu a sirene, o mundo vai virar. É a regra de lenda da revisão da raiz (seção 2.6): o jogador sabe o que vai acontecer e não sabe quando.

Proposta: **um som só, sempre o mesmo, antes de toda virada** (o Véu começando). Não uma sirene (não é o mundo do Minecraft), mas algo que o jogador aprende em uma vez: a cantiga dele tocada lenta, ou um sino longe que conta até três. O ideal é que seja a **cantiga que ele já aprendeu do jogador** (`Cantiga`): o aviso é a sua própria música, devolvida. Regra de ouro: nunca alto.

### 3.3 A casa do outro lado cresce

É o centro da ideia do dono. Hoje a cópia só **perde** coisas (blocos de parede) e ganha uma fatia repetida. A proposta é que ela **cresça**, como uma casa que sabe que você está lá dentro:

| Visita | Como a casa está |
|---|---|
| 1 | igual à sua, apagada. Uma coisa sua que tinha sumido está lá (3.4). Nada mais |
| 2 | um corredor a mais: a porta que dava para fora dá para um corredor que não existe, com uma porta no fim |
| 3 | a medida errada (já existe), e um cômodo novo atrás do corredor: **a cópia de outro lugar seu** (a entrada da sua mina, o seu cercado, o lugar onde você morreu pela última vez) costurada na casa |
| 4 | uma escada para baixo onde é chão; embaixo, a sua casa de novo, menor e mais escura |
| 5+ | ele caça lá dentro (planejado na alpha5, nunca feito), com as regras de lá |

Os "outros lugares" já existem como dado: `Lugares` sabe onde o jogador mora, minera e passa; `Rastro`, por onde ele anda; a captura, onde ele foi pego. O Avesso já sabe copiar uma caixa de blocos de um lugar para outro (`Avesso.copiar`). Costurar é copiar uma caixa de outro ponto do mundo normal para dentro da cópia da casa, atrás de uma porta.

Isso é o Silent Hill f (o santuário que muda) com a crítica dele já respondida: vários críticos acharam o santuário escuro, vazio e repetitivo. Aqui ele não se repete porque é feito dos lugares do próprio jogador, e cada mundo tem os seus.

### 3.4 Interação: o que se faz lá dentro

Hoje não se quebra, não se põe e não se abre baú lá dentro, para a cópia não virar fábrica de itens. Continua assim. O que entra:

- **Achar o que ele levou.** É a ligação com "perder pouco e recuperar" (revisão da raiz, 2.7). O item que sumiu do baú do jogador (ou o que ficou caído numa captura) está lá, deitado como exibição num lugar da casa errada. Chegar perto e clicar devolve **ao inventário, no mundo normal**, quando ele voltar. É o único jeito de recuperar. Isso dá à visita um objetivo que o jogador escolhe correr atrás.
- **Portas que trancam e destrancam.** A porta do corredor está fechada; abre só depois que ele acha o que veio buscar, ou depois que ele **não olha** para ela por uns segundos (a regra da caçada, ao contrário).
- **Escrever na parede.** A placa da casa dele, do outro lado, tem escrito a última coisa que ele digitou no chat. Ele pode escrever de volta. O que ele escreve aparece, no mundo normal, numa placa que surge num lugar vazio perto da casa (acréscimo, 3.6).
- **A cama de lá.** Deitar na cópia da cama é sair, como hoje. Da quarta visita em diante, a cama de lá **está desfeita**, como se alguém tivesse dormido. Na quinta, há alguém deitado de costas (o sósia, revisão da raiz, 4.2).

### 3.5 As regras de lá

Hoje as regras do outro lado são: olhar não faz ele sumir, a vela não o afasta, encostar é acordar. Faltam duas coisas para virar lenda:

- **Uma regra que o jogador pode usar:** do outro lado, **ele não entra num cômodo com a porta fechada enquanto você segura a porta** (o jogador olhando para a porta, de dentro). É o armário de Alien: Isolation dito numa frase. Funciona até ele aprender (o truque que se repete, como nos saltos da caçada).
- **Uma regra que o jogador não sabe se cumpriu:** uma página do diário diz "do outro lado, não durma". Ninguém sabe o que acontece. (Na quinta visita a cama já tem alguém.)

### 3.6 O que volta e o que fica

A ideia do dono: algumas mudanças voltam, outras ficam. A regra proposta:

> **Do outro lado, tudo muda. Deste lado, só fica o que foi acrescentado num lugar vazio, e nada que tenha trocado, tapado ou quebrado o que ele construiu.**

Coisas que podem ficar, depois de uma visita (uma por visita, no máximo):

- uma placa num lugar vazio perto da casa, com o que ele escreveu lá (3.4);
- uma vela apagada no peitoril de uma janela;
- uma porta a mais: uma moldura de porta encostada numa parede de fora da casa, sem dar para lugar nenhum (é a Soleira, que já existe, nascendo grudada na casa);
- um quadro, na parede de dentro, de um lugar que ele não reconhece (é a pintura do jogo; o lugar é o corredor do outro lado).

Tudo é bloco ou entidade comum do jogo, que ele pode tirar com a mão. Isto amplia o `AlguemEsteveAqui` (hoje: a 32 blocos ou mais da cama, ou ao acordar) para **dentro** da casa, e precisa da autorização do dono (seção 7).

Anatomy é a referência: o jogo é sobre uma casa vazia, e a cada vez que ele é aberto de novo a casa está mais degradada. A repetição é o que os críticos mais lembram dele. A casa do Sussurros pode carregar a mesma coisa, mais devagar.

---

## 4. Dá para fazer? (conferido lendo o código)

**A troca sem tela de carregamento.** Hoje o Avesso leva o jogador com `teleportTo` para a outra dimensão, na mesma posição e com o mesmo rosto (`Avesso.java:335`). No jogo 26.2, trocar de dimensão abre a `LevelLoadingScreen`, que fecha sozinha quando o lugar está pronto (`isLevelReady`). Ela aparece por pouco tempo se os blocos já estão carregados, mas aparece. Hoje isso não importa, porque a entrada é dormindo, com a tela apagada.

Para a virada, a tela tem de continuar preta. **Não precisa de mixin novo:** a `fabric-screen-api-v1` 5.1.0 (a da `fabric_api_version=0.155.2+26.2` do mod) tem `ScreenEvents.afterExtract(screen)`, que deixa desenhar por cima de qualquer tela. O cliente, ao receber "olhos fechados", desenha preto por cima da tela de carregamento enquanto ela durar. O resto é a piscada que o mod já tem (`Rede.efeito(p, PISCAR, ...)`, a regra "De olhos fechados" do `CLAUDE.md`).

**A casa pronta antes.** A cópia hoje é feita na chegada. Para a virada ser instantânea, a cópia é feita **antes**, enquanto o Véu dura (de 30 a 60 s), com o pedaço do Avesso mantido carregado. Quando o Véu fecha, a casa de lá já existe.

**Voltar.** Sair pela porta da frente da cópia (passar pelo vão) é outra piscada, e ele está no mundo normal, no mesmo ponto, do lado de fora da casa de verdade. É o "ele sai e está tudo normal" do dono.

**O que precisa ser provado no teste de cliente** (o servidor de teste não carrega a dimensão): que a tela de carregamento não aparece nem por um quadro; que a cor e a neblina não piscam no meio da troca; quanto tempo a troca leva com a casa já copiada. É o job `fotos`.

**Com amigos.** Quem está do lado vê o jogador sumir no meio da casa e voltar uns minutos depois. Isso é bom (o amigo vê o que o jogador não vê), mas precisa de uma regra: a virada só acontece com o jogador sozinho no cômodo, ou leva todos os que estão no cômodo juntos. Proposta: leva todos (é mais forte e evita o amigo andando dentro de uma casa vazia enquanto o outro está do outro lado).

---

## 5. Outras ideias para levar o terror a sério, por área

Escolhidas pelo critério da revisão da raiz: cada uma serve a pelo menos dois pilares.

### A criatura

- **Ela mora do outro lado.** No Avesso há marcas dela: a cama desfeita, a cadeira virada para a janela, pegadas de cinza no chão da cópia. Deste lado ela visita; lá ela vive. É a casa dele (revisão da raiz, 6.2) e a sua, a mesma.
- **A cabeça que acompanha** (`FICA`), a prioridade da escada (revisão da raiz, 4.2). Do outro lado ela pode olhar sem sumir; deste lado, só a cabeça se mexe.
- **Ela tem coisas suas.** Do outro lado, ela segura o item que levou. Recuperar o item é chegar perto dela.

### Objetos

- **O rádio do Silent Hill já existe aqui:** é o **Lampião** (passivo, preso ao mundo, avisa por estado). O dono perguntou em 11/10 "rádio pra acalmar?". A proposta é deixar a regra do lampião tão legível quanto a do rádio: quanto mais perto ele está, mais o lampião treme e chia. Uma regra, um som.
- **O mapa errado.** O Caderno desenha, depois de cada visita, a planta da casa do outro lado, com o corredor que não existe. Silent Hill fazia isso com o mapa anotado em vermelho.
- **A chave que não abre nada daqui.** Um item que só se acha lá e só abre a porta do corredor. Do lado de cá é um item morto, que o jogador guarda e estranha.

### Eventos

- **A virada** (seção 3.1), rara: o Véu já é de 30 a 50 minutos, e a virada é uma parte dos Véus (os que pegam o jogador dentro de casa).
- **A casa mais comprida, deste lado:** por uns segundos, um cômodo da casa de verdade parece um bloco mais longo (a medida errada vazando). Só por miragem e só de longe: miragem sólida tem as regras da `Caverna` (desfaz a seis blocos).

### Sistemas

- **O Véu como porta, o Avesso como lugar, a sirene como aviso** (seção 3): três papéis, cada um com uma frase.
- **O que ele leva** (revisão da raiz, 4.4) ganha o destino: o outro lado. Uma regra só para os dois sistemas.

### Construções

- **A casa do outro lado que cresce** (3.3).
- **A Soleira grudada na casa** (3.6): a construção que já existe, nascendo como "o que ficou".

---

## 6. Morrer ou não

O dono disse: medo do que pode acontecer, "sem necessariamente matar todas as vezes". O que a pesquisa diz:

- **Amnesia: The Dark Descent** foi desenhado sem "morte de verdade" (com as penalidades de sempre). Thomas Grip contou que isso só entrou no último meio ano, e a Frictional explicou depois que repetir o mesmo trecho reduzia muito o medo. No lugar: o jogador é levado um pouco para trás **e algo mudou em volta**.
- A captura do Sussurros já é isso: pesa (vida, marca, item da mão, trinta blocos) e não mata.

**Proposta:**

1. **Continua sem matar, por padrão.** O medo vem de "o que acontece se ele me pegar", e isso precisa ser pior do que hoje, não morte.
2. **Ser pego dói mais, e de um jeito que se recupera:** acordar do outro lado (já existe), com o item dele **lá**, para ir buscar (3.4); ou acordar no mundo normal **na manhã seguinte**, com a noite perdida e algo mudado em casa (uma coisa acrescentada, 3.6).
3. **Matar como escolha do dono, desligada por padrão:** uma linha em `config/` ("o Hóspede pode matar"), que só vale do outro lado, da quinta visita em diante. Morrer lá é morrer de verdade, com o que o Minecraft faz com quem morre. Isso dá a quem quer o medo máximo uma porta, sem tirar de ninguém a regra de ouro.

---

## 7. O que precisa do dono

1. **A virada pode acontecer dentro da sua casa?** **Decidido em 09/12/2026: pode, na casa** (resposta do dono: "Pode, na casa").
2. **Pode ficar alguma coisa nova dentro da sua casa depois?** Sempre algo acrescentado num lugar vazio, que dá para tirar com a mão, nunca algo trocado ou quebrado. **Decidido em 09/12/2026: sim** ("acho que sim").
3. **Pode sumir um item comum de um baú seu, se ele sempre estiver em algum lugar para ir buscar?** **Decidido em 09/12/2026: fica a critério de quem desenha**, com a condição do dono: "obviamente tem que tirar o jogador da zona de conforto". As regras de ouro continuam (nada some sem volta).
4. **Quer uma opção, desligada por padrão, em que ser pego no pior lugar mata de verdade?** **Decidido em 09/12/2026: por enquanto, sem mortes** ("não sei, por enquanto sem mortes talvez"). A seção 6.3 fica guardada, sem fazer.

---

## 8. Ordem sugerida

Depois da sessão do dono com K e J (a alpha32), e antes do que a revisão da raiz põe no passo 4 em diante:

1. **Provar a troca sem tela de carregamento** num teste de cliente, sem conteúdo novo: o Véu fecha dentro de casa e o jogador está no Avesso, sem nenhum quadro da tela de carregamento. Se isso não der, a virada vira "piscada longa" e o resto continua valendo.
2. **A virada e a saída pela porta**, com a casa igual (visita 1).
3. **O que ele leva vai para lá** e se recupera lá (3.4).
4. **A casa que cresce** (3.3), uma etapa por versão, cada uma com teste.
5. **O que fica** (3.6), com o teste da casinha comparando bloco por bloco.
6. **As regras de lá** (3.5) e a caçada lá dentro.

---

## 9. Limites

- Nada disto foi jogado ou testado. A viabilidade da troca foi conferida só lendo a `LevelLoadingScreen` e a API de telas; a prova é o teste de cliente.
- As fontes sobre Silent Hill, Layers of Fear e Anatomy são resenhas e wikis; nenhuma explica como os jogos foram feitos por dentro.
- "A sirene" é a leitura de um comentador sobre o primeiro Silent Hill, não uma declaração da Team Silent.

## Fontes

- Silent Hill, o Outro Mundo e a sirene: https://silenthill.fandom.com/wiki/Otherworld , https://www.gamespot.com/articles/lessons-from-silent-hill/1100-6349148/ e https://www.dreadcentral.com/news/444219/silent-hill-alessas-anguish-made-manifest-nightmares-in-the-fog/
- Silent Hill f e o santuário: https://www.gamesradar.com/games/silent-hill/silent-hill-fs-director-wanted-to-create-something-that-is-a-blend-of-new-and-nostalgic-for-the-games-otherworld , https://www.pcgamesn.com/silent-hill-f/review e https://press-start.com.au/reviews/ps5-reviews/2025/09/22/silent-hill-f-review-old-fog-new-tricks/
- Layers of Fear: https://gamedeveloper.com/audio/terrifying-players-with-unstable-level-design-in-i-layers-of-fear-i- , https://www.bit-tech.net/reviews/gaming/layers-of-fear-review/2/ e https://www.pcgamer.com/au/layers-of-fear-review/
- Anatomy: https://www.pcgamer.com/great-moments-in-pc-gaming-restarting-anatomy , https://en.wikipedia.com/wiki/Kitty_Horrorshow e https://bloody-disgusting.com/video-games/3936847/anatomy-game-still-has-teeth/
- The Medium: https://news.xbox.com/en-us/2020/07/23/deep-dive-into-the-mediums-unique-feature-dual-reality-gameplay/ e https://www.destructoid.com/reviews/review-the-medium/
- Amnesia e a morte: https://dreadcentral.com/editorials/457052/the-changing-face-of-death-in-the-amnesia-series , https://gamedeveloper.com/business/gdc-europe-i-amnesia-i-s-grip-delivers-terrifying-tales-of-immersion e https://www.gamespot.com/articles/amnesia-designer-removing-combat-opens-up-new-horizons/1100-6328973
- Jogo 26.2: `net.minecraft.client.gui.screens.LevelLoadingScreen` (decompilado); Fabric API: `fabric-screen-api-v1` 5.1.0, `ScreenEvents.afterExtract`.
