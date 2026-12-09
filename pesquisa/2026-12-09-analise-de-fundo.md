# Sussurros — análise de fundo do projeto (SPOILERS)

> **Spoiler de tudo.** Este arquivo explica o que o mod faz por dentro. O `CLAUDE.md` diz que o dono pediu, em 08/10/2026, para não saber o que o mod faz. Se quem vai ler é o dono e ele ainda quer jogar sem saber, pare aqui.

Escrita em 09/12/2026, sobre a `main` em `f0f38c3` (0.9.0-alpha31).

**O que foi lido.** Toda a documentação (`DESIGN-SPOILERS.md` inteiro, `PESQUISA-E-ANALISE.md`, `pesquisa/2026-10-11-sessao-e-interacoes.md`, `ROADMAP.md`, `ARQUITETURA.md`, `CLAUDE.md`, `VERSAO-ATUAL.md`, `DIVIDAS-DESIGN.md`) e o código central: o laço de cada segundo e a seleção do `Diretor`, os enums de eventos, presságios e perturbações, o modelo da criatura, os textos do jogo.

**O que foi verificado.** O CI do GitHub na `main` (execução 47327507361, 04/12/2026): build verde, **112 testes de servidor passando**, job de fotos do cliente verde. O relatório da sessão sintética da alpha31 (job `sessao`, 145007373449).

**O que não foi feito.** Não joguei, não ouvi nenhum som, não compilei localmente (a máquina tem Java 8; o mod pede 25). Os logs das sessões do dono não estão no repositório: os números delas vêm dos resumos escritos nos documentos. O que é opinião minha está marcado como tal.

---

## 1. Veredito em uma página

**O cérebro é excelente, o que chega à tela não está à altura dele.**

A engenharia está muito acima da média de mods de terror: testes de servidor com jogadores de mentira, fotos automáticas do cliente, sessão sintética de uma hora, um analisador de log com alertas, terreno do mundo real exportado para teste. Nenhum dos mods de referência que o próprio repositório estudou (From The Fog, Cave Dweller, Man From The Fog, Him) tem nada perto disso. O Diretor, com ritmo, trégua, memória de lugares e leitura de reação, é a ideia mais original do mod dentro do Minecraft.

O problema está na experiência, e os números das sessões de verdade mostram isso:

| Sessão | O que aconteceu |
|---|---|
| 09/10 (alpha12), 55 min | **nenhuma** aparição da criatura; "o jogo parecia parado" |
| 10–11/10 (alpha16), 1 h | a criatura ficou **2 segundos** na tela, somados |
| 11/10 tarde (alpha17), 1h30 | **90 tochas empalidecidas** em 90 min; **zero** usos de item com o inventário cheio deles; a irmã: "cadê o bicho?"; o Diretor quis mostrar a criatura 8 vezes e conseguiu 3 |
| 11/10 | o dono confundiu o Véu com a dimensão ("a dimensão é isso?"); pela conta de quem programa, viu **metade** do conteúdo |
| 18/10 | "ele não corre tanto, parece meio travado até agir" |
| fim de novembro | o dono e um amigo: "demorou pra acontecer", "fica muito vazio entre esses espaços" |

Três teses explicam quase tudo isso:

1. **O mod é uma simulação que *permite* terror, e não uma estrutura que *entrega* terror.** São uns vinte e cinco sistemas, cada um com seu relógio e seus portões. O momento forte só acontece quando muitos portões se alinham (fase, escuro, saldo, respiro, obsessão, nenhuma cena, lugar válido, primeiro contato feito). Cada vez que isso falhou numa sessão, a resposta foi uma garantia nova parafusada por cima: `PrimeiroContato`, `Cota`, `PlanoB`, `Lacuna`, a dívida do subsolo. É sinal de que a estrutura precisa ser invertida (seção 7.2).
2. **A ideia mais forte do mod nunca chega ao fim.** O diário diz "ele quer saber como é ser eu"; os sussurros dizem "falta pouco para eu ser você". O mod imita o jogador (o eco da ação, os passos dele repetidos, o chat devolvido, a porta aberta "do jeito que eu abro", a casa copiada no Avesso). Mas o desfecho, ele *virar* você, só existe como comando de teste (`/sussurros teste sosia`, `Experimentos.java:182`). A promessa central não tem clímax.
3. **Medo é expectativa que às vezes se cumpre, e aqui quase nunca se cumpre.** Na sessão de 10/10, "nenhum sinal com lugar foi seguido de algo naquele lugar (0 de 4)". Sinal sem consequência ensina o jogador a ignorar sinal. Somado às regras "nunca matar, nunca estragar", o que está em jogo fica pequeno demais, e o vazio pesa.

