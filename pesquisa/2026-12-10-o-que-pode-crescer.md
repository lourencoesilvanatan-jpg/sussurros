# O que pode crescer: um catálogo de ideias, das seguras às loucas (SPOILERS)

> **Spoiler de tudo.** Este arquivo diz o que o mod faz e o que ele pode passar a fazer. Pelo `CLAUDE.md`, o dono não quer saber. Se quem lê é o dono e ele ainda quer jogar sem saber, pare aqui.

Pedido do dono em 10/12/2026: "se fosse pra explorar o mod de fato, o que poderia crescer? o que tem atualmente que poderia ser explorado? quais mecânicas? o que poderia ser adicionado [...] a outra dimensão, a criatura, eventos, ou coisas como o mapa ou partes serem regenerados, como as recentes atualizações que alteram o mundo do jogador, que aumente ou distorça a casa dele, só pra depois voltar ao normal, e mais ideias, até meio loucas, claro, pautadas pra gerar desconforto, estranheza e terror".

Escrito sobre a `main` em `bd9a9ec` (0.9.0-alpha39). É a continuação de `2026-12-10-o-que-falta.md` (**OF**): aquele diz o que falta na forma; este é o catálogo do que se pode fazer. Não repete as ideias que já estão em **OL** (`2026-12-09-o-outro-lado-a-serio.md`: a casa do outro lado que cresce, a sirene, a chave, o mapa errado, a cama desfeita, a placa escrita de volta) nem em **RR**, **AF**, **PA** e **MP**. Quando uma ideia daqui se apoia numa de lá, a sigla aparece.

---

## 1. Resposta curta

1. **A maior alavanca não é uma ideia, é uma ferramenta.** O mod já tem a `Miragem`: um bloco que só um jogador vê, e que volta. Essa mesma lógica ("o servidor conta a um jogador uma coisa que não é verdade, e depois desmente") vale para **muito mais do que blocos**: um chunk inteiro, a hora do dia, a chuva, o texto de uma placa, um jogador falso com a pele dele, o campo de visão. Nenhuma dessas está no código hoje (conferido: nenhum `ClientboundSetTimePacket`, `ClientboundGameEventPacket`, `ClientboundLevelChunkWithLightPacket`, `ClientboundBlockEntityDataPacket` em `src/`). São seis ferramentas, e cada uma destrava uma família de ideias (seção 2). É isso que torna possível "a casa aumenta e depois volta ao normal" **sem tocar em um bloco dele**.
2. **A casa distorcida tem um caminho barato e um caro.** O barato não mexe em bloco nenhum: o campo de visão que abre devagar enquanto ele anda (o efeito do *Vertigo*) e o eco de catedral dentro de um quarto pequeno. A casa "fica maior por dentro" (o *House of Leaves*) só pelo olho e pelo ouvido. O caro é a casa inteira trocada, de longe, por miragem de chunk (seção 3).
3. **O mapa regenerado é possível, só para ele, de longe.** Mandar ao jogador o chunk de outro lugar, ou o chunk "como era antes de ele construir", e desmentir quando ele chega perto (seção 4).
4. **A criatura tem três caminhos que ainda não foram explorados**: ela **constrói** (devagar, ao longo de dias, uma cópia da casa dele, mal feita, cada vez mais perto), ela **é ele** antes do sósia (o jogador falso refazendo o caminho de dez minutos atrás) e ela **usa as regras do jogo** (o creeper que não explode e fica na porta a noite toda).
5. **O outro lado ganha um mundo, não só uma casa**: a volta da casa, a manhã de lá, o lugar onde ele morreu.
6. **As loucas** estão separadas na seção 8, com o que cada uma arrisca.
7. **A ordem** (seção 10): as ferramentas primeiro, uma por versão, cada uma com uma ideia pequena que a prova. Nada antes de ler a sessão que o dono está jogando.

---

## 2. As seis ferramentas que faltam

