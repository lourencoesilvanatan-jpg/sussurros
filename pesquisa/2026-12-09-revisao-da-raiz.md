# Sussurros: revisão da raiz (SPOILERS)

> **Spoiler de tudo.** Este arquivo discute o que o mod faz e o que poderia passar a fazer. O dono pediu, em 08/10/2026, para não saber. Se quem vai ler é o dono e ele ainda quer jogar às cegas, leia só a seção 8 ("O que só o dono decide"), que foi escrita para ele.

Escrita em 09/12/2026, sobre a `main` em `96ebd01` (0.9.0-alpha32). O dono pediu para "rever desde os inícios os conceitos, ideias e principais regras", pesquisar se eles fazem sentido para o terror, e ver quais sistemas, itens e construções fazem sentido.

**Como este arquivo se liga ao de hoje cedo.** A `pesquisa/2026-12-09-analise-de-fundo.md` olhou o mod **como ele está** (o que funciona, onde trava, o que cortar) e virou a alpha32. Este olha **as ideias de onde ele saiu**: cada regra fundadora contra o que se sabe de medo, e uma proposta de forma para o mod inteiro (pilares, sistemas, itens, construções). Não repito o diagnóstico de lá. Onde concordo, cito a seção.

**O que foi lido.** O começo do `DESIGN-SPOILERS.md` (o desenho original das fases, da inquietação, do aprendizado e dos itens), as seções da 0.6, da Casa do Vigia, do baralho e da alpha32, o `ROADMAP.md`, o `ARQUITETURA.md`, o `CLAUDE.md` e a análise de fundo. **Pesquisa nova:** o estudo da casa assombrada de Aarhus, o artigo de Carleton sobre medo do desconhecido, as entrevistas de Thomas Grip (Frictional), o Warden do próprio Minecraft, Darkwood, The Forest, e folclore brasileiro (Procissão das Almas, Comadre Fulozinha, Romãozinho, Corpo-Seco, Enigma do Medo). Fontes no fim.

**O que não foi feito.** Ninguém jogou para escrever isto; nada aqui foi medido. É desenho, e as opiniões estão marcadas.

---

## 1. Resposta curta

1. **As ideias de raiz são boas e quase todas têm apoio na pesquisa.** O "será que eu vi?", o terror por expectativa, o silêncio entre os picos, as três regras de ouro e o Diretor que dosa estão do lado certo do que se sabe sobre medo.
2. **Duas ideias de raiz estão erradas, ou meio erradas, e explicam muito do que deu errado depois:**
   - **"Aprender o que assusta e fazer mais disso"** (o aprendizado original: virou a câmera mais de 70°, o evento fica 25% mais provável). O medo que diverte tem forma de U invertido, e o susto repetido acostuma. Um diretor que persegue a maior reação está perseguindo a coisa errada (seção 2.3).
   - **"Esconda as regras do monstro"**. O medo do desconhecido é o mais fundo que existe, mas o monstro que assusta é aquele de que o jogador **consegue montar um modelo na cabeça**. O folclore faz isso há séculos: a assombração vem com regras ("não olhe para trás", "não responda ao assobio"). O que se esconde é a **intenção e a hora**, não a regra (seção 2.6).
3. **Proponho cinco pilares** (seção 3) e **sete sistemas** em que os vinte e cinco de hoje cabem (seção 4). Nenhum é novo do zero: são os de hoje, agrupados por pergunta do jogador e não por mecanismo.
4. **Itens: seis verbos, cada um com uma raiz no folclore** que o jogador brasileiro já entende sem ler (seção 5). O preço deixa de ser uma dívida escondida e vira **promessa**: o que se promete se paga, e a falta se vê no próprio item.
5. **Construções: as melhores do mod são as que fazem uma pergunta e mudam quando você não está olhando** (a Casa do Vigia). Proponho mais quatro nessa linha, todas pequenas, e uma grande: **a casa dele**, uma cópia errada da sua, achada de longe (seção 6).

---

## 2. As ideias fundadoras, uma por uma

O desenho original (topo do `DESIGN-SPOILERS.md`) tinha seis ideias. As regras que vieram depois (as três de ouro, o relance, a caçada, o português) somam mais cinco. Veredito de cada uma: **fica**, **ajusta** ou **repensar**.

