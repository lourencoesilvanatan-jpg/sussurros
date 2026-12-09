# Pesquisa aprofundada: experiência, ambiente, som, desenho, mecânicas e eventos (SPOILERS)

> **Spoiler de tudo.** O dono pediu, em 09/12/2026, "spoiler leve" para entender o contexto; este arquivo não é leve. Ele é a base para depois focar em cada parte.

Escrita em 09/12/2026, sobre a `main` em `96ebd01` (0.9.0-alpha32). É a terceira de três do mesmo dia:

1. `2026-12-09-analise-de-fundo.md`: o mod como está (virou a alpha32);
2. `2026-12-09-revisao-da-raiz.md`: as ideias de onde ele saiu, os cinco pilares, os sete sistemas, os itens e as construções;
3. `2026-12-09-o-outro-lado-a-serio.md`: o Avesso e o Véu, e a "virada" que o dono propôs.

Este arquivo vai fundo em cinco frentes que o dono pediu: **ambientação, som (e onde encaixar), desenho de terror, mecânicas e sistemas, e eventos**, "voltado à experiência". Não repito o que os outros três já dizem; cito a seção.

**Decisões do dono que valem aqui (09/12/2026):**

- a virada pode acontecer dentro da casa dele;
- pode ficar algo novo dentro da casa depois, sempre acrescentado e removível;
- perder coisas fica a critério de quem desenha, com a condição dele: "obviamente tem que tirar o jogador da zona de conforto";
- por enquanto, sem mortes.

**O que foi lido no código desta vez:** o `sounds.json` (35 sons, com legendas), o `en_us.json` (as legendas), a lista de geradores do `ferramentas/sons/gerar_sons.py`, o `TrilhaCliente` (como o silêncio corta a música). **Pesquisa nova:** o som no medo (Blumstein; Yamaoka; Alien: Isolation), o ambiente do próprio Minecraft (o "mood" das cavernas; o áudio direcional), o diretor de Left 4 Dead, os dois cérebros de Alien: Isolation, as críticas a Hello Neighbor, a sala segura de Resident Evil, o medidor de pânico de Dredge, Lethal Company, Phasmophobia, P.T., Local 58, Herobrine e os espaços liminares. Fontes no fim.

**O que não foi feito:** nada foi programado, tocado ou jogado. Os números citados de jogos vêm de entrevistas, resenhas e wikis, marcados quando são frágeis.

---

## 1. Resposta curta: os dez achados

1. **A casa precisa ser uma sala segura antes de deixar de ser.** Resident Evil fez as salas de salvar como respiro porque tensão o tempo todo cansa, e a música delas é "calma e ansiosa" ao mesmo tempo. O medo da virada (a ideia do dono) só funciona se a casa **for** segura antes, por bastante tempo, e tiver um som que diz isso.
2. **O Minecraft já tem o melhor som de terror do mod, e o mod o desliga.** Os sons de caverna do jogo base (o "mood") são o que mais gente lembra como assustador no Minecraft. O silêncio do Sussurros corta "Ambiente", e esses sons estão em "Ambiente". Usar o som do próprio jogo como voz do Hóspede dá uma coisa que nenhum som novo dá: **o jogador não sabe se foi o mod**.
3. **Variação de som é o que mais falta, e é barato.** Dos 35 sons, 21 têm uma ou duas variações. Som igual repetido acostuma. Os geradores já recebem uma semente (`gerar_x(v, rng)`): fazer seis variações de cada é mudar um número.
4. **O que assusta no som é o que não é limpo.** A trilha de filme de terror tem mais ruído e mais quebra brusca de altura que a de outros gêneros, como o grito de alarme dos bichos (Blumstein). Os sons sintetizados do mod tendem a ser limpos. A receita é ruído, salto de altura e respiração quebrada, não volume.
5. **O diretor certo mira uma faixa e tem dois cérebros.** Left 4 Dead alterna construir, sustentar o pico e relaxar. Alien: Isolation separa um diretor que sabe onde o jogador está de um monstro que não sabe, e mede a "ameaça" que o jogador sente, não quantas vezes o monstro ataca. O Sussurros já tem as duas peças e as mistura (seção 5.1).
6. **"Aprender" que o jogador acredita é destravar, não adaptar.** O alien só olha dentro dos armários depois que o jogador escapou várias vezes por armário. Hello Neighbor tentou aprender de verdade e foi criticado por ficar onisciente de repente e encher a casa de armadilha. A lista de hábitos da revisão da raiz (4.3) é o caminho certo.
7. **Regra dita assusta mais que regra escondida, se ela às vezes falha.** Phasmophobia avisa a caçada com luz piscando e porta trancada; Local 58 dá instruções de emergência que se contradizem. A regra cria a expectativa; a falha dela cria o medo.
8. **Repetir com mudança pequena é a ferramenta mais forte do gênero.** P.T. é um corredor só, que muda um pouco a cada volta. Anatomy é uma casa que piora a cada vez que se abre o jogo. É o que o Sussurros pode fazer com a casa do jogador, que ele vê todo dia.
9. **Perder e ir buscar tira da zona de conforto sem matar** (decisão do dono). A seção 5.5 dá as regras.
10. **A lenda do Minecraft (Herobrine) durou dez anos por causa de uma piscadela oficial**, o "Removed Herobrine" nas notas de versão. O Sussurros tem textos que o jogador lê fora do jogo e pode piscar do mesmo jeito (seção 6.9).