Todas seguem a receita da `Miragem`: **só o alvo**, **sempre volta**, **lista do que está ativo**, **limpeza ao sair, ao fechar o mundo e ao carregar**. Nenhuma muda o mundo de verdade, então nenhuma fere "nunca estragar a construção". Nenhuma usa o sorteio do mundo.

| Ferramenta | Como (pacote do servidor só para ele) | O que destrava | O cuidado |
|---|---|---|---|
| **F1. Chunk falso** | mandar um `ClientboundLevelChunkWithLightPacket` com os blocos de outro lugar, ou de um chunk gerado à parte; desmentir mandando o de verdade | casa trocada de longe, lugar regenerado, mundo virado (seções 3 e 4) | **o cliente colide com o que vê**: só em chunk a 48 blocos ou mais, desmentido antes de ele chegar a 32, nunca com ele dentro. Exige teste de cliente (fotos) |
| **F2. Hora falsa** | mandar `ClientboundSetTimePacket` com outra hora; o servidor reenvia a verdadeira a cada segundo, então é preciso segurar o envio para ele enquanto durar | o sol que volta, a noite que chega cedo só para ele, a lua parada | em multijogador cada um vê seu céu (o "um vê, o outro não", autorizado). A cama e os monstros seguem a hora de verdade: a falsa é só visual |
| **F3. Chuva falsa** | `ClientboundGameEventPacket` de começar e parar a chuva, e o nível dela | chuva só em cima dele, a chuva que para de repente e o silêncio que fica, trovão sem raio | o som da chuva também é do cliente: é o que dá o efeito |
| **F4. Texto falso** | `ClientboundBlockEntityDataPacket` com outro texto para a placa (e outro conteúdo para o quadro, pela entidade) | a placa dele que diz outra coisa, a placa em branco que tem uma palavra | some ao ele editar a placa (o jogo reenvia): é parte do efeito, como na `Miragem` |
| **F5. Jogador falso** | uma entidade de jogador só no cliente dele (as mesmas que o `/sussurros teste sosia` usa, mas mandadas só a ele), com o perfil dele, para a pele vir certa | o eco dele, o amigo que não é o amigo, o sósia (seção 5) | **mods que já fazem isso** existem (*Daplegoneger*, *The Mimic*, *Echo Protocol*): o nosso tem de ser mais lento, mais raro e sem voz (seção 5.2) |
| **F6. A câmera** | pacote próprio (como o `PacoteCampo`, que já existe ao contrário: hoje o cliente conta o campo ao servidor) que manda o cliente mexer no campo de visão e no eco dos sons | a casa maior por dentro (seção 3.1), o corredor que estica, o cômodo que ecoa | nunca rápido (enjoo); nunca mais de uns 15 graus; cortado na hora se ele abrir o menu |

Uma por versão, cada uma estreada por uma ideia pequena. A F6 é a mais barata e já serve à casa.

---

## 3. A casa que muda e volta

O dono pediu "que aumente ou distorça a casa dele, só pra depois voltar ao normal". As referências concordam num ponto: **a mudança assusta quando é pequena e mensurável**. No *House of Leaves* a casa é um quarto de polegada maior por dentro do que por fora, e o personagem fura a parede para medir de novo. No *Layers of Fear*, o quarto muda quando o jogador vira as costas, e as críticas dizem que, quando muda o tempo todo e junto com susto, perde a força. No *Visage*, a mesma casa se dobra de um jeito diferente em cada capítulo.

Por isso a escada abaixo vai do invisível ao enorme, e cada degrau é raro.

### 3.1 Maior por dentro (F6; sem tocar em bloco)

Dentro de casa, numa noite depois da primeira ida ao outro lado: enquanto ele anda por um cômodo, o campo de visão abre devagar, uns 10 graus em meio minuto, e os sons dele (passo, porta) ganham um eco longo de lugar grande. Ele não vê nada mudar. A casa só **parece** maior. Ao sair do cômodo, volta. É o efeito *Vertigo* de Hitchcock: a perspectiva muda sem o tamanho das coisas mudar, e o olho estranha.

