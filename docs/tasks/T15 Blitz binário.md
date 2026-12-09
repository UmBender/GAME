---
id: T15
title: Blitz binário
status: ready
wave: 3
branch: task/T15-binary-blitz
depends_on: ["[[T03 Progressão de nível e histórico]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T15 Blitz binário

## Goal

Rodada de 60 s de conversões e operações bit a bit, no formato do popis:
a resposta é aceita sem Enter assim que fica certa, e o placar é o número
de acertos. Catálogo lógico-matemático, categoria A (L4 em
[[Primeira leva de jogos]]).

## Spec

- **AC-1** — Gerador por nível: binário → decimal (4 bits), decimal →
  binário, hexadecimal ↔ decimal (8 bits), depois `AND`, `OR`, `XOR`,
  `<<`, `>>` com operandos de 8 bits e, no fim, 16 bits.
  *Testes:* `BinaryGeneratorPropTest` (operandos no número de bits do
  nível; a resposta canônica é aceita; mesma seed → mesma questão).
- **AC-2** — Verificador: aceita a resposta na base pedida, ignorando
  zeros à esquerda e caixa do hexa; rejeita a base errada.
  *Testes:* `BinaryCheckerTest` (tabela: `0101` = `101`, `ff` = `FF`,
  decimal no lugar de binário rejeitado).
- **AC-3** — Rodada: termina em 60 s no `Clock`; vence o nível com
  acertos ≥ meta do nível (começa em 10).
  *Testes:* `BinaryGameTest > round ends at duration`,
  `BinaryGameTest > reaching target wins`.
- **AC-4** — Métricas: `correct`, `meanMs`, `slowest` (com seed da questão).
  *Testes:* `BinaryGameTest > record carries correct and mean time`.
- **AC-5** — Tela: questão, teclado adequado à base (0/1, 0–9 ou 0–F),
  aceite automático e próxima questão na hora.
  *Testes:* `BinaryScreenTest > correct answer advances without enter`,
  `BinaryScreenTest > keypad matches answer base`.

## Out of scope

- Complemento de dois e números negativos.

## Files owned

- `core/src/main/kotlin/**/games/binary/**` e testes
- `app/src/main/kotlin/**/ui/games/binary/**` e testes
- registro do jogo em `GameRegistry` e no mapa de telas

## Subtasks (one commit each)

- [ ] spec — `docs(T15): specify binary blitz acceptance criteria`
- [ ] tests — `test(T15): add failing tests for binary blitz`
- [ ] models — `feat(T15): add binary blitz types`
- [ ] behaviour — `feat(T15): implement binary blitz`
- [ ] quality — `chore(T15): pass lint and coverage ratchet`
- [ ] docs — `docs(T15): record binary blitz log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03 `done`: dependências cumpridas, status `ready`.
