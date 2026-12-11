---
id: ADR-T08-1
title: Wrong pattern is reviewed on the board before the result
status: proposed
date: 2026-12-10
tags: [adr, game]
---

# ADR-T08-1 Wrong pattern is reviewed on the board before the result

## Context

A T08 pede que, no resultado, a resposta certa apareça por cima da do
jogador. A tela de resultado só mostra texto, refeito a partir de nível e
seed (ADR-T10-1): ela não conhece o que o jogador pintou.

## Decision

Quando o `Confirm` tem erros, a partida continua `Playing`, em revisão: o
tabuleiro mostra certas, faltando e sobrando, e o `Finish` ("Continuar")
a encerra como derrota. Com o conjunto exato a partida vence na hora. O
contrato `Game` e a `ResultScreen` não mudam.

## Alternatives considered

- **`ResultScreen` desenhar o tabuleiro** — muda o contrato do
  `PlayableGame` e o registro da partida precisaria guardar a resposta.
- **Texto no `reveal`** — mostra só o padrão certo, não por cima.

## Consequences

- A duração de uma derrota inclui o tempo olhando a revisão.
- Abandonar durante a revisão não registra a derrota.