**Por que é a primeira.** Custa pouco, não tem risco nenhum de prender ou estragar, e é a versão mais fiel do *House of Leaves*: ninguém consegue apontar o que mudou.

### 3.2 Um bloco a mais (Miragem, já existe)

A MP já propôs "a casa mais comprida deste lado" por miragem, de longe. Proposta de como fazer bem: quando ele está **fora**, a 20 a 40 blocos, olhando para a casa, a parede do fundo aparece um bloco mais longe (miragem de toda a parede, de uma vez, durante uma piscada, `PISCAR`). Ao chegar perto, desmente. Se ele contar os blocos, vai achar um a mais de longe e o número certo de perto. É o "furar a parede para medir de novo".

### 3.3 A janela errada (Miragem)

Uma janela dele, vista de fora à noite, mostra luz num cômodo que **não tem luz** (miragem de um bloco de luz atrás do vidro). Ou o contrário: o cômodo dele com tocha, visto de fora, está escuro. De perto, volta. É barato e é a imagem mais clássica de "tem alguém em casa".

### 3.4 A casa vista de longe é outra (F1)

De muito longe (60 blocos ou mais, de um morro), por um instante e só uma vez: o chunk da casa dele chega trocado pela **cópia do outro lado** (que o `Avesso` já constrói: apagada, com parede faltando). Ele vê a casa dele do jeito que ela está lá. Desmente quando ele dá dez passos ou depois de um tempo. É a única forma de o outro lado vazar para cá à vista, sem virada.

### 3.5 A casa a mais (F1, a mais forte da seção)

De longe, ao voltar para casa, há **duas** casas dele, lado a lado, iguais. Uma é a de verdade. A outra é miragem de chunk, num chunk vizinho vazio. Quando ele se aproxima, a falsa some no momento em que ele a perde de vista (atrás de uma árvore, de um morro). Ele nunca vai saber em qual ele quase entrou.

**Cuidado.** Só em chunk vizinho vazio e plano (para a cópia não ficar no ar), só de longe, e o desmentir tem de ser no "fora da tela", como os saltos da caçada (`Saltos.nasCostas`, `lugarForaDaTela`).

### 3.6 A casa que encolhe (real, do outro lado)

O OL propôs a casa do outro lado que **cresce**. A ideia que completa: numa das visitas ela **encolhe**: o mesmo desenho, com tudo um bloco mais perto, o teto mais baixo, a cama que não cabe mais e está dobrada contra a parede. Do outro lado pode tudo (os blocos de lá são do mod). Encolher é mais opressivo que crescer, e é fácil: a cópia já é feita bloco por bloco (`Avesso.copiar`), é só pular uma linha de cada lado.

### 3.7 Volta ao normal, mas deixa uma prova

Toda distorção desta seção volta, como o dono pediu. A regra proposta: **uma vez em três, deixa uma prova pequena e verdadeira** que não estraga nada (um passo de cinza do lado de dentro da parede do fundo, que é onde o cômodo "a mais" estaria; uma tocha do jogador que foi parar no peitoril de dentro). É a regra da AF 7.3 ("toda pergunta tem resposta, às vezes") e da alpha32 (`Referente`), aplicada à casa. Sem prova, distorção vira "foi bug".

---

## 4. O mapa regenerado

O dono citou "o mapa ou partes serem regenerados". Isto é o *eerie* de Fisher no sentido mais puro: **nada onde devia haver algo**. Tudo pela F1, só de longe, só para ele.

### 4.1 Como se ele nunca tivesse estado ali

Um lugar antigo dele (a primeira base, uma mina abandonada, a ponte que ele fez; `Lugares` sabe quais são), visto de longe, chega **como o mundo gerou**: o chunk recriado a partir da semente, sem nada do que ele fez. De perto, está tudo lá. O jogo já sabe gerar o chunk original (é o que ele faz quando o mundo nasce); fazer isso num mundo à parte, só para copiar os blocos, é a parte cara.