| # | Ideia de raiz | Veredito | Por quê, em uma linha |
|---|---|---|---|
| 2.1 | Fases por tempo de jogo (10, 30, 55, 90 min) | **ajusta** | marco de vida assusta mais que relógio |
| 2.2 | Inquietação: escuro, subsolo, noite longe da cama | **fica, simplificada** | é o "momento"; serve como uma leitura só |
| 2.3 | Aprender o que assustou e fazer mais | **repensar** | o medo bom é uma faixa, e o repetido acostuma |
| 2.4 | A criatura some ao ser olhada, fica mais ousada a cada vez | **fica** | é o desconhecido com escada |
| 2.5 | Itens que ajudam e custam | **fica, com outro rosto** | preço escondido não ensina |
| 2.6 | Esconder as regras do monstro | **repensar** | sem modelo na cabeça não há medo que dure |
| 2.7 | Nunca alto, nunca matar, nunca estragar | **fica, com uma emenda** | apoiada pelo U invertido; falta algo em jogo |
| 2.8 | O Avesso (a sua casa, errada) | **fica, rara** | a melhor imagem do mod; dimensões gastam |
| 2.9 | A caçada com regras claras | **fica** | é onde o mod já aplica 2.6 do jeito certo |
| 2.10 | Diário como ensino, depois de vivido | **fica** | e pode virar regra de folclore |
| 2.11 | Em português, sem ser traduzido | **fica, e vai além** | a língua é brasileira; o medo ainda não é |

### 2.1 Fases por relógio

O desenho original sobe de fase por minutos de jogo (a inquietação alta faz o relógio correr em dobro). Duas referências apontam para outro lado:

- **The One Who Will Arrive** (já na pesquisa de 08/10) escala quando você entra no primeiro abrigo.
- **The Forest**: os canibais vão ficando mais agressivos conforme os dias passam, mas o salto grande vem do **contato**: depois do primeiro combate a agressividade vai a outro patamar, e contra construções a outro ainda (números de wiki de fã, não confirmados pelo estúdio). E eles mandam patrulhas em volta da base e põem efígies na praia e na frente dela.

O relógio é cego para a vida do jogador. Proposta: **as fases passam por marcos, e o relógio só garante que não demore demais**. Marcos que o mod já sabe ler: a primeira cama (`Lugares`), a primeira descida abaixo do Y 50, a primeira noite inteira fora de casa, a primeira porta habitual (`Rastro`), o primeiro contato (`PrimeiroContato`). Exemplo: fase 2 na primeira noite dormida na mesma cama; fase 3 na primeira descida funda depois do contato. O relógio vira o teto: se nenhum marco vier em 40 minutos, a fase passa assim mesmo.

Ganho: a escalada fica amarrada ao que o jogador fez, e ele sente "foi depois que eu construí a casa que começou". Isso é aprendizado legível (a análise de fundo, 7.4) de graça.

### 2.2 A inquietação

A análise de fundo (4.2c) mostrou que ela vira liga-desliga: satura em menos de um minuto no subsolo escuro. Somada à pressão e à vulnerabilidade, são três números que querem dizer "o momento está bom para assustar?". A ideia é certa, o número é demais. **Uma leitura só, "o momento"** (escuro, sozinho, longe da luz que ele pôs, noite), sem memória própria. O arco longo fica com a obsessão.

### 2.3 Aprender o que assusta e fazer mais (a ideia que precisa ser repensada)

O aprendizado original: se o jogador virou a câmera mais de 70° ou correu, aquele evento fica 25% mais provável, até quatro vezes. Se não reagiu, 10% menos. Três problemas de raiz:

1. **O medo que diverte tem um ponto ótimo, não um máximo.** O estudo de Aarhus (Andersen e outros, *Psychological Science*, 2020) mediu o batimento de visitantes de uma casa assombrada a cada susto e perguntou quanto cada um assustou e quanto divertiu. Medo e diversão formaram um **U invertido**: a diversão sobe com o medo até um ponto e cai depois dele. O "Goldilocks" do título: nem pouco, nem demais. Um diretor que maximiza reação empurra o jogador para o lado de lá do U.
2. **Virar a câmera mede sobressalto, não medo.** O susto de reflexo (o passo atrás de você) dá a maior reação e é o que mais rápido acostuma. Um aprendizado que premia reação premia o susto barato, e gasta ele.
3. **O peso não se vê.** A análise de fundo (4.2b) já disse: uns quatorze multiplicadores, de 14 a 36 eventos por hora, uma mudança de 25% que ninguém percebe.

**Proposta: o Diretor mira uma faixa e varia; quem aprende é o Hóspede, e de forma que se veja.**

