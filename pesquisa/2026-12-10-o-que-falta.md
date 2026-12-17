# O que falta: do susto ao desconforto (SPOILERS)

> **Spoiler de tudo.** Este arquivo explica o que o mod faz por dentro e o que pode passar a fazer. Pelo `CLAUDE.md`, o dono não quer saber. Se quem lê é o dono e ele ainda quer jogar sem saber, pare aqui.

Pedido do dono em 10/12/2026: "analise o mod, o estudo, e sinceramente acho que falta algo [...] tem que deixar o jogador desconfortável, de que tem algo errado, e se possível com medo [...] veja os principais mecânicas e sistemas do mod e compare com o que temos por aí, seja em jogos ou mods de terror".

Escrito sobre a `main` em `bd9a9ec` (0.9.0-alpha39). **Não repete** as pesquisas de 09/12. As siglas apontam para elas:

- **AF** `2026-12-09-analise-de-fundo.md` · **RR** `2026-12-09-revisao-da-raiz.md` · **PA** `2026-12-09-pesquisa-aprofundada.md` · **OL** `2026-12-09-o-outro-lado-a-serio.md` · **MP** `2026-12-09-o-mod-por-partes.md`.

As cinco já cobrem: Radcliffe (terror × horror), Hitchcock (a bomba), acostumar, o *eerie* de Fisher, o *unheimlich*, o diretor de L4D e o Alien, The Exit 8, That's Not My Neighbor, os mods de Minecraft mais populares, o sósia, o folclore, os itens, o outro lado. Este documento procura **o que nenhuma delas olhou**.

---

## 1. Resposta curta: o que falta

O mod tem quase tudo o que um mod de terror pode ter, e mais engenharia do que qualquer um. O que falta não é mais uma coisa. São quatro buracos de **forma**:

1. **Só tem sinal, não tem estado.** Tudo o que o mod faz é um acontecimento curto (um som, um vulto, uma tocha) que começa e acaba, e quase tudo volta ao normal. A ciência separa **medo** (resposta curta a um sinal) de **ansiedade** (um estado que dura, causado por ameaça *sem* sinal). O desconforto de "tem algo errado" que o dono pede é ansiedade, não medo. O mod produz medo em pequenas doses e quase nada de ansiedade entre elas. É por isso que "fica muito vazio entre esses espaços": o vazio não pesa porque nada mudou no estado do mundo.
2. **As garantias viraram relógio.** A `Lacuna` solta algo aos 360 s cravados (330 e 300 nas fases 3 e 4), a `Cota` abre aos 20 min e fecha aos 30. Um intervalo fixo é um sinal de segurança: o cérebro aprende "acabou de acontecer, agora estou bem por uns minutos". Isso é o contrário do que se quer.
3. **Assombra o mundo, não o jogo.** O terror nativo do Minecraft (Herobrine, as sementes amaldiçoadas, "foi lag?") é **o jogo está errado**, não "o mundo é assombrado". O mod quase não toca no jogo como sistema: barra, mão, conquistas, regras físicas que o jogador sabe de cor. O único caso (o chat devolvido) é o que a AF julgou mais fraco, porque é a criatura falando, não o sistema falhando.
4. **Não toca no que o jogador ama, e a consequência é sabida.** Nenhuma linha do código mexe em cão ou gato domesticado (conferido: nenhum `Wolf`, `Cat` ou `TamableAnimal` em `src/`). E a captura, que é a única consequência séria, é a mesma toda vez: na segunda, o jogador já sabe o preço, e o medo cai. Thomas Grip (Amnesia, SOMA) criticou o Alien: Isolation exatamente por isso: a morte virou "alívio e repetição".

As propostas da seção 4 atacam um buraco cada, sem quebrar as três regras (nunca alto, nunca matar, nunca estragar a construção).

---

## 2. A base: o que a pesquisa sobre medo diz, e o que isso pede ao mod

### 2.1 Medo e ansiedade são coisas diferentes (e o mod só faz uma)

O teste NPU de Grillon põe pessoas em três condições: nenhum choque, choque **previsível** (avisado por um sinal) e choque **imprevisível**. O choque previsível dá um susto curto, só durante o sinal. O imprevisível dá um estado longo e difuso de apreensão, ligado a outra região do cérebro (o núcleo do leito da estria terminal, BNST), e não à amígdala do susto. O desconforto que dura é filho da imprevisibilidade.

