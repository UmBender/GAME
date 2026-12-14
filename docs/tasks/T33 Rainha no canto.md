---
id: T33
title: Rainha no canto
status: done
wave: 4
branch: task/T33-corner-queen
depends_on: ["[[T22 Opções de partida]]"]
adrs: ["[[ADR-T04-1 Flash phases driven by the injected clock]]", "[[ADR-T05-1 Grid coordinates and board sizing]]", "[[ADR-T10-1 Games reveal text on the result screen]]", "[[ADR-T14-1 Opponent replies are actions after a clock pause]]", "[[ADR-T21-1 Every game has its own icon]]", "[[ADR-T22-1 Match options beside the level]]"]
feature:
tutorial:
tags: [task, game, logic]
---

# T33 Rainha no canto contra o app

## Goal

Uma rainha num tabuleiro. Na sua vez, cada jogador a move quantas casas
quiser em uma de três direções: para a esquerda, para baixo, ou na
diagonal para baixo e para a esquerda. Quem leva a rainha ao canto
inferior esquerdo vence. O app joga perfeito, e o jogador sempre começa
de uma posição vencedora: errar uma vez basta para perder. As posições
perdedoras seguem a razão áurea. Catálogo lógico-matemático, categoria F
(N26 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.cornerqueen` e
`dev.game.app.ui.games.cornerqueen`. Id `corner_queen`, nome "Rainha no
canto", em Lógica. A resposta do app segue
[[ADR-T14-1 Opponent replies are actions after a clock pause]], como no
Nim.

A posição é `(x, y)`, a distância ao canto em colunas e linhas. O canto é
`(0, 0)`. Na grade da T05 (`Cell(row, col)` com `(0, 0)` no topo à
esquerda), `(x, y)` mapeia para `row = side - 1 - y` e `col = x`, de modo
que o canto `(0, 0)` fica em `Cell(side - 1, 0)` (canto inferior
esquerdo).

Tipos em `dev.game.core.games.cornerqueen`:

- `CornerQueen.kt`: `QueenPos(x, y)` (com `toCell(side)` e
  `QueenPos.fromCell(cell, side)`), `Turn` (`PLAYER`, `APP`),
  `CornerQueenMistake(from, played, best)`, `CornerQueenAction`
  (`Move(to)`, `Reply`, `GiveUp`), `CornerQueenState`, `CornerQueenParams`.
- `CornerQueenTheory.kt`: `CornerQueenTheory` com `isCold(pos)`,
  `coldPairs(limit)` e `coldPositions(side)`.
- `CornerQueenRules.kt`: `CornerQueenRules` com `isValidMove(from, to)` e
  `reachableMoves(from)`.
- `CornerQueenStrategy.kt`: `CornerQueenStrategy.reply(pos)`.
- `CornerQueenGame.kt`: `CornerQueenGame` com `info`, `generate(level,
  seed)`, `generate(level, seed, options)`, `apply`, `outcome`,
  `metrics` e `levelFor(level)`.

Em `dev.game.app.ui.games.cornerqueen`: `CornerQueenScreen.kt` define
`cornerQueenPlayable`, `APP_REPLY_PAUSE_MILLIS = 800L`,
`HINT_DURATION_MILLIS = 3_000L` e `CornerQueenScreen(state, onAction)`.

Posições perdedoras (P), para quem vai jogar: os pares `(aₖ, bₖ)` e
`(bₖ, aₖ)` com `a₀ = b₀ = 0`, `aₖ` = o menor inteiro ainda não usado em
nenhum par, e `bₖ = aₖ + k`. A tabela é construída com inteiros, sem
ponto flutuante.

Opção (T22): `side` (lado do tabuleiro), valores 8, 12, 16, 20, 25,
**oculta**, `fromLevel` = 8, 12, 16, 20, 25 (níveis 1 a 5). Tabuleiros
maiores exigem posições P mais distantes, então por ora o lado é
dificuldade.

Tabela de níveis (`maxLevel = 5`): lado pela opção. Nos níveis 1 e 2, as
casas P aparecem marcadas por 3 s no início da partida (pelo relógio),
como dica. Nos níveis 3 a 5, não há dica.

Gerador: sorteia a posição inicial com o `Rng` da seed entre as posições
**não-P** do tabuleiro, com `x + y ≥ lado ÷ 2`. O jogador move primeiro.

Estratégia do app:

- **Numa posição não-P** (o jogador errou): move para uma posição P
  alcançável, que sempre existe. Se houver mais de uma, escolhe a
  primeira numa ordem fixa: esquerda, baixo, diagonal.
- **Numa posição P** (o jogador jogou certo): não há lance vencedor, e o
  app faz o menor movimento, 1 casa para a esquerda se der, senão 1 para
  baixo.

**Sem sorte:** o jogador começa numa posição vencedora, e há sempre um
movimento que entrega uma P ao app. Quem joga certo vence sempre.

Jogada: tocar uma casa alcançável em uma das três direções. Vence quem
leva a rainha a `(0, 0)`. "Desistir" é `Lost`. No resultado
([[ADR-T10-1 Games reveal text on the result screen]]), `PlayableGame.reveal`
só recebe `params` (sem o histórico de lances), então mostra um lance
vencedor a partir da posição inicial (`params.start`), enquanto
`CornerQueenState.firstMistake` guarda o primeiro movimento errado e a
resposta certa daquela posição para eventual extensão futura do contrato.

- **AC-1** — Posições P: os primeiros pares são `(0,0) (1,2) (3,5) (4,7)
  (6,10) (8,13)` e simétricos; nenhum movimento leva de uma P a outra P;
  de toda não-P há um movimento para uma P (propriedade até 30 × 30).
  *Testes:* `CornerQueenTheoryTest > first cold positions are the known pairs`,
  `CornerQueenTheoryPropTest > no move joins two cold positions for any position`,
  `CornerQueenTheoryPropTest > every hot position reaches a cold one for any position`.
- **AC-2** — Gerador: posição inicial não-P dentro do tabuleiro com `x + y
  ≥ lado ÷ 2`; mesma seed → mesma posição. Nível fora de `1..5` é erro.
  *Testes:*
  `CornerQueenGeneratorPropTest > start is hot and fits the board for any seed and level`,
  `CornerQueenGeneratorPropTest > same seed yields same start for any seed and level`,
  `CornerQueenGameTest > generate rejects a level outside the game`.
- **AC-3** — Jogo: movimento só nas três direções e para dentro; o app
  responde depois da pausa e sempre entrega uma P; quem chega a `(0,0)`
  vence; jogar sempre para uma P vence; um erro deixa o app vencer;
  desistir perde.
  *Testes:* `CornerQueenGameTest > only left down and diagonal moves are allowed`,
  `CornerQueenGameTest > app always leaves a cold position after a mistake`,
  `CornerQueenGameTest > reaching the corner wins`,
  `CornerQueenGamePropTest > always moving to a cold position wins for any seed and level`,
  `CornerQueenGameTest > giving up loses`.
- **AC-4** — Métricas: `Lado`, `Lances`, `Primeiro erro` (número do lance,
  0 se não errou).
  *Testes:* `CornerQueenGameTest > record carries side moves and first mistake`.
- **AC-5** — Tela: tabuleiro quadriculado com a rainha, casas alcançáveis
  destacadas, a dica dos níveis 1 e 2 por 3 s, e "Sua vez" / "Vez do app".
  *Testes:* `CornerQueenScreenTest > tapping a reachable cell moves the queen`,
  `CornerQueenScreenTest > hint shows cold cells for three seconds on early levels`.
- **AC-6** — Ícone `ic_game_corner_queen.xml`
  ([[ADR-T21-1 Every game has its own icon]]): ardósia `#263238`, coroa
  simples com três setas (esquerda, baixo, diagonal) para um canto
  marcado. Cor e desenho podem mudar no spec, desde que não repitam os de
  outro jogo e o branco tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-7** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists corner queen under logic`.

## Out of scope

- Variantes com várias rainhas (soma de jogos) e app que erra de
  propósito.

## Files owned

- `core/src/main/kotlin/**/games/cornerqueen/**` e testes
- `app/src/main/kotlin/**/ui/games/cornerqueen/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_corner_queen.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [x] spec — `docs(T33): specify corner queen acceptance criteria`
- [x] tests — `test(T33): add failing tests for corner queen`
- [x] models — `feat(T33): add corner queen types`
- [x] behaviour — `feat(T33): implement corner queen`
- [x] quality — `chore(T33): pass check`
- [x] docs — `docs(T33): record corner queen log`

## Log

- 2026-12-10 — Aceita pelo dono em [[Segunda leva de jogos]] (N26).
- 2026-12-14 — DECISÃO PENDENTE DO DONO: o spec pede mostrar no resultado o primeiro movimento errado do jogador e o movimento certo daquela posição via [[ADR-T10-1 Games reveal text on the result screen]], mas `PlayableGame.reveal` recebe apenas `params: P` (não conhece o estado final nem os lances jogados). Opções: (a) manter `PlayableGame`, `MatchRecord`, `MatchScreen` e `GameApp` intactos (dentro de *Files owned*, como na T23) e revelar em `reveal(params)` um lance vencedor a partir da posição inicial `params.start`, guardando `firstMistake` em `CornerQueenState`; (b) alterar `PlayableGame`/`MatchScreen`/`GameApp` fora de *Files owned* com novo ADR para passar `state` ao `reveal`; (c) expor coordenadas do erro em `metrics`. Escolhida (a) por ser a opção conservadora que respeita `ADR-T10-1`, o precedente da T23 e *Files owned*.
- 2026-12-14 — Spec refinado com mapeamento `(x, y) ↔ Cell(row, col)` da T05 e assinaturas de `:core` e `:app`.
- 2026-12-14 — TEST REPAIR: `CornerQueenGameTest > reaching the corner wins`, movia de `(3, 3)` para `(2, 2)` esperando resposta `(0, 0)` embora `(2, 2)` responda `(1, 2)` pela prioridade esquerda → baixo → diagonal (trocado para `(1, 1)`), Spec (estratégia do app e AC-3).
- 2026-12-14 — Implementados `QueenPos`, `CornerQueenTheory` (posições frias com aritmética inteira), `CornerQueenRules`, `CornerQueenStrategy` (prioridade esquerda → baixo → diagonal em não-P e 1 casa à esquerda em P), `CornerQueenGame` e `CornerQueenScreen` (dica de 3 s nos níveis 1–2 e pausa de 800 ms pelo relógio antes da resposta do app).
- 2026-12-14 — `./gradlew check` e `koverVerify` verdes (`:core` em 100% e `:app` em 98,36% de cobertura de linhas, mantendo limiar 98 em `app/build.gradle.kts`).
- 2026-12-14 — PENDENTE (testes instrumentados no aparelho): `./gradlew connectedDebugAndroidTest` (não roda no sandbox sem aparelho conectado).
- 2026-12-14 — Manual checks: legibilidade do tabuleiro 25 × 25 no aparelho, sensação de tempo da dica de 3 s e aparência do ícone `ic_game_corner_queen` na Home.
- 2026-12-14 — O dono pediu a integração das tasks do batch: status `done`,
  integrada na `main`. A decisão pendente e as checagens manuais acima
  continuam abertas para o dono conferir no celular.