A boa notícia: quase tudo que falta já existe em pedaços no código. Lapidar aqui é mais **cortar, ligar e ordenar** do que acrescentar.

---

## 2. Originalidade: o que é seu e o que é do gênero

| Elemento | Parentes conhecidos | Avaliação |
|---|---|---|
| Diretor que mede reação e aprende | diretor de Left 4 Dead, "menace gauge" de Alien: Isolation; no Minecraft, só Don't Let It Learn chega perto | **Original no Minecraft.** Mas o que aprende por peso quase não se percebe (seção 4.2) |
| Rastro, eco da ação, porta de sempre, passos que ecoam | nenhum mod estudado faz isso desse jeito | **O mais forte do mod.** É aprendizado que o jogador *vê*: "ele usou o caminho por onde eu vim" |
| Avesso: sua casa copiada, apagada, com erros que crescem a cada visita | o *unheimlich* de Freud (o familiar que ficou estranho); o corredor de P.T. que se repete com variação | **Muito bom.** Talvez a melhor imagem do mod |
| Alguém esteve aqui (tochas na caverna que você não acendeu, bancada perto de casa) | o *eerie* de Mark Fisher: algo onde não deveria haver nada | **Excelente.** Barato, persistente, ambíguo |
| O boneco que se aproxima da cama a cada noite | Weeping Angels, It Follows, o espantalho | **Bom e muito legível.** É o único que o jogador acompanha de um dia para o outro |
| Casa do Vigia | narrativa por ambiente (Gone Home, Dear Esther) | **Bom.** Conta sem texto |
| A Conta (dívida escondida dos itens) | a "maldição" de Phasmophobia; o preço do Bunker | **Ideia original, entrega fraca**: escondida, cruzada entre itens, lida como ruído em 09/10 |
| A criatura: alta, magra, braços longos, olhos pálidos (`HospedeModel.java:13`) | Slender Man, Man From The Fog, The Hollow, Long Horse | **Genérica.** É o elemento menos original do mod |
| Caixa de música, cantiga em lá menor | o clichê mais gasto do terror | Clichê, mas o uso é original: ele *aprende* a sua cantiga |
| Sussurros em texto no chat (`en_us.json:23-32`) | todo mod de Herobrine | **Fraco.** "Não olhe para trás", "você não está sozinho": frases que qualquer jogador já leu |
| O baralho de cartas | sacos embaralhados de roguelike | Útil para variar, mas redundante com o Diretor (adianta o que ele já faz) |
| Língua pt-BR de propósito | — | **Oportunidade desperdiçada.** O mod fala português e não tem nada de brasileiro (seção 7.6) |

Resumo: a parte original está no **o que ele faz com a sua vida no mundo** (caminho, porta, casa, cama, caverna, a sua luz). A parte genérica está na **cara da criatura** e nas **palavras dela**.

---

## 3. Medo de fato: o que funciona e por quê

### 3.1 Terror precisa de uma ameaça crível

A distinção clássica (Ann Radcliffe): *terror* é a expectativa, *horror* é o encontro. O Sussurros aposta quase tudo no terror, e está certo, mas o terror só se sustenta enquanto o jogador acredita que o encontro pode vir. Isso pede que o encontro venha **de vez em quando, e de forma inconfundível**. Duas sessões com 0 e 2 segundos de criatura por hora gastaram essa crença. O "cadê o bicho?" é exatamente isso.

A própria pesquisa do repositório já tinha a lição ("raro, mas com prova de vida", lição 2 da seção 17 de `PESQUISA-E-ANALISE.md`). A crítica mais votada ao Don't Let It Learn ("o que ele faz além de olhar?", 280 pontos) é a mesma queixa. Sussurros corre o mesmo risco.

### 3.2 Preparação e consequência