A explicação antiga para isso é a **hipótese do sinal de segurança** (Seligman e Binik): quando o perigo vem avisado, a ausência do aviso quer dizer "estou seguro"; quando não vem, **nenhum momento é seguro**, e o medo vira crônico. Os dados em humanos são mistos, mas a direção é a mesma em todos.

**O que isso diz ao Sussurros.**

- A caçada avisa sempre, e deve continuar avisando: é a parte "justa", e o aviso é o que a torna jogável. Ali o mod quer medo, não ansiedade.
- O resto (a vida no mundo entre os picos) devia produzir ansiedade: **nada de sinal de segurança**. Hoje há três: o intervalo fixo da `Lacuna`, a janela fixa da `Cota` e o fato de quase tudo voltar ao normal em segundos (a miragem volta, a neblina abre, o Véu passa). Um acontecimento que acaba e restaura é, ele mesmo, um sinal de "passou".
- A casa sagrada da MP 3.4 continua certa: ela é a exceção de propósito, que dá o contraste. Mas ela precisa ser **a única** zona segura, e a segurança dela precisa poder quebrar (o que a virada já faz).

### 2.2 A zona boa é um U invertido

Andersen, Schjoedt, Clasen e outros (2020, *Psychological Science*) mediram o coração de 110 pessoas numa casa assombrada na Dinamarca. Medo e prazer formam um **U invertido**: pouco medo é chato, muito medo também, e o melhor é o meio, com subida e descida (a "zona Cachinhos Dourados"). Os visitantes descrevem a experiência como **brincadeira**.

**O que isso diz ao Sussurros.** As teclas K e J (alpha32) são o instrumento certo para achar o meio: K perto de um momento é medo, J é o lado de baixo do U. O lado de cima (demais) o mod não mede. Uma terceira marca não é necessária; basta o analisador olhar o **depois** de cada K: se ele fecha o jogo ou foge para casa logo depois de muitos K seguidos, passou do topo.

### 2.3 A imaginação faz o trabalho

Grip, sobre o Amnesia: The Bunker: o terror vem de arranjos simples, e o próprio jogador produz a maior parte dele. O Darkwood é lembrado pelas noites no esconderijo: cada noite pode ser um cerco ou só um sussurro, e o jogador **nunca sabe qual**. As críticas notam que o encanto quebra quando a coisa aparece e é preciso lutar com ela.

**O que isso diz ao Sussurros.** Confirma o relance e a caçada sem luta. Acrescenta uma coisa: o Darkwood não dá **ritmo fixo** às noites, e a dúvida de "qual noite é esta" é a ansiedade da 2.1. O plano da noite (AF 7.2), quando vier, precisa ter noites em que **nada acontece de verdade** e o jogador não sabe disso até o dia nascer.

### 2.4 O contraste: aconchego de verdade

O Dredge é um jogo de pesca aconchegante, e o terror vem do contraste. O medidor de pânico só começa ao anoitecer, cresce com o tempo no escuro, faz aparecer pedras que não estavam ali, corvos que roubam o peixe e monstros que perseguem, e **só dormir zera**. Os autores dizem que quiseram "inquietante", não susto.

**O que isso diz ao Sussurros.** Duas coisas. (a) O dia do Minecraft é o aconchego, e precisa continuar sendo: a `Lacuna` solta presságio também de dia, e isso apaga o contraste. (b) O pânico do Dredge é um **estado que cresce com o tempo exposto** e muda a regra do mundo (pedra que não estava ali), não só um evento. É o modelo da proposta P1.

### 2.5 Quando o jogo falha de propósito

O Eternal Darkness (2002) é o caso clássico: com a sanidade baixa, o jogo finge que o controle desconectou, que o salvamento foi apagado, que a TV está com defeito, que o volume caiu. O que assusta não é o efeito, é **não saber se é o jogo ou o efeito**. No Minecraft isso tem raiz própria: a lenda do Herobrine nasceu de um "bug" que ninguém explicou, e mods como o *Herobrine's Omen* usam uma falsa mensagem de erro do OpenGL na fase final. Há mods inteiros só de entradas e saídas falsas no servidor (*Scary Join*).

