# A sessão de 15/12 e as ideias do dono (SPOILERS)

Pedido do dono em 15/12/2026, depois de uma sessão curta com a alpha39: "analise por favor". Junto vieram ideias dele, que estão abaixo com as palavras dele, uma por uma. E uma decisão: **"a gente pode fugir um pouco dessa parte dele virar o jogador, ao menos por enquanto, e focar no ambiente, no terror, na atmosfera, sistemas e eventos, e é claro assustar o jogador."**

Este arquivo continua o `2026-12-09-o-mod-por-partes.md` (chamado aqui de **MP**) e cita as pesquisas de 09/12 pelas mesmas siglas: **AF** (análise de fundo), **RR** (revisão da raiz), **PA** (pesquisa aprofundada), **OL** (o outro lado a sério).

---

## 1. Resposta curta

1. **A sessão:** 41 minutos no mundo "Teste Sussurros", da fase 2 à fase 4. Ele marcou 5 sustos (K) e 4 "tá parado" (J). Nenhum erro do mod.
2. **O momento de que ele mais gostou foi uma caçada em que ele nunca viu a criatura.** Ela travou num desnível de cinco blocos (4 vezes `CAMINHO_FALHOU`), ele correu, ouviu o batimento, passou por uma chama pálida que tinha acabado de nascer no caminho, e escapou. Na tela: zero ticks. A "perseguição invisível" que ele propõe é, quase exatamente, o que ele viveu por acaso. É a descoberta mais útil da sessão.
3. **A criatura apareceu pouco:** 3 segundos na tela, somados, em 41 minutos; nada perto e com luz. A cota ficou devendo. O "quero ela mais ativa" bate com o número.
4. **O verbo conferir (alpha39) funcionou:** ele foi ver a diferença na casa três vezes.
5. **Ele ainda não esteve no outro lado** (`Visitas ao outro lado: 0`; a garantia da primeira ida estava na noite 1 de 3). O "outro lado, que nem sei o que é" vem das páginas e das margens, não de uma visita. Não contar a ele o que é.
6. **O caminho que este arquivo propõe** (seção 5): a caçada que travou foi conferida e não tem defeito (seção 2.2); fazer a **perseguição sem corpo** como momento forte novo, o **susto raro e bem montado** (com o relance colado nas costas), a criatura **vista fazendo alguma coisa** e as construções que respondem. O outro lado segue o trilho A do MP, depois da primeira visita dele. O sósia e os hábitos (trilho C, passos 4 e 6) ficam para depois, como ele pediu.

---

## 2. A sessão de 15/12, pelos números

Log: `curseforge/minecraft/Instances/Sussurros oficial/sussurros-debug.log`, última abertura (`# Sussurros 0.9.0-alpha39 - mundo aberto em 2026-12-15 18:44:31`). Relatório do `analisar.py --ultima`.

| Medida | Valor | Leitura |
|---|---|---|
| Tempo coberto | 40m55s, um trecho | curta, como ele disse |
| Fases | 2 → 3 aos 9m48s → 4 aos 32m38s | o mundo já vinha de antes; a fase 4 chegou nesta sessão |
| Saídas percebidas | 22 (32 por hora), mediana de 60 s entre elas | ritmo cheio, não vazio |
| Eventos fortes (22+) | **0** | nenhum evento grande do Diretor; os fortes foram a cena de ameaça e a caçada |
| Criatura | 5 manifestações, 3 s na tela, 0 s perto e com luz | muito pouco; referência: 20 a 30 s por hora |
| Visto de verdade | 1 de 6 tentativas | referência: duas em três |
| Maior tempo sem ela ser vista (fase 3+) | 30m54s | a cota tenta aos 30 |
| Marcas | 5 K, 4 J | ver 2.1 |
| Itens | zero usos | igual a 11/10 |
| Outro lado | 0 visitas; deitou 5 vezes (NADA 4, SORTEIO 1) | a garantia ainda não chegou |
| Conferir | mostrou 4 vezes, ele foi ver 3 | funciona |

### 2.1 As marcas

| Quando | Marca | O que veio antes |
|---|---|---|
| 3m20s | susto | VULTO, 9 s antes |
| 6m05s | susto | SUSSURRO, 5 s antes |
| 9m48s | susto | NEBLINA, 19 s antes (e a fase 3 no mesmo segundo) |
| 10m14s | susto | ESPREITA, 20 s antes (a cena de ameaça) |
| 16m17s | parado | nada há 2m16s, em casa |
| 25m30s | parado | nada há 1m52s |
| 32m24s | parado | um PASSO_UNICO 28 s antes |
| 35m48s | **parado** | **durante a caçada**, com ela travada |
| 35m54s | **susto** | durante a caçada, 6 s depois |