**A versão barata.** Em vez de gerar, desenhar o chunk de verdade **sem os blocos que o jogador pôs**: o mod não sabe quais foram todos, mas sabe quais blocos são "do jogador" pela lista que a Fabric dá (tocha, tábua, vidro, porta, cama, baú: blocos que a geração do mundo quase nunca põe na superfície) e pode trocá-los por ar ou por terra no pacote. Fica imperfeito, e o imperfeito também serve.

### 4.2 O lugar que vai para outro lugar

O contrário: a casa dele (ou a mina, ou a torre) **aparece num lugar onde ele nunca construiu**, por um instante, no horizonte. Mesma técnica da 3.5, longe da casa. É a ponte com a "casa dele" da RR 6.2: o que hoje seria uma estrutura real (autorizada pelo dono em 09/12) pode estrear como miragem, que custa pouco e não fica.

### 4.3 O caminho que não acaba (sem chunk falso; o mais louco de fazer bem)

No túnel de mineração dele, um corredor de 1 por 2 em pedra lisa e reto: enquanto ele anda, sem ver, o servidor o recua oito blocos, para um ponto que **parece igual** (a `Miragem` iguala os minérios dos dois trechos antes). Ele anda, anda, e o fim do túnel não chega. Na terceira volta, uma tocha dele aparece no chão; na quarta, o túnel acaba normalmente. É o corredor de *P.T.* e do *The Exit 8* dentro do Minecraft, feito com o que o jogador cavou.

**Cuidado.** É teleporte do jogador, e é a ideia de mais risco técnico do catálogo: precisa ser relativo e preservar a direção do olhar, nunca com outro jogador por perto (ele veria o amigo pular), no máximo quatro voltas, e acaba **na hora** se ele virar para trás. Teste de servidor com o terreno do túnel exportado (`ler_mundo.py exportar`).

### 4.4 O céu errado (F2, F3)

- **O sol que volta**: por meio minuto, ao entardecer, o sol sobe de novo, e depois a noite cai de uma vez (durante uma piscada).
- **A noite que chega cedo só para ele**: o céu escurece às duas da tarde. Monstros não nascem (a hora de verdade é dia), e isso é o mais estranho: o escuro sem os sons de sempre.
- **A chuva só em cima dele**: chove para ele num dia de sol; o amigo do lado está seco.
- **A chuva que para**: no meio de uma chuva, para de uma vez, inclusive o som. O silêncio depois da chuva é o que assusta.

### 4.5 O mapa de papel (item do jogo)

O mapa de verdade dele (o item do Minecraft) não pode ser mexido para todos, porque os dados do mapa são compartilhados. Mas o mod pode mandar só a ele uma versão do mapa (o pacote de dados de mapa é por jogador) com **uma marca a mais**: um ponto onde ele não esteve, ou a casa dele desenhada duas vezes. Some na próxima atualização do mapa. Complementa o "mapa errado" do Caderno da OL.

---

## 5. A criatura

### 5.1 Ela constrói

Mods de Herobrine fazem estruturas estranhas (o *From The Fog* põe pirâmides e tira tochas). A ideia daqui é outra: ela **aprende a construir a sua casa**. Ao longo de dias de jogo, num lugar vazio entre 80 e 150 blocos da casa dele, aparece uma cópia **mal feita**: na primeira semana, só o contorno do chão, com os blocos certos; depois, as paredes até a altura do joelho; depois, uma porta no lugar onde ele tem porta; por fim, uma cama dentro. A cada etapa ela fica **um pouco mais perto** da casa de verdade.

**Base.** Construção que fica foi autorizada em 09/12 ("construções grandes, que ficam"). `AlguemEsteveAqui` já tem as regras de onde pode pôr (lugar vazio, nunca à vista). A planta vem da mesma cópia que o `Avesso` faz. É o "ele aprende a ser você" (AF 7.1) **em blocos**, que o jogador pode visitar, medir e voltar para ver se cresceu.

