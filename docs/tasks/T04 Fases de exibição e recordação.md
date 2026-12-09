---
id: T04
title: Fases de exibição e recordação
status: ready
wave: 2
branch: task/T04-flash-phases
depends_on: ["[[T02 Catálogo de jogos e partida comum]]"]
adrs: []
feature:
tutorial:
tags: [task]
---

# T04 Fases de exibição e recordação

## Goal

Uma máquina de fases comum aos jogos de memória: **memorizar** (mostra o
estado por um tempo ou até um toque), **transformar** (opcional) e
**recordar** (esconde e libera a entrada). Movida pelo `Clock` injetado, sem
`delay` solto na UI.

## Spec

- **AC-1** — `FlashPhases` vai de `Memorize` a `Recall` quando o tempo de
  exibição passa no `Clock` ou no primeiro toque, conforme a configuração.
  *Testes:* `FlashPhasesTest > memorize ends after exposure time`,
  `FlashPhasesTest > memorize ends on first input when configured`.
- **AC-2** — Exibição em sequência: itens mostrados um a um, com tempo
  aceso e intervalo; a fase informa qual item está visível em cada
  instante.
  *Testes:* `FlashPhasesTest > sequence shows one item at a time`.
- **AC-3** — Entrada durante `Memorize` é ignorada, exceto o toque que a
  encerra quando configurado.
  *Testes:* `FlashPhasesTest > input during memorize is ignored`.
- **AC-4** — No `app`, um `FlashHost` composable lê a fase e o relógio; os
  testes de tela avançam o tempo com `mainClock`.
  *Testes:* `FlashHostTest > host hides content when recall starts`.

## Out of scope

- Animações das transformações (cada jogo que precisar).

## Files owned

- `core/src/main/kotlin/**/flash/**` e testes
- `app/src/main/kotlin/**/ui/flash/**` e testes

## Subtasks (one commit each)

- [ ] spec — `docs(T04): specify flash phases`
- [ ] tests — `test(T04): add failing tests for flash phases`
- [ ] models — `feat(T04): add flash phase types`
- [ ] behaviour — `feat(T04): implement flash phases and host`
- [ ] quality — `chore(T04): pass lint and coverage ratchet`
- [ ] docs — `docs(T04): record flash phases log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T02 `done`: dependências cumpridas, status `ready`.
