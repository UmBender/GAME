---
id: T04
title: Fases de exibição e recordação
status: in-progress
wave: 2
branch: task/T04-flash-phases
depends_on: ["[[T02 Catálogo de jogos e partida comum]]"]
adrs: ["[[ADR-T04-1 Flash phases driven by the injected clock]]"]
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

Máquina de fases, host e relógio nos testes:
[[ADR-T04-1 Flash phases driven by the injected clock]]. Pacotes
`dev.game.core.flash` e `dev.game.app.ui.flash`. `Exposure.Whole` mostra o
estado inteiro (o item 0); `Exposure.Sequence` mostra `count` itens, um de
cada vez. A recordação começa quando o último item apaga.

- **AC-1** — `FlashPhases` vai de `Memorize` a `Recall` quando o tempo de
  exibição passa no `Clock` ou no primeiro toque, conforme a configuração.
  A fase `Transform` é opcional e, ligada, fica entre as duas pelo tempo
  configurado. Configurações impossíveis são rejeitadas.
  *Testes:* `FlashPhasesTest > memorize ends after exposure time`,
  `FlashPhasesTest > memorize ends on first input when configured`,
  `FlashPhasesTest > timed memorize also ends on first input when configured`,
  `FlashPhasesTest > transform runs between memorize and recall when configured`,
  `FlashPhasesTest > flash config rejects impossible timings`.
- **AC-2** — Exibição em sequência: itens mostrados um a um, com tempo
  aceso e intervalo; a fase informa qual item está visível em cada
  instante, e quanto falta para a próxima mudança.
  *Testes:* `FlashPhasesTest > sequence shows one item at a time`,
  `FlashPhasesTest > next change counts down to the following item or phase`,
  `FlashPhasesTest > untimed memorize and recall wait for no clock change`,
  `FlashPhasesPropTest > phases only move forward and light each item once`.
- **AC-3** — Entrada durante `Memorize` é ignorada, exceto o toque que a
  encerra quando configurado. Entrada durante `Transform` também é
  ignorada; durante `Recall`, é aceita.
  *Testes:* `FlashPhasesTest > input during memorize is ignored`,
  `FlashPhasesTest > input during transform is ignored`,
  `FlashPhasesTest > input during recall is accepted`.
- **AC-4** — No `app`, um `FlashHost` composable lê a fase e o relógio; os
  testes de tela avançam o tempo com `mainClock` (o `Clock` injetado lê
  `mainClock.currentTime`).
  *Testes:* `FlashHostTest > host hides content when recall starts`,
  `FlashHostTest > host shows sequence items as the clock advances`,
  `FlashHostTest > host input ends memorize when configured`,
  `FlashHostTest > host ignores input while memorizing`.

## Out of scope

- Animações das transformações (cada jogo que precisar).

## Files owned

- `core/src/main/kotlin/**/flash/**` e testes
- `app/src/main/kotlin/**/ui/flash/**` e testes
- `docs/decisions/ADR-T04-1 Flash phases driven by the injected clock.md`

## Subtasks (one commit each)

- [x] spec — `docs(T04): specify flash phases`
- [ ] tests — `test(T04): add failing tests for flash phases`
- [ ] models — `feat(T04): add flash phase types`
- [ ] behaviour — `feat(T04): implement flash phases and host`
- [ ] quality — `chore(T04): pass lint and coverage ratchet`
- [ ] docs — `docs(T04): record flash phases log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T02 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — Spec detalhado e
  [[ADR-T04-1 Flash phases driven by the injected clock]]. Testes além dos
  nomeados na nota original: a fase `Transform` (a meta a cita como
  opcional), a validação da configuração, `millisToNextChange` (o host só
  pede quadros quando o relógio muda a fase) e a entrada fora da
  memorização.