---

## 2. A experiência: o que ele deve sentir, e em que ordem

### 2.1 A régua

Três medidas para tudo o que entra, tiradas da pesquisa:

- **A faixa** (o U invertido de Aarhus, revisão da raiz 2.3): a diversão sobe com o medo até um ponto e cai depois. O alvo é passar perto do topo de vez em quando e voltar.
- **O modelo na cabeça** (Thomas Grip): o jogador precisa conseguir imaginar o que ele é e o que ele quer, com regras incompletas.
- **A sala segura** (Resident Evil): o medo precisa de um lugar onde ele acaba, para existir fora dele.

### 2.2 O arco, em quatro tempos

| Tempo | O que ele deve sentir | O que o mod faz | O que o mod **não** faz |
|---|---|---|---|
| **Primeira hora** | "tem alguma coisa estranha neste mundo" | sons de caverna fora de hora, um sinal com lugar, o primeiro contato visto | não explica nada; nenhum item na mão |
| **Primeiro dia (as primeiras noites)** | "a minha casa é o lugar seguro" | a casa calma de verdade: o som de sala segura (3.4), nada dentro dela | nada acontece dentro de casa, nem uma vez |
| **A primeira semana** | "ele sabe de mim" | os hábitos (revisão da raiz 4.3), o boneco, o que ele leva, a primeira ida ao outro lado | não repete o mesmo truque duas noites seguidas |
| **Depois** | "a casa não é mais segura" | a virada dentro de casa (uma vez), o que fica, a casa que muda | não vira rotina: a casa volta a ser segura por dias depois de cada quebra |

O mais importante da tabela é a segunda linha. **Hoje o mod assombra a casa desde cedo** (a janela, a porta, a cama, "ele voltou com você"). Pela régua da sala segura, isso gasta a coisa mais valiosa que o jogador tem. Proposta: uma regra só, **"a casa é sagrada até a primeira ida ao outro lado"**: do lado de dentro das paredes dele, nada acontece até `avesso_visitas >= 1`. Do lado de fora (a janela vista de dentro, a batida na porta), pode. A janela e a batida ficam **mais** fortes por isso: são a ameaça do lado de fora de uma casa que ainda é segura.

### 2.3 A sala segura e a quebra

Resident Evil 2 (o remake) fez as salas de salvar como respiro e como base; a música delas é descrita como lenta, triste, calma e ansiosa ao mesmo tempo. Ao mesmo tempo, quem escreve sobre elas lembra que o lugar seguro é o mais forte de subverter.

Proposta para a casa:

- **um som de casa** (3.4) que toca baixinho quando ele está dentro, de noite, com a porta fechada e a luz acesa. Não é música: é o vento lá fora, a madeira assentando, um grilo. Ele aprende sem saber que aprendeu que isso é "estar seguro";
- **a quebra é a ausência desse som.** Uma noite o grilo não está lá. Nada mais muda. É o aviso da virada (o outro lado, 3.2), e o jogador sente antes de entender;
- **uma quebra por arco** (de cinco a sete dias de jogo), nunca duas seguidas. Depois de cada quebra, a casa volta a ser segura por dias.

---

## 3. Ambientação

### 3.1 O Minecraft já assusta

Três coisas que o jogo base tem e que o mod pode usar a favor em vez de esconder:

- **O "mood" das cavernas.** O jogo toca um dos seus sons de caverna quando o jogador está no escuro e fechado por um tempo; a luz de bloco acima de 1 e a luz do céu baixam o valor. Pela wiki de fã, o som sai no máximo a cada 6000 ticks (cinco minutos). Há dezenove sons, e é a única ambiência do jogo com legenda. Muito jogador lembra deles como a coisa mais assustadora do Minecraft; há até mod para desligá-los.
- **A lenda.** Herobrine começou num fórum em 2010, foi negado pelo Notch várias vezes e ganhou a linha "Removed Herobrine" nas notas de versão a partir de 2011, que voltou na 1.20. A piscadela oficial alimentou a lenda por mais de uma década.
- **O Warden** (revisão da raiz 4.5): o jogo base ensinou a todo jogador uma regra de terror ("ele ouve").

### 3.2 O espaço errado

A pesquisa sobre espaços liminares (Backrooms) diz que o desconforto vem de lugares **familiares, funcionais e vazios demais**: a luz meio errada, gente faltando onde devia ter, proporção estranha. Há quem chame de "vale da estranheza da arquitetura". A casa do jogador é o lugar mais familiar do mundo dele, então é o melhor lugar para isso: a medida errada (já existe no Avesso), o cômodo um bloco mais comprido, a porta que dá para um corredor. É o motivo técnico de a virada (o outro lado, 3.1) funcionar.

### 3.3 Os instrumentos do ambiente

| Instrumento | O que o mod já faz | O que falta |
|---|---|---|
| luz | tochas (seis variações, gasto: análise de fundo 5.2), chamas pálidas, luz apagada por miragem | usar **menos** a tocha; a luz que muda é o lampião (um objeto só) |
| neblina e cor | Véu e Avesso fecham a neblina e mudam a cor | a neblina da **manhã**, deste lado, nas manhãs depois do pico (só cor e distância, sem nada dentro) |
| clima | nada | chuva sem som (a chuva cai, o som não): um dos "nada onde devia haver algo" mais baratos |
| hora | o pico da noite (alpha32) | a manhã como momento de prova (análise de fundo 7.2) |
| silêncio | o mod corta música e ambiente | silêncio **com** um som só no meio (3.4) |

### 3.4 Uma ambiência por lugar

Proposta: cada lugar onde o jogador passa tempo tem um "estado normal" sonoro que ele aprende sem perceber, e o medo é a mudança desse estado. É a lição de Alien: Isolation (a equipe usou o silêncio de propósito, e os momentos quietos deixam o jogador atento a qualquer som pequeno) aplicada por lugar:

| Lugar | O normal | A mudança |
|---|---|---|
| a casa, de noite | o som de casa (2.3) | o som some; ou continua, mas vem de **fora** da porta |
| o caminho para casa | os passos dele e os bichos | os passos ecoam (já existe); os bichos param |
| a floresta | o vento e os pássaros do jogo | os pássaros param todos de uma vez |
| a caverna | o "mood" do jogo | o "mood" toca na hora errada: com tocha acesa, de dia, logo depois de outro |
| o outro lado | o ar do Avesso (`avesso_ar`) | a sua cantiga, lenta (a sirene: outro lado 3.2) |

---

## 4. Som: o que se sabe, o que o mod tem, onde encaixar

### 4.1 O que se sabe

- **O que não é limpo assusta.** Blumstein e colegas compararam cenas de 102 filmes: as de terror tinham mais grito e ruído; e nos bichos, um "chiado" de ruído branco no grito de alarme deixa o grupo mais alarmado. Num segundo estudo (2012), pôr essas quebras na música mudou como as pessoas julgavam a excitação e o quanto era bom ou ruim, mas a imagem junto podia abafar o efeito. Conclusão prática: **ruído, quebra e salto de altura**, mais que volume; e o som funciona melhor **sem nada na tela**.
- **O silêncio é instrumento.** Yamaoka (Silent Hill) contou que os jogos da época quase não usavam silêncio e ele quis experimentar a dinâmica; escolheu o som industrial para não soar como a trilha de cinema de Resident Evil. A equipe de Alien: Isolation diz o mesmo do silêncio; uma crítica (A.V. Club) achou que mesmo assim o jogo fazia barulho demais, e que isso enfraquecia o medo.
- **O igual acostuma; o imprevisível assusta mais.** Há pouca pesquisa direta. Uma tese pequena de Leiden (30 pessoas, 2015) achou mais medo de um encontro **sem** aviso sonoro confiável. Fraco como prova, coerente com tudo o resto.
- **A direção importa e quase ninguém ouve com ela.** O Minecraft tem a opção "áudio direcional" (HRTF) desde um snapshot de 2022, melhor com fone; há relatos de que a opção falha desde a 1.20.2 e de que para alguns jogadores ela atrapalha. Não dá para contar com ela; dá para **recomendar fone** no `LEIA-ME`.

