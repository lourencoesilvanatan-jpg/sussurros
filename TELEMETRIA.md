# Telemetria da 0.4.3-exp1

A telemetria da 0.4.2a-test foi mantida. A 0.4.3-exp1 adiciona gameplay experimental e preserva os mesmos IDs de manifestação/cena para comparar percepção e comportamento.
Desde a 0.9.0-alpha30 o log começa ligado e a escolha fica guardada (`/sussurros debug off` desliga até alguém ligar de novo; `config/sussurros-log.properties`). Tudo abaixo só é escrito com o log ligado. Cada abertura de mundo escreve a linha `# Sussurros <versão> - mundo aberto em <data>`, que o analisador ignora e que o `--ultima` dele usa para ficar só com a última abertura. Arquivo com mais de 50 MB vira `sussurros-debug.anterior.log` na abertura seguinte.

## IDs
- `M001, M002...` cada Hóspede (manifestação), do nascimento ao sumiço. Vale para todas as origens
  (DIRETOR, OLHO, COMANDO); a origem aparece em `origem=`. O ID fica na própria criatura.
- `C001, C002...` cada cena: `VOLTOU_COM_VOCE` (casa) e `AMEACA` (sequência de ameaça).
- Os dois contadores são simples (+1). Reiniciam quando o mundo/servidor fecha. Não são salvos.

## Linhas novas

### Hóspede
```
HOSPEDE id=M017 criado origem=DIRETOR evento=PRESENCA modo=OBSERVAR pos=(x,y,z) dist=27.4 motivoPosicao=RASTRO idadeRastro=62s distRastro=27 cena=-
HOSPEDE id=M017 primeira vista: origem=DIRETOR evento=PRESENCA aprende=sim
HOSPEDE id=M017 PERCEBEU n=1 dist=27.4 ang=39 luz=5 modo=OBSERVAR
HOSPEDE id=M017 PERCEBEU n=2 dist=22.8 ang=31 luz=4 modo=ESPREITAR foraDaTela=6.5s
HOSPEDE id=M017 ENCAROU n=1 dist=25.8 ang=8 luz=5 modo=OBSERVAR
HOSPEDE id=M017 sumiu motivo=VISTO_DEMAIS viveu=19s dist=24.0 vezesNaTela=2 reposicoes=1
```
- `PERCEBEU` = entrou na sua tela (cone ~45°). Só repete depois de pelo menos 1 s fora da tela
  (`foraDaTela`), para não encher o log quando ele fica na borda.
- `ENCAROU` = você olhou direto (cone ~15°). Uma vez por criatura.
- `ang` = graus entre o centro da sua visão e ele. `luz` = luz efetiva no lugar dele (0–15).

`motivoPosicao`:
- `NORMAL ang=.. distSorteada=.. tentativa=..`: lugar sorteado em volta de você.
- `RASTRO idadeRastro=..s distRastro=..`: um ponto por onde você passou.
- `ROTA chunk=(cx,cz)`: um chunk onde você costuma passar.
- `TUMULO`, `BORDA_DA_VELA`.
- `CENA_CASA+...`: o mesmo, dentro da cena de casa.

`motivo` do sumiço: `TEMPO_ESGOTADO`, `ZONA_CALMA`, `CHEGOU_PERTO`, `VISTO_DEMAIS`, `ENCARADO_DEMAIS`
(caça), `TOCOU`, `FERIDO`, `PERDEU_CONTATO` (espreita esgotou), `SUMIR` (espreita sorteou sumir),
`LIMITE_DA_CENA`, `SUBSTITUIDA_POR_COMANDO`, `SEM_ALVO`.

### Espreita
```
ESPREITA id=M017 step=1/3 acao=APROXIMAR dist=31.2->22.8 motivo=RASTRO+COBERTURA cabecaVisivel=sim idadeRastro=62s candidatos=9 pos=(x,y,z)
ESPREITA id=M017 step=2/3 acao=FICAR dist=22.8 motivo=SORTEIO
ESPREITA id=M017 step=2/3 acao=FICAR dist=22.8 motivo=SEM_LUGAR pretendia=TROCAR_LADO
ESPREITA id=M017 step=3/3 acao=SUMIR dist=20.1
ESPREITA id=M017 step=fim/3 acao=PERDEU_CONTATO dist=20.1
```
`acao`: `APROXIMAR`, `TROCAR_LADO`, `FICAR`, `SUMIR`, `PERDEU_CONTATO`. `motivo` do lugar: `RASTRO`, `COBERTURA`,
`RASTRO+COBERTURA`, `NORMAL`. `candidatos` = quantos lugares válidos ele comparou.

### Cenas
```
CENA id=C003 tipo=VOLTOU_COM_VOCE INICIO teste=nao espera=14s
CENA id=C003 etapa=RASTRO som=3xPASSO+ESTALO motivoPosicao=RASTRO idadeRastro=48s pos=(x,y,z) dist=19.0
CENA id=C003 etapa=PORTA porta=(x,y,z) acao=MEXEU_DUAS_VEZES habitual=sim dist=6.2
CENA id=C003 etapa=PRESENCA manifestacao=M021 anuncio=nenhum      (ou PULADA motivo=FASE_2 / SEM_LUGAR)
CENA id=C003 etapa=SILENCIO duracao=117s silencioAte=4312s
CENA id=C003 FIM

CENA id=C004 tipo=AMEACA INICIO obsessao=63 V=71 fase=3
CENA id=C004 etapa=ESPREITA manifestacao=M022
CENA id=C004 etapa=PAUSA (perdeu contato) duracao=22s
CENA id=C004 etapa=GOLPE aguardando escuro (até 120s)
CENA id=C004 etapa=GOLPE evento=ATRAS manifestacao=M023
CENA id=C004 FIM motivo=GOLPE_CONCLUIDO obsessao=66->26
```
Fim da ameaça: `GOLPE_CONCLUIDO`, `GOLPE_SEM_MOMENTO`, `SEM_LUGAR`, `TEMPO_ESGOTADO`.
O Hóspede criado por uma cena traz `cena=C00x` na linha `criado`.

### Silêncio
```
SILENCIO inicio motivo=POS_AMEACA cena=C004 duracao=213s silencioAte=4525s
SILENCIO fim motivo=POS_AMEACA cena=C004
```
`motivo`: `POS_AMEACA`, `PRESSAO_ALTA`, `TEMPO_ESCALANDO` (os três são o estado RECUANDO) e `FIM_CENA_CASA`.
Uma linha no começo e uma no fim, nada no meio.

### Eco
```
ECO origemAcao=QUEBRA idade=143s posOriginal=(x,y,z) posSom=(x,y,z) motivo=LUGAR_DA_ACAO distOriginal=14 distSom=14.2
ECO origemAcao=PORTA idade=61s posOriginal=(...) posSom=(...) motivo=RASTRO idadeRastro=40s distSom=17.9
ECO origemAcao=QUEBRA idade=12s posOriginal=(...) posSom=(...) motivo=PERTO distSom=12.0
```
Todo eco repete o som de uma ação sua (`QUEBRA` de bloco ou `PORTA`). `motivo` diz de onde o som saiu:
`LUGAR_DA_ACAO` (onde você fez), `RASTRO`, `DIRECAO_DE_CASA`, `PERTO` (ponto sorteado perto),
`PERTO_CADEIA` (eco mais perto, continuação de uma cadeia).

### Seleção (intensidade-alvo + evento escolhido)
```
SELECAO estado=ESCALANDO modo=NORMAL V=66 alvoBase=17.0 bonusObsessao=5.0 bonusV=1.9 abatimento=0.0 alvoFinal=23.9 maisForte=30 escolhido=PRESENCA intensidade=22
SELECAO estado=TESTANDO modo=NORMAL V=44 alvo=- escolhido=ECO intensidade=10
```
`alvo=-` fora de ESCALANDO (lá a intensidade-alvo não existe). Substitui a antiga linha `alvo:`.
Vem logo depois da linha `escolha[...]` (pesos) e antes do `EVENTO`.

### Resumo de cada minuto e `/sussurros memoria`
Ganharam `manifestacaoAtiva=M017` (ou `-`) e `cenaAtiva=C003` (ou `-`).

### Reação (mudou na 0.8.1)

A linha `REACAO` tem o mesmo formato, mas quatro campos mudaram de significado:

- `giro`: passa a contar em rampa. Abaixo de 30° vale zero; de 60° para cima vale o máximo. Antes era um corte em 60°.
- `olhou=true`: depois do giro, ele ficou de frente para a fonte. Já estar virado para lá por acaso não conta.
- `fugiu=true`: acelerou ou começou a correr, e não foi na direção da fonte. `fugiu` e `investigou` não aparecem mais juntos.
- `investigou=true`: mudou de rumo para a fonte. Quem já vinha andando para ela não investigou.

`percepção confirmada pela reação` agora só aparece quando ele virou 45° ou mais e ficou olhando para a fonte.

Linha nova, quando há teleporte, respawn ou volta de outra dimensão:

```
SALTO: teleporte, respawn ou portal; leitura cancelada e Rastro esquecido
```

A punição `indiferença: assombração avança 300 s` só conta eventos com `obs` de 0,70 ou mais.

## Exemplo de reconstrução
```
HOSPEDE id=M017 criado ... motivoPosicao=RASTRO idadeRastro=62s       -> nasceu onde você estava 62 s antes
HOSPEDE id=M017 PERCEBEU n=1 ...                                       -> você o viu
ESPREITA id=M017 step=1/3 acao=APROXIMAR ... motivo=RASTRO+COBERTURA   -> você desviou; ele chegou mais perto, atrás de algo
HOSPEDE id=M017 PERCEBEU n=2 ... foraDaTela=7.0s                       -> você o reencontrou
HOSPEDE id=M017 sumiu motivo=VISTO_DEMAIS ...                          -> sumiu
SILENCIO inicio motivo=POS_AMEACA cena=C004 ...                        -> o Diretor deu silêncio
```


## 0.4.3-exp1 — cena de túnel
A cena experimental usa o mesmo `cenaId` das outras composições. Procure por:

- `CENA id=C... tipo=ALGO_NO_TUNEL INICIO`
- `etapa=ECO` — repete uma quebra recente do próprio jogador
- `etapa=RUIDO` — pano, madeira ou arrasto vindo do rastro/túnel
- `etapa=PRESENCA manifestacao=M...` — Hóspede em ESPREITAR, sem anúncio
- `FIM_CENA_TUNEL` — silêncio de 60–100 s após a composição

A postura visual do Hóspede agora também recebe o modo sincronizado (`OBSERVAR`, `ESPREITAR`, `ESPERAR`, `CACAR`), mas isso não adiciona uma linha de log por frame.

## 0.5.0-alpha1 — contexto e mundo