Três leituras:

- **Os sustos vieram de coisas pequenas e de longe** (vulto, sussurro, neblina, espreita). Nada que se toca.
- **O "parado" chega rápido:** mediana de 1m12s sem saída. Ele não aguenta muito silêncio sem promessa. O silêncio que funciona é o que vem **com uma ameaça no ar** (a caçada).
- **O J no meio da caçada** é a criatura travada: por 6 segundos nada mudou e ele achou que tinha parado. Logo em seguida, o K. A caçada funcionou **apesar** de travar, porque o batimento e os passos continuaram.

### 2.2 A caçada M005, segundo a segundo

```
4385s  CACA nasce a 19 blocos, atrás (ang=156), sem cobertura. Silêncio real de 12 s.
4390s  fim do aviso -> PERSEGUE
4396s  ele entra no subsolo
4400s  ela fica de quatro para passar um vão
4406s  CHAMA_PALIDA em (-20,43,480), no caminho dele   <- a "tocha que ficou azul"
4406s  "fugiu", a 31 blocos
4414s  BUSCA sem_caminho: ela em y35, ele em y40, falta=32, caminho=MESMO  (x4 até 4435s)
4417s  J (parado)
4423s  K (susto)
4442s  ele sai do subsolo
4479s  FIM por TETO_BUSCA: 94 s, vezesNaTela=0, golpes=0
```

- A chama pálida não foi parte da caçada: é a `ChamasPalidas` comum, que por acaso pegou uma tocha do caminho dele. **O acaso montou a cena que ele descreve como ideia.**
- A criatura ficou 21 segundos no mesmo ponto, `(-28,35,464)`, cinco blocos abaixo dele. É o alerta `CAMINHO_FALHOU caminho=MESMO` do CLAUDE.md.
- **Conferido no mundo dele (15/12, `ler_mundo.py` em `r.-1.0.mca`): não é defeito.** Ela entrou pela superfície em `(-5,57,449)`, passou de quatro por um vão para uma bolsa com água (y 40 a 43, z 452 a 456) e dali para um túnel estreito (x -29 e -28, y 35 a 37, z 460 a 464) que acaba em pedra. A caverna dele começa em z 471 e tem outra entrada: entre as duas há uns dez blocos de pedra maciça, em todas as alturas de 35 a 43. O `MESMO` está certo: aquele era o ponto mais perto dele a que ela conseguia chegar.
- **E a regra da alpha26 respondeu como devia.** Ele estava a 26 a 31 blocos no chão: longe demais para a conta de "sem caminho" (só anda até 16) e para o anel; o que valeria ali é o atalho de longe, que só destranca depois de duas caçadas em que ele fugiu para longe (`Saltos.REPETICOES`). Esta foi a primeira, e ficou anotada (`fugiu=sim`, `Saltos.fugiu`: 24 blocos ou mais, e 12 mais longe que o mais perto). Na próxima em que ele fugir assim, a segunda, o atalho destranca. "Fugir para longe vale, e vira dívida" (CLAUDE.md, "A caçada"): foi exatamente isso.
- **O que não mexer:** o J de 4417s veio com ela presa, mas o melhor momento da sessão também. Encurtar a espera ou destrancar antes tiraria o "invisível" que ele elogiou. Se a próxima caçada tiver o mesmo vazio depois de destrancada, aí sim é assunto.
- **A caçada foi jogada depois da alpha26 e da alpha27.** O marco do CLAUDE.md ("até o dono jogar uma caçada com as duas, não mexa na caçada") foi cumprido, embora numa caçada só e que travou.

### 2.3 Uma coisa a perguntar

O `command_history.txt` da instância tem um `/gamemode creative`, sem data. Se foi nesta sessão, explica parte do que o log mostra (o `RASTRO semPonto=23`: em criativo voando, ele não deixa caminho). Perguntar quando foi.

---

## 3. As ideias do dono, uma por uma

Para cada uma: o que ele disse, o que o mod já tem, e o que fazer.

### 3.1 "Pode ter mais interações com as construções"

**Já tem:** `Conferir` (a casa mostra uma diferença por miragem), `OQueFica` (coisa nova dentro da casa), `Levado` (tira um item comum do baú), `AlguemEsteveAqui` (blocos que ficam perto da base), a tampa do baú na caverna. Quase tudo é **da casa dele** e quase tudo é **parado**: ele acha depois.