### 4.2 O que o mod tem

- **35 sons**, gerados por script, menos as vozes da caçada (gravações CC0). Seis não têm legenda: os quatro da trilha (`fundo_grave`, `fundo_vigia`, `caca_*`) e o `avesso_ar` (de propósito).
- **Variações:** 21 sons com uma ou duas; `sussurro_voz` tem seis; os outros, três.
- **Categoria:** o que precisa tocar no silêncio vai em "Criaturas hostis" (regra do `CLAUDE.md`). O silêncio corta "Música" e "Ambiente", e com isso **também os sons de caverna do jogo**.
- **As legendas são descritivas e honestas** ("Respiração", "Pancada na parede", "Batida de coração"). Para quem joga com legenda ligada, elas entregam o mod: o "mood" do jogo diz "Caverna: sons assustadores", e o mod diz exatamente o que é.

### 4.3 Onde encaixar: o mapa de camadas

Proposta de organização. Cada som do mod pertence a uma camada, e cada camada tem uma regra.

| Camada | Para quê | Quem ouve | Regra | Sons de hoje |
|---|---|---|---|---|
| **0. O mundo** | o normal de cada lugar (3.4) | só o alvo | contínuo, baixíssimo, quase não se nota | (novo) som de casa; o "mood" do jogo |
| **1. O sinal** | "tem algo ali" | só o alvo | sempre posicional; um em três deixa algo no lugar (alpha32) | madeira, estalo, arrasto, pano, ranger, pancada, arranhar, giz, sino_longe, assobio, chamado |
| **2. A presença** | "está perto de mim" | só o alvo | na cabeça ou muito perto; raro | respiracao, sussurro_voz, sopro, cantarolar, zumbido |
| **3. O corpo** | "eu vi" | só o alvo | só junto com a criatura ou o que ela tocou | voz_perto, voz_longe, batimento |
| **4. A caçada** | "corre" | só o alvo | regra dita, aviso antes (alpha27) | caca_*, voz_* |
| **5. O outro lado** | "as regras mudaram" | só quem foi | a sirene antes; o ar lá dentro | avesso_ar, a cantiga lenta (nova) |
| **6. O que é do jogador** | os itens | quem está perto | o som é o estado do item | caixa_*, tigela, despertar, apagao |

Duas regras gerais que saem da tabela:

- **Uma camada de cada vez.** Sinal e presença juntos se anulam. O Diretor já escolhe um evento por vez; a regra é para os sistemas fora dele (Atmosfera, Caverna, AlguemEsteveAqui).
- **A camada 0 é a única que pode ser contínua.** Tudo o resto é pontual, e só ganha força porque a camada 0 existe.

### 4.4 Propostas de som

1. **Seis variações de tudo o que é camada 1 e 2.** Os geradores recebem `v` e `rng`; é mudar quantas `v` cada um gera e conferir o `sounds.json`. A regra do `LEIA-ME` de lá vale: o script reescreve o `sounds.json` inteiro.
2. **Quebra no sintetizado.** Nos geradores das camadas 2 e 3, um pequeno estouro de ruído e um salto de altura de um terço de oitava em algum ponto, sorteado por variação. É Blumstein aplicado: o grito de alarme não é limpo.
3. **O jogo como voz dele.** Na caverna e em casa, em vez de um som novo, o próprio "mood" do jogo, tocado pelo mod **fora das condições do jogo** (com tocha acesa; dentro de casa; duas vezes em um minuto). O jogador conhece esse som como "coisa do Minecraft" e não sabe dizer se foi o mod. É o som mais ambíguo que existe para ele. Cuidado: o silêncio do mod corta "Ambiente"; esse uso vai em outra categoria, ou só toca quando o silêncio não está ligado.
4. **Legendas que não entregam.** As legendas da camada 1 e 2 passam a dizer o que um ouvido assustado diria: "Algo na madeira", "Perto", "Alguém?". E a legenda pode dizer de onde vem. **Não** tirar a legenda: quem joga com legenda precisa dela; o que muda é o texto. As legendas estão no `en_us.json` (o único arquivo de texto do mod, em português).
5. **O som de casa** (2.3, 3.4): um som novo da camada 0, gerado como os outros.
6. **A sirene** (o outro lado, 3.2): a cantiga do jogador, lenta.
7. **Recomendar fone** no `LEIA-ME.md`, sem spoiler: "jogue com fone".
8. **Nunca alto** continua acima de tudo: o pico do U fica antes do susto máximo.