### Contexto
Quando o tipo de lugar muda:
```
CONTEXTO OUTRO -> ABERTO
CONTEXTO ABERTO -> CASA
```
A linha `SELECAO` agora inclui `contexto=CASA|SUBSOLO|ABERTO|FLORESTA|OUTRO`.

### SINAL
```
SINAL contexto=SUBSOLO tipo=ECO_CURTO_DA_ACAO semCriatura=sim pos=(x,y,z) dist=18.4
SINAL contexto=CASA tipo=PORTA_SEM_MOVER semCriatura=sim pos=(x,y,z) dist=5.2
```
O ponto importante é `semCriatura=sim`: o jogador pode reagir ao evento, mas não existe manifestação para encontrar.

### Cena de campo
```
CENA id=C007 tipo=LINHA_DAS_ARVORES INICIO teste=nao ladoInicial=esquerda espera=13s
CENA id=C007 etapa=PRIMEIRA manifestacao=M031 cobertura=sim ang=-74 dist=38.0 anuncio=nenhum
CENA id=C007 etapa=PAUSA duracao=21s
CENA id=C007 etapa=SEGUNDA manifestacao=M032 cobertura=sim ang=61 dist=25.1 anuncio=nenhum
CENA id=C007 etapa=SILENCIO duracao=101s silencioAte=...
SILENCIO fim motivo=FIM_CENA_CAMPO cena=C007
CENA id=C007 FIM
```

### Tocha
```
TOCHA acao=PISCOU pos=(x,y,z)
TOCHA acao=LEVOU pos=(x,y,z)
```
`PISCOU` é o comportamento comum; `LEVOU` fica reservado para fase 4 + obsessão alta e continua raro.

## 0.5.0-alpha2 — memória física

### Contexto FLORESTA
A transição pode aparecer como:
```
CONTEXTO ABERTO -> FLORESTA
CONTEXTO FLORESTA -> OUTRO
```
`SELECAO` pode mostrar `contexto=FLORESTA`.

### SEGUIDOR
```
SEGUIDOR pontos=4 idade=81s->54s dist=31.0->16.2 semCriatura=sim
```
- `pontos`: quantidade de posições reais do Rastro usadas;
- `idade`: idade do primeiro e último ponto da sequência;
- `dist`: distância atual desses pontos ao jogador;
- `semCriatura=sim`: o evento não materializou o Hóspede por conta própria.

### Marcos persistentes
Quando uma reação forte cria um marco novo:
```
MARCO criado evento=PRESENCA pos=(x,y,z)
```
Ao entrar novamente no chunk:
```
MARCO revisitado chunk=(cx,cz) pendente=sim
```
Se a oportunidade natural não disparar:
```
MARCO revisitado: o lugar foi reconhecido, mas ficou quieto desta vez
```

### Cena Foi aqui
```
CENA id=C011 tipo=FOI_AQUI INICIO teste=nao espera=9s contexto=FLORESTA marcoExato=(x,y,z)
CENA id=C011 etapa=ECO memoriaDoLugar=sim som=ESTALO motivoPosicao=MARCO_EXATO pos=(x,y,z) dist=17.0
HOSPEDE id=M044 criado ... motivoPosicao=CENA_MARCO+MARCO_EXATO distMarco=2.2 cobertura=sim cena=C011
CENA id=C011 etapa=PRESENCA manifestacao=M044 memoriaDoLugar=sim anuncio=nenhum
CENA id=C011 etapa=SILENCIO duracao=91s silencioAte=...
SILENCIO fim motivo=FIM_CENA_MARCO cena=C011
CENA id=C011 FIM
```
Marcos antigos podem mostrar `marcoExato=nao`; nesse caso a cena continua usando Rastro/cobertura/fallback.

### Geometria adaptativa
A estratégia é gravada junto do motivo de spawn quando não for sobrescrita por uma escolha mais específica. Para investigar diferenças por perfil, compare o resumo dos traços (`cautela`, `confronto`, `fuga`) com o `ang=` das manifestações e com `contexto=`.

### Estado visual após percepção
Não há log por frame. O primeiro `PERCEBEU` continua sendo a referência temporal: depois dele, a entidade sincroniza o estado visual usado pelo modelo para reduzir discretamente a postura torta.

---
## 0.5.0-alpha3 — Vestígios e Contramedidas

### Cinza Pálida
Quando uma manifestação natural qualificada deixa resíduo:
```
VESTIGIO CINZA motivo=VISTO_DEMAIS manifestacao=M014 pos=(x,y,z)
```

### Sino Oco
```
SINO tocado usos=3
SINO resposta=HOSPEDE manifestacao=M014 dist=23.7
SINO resposta=RASTRO idade=84s pos=(x,y,z)
SINO resposta=ISCA_RASTRO idade=61s pos=(x,y,z)
SINO resposta=SILENCIO
```
`ISCA_RASTRO` só passa a ser possível depois de uso repetido: significa que havia Hóspede perto, mas a resposta foi desviada para outro ponto.

### Fio de Vigília
```
VIGILIA armada pos=(x,y,z) raio=6.0 duracao=180s
VIGILIA rompeu manifestacao=M021 distCentro=4.3 pos=(x,y,z)
VIGILIA expirou intacta pos=(x,y,z)
```
O rompimento não é sorteio: exige a entidade ativa realmente entrar no raio naquele segundo.

---
## 0.5.0-alpha4 — Marcas e Soleiras

### PEGADAS
```
PEGADAS pontos=6 sentido=RECENTE idade=93s->51s distFim=18.3 semCriatura=sim vestigio=sim
```
Em evento forçado, `vestigio=nao`; comandos de teste não criam memória persistente.

### Isca Pálida
```
ISCA armada pos=(x,y,z) duracao=120s
ISCA ignorada atendidas=4 chance=0.24
HOSPEDE id=M... criado ... motivoPosicao=ISCA distIsca=...
ISCA expirou pos=(x,y,z)
```
A chance de ignorar cresce apenas depois de a isca ter funcionado algumas vezes.

### Vestígios
```
OLHO vestigio tipo=PEGADAS idade=71s dist=22 pos=(x,y,z)
SINO resposta=VESTIGIO tipo=VIGILIA idade=114s pos=(x,y,z)
```
São coordenadas persistentes reais, não manifestações ativas.

### Cena da janela
```
CENA id=C014 tipo=DO_OUTRO_LADO_DO_VIDRO INICIO teste=nao espera=11s
HOSPEDE id=M052 criado ... motivoPosicao=CENA_JANELA+JANELA vidro=(x,y,z) cena=C014
CENA id=C014 etapa=APARICAO manifestacao=M052 vidro=(x,y,z) anuncio=nenhum
CENA id=C014 etapa=VIU_ATRAVES_DO_VIDRO manifestacao=M052
CENA id=C014 etapa=TOQUE_NO_VIDRO
CENA id=C014 etapa=SILENCIO duracao=73s silencioAte=...
CENA id=C014 FIM
```
`TOQUE_NO_VIDRO` só aparece quando o jogador não encontrou a presença imediatamente.

### Aparência
Variação corporal e olhos pálidos são apresentação cliente e não geram uma linha por frame. Use o ID `M...` para correlacionar uma manifestação visual com os eventos normais de telemetria.

---
## 0.6.0-alpha1 — O Mundo Já Estava Errado

### Presságios
Presságios existem fora do seletor normal e nunca contam para aprendizado:
```
PRESSAGIO tipo=ANIMAIS_VAZIO fase=0 contexto=ABERTO semAprendizado=sim
PRESSAGIO tipo=LUZ_DISTANTE fase=0 contexto=SUBSOLO semAprendizado=sim
```

### Orçamento atmosférico
O resumo por minuto e `/sussurros memoria` incluem `atm=`. É um orçamento curto separado de pressão/obsessão; eventos ambientais gastam pontos e o valor regenera lentamente.

### Animais
```
ANIMAIS tipo=VAZIO qtd=4 duracao=5s semCriatura=sim
ANIMAIS tipo=JOGADOR qtd=3 duracao=4s semCriatura=sim
ANIMAIS tipo=MOVIMENTO qtd=2 duracao=5s semCriatura=sim
```

### Luz Errada
```
LUZ_ERRADA tipo=FANTASMA pos=(x,y,z) duracao=7s semCriatura=sim
LUZ_ERRADA tipo=PISCA pos=(x,y,z) semCriatura=sim
LUZ_ERRADA tipo=MIGRA pos=(x,y,z) semCriatura=sim
LUZ_ERRADA tipo=SEQUENCIA qtd=3 semCriatura=sim
LUZ_ERRADA tipo=QUEBROU_COM_DROP pos=(x,y,z) semCriatura=sim
```
`QUEBROU_COM_DROP` existiu até a alpha14 e quebrava a tocha de verdade. Desde a alpha15 é `CAIU miragem=sim`: todas as alterações de luz são temporárias e só para o jogador.

### Mundo fora do lugar
```
OBJETO tipo=CAMINHO_MUDOU pos=(x,y,z) duracao=73s
OBJETO tipo=MARCA_IMPOSSIVEL pos=(x,y,z) duracao=183s
OBJETO tipo=NAO_FOI_VOCE porta=BlockPos{...} semCriatura=sim
PASSAGEM lado=esquerda semCriatura=sim
VESTIGIO tipo=CINZA_RASTRO pos=(x,y,z) semCriatura=sim
SINAL_DISTANTE pos=(x,y,z) dist=31.4 semCriatura=sim
RUIDO_RETORNO origemAcao=QUEBRA idade=102s pos=(x,y,z)
TRILHA_INTERROMPIDA pontos=4 fim=(x,y,z) semCriatura=sim
```

### Microcenas ambientais
```
ATMOSFERA cena=TODOS_OLHANDO teste=nao contexto=FLORESTA
ATMOSFERA cena=LUZ_NO_FIM teste=nao contexto=SUBSOLO
ATMOSFERA cena=PASSOU_PELA_MINA teste=nao contexto=SUBSOLO
ATMOSFERA cena=O_CAMINHO_MUDOU teste=nao contexto=ABERTO
ATMOSFERA cena=HA_ALGO_NO_CURRAL teste=nao contexto=CASA
ATMOSFERA cena=NAO_FOI_VOCE teste=nao contexto=CASA
ATMOSFERA cena=MARCA_IMPOSSIVEL teste=nao contexto=OUTRO
```

### Contexto com histerese
Transições ambientais não domésticas aparecem somente depois de estabilidade:
```
CONTEXTO OUTRO -> FLORESTA (estavel=4s)
CONTEXTO CASA -> ABERTO (estavel=2s)
CONTEXTO OUTRO -> CASA (estavel=0s)
```