Hitchcock: a bomba debaixo da mesa só dá suspense se o público sabe que ela existe, e só continua funcionando se às vezes explode. Um passo atrás de você que nunca leva a nada vira barulho de fundo em meia hora. O mod tem os ingredientes da consequência (pegadas de cinza, vestígios, porta aberta, marca no chão), mas eles saem soltos, por sorteio próprio, e não **no lugar do sinal**. A proposta de "paradeiro" de 10/10 está certa e nunca foi feita (seção 7.3).

### 3.3 Acostumar

O cérebro se acostuma com estímulo repetido e se sensibiliza com estímulo que varia e cresce. Noventa chamas pálidas em noventa minutos é o caso de livro. A alpha18 espaçou as chamas e a alpha22 criou as regras de família, mas **só no subsolo** (`Familias`). Na superfície o risco continua: quase tudo que o Diretor sorteia lá é som.

### 3.4 O que está em jogo

"Nunca matar, nunca estragar a construção" é uma ótima regra para não irritar, e foi pedida. Mas, sem nada em jogo, o jogador relaxa. O próprio levantamento do repositório diz que "quase morrer marca mais que morrer". E em 18/10 o dono abriu a porta: "é pra perturbar o jogador mesmo". Há como subir o que está em jogo sem quebrar as regras (seção 7.10).

### 3.5 O *eerie* como régua (Mark Fisher)

Fisher separa o *weird* (uma presença que não pertence) do *eerie* (algo onde não deveria haver nada, ou nada onde deveria haver algo, com a pergunta "quem fez isso?"). As melhores coisas do Sussurros são todas *eerie*:

- algo onde não devia haver nada: as tochas que você não pôs, a bancada perto de casa, o boneco que avançou, as pegadas de cinza, o eco da sua própria picareta;
- nada onde devia haver algo: o Véu que some com os bichos, a casa do Avesso sem luz e com parede faltando, o mundo que emudece.

As mais fracas são intrusões sem referente: o texto no chat, a tocha que muda de cor pela enésima vez. **Régua prática para qualquer coisa nova: ela deixa uma pergunta "quem fez isso?" que o jogador pode ir conferir?**

### 3.6 A criatura vista

A exposição medida é baixíssima: 2 s por hora numa sessão real; de 3 a 6 s por hora nas sintéticas da alpha31, contra os 20 a 30 s que a revisão externa propunha (o jogador de mentira nunca mira, então a sintética subestima). O "será que eu vi?" é a regra certa para as primeiras horas. Mas sem escalada para "eu vi, e ele me viu também", a regra vira ausência. A saída andando (alpha17) é o começo certo; a inclinação de cabeça (`FICA`) ficou para depois e vale muito pelo custo.

---

## 4. Os sistemas: o mapa e onde eles travam

### 4.1 O tamanho

- **33 eventos** do Diretor, **8 presságios**, **11 perturbações**, **5 cenas**, **12 cartas**.
- **12 itens de uso** (página, olho, cinza, vela, sino, fio, isca, caixa, ossos, caderno, lampião, tigela) e a linha de cinza.
- 3 estruturas pequenas, a soleira, o boneco, a casa do vigia, o que fica na caverna e perto da casa, e uma dimensão.
- **Pelo menos dez números escondidos por jogador**: inquietação, pressão, obsessão, vulnerabilidade, ousadia, afronta, conta, saldo do Diretor, saldo do ambiente, pesos longos e curtos por evento e por categoria, seis traços de perfil.
- O `Diretor.java` tem 5.147 linhas; a refatoração foi suspensa; o `CLAUDE.md` tem 48 "armadilhas do código" (fora as regras de teste) que quem programa precisa lembrar.

### 4.2 Onde travam

**a) Portões que se multiplicam viram vazio.** O pico das fases avançadas (`Diretor.java:1147-1162`) só começa com tudo isto ao mesmo tempo: fase 3 ou mais, obsessão 60 ou mais, vulnerabilidade 60 ou mais (na prática, escuro + sozinho + longe de casa), pressão abaixo de 60, descanso cumprido, nenhuma criatura e nenhuma das cinco cenas. E o estado que o antecede (`ESCALANDO`) expira em 15 minutos (`no > 900`, linha 1149). Se o jogador está de dia nesses 15 minutos, tudo volta ao começo. A conferência de 17/10 achou isso, escreveu que é a trava, e não mexeu ("não mexer no Diretor até o dono jogar o marco"). **É a explicação mais provável do "demorou pra acontecer".** Funcionalmente é um defeito de desenho: o momento mais forte do mod depende de sorte de horário.