---

## 5. Desenho de terror, mecânicas e sistemas

### 5.1 Os dois cérebros

Alien: Isolation separa um **diretor** (sabe onde estão o jogador e o alien; nunca diz ao alien onde o jogador está, só para onde ir procurar) de um **alien** (procura com os sentidos que tem). O diretor mede uma "ameaça": sobe rápido com o alien perto ou à vista, devagar quando ele é só um ponto noutra sala. Quando passa do limite, o diretor afasta o alien. Left 4 Dead mede a tensão de cada jogador e passa por construir, sustentar o pico e relaxar.

No Sussurros:

| Peça | Existe? | Onde | O que muda |
|---|---|---|---|
| diretor que sabe tudo | sim | `Diretor` | passa a mirar uma faixa de "ameaça percebida", não o máximo de reação (revisão da raiz 2.3) |
| criatura que não sabe tudo | sim | `HospedeBusca`, sentidos da caçada | nada; é a parte certa |
| a "ameaça" medida | quase | inquietação, pressão e vulnerabilidade (três números) | um número só, que sobe com o que ele **percebeu** (o que saiu e foi visto ou ouvido de perto), e não com o que saiu |
| o relaxar obrigatório | sim | recuo, trégua | fica, e a casa sagrada (2.2) entra nele |

O que separa a "ameaça" do Alien da pressão de hoje é a palavra **percebida**: um sinal a quarenta blocos que ele não ouviu não conta. As teclas K e J (alpha32) servem para calibrar exatamente esse número.

### 5.2 Destravar, não adaptar

Alien: Isolation: olhar dentro do armário e entrar no duto estreito só são liberados depois que o jogador escapou várias vezes daquele jeito. Parece que ele aprendeu; é um portão. Hello Neighbor tentou aprender de verdade, e as críticas foram: ficava esperto demais no começo (os criadores tiveram de pôr uma inteligência mais fraca para o jogador conseguir avançar), saltava de "esperto" para "onisciente" de repente, e espalhava armadilha demais.

O Sussurros já fez isto certo na caçada (os saltos destravam pelo truque repetido, alpha26). A proposta é estender a mesma forma para fora da caçada, pela lista de hábitos (revisão da raiz 4.3): **cada hábito é um portão, destravado depois de três repetições, que libera uma resposta, uma vez, com uma página depois**. Nunca mais de um portão novo por noite (a lição do Hello Neighbor).

### 5.3 Regra dita, regra que falha

- **Phasmophobia**: a caçada se anuncia (luz piscando, porta trancada); o limite de sanidade para caçar muda com o tipo de fantasma e com a luz acesa ou apagada. O jogador sabe a regra geral e erra o caso.
- **Local 58**: a transmissão de emergência dá instruções ("não saia", "não olhe para o céu") e o efeito vem de a instrução ser oficial, sem aviso de ficção, e às vezes se contradizer.

No Sussurros, as páginas-regra (revisão da raiz 2.6) seguem esse formato: **instrução curta, num documento que parece confiável, e uma em cada cinco errada**. A errada nunca é a que protege na caçada (essa tem de ser verdadeira, `CLAUDE.md`: "a primeira resposta de um item tem de ser verdadeira").

### 5.4 O medidor: mostrar ou não

Dredge mostra um olho que vai do fechado e calmo ao vermelho e trêmulo; Phasmophobia mostra a sanidade num monitor. Darkwood e Amnesia: The Bunker não mostram número nenhum.

Recomendação: **nenhum número na tela.** O medidor já existe de forma diegética e é o melhor desenho do mod: o **Lampião** (análise de fundo 5.3). Ele é o "olho do Dredge" do Sussurros, preso a um objeto do mundo, e lido do jeito que o rádio do Silent Hill é lido.

### 5.5 Perder e ir buscar (decisão do dono: "a seu critério", tirando da zona de conforto)