### Estruturas
```
ESTRUTURA gerada=MARCO_ESTRADA pos=BlockPos{...} foraDaTela=sim
ESTRUTURA gerada=POSTO_VIGILIA pos=BlockPos{...} foraDaTela=sim
ESTRUTURA gerada=NICHO_SELADO pos=BlockPos{...} foraDaTela=sim
ESTRUTURA descoberta=POSTO_VIGILIA pos=(x,y,z)
```

### Caderno
O Caderno não revela coordenadas no log nem no HUD; os seus estágios são derivados de vestígios, estruturas e contramedidas já persistidas. `CADERNO_USOS` existe apenas para diagnóstico/progressão futura.

## 0.8.1 — evento sorteado que não coube

Antes, quando o evento sorteado não conseguia executar (sem chão livre, sem ponto do Rastro, sem orçamento), a linha `SELECAO` aparecia sem `EVENTO` depois e o ciclo era perdido. Agora o Diretor sorteia outro, até três por segundo:

```
SELECAO estado=ESCALANDO modo=NORMAL contexto=SUBSOLO V=73 ... escolhido=TRILHA_INTERROMPIDA intensidade=15
SELECAO falhou evento=TRILHA_INTERROMPIDA tentativa=1/3
SELECAO estado=ESCALANDO modo=NORMAL contexto=SUBSOLO V=73 ... escolhido=VESTIGIO intensidade=12
EVENTO VESTIGIO (estado=ESCALANDO, obs=0.50, pressao=12)
```

Se nenhuma das três tentativas couber, ele espera de 15 a 30 s antes de tentar de novo, sem mexer na agenda:

```
SELECAO sem lugar: nada coube agora; tenta de novo em 22s
```

Para conferir: toda linha `SELECAO ... escolhido=` é seguida de `EVENTO` ou de `SELECAO falhou`.

## 0.8.1 — silêncio de verdade

Quando o mundo emudece para um jogador (música e som ambiente cortados, mobs em volta sem som de fundo por alguns segundos):

```
SILENCIO_REAL motivo=APARICAO duracao=25s mobs=6
SILENCIO_REAL motivo=SINAL duracao=15s mobs=0
SILENCIO_REAL motivo=PRESSAGIO duracao=15s mobs=3
```

`APARICAO` sai logo depois de `HOSPEDE ... criado`, em cerca de 70% das vezes. `SINAL` e `PRESSAGIO` são os avisos falsos: o mesmo silêncio, sem criatura.

## 0.8.1 — vulto distante

```
HOSPEDE id=M004 criado origem=DIRETOR evento=VULTO modo=VULTO pos=(...) dist=63.2 motivoPosicao=VULTO dist=63 altura=+7 cena=-
HOSPEDE id=M004 PERCEBEU n=1 dist=61.0 ang=38 luz=15 modo=VULTO
HOSPEDE id=M004 sumiu motivo=VULTO_MIRADO viveu=6s dist=60.4 vezesNaTela=1 reposicoes=0
```

Motivos de sumiço do vulto: `VULTO_MIRADO` (o jogador mirou nele por um segundo), `CHEGOU_PERTO` (chegou a 36 blocos) e `TEMPO_ESGOTADO` (ninguém olhou). `altura` é quantos blocos ele está acima ou abaixo do jogador.

## 0.8.1 — sumiço rápido e avistamento

Motivos novos de sumiço:

| Motivo | Quando |
|---|---|
| `VULTO_MIRADO` | o vulto entrou no miolo da tela (30° do centro) |
| `VULTO_VISTO` | o vulto ficou 0,5 a 0,8 s na borda da tela |
| `VULTO_DESVIOU` | o vulto foi visto e saiu da tela |
| `SUMIU_NO_DESVIO` | presença com ousadia menor que 4: foi olhada direto e o jogador desviou |

Para conferir o pedido "não dar tempo de focar": entre `PERCEBEU` e `sumiu` de um vulto ou de uma presença com ousadia baixa deve passar, no máximo, um segundo.

Linhas novas:

```
avistamento encarado: conta como reação (c 0.00 -> 0.35)
OLHO usado fase=1 tempo=742 (+90)
```

A linha de cada minuto ganhou `tempo=NNN` (segundos de assombração acumulados), logo depois de `fase=`. As fases começam em 600, 1800, 3300 e 5400. Usar o Olho soma 90, ler uma página soma 60 e a punição por indiferença soma 300.

## 0.8.1 — miragens

As linhas de luz ganharam `miragem=sim` quando o bloco existe só para o jogador:

```
LUZ_ERRADA tipo=FANTASMA miragem=sim pos=(-569,49,602) duracao=31s semCriatura=sim
LUZ_ERRADA tipo=APARECE miragem=sim pos=(...) semCriatura=sim
LUZ_ERRADA tipo=VERMELHA miragem=sim pos=(...) semCriatura=sim
```

Quando a miragem se desfaz:

```
MIRAGEM fim motivo=LUZ_FANTASMA por=CHEGOU_PERTO pos=(-569,49,602)
MIRAGEM fim motivo=TOCHA_VERMELHA por=TEMPO pos=(...)
```

Se o jogador clica na miragem, o jogo a desfaz sozinho na hora e não há linha de log; a linha `MIRAGEM fim` aparece depois, quando o tempo dela vence.

## 0.9.0-alpha1 — sentidos, eventos novos e caçada

### Eventos novos

```
ECO_PASSOS janela=31s
VIGIA falsa forca=0.62 duracao=22s
NEBLINA forca=0.58 duracao=94s
CANTIGA pos=(x,y,z) dist=33
PRENUNCIO real=nao luz=1 assobio=nao
PRENUNCIO real=sim luz=0 assobio=sim
```

`PRENUNCIO real=sim` sai no começo de toda caçada; `real=nao` é o evento que só avisa. `luz` é quantas luzes falharam.

### Caçada

Toda linha começa por `CACA id=M...` (o mesmo ID da manifestação).

```
CACA id=M031 AVISO -> PERSEGUE motivo=FIM_DO_AVISO
CACA id=M031 piscar n=2 dist=18.4
CACA id=M031 atalho n=1 de=22 para=11
CACA id=M031 abriu porta pos=x, y, z
CACA id=M031 ferido n=1 recuou=sim
CACA id=M031 PERSEGUE -> ESPERA_VELA motivo=ALVO_NA_VELA soprar=nao
CACA id=M031 soprou a vela
CACA id=M031 PERSEGUE -> ATRAVESSA motivo=SEM_CAMINHO bloco=x, y, z
CACA id=M031 ATRAVESSA -> PERSEGUE motivo=ATRAVESSOU_VAZIO
CACA id=M031 PERSEGUE -> FINGE motivo=FINGIU_PERDEU_RASTRO
CACA id=M031 FINGE -> PERSEGUE motivo=VOLTOU
CACA id=M031 CAPTURA como=TOCOU duracao=27s contato=13s
CACA id=M031 FIM motivo=TETO_BUSCA duracao=82s contato=0s piscadas=0 atalhos=0 golpes=0 fingiu=sim
CACA terminou motivo=TETO_BUSCA cacadas=3 proximaAmeacaEm=1766s
```

- Estágios: `AVISO`, `PERSEGUE`, `ESPERA_VELA`, `FINGE`, `ATRAVESSA`.
- `motivo` do fim: `TETO_CONTATO`, `TETO_BUSCA`, `TETO_TOTAL`, `PERDEU_RASTRO`, `VELA`, `TOCOU`, `ZONA_CALMA` (a vela foi acesa com ele dentro), `SEM_ALVO`.
- `CAPTURA como=`: `TOCOU` ou `ATRAVESSOU`.
- `contato` é o relógio que só anda com ele fora da tela e sabendo onde o jogador está.
- A linha `CACA terminou` só sai em caçada que conta (não em teste por comando).
- A busca ganhou o estado `OLHANDO` e o motivo `OUVIU_QUEBRA`, `OUVIU_PORTA`, `OUVIU_BAU`, `OUVIU_ATALHO`.

### Captura e marca

```
CAPTURA inicio pos=(x,y,z) vida=20 teste=nao
CAPTURA deslocou de=(x,y,z) para=(x,y,z) dist=38 vida=12 marcas=1
ESTADO ESCALANDO -> RECUANDO (captura)
MARCA curada (dormiu com a vela acesa)
```

### Luz

`LUZ_ERRADA tipo=FANTASMA` ganhou `lugar=RASTRO|EM_VOLTA`. `PISCA` e `MIGRA` ganharam `miragem=sim`. As miragens novas aparecem em `MIRAGEM fim motivo=...` como `LUZ_APAGADA` (caça, aviso, acordar, depois da captura), `TOCHA_PISCA`, `TOCHA_LEVADA`, `LUZ_PISCA`, `LUZ_MIGRA_ORIGEM` e `LUZ_SEQUENCIA`.

### Comandos de teste novos

- `/sussurros teste sentidos <peso> <vigia> <caca> <neblina> [flags]`: impõe os quatro valores por dois minutos.
- `/sussurros teste efeito piscar|apagao|acordar [ticks]`.
- `/sussurros evento eco_passos|vigia|neblina|cantiga|prenuncio|caca`.

## 0.9.0-alpha2 — itens e a Conta

### A Conta

```
CONTA +2 item=CAIXA total=5 limite=8
CONTA esfriou total=4 limite=8
CONTA aviso=1/3 como=CHAMAS lampioes=2 tochas=1 total=5 limite=8
CONTA aviso=2/3 como=CANTIGA_FALHADA total=6 limite=8
CONTA aviso=3/3 como=ZUMBIDO total=7 limite=8
CONTA estourou total=8 limite=8 cobraEm=74s
CONTA cobranca item=VELA como=NO_PROXIMO_USO total=8
CONTA cobrada na VELA: dura 45s
CONTA cobrada no OLHO
```

- `como` do aviso 2 é `SINO` para quem nunca deu corda na caixa.
- `como` da cobrança: `NO_PROXIMO_USO` (Vela, Olho, Isca, Ossos), `O_SINO_TOCA_SOZINHO`, `DEDILHA_O_FIO`, `A_CAIXA_TOCA_SOZINHA`, `ROMPEU_UMA_LINHA pos=...`, `SEM_LINHA_PERTO->VELA`, `LAMPIOES_FRIOS n=...`.
- `/sussurros teste conta` mostra o total, o limite e os usos por item de quem rodou o comando.

### Caixa de Música

```
CAIXA tocou usos=3 som=CAIXA_MUSICA pos=(x,y,z)
CAIXA ele cantarolou manifestacao=M012 distDaCaixa=14
CAIXA quebrou
```

`som` passa a `CAIXA_GASTA` no 4º uso e a `CAIXA_ARRUINADA` no 7º. Na caçada, a isca aparece na busca como `OUVIU_CAIXA`.

### Linha de Cinza

