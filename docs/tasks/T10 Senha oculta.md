---
id: T10
title: Senha oculta
status: ready
wave: 3
branch: task/T10-hidden-code
depends_on: ["[[T03 Progressão de nível e histórico]]"]
adrs: []
feature:
tutorial:
tags: [task, game, memory]
---

# T10 Senha oculta

## Goal

Descobrir uma senha de K símbolos. Cada palpite recebe "certos no lugar" e
"certos fora do lugar", mas **só o último palpite fica na tela**: o
histórico precisa ficar na memória. Catálogo de memória, categoria 3 (M1
em [[Primeira leva de jogos]]).

## Spec

- **AC-1** — Gerador: o nível define `(K, alfabeto, repetição)`: de
  (3, 6, sem) até (6, 10, com); limite de 10 palpites.
  *Testes:* `HiddenCodeGeneratorPropTest` (tamanho e símbolos no alfabeto,
  sem repetição quando o nível proíbe, mesma seed → mesma senha).
- **AC-2** — Retorno `(exatos, deslocados)`: `exatos + deslocados ≤ K`;
  `exatos = K` ⇔ palpite = senha; o retorno é simétrico (trocar senha e
  palpite dá o mesmo).
  *Testes:* `HiddenCodeFeedbackTest` (tabela com repetições: `1122` vs
  `1212`, `1111` vs `1234`…), `HiddenCodeFeedbackPropTest` (as três
  propriedades).
- **AC-3** — Vitória com `exatos = K`; derrota ao esgotar os palpites, com
  a senha revelada no resultado.
  *Testes:* `HiddenCodeGameTest`.
- **AC-4** — Métricas: `guesses`, `k`, `alphabet`.
  *Testes:* `HiddenCodeGameTest > record carries guesses`.
- **AC-5** — Tela: K casas, teclado de símbolos (dígitos coloridos),
  retorno do último palpite e contador de palpites restantes; palpites
  anteriores não aparecem em lugar nenhum.
  *Testes:* `HiddenCodeScreenTest > only last guess is shown`.

## Out of scope

- Modo com histórico visível; dica de palpites inconsistentes.

## Files owned

- `core/src/main/kotlin/**/games/hiddencode/**` e testes
- `app/src/main/kotlin/**/ui/games/hiddencode/**` e testes
- registro do jogo em `GameRegistry` e no mapa de telas

## Subtasks (one commit each)

- [ ] spec — `docs(T10): specify hidden code acceptance criteria`
- [ ] tests — `test(T10): add failing tests for hidden code`
- [ ] models — `feat(T10): add hidden code types`
- [ ] behaviour — `feat(T10): implement hidden code`
- [ ] quality — `chore(T10): pass lint and coverage ratchet`
- [ ] docs — `docs(T10): record hidden code log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03 `done`: dependências cumpridas, status `ready`.