**O que pode sumir:**

- um item **comum** e **repetível** (comida, tocha, bloco de construção, minério bruto, ferramenta de pedra ou ferro sem encantamento), **nunca** armadura, encantado, nomeado, caixa com conteúdo, livro escrito, nem o último do tipo;
- no máximo **um tipo por vez** (uma pilha), e **um sumiço a cada três dias** de jogo, no máximo;
- de preferência **do baú que ele mais abre** (é o que tira da zona de conforto: o baú da cozinha, não o depósito esquecido). O mod sabe quais baús ele abre se começar a contar (`UseBlockCallback`, só contagem).

**Como ele percebe:** de manhã, abrindo o baú, falta a pilha. Na primeira vez, um sinal junto: a tampa do baú batendo de noite (já existe em `Caverna`, só no subsolo; a regra seria a mesma, só para o alvo), ou o item **deitado na soleira** da porta por fora (exibição, como o Referente).

**Onde está:** do outro lado (o outro lado, 3.4), na tapera ou na casa dele (revisão da raiz, 6.1 e 6.2). **Sempre em algum lugar.** Se o lugar não existe ainda, o item não some. O mod nunca destrói o item: ele fica guardado na `Memoria` (tipo e quantidade) até ser devolvido.

**Os bichos:** o cavalo, o lobo ou o gato que ele tem não somem; amanhecem **fora do lugar** (a cem blocos, olhando para uma parede, ou trançados, revisão da raiz 2.7). O cachorro que se recusa a entrar num cômodo. Nunca ferido, nunca morto.

**O que nunca:** perder sem volta; perder no meio de uma caçada (a captura já tem o item da mão caído, e isso basta); perder com ele olhando.

### 5.6 Repetir com mudança

P.T. é um corredor que muda um pouco a cada volta completada; o essencial dele, como um analista resumiu, é transformar um lugar numa sequência de estados. Anatomy faz o mesmo com a casa entre um reinício e outro. O Sussurros tem o lugar que o jogador vê todo dia: a casa. A proposta é tratar a casa como **sequência de estados** pela semana:

| Dia | O que mudou deste lado (só acréscimo, decisão do dono) |
|---|---|
| depois da 1ª ida ao outro lado | nada; só o som do grilo some uma noite (2.3) |
| depois da 2ª | uma vela apagada no peitoril de uma janela |
| depois da 3ª | a placa com o que ele escreveu lá (o outro lado 3.4) |
| depois da 4ª | a moldura de porta encostada na parede de fora (a Soleira grudada na casa) |
| depois da 5ª | um quadro na parede de dentro, de um lugar que ele não reconhece |

Cada coisa dá para tirar com a mão. Tirada, ela não volta igual: volta a coisa seguinte.

### 5.7 Com amigos

Lethal Company assusta em grupo pela voz: ela some com a distância, ecoa conforme a sala, e o jogador que morre é cortado da conversa sem aviso. O Minecraft não tem voz por proximidade, mas tem duas coisas:

- **o amigo vê o que o outro não vê** (o sósia, revisão da raiz 4.2; e na virada, quem está do lado vê o jogador sumir: o outro lado, 4);
- **o chat** (o mod já devolve o chat): uma mensagem com o nome do amigo no chat **só do alvo**, curta, dita de um lugar onde o amigo não está ("tô aqui embaixo"). Exige cuidado: nunca com o amigo ao lado, nunca na caçada, e nunca uma instrução que leve a perigo de verdade (a regra de não matar).

---

## 6. Eventos: os arquétipos que funcionam

Cada um com o pilar que serve (revisão da raiz, seção 3), onde encaixa e o risco.