**O que falta:** a construção dele **respondendo na hora**, com ele perto. A Layers of Fear faz o cenário mudar fora da vista do jogador e conduz o olhar para mudar o que ficou atrás (Game Developer). No Minecraft, com miragem:

- a porta que ele acabou de fechar está aberta quando ele se vira (miragem, desfeita ao chegar perto, como o `Conferir`);
- as tochas de um cômodo apagando uma a uma, do fundo para a porta, enquanto ele está nele (miragem de ar no lugar da tocha, com o som da tocha apagando, só para ele);
- a luz de fora da janela dele, à noite, que não devia existir (uma tocha de miragem numa construção dele, longe, que some quando ele chega);
- o baú dele que abre a tampa sozinho, em casa (o `ClientboundBlockEventPacket` da caverna, levado para a casa).

**Regras:** as de sempre. Só miragem ou acréscimo removível; nunca troca, tapa ou quebra nada dele. Passa por `Atencao` e registra a família.

**Estruturas grandes:** já autorizadas em 09/12 (MP 6, resposta 3), inclusive na geração do mundo. Continuam no trilho C, passo 7.

### 3.2 "Susto muito de vez em quando, claro, bem construído" e "aparecer nas costas por um brevíssimo momento"

**Já tem:** o evento `ATRAS` (a criatura nasce perto, de 8 a 13 blocos, e só some quando ele chega a 4 blocos) e o silêncio real antes das aparições. A sessão não teve **nenhum** evento forte do Diretor.

**O que falta:** o **susto de verdade, raro e montado**. A pesquisa toda concorda em uma forma: preparação longa, entrega curta, e depois respiro (PA; o "salto de aproximação" do `PLANO-MECANICAS.md`, nunca feito). Proposta, nome de trabalho **o relance colado**:

1. **Preparação** (30 a 60 s): o silêncio real que já existe, e um som que ele já aprendeu a temer (passo único, pano), cada vez mais perto, **sem lugar** (`tocarNaCabeca`).
2. **Entrega** (meio segundo): quando ele vira a câmera depressa, a criatura está **colada**, a dois ou três blocos, no lado para onde ele virou. Some no mesmo instante, sem dissolver devagar.
3. **Respiro:** silêncio total por um bom tempo (o `RECUANDO` já faz isso).

**Como fazer bem:** do lado do servidor, a criatura chega tarde (a rotação do jogador vem com atraso de rede). O jeito certo é do lado do **cliente**: uma figura desenhada só na tela dele, como o Véu já faz (`Sentidos`, `client/`), posta no ângulo para onde a câmera está virando. Precisa de foto no job `fotos` para provar que aparece onde deve.

**Regras:** no máximo uma vez por noite do jogo, só da fase 3 em diante, só no escuro, nunca em casa antes da primeira ida ao outro lado (casa sagrada, MP 3.4), nunca com um amigo colado (o amigo não veria). Uma vez que ele se acostume, ele passa a ter medo de virar a câmera: é o efeito que vale, mais que o susto.

### 3.3 "Uma boa perseguição invisível"

Com as palavras dele: "os sons podem ficar dentro da cabeça do player, e vai aumentando, dando a sensação de que está se aproximando, e aí o jogador fica tenso e corre, e enquanto ele vai correndo coisas vão acontecendo: podem aparecer algumas tochas, blocos podem sumir, talvez uma estrutura ou ambiente mude de certa forma."

**Por que é a ideia mais forte desta rodada:** a sessão já provou. O melhor momento dele foi uma caçada em que não havia corpo à vista. E fazer a perseguição **sem corpo** resolve, de graça, o defeito que a sessão mostrou: quem não anda pelo mundo não trava num desnível.

**Referências:** o raio de terror de *Dead by Daylight* (três faixas, batimento que acelera com a proximidade), já estudado em `2026-10-08-cacada.md`; o *Alien: Isolation*, em que o som é o jeito principal de seguir uma ameaça que não se vê (PC Gamer); a *Outlast 2*, que tira a música da perseguição para o jogador não se acostumar e acrescenta "um ingrediente novo" no meio dela (Game Developer); os sons postos atrás do jogador, que disparam o "lutar ou fugir" sem que ele saiba por quê (opinião de blog, não prática estabelecida).

**Proposta, nome de trabalho "o encalço":**