- O Diretor deixa de perguntar "o que deu mais reação?" e passa a perguntar "faz quanto tempo que ele não sente nada, e faz quanto tempo que ele sente demais?". É o que o Left 4 Dead faz: o diretor de lá mede a tensão estimada do jogador e alterna construir, sustentar o pico e relaxar. Não aprende do que ele tem medo.
- A reação continua sendo lida, mas para **variar** (o que deu reação forte entra em descanso, para não gastar) e não para repetir.
- O "ele aprende" fica com o Hóspede e com o espaço: a porta, o caminho, a luz, a cama, o truque que você repete na caçada (os saltos da alpha26 já são isto, e são o melhor exemplo do mod).
- As teclas K e J da alpha32 são exatamente o instrumento para calibrar a faixa. **A regra da marca continua**: a tecla nunca muda o jogo.

### 2.4 O relance, com escada

O artigo de Carleton (*Journal of Anxiety Disorders*, 2016) defende que o medo do desconhecido é o medo fundamental, o que sobra quando se tiram os outros. O relance que some ao ser olhado é o desconhecido em forma de jogo, e o dono pediu que fosse a regra. Fica.

O que falta é a escada que a análise de fundo pediu (3.6): relance, depois ele **fica** (a cabeça que acompanha), depois ele **recua** andando, depois ele **caça**, e no fim **ele é você** (seção 4.2). Cada degrau só uma vez antes de virar repertório.

Um apoio do próprio Minecraft: na criação do Warden, a Mojang testou e jogou fora uma versão "perseguidora" porque, nas palavras relatadas, ficou desajeitada e mais boba que assustadora. É a mesma lição que o `CLAUDE.md` já tem ("de perto, andando, ele parece um boneco"). No corpo de bloco do Minecraft, **o que assusta é parado, longe ou rápido; o que anda devagar perto vira boneco.**

### 2.5 Itens com custo

Ideia boa, com o rosto errado. A Conta escondida, cruzada entre itens, foi lida como ruído (09/10). A análise de fundo já propôs o preço no próprio item (7.8). Vou um passo além na seção 5: **o preço é uma promessa**, um conceito que o jogador brasileiro já carrega pronto (fazer promessa, pagar promessa, e a lenda do Corpo-Seco em que a terra rejeita quem não pagou).

### 2.6 Esconder as regras do monstro (a outra ideia que precisa ser repensada)

A regra de hoje no `CLAUDE.md`: "Esconda as regras do monstro, nunca o que o jogador pode fazer". A segunda metade está certa. A primeira, inteira, está em tensão com duas fontes:

- **Thomas Grip** (diretor criativo da Frictional, de Amnesia e SOMA) diz em várias entrevistas que a pergunta para qualquer criatura é se o jogador consegue montar um modelo mental dela, e que o jogador inventa mais do que o jogo tem. O medo cresce na cabeça, mas precisa de um começo de regra para crescer.
- **O folclore** é exatamente isto. Toda assombração vem com regra: não olhe para trás quando a procissão passa; não aceite a vela; leve o mingau ou ela te assusta; a cruz aparece se você passa correndo diante dela à meia-noite. O medo da lenda vem de saber a regra e não saber se a cumpriu direito.

E o próprio mod já prova isso: **a caçada é a parte mais madura** (análise de fundo, seção 9) **e é a única com regras ditas** (só anda quando não é olhado, ouve, não entra na vela, a página 23 ensina a encarar). O Warden do jogo base é o mesmo caso: a regra (ele ouve vibração) é aprendida rápido, e o medo fica maior por isso, não menor.

**Proposta de regra nova:** *"O jogador pode saber as regras do Hóspede, como se sabe uma lenda: por boato, incompletas, às vezes erradas. O que nunca se sabe é quando, onde e por quê."* Consequências:

- O diário passa a ter páginas-regra (análise de fundo, 7.7), algumas falsas, e a falsa se descobre jogando.
- Cada sistema novo nasce com uma regra que caiba numa frase de vó.
- O "será que eu vi?" continua: saber que ele some quando olhado não diz quando ele vai estar lá.

### 2.7 As três regras de ouro, com uma emenda

- **Nunca alto:** o U invertido de Aarhus dá razão. O pico de diversão fica antes do susto máximo.
- **Nunca matar:** fica. "Quase morrer marca mais que morrer" (pesquisa de 08/10), e a captura da alpha26 já pesa sem matar.
- **Nunca estragar a construção:** fica, mas a análise de fundo (3.4) mostrou que sem nada em jogo o jogador relaxa. A emenda que proponho:

> **Nada se perde sem aviso e sem volta. O que ele leva, ele guarda em algum lugar.**

