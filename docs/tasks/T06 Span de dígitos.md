---
id: T06
title: Span de dígitos
status: ready
wave: 3
branch: task/T06-digit-span
depends_on: ["[[T03 Progressão de nível e histórico]]", "[[T04 Fases de exibição e recordação]]"]
adrs: []
feature:
tutorial:
tags: [task, game, memory]
---

# T06 Span de dígitos

## Goal

Dígitos aparecem um a um e somem; o jogador digita a sequência na ordem
(modo direto) ou de trás para frente (modo inverso). O tamanho cresce com o
nível. Catálogo de memória, categoria 1 (M3 em [[Primeira leva de jogos]]).

## Spec

- **AC-1** — Gerador: nível `n` dá `k = n + 2` dígitos (3 a 12), sem dígito
  igual ao anterior; modo inverso a partir do nível 5 em partidas
  alternadas. Tempo aceso cai de 1000 ms para 500 ms ao longo dos níveis.
  *Testes:* `DigitSpanGeneratorPropTest` (tamanho `k`, sem vizinhos iguais,
  mesma seed → mesma sequência, a resposta canônica é aceita).
- **AC-2** — Verificador: aceita só a sequência exata (ou a invertida no
  modo inverso); erro na primeira posição diferente encerra com `Lost`.
  *Testes:* `DigitSpanCheckerTest` (tabela: certa, inverso certo, um dígito
  trocado, faltando, sobrando, direto no lugar do inverso).
- **AC-3** — Métricas: `span` (k), `mode`, `errorAt`.
  *Testes:* `DigitSpanGameTest > record carries span and mode`.
- **AC-4** — Tela: exibição pelo `FlashHost`, depois teclado numérico 0–9
  com apagar; acerta ao completar `k` dígitos, sem botão de enviar.
  *Testes:* `DigitSpanScreenTest > full correct entry wins`,
  `DigitSpanScreenTest > keypad disabled while digits show`.

## Out of scope

- Letras ou palavras; áudio.

## Files owned

- `core/src/main/kotlin/**/games/digitspan/**` e testes
- `app/src/main/kotlin/**/ui/games/digitspan/**` e testes
- registro do jogo em `GameRegistry` e no mapa de telas

## Subtasks (one commit each)

- [ ] spec — `docs(T06): specify digit span acceptance criteria`
- [ ] tests — `test(T06): add failing tests for digit span`
- [ ] models — `feat(T06): add digit span types`
- [ ] behaviour — `feat(T06): implement digit span`
- [ ] quality — `chore(T06): pass lint and coverage ratchet`
- [ ] docs — `docs(T06): record digit span log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03 e T04 `done`: dependências cumpridas, status `ready`.