```
LINHA segurou manifestacao=M031 pos=x, y, z ficou=RISCADA
LINHA testada na porta pos=x, y, z ficou=GASTA
LINHA testada de noite pos=x, y, z ficou=RISCADA pegada=sim
```

### Oferenda

```
OFERENDA posta item=minecraft:bread pos=x, y, z
OFERENDA recusada item=minecraft:bread valor=1.0 repetidas=0 chance=0.60
OFERENDA aceita item=minecraft:bread valor=1.0 repetidas=1 chance=0.36 aceitas=2 seguidas=2 tregua=274s pegadas=3 presente=-
OFERENDA afronta item=sussurros:vela_palida
OFERENDA faltou seguidas=1
OFERENDA faltou: desfeita por 240s
```

`presente` é o que ele deixou na tigela (`-` quando nada). `/sussurros teste oferenda aceitar|recusar` força a decisão sobre a tigela de quem rodou o comando.

### Ossos de Agouro

```
OSSOS desfecho=TREGUA jogadaDoDia=2 pos=(x,y,z)
```

`/sussurros teste ossos <nada|silencio|tregua|apontam|presenca|amigo|conta>` joga com o desfecho escolhido.

### Vela e Chamas Pálidas

```
VELA apagada antes da hora (o bloco saiu do lugar)
CHAMA_PALIDA pos=(x,y,z) duracao=214s ativas=1 cota=2
MIRAGEM fim motivo=CHAMA_PALIDA por=TEMPO pos=(x,y,z)
```

## 0.9.0-alpha3 — o Véu

```
SILENCIO_REAL motivo=VEU duracao=35s mobs=0
VEU abriu duracao=33s luzes=1 porta=sim vidro=sim vulto=sim teste=nao
VEU vulto=sim
VEU vulto=nao_coube
VEU fechou motivo=TEMPO
VEU fechou motivo=VELA
```

- `luzes`, `porta` e `vidro` dizem o que foi trocado por miragem. As miragens aparecem depois como `MIRAGEM fim motivo=VEU` e `motivo=LUZ_APAGADA` só se vencerem pelo tempo; fechadas pelo Véu, não deixam linha.
- `vulto=sim` na abertura quer dizer "vai tentar no meio"; a linha `VEU vulto=` diz se coube.
- `/sussurros evento veu` abre um Véu de teste, sem respeitar o intervalo.

## 0.9.0-alpha4 — a Soleira e o Boneco

```
SOLEIRA erguida pos=x, y, z eixo=0
SOLEIRA atravessada n=1 resposta=GRAVE
SOLEIRA atravessada n=2 resposta=SILENCIO
SOLEIRA atravessada n=0 resposta=VEU
SOLEIRA atravessada n=2 resposta=NAO_ABRIU
SOLEIRA atravessada (descansando hoje)
SOLEIRA desfeita (a porta não está mais lá)
BONECO ANDOU passo=3 dist=29 pos=x, y, z rosto=south
BONECO SUMIU
```

- `eixo=0`: atravessa-se de norte a sul. `n` é a contagem depois desta travessia (volta a 0 quando o Véu abre).
- Noite sem linha `BONECO`: ou já andou, ou alguém olhava, ou não achou lugar válido.
- `/sussurros teste lugar soleira` ergue uma cinco blocos à frente; `/sussurros teste lugar boneco` faz uma noite passar para ele.

## 0.9.0-alpha5 — o Avesso

```
AVESSO levado origem=SONO visita=1 teste=nao
AVESSO chegou visita=1 ancora=x, y, z duracao=58s erros=0
AVESSO vulto=sim
AVESSO saindo motivo=TEMPO
AVESSO voltou motivo=TEMPO ficou=58s visitas=1 residuo=2 pos=x, y, z
```

- `origem`: `SONO` ou `COMANDO`. `motivo` da saída: `TEMPO`, `LONGE`, `CAMA`, `MORTE`, `COMANDO`, `SEM_VISITA` (estava lá sem visita em curso: o jogo fechou com ele dentro).
- `erros` é quantos blocos de parede faltam na cópia. `residuo` é quantas luzes da casa de verdade ficaram apagadas por miragem na volta.
- `/sussurros teste avesso` leva agora, sem contar como visita; `/sussurros teste avesso voltar` traz de volta.

## 0.9.0-alpha6 — o Avesso, segunda parte

```
AVESSO levado origem=CAPTURA visita=2 teste=nao
AVESSO ele vem dist=13
AVESSO saindo motivo=TOCADO
```

- `origem=CAPTURA`: a linha `CAPTURA deslocou` daquela captura sai com `para=-`, porque não houve deslocamento.
- `motivo=TOCADO`: ele encostou. A criatura de lá aparece nas linhas `HOSPEDE` com `modo=AVESSO`.

## 0.9.0-alpha7 — a caçada devida

```
CACA devida motivo=DESLOGOU manifestacao=M003
CACA devida motivo=FUGIU_LONGE manifestacao=M006
CACA devida motivo=TROCOU_DE_MUNDO manifestacao=M009
CACA devida cobrada
```

Depois de `CACA devida cobrada` vêm as linhas normais de uma caçada (`PRENUNCIO real=sim`, `CACA id=...`).

## 0.9.0-alpha8 — a Casa do Vigia

```
CASA_DO_VIGIA erguida pos=x, y, z
CASA_DO_VIGIA visita n=1
CASA_DO_VIGIA mudou depois da visita 1: riscos=38 fogueira=fria porta=aberta
CASA_DO_VIGIA mudou depois da visita 2: riscos=39 lampiao=aceso tigela=limpa
```

`pos` é o centro do piso. `/sussurros teste lugar casa` ergue uma doze blocos à frente.

## 0.9.0-alpha9 — o baralho

```
BARALHO carta=CASA efeito=erguida pos=x, y, z pos=3/12 ciclo=1 proximaEm=4338s
BARALHO carta=VEU adiada tentativa=2
BARALHO carta=SONO efeito=nada pos=8/12 ciclo=1 proximaEm=3551s
```

- `pos=3/12` é a posição da carta no baralho daquele ciclo. `efeito` diz o que ela fez: `nada`, `ja_existe`, `sem_cama`, `nao_coube` ou o próprio efeito.
- Depois de uma carta vêm as linhas normais do que ela adiantou (`VEU abriu`, `CACA devida cobrada`, `AVESSO levado origem=SONO`...).
- `/sussurros teste baralho` vira agora a próxima carta de quem pediu.

## 0.9.0-alpha12 — a atenção

```
ATENCAO fonte=evento:PASSOS custo=20 saldo=14
ATENCAO fonte=pressagio custo=14 saldo=0
ATENCAO fonte=cena:ALGO_NO_TUNEL custo=36 saldo=-22
ATENCAO fonte=conta custo=10 saldo=31
```

Também novos: `EXPOSICAO id=M012 modo=OBSERVAR naTela=14t perto=0t` (logo depois de cada `HOSPEDE ... sumiu`: ticks na tela do alvo, e quantos deles perto e iluminado) e, na busca da caçada, o motivo `VIU` (`BUSCA id=... OLHANDO -> ULTIMA_POSICAO motivo=VIU`).

Sai uma linha a cada saída perceptível, com o saldo depois do gasto. Saldo negativo quer dizer que algo que já tinha começado (um elo de cadeia, a ameaça) gastou sem esperar. O analisador resume isso na seção "Ritmo".

## 0.9.0-alpha13 — a atenção, com dois saldos

```
ATENCAO fonte=evento:VULTO custo=14 saldo=3 ambiente=22
ATENCAO fonte=pressagio custo=14 saldo=31 ambiente=2
HOSPEDE id=M016 sumiu motivo=PARADA_NO_TEMPO modo=VULTO dist=71.0
```

`saldo` é o do Diretor e `ambiente` é o do ambiente. Os avisos da Conta deixaram de aparecer aqui. O saldo do Diretor perto de zero depois de cada gasto é o normal quando ele está ativo; o que denuncia problema é a mistura (ver os alertas no começo do relatório do analisador).

`PARADA_NO_TEMPO`: a criatura estava num pedaço de mundo carregado que não anda (fora da distância de simulação) e o relógio dela ficou cinco segundos sem mudar. O Diretor a tirou para não ficar esperando por ela. Se aparecer muito num servidor, a distância de simulação está curta para as distâncias em que o mod trabalha.

## 0.9.0-alpha14 — a primeira hora

### O primeiro contato

```
[905s][Jogador] PRENUNCIO real=contato luz=1 assobio=nao
[905s][Jogador] CONTATO tentativa=1 relogio=905s prazo=nao luz=4 dia=nao dist=22.6 manifestacao=M001
[921s][Jogador] CONTATO visto=sim motivo=VISTO_DEMAIS naTela=19t encarado=sim manifestacao=M001
[921s][Jogador] VESTIGIO CINZA motivo=CONTATO manifestacao=M001 pos=(-120,64,88)
```

- `relogio` é o tempo de jogo do contato (segundos no mundo normal, contados só enquanto ele não aconteceu), não o relógio da assombração.
- `prazo=sim`: passou dos 25 minutos e aconteceu sem esperar pouca luz. `dia=sim`: foi a forma diurna, mais longe.
- `PRENUNCIO real=contato`: o aviso da caçada usado no primeiro contato. Há criatura, não há caçada. (O analisador só conta `real=sim` como caçada.)
- `CONTATO visto=nao motivo=TEMPO_ESGOTADO ...`: ninguém olhou. Não há cinza e virá outra `tentativa`.
- `CONTATO dispensado: ele já tinha sido visto`: mundo de antes desta versão.

### O sino

```
[1310s][Jogador] SINO resposta=VESTIGIO tipo=DESAPARECIMENTO idade=380s pos=(-120,64,88)
[1310s][Jogador] SINO primeira resposta de verdade: VESTIGIO
[1410s][Jogador] SINO resposta=SILENCIO verdadeiro=sim
[2100s][Jogador] SINO resposta=COBRANCA
```

- `verdadeiro=sim` no silêncio: o sino ainda não tinha dado a primeira resposta de verdade, e não havia nada por perto. Depois dela o silêncio aparece sem esse campo, e as respostas `RASTRO` e `ISCA_RASTRO` voltam a existir.
- `COBRANCA`: a Conta, cobrada no próprio sino.

### Páginas e receitas

```
[930s][Jogador] ENSINO primeiro=CINZA pagina=10 nova=sim
[951s][Jogador] ENSINO pagina entregue proxima=10
[960s][Jogador] DIARIO pagina=10 lidas=2
[1310s][Jogador] ENSINO receitas=vela_palida
```

- `ENSINO primeiro=`: a primeira vez em que ele teve o item na mochila (ou riscou uma linha). `nova=nao`: a página daquele item já tinha sido lida.
- `ENSINO pagina pedida: ele já tem uma página por ler`: nenhuma página foi deixada, porque ele já carrega uma; a que ele tem mostra a pedida.
- `DIARIO pagina=N`: o número de verdade da página lida.