Isso abre uma família inteira de coisas em jogo sem quebrar a regra: o item que some do baú e aparece na casa dele (seção 6.2); o cavalo que amanhece com a crina trançada, ou a cem blocos, virado para uma parede; o bicho que não volta para o cercado até você ir buscar. É o Saci (que esconde objetos e trança a crina dos cavalos) e a Comadre Fulozinha (que dá nó na crina dos cavalos e assusta quem não leva o mingau dela). Perder **e poder ir buscar** é o tipo de coisa em jogo que cabe num mod que não mata.

### 2.8 O Avesso

Fica, e fica raro. A crítica à versão 2.0 do The Broken Script (pesquisa de 08/10) é que dimensões e chefes deixaram de dar medo: viraram lugar para explorar. O Avesso funciona porque é **a sua casa, errada**, e porque você é levado, não vai. Não deve virar lugar com recurso, mapa ou progresso.

### 2.9 A caçada

Fica como está (a alpha26 e a alpha27 são o marco). Ela é o modelo para o resto: regra dita, aviso antes, saída honesta, e ele aprende o seu truque.

### 2.10 O diário

Fica. Chegar depois de vivido é a decisão certa. A ampliação é o formato regra (2.6), e uma voz: hoje quem escreve é o Vigia; o Vigia pode errar (a linha dele rompeu, ele confiava nela).

### 2.11 O português

O mod fala português do Brasil de propósito, e nada no medo dele é brasileiro. A análise de fundo (7.6) abriu isso; a seção 5 e a seção 6 fecham com itens e construções. O cuidado da análise continua: **a gramática do folclore, não a fantasia**. O Hóspede não vira Saci nem Corpo-Seco. Ele é uma coisa sem nome que **segue as regras** que esses seres seguem, e por isso o jogador as reconhece.

Uma referência de mercado: *Enigma do Medo* (Cellbit e Dumativa, 2024), que saiu do RPG *Ordem Paranormal*, mostrou que há público grande para terror brasileiro falado em português; a campanha foi o maior financiamento coletivo de jogo da América Latina em 2020. A recepção dos jogadores foi dividida (combate e trilha criticados), mas a crítica gostou do tom.

---

## 3. Os cinco pilares

Proposta de "bíblia". Qualquer coisa nova responde sim a pelo menos dois e não quebra nenhum.

1. **Ele aprende a ser você.** A tese da análise de fundo (7.1). Imitação do som, depois do lugar, depois do corpo.
2. **Toda pergunta pode ser conferida.** O *eerie* de Mark Fisher (análise de fundo, 3.5): o que acontece deixa um "quem fez isso?" que o jogador pode ir ver. Às vezes não há nada, e o nada também é uma resposta (o Referente da alpha32 é o começo).
3. **A noite é o episódio; a casa é o palco.** O ciclo do Minecraft já é o de Darkwood: de dia você sai e junta, de noite você se fecha e espera. Darkwood é lembrado justamente pela noite na casa, com ruído do lado de fora, e não tem um susto de pulo. O mod de hoje distribui o medo pelo relógio; o pilar o concentra onde o jogador já está tenso.
4. **Regras de lenda, hora desconhecida.** O jogador sabe como o Hóspede funciona do jeito que se sabe uma lenda (seção 2.6).
5. **Perde-se pouco, de verdade, e pode-se buscar.** A emenda das regras de ouro (seção 2.7).

E as três regras de ouro continuam acima de todos.

---

## 4. Os sistemas principais

Hoje são uns vinte e cinco sistemas, organizados por mecanismo (Atenção, Famílias, Lacuna, Cota, PlanoB, Baralho, Afronta, Conta...). Proponho organizá-los pela **pergunta que o jogador se faz**. Não é uma reescrita: é dizer de qual sistema cada classe é, e usar isso para decidir o que entra e o que sai.

| Sistema | A pergunta do jogador | O que já existe e entra nele | O que falta |
|---|---|---|---|
| **A Noite** | "o que vai acontecer hoje?" | Diretor (ritmo), PicoDaNoite, Lacuna, Cota, PlanoB, Atmosfera, Baralho | o plano da noite (análise de fundo, 7.2); a faixa no lugar do máximo (2.3) |
| **O Hóspede** | "o que é ele?" | HospedeEntity, Aparicao, Retirada, PrimeiroContato, a escada | a cabeça que acompanha (`FICA`), pedaços de você nele, o sósia |
| **O Rastro** | "ele sabe de mim?" | Rastro, Lugares, porta habitual, eco da ação, passos que ecoam, AlguemEsteveAqui, Saltos | a lista de hábitos que ele copia (seção 4.3) |
| **A Casa** | "aqui estou seguro?" | soleira, cama, janela, boneco, oferenda, "ele voltou com você" | o esconderijo violado, os bichos, o que ele leva |
| **A Descida** | "o que tem lá embaixo?" | Caverna, Familias, morcegos, rachadura, passagem fechada | o barulho que você faz tem resposta (seção 4.5) |
| **O Outro Lado** | "onde eu fui parar?" | Avesso, Véu | nada novo; raro |
| **A Promessa** | "o que eu posso fazer?" | itens, Conta, Afronta, Ensino, Diario | seis verbos e o preço visível (seção 5) |