**O que isso diz ao Sussurros.** O registro "foi lag ou foi ele?" é o mais nativo do Minecraft e o mod não usa. Mas há uma linha que o Eternal Darkness cruza e o Sussurros não deve: **fingir que o mundo foi apagado ou que o jogo travou de verdade**. Isso não assusta, irrita, e faz o jogador desconfiar do mod e não do mundo (P3 tem as regras).

### 2.6 O companheiro que sente

No *Blair Witch* (2019) o cachorro, Bullet, rosna quando sente perigo, e o silêncio dele quer dizer que está tudo bem; o jogador aprende a ler o bicho em vez dos próprios olhos. O texto mais citado sobre o jogo (Vice) diz que o mais aterrorizante dele é **poder machucar o cachorro**. O *Haunting Ground* (2005) é lembrado pela dependência da heroína em relação à cadela. No *Allison Road*, o cão latindo para o nada é um dos sons que carregam a casa.

**O que isso diz ao Sussurros.** Todo jogador de Minecraft tem ou já teve um lobo com nome. É o maior apego do jogo, e o mod não toca nele. O bicho é ao mesmo tempo **sensor** (ele sente antes de você) e **o que está em jogo** sem quebrar "nunca matar o jogador". Ferir o bicho fica fora: seria crueldade, não terror (P4).

---

## 3. Os sistemas do mod contra o que existe

Veredito: **à frente** (ninguém faz melhor), **par** (faz igual aos bons), **atrás** (os bons fazem algo que falta aqui).

| Sistema do Sussurros | Referência | O que a referência faz | Veredito |
|---|---|---|---|
| **Diretor** (fases, inquietação, saldo, respiro) | L4D, Alien: Isolation (AF), Darkwood, Dredge | Darkwood: a noite inteira é a unidade, com tipo sorteado e não anunciado. Dredge: um estado que cresce com o tempo exposto | **À frente** em engenharia; **atrás** em estado (seção 2.1) |
| **Garantias** (`Lacuna`, `Cota`, `PrimeiroContato`, `PlanoB`) | NPU, sinal de segurança | Imprevisibilidade sem sinal de segurança é o que sustenta a apreensão | **Atrás**: os intervalos fixos viram relógio (P2) |
| **O Hóspede e o relance** | Slender, From The Fog, Man From The Fog | Ver pouco, de longe, em pedaços; From The Fog é fiel a uma lenda que o jogador já conhece | **Par**. A cara é genérica (AF 2) |
| **A caçada** | Alien: Isolation, Amnesia: The Bunker | O Bunker: o monstro ouve, o gerador é a fonte de tensão, os itens mudam de lugar a cada partida | **Par ou à frente** em regras; não mexer até ser jogada |
| **A captura** | Alien (Grip), Dredge | A consequência que se aprende perde a força; no Dredge o preço varia (peixe roubado, pedra, perseguição) | **Atrás**: sempre o mesmo preço (P6, depois da sessão) |
| **A casa, o Véu, a virada, o outro lado** | P.T., The Exit 8, Darkwood (esconderijo) | Darkwood: o esconderijo é o centro da noite, e ele é frágil | **À frente** (a cópia da casa é a melhor imagem do mod) |
| **A caverna** | Cave Dweller, The Broken Script | Lentidão, poucos seres, anomalias | **À frente** (as coisas físicas do subsolo) |
| **Itens e a Conta** | Phasmophobia (itens amaldiçoados), Dredge | Preço visível e na hora | **Atrás** (AF 5.3; RR 5) |
| **O diário** | Herobrine nas notas de versão, folclore | A regra que se lê fora do medo | **Par** depois da alpha38 |
| **O som** | Allison Road, Darkwood | O som que pode ser nada | **Par** no papel; ninguém ouviu |
| **Falhas do jogo** | Eternal Darkness, Herobrine's Omen, Scary Join | O sistema mente: erro, controle, conquista, entrada falsa | **Atrás**: só o chat, o mais fraco (P3) |
| **O que o jogador ama** | Blair Witch, Haunting Ground | O bicho que sente, e que se pode perder | **Ausente** (P4) |
| **O tempo fora do jogo** | Animal Crossing (relógio real), Eternal Darkness | O jogo sabe o que aconteceu quando você não estava | **Ausente** (P5) |
| **Com amigos** | Lethal Company, R.E.P.O. | O medo do outro, perder o outro de vista | **Par** depois do "um vê, o outro não" (MP 3.12) |

