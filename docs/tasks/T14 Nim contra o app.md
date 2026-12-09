---
id: T14
title: Nim contra o app
status: in-progress
wave: 3
branch: task/T14-nim
depends_on: ["[[T03 Progressão de nível e histórico]]"]
adrs: ["[[ADR-T15-1 Timed games read the match clock]]", "[[ADR-T14-1 Opponent replies are actions after a clock pause]]"]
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

Pacotes `dev.game.core.games.nim` e `dev.game.app.ui.games.nim`. No
`:core` as pilhas são contadas a partir de 0; na tela, a partir de 1. O
lance do app é uma ação (`NimAction.Reply`) que a tela emite depois de uma
pausa medida com o relógio da partida, e o sorteio do app sai de uma seed
guardada no estado:
[[ADR-T14-1 Opponent replies are actions after a clock pause]].

Tabela de níveis (`maxLevel = 6`):

| Nível | Pilhas | Tamanho máximo |
|-------|--------|----------------|
| 1 | 3 | 7 |
| 2 | 4 | 7 |
| 3 | 4 | 15 |
| 4 | 5 | 15 |
| 5 | 5 | 31 |
| 6 | 6 | 31 |

Cada pilha começa com `1..máximo` palitos, sorteados pela seed; se o XOR
der zero, o sorteio das pilhas se repete com o mesmo `Rng`. O jogador
sempre começa. Nome na Home: "Nim contra o app", em Lógica.

- **AC-1** — Gerador: o nível define número de pilhas (3 a 6) e tamanho
  máximo (7 a 31) pela tabela; XOR inicial nunca é zero; o jogador começa.
  Nível fora de `1..6` é erro.
  *Testes:*
  `NimGeneratorPropTest > piles fit the level and their xor is not zero for any seed and level`,
  `NimGeneratorPropTest > same seed yields same piles for any seed and level`,
  `NimGeneratorPropTest > player following the strategy wins for any seed and level`,
  `NimGameTest > levels go from three piles of seven to six piles of thirty one`,
  `NimGameTest > generate rejects a level outside the game`.
- **AC-2** — Estratégia do app: de XOR ≠ 0 leva a XOR = 0 (pela primeira
  pilha, na ordem, que permite isso); de XOR = 0 tira 1 de uma pilha não
  vazia sorteada pelo `Rng`. Sem palitos não há lance (erro).
  *Testes:* `NimStrategyTest > strategy zeroes the xor` (tabela de
  posições),
  `NimStrategyTest > strategy takes one from a drawn pile when the xor is zero`,
  `NimStrategyTest > strategy rejects empty piles`,
  `NimStrategyPropTest > reply from a nonzero xor leaves xor zero for any piles`,
  `NimStrategyPropTest > app never loses to a random player starting from xor zero for any piles`.
- **AC-3** — Regras: lance válido tira 1..tamanho de uma pilha não vazia
  que existe; quem esvazia a última pilha vence. O jogador joga só na vez
  dele (`Take`), o app só na dele (`Reply`); ação depois do fim é erro.
  *Testes:* `NimRulesTest > valid move takes one to all sticks of a pile`,
  `NimRulesTest > move outside the piles or the sticks is invalid`,
  `NimRulesTest > nim sum is the xor of the piles`,
  `NimGameTest > player taking the last stick wins`,
  `NimGameTest > app taking the last stick wins for the app`,
  `NimGameTest > turns alternate between player and app`,
  `NimGameTest > invalid move or action after the end is rejected`.
- **AC-4** — Métricas: `Pilhas` (número de pilhas), `Lances` (lances do
  jogador) e `Primeiro erro` (número, a partir de 1, do primeiro lance do
  jogador que deixou XOR ≠ 0; 0 quando não houve).
  *Testes:* `NimGameTest > record carries first mistake`,
  `NimGameTest > record without mistakes has first mistake zero`.
- **AC-5** — Tela: cada pilha é uma fileira de palitos com o rótulo
  "Pilha 1: 5"; cada palito tem a descrição "Pilha 1, palito 3". Tocar o
  k-ésimo palito tira do k até o fim. Depois do lance do jogador aparece
  "O app está pensando…" e os palitos ficam desligados; o lance do app
  entra 800 ms depois, pelo relógio da partida, com "O app tirou 2 da
  pilha 3" e "Sua vez".
  *Testes:* `NimScreenTest > tapping a stick removes it and the rest`,
  `NimScreenTest > app replies after its pause`,
  `NimScreenTest > following the strategy wins the match`.
- **AC-6** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists nim under logic`,
  `HomeFlowTest > appLaunchesOnHome` (instrumentado).

## Out of scope

- Variante misère, Wythoff, Chomp; relógio por lance.

## Files owned

- `core/src/main/kotlin/**/games/nim/**` e testes
- `app/src/main/kotlin/**/ui/games/nim/**` e testes
- registro do jogo em `GameRegistry` e no mapa de telas:
  `app/src/main/kotlin/dev/game/app/MainActivity.kt` (`installedGames`).
- `app/src/main/res/values/strings.xml` — textos da tela.
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`,
  `app/src/androidTest/kotlin/dev/game/app/HomeFlowTest.kt` (AC-6).
- `app/build.gradle.kts` — limiar de cobertura do `:app`, se ela subir.
- `docs/decisions/ADR-T14-1 Opponent replies are actions after a clock pause.md`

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
- 2026-12-09 — Branch `task/T14-nim` sai de `task/T06-digit-span`
  (branches empilhadas, trabalho sem acompanhamento do dono). Usa o
  `LocalMatchClock` do ADR-T15-1, ainda `proposed`.
- 2026-12-09 — Spec detalhado. **DECISÃO PENDENTE DO DONO:**
  - como o lance do app entra num jogo puro e de onde vem o sorteio dele:
    [[ADR-T14-1 Opponent replies are actions after a clock pause]]
    (`proposed`);
  - a tabela de 6 níveis (pilhas e tamanho máximo crescem alternados) e
    a repetição do sorteio quando o XOR inicial dá zero;
  - a pausa de 800 ms antes do lance do app;
  - "primeiro erro vazio" vira 0, porque as métricas são inteiras (como o
    "Erro na posição" da T06); `Lances` conta só os do jogador;
  - de XOR ≠ 0, o app escolhe a primeira pilha que zera o XOR (a nota não
    dizia qual, quando há mais de uma);
  - o nome na Home é o título da task, "Nim contra o app".
  As métricas usam rótulos em português, como as da T10.