### 4.1 A Noite

O plano da noite da análise de fundo (7.2) é o núcleo: manhã com prova, tarde com sinais distantes, anoitecer com sinais com lugar, noite com um pico, depois o vazio escolhido. O que este arquivo acrescenta:

- **O alvo é uma faixa** (2.3). O plano mede, com as marcas K e J e com o tempo sem saída percebida, se a noite ficou abaixo ou acima da faixa, e a próxima noite corrige.
- **Lacuna, Cota e PlanoB deixam de ser regras soltas** e viram as garantias do plano: a Lacuna é "o anoitecer não pode passar sem sinal", a Cota é "a noite tem corpo", o PlanoB é "o pico que não achou lugar vira prova de manhã". Os relógios separados podem sumir quando o plano existir.
- **O Baralho** vira a ordem das noites: qual noite tem o Véu, qual tem a Casa do Vigia, qual é a noite vazia (o blefe).
- **Uma palavra de cuidado:** a crença de que a meia-noite é hora de assombração é comum no folclore daqui (a cruz que aparece, a mula). Procurei o termo "horas abertas" atribuído a Câmara Cascudo e **não achei fonte**: não usar como citação.

### 4.2 O Hóspede: a escada inteira

| Degrau | O que ele faz | Quando | Existe? |
|---|---|---|---|
| 1. Relance | some ao ser olhado | da fase 1 | sim |
| 2. Fica | segura o olhar, a cabeça te acompanha devagar | depois do contato | planejado (`FICA`), não feito |
| 3. Recua | vai embora andando, a 14 blocos ou mais | fase 3 | sim (`RECUA`) |
| 4. Caça | só anda quando não é olhado | fase 4 | sim |
| 5. Tem pedaços seus | a cor da sua armadura, um item seu na mão | fase 3–4 | não |
| 6. É você | alguém com a sua pele, de costas, na sua porta | fim | só como comando de teste (`Experimentos.sosia`) |

O degrau 6 é o clímax que falta (análise de fundo, 7.5) e o fecho do pilar 1. O degrau 5 é a ponte: sem ele, o 6 parece um truque solto.

### 4.3 O Rastro: o que ele copia, em lista

O aprendizado legível precisa de uma lista fechada, curta, de **hábitos que o jogador reconhece em si**. Cada um tem um "como se lê" (o que o mod mede) e um "como se vê" (o que o jogador encontra):

| Hábito | Como se lê | Como se vê |
|---|---|---|
| sempre a mesma porta | porta habitual (já existe) | ele parado do lado de fora **dela** |
| sempre a mesma cama | `Lugares` (já existe) | o boneco vem para ela (já existe) |
| túnel em linha reta | direção das quebras no subsolo | uma picareta ouvida **adiante**, no fim do seu túnel |
| a mesma tocha no mesmo canto | luz que ele pôs e repete | a tocha do meio amanhece apagada (por miragem) |
| foge para longe na caçada | `caca_fugas` (já existe) | ele corta caminho (já existe) |
| fica parado onde não há caminho | `caca_truques` (já existe) | ele atravessa (já existe) |
| sempre o mesmo caminho para casa | `Rastro` | uma tocha que não é sua no meio dele (AlguemEsteveAqui, já existe) |

Uma frase do diário, entregue **depois**, nomeia o hábito ("ele sabe que eu volto pelo norte"). A lista é o que o mod promete; os pesos, se ficarem, ficam por baixo, sem promessa.

### 4.4 A Casa

O mod já trata a casa como palco (janela, porta, cama, soleira). Faltam as coisas em jogo do pilar 5:

- **O esconderijo violado**: o lugar onde o jogador se trancou (o cômodo pequeno, sem janela, onde passou a noite) é visitado **uma vez**, e ele acha a prova de manhã. É o relato mais assustador da pesquisa de 08/10 (Cave Dweller).
- **Os bichos**: o lobo que não entra num cômodo; o cavalo com a crina trançada de manhã (Saci, Comadre Fulozinha); o bicho fora do cercado, achado de manhã a cem blocos, olhando para uma parede. Nunca morto, nunca perdido para sempre.
- **Pedra no telhado**: o Romãozinho (Goiás) é o menino amaldiçoado que joga pedra nas casas e quebra telha. De noite, com o jogador dentro, o som de pedrinhas batendo no telhado, só para ele, e de manhã uma pedra no chão do lado de fora (exibição, como o Referente). É o "chuva de pedras" que toda roça tem um caso para contar, e não estraga nada.
- **O que ele leva**: um item de um baú do jogador some (de verdade, não miragem) e aparece na casa dele (6.2) ou num lugar da lista de 6.1. Uma vez por semana de jogo, no máximo, sempre item comum, nunca ferramenta encantada nem o que o jogador não acharia de novo. Esta é a mais arriscada e precisa do dono (seção 8).

### 4.5 A Descida

A lição do Warden: na Deep Dark o medo é **o barulho que você faz**. Ele ouve vibração num raio de dezesseis blocos, e os gritadores de sculk contam os avisos por jogador. A regra cabe numa frase e o jogador muda o jeito de andar por causa dela. No Sussurros, a caçada já ouve; o resto do subsolo quase não. Proposta pequena: **na descida, o barulho do jogador tem resposta** (quebrar muito bloco seguido, correr, cair) — a pedrinha, a picareta adiante, o morcego. Não precisa ser perigo: precisa ser "ele ouviu". E vira regra de lenda na página certa: "lá embaixo, ande devagar".

---

## 5. Os itens: seis verbos, seis raízes

Doze itens hoje. A análise de fundo (5.3 e 7.8) mostrou a sobreposição (cinco respondem "onde ele está?") e propôs uns cinco. Aqui a proposta com raiz: cada item tem **um verbo**, **uma origem que o jogador reconhece** e **um preço que se vê nele**.

| Verbo | Item | Raiz | Preço visível (a promessa) | Junta o que hoje é |
|---|---|---|---|---|
| **proteger** | Vela | vela de promessa; a vela acesa para as almas | a vela gasta pinga escuro; a promessa não paga deixa a próxima mais curta | Vela Pálida |
| **barrar** | Linha (de cinza ou de sal) | sal grosso na soleira | gasta de um lado, riscada do outro, como a do Vigia | Linha de Cinza, Fio de Vigília |
| **sentir** | Lampião | a luz que muda quando algo passa | fumaça; fica frio e demora a voltar | Lampião, Olho, Sino |
| **pactuar** | Tigela | o mingau da Comadre Fulozinha; o fumo deixado para a Caipora | a tigela que amanhece limpa sem você ter posto nada: ele cobrou | Tigela, Isca |
| **atrair** | Caixa de música (ou o assobio) | o assobio de noite em volta da casa (Matinta Perera, Fulozinha) | ele aprende a sua cantiga e a assobia de volta | Caixa de Música |
| **saber** | Caderno e páginas | o diário do Vigia; as regras de lenda | páginas falsas: a que mente só se descobre jogando | Caderno, Página |

**Os Ossos**: em vez de um item que se faz, viram **o que sobra**. A lenda da Procissão das Almas (Mariana e outras cidades mineiras, com versões em Goiás e Cuiabá) conta que uma mulher aceita guardar uma vela de alguém do cortejo e, quando volta, a vela virou osso humano; e que não se deve olhar para trás quando a procissão passa. Proposta: **a vela que ele te dá vira osso de manhã.** Os Ossos de Agouro passam a ser achados assim, e o sorteio entre amigos (o uso deles hoje) continua.

**A Conta vira Promessa.** Usar o item que protege é prometer. A promessa se paga com uma coisa que o jogador entende (uma oferenda na tigela, uma noite sem acender a vela, voltar à casa do Vigia). O que não foi pago aparece **no item** (a vela mais curta, a linha que não fecha, o lampião que fuma) e numa linha do caderno. Sem número escondido cruzando itens. O Corpo-Seco, numa das versões do Paraná, é o homem que não pagou a promessa e a terra não quis: a lenda dá a escala do que é uma promessa não paga, sem que o mod precise matar ninguém.

**Regras que continuam** (do `CLAUDE.md`): cada item com dica de uso, página que chega depois, receita que não chega junto com as outras, primeira resposta verdadeira, "não havia nada" diferente de "não funcionou".

---

## 6. Construções

As melhores construções do mod (a Casa do Vigia, o Boneco, o que fica na caverna) têm três coisas em comum: **fazem uma pergunta**, **contam sem texto** e **mudam quando você não está olhando**. As três estruturas pequenas da 0.6 (Marco de Estrada, Posto de Vigília, Nicho Selado) são as mais fracas porque só fazem a primeira. Proposta: toda construção nova tem as três.

### 6.1 Pequenas, achadas no mundo

