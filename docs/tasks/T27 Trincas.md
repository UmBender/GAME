---
id: T27
title: Trincas
status: done
wave: 4
branch: task/T27-trios
depends_on: ["[[T22 Opções de partida]]"]
adrs: ["[[ADR-T15-1 Timed games read the match clock]]", "[[ADR-T21-1 Every game has its own icon]]"]
feature:
tutorial:
tags: [task, game, logic]
---

# T27 Trincas

## Goal

Cartas com atributos (forma, cor, quantidade, preenchimento). Três cartas
formam uma trinca quando, em cada atributo, são todas iguais ou todas
diferentes. O jogador acha o máximo de trincas na mesa antes do tempo
acabar. Matematicamente, três vetores de 𝔽₃ⁿ cuja soma é zero. Catálogo
lógico-matemático, categoria E (N14 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.trios` e `dev.game.app.ui.games.trios`. Id
`trios`, nome "Trincas", em Lógica. Símbolos, cores e nome são próprios
do app (formas: círculo, quadrado, triângulo; preenchimento: contorno,
listrado, cheio). Não copia a arte de nenhum jogo de cartas.

Opção (T22): `minutes`, valores 1, 2, 3, **visível**, `fromLevel` = 1 em
todos os níveis. Meta = meta por minuto do nível × `minutes`.

Tabela de níveis (`maxLevel = 4`):

| Nível | Atributos | Baralho | Mesa | Meta por minuto |
|-------|-----------|---------|------|-----------------|
| 1 | 3 (sem preenchimento: todas cheias) | 27 | 9 | 4 |
| 2 | 4 | 81 | 12 | 3 |
| 3 | 4 | 81 | 12 | 4 |
| 4 | 4 | 81 | 12 | 5 |

O tempo chega pelas ações (`atMillis`), como na T15
([[ADR-T15-1 Timed games read the match clock]]).

Gerador: embaralha o baralho com o `Rng` da seed e serve a mesa. Quando o
jogador acha uma trinca, as três cartas saem e as próximas do baralho
entram nos lugares. Quando o baralho acaba, ele é embaralhado de novo
(com as cartas fora da mesa), com um `Rng` derivado da seed e do número
da troca.

**Sem sorte:** a mesa sempre tem ao menos uma trinca. Se uma reposição
deixaria a mesa sem trinca, a carta seguinte do baralho que cria uma
trinca troca de lugar com a carta que entraria. Assim não há "não existe
trinca" e o jogador nunca fica parado por azar.

Jogada: tocar três cartas. Trinca: conta acerto e repõe. Não é trinca:
conta erro e desmarca. A rodada termina na primeira ação com `atMillis ≥
minutes × 60 000`. Vence com acertos ≥ meta e erros ≤ acertos ÷ 2
(para baixo). "Desistir" é `Lost`.

Detalhes fechados no spec:

- Cores próprias, distinguíveis também sem visão de vermelho/verde: azul,
  laranja e preto.
- Tocar uma carta marcada a desmarca; a terceira marcada decide a jogada.
- O tempo da última trinca é medido desde o início da rodada, então
  `Média (ms)` = instante da última trinca ÷ acertos (0 sem acertos).
- Reposição: se o baralho tem menos de três cartas, as cartas fora da mesa
  e do baralho (incluída a trinca achada) são embaralhadas e vão para o
  fim dele. A troca "sem sorte" vale também para a mesa inicial (a carta
  trocada é a última a entrar). Se nenhuma carta do baralho cria uma
  trinca, as descartadas são embaralhadas para o fim dele e a busca segue.
  Uma delas sempre serve: o terceiro elemento de um par que fica na mesa
  está fora dela.

Tipos (`dev.game.core.games.trios`):

- `enum TrioShape { CIRCLE, SQUARE, TRIANGLE }`,
  `enum TrioColor { BLUE, ORANGE, BLACK }`,
  `enum TrioFilling { OUTLINE, STRIPED, SOLID }`
- `TrioCard(shape, color, count: Int, filling = SOLID)`, `count` em 1..3
- `TrioChecker.isTrio(first, second, third): Boolean`
- `Deal(table: List<TrioCard>, pile: List<TrioCard>)`; `object TriosDealer`
  com `deck(attributes: Int)`, `deal(level, seed): Deal` e
  `replace(level, seed, deal, positions: Set<Int>, exchange: Int): Deal`
- `TriosLevel(attributes, tableSize, targetPerMinute)`
- `TriosAction`: `Pick(index, atMillis)`, `Tick(atMillis)`,
  `GiveUp(atMillis)`
- `TriosState(level, seed, deal, minutes, selected, found, mistakes,
  nowMillis, lastFoundMillis, gaveUp)`; `TriosParams(level, seed, minutes)`
- `TriosGame`, com `MINUTES` e `levelRules(level)`

App (`dev.game.app.ui.games.trios`): `triosPlayable`, `TriosScreen(state,
onAction)`, `cardDescription(card)` (ex.: "2 quadrados azuis listrados",
"1 círculo laranja em contorno", "3 triângulos pretos cheios").

- **AC-1** — Verificador: tabela de trios (todos iguais num atributo e
  diferentes nos outros; todos diferentes em tudo; quase-acertos: dois
  iguais e um diferente num só atributo) para 3 e 4 atributos.
  *Testes:* `TrioCheckerTest > checker accepts all same or all different per attribute`,
  `TrioCheckerTest > checker rejects two alike and one different`.
- **AC-2** — Gerador: baralho completo e sem repetição para o número de
  atributos; mesa do tamanho do nível; mesma seed → mesma mesa. Nível fora
  de `1..4` é erro.
  *Testes:*
  `TriosGeneratorPropTest > deck holds every card once for any seed and level`,
  `TriosGeneratorPropTest > same seed yields same table for any seed and level`,
  `TriosGameTest > generate rejects a level outside the game`.
- **AC-3** — Sem sorte: depois do início e de qualquer sequência de
  trincas achadas, a mesa tem ao menos uma trinca.
  *Testes:*
  `TriosGeneratorPropTest > table always holds a trio after any found trios for any seed and level`.
- **AC-4** — Rodada: trinca conta e repõe; não-trinca conta erro e
  desmarca; termina no tempo da opção; vence com acertos ≥ meta e erros ≤
  metade dos acertos; ação depois do fim é ignorada.
  *Testes:* `TriosGameTest > found trio is replaced from the deck`,
  `TriosGameTest > wrong pick counts a mistake`,
  `TriosGameTest > minutes option sets the round and the target`,
  `TriosGameTest > reaching the target with few mistakes wins`,
  `TriosGameTest > too many mistakes lose`,
  `TriosGameTest > giving up loses`.
- **AC-5** — Métricas: `Acertos`, `Erros`, `Média (ms)` (tempo médio
  entre trincas).
  *Testes:* `TriosGameTest > record carries found mistakes and mean time`.
- **AC-6** — Tela: cartas em grade de 3 colunas desenhadas no Compose
  (sem imagens), seleção visível, contador de tempo e "Trincas: 3 / 4";
  cada carta descreve seus atributos ao leitor de tela.
  *Testes:* `TriosScreenTest > picking a trio replaces it`,
  `TriosScreenTest > card describes its attributes`,
  `TriosCardDrawingTest > card draws its color and filling`,
  `TriosCardDrawingTest > giving up button sends give up`.
- **AC-7** — Ícone `ic_game_trios.xml`
  ([[ADR-T21-1 Every game has its own icon]]): mostarda-escuro `#7A5C00`,
  três cartas lado a lado com um, dois e três losangos. Cor e desenho
  podem mudar no spec, desde que não repitam os de outro jogo e o branco
  tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-8** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists trios under logic`.

## Out of scope

- A variante de memória com carta oculta (M16 da primeira leva).
- Dica.

## Files owned

- `core/src/main/kotlin/**/games/trios/**` e testes
- `app/src/main/kotlin/**/ui/games/trios/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_trios.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [x] spec — `docs(T27): specify trios acceptance criteria`
- [x] tests — `test(T27): add failing tests for trios`
- [x] models — `feat(T27): add trios types`
- [x] behaviour — `feat(T27): implement trios`
- [x] quality — `chore(T27): pass check`
- [x] docs — `docs(T27): record trios log`

## Log

- 2026-12-10 — Aceita pelo dono em [[Segunda leva de jogos]] (N14).
- 2026-12-10 — Implementada. `./gradlew check` e `koverVerify` verdes
  (app 97,5%, limiar 97 mantido; core 100%).
- 2026-12-10 — Passo 6: `TriosCardDrawingTest` foi adicionado porque o
  desenho das cartas não rodava nos testes (a cobertura do app cairia para
  94,8%). Ele mostrou que listras com metade da espessura do contorno
  sumiam em tela de baixa densidade; ficaram com a mesma espessura (ajuste
  da própria task, coberto por esse teste). O auxiliar `positions` de
  `TriosGameTest` foi reescrito sem laços aninhados (detekt), com as
  mesmas asserções.
- 2026-12-10 — PENDENTE: testes instrumentados, sem aparelho no batch.
  Rodar com o celular plugado: `./gradlew connectedDebugAndroidTest`.
- 2026-12-10 — *Manual checks* (no celular, com o app instalado): as
  cartas e a diferença entre listrado, contorno e cheio são legíveis;
  azul, laranja e preto se distinguem; a seleção é visível; o ícone
  aparece na Home.
- 2026-12-10 — O dono pediu a integração da onda 4: status `done`,
  integrada na `main`. As decisões pendentes e checagens manuais acima
  continuam abertas para o dono conferir no celular.