**O fim.** A última etapa é a cópia pronta, ao lado da casa dele. Ela não faz nada. Fica. (Ou é por ela que se entra no outro lado da próxima vez.)

### 5.2 O eco dele (F5)

Raro, de longe, depois da fase 3: ele vê **um jogador com a pele dele** andando, lá embaixo no vale, pelo caminho por onde ele mesmo passou dez minutos antes (o `Rastro` tem os pontos). O jogador falso não olha para ele, não corre, e some ao entrar atrás de alguma coisa. É o sósia antes do sósia: ele não está vendo o monstro, está vendo a si mesmo de fora.

**Onde já existe.** O *Daplegoneger* repete o passado do jogador, com voz gravada; o *Echo Protocol* copia o movimento com atraso. O nosso tem de ser diferente em três coisas: **muito mais raro** (uma vez por mundo nas primeiras horas), **sem voz** (a voz gravada do jogador é dado pessoal; o OF 7 já deixou de fora) e **só de longe**.

### 5.3 Ela usa as regras do jogo

O jogador sabe de cor o que cada bicho do Minecraft faz. Um bicho que faz outra coisa é errado sem precisar de monstro:

- **O creeper na porta.** Uma noite, um creeper de verdade nasce e fica parado do lado de fora da porta dele, olhando para ela, a noite toda. Não chia, não anda, não explode (as metas dele são trocadas pelo mod enquanto durar). Ao amanhecer, ele não queima e não vai embora: some quando ele não está olhando. Respeita "nunca matar" (ele não explode) e "nunca estragar a construção".
- **Os aldeões em silêncio.** Na vila mais perto, todos os aldeões param de fazer barulho e ficam virados para a casa dele.
- **O lobo selvagem que acompanha** de longe, do lado de fora da cerca, sem nunca chegar perto.
- **O bicho que não é empurrado** (OF P3).

Isso já tem parente no mod (`TODOS_OLHANDO`, `ANIMAIS_JOGADOR`); o que é novo é **um bicho só, uma noite inteira**, em vez de muitos por instantes.

### 5.4 O que ela carrega

O OL propôs que ela segure, do outro lado, o item que levou. Deste lado: no relance, de longe, ela está com **a ferramenta dele** na mão (a picareta encantada que ele usa; só o desenho). Quando ele confere, a dele está no inventário. É a "criatura com pedaços do jogador" da AF 7.9, no caminho mais barato.

### 5.5 Ela imita o que ele faz

A RR 4.3 propôs os hábitos que ele copia. Ideias concretas para a lista:

- ele põe tocha de um jeito (sempre na parede da esquerda, a cada 8 blocos): na caverna, aparece uma fileira de tochas **no padrão dele**, num túnel que ele não cavou;
- ele cava escada em um padrão: ao lado da escada dele, outra, com o mesmo passo, que termina numa parede;
- ele dorme sempre na mesma hora: uma noite, o som da cama dele (deitar) toca do outro cômodo quando ele ainda está acordado.

Todas usam o que já existe (`AlguemEsteveAqui` para a tocha e a escada, `tocarEventoPara` para a cama).

---

## 6. O outro lado: um mundo, não só uma casa

O OL deu à casa de lá motivo, regras e interação. O que falta é **o que há em volta dela**.