| Construção | O que é | A pergunta | Como muda | Raiz |
|---|---|---|---|---|
| **Cruz de beira de caminho** | uma cruz de madeira com uma vela, à beira de um caminho que o jogador usa | "quem morreu aqui?" | a vela está acesa quando ele passa de noite e apagada de dia; um dia há duas cruzes | as cruzes de estrada; a cruz que aparece à meia-noite |
| **Capelinha** | um oratório de pedra do tamanho de um armário, com velas e uma tigela | "quem cuida disto?" | as velas mudam de número; a tigela tem algo que ele deixou | os oratórios de beira de estrada; a Encomendação das Almas |
| **Cova aberta** | um cercadinho com três covas, uma aberta e vazia | "quem saiu daqui?" | de manhã a cova está fechada; depois aberta de novo | o Corpo-Seco: a terra que não quis o corpo |
| **Tapera** | o resto de uma casa: paredes baixas, uma cama sem colchão, um baú | "o que aconteceu com quem morava?" | o baú tem, a cada visita, uma coisa do jogador que tinha sumido (4.4) | tapera, a casa abandonada da roça |

Todas pequenas (cabem num quadrado de sete blocos), postas fora da tela, longe da casa do jogador, uma por vez, nunca à vista. O Marco, o Posto e o Nicho podem ser trocados por estas ou ganhar a terceira propriedade.

### 6.2 Grande: a casa dele

O pilar 1 trazido para o mundo normal. O Avesso já copia a casa do jogador do outro lado; esta é a cópia **deste** lado.

- **O que é:** a uma distância grande (de 150 a 300 blocos), uma cópia **errada** da primeira casa do jogador: a mesma planta, com o material trocado (o que era tábua é terra, o que era vidro é nada), a porta no lugar da dele, uma cama no lugar da dele.
- **Como se acha:** como a do Vigia, por um sinal de longe (fumaça, ou uma luz na janela que não devia ter luz).
- **O que tem dentro:** o que ele levou (4.4). Coisas que o jogador reconhece como dele.
- **Como muda:** a cada visita, mais certa. Um dia a casa tem o mesmo material da dele. No fim, alguém dorme na cama (o sósia, degrau 6).
- **Regras:** é permanente (como o que fica na caverna, alpha28). Nunca perto da base, nunca na tela enquanto é feita, nunca em cima de nada do jogador. Precisa da autorização do dono (seção 8).

### 6.3 Do jogador: o que o mod lê na construção dele

O mod já lê porta, janela e cama. Proposta de mais três leituras, todas para dar lugar ao que já existe:

- **o cômodo onde ele se tranca** (pequeno, sem janela, porta fechada de noite): o palco do esconderijo violado;
- **o cercado dos bichos**: o palco dos bichos;
- **o caminho batido** entre a casa e a mina: o palco da cruz e da tocha que não é dele.

---

## 7. O que eu não faria

- **Não transformar o folclore em bestiário.** Nada de Saci, Mula ou Corpo-Seco como criaturas. O Hóspede pega as regras emprestadas; a fantasia mataria o *eerie*.
- **Não pôr "fuzziness" para o jogador não aprender.** The Forest pôs aleatoriedade de propósito para os canibais fugirem da regra, e o resultado, pelos relatos, é que ninguém sabe se as efígies funcionam. No Sussurros a regra pode ser falsa (página que mente), mas a falsa se descobre; aleatório não se descobre.
- **Não dar ao Avesso mapa, recurso ou chefe** (The Broken Script 2.0).
- **Não perseguir o susto máximo** (2.3).
- **Não acrescentar sistema antes de juntar.** As seções 4 e 5 juntam; nada aqui pede um vigésimo sexto relógio.

---

## 8. O que só o dono decide (escrito para ele, sem spoiler)

Estas perguntas podem ser feitas a ele como estão; nenhuma conta o que o mod faz.

1. **Quanto você aceita perder?** Hoje o mod não tira nada de você para sempre. Você aceitaria perder uma coisa pequena (um item comum, um bicho que foge) se sempre desse para ir buscar?
2. **Quer que o medo tenha cara de Brasil?** Lendas, rezas e costumes da roça como base, sem virar fantasia de folclore.
3. **Você prefere saber algumas regras do que te assusta, como se sabe uma lenda, ou não saber nada?**
4. **Ele pode construir coisas grandes, longe da sua casa, que ficam para sempre no mundo?**
5. **Alguém além de você pode passar a conhecer o mod inteiro para decidir o desenho** (análise de fundo, 7.13), enquanto você e os amigos jogam às cegas?

---