**b) O aprendizado por peso não se percebe.** Cada evento sorteado passa por uns quatorze multiplicadores (`Diretor.java:1413-1485`): peso longo, peso longo da categoria, curto, curto da categoria, anti-repetição, perfil, contexto, aversão a sequência, interesse, "já testado", afronta, desfeita da oferenda, intensidade-alvo, teto de categoria. Com 14 a 36 eventos do Diretor por hora, uma mudança de 25% num peso é estatisticamente invisível para quem joga. E num log antigo (08/10), 14 de 22 leituras de reação deram confiança zero. **O "ele aprende" que o jogador sente vem quase todo do aprendizado espacial** (rastro, porta, casa, caverna), não dos pesos. Esse é um ponto de opinião, mas forte: os pesos custam muita complexidade e devolvem pouco que se veja.

**c) A inquietação vira liga-desliga.** No subsolo escuro ela sobe 4 por segundo (`Diretor.java:780-795`) e satura (200) em menos de um minuto. Com ela acima de 100, o relógio das fases corre em dobro (linha 847). Na prática ela é só "está no escuro?" e acelera as fases de quem minera (a fase 3 veio aos 39 min no log de 08/10, contra 55 no desenho).

**d) As garantias são remendos.** `PrimeiroContato` (a criatura não aparecia), `Cota` (ele não era visto), `PlanoB` (a preparação terminava em nada), `Lacuna` (silêncio longo demais), a dívida das famílias no subsolo (repetição). Cada uma resolve um sintoma, e cada uma acrescenta um relógio e uma regra de convivência com os outros. É o padrão "acreção": o sistema cresce por camadas de compensação. A seção 7.2 propõe inverter isso.

**e) As regras de convivência dependem de memória, não do compilador.** Toda saída nova precisa lembrar de passar pela `Atencao`, registrar a família, chamar `logarFaltaDeLugar`, depois o `PlanoB`, marcar a lacuna, tocar só para o alvo, não usar o sorteio do mundo. Com duas IAs mexendo no repositório, isso vai quebrar. A seção 7.12 propõe um único caminho de saída que faça isso por construção.

---

## 5. Eventos e itens: funcionam? são bons?

### 5.1 Funcionam

Nas regras, sim, e isso está provado melhor do que em quase qualquer mod: a `main` está verde com 112 testes de servidor, testes JUnit e fotos do cliente. A única falha recente da `main` (18/10, alpha29) é a intermitente da caçada que o `CLAUDE.md` já descreve. O analisador e os testes pegaram defeitos de verdade (o capim que impedia toda procura de lugar até a alpha17, a criatura parada fora da distância de simulação, a tocha quebrada de verdade).

O que não está provado por ninguém, e o próprio repositório admite: **se os sons soam bem** (são sintetizados, "medidos, nunca ouvidos por quem os fez"), **se as aparições leem como alguém ou como um boneco**, e **se dá medo**. Essa é a parte que importa e é a que tem menos instrumento (seção 7.11).

Sessão sintética da alpha31 (uma hora cada):

| Jogador | Saídas por hora | Manifestações por hora | Exposição na tela |
|---|---|---|---|
| começa na fase 2 | 36,2 | 13,1 | 4 s |
| fase 4 | 54,2 | 12,0 | 3 s |
| mundo novo | 33,2 | 12,1 | 6 s |

Ou seja: **quantidade não é mais o problema.** Uma saída a cada minuto e pouco é muito. O próprio `DESIGN-SPOILERS.md` desconfia disso no fim: "se o vazio que ele sentia era de quantidade ou de força". A minha leitura: é de força e de legibilidade.

### 5.2 São bons? (opinião, por grupo)

**Fortes, manter e dar mais palco:** eco da ação, passos que ecoam, seguidor no rastro, pegadas, a porta de sempre, a batida, o vulto distante, a janela, "ele voltou com você", o túnel, o falso aviso de caçada, o Véu (quando não vem vazio), alguém esteve aqui, o boneco, o Avesso, a caçada com as regras claras (só anda quando não é olhado, ouve você, não entra na vela).

