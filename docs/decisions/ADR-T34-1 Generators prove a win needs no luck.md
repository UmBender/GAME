---
id: ADR-T34-1
title: Generators prove a win needs no luck
status: accepted
kind: decision
date: 2026-12-10
task: T34
builds_on: ["[[ADR-T22-1 Match options beside the level]]"]
amends: []
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T34-1 Generators prove a win needs no luck

## Context

O dono quer que vencer nunca dependa de sorte. Em jogos com informação
oculta (campo minado, N9 da [[Segunda leva de jogos]]), um tabuleiro
sorteado pode exigir um chute. A garantia precisa vir do gerador, que é
puro e reproduzível pela seed (ADR-0002).

## Decision

Em jogos com informação oculta, o gerador roda um resolvedor que só aplica
regras lógicas (sem tentativa e erro) a partir do estado inicial que o
jogador vê. A fase só é entregue se o resolvedor a termina; senão o
gerador tenta de novo com o mesmo `Rng`.

Há um orçamento de tentativas por partida (2000 no campo minado). Se ele
acabar, o gerador usa uma fase reserva determinística, gerada com a seed e
uma tentativa fixa, também verificada pelo resolvedor. O teste de
propriedade prova, para as seeds testadas, que o orçamento basta em todos
os tamanhos.

## Alternatives considered

- **Gerar e deixar o jogador chutar** — contraria a decisão do dono.
- **Corrigir o tabuleiro ao vivo (mover a mina no chute)** — muda o
  estado durante a partida e quebra a reprodução pela seed.
- **Resolvedor completo (enumeração de configurações)** — mais caro; as
  três regras bastam, e os tabuleiros em que empacam são descartados.

## Consequences

- Todo jogo com informação oculta ganha um resolvedor testado (AC próprio,
  incluindo um caso em que ele empaca).
- O tempo de geração cresce com o tamanho; ele é medido no *Log* da task.