- **A volta da casa.** Hoje a cópia é a casa e pouco mais. Proposta: um anel de 30 blocos em volta, copiado do mundo de cá (o terreno, as árvores, a cerca dele), **sem cor**, e com o horizonte cortado por neblina. Ele pode sair da casa, e o que acha lá fora é o próprio quintal errado.
- **Onde ele morreu.** O lugar da última morte do jogador (o jogo guarda) existe do outro lado, costurado num canto, com a última coisa que ele perdeu ali deitada no chão.
- **A manhã de lá.** Do outro lado nunca amanhece (F2 ao contrário: lá a hora é sempre a mesma). Mas uma vez, depois de muitas visitas, amanhece: o céu clareia, e a luz mostra o que estava no escuro todo esse tempo (marcas da criatura nas paredes de dentro da casa: `MARCA_IMPOSSIVEL` já desenha marcas).
- **O amigo de lá.** Em multijogador, o amigo que não foi ao outro lado aparece lá como jogador falso (F5), parado, de costas, sem responder. Isso é dos dois lados do "um vê, o outro não".
- **O som de cá ouvido de lá.** Lá dentro, abafado, ele ouve **o mundo de cá**: o próprio cachorro latindo, a porta da casa de verdade abrindo, o amigo minerando. O outro lado está colado no de cá, com uma parede no meio.

---

## 7. Eventos novos

Cada um com o "quem fez isso?" da régua da AF 3.5.

| Evento | O que é | Técnica | Por que funciona |
|---|---|---|---|
| **A placa respondeu** | uma placa dele diz, só para ele, outra coisa: a mesma frase com uma palavra trocada | F4 | o jogador lê a placa todo dia; uma palavra é o bastante |
| **O baú arrumado** | ele abre o baú e está **organizado**: tudo em ordem, por tipo, como ele nunca deixa | troca de verdade dentro do baú, sem tirar nem pôr nada | não estraga, não some nada, e é inconfundivelmente alguém |
| **A fornalha acesa** | chegando em casa, a fornalha dele está acesa, cozinhando uma coisa que ele não pôs (com um item de lá) | real, temporário, com `AlteracoesTemporarias` | o calor de uma casa onde ninguém deveria estar |
| **A porta que ele deixou aberta** | ao sair, ele fecha a porta. Ao voltar, está aberta, e há marcas de cinza **saindo** de dentro | já existe parecido (`PORTA`, pegadas); a novidade é a direção: algo saiu | a pergunta muda de "entrou?" para "o que estava dentro?" |
| **O sino do vilarejo** | o sino da vila toca três vezes, de longe, numa noite sem nada (o som do próprio jogo) | `tocarEventoPara` | o jogo usa o sino para "invasão"; o jogador sabe o que quer dizer |
| **A cama ocupada** | ao deitar, a mensagem do jogo "Esta cama está ocupada" | a mensagem é do próprio jogo, mandada a ele | a frase mais curta e mais assustadora do Minecraft já está no jogo |
| **O pé de cana cortado** | na plantação dele, uma linha inteira foi colhida e replantada, perfeita. Os itens estão num baú perto | real, só reorganiza | trabalho feito por alguém, para ele |
| **As pegadas na neve** | em bioma de neve, pegadas (uma camada fina de neve a menos) vindo até a janela | miragem de neve | a neve é a única superfície que guarda passo no Minecraft |
| **O eco do trabalho** | ele minera um bloco; de dentro da parede, a dois blocos, alguém minera também, no mesmo ritmo, e para quando ele para | RR 4.5, com o som de quebra do próprio jogo | já proposto; fica aqui porque é a melhor ideia de som que ainda não foi feita |

---

## 8. As loucas

Separadas porque cada uma tem um risco claro. Nenhuma fere as três regras, mas algumas ficam perto delas.