**Médios, dependem de como saem:** passos e passo único (risco de serem lidos como mob do jogo), sinal, neblina, vigia (é efeito de tela), animais olhando, as variações de tocha.

**Fracos ou gastos:** os sussurros em texto no chat; as chamas pálidas na frequência antiga; o excesso de coisas que mexem em tocha (piscar, migrar, aparecer, vermelha, cair, empalidecer: seis variações do mesmo objeto). Tocha é o objeto que o jogador mais vê, então é onde o truque gasta mais rápido.

### 5.3 Itens: são demais e se sobrepõem

Doze itens para um mod cuja própria pesquisa concluiu "não virar jogo de progressão; os itens ficam pequenos e sem vitória" (lição 7). E o resultado bate com isso: o dono usou três, lembrou de três ("linha proteção? rádio pra acalmar? osso alguns formatos indicam algo?"), e passou uma hora e meia sem usar nenhum.

O maior problema é a sobreposição. **Cinco itens respondem à mesma pergunta, "onde ele está?"**: o Olho (procura), o Sino (pergunta), o Fio (confirma), o Lampião (sinaliza) e os Ossos no desfecho "apontam". Mais a Isca (chama) e a Caixa (atrai na caçada).

O melhor desenho entre eles é o **Lampião**: passivo, preso a um objeto do mundo, ambíguo (inquieto, frio, apagado), sem botão. É a lição a seguir para o resto: **indicador passivo e no mundo vale mais que botão.**

---

## 6. Comparação com mods e jogos de destaque

### 6.1 Mods de Minecraft (os de código aberto marcados)

| Mod | O que faz bem | O que o Sussurros já tem | O que vale copiar a ideia |
|---|---|---|---|
| **From The Fog** (datapack, código aberto, CC BY-NC-SA) | aparições distantes, curtas e frequentes; eventos físicos muito raros; som de sumiço só metade das vezes | quase tudo isso, com mais critério | a proporção: **muito vislumbre barato, pouquíssimo evento caro** |
| **Man From The Fog Reimagined** (GPL-3.0) | olhar é uma aposta: olhado 4 s, ele some, persegue ou foge | a caçada congela quando olhado | o olhar com **desfecho incerto** fora da caçada |
| **Cave Dweller** (MIT; port Fabric do Thiov) | som antes, estalar o pescoço, rastejar até o esconderijo | a caçada de quatro, o aviso no vão | o *esconderijo violado*: o relato mais assustador citado pela pesquisa |
| **Him** (CC-BY-4.0, ~2.000 linhas) | pouco código, efeito direto | muito mais sistema | o lembrete de que **2 mil linhas assustam** |
| **Eyes in the Darkness** (BSD-3) | olhos no breu, teste de olhar preciso | os olhos pálidos opcionais | olhos como única coisa visível no escuro total |
| **Don't Let It Learn** (fechado) | "ele te estuda"; não mata | o Diretor faz muito mais | a crítica: **"o que ele faz além de olhar?"** |
| **The One Who Will Arrive** (fechado) | nasce com o mundo, observa da janela, escala quando você entra no primeiro abrigo | a janela, a volta para casa | a escalada amarrada a **marcos da vida do jogador** (primeiro abrigo), e não a relógio |
| **The Broken Script** (fechado) | quarta parede; "o mais intenso é antes da perseguição" | o falso aviso | a crítica à versão 2.0: **dimensões e chefes deixaram de dar medo** |

### 6.2 Fora do Minecraft

- **Alien: Isolation:** o aprendizado que funciona é o *legível*: depois que você usa muito o armário, o alien passa a olhar dentro dos armários. O jogador vê a consequência do próprio hábito. É o modelo para a seção 7.4.
- **Phasmophobia:** a caçada tem regras claras e sinais claros (luzes piscando, voz), e por isso dá para aprender e temer. O Sussurros acertou isso na caçada.
- **Amnesia: The Bunker:** o barulho que o jogador faz chama a ameaça. A caçada daqui já ouve; a assombração fora dela, quase não.
- **No, I'm Not a Human** (2025): um jogo inteiro sobre decidir quem você deixa entrar em casa. É o tema do "Hóspede" levado a sério. Crítica comum: repetitivo depois da primeira hora.
- **That's Not My Neighbor** e **The Mandela Catalogue:** o terror do *sósia*, alguém que parece você ou alguém que você conhece. É o clímax que falta (seção 7.5).
- **P.T. e Silent Hill:** o mesmo lugar, repetido, um pouco mais errado a cada volta. É o que o Avesso já faz; vale fazer mais disso.

