---
id: T44
title: Barracas e árvores
status: done
wave: 5
branch: task/T44-tents
depends_on: ["[[T05 Grade e tabuleiro comum]]", "[[T22 Opções de partida]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T44 Barracas e árvores

## Goal

Colocar barracas numa grade com árvores de modo que exista um
emparelhamento 1-para-1 entre barracas e árvores ortogonalmente
adjacentes, nenhuma barraca toque outra (nem na diagonal), e a contagem
de barracas em cada linha e coluna bata com os totais nas bordas.
Catálogo lógico-matemático (N21 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.tents` e `dev.game.app.ui.games.tents`. Id
`tents`, nome "Barracas e árvores", em Lógica. Usa `GridBoard` (T05) e
totais nas bordas (como na T13).

Opção (T22): `side` (lado da grade), valores 6, 8, 10, **visível**,
`fromLevel` = 6, 6, 8, 8, 10 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`):

| Nível | Lado padrão | Fração de pistas de borda reveladas |
|-------|-------------|-------------------------------------|
| 1 | 6 | 100 % |
| 2 | 6 | 100 % (maior densidade de árvores) |
| 3 | 8 | 100 % |
| 4 | 8 | 85 % |
| 5 | 10 | 80 % |

Gerador: com o `Rng` da seed, posiciona primeiro um conjunto de barracas
que não se tocam (nem em 8-vizinhança), e para cada barraca escolhe uma
casa ortogonal livre para colocar sua árvore. Depois calcula os totais
de barracas por linha e coluna (revelando conforme o nível) e descarta
barracas, entregando só as árvores e as pistas de borda.

**Sem sorte:** o verificador confere as regras (não o gabarito):
1. nenhuma barraca sobre árvore;
2. nenhuma dupla de barracas se toca em 8-vizinhança;
3. todos os totais revelados de linha e coluna batem;
4. existe emparelhamento perfeito entre o conjunto de barracas e o
   conjunto de árvores por adjacência ortogonal (verificado por
   emparelhamento bipartido máximo, ex.: Kuhn/Hopcroft-Karp).

Partida: tocar uma casa sem árvore alterna entre `Vazia → Barraca →
Grama (marcada como vazia) → Vazia`. Barracas que se tocam ou
linhas/colunas que estouram o total ficam destacadas. Vence quando todas
as regras acima são satisfeitas. "Desistir" é `Lost` e revela o
gabarito.

- **AC-1** — Gerador: árvores e barracas do gabarito formam solução
  válida (emparelhadas, sem barracas adjacentes em 8-vizinhança, totais
  corretos); densidades e frações de pistas seguem o nível (nível 2 mais
  denso que o 1); mesma seed e opções → mesmo tabuleiro. Nível fora de
  `1..5` ou lado fora de `{6, 8, 10}` é erro.
  *Testes:*
  `TentsGeneratorPropTest > generated solution satisfies every rule for any seed level and side`,
  `TentsGeneratorPropTest > tent and clue counts follow the level for any seed level and side`,
  `TentsGeneratorPropTest > same seed yields same puzzle for any seed level and side`,
  `TentsGameTest > game is a logic game with an exposed side option`,
  `TentsGameTest > generate rejects a level outside the game`.
- **AC-2** — Verificador: aceita o gabarito e outro emparelhamento
  válido; rejeita barraca sobre árvore, barracas que se tocam na diagonal
  ou ortogonalmente, contagem de linha ou coluna errada, número distinto
  de barracas e árvores, e caso em que cada barraca toca uma árvore mas
  não existe emparelhamento 1-para-1 (duas barracas dividindo a mesma
  árvore única).
  *Testes:*
  `TentsCheckerTest > checker accepts any valid tent placement`,
  `TentsCheckerTest > checker rejects diagonal touch count mismatch and broken matching`.
- **AC-3** — Jogadas: tocar casa vazia cicla `Empty → Tent → Grass →
  Empty`; tocar árvore não muda nada; configuração válida vence;
  desistir perde; ação após o fim é erro.
  *Testes:*
  `TentsGameTest > tapping empty cell cycles tent and grass`,
  `TentsGameTest > tapping a tree does nothing`,
  `TentsGameTest > valid placement wins`,
  `TentsGameTest > giving up loses`,
  `TentsGameTest > action after the end is rejected`.
- **AC-4** — Métricas: `Lado`, `Jogadas`, `Barracas`.
  *Testes:* `TentsGameTest > record carries side moves and tents`.
- **AC-5** — Tela: `GridBoard` com árvores, barracas, marca de grama,
  totais nas bordas esquerda/topo (com destaque em barracas que se
  tocam e pistas satisfeitas/violadas) e botão "Desistir". O resultado
  mostra o gabarito.
  *Testes:*
  `TentsScreenTest > tapping an empty cell places a tent`,
  `TentsScreenTest > row and column targets are displayed`,
  `TentsScreenTest > touching tents and overflowed targets are highlighted`,
  `TentsScreenTest > give up button reports giving up`,
  `TentsScreenTest > reveal shows the solution`.
- **AC-6** — Ícone `ic_game_tents.xml`
  ([[ADR-T21-1 Every game has its own icon]]): verde-musgo `#33691E`,
  pinheiro estilizado ao lado de uma barraca triangular. Cor e desenho
  podem mudar no spec, desde que não repitam os de outro jogo e o branco
  tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-7** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists tents under logic`.

## Contrato (assinaturas)

`dev.game.core.games.tents`:

- `enum class CellMark { EMPTY, TENT, GRASS }`
- `enum class ClueStatus { OPEN, SATISFIED, VIOLATED }`
- `sealed interface TentsAction`: `Tap(cell: Cell)` e `GiveUp`.
- `data class TentsState(val trees: Grid<Boolean>, val marks: Grid<CellMark>, val rowTargets: List<Int?>, val colTargets: List<Int?>, val moves: Int = 0, val gaveUp: Boolean = false)` com `val side: Int`, `val treeCount: Int` e `val tentCount: Int`.
- `data class TentsParams(override val level: Int, override val seed: Long, val trees: Grid<Boolean>, val rowTargets: List<Int?>, val colTargets: List<Int?>, val solution: Set<Cell>) : GameParams<TentsState>`.
- `object TentsRules`:
  - `tentsIn(marks: Grid<CellMark>): Set<Cell>`
  - `treesIn(trees: Grid<Boolean>): Set<Cell>`
  - `touchingTents(marks: Grid<CellMark>): Set<Cell>`: barracas com ao menos uma outra barraca na 8-vizinhança.
  - `rowTentCounts(marks: Grid<CellMark>): List<Int>` e `colTentCounts(marks: Grid<CellMark>): List<Int>`.
  - `clueStatus(actual: Int, target: Int?): ClueStatus?`: `null` se `target == null`; `VIOLATED` se `actual > target`; `SATISFIED` se `actual == target`; `OPEN` se `actual < target`.
  - `hasPerfectMatching(tents: Set<Cell>, trees: Set<Cell>): Boolean`: emparelhamento bipartido máximo por caminhos aumentantes de Kuhn.
  - `solves(trees: Grid<Boolean>, tents: Set<Cell>, rowTargets: List<Int?>, colTargets: List<Int?>): Boolean` e sobrecarga com `marks: Grid<CellMark>`.
- `class TentsGame : Game<TentsParams, TentsState, TentsAction>` com `TentsGame.SIDE = "side"`, `TentsGame.targetTents(level, side)` (`side * side * tentPercent / 100` com percentuais `[14, 20, 17, 18, 18]`) e `TentsGame.clueCount(level, side)` (`2 * side * cluePercent / 100` com percentuais `[100, 100, 100, 85, 80]`).

`dev.game.app.ui.games.tents`: `tentsPlayable` e `TentsScreen(state, onAction)`.

Descrições semânticas: casa com árvore `"Árvore"`, casa vazia `"Vazia"`,
barraca `"Barraca"` (ou `"Barraca em conflito"` quando toca outra), grama
`"Grama"`. Pistas no topo (`"Pista coluna C: T"`) e à esquerda (`"Pista linha L: T"`)
com `stateDescription` `"Aberta"`, `"Satisfeita"` ou `"Violada"`.
Contador `"Jogadas: N"`, botão `"Desistir"` e revelação `"Gabarito:\n..."`
com `B` para barraca, `A` para árvore e `·` para vazia.

UNATTENDED CHOICE (conforme `.batch/plan.md`):

- Bordas escolhidas: coluna no topo e linha à esquerda (`esquerda/topo`,
  como `NonogramScreen`), preservando `GridBoard` indexado de 1 em
  `"Linha L, coluna C"`.
- Tocar casa sem árvore cicla `EMPTY → TENT → GRASS → EMPTY` e soma 1 em
  `moves`; tocar árvore não altera o estado nem incrementa `moves`.
- Densidades por nível: `14%, 20%, 17%, 18%, 18%` (arredondamento inteiro
  para baixo), garantindo nível 2 mais denso que nível 1 (`7 > 5` no 6 × 6).
- Métrica `Barracas` conta o número atual de casas marcadas como `TENT`.

## Out of scope

- Preenchimento automático de grama em volta de barracas colocadas.
- Garantia de solução única.

## Files owned

- `core/src/main/kotlin/**/games/tents/**` e testes
- `app/src/main/kotlin/**/ui/games/tents/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_tents.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir
- `docs/Home.md`: status da task (passo 7)

## Subtasks (one commit each)

- [x] spec — `docs(T44): specify tents and trees acceptance criteria`
- [x] tests — `test(T44): add failing tests for tents and trees`
- [x] models — `feat(T44): add tents and trees types`
- [x] behaviour — `feat(T44): implement tents and trees`
- [x] quality — `chore(T44): pass check`
- [x] docs — `docs(T44): record tents and trees log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N21).
- 2026-12-14 — Início da T44 na branch `task/T44-tents`: spec e contrato de assinaturas detalhados.
- 2026-12-14 — Implementados `TentsRules` (detecção de conflitos em 8-vizinhança, contagens por linha/coluna, `clueStatus`, emparelhamento bipartido perfeito por caminhos aumentantes de Kuhn em `hasPerfectMatching` e `solves`), `TentsGame` (gerador determinístico de barracas sem contato com árvore ortogonal por barraca, densidades por nível e fração de pistas reveladas nas bordas, ciclo `EMPTY → TENT → GRASS → EMPTY`, `GiveUp`, métricas `Lado`, `Jogadas`, `Barracas`), `TentsScreen` (grade com pistas nas bordas esquerda/topo, desenho de árvores, barracas, conflitos e grama em `Canvas`, `tentsSolution`), `ic_game_tents.xml` e registro em `GameRegistry`/`MainActivity`.
- 2026-12-14 — Qualidade (`a498670`): refatoração de `clueStyle` e `cellDescription` em `TentsScreen`, movimentação de `orthogonalNeighbors` e `augment` para funções privadas de arquivo em `TentsRules` (`TooManyFunctions` do detekt), adição de `TentsDrawingTest` (cobertura de desenho nativo e pistas ocultas em `:app`, 98,25%) e cobertura complementar de `rowTentCounts`/`colTentCounts`/`treeCount`/validação de dimensões em `:core` (100%); `./gradlew check koverVerify` verde.
- 2026-12-14 — PENDENTE (testes instrumentados no aparelho): `./gradlew connectedDebugAndroidTest` (não roda no sandbox sem aparelho conectado).
- 2026-12-14 — Manual checks: alinhamento das pistas nas bordas esquerda/topo no 10 × 10, legibilidade dos desenhos de árvore/barraca/grama e aparência do ícone `ic_game_tents` na Home.
- 2026-12-14 — O dono pediu a integração das tasks do batch: status `done`,
  integrada na `main`. As checagens manuais acima continuam abertas para
  o dono conferir no celular.