### A Conta

```
[1500s][Jogador] CONTA carencia item=SINO uso=2/3
[1700s][Jogador] CONTA +1 item=SINO total=1 limite=8
[2050s][Jogador] CONTA estourou total=8 limite=8 cobraNoProximoUso=SINO
[2100s][Jogador] CONTA cobrada no uso item=SINO recibos=1
```

- `carencia`: o uso não somou e não fez o som do marcador.
- `CONTA +N`: somou, e o marcador (o som de giz) tocou para ele.
- `estourou ... cobraNoProximoUso=`: a conta zera na hora e o item fica marcado. Deixaram de existir `cobraEm=` e a linha `CONTA cobranca item=... como=...`.
- `CONTA cobrada no uso`: aconteceu a cobrança, no próprio item. `recibos` é o total de cobranças na vida do personagem (é o que o Caderno mostra).

## 0.9.0-alpha15 — consertos depois da revisão da alpha14

```
[905s][Jogador] CONTATO tentativa=1 relogio=905s prazo=nao luz=4 dia=nao dist=22.6 aviso=sim manifestacao=M001
[921s][Jogador] CONTATO visto=sim motivo=VISTO_DEMAIS naTela=19t encarado=sim naMira=17t manifestacao=M001
[921s][Jogador] ATENCAO fonte=contato custo=24 saldo=6 ambiente=15
[1243s][Jogador] CONTATO tentativa=2 relogio=1243s prazo=nao luz=4 dia=nao dist=22.5 aviso=nao manifestacao=M027
[1250s][Jogador] CONTATO visto=nao motivo=VISTO_DEMAIS naTela=37t encarado=nao naMira=0t manifestacao=M027
```

- `aviso=sim` só na primeira tentativa: é a única que traz o aviso inteiro (`PRENUNCIO real=contato`). As seguintes ficam com os passos.
- `naMira`: ticks em que ele esteve na mira do jogador, com luz. "Visto" é seis seguidos, ou estar na mira no instante em que dissolve. `encarado=sim` com `visto=nao` quer dizer que a mira só passou por ele.
- `visto=nao motivo=VISTO_DEMAIS`: dissolveu de tanto ficar no canto da tela, sem nunca ter estado na mira. Continua devendo.
- `ATENCAO fonte=contato` aparece quando o contato é visto, não a cada tentativa.

```
[2100s][Jogador] LUZ_ERRADA tipo=CAIU miragem=sim pos=(x,y,z) semCriatura=sim
[951s][Jogador] ENSINO pagina entregue proxima=10 pedidas=2
```

- `LUZ_ERRADA tipo=CAIU` substitui o `QUEBROU_COM_DROP`: a tocha cai só para ele e volta. O mundo não é tocado.
- `pedidas`: quantas páginas de item esperavam na hora da entrega. A linha `ENSINO pagina pedida: ele já tem uma página por ler` não existe mais: enquanto ele tiver uma página na mochila, ou caída ao lado, a entrega só espera.

## 0.9.0-alpha16 — a caçada

```
[905s][Jogador] BUSCA id=M031 PROCURANDO -> ULTIMA_POSICAO motivo=OUVIU_COLOCOU conf=0.80 pontos=1
[912s][Jogador] CACA id=M031 atalho n=1 de=12 para=10
```

- `OUVIU_COLOCOU`: o jogador clicou num bloco com um bloco na mão, a até 16 blocos dele. Como toda linha `BUSCA`, só aparece quando o estado da busca muda.
- A audição garantida do fim do aviso não tem linha própria (a busca ainda está no estado inicial): ela acontece junto com `CACA ... AVISO -> PERSEGUE motivo=FIM_DO_AVISO`.
- `atalho ... de=` menor que 16: é o atalho da zona morta (de 8 a 16 blocos, três segundos sem caminho). Antes o atalho só existia acima de 16.
- Depois de `ATRAVESSOU_VAZIO` ele fica 30 ticks parado. Não há linha para isso: a captura por `TOCOU`, se vier, vem pelo menos um segundo e meio depois.
- `CAPTURA deslocou ... para=-` num pilar alto é esperado: a mais de 10 blocos do chão a captura não acha para onde levar.

## 0.9.0-alpha17 — a saída andando e a janela

```
[2294s][Jogador] HOSPEDE id=M021 saida=RECUA dist=17.5 para=(-268,64,656) escondido=nao
[2298s][Jogador] HOSPEDE id=M021 sumiu motivo=FOI_EMBORA viveu=5s dist=20.9 vezesNaTela=1 reposicoes=0
[3120s][Jogador] CENA tipo=DO_OUTRO_LADO_DO_VIDRO pulada motivo=SEM_JANELA
```

- `saida=RECUA`: visto, ele começou a ir embora andando. `para` é o lugar escolhido; `escondido=sim` quer dizer que dali o jogador não o vê (árvore, parede, fora do quadro da janela). Sem essa linha, a aparição acabou como sempre.
- `sumiu motivo=FOI_EMBORA`: o fim de uma saída andando. Se ele ainda estava à vista (campo aberto, ao fim de oito segundos), dissolveu; senão, só deixou de estar lá.
- `pulada motivo=SEM_JANELA`: era a hora de uma chance da cena da janela e não havia vidro a 12 blocos do jogador. Aparece no máximo uma vez a cada dois minutos em casa.

## 0.9.0-alpha18

```
[9332s][Jogador] HOSPEDE id=M007 saida=RECUA falhou lugares=33 comChao=0 comCaminho=0 noChao=sim
```

Ele tinha a saída andando, foi visto, e não achou para onde ir: some como sempre, e esta linha diz por quê. `comChao=0` é terreno (nenhum dos lugares tem três blocos livres sobre chão firme); `comChao` maior que zero com `comCaminho=0` é caminho (há chão, mas ele não chega lá); `noChao=nao` quer dizer que ele estava no ar, e sem pé no chão o jogo não calcula caminho.

## 0.9.0-alpha19 — de perto, o Véu nunca vazio e o motivo da falta de lugar

```
[94s][Jogador] HOSPEDE id=M034 criado origem=DIRETOR evento=ESPREITA modo=ESPREITAR pos=(x,y,z) dist=10.0 motivoPosicao=DE_PERTO dist=10.0 luz=sim quina=sim abaixado=sim candidatos=3 cena=C003 postura=ABAIXADO
[141s][Jogador] LUGAR falhou RASTRO[vezes=29 semPonto=29] NORMAL[vezes=61 tentados=1220 semVisao=1220] DE_PERTO[vezes=61 celulas=2013 naFaixa=305 tela=305]
[141s][Jogador] CENA id=C004 FIM motivo=SEM_LUGAR obsessao=60->48
[90s][Jogador] VEU abriu duracao=43s luzes=0 porta=nao vidro=nao vulto=certo teste=nao
[113s][Jogador] VEU vulto=sim tentativas=1
[133s][Jogador] VEU vulto=nao_coube tentativas=18
[410s][Jogador] OLHO aparicao=nao_coube
```

- `motivoPosicao=DE_PERTO`: ele nasceu pela procura de lugar apertado (de 8 a 14 blocos, onde dois blocos de altura bastam). `luz` diz se ali há luz para ele ser visto; `quina`, se há ao lado uma célula que o jogador não enxerga; `candidatos`, quantos lugares serviam. O `dist=` que conta para o analisador é o primeiro da linha.
- `postura=ABAIXADO` ou `DE_PE`, em toda linha `criado`: fora da caça ele se dobra onde o teto só deixa dois blocos. Na caça a linha diz sempre `DE_PE`; ali quem decide é o teto de cada instante.
- `LUGAR falhou`: por que as procuras de lugar não acharam nada desde a linha `LUGAR falhou` anterior. Um bloco por procura; `vezes` é quantas vezes ela rodou sem achar; os zeros ficam de fora. Sai logo depois de `SELECAO falhou`, logo antes do `FIM` de uma sequência de ameaça e depois do `SEM_LUGAR` de uma cena, de `VEU vulto=nao_coube` e de `OLHO aparicao=nao_coube`; no primeiro contato, a cada doze procuras falhadas (um minuto).
  - `NORMAL` e `COBERTURA` (a procura de sempre, sem e com exigência de cobertura): `tentados`, `semChao` (sem chão firme com três blocos livres, ou dois na caça), `zona` (zona da vela), `cinza` (colado numa Linha de Cinza), `tela`, `semCobertura`, `exposto` (de dia, a céu aberto, perto e sem nada na frente), `semVisao` (não daria para vê-lo dali, ou longe e sem luz).
  - `COM_LUZ` (a do primeiro contato): `semLuz` é um lugar achado e recusado por estar no breu.
  - `RASTRO`: `semPonto` (não há ponto do rastro na faixa pedida), `semChao`, `telaOuZona`, `exposto`, `desnivel` (mais de 12 blocos acima ou abaixo).
  - `DE_PERTO`: `celulas` (quantas a procura visitou, andando a partir dos pés do jogador), `naFaixa` (quantas estavam de 8 a 14 blocos), e onde essas caíram: `zona`, `cinza`, `tela`, `semVisao`, `exposto`, `aberto` (não é lugar fechado). `semChaoDoJogador` quer dizer que nem se achou onde o jogador pisa (na água, no meio de um pulo).
  - Para ler: `celulas` pequeno é um bolsão; `naFaixa=0` é um lugar com menos de oito blocos de espaço; `tela` igual a `naFaixa` é o jogador olhando para o único lado que tem espaço.
- `VEU abriu ... vulto=certo`: não havia porta nem vidro para trocar, então o vulto vem mesmo com "não" no sorteio. `sim` e `nao` continuam sendo o sorteio (com porta ou vidro).
- `VEU vulto=sim tentativas=N`: coube na N-ésima tentativa (uma por segundo, do meio do Véu em diante). `VEU vulto=nao_coube tentativas=N` só sai quando o Véu fecha sem ele ter cabido nenhuma vez.
- `OLHO aparicao=nao_coube`: o Olho chamou uma aparição e não havia lugar. Antes isto não deixava linha.

Para conferir depois de uma sessão: nenhum `FIM motivo=SEM_LUGAR`; `VEU abriu` nunca com `porta=nao vidro=nao vulto=nao`; e, das linhas `criado` com o contexto `SUBSOLO`, quantas têm `motivoPosicao=DE_PERTO`. O analisador (`ferramentas/log/analisar.py`) faz as três contas e põe a primeira nos alertas.

## 0.9.0-alpha20 — o plano B, a cota de corpo e o "visto de verdade"

