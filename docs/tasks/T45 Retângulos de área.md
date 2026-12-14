---
id: T45
title: Retângulos de área
status: done
wave: 5
branch: task/T45-area-rectangles
depends_on: ["[[T05 Grade e tabuleiro comum]]", "[[T22 Opções de partida]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T45 Retângulos de área

## Goal

Particionar uma grade N × N em retângulos sem sobreposição que cubram
todas as casas, de modo que cada retângulo contenha exatamente um número
igual à sua área em casas (Shikaku). Treina fatoração de áreas e
particionamento geométrico. Catálogo lógico-matemático (N15 em
[[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.arearect` e
`dev.game.app.ui.games.arearect`. Id `area_rectangles`, nome "Retângulos
de área", em Lógica. Usa `GridBoard` (T05).

Opção (T22): `side` (lado da grade), valores 5, 6, 7, 8, **visível**,
`fromLevel` = 5, 5, 6, 7, 8 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`):

| Nível | Lado padrão | Área máxima de um retângulo |
|-------|-------------|-----------------------------|
| 1 | 5 | 6 |
| 2 | 5 | 9 |
| 3 | 6 | 12 |
| 4 | 7 | 15 |
| 5 | 8 | 18 |

Gerador: particiona a grade `side × side` por cortes recursivos
(horizontais ou verticais) com o `Rng` da seed até todo retângulo ter
área dentro de `2..maxArea` (permitindo área 1 apenas se inevitável). Em
cada retângulo da partição, sorteia uma casa para receber o número igual
à área daquele retângulo.

**Sem sorte:** o verificador confere as regras, não o gabarito:
1. cada retângulo está dentro da grade;
2. não há sobreposição entre retângulos;
3. toda casa da grade pertence a exatamente um retângulo;
4. cada retângulo contém exatamente uma pista numérica, e sua área
   (`altura × largura`) é igual a essa pista.

Partida: o jogador cria um retângulo selecionando dois cantos opostos
(toque no canto A, depois toque no canto B — ou arrastando de A até B).
Se o novo retângulo se sobrepuser a retângulos existentes, substitui ou
rejeita (definido de forma consistente no spec). Tocar um retângulo já
desenhado (ou botão "Desfazer") permite removê-lo. Vence quando a
partição completa satisfaz todas as regras. "Desistir" é `Lost` e revela
o gabarito.

- **AC-1** — Gerador: partição cobre exatamente todas as `side²` casas
  sem sobreposição, cada retângulo contém sua pista com área correta e
  respeita o limite do nível (`2..maxArea`); mesma seed e opções → mesmo
  tabuleiro. Nível fora de `1..5` ou lado fora de `{5, 6, 7, 8}` é erro.
  *Testes:*
  `AreaRectGeneratorPropTest > partition covers grid with valid area clues for any seed level and side`,
  `AreaRectGeneratorPropTest > same seed yields same puzzle for any seed level and side`,
  `AreaRectGameTest > game is a logic game with an exposed side option`,
  `AreaRectGameTest > generate rejects a level or side outside the game`.
- **AC-2** — Verificador: aceita o gabarito e outra partição válida com
  as mesmas pistas; rejeita retângulo fora da grade, retângulo com área
  errada, retângulo com duas pistas ou nenhuma pista, sobreposição e
  cobertura incompleta.
  *Testes:*
  `AreaRectCheckerTest > checker accepts any valid partition`,
  `AreaRectCheckerTest > checker rejects wrong area overlap and missing cells`.
- **AC-3** — Jogadas: adicionar retângulo por dois cantos, substituir
  retângulos sobrepostos, remover retângulo, desfazer, completar partição
  válida vence, desistir perde e ação após o fim é erro.
  *Testes:*
  `AreaRectGameTest > adding a rectangle records it on the board`,
  `AreaRectGameTest > adding an overlapping rectangle replaces overlapped ones`,
  `AreaRectGameTest > removing or undoing clears the rectangle`,
  `AreaRectGameTest > valid full partition wins`,
  `AreaRectGameTest > giving up loses`,
  `AreaRectGameTest > action after the end is rejected`.
- **AC-4** — Métricas: `Lado`, `Jogadas`, `Retângulos`.
  *Testes:* `AreaRectGameTest > record carries side moves and rectangles`.
- **AC-5** — Tela: `GridBoard` mostrando os números de área, bordas e
  preenchimento translúcido dos retângulos desenhados, seleção de dois
  cantos (re-tocar o canto âncora cancela), remoção ao tocar dentro de
  um retângulo sem âncora ativa, botões "Desfazer" e "Desistir", e
  revelação do gabarito ao final.
  *Testes:*
  `AreaRectScreenTest > tapping two corners draws a rectangle`,
  `AreaRectScreenTest > tapping anchor again cancels selection`,
  `AreaRectScreenTest > tapping inside a rectangle removes it`,
  `AreaRectScreenTest > undo removes the last rectangle`,
  `AreaRectScreenTest > give up button reports giving up`,
  `AreaRectScreenTest > reveal shows the solution`.
- **AC-6** — Ícone `ic_game_area_rectangles.xml`
  ([[ADR-T21-1 Every game has its own icon]]): vermelho-tijolo `#B71C1C`,
  grade dividida em retângulos assimétricos com seus números de área.
  Cor e desenho podem mudar no spec, desde que não repitam os de outro
  jogo e o branco tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-7** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists area rectangles under logic`.

## Contrato (assinaturas)

`dev.game.core.games.arearect`:

- `data class Rect(val top: Int, val left: Int, val bottom: Int, val right: Int)` com `init { require(top <= bottom && left <= right) }`, `val height: Int`, `val width: Int`, `val area: Int`, `operator fun contains(cell: Cell): Boolean`, `fun overlaps(other: Rect): Boolean`, `fun cells(): List<Cell>`, e `Rect.fromCorners(a: Cell, b: Cell): Rect`.
- `sealed interface AreaRectAction`: `Place(val a: Cell, val b: Cell)`, `Remove(val cell: Cell)`, `Undo`, `GiveUp`.
- `data class AreaRectState(val clues: Grid<Int?>, val rectangles: List<Rect> = emptyList(), val moves: Int = 0, val gaveUp: Boolean = false)` com `val side: Int` e `val rectangleCount: Int`.
- `data class AreaRectParams(override val level: Int, override val seed: Long, val clues: Grid<Int?>, val solution: List<Rect>) : GameParams<AreaRectState>`.
- `object AreaRectRules`:
  - `isInside(rect: Rect, rows: Int, cols: Int): Boolean`
  - `clueCellsIn(rect: Rect, clues: Grid<Int?>): List<Cell>`
  - `isValidRectangle(rect: Rect, clues: Grid<Int?>): Boolean`
  - `solves(clues: Grid<Int?>, rectangles: List<Rect>): Boolean`
- `class AreaRectGame : Game<AreaRectParams, AreaRectState, AreaRectAction>` com `AreaRectGame.SIDE = "side"` e `AreaRectGame.maxAreaForLevel(level: Int): Int` (`[6, 9, 12, 15, 18]`).

`dev.game.app.ui.games.arearect`: `areaRectanglesPlayable` e `AreaRectScreen(state, onAction)`.

Descrições semânticas: casa âncora `"Canto selecionado"` (ou `"Canto selecionado, pista N"`), casa dentro de um retângulo `"Retângulo de área A"` (ou `"Retângulo inválido"` quando `isValidRectangle` é falso; inclui `", pista N"` se houver pista), casa fora de retângulos `"Livre"` (ou `"Pista N"`). Contador `"Jogadas: N"`, botões `"Desfazer"` e `"Desistir"`, revelação `"Gabarito:\n..."` com letras `A..Z`, `a..z` identificando cada retângulo da partição.

UNATTENDED CHOICE (conforme `.batch/plan.md`):

- Sobreposição ao criar retângulo: o novo retângulo `Place(a, b)` substitui quaisquer retângulos existentes que se sobreponham a ele (removendo-os antes de inserir o novo).
- Remoção: tocar dentro de um retângulo já desenhado (quando não há canto âncora selecionado) emite `Remove(cell)`; tocar o mesmo canto âncora pela segunda vez cancela a seleção sem alterar o tabuleiro; "Desfazer" limpa o canto âncora e emite `Undo` (removendo o último retângulo da lista).
- Cortes do gerador: ao particionar um retângulo com `area > maxArea`, prefere cortes que produzam duas metades com `area >= 2`, recorrendo a qualquer corte apenas se inevitável; em `5..8` com `maxArea >= 6`, nenhuma peça fica com área 1.

## Out of scope

- Garantia de solução única via resolvedor (toda partição válida vence).
- Retângulos em formato não-retangular (poliominós).

## Files owned

- `core/src/main/kotlin/**/games/arearect/**` e testes
- `app/src/main/kotlin/**/ui/games/arearect/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_area_rectangles.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir
- `docs/Home.md`: status da task (passo 7)

## Subtasks (one commit each)

- [x] spec — `docs(T45): specify area rectangles acceptance criteria`
- [x] tests — `test(T45): add failing tests for area rectangles`
- [x] models — `feat(T45): add area rectangles types`
- [x] behaviour — `feat(T45): implement area rectangles`
- [x] quality — `chore(T45): pass check`
- [x] docs — `docs(T45): record area rectangles log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N15).
- 2026-12-14 — Início da T45 na branch `task/T45-area-rectangles`: spec e contrato de assinaturas detalhados conforme decisões do plano.
- 2026-12-14 — Implementados `Rect` (`overlaps`, `cells`, `fromCorners`), `AreaRectRules` (`isInside`, `clueCellsIn`, `isValidRectangle`, `solves`), `AreaRectGame` (partição recursiva determinística preferindo cortes com áreas ≥ 2 dentro de `2..maxArea`, aplicação de `Place`/`Remove`/`Undo`/`GiveUp`, métricas `Lado`, `Jogadas`, `Retângulos`) e `AreaRectScreen` (seleção de dois cantos, remoção por toque, desfazer, desistir, bordas externas e preenchimento translúcido dos retângulos, revelação do gabarito com letras).
- 2026-12-14 — Qualidade (`dac3a17`): extração de `AreaRectHeader`, `handleCellTap` e constantes de paleta em `AreaRectScreen`, simplificação de `solves` em `AreaRectRules` (`ReturnCount`) e reuso de `Grid.requireInside` em `AreaRectGame`; `./gradlew check` e `./gradlew koverVerify` verdes (100% em `:core`, 98,17% em `:app`).
- 2026-12-14 — PENDENTE (testes instrumentados no aparelho): `./gradlew connectedDebugAndroidTest` (não roda no sandbox sem aparelho conectado).
- 2026-12-14 — Manual checks: legibilidade das bordas, preenchimento translúcido dos retângulos sobre a grade 8 × 8 e aparência do ícone `ic_game_area_rectangles` na Home.
- 2026-12-14 — O dono pediu a integração das tasks do batch: status `done`,
  integrada na `main`. As checagens manuais acima continuam abertas para
  o dono conferir no celular.
