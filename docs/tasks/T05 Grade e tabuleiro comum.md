---
id: T05
title: Grade e tabuleiro comum
status: in-progress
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
- [ ] tests — `test(T05): add failing tests for grid and board`
- [ ] models — `feat(T05): add grid types`
- [ ] behaviour — `feat(T05): implement grid and board`
- [ ] quality — `chore(T05): pass lint and coverage ratchet`
- [ ] docs — `docs(T05): record grid log`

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
