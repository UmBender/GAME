---
id: ADR-T15-1
title: Timed games read the match clock
status: accepted
kind: decision
date: 2026-12-09
task: T15
builds_on: ["[[ADR-T02-1 Game contract and match flow]]", "[[ADR-T04-1 Flash phases driven by the injected clock]]"]
amends: ["[[ADR-T02-1 Game contract and match flow]]"]
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T15-1 Timed games read the match clock

## Context

O Blitz binário (T15) é uma rodada de 60 s: o tempo decide o fim da
partida e as métricas (tempo médio e questão mais lenta). O `Game` do
ADR-T02-1 é puro (`apply(state, action)`) e não lê relógio. O
`PlayableGame.content` recebe só `(state, onAction)`, então o desenho de um
jogo não tem acesso ao `Clock` injetado que o `MatchScreen` recebe. As
fases de exibição da T04 (`FlashPhases(config, clock)`) também precisam
desse relógio dentro do desenho do jogo (T06–T09). Esta decisão foi tomada
sem o dono, pela regra de trabalho sem acompanhamento: **DECISÃO PENDENTE
DO DONO**.

## Decision

- **Emenda ao ADR-T02-1:** o pacote `dev.game.app.ui.match` ganha
  `LocalMatchClock`, um `staticCompositionLocalOf<Clock>` sem padrão (ler
  fora de uma partida é erro). O `MatchScreen` fornece o mesmo `clock` que
  passa à `MatchSession` em volta do `content` do jogo. Assim a assinatura
  do `PlayableGame` não muda, e os jogos que não usam tempo (T10) não
  mudam.
- O tempo entra num jogo puro **pelas ações**: um jogo com tempo recebe
  ações com `atMillis`, os milissegundos desde o início da rodada, medidos
  pelo desenho com o `LocalMatchClock`. O `apply` continua puro e testável
  sem relógio, e o fim da rodada por tempo é uma ação (`Tick`) que o
  desenho emite quando o tempo acaba.
- O desenho pede quadros (`withFrameNanos`) só enquanto a rodada corre,
  como o `FlashHost`. Os testes de tela usam o `Clock` que lê o
  `mainClock` do teste (ADR-T04-1).

## Alternatives considered

- **`content(state, onAction, clock)`** — explícito, mas muda o
  `PlayableGame` de todos os jogos, incluindo os que não usam tempo.
- **`Game.apply` recebendo o instante** — muda o contrato do `:core` para
  todos os jogos por causa de um só.
- **Cada jogo usando o `RealClock`** — quebra o determinismo dos testes e o
  `PurityTest` (um ponto só injeta o relógio real).

## Consequences

- Os jogos com fases (T06–T09) criam `FlashPhases(config,
  LocalMatchClock.current)` dentro do desenho.
- O desenho de um jogo com tempo só funciona dentro do `MatchScreen` (ou de
  um teste que forneça o `LocalMatchClock`).
- O tempo do jogo (desde o primeiro desenho) e a duração do registro
  (desde a criação da `MatchSession`) começam no mesmo quadro, mas são
  medidos separadamente.

## Rollback plan

Um ADR que reverta este tira o `LocalMatchClock` e passa o relógio por
parâmetro do `content`; as ações com `atMillis` continuam iguais.
