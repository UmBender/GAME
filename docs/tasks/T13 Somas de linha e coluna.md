---
id: T13
title: Somas de linha e coluna
status: ready
wave: 3
branch: task/T13-row-column-sums
depends_on: ["[[T03 Progressão de nível e histórico]]", "[[T05 Grade e tabuleiro comum]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T13 Somas de linha e coluna

## Goal

Grade de números com um alvo em cada linha e coluna. O jogador desliga
células até a soma das ligadas bater todos os alvos (soma de subconjuntos
em duas direções). Catálogo lógico-matemático, categoria A (L2 em
[[Primeira leva de jogos]]).

## Spec

- **AC-1** — Gerador construtivo: sorteia números e uma máscara de
  células ativas (gabarito) e calcula os alvos a partir dela. O nível
  define lado (4 a 7), faixa dos números (1–9 até 1–19) e, nos últimos
  níveis, negativos.
  *Testes:* `SumsGeneratorPropTest` (o gabarito satisfaz todos os alvos;
  números na faixa do nível; mesma seed → mesmo tabuleiro).
- **AC-2** — Verificador: qualquer máscara que bata todos os alvos vence,
  mesmo diferente do gabarito.
  *Testes:* `SumsCheckerTest` (gabarito aceito; solução alternativa
  construída à mão aceita; uma célula a mais rejeitada; linha certa e
  coluna errada rejeitada).
- **AC-3** — Linha/coluna que já bate o alvo fica marcada; vitória quando
  todas batem; "Desistir" é `Lost` e mostra o gabarito.
  *Testes:* `SumsGameTest`.
- **AC-4** — Métricas: `side`, `toggles`.
  *Testes:* `SumsGameTest > record carries toggles`.
- **AC-5** — Tela: `GridBoard` com números (desligada = esmaecida), alvos
  nas bordas e soma atual ao lado de cada alvo.
  *Testes:* `SumsScreenTest > toggling updates row and column sums`.

- **AC-6** — Ícone `ic_game_sums.xml`
  ([[ADR-T21-1 Every game has its own icon]]): vermelho `#C62828`, grade 3
  × 3 de números com um alvo na ponta de uma linha e de uma coluna (sinal
  de soma). Cor e desenho podem mudar no spec, desde que não repitam os de
  outro jogo e o branco tenha contraste de 4,5 : 1.
  *Testes:* `GameIconsTest` (o jogo entra em `installedGames`).

## Out of scope

- Modo contra o relógio; travar células (marca de "certeza").

## Files owned

- `core/src/main/kotlin/**/games/sums/**` e testes
- `app/src/main/kotlin/**/ui/games/sums/**` e testes
- `app/src/main/res/drawable/ic_game_sums.xml`
- registro do jogo em `GameRegistry` e no mapa de telas

## Subtasks (one commit each)

- [ ] spec — `docs(T13): specify row and column sums acceptance criteria`
- [ ] tests — `test(T13): add failing tests for row and column sums`
- [ ] models — `feat(T13): add row and column sums types`
- [ ] behaviour — `feat(T13): implement row and column sums`
- [ ] quality — `chore(T13): pass lint and coverage ratchet`
- [ ] docs — `docs(T13): record row and column sums log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03 e T05 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — T21: o ícone do jogo entrou no spec como AC-6 (regra do
  [[ADR-T21-1 Every game has its own icon]]).