---

## 7. Proposta de lapidação

Em ordem de conceito para detalhe. Cada item diz o que reaproveita.

### 7.1 A tese em uma frase

Antes de qualquer número: **"Um hóspede que você deixou entrar está aprendendo a ser você."** Tudo o que entra ou fica é julgado por ela.

- Reforça a tese: eco da ação, passos que ecoam, porta de sempre, Avesso, tochas na luz que *você* usa, chat devolvido, a caixa que ele aprende.
- Não reforça e precisa de motivo para ficar: os ossos de adivinhar, o baralho como sistema à parte, as seis variações de tocha, a maioria dos detectores.

### 7.2 A noite como episódio

O Minecraft já tem um ritmo que todo jogador sente: o dia e a noite (20 minutos). Hoje cada sistema tem o seu relógio e o drama sai quando eles se alinham. A proposta é inverter: **um plano por noite, com momentos obrigatórios, que os sistemas existentes preenchem.**

| Momento | Quando | Intenção | Quem preenche (já existe) |
|---|---|---|---|
| Manhã | ao acordar ou nascer do sol | **a prova**: o que mudou enquanto ele dormia | boneco, alguém esteve aqui, pegadas, linha gasta, presente |
| Tarde | dia | sinais leves e distantes | vulto, presságios |
| Anoitecer | 12h–13h do jogo | **sinais com lugar** | passos, eco da ação, porta, seguidor |
| Noite | — | escalada até **um pico garantido** | presença, janela, túnel, ameaça, caçada |
| Depois do pico | — | **vazio escolhido**, mudo de verdade | o recuo que já existe |

- O pico deixa de depender de sorte de horário: **o pico é da noite** (resolve o defeito 4.2a). De dia, o plano é de provas e de longe.
- `Lacuna`, `Cota` e `PlanoB` viram consequência do plano, e não remendos: o plano já tem um momento para o corpo, outro para a prova, e um substituto para cada um.
- O Diretor continua escolhendo **como** (qual evento, onde, com qual aprendizado). O plano garante **que**.
- Fases continuam existindo, mas mudam o repertório do plano, não a existência dos momentos.
- Risco: virar previsível ("toda noite tem pico"). Resposta: a carta vazia do baralho vale para a noite inteira (uma noite em quatro, a escalada é um blefe), e a intensidade do pico varia.

### 7.3 Toda pergunta tem resposta, às vezes

Regra simples: **de cada três sinais com lugar (passos, porta, eco, batida), um deixa algo naquele lugar em até dois minutos** (pegada de cinza, porta entreaberta, item caído, terra revirada, um baú com a tampa batida). Os outros dois não deixam nada, de propósito. O analisador já mede "sinais seguidos de algo ali". Reaproveita: `Vestigios`, `PEGADAS`, `Miragem`, `AlteracoesTemporarias`, `Caverna` (a tampa).

### 7.4 Aprendizado que se vê

Trocar parte do aprendizado por peso (invisível) por **adaptações que o jogador consegue nomear**, no estilo do armário do Alien:

- você sempre volta pela mesma porta: numa noite, ele está parado do lado de fora **dela**;
- você sempre ilumina o mesmo corredor: a tocha do meio aparece apagada;
- você sempre dorme na mesma cama: o boneco vem na direção da cama (já é assim);
- você sempre foge para longe na caçada: ele passa a cortar caminho (já é assim, nos saltos);
- você sempre mina em linha reta: ouve uma picareta no fim do túnel, adiante de você.

Uma frase do diário, entregue depois de vivido, nomeia o hábito ("ele sabe que eu sempre volto pelo norte"). Os pesos podem continuar, mas deixam de ser a promessa principal.

### 7.5 O clímax que falta: o sósia

A tecnologia já está provada: `Experimentos.sosia` cria um manequim do jogo com a pele do jogador, sem o rótulo do nome. Falta a história:

| Fase | Ele copia | Exemplo |
|---|---|---|
| 1–2 | os seus sons | passos, picareta, porta (já existe) |
| 3 | os seus lugares | tochas no seu padrão, uma galeria igual à sua (já existe em parte) |
| 4 | **você** | ao longe, alguém com a sua pele, de costas, parado na sua porta; no Avesso, alguém dormindo na sua cama |