1. **A sessão que continua.** Ele sai do mundo e, ao abrir de novo, a primeira coisa é o próprio personagem **não estar onde ele saiu**: está de pé no meio da sala, de frente para a parede. Nada mais. *Risco:* parecer defeito de salvamento. *Trava:* uma vez por mundo, e só depois da primeira ida ao outro lado, para ter explicação possível.
2. **O tempo perdido.** Uma piscada longa (`PISCAR`) e são três horas do jogo mais tarde, o lugar é outro (a 20 blocos, no caminho de casa), e o inventário tem um item a mais, de lá. *Risco:* em multijogador, pular o tempo de verdade afeta todos; com a F2, é só a hora dele que pula, e a de verdade continua. *Trava:* nunca durante a caçada, nunca perto de lava ou buraco.
3. **O mundo espelhado.** Por um minuto inteiro, a casa dele, de longe, está espelhada: a porta do outro lado, a janela trocada (F1, com a cópia espelhada). *Risco:* o custo de montar o chunk espelhado. *Trava:* só de longe.
4. **O chunk que não carregou.** De longe, um chunk perto da casa aparece **vazio** (o buraco até o fundo do mundo, como quando o jogo trava), e dentro dele, no fundo, uma luz. É o "foi lag?" (OF P3) levado ao extremo. *Risco:* ele achar que o mundo corrompeu. *Trava:* some em cinco segundos e nunca no chunk da casa.
5. **A contagem.** A criatura pega, uma por noite, uma tocha do caminho dele e põe **na fila**, do lado de fora da casa, enfileiradas como uma contagem. Na sétima noite, algo acontece (o que for o pico da semana). *Risco:* mexe em tocha dele (a regra da alpha14 proíbe quebrar tocha dele: aqui ela não quebra, ela **some e reaparece igual**, o que é mover; precisa da decisão do dono, porque é a primeira vez que o mod moveria uma coisa dele).
6. **O amigo que não é o amigo.** Multijogador: um vê, a 40 blocos, o amigo parado, de costas. O amigo de verdade está do outro lado do mapa, minerando. Ao chat, o amigo diz "tô na mina". *Risco:* nenhum técnico; é o "um vê, o outro não" autorizado em 09/12, levado ao corpo. Talvez a melhor desta lista.
7. **A tela de título.** Depois de uma visita ao outro lado, o mundo dele na lista de mundos tem a imagem de capa trocada: a foto é a casa dele, vista de onde a criatura costuma ficar. *Risco:* é a primeira coisa do mod fora do mundo, e o OF 7 deixou a tela de título de fora. Fica anotada, **não recomendada** sem o dono decidir.
8. **A noite sem fim.** Uma noite, só para ele, o sol não nasce no horário: a hora falsa (F2) segura o escuro por mais três minutos depois do amanhecer de verdade, até ele **sair de casa**. A luz só volta quando ele abre a porta. *Risco:* a cama de verdade já pode ser usada (é dia), e ele pode dormir; isso desmente sozinho, o que está certo.

---

## 9. O que eu não faria (mesmo louco)

- **Gravar a voz dele** e devolver (o *Daplegoneger* faz): é dado pessoal, e o repositório é público.
- **Trocar ou quebrar o que ele construiu de verdade**, mesmo voltando depois: a miragem faz o mesmo sem o risco de o desfazer falhar.
- **Prender**: toda ideia de espaço (o túnel que não acaba, a noite sem fim) tem saída que ele consegue achar sozinho.
- **Mexer em arquivo fora do mundo** (a capa do mundo, a tela de título) sem o dono decidir.
- **Mais de uma distorção por noite.** O *Layers of Fear* gasta a sua mudando tudo o tempo todo.

---

## 10. Ordem sugerida

Nada antes de ler a sessão das alpha32 a 39 que o dono está jogando. Depois:

| Passo | O que entra | Ferramenta | Por quê nesta ordem |
|---|---|---|---|
| 1 | maior por dentro (3.1) | F6 | a mais barata, nenhum risco, serve à casa |
| 2 | a janela errada (3.3), a placa respondeu (7), a cama ocupada (7) | Miragem, F4, mensagem do jogo | pequenas, cada uma uma versão |
| 3 | o céu errado (4.4) | F2, F3 | duas ferramentas novas e baratas |
| 4 | ela constrói (5.1), primeira etapa | `AlguemEsteveAqui` | autorizada; dura semanas, então começa cedo |
| 5 | o eco dele (5.2) e o amigo que não é o amigo (8.6) | F5 | o corpo do sósia, antes do sósia |
| 6 | a casa vista de longe é outra (3.4), depois a casa a mais (3.5) | F1 | a ferramenta mais cara; estreia longe e curta |
| 7 | o lugar como era (4.1) | F1 | depois de a F1 estar provada |
| 8 | a volta da casa do outro lado (6) | `Avesso` | junto do trilho A |
| 9 | o caminho que não acaba (4.3) | teleporte | a de mais risco, por último |