- **Não há criatura.** Há um ponto que segue o caminho por onde o jogador passou (o `Rastro`), alguns segundos atrás dele, e se aproxima quando ele para ou anda devagar.
- **O som é a criatura.** Batimento e respiração na cabeça (sem lugar), ficando mais altos e mais rápidos com a distância do ponto; passos **com lugar**, vindos do ponto, só quando ele está a menos de dez blocos. Nunca alto: o teto é o da voz da caçada.
- **O mundo reage no caminho dele, uma coisa por vez:** a tocha por onde ele passou fica pálida (`ChamasPalidas`, já existe); as tochas **atrás** dele apagam (miragem); uma tocha **aparece à frente**, onde não havia (miragem; às vezes ela leva para a saída, às vezes não); a neblina fecha. **"Blocos podem sumir"**: só miragem, e nunca o chão debaixo dele nem nada que o faça cair. Uma parede que ele lembra estar ali, aberta, vale mais que um buraco.
- **Como acaba**, sempre de um jeito que ele possa aprender: chegar a uma luz forte (cama, fogueira, casa) encerra; parar e encarar para trás **não** encerra (é o contrário da caçada, de propósito, para que as duas não se confundam). Se o ponto o alcança: silêncio absoluto, e nada. Não há captura. O medo é o que ele imagina que viria.
- **Depois**, a página do diário que conta o que fazer, chegando **depois de vivido**, como a da caçada.

**Onde mora:** é um momento forte do Diretor, como a caçada, e não muda a caçada. Entra na fase 3 (a caçada é da fase 4): passa a ser o primeiro momento grande antes da caçada existir. Gasta do saldo do Diretor, registra família (som e luz), e o analisador ganha uma linha `ENCALCO ... resumo`, como a da caçada.

**O cuidado:** se o encalço for frequente, ele vira o que o J mede. Uma vez a cada duas ou três noites, no máximo.

### 3.4 "Deixar a criatura um pouco mais ativa do que apenas fazer um barulho e aparecer ao longe"

**O número confirma:** 3 segundos na tela em 41 minutos; distância mediana ao nascer de 30 blocos (espreita) e 56 (vulto).

**Já proposto e não feito:** a cabeça que acompanha (MP 3.2), a variedade do pedaço (a mão na quina, as pernas debaixo da porta).

**O que esta rodada acrescenta:** a criatura **vista fazendo alguma coisa**, e não só parada olhando. *Haunting Ground* e *Alien* assustam porque o perseguidor tem o que fazer no mundo. No Sussurros, de longe (sem o problema do "boneco" de perto, CLAUDE.md, "Como uma aparição termina"):

- atravessando o campo de um lado a outro, na borda do que ele vê, sem olhar para ele;
- parada **na porta dele**, de costas, quando ele volta para casa (com o `Conferir`: ir ver desfaz);
- mexendo na construção dele: a luz da casa dele apagando com ela lá dentro, vista de fora;
- seguindo-o pela superfície enquanto ele está na caverna (passos no teto, um morcego que sai de onde ela está).

A regra do dono de 08/10 continua: o relance que some ao ser olhado é a regra. Fazer alguma coisa **de longe** não fere isso.

### 3.5 "O outro lado pode ser explorado, aumentar o conceito dessa dimensão, e eventos"

**Ele ainda não esteve lá.** Tudo o que for dito a ele sobre o outro lado é spoiler. O que ele imagina ("o nosso mundo só que espelhado") está perto do que já existe (a cópia da casa) e abre uma ideia boa: **a cópia espelhada de verdade**, com esquerda e direita trocadas. É o "familiar e errado" do estranho de Freud (*heimlich* e *unheimlich*, Game Developer, "Designing the Uncanny"), e o *P.T.* mostra quanto um espaço comum e conhecido rende quando muda pouco.

**O que fazer:** seguir o trilho A do MP, que ele autorizou e que já anda (o que ele leva, o que fica, a casa que cresce, a sirene, a caçada lá dentro). Acrescentar:

- **o espelho:** a região copiada da casa dele, com o eixo trocado. Tecnicamente é a mesma cópia de hoje, com uma transformação por bloco (escadas, portas e camas têm direção: virar o estado também);
- **a criatura ativa lá:** do lado de lá ela não precisa das regras de cá. Lá ela pode andar à vista, mexer nas coisas, abrir as portas da cópia, ser o dono da casa. É o lugar certo para a "criatura mais ativa" sem estragar o relance de cá;
- **o encalço lá dentro**, depois de ele conhecer o encalço de cá.

**Quando:** depois da primeira visita dele. Sem ela, nenhuma sessão diz se o que existe já assusta.