Entre amigos é ainda mais forte: **um amigo vê "você" onde você não está** (a pesquisa de amigos de 08/10 já tem a ideia). É o desfecho de "falta pouco para eu ser você".

### 7.6 Identidade brasileira: folclore como gramática, não como fantasia

O mod fala português de propósito e não tem nada do Brasil. O folclore daqui tem exatamente as regras que o mod já usa, e o jogador brasileiro já sabe os verbos sem tutorial:

| Do folclore | O que já existe no mod |
|---|---|
| **Encosto**: o espírito que se encosta em alguém e o acompanha até em casa | "Ele voltou com você", o Hóspede preso a um jogador |
| **Matinta Perera**: o assobio de noite em volta da casa; quem ouve promete tabaco; de manhã alguém vem cobrar; quem não cumpre não dorme | a cantiga assobiada, a tigela de oferenda, a "desfeita" quando falta a oferenda |
| **Sal grosso na soleira** | a linha de cinza na porta |
| **Vela de sete dias** | a vela pálida |
| "**Vi uma visagem**" (aparição, no Norte) | o "será que eu vi?" |
| "**Não responda se te chamarem pelo nome de noite**" | o chat devolvido, a voz |
| **Pisadeira**: quem dorme de barriga cheia é pisado no peito | um evento ao deitar depois de comer |

Ganhos: originalidade imediata; o jogador entende para que serve o sal na porta sem ler nada (resolve parte do "não usei os itens"). Cuidado: usar as **regras** do folclore, e não fantasiar o Hóspede de Saci. Ele continua sendo ele.

### 7.7 O diário como regras

O formato "regras" (lista de instruções de quem sobreviveu, algumas erradas) virou um subgênero forte de terror na internet. Algumas páginas do diário poderiam ser regras: "se a chama ficar fria, não olhe para trás"; "não responda ao assobio"; "a página 12 mente". Duas vantagens que tocam direto nas queixas:

- **dá verbos** ao jogador sem tutorial;
- **enche o vazio sem gastar saída nenhuma**: quem segue uma regra fica tenso mesmo quando nada acontece. É medo sem custo de atenção.

### 7.8 Cortar

Candidatos (opinião; cada um merece uma decisão):

- **Itens:** de doze para uns cinco, cada um com um verbo que não se repete. Exemplo: vela (proteger), linha de sal ou cinza (barrar), lampião (sentir), tigela (pactuar), caixa (atrair). Olho, sino, fio, isca e ossos se fundem neles ou saem. O caderno e a página ficam como leitura.
- **A Conta** passa a aparecer **no próprio item**, como estado visível: a vela pinga escura, o sino racha, o lampião fuma. Sem número escondido cruzando itens.
- **Variações de tocha:** ficar com duas ou três.
- **Sussurros em texto:** trocar por voz (já há gravações livres) ou por algo escrito no mundo (placa, livro), ou tirar.
- **O baralho** pode virar só a ordem do plano da noite (7.2), e não um sistema próprio.

### 7.9 A cara da criatura

Barato e com muito retorno:

- **a cabeça que acompanha** o jogador devagar enquanto ele está parado (a saída `FICA`, planejada e não feita);
- **pedaços de você** nele a cada fase (a cor da sua armadura, um item seu na mão, a sua pele no fim, que liga com 7.5);
- uma postura emprestada do jogador (abaixado quando você se abaixa).

### 7.10 Subir o que está em jogo sem quebrar as regras

Tudo reversível ou por miragem, dentro do "nunca matar, nunca estragar":

- **Bichos de estimação:** o lobo que não entra num cômodo, o gato que bufa para o nada, o cavalo que amanhece a cem blocos virado para uma parede. Apego é o que está em jogo mais barato do Minecraft.
- **A casa por dentro:** o baú aparece vazio (miragem) até você olhar para o outro lado; a cama aparece um bloco fora do lugar; a placa diz a última coisa que você escreveu no chat.
- **O esconderijo violado** (o relato mais assustador da pesquisa): o lugar onde você se trancou não é seguro uma vez.

### 7.11 Medir o medo, não a saída