Cada passo: teste de servidor (o que chega ao alvo e só a ele, que volta, que limpa), fotos do cliente para F1, F2, F3, F6, uma linha de log, a família registrada (`Familias`) e, se fala com o jogador por conta própria, a `Atencao`.

## 11. Limites

- Nada disto foi feito nem testado. O que diz "conferido" foi lido no código da `main` em `bd9a9ec`.
- As técnicas F1 a F6 são de pacotes que o jogo usa normalmente; **não conferi** na 26.2 os nomes exatos, nem como o servidor reenvia a hora e a chuva (F2 e F3 dependem disso). Primeira coisa a fazer em cada uma: abrir a classe do jogo pelo `minecraft-dev` e um teste de servidor que só manda e confere.
- A F1 (chunk falso) é a de mais risco: o cliente usa os blocos que vê para colidir e para a luz. As distâncias da seção 2 são estimativas.
- As referências (Layers of Fear, Visage, House of Leaves, os mods de sósia) vêm de críticas, de ensaios e das páginas dos próprios mods, não de entrevistas de quem os fez.

## Fontes

- Layers of Fear: [Game Developer, "unstable level design"](https://gamedeveloper.com/audio/terrifying-players-with-unstable-level-design-in-i-layers-of-fear-i-), [Bit-Tech](https://www.bit-tech.net/reviews/gaming/layers-of-fear-review/2/), [Game Informer](https://gameinformer.com/games/layers_of_fear/b/pc/archive/2016/02/19/layers-of-fear-review-gameinformer), [PCWorld](https://www.pcworld.com/article/3035541/layers-of-fear-review-an-unsettling-subversion-of-expectations.html).
- House of Leaves: [Solarz (UMCS)](https://www.journals.umcs.pl/nh/article/download/5798/4074), [Jones (LVC)](https://portal.lvc.edu/vhr/articles/jones.pdf), [Interstices](https://interstices.ac.nz/index.php/Interstices/article/download/412/404).
- Visage: [GamesRadar](https://www.gamesradar.com/visage-is-the-lovechild-of-pt-and-allison-road-and-is-way-eerier-than-both), [Game Informer](https://www.gameinformer.com/review/visage/visage-review-awesome-apprehension), [Wccftech](https://wccftech.com/review/visage-terrifying-mystifying-satisfying).
- O efeito Vertigo: [Wikipedia, dolly zoom](https://en.wikipedia.org/wiki/Dolly_zoom), [Adobe](https://www.adobe.com/creativecloud/video/production/cinematography/camera-shots-and-angles/dolly-zoom-shot.html).
- Sósias em mods de Minecraft: [Daplegoneger](https://www.curseforge.com/minecraft/mc-mods/daplegoneger), [Echo Protocol](https://www.curseforge.com/minecraft/mc-mods/echo-protocol), [The Mimic](https://www.curseforge.com/minecraft/mc-mods/the-mimic-horror), [Fear Mimic](https://www.curseforge.com/minecraft/mc-mods/fear-mimic).
- Herobrine e construções estranhas: [From The Fog](https://www.curseforge.com/minecraft/mc-mods/from-the-fog), [PC Gamer, Herobrine](https://www.pcgamer.com/minecraft-herobrine-story-creepypasta-explained).
- Bases já citadas no OF (ansiedade e medo, Eternal Darkness, Dredge, Darkwood, Blair Witch): ver as fontes de `2026-12-10-o-que-falta.md`.
