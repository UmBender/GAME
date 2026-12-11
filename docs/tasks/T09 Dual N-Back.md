---
id: T09
title: Dual N-Back
status: done
wave: 3
branch: task/T09-dual-n-back
depends_on: ["[[T03 Progressão de nível e histórico]]", "[[T04 Fases de exibição e recordação]]", "[[T05 Grade e tabuleiro comum]]"]
adrs: []
feature:
tutorial:
tags: [task, game, memory]
---

# T09 Dual N-Back

## Goal

A cada passo, uma casa da grade 3 × 3 acende e um dígito aparece. O
jogador toca "Posição" e/ou "Dígito" quando o estímulo atual é igual ao de
N passos atrás. Sem áudio: o segundo canal é visual. Catálogo de memória,
categoria 1 (M2 em [[Primeira leva de jogos]]).

## Spec

Código em `core/games/nback` (`NBack.kt`: tipos; `ChannelScore.kt`;
`NBackLadder.kt`; `NBackGame.kt`) e `ui/games/nback/NBackScreen.kt`.
Id do jogo `dual-n-back`, nome "Dual N-Back", `maxLevel = 9`; o nível é
o próprio N.

- **AC-1** — Gerador: `20 + N` passos, cada um com uma posição (0..8, em
  ordem de linha) e um dígito (1..9). Em cada canal, de 25 % a 35 % dos 20
  passos elegíveis (5 a 7) repetem o valor de N passos atrás, sorteados
  independentemente entre os canais.
  *Testes:* `NBackGeneratorPropTest` (limites, taxa de coincidência na
  faixa, os N primeiros passos nunca são alvo, mesma seed → mesma
  sequência, canais independentes).
- **AC-2** — Pontuação por canal (`scoreChannel`): acertos, falsos alarmes
  e omissões; precisão = acertos ÷ (acertos + falsos alarmes + omissões),
  em % inteiro arredondado para baixo (100 se não há alvo nem toque). Toque
  repetido no mesmo passo conta uma vez; toque nos N primeiros passos é
  falso alarme.
  *Testes:* `NBackScoringTest`.
- **AC-3** — Escada própria (`NBackLadder`, no `levelRule` do jogo,
  [[ADR-T03-2 Level rules and progress wiring]]): média das duas precisões ≥ 80 % sobe
  N; < 50 % desce; entre os dois mantém; partida abandonada não muda nada.
  A partida termina `Won` com média ≥ 80 % e `Lost` abaixo disso.
  *Testes:* `NBackLadderTest`, `NBackGameTest` (`match is won from 80
  percent`, `game uses its own ladder`).
- **AC-4** — Ritmo pelo `Clock` ([[ADR-T15-1 Timed games read the match
  clock]]): as ações levam o tempo decorrido; 2500 ms por passo, com a
  casa acesa (dígito dentro dela) nos primeiros 500 ms; o toque vale para o
  passo em curso; a partida acaba sozinha depois do último passo.
  *Testes:* `NBackGameTest > tap counts for current step`,
  `NBackScreenTest > steps advance with the clock`, `NBackScreenTest >
  match ends after the last step`.
- **AC-5** — Métricas, com rótulo em português como nos outros jogos:
  `n` → "N", `posAccuracy` → "Precisão da posição (%)", `digitAccuracy` →
  "Precisão do dígito (%)".
  *Testes:* `NBackGameTest > record carries accuracy per channel`.
- **AC-6** — Ícone `ic_game_nback.xml`
  ([[ADR-T21-1 Every game has its own icon]]): ciano-escuro `#006064`,
  grade 3 × 3 com uma casa acesa, um dígito e uma seta voltando N passos.
  *Testes:* `GameIconsTest` (o jogo entra em `installedGames`),
  `MainActivityTest > main activity lists dual n-back under memory`.
- **AC-7** — Tela: "N = <n>", "Passo <i> de <total>", a grade 3 × 3 e os
  botões "Posição" e "Dígito". Um botão tocado fica marcado
  (`stateDescription` "Marcado") até o passo mudar, sem dizer se acertou.
  *Testes:* `NBackScreenTest > pressed button stays marked until the next
  step`.

## Out of scope

- Canal de áudio (TTS) e variante aritmética (M14 em `later`).

## Files owned

- `core/src/main/kotlin/**/games/nback/**` e testes
- `app/src/main/kotlin/**/ui/games/nback/**` e testes
- `app/src/main/res/drawable/ic_game_nback.xml`
- registro do jogo em `installedGames` (`MainActivity.kt`),
  `values/strings.xml` e `MainActivityTest.kt`

## Subtasks (one commit each)

- [x] spec — `docs(T09): specify dual n-back acceptance criteria`
- [x] tests — `test(T09): add failing tests for dual n-back`
- [x] models — `feat(T09): add dual n-back types`
- [x] behaviour — `feat(T09): implement dual n-back`
- [x] quality — `chore(T09): pass lint and coverage ratchet`
- [x] docs — `docs(T09): record dual n-back log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03, T04 e T05 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — T21: o ícone do jogo entrou no spec como AC-6 (regra do
  [[ADR-T21-1 Every game has its own icon]]).
- 2026-12-10 — DECISÃO PENDENTE DO DONO: resultado entre 50 % e 80 %.
  Opções: `Won` só quando N sobe (≥ 80 %) ou `Won` quando N não desce
  (≥ 50 %). Escolhido ≥ 80 %: vitória continua significando subir de nível.
- 2026-12-10 — DECISÃO PENDENTE DO DONO: onde e por quanto tempo aparece o
  dígito. Opções: dentro da casa acesa, só nos 500 ms, ou à parte pelo
  passo todo. Escolhido dentro da casa, 500 ms: os dois canais têm o mesmo
  tempo de exposição.
- 2026-12-10 — Sem ADR novo: o gancho `Game.levelRule` já existe
  ([[ADR-T03-2 Level rules and progress wiring]]).
- 2026-12-10 — Implementado. `./gradlew check koverVerify` verde;
  cobertura: `core` 100 %, `app` 97,16 % (limiares 100 e 97 mantidos). O
  único ajuste de qualidade foi separar o toque do `apply` (detekt
  `ReturnCount`). Sem desvios do spec.
- 2026-12-10 — PENDENTE: testes instrumentados, não rodados no batch (sem
  aparelho). Com o celular plugado: `./gradlew connectedDebugAndroidTest`.
- 2026-12-10 — *Manual checks* (no celular): ritmo de 2,5 s com a casa
  acesa por 0,5 s, legibilidade do dígito, marca dos botões "Posição" e
  "Dígito" e o ícone na lista de memória.
- 2026-12-10 — O dono pediu a integração da onda 4: status `done`,
  integrada na `main`. As decisões pendentes e checagens manuais acima
  continuam abertas para o dono conferir no celular.
- 2026-12-10 — O dono aceitou as escolhas das decisões pendentes acima,
  como implementadas. Decisões pendentes da T09 resolvidas.
