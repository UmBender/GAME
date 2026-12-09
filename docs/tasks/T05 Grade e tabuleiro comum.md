---
id: T05
title: Grade e tabuleiro comum
status: ready
wave: 2
branch: task/T05-grid-board
depends_on: ["[[T02 Catálogo de jogos e partida comum]]"]
adrs: []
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

- **AC-1** — `Grid` com `get/set` imutáveis, `neighbors4`, `neighbors8`,
  `swap`; coordenada fora da grade falha com erro claro.
  *Testes:* `GridTest`, `GridPropTest` (`swap` duas vezes é identidade;
  vizinhos sempre dentro da grade; `neighbors4 ⊂ neighbors8`).
- **AC-2** — `GridBoard` desenha `rows × cols` células com o conteúdo dado
  por função, ocupa a largura disponível e devolve `(row, col)` no toque.
  *Testes:* `GridBoardTest > tap reports cell coordinates`,
  `GridBoardTest > board fits screen width`.
- **AC-3** — Células têm descrição de acessibilidade com linha e coluna
  (também usada pelos testes de tela para achar a célula).
  *Testes:* `GridBoardTest > cells expose row and column`.

## Out of scope

- Grade hexagonal e arrastar (nenhum jogo da leva precisa).

## Files owned

- `core/src/main/kotlin/**/grid/**` e testes
- `app/src/main/kotlin/**/ui/grid/**` e testes

## Subtasks (one commit each)

- [ ] spec — `docs(T05): specify grid and board`
- [ ] tests — `test(T05): add failing tests for grid and board`
- [ ] models — `feat(T05): add grid types`
- [ ] behaviour — `feat(T05): implement grid and board`
- [ ] quality — `chore(T05): pass lint and coverage ratchet`
- [ ] docs — `docs(T05): record grid log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T02 `done`: dependências cumpridas, status `ready`.