```
[174s][Jogador] LUGAR falhou NORMAL[vezes=61 tentados=1220 tela=24 semVisao=1196] DE_PERTO[vezes=61 celulas=854 naFaixa=305 tela=305]
[174s][Jogador] PLANO_B tipo=PO origem=AMEACA lado=QUASE_TELA pos=(x,y,z) dist=8.2 aVista=sim
[174s][Jogador] CENA id=C006 FIM motivo=SEM_LUGAR obsessao=60->48 planoB=PO
[159s][Jogador] CENA id=C003 etapa=PRESENCA SEM_LUGAR planoB=PASSOS
[101s][Jogador] PLANO_B tipo=PASSOS origem=VEU lado=QUASE_SEMVISAO pos=(x,y,z) dist=12.5 aVista=nao
[133s][Jogador] VEU vulto=nao_coube tentativas=18 planoB=PASSOS
[410s][Jogador] OLHO aparicao=nao_coube planoB=TOCHA
[88s][Jogador] CENA id=C002 etapa=PRESENCA PULADA motivo=FASE_2
[3600s][Jogador] COTA devendo relogio=1200s
[3811s][Jogador] COTA tentativa=1 origem=DIRETOR relogio=1411s dist=10.0 dePerto=sim manifestacao=M045
[4205s][Jogador] COTA tentativa=2 origem=REGRA relogio=1801s dist=21.4 dePerto=nao manifestacao=M047
[4245s][Jogador] COTA visto=nao motivo=TEMPO_ESGOTADO naTela=0t naMira=0t manifestacao=M047
[4610s][Jogador] COTA visto=sim motivo=VISTO_DEMAIS naTela=7t naMira=7t manifestacao=M049
[4611s][Jogador] COTA paga relogio=2207s tentativas=3
[4610s][Jogador] EXPOSICAO id=M049 modo=OBSERVAR naTela=7t perto=7t naMira=7t visto=sim
```

- `PLANO_B tipo=... origem=... lado=... pos=... dist=... aVista=...`: o sinal que fecha uma construção que acabou sem ninguém (ver `PlanoB`).
  - `tipo`: `PO` (pó caindo do teto, com um toque no bloco), `TOCHA` (uma tocha apagada por miragem, de quatro a sete segundos) ou `PASSOS` (dois passos que se afastam). `NENHUM` só com `motivo=ZONA_CALMA`: não havia lugar fora da zona da vela, e ali nada acontece.
  - `origem`: `AMEACA`, `CENA_TUNEL`, `CENA_MARCO`, `CENA_CAMPO`, `CENA_CASA`, `VEU`, `OLHO`, ou `COMANDO` (`/sussurros teste planob`).
  - `lado`: de onde saiu o lugar. `QUASE_TELA`, `QUASE_SEMVISAO`, `QUASE_EXPOSTO`, `QUASE_ABERTO`, `QUASE_SEMCOBERTURA`, `QUASE_SEMLUZ`: o lugar em que a procura que falhou quis pô-lo, com a exigência em que ele caiu; com `_PERTO` no fim, esse lugar ficava a mais de 14 blocos e o sinal veio do mesmo lado, a nove. `RASTRO`: um ponto por onde o jogador passou. `ATRAS`: seis, dez ou catorze blocos atrás dele.
  - `aVista=sim`: o jogador enxerga o lugar de onde está (é o bolsão em que o único espaço fica à frente dele).
- `planoB=`: no fim de `CENA ... FIM motivo=SEM_LUGAR`, de `CENA ... etapa=... SEM_LUGAR`, de `VEU vulto=nao_coube` e de `OLHO aparicao=nao_coube`. No Véu, `planoB=-` quer dizer que ele fechou antes da última tentativa do vulto (uma vela acesa), e aí não sai nada.
- A ordem mudou nas cenas, no Véu e no Olho: `LUGAR falhou` sai **antes** da linha do `SEM_LUGAR` (como já era na sequência de ameaça), depois vem `PLANO_B`, depois a linha com `planoB=`.
- `CENA ... etapa=PRESENCA PULADA motivo=FASE_2`: a cena do túnel, antes da fase 3, também diz que não mostrou ninguém de propósito (a de casa já dizia). É vazio por escolha.
- `DE_PERTO[... semLuz=N]`: na linha `LUGAR falhou`, lugares que a procura de perto recusou por estarem no breu. Só existe quando quem pede é a cota.
- `COTA devendo relogio=1200s`: fez vinte minutos de jogo sem uma aparição vista de verdade (depois do primeiro contato, da fase 3 em diante). Daqui até ser paga, a presença comum usa a colocação fácil.
- `COTA tentativa=N origem=DIRETOR|REGRA relogio=... dist=... dePerto=... manifestacao=...`: uma aparição da cota. `DIRETOR`: era a presença comum que o Diretor escolheu (conta como `EVENTO PRESENCA`). `REGRA`: a cota tentou sozinha, aos trinta minutos ou mais. `N` conta as duas, desde a última vista.
- `COTA visto=sim|nao motivo=... naTela=... naMira=... manifestacao=...`: como a aparição da cota acabou. Só `sim` paga.
- `COTA paga relogio=... tentativas=...`: uma aparição foi vista de verdade com a cota devendo (qualquer uma, não só as dela), ou houve caçada. O relógio volta a zero. Com a cota em dia a mesma coisa acontece sem linha.
- `EXPOSICAO ... naMira=Nt visto=sim|nao`: agora toda aparição mede o que só o primeiro contato media. `naMira` são os ticks na mira do jogador, com luz; `visto=sim` é a definição única (`HospedeEntity.foiVistoDeVerdade`): seis ticks seguidos assim, ou dissolver com a mira em cima. É o que o analisador conta em "na mira" da alpha20 em diante (num log mais antigo ele continua usando `ENCAROU`).

Para conferir depois de uma sessão (o analisador faz as contas na seção "Nada termina em nada"): nenhuma linha `SEM_LUGAR` ou `nao_coube` sem `planoB=`; `visto=sim` em pelo menos duas de cada três vezes que o mod quis mostrá-lo; o maior tempo sem vê-lo, da fase 3 em diante, perto de trinta minutos e não de uma hora; e os segundos de exposição por hora, que a cota não pode fazer subir.

## 0.9.0-alpha21 — a primeira ida garantida

```
[5210s][Jogador] AVESSO deitou noite=1/3 decisao=NADA
[9480s][Jogador] AVESSO deitou noite=2/3 decisao=SORTEIO
[13120s][Jogador] AVESSO deitou noite=3/3 decisao=GARANTIDA
[13122s][Jogador] AVESSO levado origem=SONO_GARANTIDO visita=1 teste=nao
[13120s][Jogador] AVESSO garantia adiada motivo=CACADA
```

- `AVESSO deitou noite=N/3 decisao=...`: só enquanto ele nunca foi, da fase 3 em diante, a cada vez que deita. `N` é em quantos dias de jogo diferentes ele já deitou (duas vezes na mesma noite contam uma). `decisao`: `NADA`, `SORTEIO` (os quinze em cem de sempre), `CARTA` (a carta do baralho) ou `GARANTIDA` (chegou à terceira noite). Depois da primeira visita a linha deixa de sair.
- `AVESSO levado origem=SONO_GARANTIDO`: a ida que veio pela garantia. `SONO` continua sendo o sorteio e a carta. A linha só sai dois segundos depois do `deitou`, e só se ele ainda estiver deitado: `decisao=GARANTIDA` sem `levado` em seguida quer dizer que ele levantou antes (a noite seguinte leva).
- `AVESSO garantia adiada motivo=CACADA`: ele deitou no meio de uma caçada na noite em que a garantia valeria. Fica para a próxima vez que deitar.

Para conferir depois de uma sessão: `AVESSO chegou visita=1` depois de, no máximo, três linhas `deitou` em dias diferentes. O analisador conta as noites na seção "Caçadas, capturas e o outro lado" e alerta se a garantia foi decidida e ele não chegou lá.

## 0.9.0-alpha22 — as famílias e a caverna

```
[4120s][Jogador] FAMILIA familia=LUZ de=CHAMA_PALIDA lugar=SUBSOLO naJanela=2/5 semFisico=312s
[4133s][Jogador] FAMILIA barrou=[LUZ_ERRADA, TOCHA] cedeu=nao
[4710s][Jogador] FAMILIA divida paga=MORCEGOS semFisico=903s
[4770s][Jogador] FAMILIA divida sem_lugar semFisico=960s
[4302s][Jogador] RACHADURA pos=(-412,31,188) lado=west bloco=Stone descida=412s quebra=6 teste=nao
[4309s][Jogador] RACHADURA fim por=QUEBROU_O_BLOCO
[4710s][Jogador] MORCEGOS qtd=4 boca=(-409,30,197) dist=10.2 luz=nao teste=nao
[5930s][Jogador] PEDRINHA de=(-415,30,190) para=(-413,30,189) lado=30 corredor=6 luzNoFim=0 teste=nao
```

- `FAMILIA familia=... de=... lugar=...`: uma saída do mod, com a família dela (`LUZ`, `SOM`, `MARCA`, `OBJETO`, `CORPO`, `CABECA`), o que foi (`de=`: o nome do evento, do presságio ou da perturbação; `CHAMA_PALIDA`; `HOSPEDE_<modo>` para toda aparição; `PLANO_B_<tipo>`; `RACHADURA`; `CENA_MARCO`) e o tipo de lugar. Sai em qualquer lugar. Só no subsolo vêm `naJanela=N/M` (quantas das últimas `M` saídas, até cinco, são desta família, já contando esta) e `semFisico=` (segundos de subsolo desde a última coisa de objeto ou de corpo, **antes** de esta saída zerar o relógio, se for uma delas). O que vem de comando não gera a linha.
- `FAMILIA barrou=[...] cedeu=sim|nao`: no sorteio do Diretor, os eventos que ficaram de fora por serem de uma família que já tem duas nas últimas cinco. `cedeu=sim`: só havia eles, e o sorteio foi entre eles mesmo. As chamas pálidas, os presságios e as perturbações barrados não deixam linha (só não saem).
- `FAMILIA divida paga=<perturbação> semFisico=...`: a dívida do subsolo foi paga (quinze minutos sem nada que se toque). Vem logo depois da linha `ATMOSFERA cena=` da mesma coisa. `FAMILIA divida sem_lugar`: tentou os três e nenhum coube; tenta de novo em um minuto.
- `RACHADURA pos=... lado=... bloco=... descida=...s quebra=N teste=sim|nao`: o bloco que rachou, de que lado do bloco quebrado ele fica, há quanto tempo o jogador está debaixo da terra e em que quebra da descida foi. `RACHADURA fim por=TEMPO|QUEBROU_O_BLOCO`: como acabou. `QUEBROU_O_BLOCO` é ele indo ver.
- `MORCEGOS qtd=N boca=... dist=... luz=sim|nao teste=...`: de onde saíram (a boca é um chão; `dist` é dela até o jogador) e se havia luz ali. A aparição de perto seguinte, por dez minutos, prefere esse lugar: procure o `HOSPEDE ... motivoPosicao=DE_PERTO` seguinte e compare o `pos=`.
- `PEDRINHA de=... para=... lado=G corredor=N luzNoFim=L teste=...`: onde quicou primeiro e onde parou; `lado` é o ângulo a partir de para onde ele olhava (0 = à frente, 180 = atrás); `corredor` é quantos blocos o espaço continua naquela direção e `luzNoFim` a luz no fim dele (0 = veio do breu).

