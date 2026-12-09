---
id: T07
title: Teste do chimpanzé
status: ready
wave: 3
branch: task/T07-chimp-test
depends_on: ["[[T03 Progressão de nível e histórico]]", "[[T04 Fases de exibição e recordação]]", "[[T05 Grade e tabuleiro comum]]"]
adrs: []
feature:
tutorial:
tags: [task, game, memory]
---

# T07 Teste do chimpanzé

## Goal

Números de 1 a N aparecem espalhados numa grade 5 × 8. Ao tocar o 1, os
outros são cobertos e devem ser tocados em ordem crescente. Catálogo de
memória, categoria 5 (M4 em [[Primeira leva de jogos]]).

## Spec

- **AC-1** — Gerador: nível `n` dá `N = n + 3` números (4 a 15) em células
  distintas da grade 5 × 8.
  *Testes:* `ChimpGeneratorPropTest` (N posições distintas dentro da grade,
  números 1..N cada um uma vez, mesma seed → mesmo tabuleiro).
- **AC-2** — Regras: o primeiro toque válido é o 1 e esconde os demais
  (fim da fase de memorizar por toque, T04); tocar o próximo número
  revela-o e avança; tocar outra célula ocupada ou vazia é `Lost`; tocar o
  N é `Won`.
  *Testes:* `ChimpGameTest` (ordem certa vence, fora de ordem perde, célula
  vazia perde, toque antes do 1 em outro número é ignorado).
- **AC-3** — Métricas: `count` (N), `reached` (último número certo),
  `memorizeMs` (tempo até tocar o 1).
  *Testes:* `ChimpGameTest > record carries count and memorize time`.
- **AC-4** — Tela: `GridBoard` com os números; células cobertas viram
  quadrados lisos após o 1.
  *Testes:* `ChimpScreenTest > numbers hide after tapping one`,
  `ChimpScreenTest > wrong tap ends match`.

## Out of scope

- Limite de tempo para memorizar (fica para um nível avançado futuro).

## Files owned

- `core/src/main/kotlin/**/games/chimp/**` e testes
- `app/src/main/kotlin/**/ui/games/chimp/**` e testes
- registro do jogo em `GameRegistry` e no mapa de telas

## Subtasks (one commit each)

- [ ] spec — `docs(T07): specify chimp test acceptance criteria`
- [ ] tests — `test(T07): add failing tests for chimp test`
- [ ] models — `feat(T07): add chimp test types`
- [ ] behaviour — `feat(T07): implement chimp test`
- [ ] quality — `chore(T07): pass lint and coverage ratchet`
- [ ] docs — `docs(T07): record chimp test log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03, T04 e T05 `done`: dependências cumpridas, status `ready`.