## 9. Ordem sugerida

Depende da sessão do dono com K e J (a alpha32). Nada daqui antes dela.

1. **Ler a sessão** (as marcas, o Referente). Ela diz se o problema é a faixa (2.3) ou a força.
2. **A regra de lenda (2.6) e as páginas-regra.** Barato, só texto e diário, e conserta "não usei os itens".
3. **Os sete sistemas como mapa** (só documento: em que sistema cada classe está; o que não cabe em nenhum é candidato a sair).
4. **Itens: seis verbos e a Promessa** (seção 5), junto com o Passo 2 da análise de fundo.
5. **Fases por marco** (2.1) e **o Diretor que mira a faixa** (2.3), com a sessão sintética antes e depois.
6. **Construções pequenas** (6.1), uma por versão, cada uma com teste que compara o terreno bloco por bloco.
7. **O clímax:** degraus 5 e 6 do Hóspede e a casa dele (6.2), se o dono autorizar.

---

## 10. Limites

- Ninguém jogou. Nada aqui foi medido; os números citados de outros jogos vêm de wikis de fã e estão marcados.
- O estudo de Aarhus mediu uma casa assombrada de verdade, não um jogo; o U invertido é o achado principal, mas os números de corte dele vêm de três salas de susto, não da casa inteira. Não li o artigo completo.
- As lendas variam muito de região para região. Usei as versões das fontes abaixo; não há versão definitiva de nenhuma.
- "Horas abertas" (Cascudo) foi procurado e não confirmado: não está como fato aqui.

## Fontes desta vez

- Andersen, Schjoedt, Price, Rosas, Scrivner e Clasen, "Playing With Fear: A Field Study in Recreational Horror", *Psychological Science*, 2020: https://www.psychologicalscience.org/observer/playing-with-fear , https://cc.au.dk/recreational-fear-lab/news-and-events/show/artikel/new-publication-playing-with-fear e https://www.bps.org.uk/research-digest/not-too-scary-not-too-tame
- Carleton, "Fear of the unknown: One fear to rule them all?", *Journal of Anxiety Disorders*, 2016: https://pubmed.ncbi.nlm.nih.gov/27067453/
- Thomas Grip, sobre modelo mental e imaginação: https://gamedeveloper.com/design/the-tricky-design-problem-of-i-soma-i-s-memorable-monsters , https://gamedeveloper.com/design/four-ways-to-design-for-horror-from-i-amnesia-i-dev-frictional-games e https://www.siliconera.com/amnesia-rebirth-interview-letting-players-frighten-themselves/
- O Warden: https://minecraft.fandom.com/wiki/Warden , https://www.sportskeeda.com/minecraft/warden-s-artwork-game-implementation-revealed-minecraft-developers e https://pcgamer.com/wardens-turn-the-recent-minecraft-beta-into-survival-horror
- Darkwood: https://www.destructoid.com/reviews/review-darkwood/ e https://www.gamespot.com/reviews/darkwood-review-welcome-to-the-forest-meat/1900-6417141/
- The Forest (efígies, patrulhas, agressividade): https://theforest.fandom.com/wiki/Effigy e https://theforest.fandom.com/wiki/Talk:Cannibals
- Procissão das Almas: https://sistemas.intercom.org.br/pdf/submissao/regional/18/2942/0331202521482367eb37d73ee01.pdf , https://goias.gov.br/cultura/?p=231 e https://www.diariodolitoral.com.br/variedades/cultura/quaresma-por-que-nao-se-deve-espiar-por-frestas-de-janelas-as-sextas/
- Comadre Fulozinha: https://www.todamateria.com.br/lendas-da-regiao-nordeste/ e https://seer.ufrgs.br/index.php/CadernosdoAplicacao/article/download/4768/5465/30275
- Romãozinho: https://en.wikipedia.org/wiki/Rom%C3%A3ozinho e https://curtamais.com.br/goiania/13-lendas-urbanas-goianas-de-causar-arrepios/
- Corpo-Seco: https://www.todamateria.com.br/corpo-seco/ e https://folhadoleste.com.br/corpo-seco-origem-lenda-folclore-brasileiro/
- A meia-noite no folclore (a cruz, a mula): https://www12.senado.leg.br/radio/1/noticia/2022/08/18/22-de-agosto-e-o-dia-do-folclore
- Enigma do Medo: https://tecnoblog.net/376222/enigma-do-medo-game-do-cellbit-arrecada-r-1-milhao-de-apoiadores/ , https://opencritic.com/game/17870/enigma-of-fear e https://criticalhits.com.br/reviews/enigma-do-medo-analise-vale-a-pena-review/