A pedrinha e os morcegos também deixam a linha `ATMOSFERA cena=PEDRINHA|MORCEGOS teste=nao`, que é a que o analisador conta como saída.

Para conferir depois de uma sessão (o analisador faz as contas na seção "As famílias do que saiu, por lugar"): no subsolo, nenhuma família acima de 40% (em 11/10 a luz foi 52%, e 18 das 21 eram chamas pálidas); o maior `semFisico` perto de quinze minutos e não de quarenta; ao menos uma `RACHADURA` numa sessão em que ele minerou na fase 2 ou mais; e quantas vezes ele quebrou o bloco rachado.

## 0.9.0-alpha23 — a tampa do baú e a passagem fechada

```
[6120s][Jogador] TAMPA pos=(-415,30,190) dist=6.2 naTela=BORDA teste=nao
[7340s][Jogador] PASSAGEM_FECHADA pos=(-420,31,204) blocos=2 dist=15.8 eixo=z duracao=74s teste=nao
[7362s][Jogador] MIRAGEM fim motivo=PASSAGEM_FECHADA por=CHEGOU_PERTO pos=(-420,31,204)
```

- `TAMPA pos=... dist=... naTela=BORDA|FORA|CENTRO teste=...`: o baú cuja tampa levantou, a que distância, e onde ele estava na tela do jogador (`BORDA`: à vista e fora do centro; `FORA`: ele só ouviu; `CENTRO`: estava olhando para ele).
- `PASSAGEM_FECHADA pos=... blocos=N dist=... eixo=x|z duracao=...s teste=...`: onde a parede falsa foi posta (o ponto do caminho dele), de quantos blocos, a que distância, atravessada a que eixo e por quanto tempo fica se ele não for ver.
- `MIRAGEM fim motivo=PASSAGEM_FECHADA por=CHEGOU_PERTO|TEMPO`: uma linha por bloco da parede (a linha é a de toda miragem, e já existia). `CHEGOU_PERTO` é ele indo ver: a parede se desfaz a seis blocos.

As duas também deixam `ATMOSFERA cena=TAMPA|PASSAGEM_FECHADA teste=nao` e a linha `FAMILIA familia=OBJETO`. O analisador as soma em "As coisas da caverna", com quantas vezes ele foi ver a passagem.

## 0.9.0-alpha24 — de quatro, o vão e o motivo de a navegação desistir

```
[9120s][Jogador] CACA id=M007 corpo=DE_QUATRO motivo=VAO pos=(-431,24,244) dist=4.9
[9120s][Jogador] CACA id=M007 vao boca=(-431,24,245) espera=53t dist=4.9
[9124s][Jogador] CACA id=M007 corpo=ABAIXADO motivo=SAIU pos=(-431,24,247) dist=2.6
[9131s][Jogador] CACA id=M007 piscar pelo caminho andou=1.4 corpo=DE_QUATRO
[9140s][Jogador] BUSCA id=M007 sem_caminho ele=(-440,25,247) alvo=(-428,19,267) dist=24.1 corpo=ABAIXADO caminho=MESMO fim=(-440,25,247) falta=23.9 nos=1
[9160s][Jogador] CACA id=M007 CAPTURA como=TOCOU duracao=44s contato=8s vaos=1
[9300s][Jogador] ENSINO primeiro=CACADA pagina=23 nova=sim
[9300s][Jogador] ENSINO primeiro=VAO pagina=29 nova=sim
```

- `CACA id=... corpo=DE_QUATRO|ABAIXADO motivo=... pos=... dist=...`: ele trocou de corpo. `motivo=VAO`: o próximo passo do caminho é um vão onde abaixado ele não cabe; `TETO`: já está num lugar assim (foi posto ali pelo piscar, ou o teto mudou); `SAIU`: voltou a caber e se levantou. `dist` é até o jogador. Só acontece com ele fora da tela.
- `CACA id=... vao boca=... espera=Nt dist=...`: ele parou na boca de um vão para avisar (o vão está a até oito blocos do jogador). `espera` é quanto fica ali, em ticks (30 a 60). Sem esta linha depois de um `corpo=DE_QUATRO`, o vão estava longe do jogador e ele entrou direto.
- `CACA id=... piscar pelo caminho andou=... corpo=...`: no piscar, a linha reta até o jogador estava tampada e havia caminho por outro lado; ele avançou por ele. Vem logo depois da linha `piscar n=`.
- `BUSCA id=... sem_caminho ele=... alvo=... dist=... corpo=... caminho=...`: vem imediatamente antes de um `BUSCA ... motivo=CAMINHO_FALHOU`, e diz por que a navegação respondeu "não" três vezes. `caminho=NO_AR`: ele estava caindo ou pulando (passageiro; não é defeito). `caminho=MESMO fim=... falta=... nos=N`: o caminho novo era igual ao que ele acabou de andar, ou seja, ele está no ponto mais perto do alvo a que consegue chegar; `fim` é esse ponto e `falta` a distância dele ao alvo. `caminho=NENHUM`: não havia caminho guardado e ele estava no chão (não deveria acontecer; se aparecer, é coisa nova).
- As linhas `CACA ... FIM` e `CACA ... CAPTURA` ganharam `vaos=N` no fim: quantas vezes ele ficou de quatro naquela caçada.
- `ENSINO primeiro=CACADA pagina=23` e `ENSINO primeiro=VAO pagina=29`: as páginas da caçada foram pedidas (a primeira, para quem já foi caçado alguma vez; a segunda, depois de um `vao boca=` numa caçada de verdade). A entrega deixa a linha de sempre, `ENSINO pagina entregue`.

Para conferir depois de uma sessão (o analisador soma na seção "Caçadas, capturas e o outro lado"): quantas vezes ficou de quatro e quantas avisou; quantas piscadas foram pelo caminho; e, se houve `CAMINHO_FALHOU`, de que tipo. Um `caminho=MESMO` abre o relatório como alerta: é um lugar a que o jogador chega e ele não. Com o `ele=` e o `alvo=` da linha, copie a região do mundo e desenhe os dois pontos com `ler_mundo.py` antes de mexer em qualquer limite.

## 0.9.0-alpha25 — a afronta

```
[9400s][Jogador] AFRONTA +25 por=BATEU total=25 resposta=CHAMAS_2
[9460s][Jogador] AFRONTA +15 por=FECHOU total=40 resposta=BATIDAS
[9900s][Jogador] AFRONTA visita=JANELA total=20 visitas=1
[9900s][Jogador] ATENCAO fonte=afronta:C007 custo=24 saldo=12 ambiente=4
[10200s][Jogador] AFRONTA -15 por=OFERECEU total=5 resposta=-
[11000s][Jogador] AFRONTA esfriou de=5 para=2 dias=1
[11500s][Jogador] AFRONTA adiantou ameaca faltavam=1340s agora=120s total=50
[9960s][Jogador] ENSINO primeiro=AFRONTA pagina=30 nova=sim
```

- `AFRONTA ±N por=<motivo> total=T resposta=<resposta>`: uma coisa que ele fez (ou deixou de fazer) ao Hóspede, quanto somou ou tirou, e onde o número ficou (0 a 100). Motivos: `BATEU`, `INVESTIU`, `FECHOU`, `OFENDEU`, `DESFEZ` (somam); `OFERECEU`, `CONSULTOU`, `DEIXOU` (tiram). `resposta` é o que ele percebeu na hora: `CHAMAS_N` (N tochas ficaram pálidas), `SILENCIO` (não havia chama por perto), `BATIDAS` (no bloco que ele pôs), `JA_RESPONDEU` (outra afronta menos de dois segundos antes) ou `-` (os que não têm resposta na hora). A linha sai no segundo do Diretor seguinte ao gatilho; a resposta saiu antes.
- `AFRONTA visita=JANELA|BATIDA total=T visitas=N`: de 40 para cima, na primeira noite em casa, ele veio sem sorteio. O total já vem com os 20 que a visita paga. A linha `ATENCAO` da mesma hora tem `fonte=afronta:<cena>` (ou `evento:BATIDA`).
- `AFRONTA adiantou ameaca faltavam=...s agora=120s total=T`: de 80 para cima, na fase 4, o descanso até a próxima sequência de ameaça foi cortado. O total já vem com os 40 pagos.
- `AFRONTA esfriou de=A para=B dias=D`: virou o dia do jogo (ou vários, com o mundo fechado não conta: é o relógio do mundo).
- `ENSINO primeiro=AFRONTA pagina=30`: a página do diário sobre isso foi pedida, depois da primeira visita.

Para conferir depois de uma sessão (seção "A afronta" do analisador): o que ele fez e quantas vezes; o maior valor; se a visita veio na noite seguinte a ele passar dos 40; e as batidas e portas por hora com o número alto e baixo. Se ele bateu e a resposta foi `SILENCIO`, não havia tocha a doze blocos: é o caso em que ele pode não ter percebido nada.

## 0.9.0-alpha26 — os saltos, o ferido e o resumo de cada caçada

```
[10253s][Jogador] CACA id=M006 fugiu dist=33 menor=19 estagio=AVISO
[10272s][Jogador] CACA id=M006 atalho n=1 de=29 para=14 espera=44t janela=4.5s costas=nao
[10280s][Jogador] CACA id=M006 ferido n=1 recuou=sim dist=20.1 fora=144t costas=nao
[10280s][Jogador] CACA id=M006 PERSEGUE -> FERIDO motivo=FERIDO
[10287s][Jogador] CACA id=M006 FERIDO -> PERSEGUE motivo=VOLTOU dist=20 espera=0t
[10301s][Jogador] CACA id=M006 resumo fim=TOCOU duracao=48s perseguiu=38s atalhos=1 travessias=0 golpes=1 menorJanela=4.5s desdeOSalto=14.0s liberado=longe:sim,semCaminho:nao fugiu=sim truque=nao
[10301s][Jogador] CACA terminou motivo=TOCOU cacadas=4 proximaAmeacaEm=1775s fugas=1 truques=0
[10400s][Jogador] ENSINO primeiro=CAPTURA pagina=25 nova=sim
[12440s][Jogador] CACA id=M011 truque=SEM_CAMINHO trancado dist=5.3
```