O analisador mede o que sai. Ninguém mede o que assusta. Proposta barata: **uma tecla no cliente** ("isso me assustou") e outra ("tá parado"), que só escrevem uma linha no log com a hora. O analisador cruza com o que aconteceu nos 30 segundos antes. Em duas sessões já dá para saber o que funciona. E, se possível, gravar a tela com o microfone ligado numa sessão: a reação em voz alta diz mais que qualquer linha de log.

### 7.12 Engenharia que segura o resto

- **Um caminho só de saída** (por exemplo, `Saida.emitir(...)`): toda coisa que o mod empurra para o jogador passa por ali, e ali se gasta atenção, se registra a família, se marca a lacuna, se escreve o log e se toca só para o alvo. As regras deixam de depender de memória.
- Juntar números que medem quase a mesma coisa: inquietação, pressão e vulnerabilidade podem virar "tensão do momento"; obsessão continua sendo o arco longo.
- Retomar a divisão do `Diretor`.

### 7.13 Quem é o designer

O projeto tem uma regra difícil: o dono não pode saber o que o mod faz. Com isso, as decisões de desenho são tomadas por quem programa, em resposta a frases curtas depois de cada sessão. É assim que se chega a remendo sobre remendo: cada queixa vira um sistema. Para lapidar desde os conceitos, **alguém precisa conhecer o mod inteiro e decidir o que ele é**. Uma saída: quem decide passa a ler os spoilers e vira o designer; os amigos que nunca jogaram viram os testadores às cegas.

---

## 8. Ordem sugerida

**Passo 1. Fazer o que existe chegar (uma ou duas versões, nada novo para achar).**

- O pico deixa de expirar de dia: ou `ESCALANDO` não expira enquanto é dia, ou a ameaça espera a noite de forma explícita.
- A regra "um em três sinais deixa algo no lugar" (7.3).
- As duas teclas de medo (7.11).
- Uma sessão do dono ou de um amigo às cegas.

**Passo 2. Ordenar e cortar.**

- O esqueleto do plano da noite (7.2) com o conteúdo de hoje.
- Itens fundidos e com o preço visível no próprio item (7.8).
- Páginas-regra no diário (7.7) e a camada de folclore nos itens que ficam (7.6).

**Passo 3. O clímax.**

- O sósia como fase 4 (7.5) e a criatura com pedaços do jogador (7.9).
- Aprendizado legível (7.4) no lugar de parte dos pesos.

---

## 9. O que eu deixaria como está

- As três regras de ouro: nunca alto, nunca matar, nunca estragar a construção.
- A caçada como está depois da alpha29 (regras claras, aviso, saídas honestas). Ela é a parte mais madura do mod.
- O "som só para o alvo" e a miragem como ferramenta padrão.
- O Avesso, o boneco, a casa do vigia, o que fica na caverna.
- Os testes e o analisador. Eles são a razão de dar para fazer tudo acima com segurança.

---

## 10. Limites desta análise

- Ninguém jogou para escrever isto. As opiniões sobre o que é forte ou fraco vêm do desenho, do código e das frases do dono registradas nos documentos.
- Os logs das sessões do dono não estão no repositório; os números delas vêm dos resumos.
- A sessão sintética não mira nem ouve: ela mede quantidade, não percepção.
- A pesquisa de mods de 08/10 que está no repositório foi usada como base e não foi refeita; a desta vez acrescentou poucas fontes, listadas abaixo.

## Fontes desta vez

- Mark Fisher, *The Weird and the Eerie*, resenha de Eugene Thacker: https://conversations.e-flux.com/t/eugene-thacker-on-mark-fishers-the-weird-and-the-eerie/6743
- Matinta Perera: https://www.portalsaofrancisco.com.br/folclore/matinta-perera
- *No, I'm Not a Human*: https://store.steampowered.com/app/3180070/No_Im_not_a_Human/ e https://gamingtrend.com/reviews/no-im-not-a-human-review-are-you-alone/
- Cave Dweller, port Fabric (MIT): https://github.com/Thiov/cave_dweller-fabric
- Listas de mods de terror atuais: https://blog.curseforge.com/top-minecraft-horror-mods/ e https://www.gameserverkings.com/knowledge-base/minecraft/best-horror-mods/
- CI do Sussurros: https://github.com/lourencoesilvanatan-jpg/sussurros/actions/runs/47327507361