| # | Arquétipo | Referência | No Sussurros | Existe? | Risco |
|---|---|---|---|---|---|
| 6.1 | **O aviso com instrução** | Local 58 | uma página ou placa: "esta noite não abra a porta". Depois, a batida | batida existe; a instrução, não | a instrução errada tem de ser a de menos peso |
| 6.2 | **O loop** | P.T. | no outro lado, o corredor que volta para a mesma porta, mudado | não | cansa se o loop for apertado e repetir |
| 6.3 | **A sala que mudou pelas costas** | Layers of Fear | a virada (o outro lado, 3.1) | não | repetido vira efeito especial |
| 6.4 | **Chamar pelo nome** | o folclore ("não responda") | o chat devolvido com o nome dele, ou o nome do amigo | em parte | ser lido como bug de chat |
| 6.5 | **A visita marcada** | Weeping Angels, It Follows | o boneco | sim | nenhum; é dos melhores |
| 6.6 | **Do lado errado da parede** | — | um som do lado de **fora** de uma parede que dá para o vazio (o lado da casa que dá para o barranco) | não | precisa achar a parede certa |
| 6.7 | **A sala segura quebrada** | Resident Evil | o som de casa que some (2.3) | não | gastar: uma por arco |
| 6.8 | **O que sumiu e está lá** | o Saci | 5.5 | não | ser lido como bug: o primeiro sumiço precisa de sinal |
| 6.9 | **A piscadela fora do jogo** | "Removed Herobrine" | uma linha no `VERSAO-ATUAL.md` ou no changelog, que o dono lê sem spoiler, como "Removido o Hóspede." | não | o dono decide se acha graça; é o único item que mexe com o que ele lê fora do jogo |
| 6.10 | **O mundo que emudece** | — | já existe (a resposta da afronta) | sim | nenhum |

O que **não** entra: grito na cara, imagem que pula na tela, som alto. A regra de ouro e o U invertido concordam.

---

## 7. Onde cada coisa entra: a noite inteira

A síntese, para focar depois parte por parte. O plano da noite é o da análise de fundo (7.2).

| Momento | Ambiente | Som (camada) | Evento | Mecânica |
|---|---|---|---|---|
| **Manhã** | neblina leve depois de uma noite de pico | 0 (o normal volta) | a prova: o que mudou, o que sumiu, o boneco | perder e buscar (5.5); o que fica (5.6) |
| **Tarde** | o normal | 0, e 1 de longe | sinais distantes, a lenda (página-regra) | hábitos contados (5.2) |
| **Anoitecer** | a luz do jogo caindo | 1 com lugar | sinais com lugar, um em três deixa algo | a "ameaça percebida" começa a subir (5.1) |
| **Noite, em casa** | o som de casa | 0; 1 só do lado de fora | janela, batida, a instrução (6.1) | casa sagrada até a primeira ida (2.2) |
| **Noite, fora** | os bichos e os pássaros param | 1 e 2 | presença, o vulto, a caverna fora de hora | o portão de um hábito (5.2) |
| **Pico** | Véu: cor, neblina, bichos somem | 5 (a sirene) | a virada, a caçada, ou o outro lado pelo sono | o diretor sustenta e depois afasta (5.1) |
| **Depois do pico** | silêncio de verdade | nada | nada | relaxar obrigatório |

---

## 8. O que estudar depois, parte por parte

O dono pediu a pesquisa aprofundada agora, "para depois poder focar em cada parte". Proposta de focos, cada um com o seu documento e, quando virar código, o seu PR:

1. **Som:** as seis variações, as quebras, as legendas, o som de casa, a sirene, o "mood" do jogo como voz. Barato, testável por script, e não mexe no Diretor. **Primeiro candidato.**
2. **A casa:** sagrada até a primeira ida, o som de casa, a quebra, a sequência de estados, o que fica.
3. **O outro lado:** a virada (com a prova técnica), a casa que cresce, o que ele leva.
4. **O diretor:** a "ameaça percebida" e a faixa, com a sessão sintética antes e depois e as marcas K e J.
5. **Os hábitos:** os portões, um por vez, cada um com página.
6. **Itens e lenda:** seis verbos, a promessa, as páginas-regra (revisão da raiz, seção 5).
7. **Construções:** as pequenas, uma por versão (revisão da raiz, 6.1).

Antes de todos: a sessão do dono com K e J (alpha32).

---

## 9. Limites

- Nada foi jogado nem ouvido. O som, mais que tudo, só se julga ouvindo.
- Muita fonte sobre jogos é resenha, entrevista curta ou wiki de fã; as que são frágeis estão marcadas. A tese de Leiden tem trinta pessoas.
- A ideia de usar o "mood" do jogo depende de como o 26.2 toca esses sons (nome e categoria do evento de som); não foi conferido no código do jogo.
- A contagem dos baús abertos (5.5) é proposta; o mod hoje não conta.

## Fontes