Resumo: o mod está à frente onde ele **age no mundo do jogador** (casa, caverna, rastro) e atrás em três lugares que não são mundo: **o estado entre os sinais, o próprio jogo e o que o jogador ama**.

---

## 4. Propostas

Cada uma diz o que é, por que, como cabe nas regras do `CLAUDE.md`, o custo e como medir. **Nenhuma deve entrar antes de ler a sessão que o dono está jogando agora** (alpha32 a 39), exceto a P2, que é só medida.

### P1. O tom do mundo (o estado que falta)

**O que é.** Um número lento, por jogador, que sobe com os dias de jogo e com o tempo no escuro (como o pânico do Dredge), e desce com uma boa noite de sono e com dias tranquilos. Ele **não solta nada**. Ele muda a linha de base do mundo, pouco, sem que o jogador consiga apontar um evento:

- menos animais nascendo em volta da casa (cancelar parte dos nascimentos naturais de bichos passivos num raio da cama; nunca tirar bicho que já existe nem bicho domesticado);
- a neblina de base um pouco mais perto à noite (a `NEBLINA` já sabe fechar; aqui é um valor de fundo, não um evento);
- os sons do próprio jogo um pouco mais raros perto dele de noite (grilo não existe no Minecraft; o que existe são os sons de caverna e dos bichos: menos bicho já faz isso);
- **e a quebra**: de vez em quando, uma manhã inteira volta ao normal, bichos e tudo. É o alívio do U invertido (2.2), e é o que deixa o jogador perceber, depois, que antes estava errado.

**Por quê.** Buraco 1. É a ansiedade da 2.1: um contexto ruim sem sinal. Também responde ao "fica muito vazio": vazio com estado não é vazio.

**Regras.** Não fala com o jogador, então não passa por `Atencao` (ele só percebe se reparar). Não registra família. Não usa o sorteio do mundo (o corte de nascimentos decide por hash da posição e do tick, como `Sentidos`). Não muda nada que o jogador construiu. É desligado na zona da vela e em casa antes da primeira ida ao outro lado, se a casa sagrada (MP 3.4) entrar.

**Custo.** Médio. Evento de nascimento da Fabric, um número na `Memoria`, um pacote para a neblina de fundo.

**Medir.** Linha `TOM valor= motivo=` a cada mudança de faixa. O analisador cruza as marcas J ("tá parado") com o tom: se o J cai quando o tom está alto, o estado está fazendo o trabalho que a `Lacuna` fazia.

### P2. Tirar o relógio das garantias (barato, e primeiro)

**O que é.** A `Lacuna` e a `Cota` passam a ter limite sorteado numa faixa (por exemplo, a lacuna entre 4 e 9 minutos em vez de 6 cravados), com gerador próprio (nunca `level.getRandom()`, armadilha "Apresentação não usa o sorteio do mundo"). E o analisador ganha uma linha nova: o **coeficiente de variação** dos intervalos entre saídas. Intervalo muito regular (CV baixo) vira alerta.

**Por quê.** Buraco 2. Um ritmo regular é um sinal de segurança. Com a `Lacuna` cravada, o jogador que joga uma hora ganha dez "agora estou seguro por cinco minutos".

**Regras.** Mexe em número de ritmo: rodar a sessão sintética antes e depois, um commit só com a medida, então a mudança (regra do `CLAUDE.md`).

**Custo.** Pequeno. **Pode ir antes da sessão do dono, mas só a parte da medida** (o CV no analisador); a mudança dos limites espera.

**Medir.** O próprio CV, na sessão sintética e na sessão do dono.

### P3. O jogo errado (Minecraft fala a língua do "foi lag?")

**O que é.** Uma família nova de coisas pequenas em que **o próprio jogo** parece errado, todas só no cliente do alvo, todas que voltam:

- **a conquista que não era**: uma notificação com a moldura das conquistas, com um texto que descreve algo que o jogador fez, mas na voz errada ("Voltou para casa." quando ele voltou; "Ficou parado." quando ele ficou). Nada é registrado como conquista de verdade;
- **a mão**: por um instante, com a mira longe, o item na mão (só o desenho) é outro, um que ele teve e perdeu, e volta. O inventário não muda;
- **o tranco**: o mundo trava por um terço de segundo, como um travamento de verdade, e quando volta uma coisa que estava na tela mudou (é a mesma ideia da piscada, `PISCAR`, só que disfarçada de lag; a do lag é a que o jogador **não** atribui ao mod);
- **a regra física que não vale**: um bicho que não é empurrado quando ele passa, uma tocha que não ilumina por um segundo (já existe parecido em `LUZ_ERRADA`), uma folha que não cai.

