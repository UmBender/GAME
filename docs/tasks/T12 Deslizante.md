---
id: T12
title: Deslizante
status: ready
wave: 3
branch: task/T12-sliding-puzzle
depends_on: ["[[T03 Progressão de nível e histórico]]", "[[T05 Grade e tabuleiro comum]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T12 Deslizante

## Goal

Peças numeradas numa grade com uma casa vazia; tocar uma peça na mesma
linha ou coluna da vazia desliza a fileira até ela. Objetivo: ordenar
1..n²−1. Catálogo lógico-matemático, categoria F (L5 em
[[Primeira leva de jogos]]).

## Spec

- **AC-1** — Gerador por embaralhamento: parte do estado ordenado e aplica
  `K` movimentos válidos aleatórios, sem desfazer o anterior; lado 3 a 5 e
  `K` crescem com o nível; o estado inicial não é o ordenado.
  *Testes:* `SlidingGeneratorPropTest` (a paridade invariante de
  solubilidade vale; nunca começa resolvido; mesma seed → mesmo tabuleiro).
- **AC-2** — Regras: tocar peça na linha/coluna da vazia desloca todas
  entre elas (conta como 1 movimento); tocar outra peça não faz nada.
  *Testes:* `SlidingRulesTest` (vizinha, a 2 casas, diagonal ignorada),
  `SlidingRulesPropTest` (um movimento e o inverso voltam ao estado; a
  paridade se mantém).
- **AC-3** — Vitória quando ordenado; "Desistir" é `Lost`.
  *Testes:* `SlidingGameTest`.
- **AC-4** — Métricas: `side`, `moves`, `scramble` (= `K`).
  *Testes:* `SlidingGameTest > record carries moves`.
- **AC-5** — Tela: `GridBoard` com números, casa vazia e contador de
  movimentos.
  *Testes:* `SlidingScreenTest > tap in row slides tiles`,
  `SlidingScreenTest > sorted board wins`.

## Out of scope

- Modo toroidal (Loopover) e arrastar.

## Files owned

- `core/src/main/kotlin/**/games/sliding/**` e testes
- `app/src/main/kotlin/**/ui/games/sliding/**` e testes
- registro do jogo em `GameRegistry` e no mapa de telas

## Subtasks (one commit each)

- [ ] spec — `docs(T12): specify sliding puzzle acceptance criteria`
- [ ] tests — `test(T12): add failing tests for sliding puzzle`
- [ ] models — `feat(T12): add sliding puzzle types`
- [ ] behaviour — `feat(T12): implement sliding puzzle`
- [ ] quality — `chore(T12): pass lint and coverage ratchet`
- [ ] docs — `docs(T12): record sliding puzzle log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03 e T05 `done`: dependências cumpridas, status `ready`.
