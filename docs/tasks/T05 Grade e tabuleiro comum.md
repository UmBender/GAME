---
id: T05
title: Grade e tabuleiro comum
status: done
wave: 2
branch: task/T05-grid-board
depends_on: ["[[T02 Catálogo de jogos e partida comum]]"]
adrs: ["[[ADR-T05-1 Grid coordinates and board sizing]]"]
feature:
tutorial:
tags: [task]
---

# T05 Grade e tabuleiro comum

## Goal

`Grid<T>` imutável no `:core` (vizinhança ortogonal e de Moore, mapa,
troca de células) e um `GridBoard` composable que desenha células
quadradas, responde a toque por coordenada e escala para caber na tela.
Base de 7 dos 10 jogos da primeira leva.

## Spec

Coordenadas, ordem das células, erros, descrição de acessibilidade e
tamanho do tabuleiro: [[ADR-T05-1 Grid coordinates and board sizing]].
Pacotes `dev.game.core.grid` e `dev.game.app.ui.grid`. `Cell(row, col)`
conta a partir de 0; listas de células saem em ordem de linha.

- **AC-1** — `Grid` com `get/set` imutáveis, `neighbors4`, `neighbors8`,
  `swap` e `map`; coordenada fora da grade falha com erro claro.
  *Testes:*
  `GridTest > grid built from a function holds each cell's value`,
  `GridTest > grid from rows keeps row major order`,
  `GridTest > grid rejects empty or ragged shapes`,
  `GridTest > set returns a new grid and leaves the original unchanged`,
  `GridTest > swap exchanges two cells`,
  `GridTest > map transforms every cell keeping the shape`,
  `GridTest > neighbors4 of corner edge and center`,
  `GridTest > neighbors8 of corner edge and center`,
  `GridTest > neighbors of a single cell grid are empty`,
  `GridTest > contains tells whether a cell is inside`,
  `GridTest > cell outside the grid fails with a clear error`,
  `GridTest > grids with the same shape and cells are equal`,
  `GridTest > grid text shows its rows`,
  `GridPropTest > swap twice is identity`,
  `GridPropTest > neighbors stay inside the grid`,
  `GridPropTest > neighbors4 is a subset of neighbors8`,
  `GridPropTest > neighborhood is symmetric`,
  `GridPropTest > set changes only the given cell`.
- **AC-2** — `GridBoard` desenha `rows × cols` células quadradas com o
  conteúdo dado por função, ocupa a largura disponível (ou encolhe para
  caber na altura) e devolve `Cell(row, col)` no toque; desligado, ignora
  toques.
  *Testes:* `GridBoardTest > tap reports cell coordinates`,
  `GridBoardTest > board fits screen width`,
  `GridBoardTest > board shrinks to fit a short screen`,
  `GridBoardTest > disabled board ignores taps`.
- **AC-3** — Células têm descrição de acessibilidade com linha e coluna,
  "Linha L, coluna C" contadas a partir de 1 (também usada pelos testes de
  tela para achar a célula).
  *Testes:* `GridBoardTest > cells expose row and column`.

## Out of scope

- Grade hexagonal e arrastar (nenhum jogo da leva precisa).

## Files owned

- `core/src/main/kotlin/**/grid/**` e testes
- `app/src/main/kotlin/**/ui/grid/**` e testes
- `app/src/main/res/values/strings.xml` — texto "Linha L, coluna C" da
  descrição das células (ADR-T05-1).
- `app/build.gradle.kts` — subir o limiar de cobertura do `:app` (ver
  *Log*).
- `docs/decisions/ADR-T05-1 Grid coordinates and board sizing.md`

## Subtasks (one commit each)

- [x] spec — `docs(T05): specify grid and board`
- [x] tests — `test(T05): add failing tests for grid and board`
- [x] models — `feat(T05): add grid types`
- [x] behaviour — `feat(T05): implement grid and board`
- [x] quality — `chore(T05): pass lint and coverage ratchet`
- [x] docs — `docs(T05): record grid log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T02 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — Spec detalhado e
  [[ADR-T05-1 Grid coordinates and board sizing]]. A meta já citava o
  `map`; testes além dos nomeados na nota original: construção, igualdade,
  `contains`, simetria da vizinhança, o tabuleiro que encolhe numa tela
  baixa e o tabuleiro desligado (as T07 e T08 travam a grade durante a
  memorização). *Files owned* ganhou o `strings.xml`: os textos do app
  ficam em recursos, como os das T02 e T03.
- 2026-12-09 — **Teste corrigido em commit `test` próprio** (nenhum
  afrouxado): o `FocusedTest` acusou o `GridBoardTest`, que passava ao
  helper o flag com o mesmo texto que marca um teste desligado. O flag do
  helper virou `locked` e o tabuleiro recebe a negação dele; o teste e a
  asserção são os mesmos. Isso deu um commit `test` a mais, entre os
  testes e os modelos.
- 2026-12-09 — **Implementação:** a grade guarda os valores numa lista em
  ordem de linha. Para ficar abaixo do limite de funções por classe do
  detekt, `neighbors4` e `neighbors8` são extensões de `Grid` em
  `Neighbors.kt` (mesmo pacote; quem usa de outro pacote importa
  `dev.game.core.grid.neighbors4`). A chamada é a mesma,
  `grid.neighbors4(cell)`. Cada célula do `GridBoard` é um nó só de
  acessibilidade (`mergeDescendants`): o leitor de tela lê a descrição e o
  conteúdo juntos, e os testes acham o texto do conteúdo no nó da célula.
- 2026-12-09 — **Cobertura:** o `:app` subiu de 90,94% para 91,75%, e o
  limiar foi de 90% para 91% em `app/build.gradle.kts`, que entrou em
  *Files owned* para isso.
- 2026-12-09 — Nenhum teste instrumentado novo: nenhuma tela do app usa o
  `GridBoard` ainda.
- 2026-12-09 — **Gates:**
  - `./gradlew check`: verde no último commit. 144 testes: core 105
    (incluindo 16 de propriedade), app 39 (Robolectric).
  - `./gradlew koverVerify`: verde. `:core` 100%; `:app` 91,75% (limiar
    91%).
  - `./gradlew :core:test -Pfuzz`: verde, 100 000 iterações, seed
    `228932428770467082`.
- 2026-12-09 — Revisada pelo dono e integrada na `main` (`--no-ff`). Status `done`.
