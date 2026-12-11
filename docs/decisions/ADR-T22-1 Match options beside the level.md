---
id: ADR-T22-1
title: Match options beside the level
status: accepted
kind: decision
date: 2026-12-10
task: T22
builds_on: ["[[ADR-T02-1 Game contract and match flow]]", "[[ADR-T03-1 Progress stored as a versioned JSON file]]"]
amends: ["[[ADR-T02-1 Game contract and match flow]]", "[[ADR-T03-1 Progress stored as a versioned JSON file]]"]
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T22-1 Match options beside the level

## Context

A segunda leva de jogos (decisão 3 de [[Segunda leva de jogos]]) quer
alongar uma sessão (tabuleiro maior, rodada mais longa) sem subir a
dificuldade. Hoje tudo que muda uma partida vem do nível, que é uma escada
de dificuldade (ADR-T03-2).

## Decision

- O **nível** mede a dificuldade; uma **opção de partida** mede tamanho
  ou duração. O nível continua um só por jogo.
- `GameOption` (em `core.game`): id, rótulo em português, lista finita de
  inteiros permitidos, textos opcionais por valor, `exposed` e
  `fromLevel(level)`. `GameInfo.options` declara as opções de um jogo e
  valida ids únicos e `fromLevel` dentro dos valores em todo nível.
- `resolveOptions(info, level, chosen)`: oculta → `fromLevel(level)`;
  visível → `chosen` se permitido, senão `fromLevel(level)`.
- Emenda ao ADR-T02-1: `Game.generate(level, seed, options)` recebe as
  opções resolvidas. A forma `generate(level, seed)` continua como
  atalho que resolve sem escolha (todas as opções pelo nível), então um
  jogo só com opções ocultas gera exatamente o que gerava antes.
- Emenda ao ADR-T03-1: `MatchRecord.options` guarda as opções resolvidas;
  o arquivo de progresso vai para a versão 2 e guarda também a última
  escolha de cada jogo. Um arquivo da versão 1 é migrado ao carregar:
  cada registro ganha as opções de `fromLevel` do seu jogo (jogo
  desconhecido → opções vazias). Nenhum registro antigo é descartado.
- O histórico se filtra por configuração (`ProgressBook.historyOf`).

## Alternatives considered

- **Níveis separados por configuração** — multiplica escadas e esconde a
  dificuldade real; o dono quer um nível só.
- **Opções livres (texto ou números contínuos)** — impossível de testar
  por tabela e de comparar no histórico.

## Consequences

Tornar visível uma opção oculta é mudar `exposed` numa linha da
declaração do jogo. Cada jogo novo declara suas opções. O armazenamento
precisa conhecer os jogos para migrar a versão 1.

## Rollback plan

Reverter os commits da T22, com um ADR `kind: rollback`; um arquivo da
versão 2 precisaria de uma migração de volta para a 1 (descartando as
opções).
