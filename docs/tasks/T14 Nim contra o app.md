---
id: T14
title: Nim contra o app
status: ready
wave: 3
branch: task/T14-nim
depends_on: ["[[T03 Progressão de nível e histórico]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T14 Nim contra o app

## Goal

Pilhas de palitos; cada um, na sua vez, tira quantos quiser de uma pilha.
Quem tira o último vence. O app joga perfeito (XOR das pilhas), e a partida
sempre começa numa posição ganhável para o jogador: é preciso achar o lance
que zera o XOR, a cada vez. Catálogo lógico-matemático, categoria F (L3 em
[[Primeira leva de jogos]]).

## Spec

- **AC-1** — Gerador: o nível define número de pilhas (3 a 6) e tamanho
  máximo (7 a 31); XOR inicial nunca é zero; o jogador começa.
  *Testes:* `NimGeneratorPropTest` (XOR ≠ 0, tamanhos na faixa, mesma seed
  → mesmas pilhas).
- **AC-2** — Estratégia do app: de XOR ≠ 0 leva a XOR = 0; de XOR = 0 tira
  1 de uma pilha sorteada pelo `Rng`.
  *Testes:* `NimStrategyTest` (tabela de posições),
  `NimStrategyPropTest` (de XOR ≠ 0 o lance do app zera o XOR; o app nunca
  perde para um jogador aleatório partindo de XOR = 0 para o jogador).
- **AC-3** — Regras: lance válido tira 1..tamanho de uma pilha não vazia;
  quem esvazia a última pilha vence.
  *Testes:* `NimRulesTest`.
- **AC-4** — Métricas: `piles`, `moves`, `firstMistakeAt` (primeiro lance
  do jogador que deixou XOR ≠ 0, ou vazio).
  *Testes:* `NimGameTest > record carries first mistake`.
- **AC-5** — Tela: pilhas como fileiras; tocar o k-ésimo palito tira do k
  até o fim; o lance do app aparece com uma pausa curta pelo `Clock`.
  *Testes:* `NimScreenTest > tapping a stick removes it and the rest`,
  `NimScreenTest > app replies after its pause`.

## Out of scope

- Variante misère, Wythoff, Chomp; relógio por lance.

## Files owned

- `core/src/main/kotlin/**/games/nim/**` e testes
- `app/src/main/kotlin/**/ui/games/nim/**` e testes
- registro do jogo em `GameRegistry` e no mapa de telas

## Subtasks (one commit each)

- [ ] spec — `docs(T14): specify nim acceptance criteria`
- [ ] tests — `test(T14): add failing tests for nim`
- [ ] models — `feat(T14): add nim types`
- [ ] behaviour — `feat(T14): implement nim`
- [ ] quality — `chore(T14): pass lint and coverage ratchet`
- [ ] docs — `docs(T14): record nim log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03 `done`: dependências cumpridas, status `ready`.
