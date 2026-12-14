---
id: T43
title: Arranha-céus
status: done
wave: 5
branch: task/T43-skyscrapers
depends_on: ["[[T22 Opções de partida]]", "[[T25 Quadrado latino com blocos]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T43 Arranha-céus

## Goal

Preencher uma grade N × N com prédios de alturas `1..N` sem repetir em
linha nem coluna, de modo que cada pista nas quatro bordas indique
quantos prédios são visíveis olhando naquela direção (prédios mais altos
escondem os mais baixos atrás). Reusa `dev.game.core.latin` e
`dev.game.app.ui.digits` da [[T25 Quadrado latino com blocos]]. Catálogo
lógico-matemático (N12 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.skyscrapers` e
`dev.game.app.ui.games.skyscrapers`. Id `skyscrapers`, nome
"Arranha-céus", em Lógica. Reusa `dev.game.core.latin` e `DigitPad` da
T25.

Opção (T22): `size` (lado da grade), valores 4, 5, 6, **visível**,
`fromLevel` = 4, 4, 5, 5, 6 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`):

| Nível | Pistas nas bordas reveladas | Casas dadas |
|-------|-----------------------------|-------------|
| 1 | 100 % | 20 % |
| 2 | 100 % | 0 % |
| 3 | 85 % | 0 % |
| 4 | 70 % | 0 % |
| 5 | 55 % | 0 % |

Função de visibilidade: para uma sequência de alturas `h₁, …, hₙ`, a
contagem visível é o número de máximos estritos acumulados (quantas
vezes `hᵢ > max(h₁..hᵢ₋₁)`).

Gerador: gera um quadrado latino `size × size` com `LatinSquare.generate`
e o `Rng` da seed, calcula as `4 × size` pistas de visibilidade nas
bordas (topo, base, esquerda, direita) e mantém a fração de pistas e de
casas dadas do nível.

**Sem sorte:** o verificador confere as regras (quadrado latino, dadas
intactas e todas as pistas de visibilidade reveladas satisfeitas), não o
gabarito. Toda grade completa e válida vence.

Partida: igual à T25 (`Place`, `Note`, `Erase`, `GiveUp`). Conflitos de
linha/coluna e bordas completas cuja visibilidade não bate com a pista
ficam destacados. "Desistir" é `Lost` e revela o gabarito.

- **AC-1** — Visibilidade: tabela de casos conhecidos (ex.: `[1,2,3,4] →
  4`, `[4,1,2,3] → 1`, `[2,4,1,3] → 2`, `[3,1,4,2] → 2`).
  *Testes:* `SkyscrapersRulesTest > visible count matches strict running maximums`.
- **AC-2** — Gerador: pistas e dadas concordam com o gabarito; frações
  seguem o nível (arredondadas para baixo); mesma seed e opções → mesmo
  tabuleiro. Nível fora de `1..5` ou tamanho fora de `{4, 5, 6}` é erro.
  *Testes:*
  `SkyscrapersGeneratorPropTest > clues and givens agree with solution for any seed level and size`,
  `SkyscrapersGeneratorPropTest > given and clue counts follow the level for any seed level and size`,
  `SkyscrapersGeneratorPropTest > same seed yields same puzzle for any seed level and size`,
  `SkyscrapersGameTest > game is a logic game with an exposed size option`,
  `SkyscrapersGameTest > generate rejects a level outside the game`.
- **AC-3** — Verificador: aceita o gabarito e outra solução válida;
  rejeita repetição em linha/coluna, pista de visibilidade violada,
  dígito fora de `1..N`, casa dada alterada ou grade incompleta.
  *Testes:*
  `SkyscrapersCheckerTest > checker accepts any valid completion`,
  `SkyscrapersCheckerTest > checker rejects latin and visibility violations`.
- **AC-4** — Jogadas: preencher, anotar, apagar; dadas imutáveis; grade
  completa válida vence; desistir perde; ação após o fim é erro.
  *Testes:*
  `SkyscrapersGameTest > placing and erasing digits updates grid`,
  `SkyscrapersGameTest > given cells cannot change`,
  `SkyscrapersGameTest > valid full grid wins`,
  `SkyscrapersGameTest > giving up loses`,
  `SkyscrapersGameTest > action after the end is rejected`.
- **AC-5** — Métricas: `Tamanho`, `Jogadas`, `Conflitos`.
  *Testes:* `SkyscrapersGameTest > record carries size moves and conflicts`.
- **AC-6** — Tela: grade com pistas nas quatro bordas (topo, base,
  esquerda, direita), destaque de pistas satisfeitas/violadas e
  `DigitPad` da T25. O resultado mostra o gabarito.
  *Testes:*
  `SkyscrapersScreenTest > edge clues render around the grid`,
  `SkyscrapersScreenTest > selecting a cell and digit fills it`,
  `SkyscrapersScreenTest > clue status highlights satisfied and violated borders`,
  `SkyscrapersScreenTest > notes mode marks the cell and erase empties it`,
  `SkyscrapersScreenTest > give up button reports giving up`,
  `SkyscrapersScreenTest > reveal shows the solution`.
- **AC-7** — Ícone `ic_game_skyscrapers.xml`
  ([[ADR-T21-1 Every game has its own icon]]): azul-aço `#004C8C`, três
  prédios de alturas crescentes vistos de lado com seta e número de
  visibilidade. Cor e desenho podem mudar no spec, desde que não repitam
  os de outro jogo e o branco tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-8** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists skyscrapers under logic`.

## Contrato (assinaturas)

`dev.game.core.games.skyscrapers`:

- `enum class ClueSide { TOP, BOTTOM, LEFT, RIGHT }` e
  `enum class ClueStatus { OPEN, SATISFIED, VIOLATED }`.
- `data class CluePosition(val side: ClueSide, val index: Int)`.
- `data class BorderClues(val top: List<Int?>, val bottom: List<Int?>,
  val left: List<Int?>, val right: List<Int?>)`:
  pistas nas 4 bordas (`0 until size`), `null` quando ocultas; `top`/`bottom`
  indexam colunas (`0..size-1`), `left`/`right` indexam linhas (`0..size-1`).
- `SkyscrapersAction`: `Place(cell, digit)`, `Note(cell, digit)`,
  `Erase(cell)`, `GiveUp`.
- `SkyscrapersState(givens: Grid<Int?>, clues: BorderClues,
  values: Grid<Int?>, notes: Grid<Set<Int>>, moves: Int = 0,
  conflicts: Int = 0, gaveUp: Boolean = false)` com `val size = values.rows`.
- `SkyscrapersParams(level, seed, givens: Grid<Int?>,
  clues: BorderClues, solution: Grid<Int>)`.
- `SkyscrapersRules`:
  - `visibleCount(heights: List<Int>): Int`: contagem de máximos estritos
    acumulados na sequência `heights`.
  - `allClues(solution: Grid<Int>): BorderClues`: todas as `4 × size`
    pistas calculadas a partir do gabarito `solution`.
  - `clueStatus(values: Grid<Int?>, side: ClueSide, index: Int, clue: Int): ClueStatus`:
    `OPEN` se a linha/coluna correspondente ainda tem casa vazia; `SATISFIED`
    se completa e `visibleCount` igual a `clue`; `VIOLATED` caso contrário.
  - `violatedClues(values: Grid<Int?>, clues: BorderClues): Set<CluePosition>`:
    pistas reveladas com `clueStatus == VIOLATED`.
  - `solves(givens: Grid<Int?>, values: Grid<Int?>, clues: BorderClues): Boolean`:
    grade completa em `1..N`, dadas intactas, sem conflitos latinos e
    todas as pistas reveladas com `ClueStatus.SATISFIED`.
- `SkyscrapersGame : Game<SkyscrapersParams, SkyscrapersState, SkyscrapersAction>`,
  com `SkyscrapersGame.SIZE = "size"`,
  `SkyscrapersGame.givenCount(level, size)` (`size * size * givenPercent / 100`) e
  `SkyscrapersGame.clueCount(level, size)` (`4 * size * cluePercent / 100`).

`dev.game.app.ui.games.skyscrapers`: `skyscrapersPlayable` e
`SkyscrapersScreen(state, onAction)`.

Descrições de estado de uma casa: `"Vazia"`, `"Notas 1, 3"`, `"Valor 2"`,
`"Valor 2, dada"`, com sufixo `", repetido"` em conflito latino.
Pistas nas bordas: alinhadas às linhas e colunas ao redor de `GridBoard`
(topo, base, esquerda, direita), com `contentDescription` descrevendo
lado, índice (base 1) e valor (ex.: `"Pista topo coluna 1: 3"`,
`"Pista base coluna 2: 1"`, `"Pista esquerda linha 1: 4"`,
`"Pista direita linha 3: 2"`) e `stateDescription` `"Aberta"`,
`"Satisfeita"` ou `"Violada"`. Contador: `"Jogadas: N"`.

UNATTENDED CHOICE (espelhando T25 e T42 conforme `.batch/plan.md`):

- Regras de borda de `Place`, `Note` e `Erase` seguem T25 (`Place` em
  dada ou no mesmo dígito não muda nada; `Note` em preenchida não muda
  nada; `Erase` em dada ou já vazia não muda nada; `Jogadas` conta
  `Place` e `Erase` que alteraram dígito).
- `Conflitos` conta jogadas `Place` que repetem dígito na linha ou
  coluna (`LatinRules.conflicts`, como na T25 e T42); pistas de
  visibilidade violadas são destacadas na tela e impedem a vitória até
  serem corrigidas.
- Uma pista de borda é marcada `Satisfeita` ou `Violada` assim que toda
  a linha ou coluna correspondente estiver preenchida; enquanto houver
  casa vazia na linha/coluna, fica `Aberta`.
- Frações de dadas e de pistas por nível arredondadas para baixo
  (`divisão inteira`).

## Out of scope

- Garantia de solução única via resolvedor (toda solução que satisfaz
  todas as pistas reveladas é aceita).
- Visualização 3D dos prédios.

## Files owned

- `core/src/main/kotlin/**/games/skyscrapers/**` e testes
- `app/src/main/kotlin/**/ui/games/skyscrapers/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_skyscrapers.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [x] spec — `docs(T43): specify skyscrapers acceptance criteria`
- [x] tests — `test(T43): add failing tests for skyscrapers`
- [x] models — `feat(T43): add skyscrapers types`
- [x] behaviour — `feat(T43): implement skyscrapers`
- [x] quality — `chore(T43): pass check`
- [x] docs — `docs(T43): record skyscrapers log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N12).
- 2026-12-14 — TEST REPAIR: `SkyscrapersGameTest > valid full grid wins`, a fixture `clues` tinha `bottom = [1, 2, 3, 2]` e `right = [1, 2, 3, 3]` em vez de `[1, 2, 2, 4]` para o quadrado `1234/2143/3412/4321`, contradizendo AC-1 (máximos estritos acumulados), AC-3 (`solves`) e AC-4 (grade completa válida vence).
- 2026-12-14 — Implementados `SkyscrapersRules` (`visibleCount`, `allClues`, `clueStatus`, `violatedClues`, `solves`), `SkyscrapersGame` (gerador determinístico sobre `LatinSquare.generate`, dadas e pistas nas 4 bordas por nível, ações `Place`/`Note`/`Erase`/`GiveUp`, métricas `Tamanho`, `Jogadas`, `Conflitos`), `SkyscrapersScreen` (grade com pistas nas quatro bordas alinhadas a `GridBoard`, destaque de pistas `Aberta`/`Satisfeita`/`Violada` e conflitos latinos, `DigitPad` da T25) e `skyscrapersSolution` (`ADR-T10-1`).
- 2026-12-14 — Qualidade (`ced2d1b`): extraído `keepClues` em `SkyscrapersGame` e ajustada formatação de `SkyscrapersScreen`; `./gradlew check koverVerify` (incluindo `:core:koverVerify`, `:app:koverVerify`, `ktlintCheck`, `detekt`, `lintDebug`, `assembleDebug` e `batchToolTest`) verde.
- 2026-12-14 — PENDENTE (testes instrumentados no aparelho): `./gradlew connectedDebugAndroidTest` (não roda no sandbox sem aparelho conectado).
- 2026-12-14 — Manual checks: alinhamento das pistas nas 4 bordas no 6 × 6 e aparência do ícone `ic_game_skyscrapers` na Home.
- 2026-12-14 — O dono pediu a integração das tasks do batch: status `done`,
  integrada na `main`. As checagens manuais acima continuam abertas para
  o dono conferir no celular.