- `CACA id=... fugiu dist=D menor=M estagio=...`: nesta caçada o jogador fugiu para longe (a D blocos dele, depois de ter estado a M). Uma vez por caçada. É o que, em duas caçadas, destranca o atalho de longe.
- `CACA id=... truque=SEM_CAMINHO|ANEL trancado dist=...`: o jogador ficou onde não havia caminho (a até oito blocos, ou num anel de oito a dezesseis), e a resposta ainda estava trancada: desta vez funcionou. Uma vez por caçada. Em duas caçadas, destranca atravessar e o atalho do anel.
- `CACA id=... atalho n=N de=A para=B espera=Et janela=Js costas=sim|nao`: o atalho. `de` e `para` são as distâncias até o jogador antes e depois; `espera` é quanto ele fica parado depois (40 a 60 ticks, maior quanto mais perto); `janela` é a espera mais o tempo de chegar andando até o toque. `costas=sim` não deveria aparecer nunca: é a garantia conferida. (`atalho_teste` é o mesmo salto, chamado por um teste.)
- `CACA id=... ferido n=N recuou=sim|nao dist=D fora=Ft costas=...`: o jogador bateu nele. `recuou=nao` é que não havia lugar longe (ele tenta de novo a cada segundo; quando consegue, `CACA id=... ferido afastou dist=...`). `fora` é quanto tempo ele fica fora da caçada (120 a 180 ticks). Vem com `PERSEGUE -> FERIDO`, e a volta com `FERIDO -> PERSEGUE motivo=VOLTOU dist=... espera=...` (`espera` só não é zero quando ele voltou ainda perto).
- `CACA id=... resumo fim=... duracao=Ns perseguiu=Ns atalhos=N travessias=N golpes=N menorJanela=Xs|- desdeOSalto=Xs|- liberado=longe:sim|nao,semCaminho:sim|nao fugiu=sim|nao truque=sim|nao`: uma por caçada, como quer que ela acabe (`fim` é o motivo do sumiço: `TOCOU`, `TETO_CONTATO`, `VELA`, `ZONA_CALMA`, `SEM_ALVO`...). `perseguiu` conta do fim do aviso. `menorJanela` é a menor janela que um salto deu (a de uma travessia é o próprio aviso no bloco). `desdeOSalto` é medido: do último salto até o fim. `liberado` é o que estava destrancado quando a caçada começou; `fugiu` e `truque`, o que ela deixa anotado.
- `CACA terminou ...` ganhou `fugas=N truques=N`: o total guardado na memória do jogador, já com esta caçada.
- `ENSINO primeiro=CAPTURA pagina=25`: depois da primeira captura, a página 25 foi pedida.

Para conferir depois de uma sessão (o analisador monta a tabela "Uma linha por caçada" na seção "Caçadas, capturas e o outro lado"): quanto durou cada caçada depois do aviso, quantos saltos e quando, a menor janela, e como acabou. Os alertas "Salto nos primeiros quinze segundos depois do aviso" e "Captura a menos de três segundos de um salto" não deveriam aparecer num log da alpha26 em diante. Se as caçadas dele acabarem quase todas em `TETO_CONTATO` ou `TETO_TOTAL` sem ninguém pego, os saltos trancados estão deixando fácil demais: olhe `liberado` e quantas fugas e truques ele já tem.

## 0.9.0-alpha27 — a voz

```
[10253s][Jogador] CACA id=M006 voz=LONGE momento=INICIO dist=24.3 n=1
[10265s][Jogador] CACA id=M006 voz=PERTO momento=FERIDO dist=2.9 n=2
[10301s][Jogador] CACA id=M006 resumo fim=TOCOU ... truque=nao vozes=2
```

- `CACA id=... voz=PERTO|LONGE momento=INICIO|FERIDO|REENCONTRO dist=D n=N`: ele usou a voz. `LONGE` a partir de 14 blocos (a abafada). `INICIO` é o fim do aviso; `FERIDO`, o primeiro golpe do jogador (a voz sai de onde ele foi ferido, antes de sumir); `REENCONTRO`, ele voltou a ver o jogador depois de oito segundos sem saber dele. `n` é quantas nesta caçada (no máximo duas).
- O resumo da caçada ganhou `vozes=N` no fim.

Para conferir depois de uma sessão: a coluna "Vozes" da tabela "Uma linha por caçada". Nenhuma caçada com mais de duas; e, se ele disser que a voz cobriu alguma coisa, o segundo da linha `voz=` mostra o que estava acontecendo.

## 0.9.0-alpha28 — alguém esteve aqui

```
[11200s][Jogador] ALGUEM posto onde=CAVERNA tipo=TOCHAS pos=(-1188,-41,1820) dist=19 tochas=3 ate=(-1190,-41,1832)
[11950s][Jogador] ALGUEM posto onde=CAVERNA tipo=GALERIA pos=(-1201,-38,1811) dist=21 cavados=6 de=(-1210,-40,1800)
[12010s][Jogador] ALGUEM sem_lugar onde=CAVERNA caverna=330 longe=110 semRastro=110 escuras=0
[13020s][Jogador] ALGUEM posto onde=CASA tipo=TOCHA_NA_JANELA pos=(-1340,74,1946) dist=58 daCama=5
[13300s][Jogador] ALGUEM achado tipo=TOCHA_NA_JANELA pos=(-1340,74,1946) depois=280s esta=sim
[13300s][Jogador] FAMILIA familia=MARCA de=ALGUEM_TOCHA_NA_JANELA lugar=CASA
```

- `ALGUEM posto onde=CAVERNA|CASA tipo=TOCHAS|GALERIA|TOCHA_NA_JANELA|TOCHA_NO_CHAO|BANCADA pos=... dist=D ...`: alguém esteve ali. `dist` é até o jogador na hora. Na caverna, `tochas=N ate=...` (a primeira e a última) ou `cavados=6 de=...`; na casa, `daCama=`.
- `ALGUEM sem_lugar onde=CAVERNA caverna=N longe=N semRastro=N escuras=N`: na caverna, a hora era essa e não havia trecho bom. Os números dizem onde parou: quantas células da caverna em volta dele, quantas a dezesseis blocos ou mais, quantas dessas longe de por onde ele andou, e quantas dessas escuras (as escuras que sobram ainda podiam estar à vista). `escuras=0` é caverna que ele já acendeu.
- `ALGUEM achado tipo=... pos=... depois=Ns esta=sim|nao`: ele passou a até quatro blocos e meio dela. `depois` conta desde que foi posta; `esta=nao` é que ele (ou alguém) a tirou antes. Com `esta=sim` vem uma linha `FAMILIA familia=MARCA de=ALGUEM_<tipo>`.

Para conferir depois de uma sessão: a seção "Alguém esteve aqui" do analisador (postas, achadas e em quanto tempo, tiradas, e as vezes sem lugar na caverna).

## 0.9.0-alpha32 — o pico da noite, o sinal que deixa algo e as marcas

```
[5200s][Jogador] ESPERA_ESCURO comecou v=35 noite=nao contexto=ABERTO escalandoHa=412s
[5890s][Jogador] ESPERA_ESCURO fim motivo=AMEACA esperou=690s v=62 noite=sim contexto=FLORESTA
[6010s][Jogador] REFERENTE posto de=ECO item=iron_pickaxe pos=(-1201,64,1830) dist=19
[6075s][Jogador] REFERENTE achado de=ECO depois=65s pos=(-1201,64,1830)
[6160s][Jogador] REFERENTE fim motivo=FOI_EMBORA achado=sim ficou=150s
[6300s][Jogador] MARCA tipo=SUSTO estado=AMEACANDO fase=3 contexto=FLORESTA ultimoEvento=ESPREITA haEvento=4s haSaida=4s criatura=sim noite=sim dim=normal pos=(-1190,64,1822)
```

- `ESPERA_ESCURO comecou v=V noite=sim|nao contexto=C escalandoHa=Ns`: o `ESCALANDO` estava pronto para a ameaça menos o momento (`V < 60`) e passou a esperar, em vez de contar para o fim.
- `ESPERA_ESCURO fim motivo=AMEACA|TEMPO_ESCALANDO|PRESSAO_ALTA esperou=Ns v=V noite=... contexto=...`: como a espera acabou. `AMEACA` é a ameaça que veio; `TEMPO_ESCALANDO`, um dia inteiro de espera (ou quinze minutos sem espera) sem o momento.
- `REFERENTE posto de=<evento> item=<item> pos=(...) dist=D`: o som daquele evento deixou ali um item da barra dele. `REFERENTE achado ... depois=Ns`: ele chegou a quatro blocos, com ela na tela. `REFERENTE fim motivo=FOI_EMBORA|TEMPO achado=sim|nao ficou=Ns`: saiu, fora da vista. `REFERENTE sem_lugar de=... fonte=...` (sem chão bom perto do som) ou `sem_lugar ... motivo=NA_TELA` (o lugar ficou na tela vinte segundos) e `REFERENTE sem_item` (barra vazia).
- `MARCA tipo=SUSTO|PARADO estado=... fase=... contexto=... ultimoEvento=E haEvento=Ns haSaida=Ns criatura=sim|nao noite=sim|nao dim=normal|outro pos=(...)`: ele apertou K ("isso me assustou") ou J ("tá parado"). `haSaida` é o relógio da lacuna (a última saída que passou por `Atencao`).

- `REFLEXO tipo=sinal|controle de=<o que saiu> familia=<família> giro=G tGiro=Ts|- parou=sim|nao desviou=sim|nao voltou=sim|nao andava=sim|nao menu=sim|nao reagiu=sim|nao lugar=<contexto>` (0.9.0-alpha42, `Reflexo`): os três segundos depois de cada saída que passou por `Familias.registrar` (`tipo=sinal`), ou de um momento sem nada, escolhido por hash do UUID e do segundo depois de quinze segundos sem sinal, uns quarenta por hora (`tipo=controle`, `de=-`). `giro` é o maior ângulo entre para onde ele olhava e para onde passou a olhar; `tGiro`, quando passou de 45 graus. `parou` e `desviou` só valem se `andava` (2 b/s ou mais antes). `voltou` é olhar e voltar (30 graus ou mais e terminar a menos de 20 de onde estava). `reagiu` = giro de 45 ou mais, ou parou, ou desviou. Com `menu=sim` a janela não vale (o analisador tira). Um sinal no meio da janela de outro não é medido; um controle aberto cede ao sinal. Só log: não sorteia, não escreve na Memoria, não muda nada. A antiga `REACAO` é outra coisa (os eventos do Diretor, para o aprendizado, sem controle).

Para conferir depois de uma sessão: as seções "O que ele marcou" (a primeira depois das fases), "O sinal que deixa algo", a linha da espera do escuro em "Fases e estados", e os critérios da primeira hora (as marcas e os sinais com lugar seguidos de algo).
