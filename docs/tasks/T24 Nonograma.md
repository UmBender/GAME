---
id: T24
title: Nonograma
status: done
wave: 4
branch: task/T24-nonogram
depends_on: ["[[T22 Opções de partida]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T24 Nonograma

## Goal

Grade em branco com pistas nas bordas: cada linha e cada coluna diz o
tamanho dos blocos de casas pintadas, em ordem (ex.: `3 1`). O jogador
pinta as casas até todas as pistas baterem. Catálogo lógico-matemático,
categoria D (N2 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.nonogram` e `dev.game.app.ui.games.nonogram`.
Id `nonogram`, nome "Nonograma", em Lógica. Grade `Grid` da T05. Pistas
nas bordas como na T13.

Opção (T22): `side`, valores 5, 10, 15, **visível**, `fromLevel` = 5,
5, 10, 10, 15 (níveis 1 a 5). O lado só alonga a sessão. O nível mede a
densidade.

Tabela de níveis (`maxLevel = 5`): porcentagem de casas pintadas no
gabarito, 65 %, 60 %, 55 %, 50 %, 45 % (arredondada para baixo). Densidade
menor dá pistas menos informativas.

Gerador: sorteia exatamente essa quantidade de casas com o `Rng` da seed
(embaralhamento parcial). Toda linha e toda coluna têm ao menos uma casa
pintada; se alguma ficar vazia, sorteia de novo. Calcula as pistas.

**Sem sorte:** o verificador confere as pistas, não o gabarito. Toda
grade que bate as pistas vence, e o gabarito garante que existe uma.

Toque numa casa: vazia → pintada → marcada com X → vazia. O X é só uma
anotação e conta como vazia. Uma pista que já bate fica esmaecida. Vence
quando todas as linhas e colunas batem. "Desistir" é `Lost` e mostra o
gabarito ([[ADR-T11-1 Giving up is a game action that loses]]).

Contrato (pacote `dev.game.core.games.nonogram`):

- `Nonogram.kt`: `enum class Mark { EMPTY, FILLED, CROSSED }`;
  `sealed interface NonogramAction { Tap(cell), GiveUp }`;
  `NonogramLevel(side, density)` (densidade em %);
  `NonogramState(marks: Grid<Mark>, rowClues: List<List<Int>>,
  colClues: List<List<Int>>, taps = 0, gaveUp = false)`;
  `NonogramParams(level, seed, solution: Grid<Boolean>)`, cujo
  `initialState` é a grade toda vazia com as pistas do gabarito.
- `NonogramRules.kt`: `lineClue(line: List<Mark>): List<Int>` (linha sem
  pintada → `[0]`), `rowClues(marks: Grid<Mark>)`, `colClues(marks)`,
  `solves(marks, rowClues, colClues): Boolean` (o verificador).
- `NonogramGame.kt`: `NonogramGame : Game<…>`, com
  `NonogramGame.levelFor(level)`. `generate(level, seed, options)` usa
  `options["side"]` (sem a chave, o lado do nível; valor fora de 5/10/15
  é erro).
- Tela `NonogramScreen.kt`: `nonogramPlayable` e
  `NonogramScreen(state, onAction)`. O gabarito aparece no resultado
  (`reveal`) como texto: `Solução (· = vazia):` e uma linha por linha da
  grade, `#` pintada e `·` vazia, separadas por espaço.
- Semântica da tela: casas descritas pelo `GridBoard`, com estado
  `Vazia`, `Pintada` ou `Marcada`; cada pista é um nó descrito
  `Pistas da linha N: 2 1` / `Pistas da coluna N: 2 1`, com estado
  `Certa` ou `Pendente`; contador `Toques: n`.

UNATTENDED CHOICE: as pistas não ocupam uma casa extra do `GridBoard`
(como as somas da T13), porque uma linha pode ter vários números. Ficam
numa faixa própria à esquerda (em linha) e acima (empilhadas), alinhadas
às casas, e o `GridBoard` desenha só a grade.

- **AC-1** — Gerador: lado da opção; quantidade de pintadas pela
  densidade do nível; nenhuma linha ou coluna vazia; as pistas são as do
  gabarito; mesma seed e opções → mesma grade. Nível fora de `1..5` é erro.
  *Testes:*
  `NonogramGeneratorPropTest > answer matches its clues for any seed level and side`,
  `NonogramGeneratorPropTest > filled count follows the level density for any seed level and side`,
  `NonogramGeneratorPropTest > same seed yields same puzzle for any seed level and side`,
  `NonogramGameTest > generate rejects a level outside the game`,
  `NonogramGameTest > side is a visible option following the level`,
  `NonogramGameTest > generate rejects a side outside the option`.
- **AC-2** — Pistas: tabela de linhas → pistas (`..##.#` → `2 1`;
  `......` → `0`; `######` → `6`; X conta como vazia).
  *Testes:* `NonogramCluesTest > clues of a line count its runs`.
- **AC-3** — Verificador: aceita o gabarito e uma solução diferente que
  bate as pistas (construída à mão); rejeita uma casa a mais, uma a menos,
  e blocos certos na ordem errada.
  *Testes:* `NonogramCheckerTest > checker accepts any grid matching the clues`,
  `NonogramCheckerTest > checker rejects near misses`.
- **AC-4** — Jogadas: o toque cicla vazia → pintada → X → vazia; tudo
  batendo vence; desistir perde; ação depois do fim é erro.
  *Testes:* `NonogramGameTest > tap cycles empty filled and crossed`,
  `NonogramGameTest > matching every clue wins`,
  `NonogramGameTest > giving up loses`,
  `NonogramGameTest > action after the end is rejected`.
- **AC-5** — Métricas: `Lado`, `Toques`.
  *Testes:* `NonogramGameTest > record carries side and taps`.
- **AC-6** — Tela: `GridBoard` com as pistas de coluna acima e as de linha
  à esquerda, pista que bate esmaecida, botão "Desistir". No 15 × 15 a
  grade cabe na largura sem rolar.
  *Testes:* `NonogramScreenTest > tapping cells updates the clue state`,
  `NonogramScreenTest > solving the grid wins`,
  `NonogramScreenTest > giving up loses the match`,
  `NonogramScreenTest > fifteen by fifteen grid fits the width`,
  `NonogramScreenTest > reveal shows the answer row by row`.
- **AC-7** — Ícone `ic_game_nonogram.xml`
  ([[ADR-T21-1 Every game has its own icon]]): quase preto `#212121`,
  grade 5 × 5 com algumas casas pintadas e pequenos números na borda de
  cima e da esquerda. Cor e desenho podem mudar no spec, desde que não
  repitam os de outro jogo e o branco tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-8** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists nonogram under logic`.

## Out of scope

- Grades com desenho (imagens prontas) e cores.
- Arrastar para pintar várias casas de uma vez.

## Files owned

- `core/src/main/kotlin/**/games/nonogram/**` e testes
- `app/src/main/kotlin/**/ui/games/nonogram/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_nonogram.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [x] spec — `docs(T24): specify nonogram acceptance criteria`
- [x] tests — `test(T24): add failing tests for nonogram`
- [x] models — `feat(T24): add nonogram types`
- [x] behaviour — `feat(T24): implement nonogram`
- [x] quality — `chore(T24): pass check`
- [x] docs — `docs(T24): record nonogram log`

## Log

- 2026-12-10 — Aceita pelo dono em [[Segunda leva de jogos]] (N2).
- 2026-12-10 — Implementada: gerador, regras, jogo e tela. `./gradlew check
  koverVerify` verde; cobertura `core` 100 % e `app` 97,6 % (limiares 100 e
  97, sem mudança). Sem ADR novo e sem desvio do spec. A faixa das pistas
  de linha ocupa 28 % da largura, e o número encolhe com a casa (no máximo
  14 dp, sem seguir o tamanho de fonte do sistema).
- 2026-12-10 — PENDENTE: testes instrumentados (tarefa Gradle
  `connectedDebugAndroidTest`), com o aparelho plugado.
- 2026-12-10 — *Manual checks*, no app instalado no celular: no 15 × 15, ver
  se as pistas se leem e se dá para tocar a casa certa; ver o contraste da
  pista esmaecida e das casas pintadas e marcadas.
- 2026-12-10 — O dono pediu a integração da onda 4: status `done`,
  integrada na `main`. As decisões pendentes e checagens manuais acima
  continuam abertas para o dono conferir no celular.