- Som e medo: Blumstein, Davitian e Kaye (2010), https://pmc.ncbi.nlm.nih.gov/articles/PMC3001365 ; Blumstein, Bryant e Kaye (2012), https://pmc.ncbi.nlm.nih.gov/articles/PMC3440987 ; https://www.livescience.com/10274-scary-movie-scores-mimic-alarm-calls-nature.html
- Yamaoka: https://www.silenthillmemories.net/creators/interviews/2015.10.29_yamaoka_factmag_en.htm , https://www.silenthillmemories.net/creators/interviews/2002.07.16_yamaoka_spelmusik_en.htm e https://www.musicradar.com/artists/rather-than-simply-writing-scary-music-i-wanted-to-express-loneliness-sadness-anxiety-and-the-psychological-aspects-of-fear-we-speak-to-video-game-horror-soundtrack-godfather-akira-yamaoka-about-the-legacy-of-silent-hill
- Alien: Isolation, som: https://www.thesoundarchitect.co.uk/alienisolation/ , https://www.pcgamer.com/the-audio-of-alien-isolation e https://avclub.com/alien-isolation-fills-up-the-quiet-space-that-keeps-re-1798273762
- Alien: Isolation, a IA: https://www.gamedeveloper.com/design/the-perfect-organism-the-ai-of-alien-isolation , https://www.gamedeveloper.com/design/revisiting-the-ai-of-alien-isolation e https://www.escapistmagazine.com/alien-isolations-xenomorph-is-terrifying-even-when-you-understand-how-its-ai-cheats/
- Left 4 Dead: https://cdn.fastly.steamstatic.com/apps/valve/2009/ai_systems_of_l4d_mike_booth.pdf e https://developer.valvesoftware.com/wiki/Left_4_Dead_2/Scripting/Director_Scripts
- Hello Neighbor: https://kotaku.com/horror-game-hello-neighbor-is-no-fun-1821199311 , https://gamedeveloper.com/design/designing-a-domestic-hunter-killer-thriller-the-i-hello-neighbor-i-way e https://bit-tech.net/reviews/gaming/pc/hello-neighbor-review/1/
- Sala segura: https://www.pcgamer.com/the-art-of-crafting-the-perfect-videogame-safe-room , https://filmstories.co.uk/features/resident-evil-save-rooms-kept-us-safe-from-the-stresses-of-survival-horror/ e https://www.lacedrecords.com/blogs/blog/vgm-subgenres-the-anxious-calm-of-resident-evil-save-room-music
- Dredge: https://casualgameguides.com/walkthroughs/dredge/night-panic-aberrations-explained
- Lethal Company: https://pcgamer.com/lethal-company-is-a-viral-hit-in-no-small-part-thanks-to-all-the-intense-shouting e https://www.windowscentral.com/gaming/pc-gaming/this-viral-lethal-company-clip-perfectly-illustrates-why-this-pc-game-is-blowing-up-right-now
- Phasmophobia: https://www.pcgamer.com/uk/phasmophobia-is-the-best-ghost-game-ever-made/ e https://gamespot.com/articles/phasmophobia-guide-general-ghost-hunting-tips/1100-6483649/
- P.T.: https://en.wikipedia.org/wiki/P.T._(video_game) e https://www.itechguides.com/p-t-explained-how-its-looping-hallway-puzzle-works/
- Local 58: https://en.wikipedia.org/wiki/Local_58 e https://www.dreadcentral.com/news/264918/wanna-see-something-really-scary-local-58-contingency-emergency-broadcast/
- Herobrine: https://www.pcgamer.com/minecraft-herobrine-story-creepypasta-explained e https://knowyourmeme.com/memes/herobrine
- Espaços liminares: https://www.mentalfloss.com/science/psychology/why-are-liminal-spaces-creepy , https://www.iflscience.com/backrooms-plays-on-our-fear-of-liminal-spaces-heres-why-they-freak-us-the-hell-out-84116 e https://thereader.mitpress.mit.edu/backrooms-and-the-rise-of-the-institutional-gothic/
- O som de caverna do Minecraft: https://breezewiki.discard.no/minecraft/wiki/Ambience , https://learn.microsoft.com/en-us/minecraft/creator/reference/content/clientbiomesreference/examples/components/minecraftclientbiomes_ambient_sounds e https://feedback.minecraft.net/hc/en-us/community/posts/4410568597517-Mood-Revamp
- Áudio direcional: https://bugs.mojang.com/browse/MC-266756 e https://bugs.mojang.com/browse/MC-273086
- Repetição e medo (estudos pequenos): https://theses.liacs.nl/pdf/20152016-KockesenG.pdf
