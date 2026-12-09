---
id: T02
title: Catálogo de jogos e partida comum
status: ready
wave: 1
branch: task/T02-game-catalog
depends_on: ["[[T01 Fundação do projeto Android]]"]
adrs: []
feature:
tutorial:
tags: [task]
---

# T02 Catálogo de jogos e partida comum

## Goal

O contrato que todo jogo implementa no `:core`, o registro dos jogos e as
telas comuns do `:app`: lista de jogos na Home (agrupada em Memória e
Lógica), tela de partida e tela de resultado. Um jogo de exemplo só para
teste (`FakeGame`) prova o caminho inteiro; nenhum jogo real entra aqui.

## Spec

- **AC-1** — Contrato `Game<P, S, A>` em `core`: `generate(level, seed): P`
  (parâmetros + estado inicial, com a seed guardada), `apply(state, action):
  S`, `outcome(state): Outcome` (`Playing`, `Won`, `Lost`). `apply` é pura:
  mesmo estado + ação → mesmo resultado.
  *Testes:* `GameContractTest` (rodado contra `FakeGame`).
- **AC-2** — `GameRegistry` lista os jogos com id estável, nome em
  português, categoria (`MEMORY`, `LOGIC`) e nível máximo; ids repetidos
  falham na criação.
  *Testes:* `GameRegistryTest`.
- **AC-3** — `MatchRecord` registra id do jogo, nível, seed, duração (pelo
  `Clock`), resultado e métricas do jogo (mapa nome → número).
  *Testes:* `MatchRecordTest`.
- **AC-4** — Home mostra os jogos do registro agrupados por categoria;
  tocar abre a partida no nível atual.
  *Testes:* `HomeScreenTest > home groups games by category`,
  `HomeScreenTest > tapping a game opens its match`.
- **AC-5** — Tela de resultado mostra vitória/derrota, nível, duração, as
  métricas e a seed; botões "De novo" e "Voltar".
  *Testes:* `ResultScreenTest > result shows outcome, level and seed`.
- **AC-6** — Voltar no meio da partida pede confirmação e registra
  `Abandoned`.
  *Testes:* `MatchScreenTest > back during match asks and records abandon`.

## Out of scope

- Persistência e regra de subir/descer de nível (T03).
- Fases memorizar/recordar (T04) e componente de grade (T05).

## Files owned

- `core/src/main/kotlin/**/game/**`, `core/src/test/kotlin/**/game/**`
- `app/src/main/kotlin/**/ui/home/**`, `app/src/main/kotlin/**/ui/match/**`,
  `app/src/main/kotlin/**/ui/result/**`, `app/src/main/kotlin/**/MainActivity.kt`
- testes correspondentes em `app/src/test/**`

## Subtasks (one commit each)

- [ ] spec — `docs(T02): specify game contract and shared screens`
- [ ] tests — `test(T02): add failing tests for game contract and screens`
- [ ] models — `feat(T02): add game contract, registry and match record`
- [ ] behaviour — `feat(T02): implement home, match and result screens`
- [ ] quality — `chore(T02): pass lint and coverage ratchet`
- [ ] docs — `docs(T02): record game catalog log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-08 — T01 `done`: dependências cumpridas, status `ready`.
