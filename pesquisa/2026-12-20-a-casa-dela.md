# A casa dela (20/12/2026, tarde) — SPOILERS

A sessão curta de 20/12 com a alpha49 e o pedido que veio depois dela. Para quem vai fazer, não para o dono.

## 1. A sessão (14h05, uns 18 minutos de jogo, fase 4)

O que ele contou: "adorei a parte em que deu aquele você está sendo observado, e recusou eu de dormir, porque ele estava perto da casa, sem barulho sem nada, eu vi como se ele estivesse observando a casa naturalmente".

O que o log diz que foi:

- 7624 s: **a trapaça, degrau 2** (`TRAPACA estava_la`). A criatura nasceu de pé no lugar onde ele tinha usado o `/time` (a 46 blocos, na beira do terreno da casa), modo OCUPADO, virada para ele. Ele a viu a 21 blocos, com pouca luz (luz=5), e ela dissolveu dois segundos depois.
- 7653 s: **a cama recusou** com `motivo=VERDADE porque=visto`: ele a tinha visto menos de dois minutos antes. A segunda tentativa, aos 7694 s, deixou dormir.
- Ele apertou K três vezes entre 7651 e 7655 s (o susto marcado foi esse momento, não a espreita que veio depois).

Ou seja: o momento de que ele mais gostou foi a soma de duas peças que não foram pensadas juntas: um corpo parado, sem som, que **não faz nada**, perto da casa; e a cama que conhece a regra. Isso é a direção.

Outras linhas:

- O espelho funcionou (`AVESSO espelho visita=2`). Ele saiu de lá em 16 s andando para longe.
- O cercado amanheceu em fila (`CERCADO arrumou forma=FILA n=2`) e os bichos foram soltos quando ele chegou perto. Sem marca.
- Ele usa `/time` e `/gamemode` para jogar (passar a noite, arrumar coisas): seis notas em vinte minutos, três subiram a escada. É ele que avança a escada, mais rápido do que a proposta imaginou. Bom: foi o degrau 2 que deu o momento. Mas o degrau 4 vai chegar logo.
- Uma segunda aparição do degrau 2 (`M004`, 8013 s) nasceu **dentro do terreno da casa**, a 33 blocos, com ele dormindo numa outra cama; ninguém a viu. Não é defeito, mas o lugar da trapaça pode ser a casa (ele usa o comando em casa).
- `CENA ... FIM motivo=GOLPE_SEM_MOMENTO`: a ameaça terminou sem o golpe. Não é desta leva.

## 2. O pedido

"Explorar e aprofundar o que já temos e pegar mais referenciais"; "sentir o mod vivo, como uma mecânica inteira nova, de aprender a lidar com isso, enquanto tudo progride"; "interações diversas com a casa do jogador, as criaturas em volta cada vez mais estranhas, o jogador ser impedido de quebrar a própria casa pela criatura, como se a casa fosse dela"; "pode seguir sem depender das minhas ideias".

## 3. Referências

- A casa que deixa de ser segura é o Quarto 302 de *Silent Hill 4*: o lugar que cura passa a ter aparições ([GameRant](https://gamerant.com/silent-hill-4-series-highlight-room-302/), [PC Gamer sobre salas seguras](https://www.pcgamer.com/the-art-of-crafting-the-perfect-videogame-safe-room)). A lição de projeto, de uma palestra da GDC 2021 resumida pela Game Developer: achar os lugares que o jogador acha seguros e invadi-los, sem nunca tirar de vez a sensação de segurança ([Game Developer](https://gamedeveloper.com/design/10-horror-game-design-tips)).
- O que assusta em casa de noite é o que a imaginação põe em cada barulho e canto escuro ([Dread Central](https://www.dreadcentral.com/editorials/491646/a-fine-house-of-horrors/)).
- A figura parada do lado de fora da janela é um gênero inteiro (*The Thing at the Window*, *The Man in the Window*, *Silent Watcher*). Dos comentários de jogadores: assusta porque **não se mexe** e porque a luz esconde os detalhes de longe; e regras de perda pouco claras viram frustração ([Steam, The Thing at the Window](https://store.steampowered.com/app/1135560/The Thing at the Window), [itch.io, The Man In The Window](https://xanderhacking.itch.io/the-man-in-the-window-demo)).
- Quanto menos se sabe de uma coisa, mais o jogador projeta nela ([GamesRadar](https://www.gamesradar.com/horror-gamings-iconic-antagonists-sow-fear-through-ignorance)).

## 4. Propostas, na ordem

### 4.1 A casa é dela (alpha50)

Ele tenta quebrar um bloco da própria casa, e a casa não deixa. Regras de forma:

- Só blocos de construção (não terra, pedra natural, areia, folha, planta, minério, tronco), a até doze blocos da cama da casa, e só da fase 3 em diante, depois da primeira ida ao outro lado (é lá que a casa "passou a ser dela").
- **A segunda tentativa no mesmo bloco sempre quebra** (a mesma regra da cama: nunca prende). E nunca porta, alçapão, cama, baú.
- Quando: com ela por perto ou vista há menos de dois minutos (verdade, como a cama), ou de noite, numa noite em três por hash. Quem aprende a regra aprende "à noite, a casa é dela".
- A resposta é uma só, e sem som do mod: o bloco não quebra, a rachadura volta, e da primeira vez na vida do mundo uma frase no formato do jogo, na barra de ação ("Isso não é seu."). Depois, só o bloco que não quebra. Uma batida baixa, do outro lado do bloco, uma em três vezes.
- Não soma na afronta (é a casa dele). Não gasta atenção (é resposta a uma ação dele). Família CABECA.

### 4.2 Ela olha a casa (alpha50)

O que ele viu por acaso, como coisa própria: um quarto tipo do Ocupado (`OLHA`). De noite, com ele em casa, ela de pé lá fora, a 22-45 blocos da cama, num lugar que se vê da casa, **virada para a casa, não para ele**, sem som e sem andar. Vista, continua olhando a casa um instante e dissolve; sem ser vista, some em um minuto. Ele chegando perto (18 blocos), some. Não repete em dois dias seguidos, como os outros. Alimenta a cama (é uma aparição vista).

### 4.3 Os bichos cada vez mais estranhos (alpha50)

O item 3 da proposta 4.4 de 20/12, que ficou para depois: um bicho que não é dele (de criação, solto, sem dono) passa a segui-lo de longe, a uns doze blocos, e **para quando é olhado** (fica sem IA enquanto está na tela, de cara para ele). Dois minutos, depois volta a ser bicho. Da fase 3 em diante, de dia e de noite, uma vez por dia por hash. Na fase 4, dois ao mesmo tempo. Mesma receita dos bichos parados: etiqueta, solta ao fechar, ao carregar, por tempo.

### Ficou para depois

- A casa que muda por dentro entre uma noite e outra (o *P.T.*), feita de miragens.
- A criatura vista de dentro da casa, numa janela, por um instante (precisa achar as janelas).
- Mais respostas da casa no formato do jogo, se a "Isso não é seu." funcionar com ele.