**Por quê.** Buraco 3 e 2.5. "Foi lag?" é a dúvida mais Minecraft que existe, e o jogador que fica em dúvida entre o jogo e o mod é o jogador desconfortável.

**Regras.** Raro: no máximo uma vez por sessão, e nunca nas primeiras duas horas (repetido, vira truque visto). Passa por `Atencao` no saldo do ambiente e registra família (proposta: "cabeça"). **Nunca**: fingir crash, fingir que o mundo não salvou ou foi apagado, fingir desconexão, mexer no inventário de verdade, a tela de morte, a tela de título. Isso cruza da inquietação para a desconfiança no mod, e o dono pode fechar o jogo achando que quebrou.

**Custo.** Médio. Tudo no cliente (`client/`), um pacote novo em `rede/`. Fotos do cliente conferem o desenho; o tranco precisa de cuidado para não ser um travamento real (nada de `Thread.sleep`: a tela congela de propósito, o jogo continua).

**Medir.** As marcas K logo depois. Se o dono perguntar "o jogo travou?", funcionou (e ele pode perguntar: a regra do spoiler permite responder o que ele viu).

### P4. O bicho dele

**O que é.** Para o jogador que tem lobo ou gato domesticado:

1. **O sensor.** O lobo dele gane ou rosna virado para um lado, de vez em quando, antes de algo vir daquele lado; o gato sibila na porta. O som é o do próprio jogo, tocado só para o dono do bicho (`ModSons.tocarEventoPara`); o bicho de verdade vira a cabeça (as outras pessoas veem o bicho olhar, mas não ouvem: o "um vê, o outro não" que o dono autorizou). **Verdadeiro quase sempre**, e às vezes sem nada (a regra que falha de vez em quando, PA 5.3). O silêncio do bicho vira o sinal de segurança **que o jogador aprende a ler**, e que às vezes mente.
2. **O bicho que não quer entrar.** Na boca de uma caverna, o lobo senta e não segue. Nada além disso.
3. **O bicho levado** (depois da fase 3, e só depois de o jogador já ter ido ao outro lado). Ele some sem ferimento, e é achado do outro lado, na cópia da casa, sentado. Buscar devolve. É o "perder e ir buscar" que o dono deixou a critério (PA 5.5), no objeto que mais importa. **Nunca morre, nunca é ferido, nunca some sem volta**; se o jogador não for buscar, o bicho volta sozinho para a cama dele em dois dias de jogo.

**Por quê.** Buraco 4 e 2.6. Sobe o que está em jogo sem matar ninguém.

**Regras.** O bicho levado mexe numa entidade do jogador: precisa de `AlteracoesTemporarias` (volta ao fechar o mundo, ou fica guardado com o bicho salvo), teste de servidor que confere que o bicho volta, e decisão de design anotada no `DESIGN-SPOILERS.md`. O sensor usa a posição da **próxima** aparição, que o Diretor só sabe quando decide: o ganido sai no momento da decisão, com o lugar escolhido, e não antes.

**Custo.** Sensor: pequeno a médio. Levado: médio (o outro lado já guarda o item levado da alpha36; o bicho segue a mesma receita, com mais cuidado).

**Medir.** No log, `BICHO sentiu lado= acertou=`; na sessão, quantas vezes o jogador virou para o lado do ganido (o mod já mede para onde ele olha).

### P5. Enquanto você esteve fora

**O que é.** Ao abrir o mundo depois de um tempo de verdade longe (mais de algumas horas reais), e só da segunda abertura em diante, os primeiros minutos trazem **uma** coisa que mudou desde a última vez: o que já existe (`AlguemEsteveAqui`, `OQueFica`) escolhendo esse momento, ou uma página do diário com a marca de um dia em que ele não jogou. Nenhum sistema novo: é **o momento**, não a coisa.

