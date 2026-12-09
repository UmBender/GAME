---
id: ADR-T05-1
title: Grid coordinates and board sizing
status: proposed
kind: decision
date: 2026-12-09
task: T05
builds_on: ["[[ADR-0002 Pure core module and Android app module]]", "[[ADR-T02-1 Game contract and match flow]]"]
amends: []
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T05-1 Grid coordinates and board sizing

## Context

Os jogos de grade da primeira leva (T07, T08, T09, T11, T12 e T13) jogam
numa grade retangular. A T05 cria a grade imutável do `:core` e o
tabuleiro do `:app`. Cada jogo vai guardar coordenadas no estado,
compará-las nos testes e achar células na tela; por isso a forma da
coordenada, a ordem das células, o erro para coordenada inválida, o texto
de acessibilidade e a regra de tamanho do tabuleiro precisam ser uma só.

## Decision

**No `:core` (pacote `dev.game.core.grid`):**

- `Cell(row, col)`, com índices a partir de **0**. `(0, 0)` é o canto de
  cima à esquerda.
- `Grid<T>` é imutável, com `rows >= 1` e `cols >= 1`, criado por
  `Grid.of(rows, cols) { cell -> valor }` ou `Grid.fromRows(listas)`
  (retangular e não vazio). Igualdade por forma e conteúdo.
- Toda lista de células (`cells`, `neighbors4`, `neighbors8`) sai em
  **ordem de linha**: linha crescente, depois coluna crescente. A ordem é
  parte do contrato, para os testes compararem listas.
- `neighbors4` são as vizinhas ortogonais e `neighbors8` as de Moore
  (incluem as diagonais), sempre dentro da grade e sem a própria célula.
- Coordenada fora da grade em `get`, `set`, `swap` e vizinhanças lança
  `IllegalArgumentException` com a célula e o tamanho da grade na
  mensagem. `contains` pergunta sem lançar.

**No `:app` (pacote `dev.game.app.ui.grid`):**

- `GridBoard(grid, onTap, modifier, enabled, cell)` desenha `rows × cols`
  células quadradas. O lado da célula é o menor entre
  `largura disponível ÷ cols` e `altura disponível ÷ rows`: o tabuleiro
  ocupa a largura toda quando há altura e encolhe quando a altura é que
  limita. Com altura sem limite, vale só a largura.
- O toque numa célula chama `onTap(Cell)`; com `enabled = false` o
  tabuleiro não responde (um jogo trava o tabuleiro durante a
  memorização da T04).
- Cada célula tem a descrição de acessibilidade "Linha L, coluna C", em
  português e contada a partir de **1** (`strings.xml`). Os testes de tela
  acham as células por esse texto.

## Alternatives considered

- **Coordenada como `Pair<Int, Int>`** — sem nomes, `first` e `second`
  confundem linha e coluna.
- **Grade guardada como `Array`** — mais rápida, mas mutável e com
  igualdade por referência; as grades da leva têm no máximo 40 células.
- **Descrição contada a partir de 0** — combina com o `Cell`, mas o leitor
  de tela fala para pessoas, que contam de 1.
- **Tabuleiro sempre na largura toda** — numa tela deitada a grade
  passaria da altura e cortaria as linhas de baixo.

## Consequences

- Os jogos testam regras com `Cell` e listas em ordem de linha, sem
  ordenar antes de comparar.
- Os testes de tela usam "Linha L, coluna C" com `L = row + 1` e
  `C = col + 1`.
- O conteúdo de cada célula é do jogo; o `GridBoard` só dá o quadrado, o
  toque e a descrição.

## Rollback plan

Um ADR novo que mude a ordem, a base dos índices ou o texto; como todos os
jogos de grade dependem deles, a mudança vem com a migração dos testes
desses jogos.
