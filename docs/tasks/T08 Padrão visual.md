---
id: T08
title: Padrão visual
status: ready
wave: 3
branch: task/T08-visual-pattern
depends_on: ["[[T03 Progressão de nível e histórico]]", "[[T04 Fases de exibição e recordação]]", "[[T05 Grade e tabuleiro comum]]"]
adrs: []
feature:
tutorial:
tags: [task, game, memory]
---

# T08 Padrão visual

## Goal

Uma grade com algumas células pintadas aparece por pouco tempo e some; o
jogador pinta as mesmas células e confirma. Catálogo de memória,
categoria 2 (M5 em [[Primeira leva de jogos]]).

## Spec

- **AC-1** — Gerador: o nível define o lado da grade (3 a 8) e quantas
  células pintar (de 3 até metade da grade); níveis pares usam padrão com
  eixo de simetria, ímpares aleatório. Exposição de 1500 ms caindo até
  800 ms.
  *Testes:* `VisualPatternGeneratorPropTest` (quantidade exata de células,
  padrão simétrico de fato quando pedido, mesma seed → mesmo padrão).
- **AC-2** — Verificador: confirmar com o conjunto exato vence; qualquer
  diferença perde. Cada célula a mais ou a menos conta um erro na métrica
  (a escada da T03 só desce após duas derrotas seguidas).
  *Testes:* `VisualPatternCheckerTest` (exato, uma a mais, uma a menos,
  trocada, todas erradas).
- **AC-3** — Métricas: `side`, `cells`, `errors`.
  *Testes:* `VisualPatternGameTest > record carries size and errors`.
- **AC-4** — Tela: `GridBoard` alterna pintado/vazio no toque durante a
  recordação; botão "Pronto" confirma; a resposta certa aparece por cima
  da do jogador no resultado.
  *Testes:* `VisualPatternScreenTest > toggled cells are confirmed`,
  `VisualPatternScreenTest > board locked while pattern shows`.

- **AC-5** — Ícone `ic_game_pattern.xml`
  ([[ADR-T21-1 Every game has its own icon]]): rosa `#AD1457`, grade 4 × 4
  com algumas células pintadas e um olho. Cor e desenho podem mudar no
  spec, desde que não repitam os de outro jogo e o branco tenha contraste
  de 4,5 : 1.
  *Testes:* `GameIconsTest` (o jogo entra em `installedGames`).

## Out of scope

- Grades não quadradas.

## Files owned

- `core/src/main/kotlin/**/games/pattern/**` e testes
- `app/src/main/kotlin/**/ui/games/pattern/**` e testes
- `app/src/main/res/drawable/ic_game_pattern.xml`
- registro do jogo em `GameRegistry` e no mapa de telas

## Subtasks (one commit each)

- [ ] spec — `docs(T08): specify visual pattern acceptance criteria`
- [ ] tests — `test(T08): add failing tests for visual pattern`
- [ ] models — `feat(T08): add visual pattern types`
- [ ] behaviour — `feat(T08): implement visual pattern`
- [ ] quality — `chore(T08): pass lint and coverage ratchet`
- [ ] docs — `docs(T08): record visual pattern log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03, T04 e T05 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — T21: o ícone do jogo entrou no spec como AC-5 (regra do
  [[ADR-T21-1 Every game has its own icon]]).
