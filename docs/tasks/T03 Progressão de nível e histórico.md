---
id: T03
title: Progressão de nível e histórico
status: ready
wave: 2
branch: task/T03-level-progress
depends_on: ["[[T02 Catálogo de jogos e partida comum]]"]
adrs: []
feature:
tutorial:
tags: [task]
---

# T03 Progressão de nível e histórico

## Goal

Cada jogo lembra o nível atual e o recorde, sobe e desce de nível por uma
regra comum, e o histórico de partidas fica salvo no aparelho. A tela de
resultado passa a mostrar a mudança de nível.

## Spec

- **AC-1** — `LevelLadder` (escada) padrão: vitória sobe 1 nível; duas
  derrotas seguidas descem 1; nunca abaixo de 1 nem acima do máximo do
  jogo. Um jogo pode trocar a regra (ex.: N-Back por percentual de acerto).
  *Testes:* `LevelLadderTest`, `LevelLadderPropTest` (o nível fica sempre
  em `[1, max]`).
- **AC-2** — Persistência de `GameProgress` (nível, recorde, derrotas
  seguidas) e do histórico de `MatchRecord`, num formato com versão.
  Dados corrompidos ou de versão desconhecida voltam ao padrão sem quebrar
  o app. A escolha de biblioteca (DataStore ou arquivo JSON com
  kotlinx.serialization) vira **ADR-T03-1**.
  *Testes:* `ProgressStoreTest`, `ProgressStoreTest > corrupt data falls back to defaults`.
- **AC-3** — Resultado mostra "Nível 4 → 5" ou "Nível mantido"; Home mostra
  nível e recorde de cada jogo.
  *Testes:* `ResultScreenTest > result shows level change`,
  `HomeScreenTest > home shows level and best per game`.
- **AC-4** — Partida abandonada não muda o nível.
  *Testes:* `LevelLadderTest > abandon keeps level`.

## Out of scope

- Gráficos de evolução e exportação do histórico.

## Files owned

- `core/src/main/kotlin/**/progress/**` e testes
- `app/src/main/kotlin/**/storage/**` e testes
- `app/src/main/kotlin/**/ui/home/**`, `app/src/main/kotlin/**/ui/result/**`
- `gradle/libs.versions.toml`, `app/build.gradle.kts` (dependência do ADR-T03-1)

## Subtasks (one commit each)

- [ ] spec — `docs(T03): specify level ladder and progress store`
- [ ] tests — `test(T03): add failing tests for ladder and store`
- [ ] models — `feat(T03): add ladder and progress types`
- [ ] behaviour — `feat(T03): implement ladder, store and level display`
- [ ] quality — `chore(T03): pass lint and coverage ratchet`
- [ ] docs — `docs(T03): record progress log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T02 `done`: dependências cumpridas, status `ready`.