**Por quê.** O momento de abrir o mundo é o mais vulnerável fora do jogo: o jogador está chegando, ainda não está alerta, e o mundo "devia" estar como ele deixou. Uma coisa diferente ali diz que o mundo continuou sem ele.

**Regras.** Uma por abertura, no máximo. Não gasta atenção (ele só acha se olhar). Lê o relógio do computador só para saber **quanto tempo passou**; nunca o nome do usuário do sistema, nunca arquivos dele, nunca a hora usada como mensagem. A hora real como dado de jogo (noites mais pesadas depois da meia-noite de verdade) fica **de fora**: o ganho é pequeno e é o tipo de coisa que sai do jogo para a vida dele.

**Custo.** Pequeno. Um carimbo de data na `Memoria` ao sair.

### P6. A consequência que não se aprende (depois da sessão, e depois de jogar a caçada)

**O que é.** A captura nunca é igual duas vezes. Hoje: oito de vida, a marca, o item da mão caído, trinta blocos. Proposta: um conjunto, de onde sai um por captura, sem repetir o anterior: acordar em lugar desconhecido (hoje); acordar **na própria cama**, com tudo igual menos uma coisa; o tempo pulado (acordar dois dias depois: a fornalha apagada, a fase da lua outra; pular o relógio do mundo não faz a plantação crescer, então nada de prometer isso); o item levado para o outro lado; o bicho levado (P4).

**Por quê.** Buraco 4 e Grip sobre o Alien: consequência sabida vira alívio e repetição. A Dredge mostra o preço variado.

**Regras.** **Não mexer antes de o dono jogar uma caçada com a alpha26 e 27** (marco do `CLAUDE.md`). A vida nunca abaixo da metade (`Saltos.vidaDepoisDaCaptura`) continua.

---

## 5. Como as quatro partes se juntam

Hoje: o dono reclamou de vazio → o mod pôs mais saídas (`Lacuna`, `Cota`) → as saídas ficaram regulares → regularidade é segurança → o vazio entre elas continua sem peso.

Com isto: o vazio ganha **estado** (P1), as saídas perdem o relógio (P2), algumas saídas passam a vir do **jogo** e não do monstro (P3), e o que está em jogo passa a ser **algo que ele ama** e uma consequência que ele **não sabe** (P4, P6). O momento de chegar ao mundo também deixa de ser neutro (P5).

## 6. Ordem

1. Ler a sessão do dono (alpha32 a 39) com o analisador, como a memória já manda.
2. **P2, só a medida** (o CV dos intervalos no analisador). Ela diz se o buraco 2 é real nos dados dele.
3. **P1** com sessão sintética antes e depois. Se o J cair, a `Lacuna` pode ficar mais frouxa, e o dia pode voltar a ser só aconchego.
4. **P4, o sensor** (pequeno, forte, autorizado pelo "um vê, o outro não").
5. **P5** (pequeno).
6. **P3**, uma coisa por versão, começando pelo tranco.
7. **P4, o bicho levado**, junto do trilho A do outro lado.
8. **P6**, depois da caçada jogada.

## 7. O que eu não faria

- Susto alto, tela que pula, grito: quebra a regra 1 e é o que todo mod já faz.
- Fingir erro grave do jogo (crash, mundo apagado, desconexão).
- Ferir o bicho, ou ele sumir de vez.
- Ler o nome do usuário do Windows, arquivos do computador ou a webcam/microfone (o *Doki Doki* e o *Fears to Fathom* fazem coisas assim; no Minecraft isso seria invasão, e o repositório é público).
- Pôr um medidor de pânico na tela, como o Dredge: o Sussurros esconde as regras do monstro, e um medidor é a regra exposta (PA 5.4 já decidiu isto).

## 8. Limites

- Nada disto foi jogado, nem testado. São hipóteses de quem desenha, com base em pesquisa.
- O NPU e o sinal de segurança são estudos de laboratório com choque; transpor para jogo é analogia. Os dados em humanos são mistos (o próprio Grillon diz que é difícil achar diferença de excitação entre previsível e imprevisível). A casa assombrada de Aarhus é um estudo de campo com 110 pessoas.
- Darkwood, Dredge e Blair Witch: a maior parte vem de críticas e de falas curtas dos autores, não de documento de design.
- As contagens do código (nenhum bicho domesticado, os limites da `Lacuna` e da `Cota`) são da `main` em `bd9a9ec`.

