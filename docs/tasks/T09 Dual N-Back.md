---
id: T09
title: Dual N-Back
status: ready
wave: 3
branch: task/T09-dual-n-back
depends_on: ["[[T03 Progressão de nível e histórico]]", "[[T04 Fases de exibição e recordação]]", "[[T05 Grade e tabuleiro comum]]"]
adrs: []
feature:
tutorial:
tags: [task, game, memory]
---

# T09 Dual N-Back

## Goal

A cada passo, uma casa da grade 3 × 3 acende e um dígito aparece. O
jogador toca "Posição" e/ou "Dígito" quando o estímulo atual é igual ao de
N passos atrás. Sem áudio: o segundo canal é visual. Catálogo de memória,
categoria 1 (M2 em [[Primeira leva de jogos]]).

## Spec

- **AC-1** — Gerador: `20 + N` passos; cerca de 30 % de coincidências em
  cada canal (entre 25 % e 35 % dos passos elegíveis), independentes entre
  os canais. Nível 1 é N = 1, sobe até N = 9.
  *Testes:* `NBackGeneratorPropTest` (taxa de coincidência na faixa, os
  N primeiros passos nunca são alvo, mesma seed → mesma sequência).
- **AC-2** — Pontuação por canal: acertos, falsos alarmes e omissões;
  precisão = acertos ÷ (acertos + falsos alarmes + omissões).
  *Testes:* `NBackScoringTest` (tabela: tudo certo, só omissões, só falsos
  alarmes, toque duplo no mesmo passo conta uma vez).
- **AC-3** — Escada própria: precisão média ≥ 80 % sobe N; < 50 % desce;
  entre os dois mantém (substitui a escada padrão da T03).
  *Testes:* `NBackLadderTest`.
- **AC-4** — Ritmo pelo `Clock`: 500 ms aceso, 2500 ms por passo; toque
  vale para o passo em curso.
  *Testes:* `NBackGameTest > tap counts for current step`,
  `NBackScreenTest > steps advance with the clock`.
- **AC-5** — Métricas: `n`, `posAccuracy`, `digitAccuracy`.
  *Testes:* `NBackGameTest > record carries accuracy per channel`.

- **AC-6** — Ícone `ic_game_nback.xml`
  ([[ADR-T21-1 Every game has its own icon]]): ciano-escuro `#006064`,
  grade 3 × 3 com uma casa acesa, um dígito e uma seta voltando N passos.
  Cor e desenho podem mudar no spec, desde que não repitam os de outro
  jogo e o branco tenha contraste de 4,5 : 1.
  *Testes:* `GameIconsTest` (o jogo entra em `installedGames`).

## Out of scope

- Canal de áudio (TTS) e variante aritmética (M14 em `later`).

## Files owned

- `core/src/main/kotlin/**/games/nback/**` e testes
- `app/src/main/kotlin/**/ui/games/nback/**` e testes
- `app/src/main/res/drawable/ic_game_nback.xml`
- registro do jogo em `GameRegistry` e no mapa de telas

## Subtasks (one commit each)

- [ ] spec — `docs(T09): specify dual n-back acceptance criteria`
- [ ] tests — `test(T09): add failing tests for dual n-back`
- [ ] models — `feat(T09): add dual n-back types`
- [ ] behaviour — `feat(T09): implement dual n-back`
- [ ] quality — `chore(T09): pass lint and coverage ratchet`
- [ ] docs — `docs(T09): record dual n-back log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03, T04 e T05 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — T21: o ícone do jogo entrou no spec como AC-6 (regra do
  [[ADR-T21-1 Every game has its own icon]]).