### 3.6 "Fugir um pouco dessa parte dele virar o jogador, ao menos por enquanto"

Saem do caminho, por enquanto, sem apagar: o sósia (MP 3.10), a criatura com pedaços do jogador (MP 3.2, repensar), os hábitos que ele copia (RR 4.3). O "ele aprende a ser você" da AF fica como horizonte, não como próximo passo.

---

## 4. Outros achados da sessão

- **O silêncio longo em casa é lido como "parado".** Os dois J em casa vieram com 2m16s e 1m52s sem nada. A regra de casa sagrada (MP 3.4) e o J puxam para lados opostos. O jeito de conciliar: em casa, o silêncio tem de **ter promessa** (o som de casa, um passo no telhado, uma diferença para conferir), não ser vazio.
- **Os sustos vieram de longe.** Nenhum K depois de coisa que se toca. Não é prova de que as coisas físicas não assustam (houve pouco delas), mas a caverna teve só 3 saídas, nenhuma física.
- **Zero itens de novo.** Igual a 11/10. O trilho B do MP (páginas-regra) continua sendo a resposta barata; o redesenho dos itens fica para depois.
- **As páginas chegam e ele lê** (o contador de lidas foi de 6 a 11 nesta sessão; a da caçada, logo depois dela).

---

## 5. Como seguir

Na ordem, cada passo com o seu PR e a sessão sintética antes e depois quando mexer em ritmo:

1. ~~Consertar a caçada que trava.~~ **Conferido: não é defeito** (seção 2.2). Ver de novo só se uma caçada já destrancada travar do mesmo jeito.
2. **O encalço** (3.3). É a ideia dele, a sessão é a prova, e não depende de achar caminho. O maior passo desta lista.
3. **O relance colado** (3.2), com a figura desenhada no cliente e foto no job `fotos`.
4. **A criatura vista fazendo alguma coisa** (3.4) e **as construções que respondem na hora** (3.1). Podem ir juntas: usam as mesmas peças (miragem, tampa do baú, `Conferir`).
5. **O outro lado:** o trilho A do MP, mais o espelho (3.5), **depois da primeira visita dele**.

O trilho B do MP (páginas-regra) continua valendo e pode entrar em qualquer leva: é só texto.

## 6. O que só o dono decide (escrito para ele, sem spoiler)

1. **"Blocos podem sumir":** pode ser **só ilusão** (some para você, volta depois, nada se perde), ou você quer que alguma coisa suma **de verdade** em algum momento?
2. **Quanto você quer saber daqui em diante?** Para conversar sobre ideias como as de hoje, é difícil não contar o que já existe. Manter a regra de não contar nada, ou contar o que for preciso para discutir a ideia?
3. O `/gamemode creative` do histórico foi nesta sessão?

## 7. Limites

- Uma sessão, de 41 minutos, com uma caçada só. Nenhum número desta sessão decide número.
- As referências desta rodada são, na maior parte, descrições e análises de terceiros (Game Developer, PC Gamer, GamesRadar, Dread Central), e uma opinião de blog sobre som atrás do jogador. Servem de direção, não de prova.
- O encalço e o relance colado são propostas: ninguém sabe se assustam até ele jogar.

## Fontes desta vez

- Perseguição e som: [Haunting Ground (Dread Central)](https://www.dreadcentral.com/editorials/480027/terrifying-chase-haunting-grounds-clever-run-and-hide-horror/), [o som de Alien: Isolation (PC Gamer)](https://pcgamer.com/the-audio-of-alien-isolation), [a perseguição em Outlast 2 (Game Developer)](https://gamedeveloper.com/audio/the-art-of-the-chase-level-design-and-player-orientation-in-i-outlast-2-i-), [antagonistas e o que não se sabe (GamesRadar)](https://www.gamesradar.com/horror-gamings-iconic-antagonists-sow-fear-through-ignorance).
- O cenário que muda: [Layers of Fear (Game Developer)](https://gamedeveloper.com/audio/terrifying-players-with-unstable-level-design-in-i-layers-of-fear-i-), [tensão, sustos e perseguições no level design (Game Developer)](https://gamedeveloper.com/design/creating-horror-through-level-design-tension-jump-scares-and-chase-sequences).
- O familiar e errado: [Designing the Uncanny (Game Developer)](https://www.gamedeveloper.com/design/designing-the-uncanny).
- O raio de terror de Dead by Daylight e os demais estudos de perseguição: `pesquisa/2026-10-08-cacada.md`.