## Fontes

- Medo e ansiedade: [NPU-threat, PMC3446242](https://pmc.ncbi.nlm.nih.gov/articles/PMC3446242), [PMC5507715](https://pmc.ncbi.nlm.nih.gov/articles/PMC5507715), [Nature, resumo do tema](https://www.nature.com/research-intelligence/nri-topic-summaries/anxiety-responses-to-predictable-and-unpredictable-threats-micro-537929), [PMC3100535](https://pmc.ncbi.nlm.nih.gov/articles/PMC3100535).
- Sinal de segurança: [Seligman e Binik (Taylor & Francis)](https://www.taylorfrancis.com/chapters/edit/10.4324/9781003150404-7/safety-signal-hypothesis-martin-seligman-yitzchak-binik), [Springer BF03213429](https://link.springer.com/article/10.3758/BF03213429), [Lissek et al.](https://angst.dl8.umn.edu/sites/angst.umn.edu/files/files/lissek20042.pdf).
- Casa assombrada de Aarhus: [PMC7734554](https://pmc.ncbi.nlm.nih.gov/articles/PMC7734554), [APS](https://www.psychologicalscience.org/observer/playing-with-fear), [Recreational Fear Lab](https://cc.au.dk/recreational-fear-lab/news-and-events/show/artikel/new-publication-playing-with-fear).
- Eternal Darkness: [Dread Central](https://www.dreadcentral.com/editorials/481054/nroke-reality-the-unsettling-results-of-eternal-darkness-sanity-effects/), [StrategyWiki](https://strategywiki.org/wiki/Eternal_Darkness:_Sanity%27s_Requiem/Sanity_effects), [Jump Cut](https://www.ejumpcut.org/currentissue/RyanBanfi/text.html), [Nintendo Life](https://www.nintendolife.com/news/2015/10/feature_the_making_of_eternal_darkness_sanitys_requiem).
- Amnesia e Frictional: [Kotaku, The Bunker](https://kotaku.com/amnesia-the-bunker-horror-release-date-steam-open-world-1850354518), [DualShockers](https://www.dualshockers.com/amnesia-the-bunker-interview-need-to-know/), [Kotaku, Grip sobre a morte no Alien](https://kotaku.com/there-are-things-worse-than-death-in-video-games-1573207459), [Frictional, 9 lições](https://frictionalgames.blogspot.com/2019/10/9-years-9-lessons-on-horror.html?m=1).
- Dredge: [Game Developer](https://www.gamedeveloper.com/production/leveraging-the-unseen-to-turn-players-worst-fears-against-them-in-dredge), [Unity](https://unity.com/resources/crafting-dredge-cozy-atmospheric-horror), [Gamepressure, o pânico](https://www.gamepressure.com/dredge-pc/how-to-reduce-the-level-of-panic/zc10a6d), [GamesRadar](https://gamesradar.com/dredge-review).
- Darkwood: [Destructoid](https://www.destructoid.com/reviews/review-darkwood/), [Epic Games](https://store.epicgames.com/news/darkwood-is-a-horror-masterpiece-viewed-from-an-atypical-perspective), [GameSpot](https://www.gamespot.com/reviews/darkwood-review-welcome-to-the-forest-meat/1900-6417141/).
- O bicho: [GamesRadar, Blair Witch](https://www.gamesradar.com/blair-witch-game-dog-gifs), [Vice, Blair Witch](https://www.vice.com/en/article/the-most-terrifying-thing-about-the-blair-witch-game-it-hurts-your-dog/), [GameSpot, Haunting Ground](https://www.gamespot.com/reviews/haunting-ground-review/1900-6126551/), [AV Club, Allison Road](https://www.avclub.com/how-does-horror-work-in-videogames), [TV Tropes, cão que detecta o mal](https://tvtropes.org/pmwiki/pmwiki.php/EvilDetectingDog/VideoGames).
- Minecraft: [From The Fog (CurseForge)](https://www.curseforge.com/minecraft/mc-mods/from-the-fog), [Herobrine's Omen](https://www.curseforge.com/minecraft/mc-mods/herobrines-omen), [Scary Join](https://www.curseforge.com/minecraft/mc-mods/scaryjoin), [PC Gamer, a história do Herobrine](https://www.pcgamer.com/minecraft-herobrine-story-creepypasta-explained).
