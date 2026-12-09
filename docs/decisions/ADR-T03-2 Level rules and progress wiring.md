---
id: ADR-T03-2
title: Level rules and progress wiring
status: proposed
kind: decision
date: 2026-12-09
task: T03
builds_on: ["[[ADR-T02-1 Game contract and match flow]]", "[[ADR-T03-1 Progress stored as a versioned JSON file]]"]
amends: ["[[ADR-T02-1 Game contract and match flow]]"]
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T03-2 Level rules and progress wiring

## Context

A T03 pede uma regra comum de subir e descer de nível, que um jogo pode
trocar (o Dual N-Back da T09 sobe por percentual de acerto). O
ADR-T02-1 deixou o nível atual como uma função `levelOf` passada a
`GameApp`, sempre 1, e o registro de partida saindo por `onRecord`. Agora o
nível vem do progresso salvo, e a tela de resultado precisa saber o nível
antes e depois da partida.

## Decision

- No `:core`, pacote `dev.game.core.progress`:
  - `GameProgress(level, best, lossStreak)`: `best` é o maior nível já
    alcançado (`best >= level >= 1`, `lossStreak >= 0`).
  - `fun interface LevelRule { next(progress, record, maxLevel) }` e
    `LevelLadder`, a escada padrão: vitória sobe 1; a segunda derrota
    seguida desce 1 e zera a contagem; abandono não muda nada; o nível sai
    sempre em `[1, maxLevel]`.
  - `ProgressBook(progress, history)`, imutável: `progressOf(gameId)` (jogo
    sem progresso começa em `GameProgress()`) e `record(record, game)`, que
    aplica a regra do jogo e acrescenta o registro ao histórico.
  - `interface ProgressStorage { load(); save(book) }` e
    `InMemoryProgressStorage` para testes, como o `FakeClock`.
- `Game` ganha `val levelRule: LevelRule`, com padrão `LevelLadder`. Um
  jogo troca a regra sobrescrevendo a propriedade.
- **Emenda ao ADR-T02-1:** `GameApp` deixa de receber `levelOf` e passa a
  receber um `ProgressStorage` (no app, o `ProgressStore` do ADR-T03-1). Ele
  carrega o `ProgressBook` uma vez, abre cada partida no nível salvo
  (limitado ao `maxLevel` atual do jogo), grava o livro novo a cada partida
  terminada (abandonos incluídos, no histórico) e mostra na tela de
  resultado a mudança de nível (`LevelChange(from, to)`). `onRecord`
  continua existindo.

## Alternatives considered

- **Regra escolhida no `:app` (no `PlayableGame`)** — a regra é lógica do
  jogo, e o `:core` é onde ela é testada sem Android.
- **`GameApp` recebendo o livro e um callback** — quem chama teria de
  repetir o cálculo do progresso para gravar; com o `ProgressStorage` o
  cálculo fica num lugar só.

## Consequences

- O `:core` ganha uma dependência entre pacotes nos dois sentidos (`game`
  usa `LevelRule`; `progress` usa `Game` e `MatchRecord`). É o mesmo módulo
  e os dois pacotes evoluem juntos.
- Testes de tela passam um `InMemoryProgressStorage` pré-carregado para
  abrir partidas em qualquer nível.

## Rollback plan

Um ADR novo que volte o nível para fora do `Game` ou troque o
`ProgressStorage`; o formato gravado é do ADR-T03-1 e não muda.
