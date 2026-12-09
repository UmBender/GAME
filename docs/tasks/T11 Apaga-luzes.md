---
id: T11
title: Apaga-luzes
status: ready
wave: 3
branch: task/T11-lights-out
depends_on: ["[[T03 Progressão de nível e histórico]]", "[[T05 Grade e tabuleiro comum]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T11 Apaga-luzes

## Goal

Grade de luzes; tocar uma célula inverte ela e as 4 vizinhas. Objetivo:
apagar todas. É álgebra linear sobre 𝔽₂: tocar duas vezes desfaz e a ordem
não importa. Catálogo lógico-matemático, categoria F (L1 em
[[Primeira leva de jogos]]).

## Spec

- **AC-1** — Gerador por embaralhamento: parte da grade apagada e aplica
  `K` toques em células distintas; lado 3 a 7 e `K` crescem com o nível.
  Se o resultado sair todo apagado (combinação nula), sorteia de novo.
  *Testes:* `LightsOutGeneratorPropTest` (o tabuleiro nunca começa
  resolvido; aplicar de novo os mesmos `K` toques resolve; mesma seed →
  mesmo tabuleiro).
- **AC-2** — Regras: toque inverte a célula e as vizinhas ortogonais
  dentro da grade; dois toques na mesma célula voltam ao estado anterior;
  a ordem dos toques não muda o resultado.
  *Testes:* `LightsOutRulesTest` (canto, borda, centro),
  `LightsOutRulesPropTest` (involução e comutatividade).
- **AC-3** — Vitória com tudo apagado; sem derrota (botão "Desistir" vira
  `Lost`).
  *Testes:* `LightsOutGameTest`.
- **AC-4** — Métricas: `side`, `taps`, `par` (= `K`, toques usados no
  embaralhamento).
  *Testes:* `LightsOutGameTest > record carries taps and par`.
- **AC-5** — Tela: `GridBoard` com acesa/apagada e contador "toques / par".
  *Testes:* `LightsOutScreenTest > tap toggles cross`,
  `LightsOutScreenTest > all off wins`.

## Out of scope

- Variante com 3 estados (𝔽₃) e solucionador/dica.

## Files owned

- `core/src/main/kotlin/**/games/lightsout/**` e testes
- `app/src/main/kotlin/**/ui/games/lightsout/**` e testes
- registro do jogo em `GameRegistry` e no mapa de telas

## Subtasks (one commit each)

- [ ] spec — `docs(T11): specify lights out acceptance criteria`
- [ ] tests — `test(T11): add failing tests for lights out`
- [ ] models — `feat(T11): add lights out types`
- [ ] behaviour — `feat(T11): implement lights out`
- [ ] quality — `chore(T11): pass lint and coverage ratchet`
- [ ] docs — `docs(T11): record lights out log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03 e T05 `done`: dependências cumpridas, status `ready`.
