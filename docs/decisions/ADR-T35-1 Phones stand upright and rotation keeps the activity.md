---
id: ADR-T35-1
title: Phones stand upright and rotation keeps the activity
status: proposed
kind: decision
date: 2026-12-10
task: T35
builds_on: ["[[ADR-T02-1 Game contract and match flow]]", "[[ADR-T07-1 Chimp test starts on the one and stands upright]]"]
amends: []
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T35-1 Phones stand upright and rotation keeps the activity

## Context

Girar o celular recriava a `MainActivity`, e com ela todo o estado em
`remember`: a navegação voltava para a tela inicial e a partida se perdia
(T35). Os jogos foram desenhados em pé, num celular de ~360 dp de largura
(ADR-T07-1); em paisagem, num celular, os tabuleiros ficariam pequenos.
Num tablet há espaço nas duas orientações. O dono decidiu (2026-12-10):
celular fica em retrato, tablet gira, e girar nunca volta ao menu.

## Decision

- **Celular em pé.** No `onCreate` (e no `onConfigurationChanged`, para
  dobráveis), a `MainActivity` pede `SCREEN_ORIENTATION_PORTRAIT` quando o
  lado curto da tela (`smallestScreenWidthDp`) é menor que 600 dp, e
  `SCREEN_ORIENTATION_UNSPECIFIED` a partir de 600 dp. A regra é a função
  pura `orientationFor(smallestWidthDp)`.
- **Rotação não recria a activity.** O manifesto declara
  `configChanges="orientation|screenSize|screenLayout|smallestScreenSize"`.
  O Compose recompõe com a nova configuração; o estado em `remember`
  (tela atual e partida) continua.

## Alternatives considered

- **`rememberSaveable` em toda a navegação e no estado dos jogos** —
  sobreviveria também à morte do processo, mas cada estado de jogo
  precisaria ser serializável, e o relógio da partida teria de ser
  reconstruído. Grande demais para o bug; fica para quando for preciso.
- **Travar retrato também em tablet** — contraria o pedido do dono.
- **`screenOrientation` no manifesto** — não distingue celular de tablet.

## Consequences

- Mudanças de idioma, fonte ou tema ainda recriam a activity e voltam ao
  menu (fora do escopo; o tema é fixo).
- O layout de tablet em paisagem é só o de retrato esticado.
- A partir do targetSdk 36, o Android ignora o pedido de orientação em
  telas grandes; como em tablet já não travamos, nada muda.

## Rollback plan

Remover `configChanges` do manifesto e a chamada a `orientationFor` da
`MainActivity`; o bug volta, e o teste de regressão da T35 falha.
