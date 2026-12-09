---
id: T07
title: Teste do chimpanzé
status: done
wave: 3
branch: task/T07-chimp-test
depends_on: ["[[T03 Progressão de nível e histórico]]", "[[T04 Fases de exibição e recordação]]", "[[T05 Grade e tabuleiro comum]]"]
adrs: ["[[ADR-T07-1 Chimp test starts on the one and stands upright]]"]
feature:
tutorial:
tags: [task, game, memory]
---

# T07 Teste do chimpanzé

## Goal

Números de 1 a N aparecem espalhados numa grade 5 × 8. Ao tocar o 1, os
outros são cobertos e devem ser tocados em ordem crescente. Catálogo de
memória, categoria 5 (M4 em [[Primeira leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.chimp` e `dev.game.app.ui.games.chimp`. O
tabuleiro é um `Grid<Int?>` da T05 (o número da célula, ou `null` na
célula vazia), com `Cell(row, col)` a partir de 0 no `:core` e "Linha L,
coluna C" a partir de 1 na tela
([[ADR-T05-1 Grid coordinates and board sizing]]). A memorização usa as
fases da T04 com `FlashConfig(Exposure.Whole(), endsOnInput = true)`
([[ADR-T04-1 Flash phases driven by the injected clock]]); o desenho cria
as fases com o relógio da partida
([[ADR-T15-1 Timed games read the match clock]]). Como o toque no 1
encerra a memorização e mede o tempo, e por que a grade fica em pé:
[[ADR-T07-1 Chimp test starts on the one and stands upright]].

A grade "5 × 8" fica **em pé**: 8 linhas × 5 colunas (40 células). Níveis
`1..12`: `N = nível + 3` números (4 a 15). O gerador sorteia `N` células
distintas com o `Rng` da seed (embaralhamento parcial das células em
ordem de linha, como na T11): a `i`-ésima sorteada recebe o número `i`.
As posições ficam nos parâmetros (`positions`). A ação é
`ChimpTap(cell, atMillis)`, com `atMillis` em ms desde que o tabuleiro
apareceu. Nome na Home: "Teste do chimpanzé", em Memória.

Regras de toque, na ordem:

1. Antes do 1, só o toque no 1 vale: ele revela o 1, esconde os outros e
   guarda `atMillis` como tempo de memorização. Qualquer outro toque
   (outro número ou célula vazia) é ignorado.
2. Depois do 1, tocar uma célula já revelada é ignorado (toque duplo).
3. Tocar o próximo número revela-o e avança; o N vence (`Won`).
4. Tocar qualquer outra célula (número fora de ordem ou vazia) perde
   (`Lost`).

- **AC-1** — Gerador: nível `n` dá `N = n + 3` números (4 a 15) em células
  distintas da grade de 8 linhas × 5 colunas; cada número de 1 a N aparece
  uma vez e as outras células ficam vazias; tocar os números em ordem
  vence; mesma seed → mesmo tabuleiro. Nível fora de `1..12` é erro.
  *Testes:*
  `ChimpGeneratorPropTest > board holds one to n on distinct cells for any seed and level`,
  `ChimpGeneratorPropTest > canonical taps win for any seed and level`,
  `ChimpGeneratorPropTest > same seed yields same board for any seed and level`,
  `ChimpGameTest > levels go from four to fifteen numbers`,
  `ChimpGameTest > generate rejects a level outside the game`.
- **AC-2** — Regras: o primeiro toque válido é o 1 e esconde os demais
  (fim da fase de memorizar por toque, T04); tocar o próximo número
  revela-o e avança; tocar outra célula ocupada ou vazia é `Lost`; tocar o
  N é `Won`. Toque antes do 1 e toque em célula já revelada são
  ignorados. Toque fora da grade, com tempo negativo ou depois do fim é
  erro.
  *Testes:*
  `ChimpGameTest > flash shows the whole board until the first tap`,
  `ChimpGameTest > taps in order win`,
  `ChimpGameTest > tap out of order loses`,
  `ChimpGameTest > tap on an empty cell loses`,
  `ChimpGameTest > tap before the one on another number is ignored`,
  `ChimpGameTest > tap before the one on an empty cell is ignored`,
  `ChimpGameTest > tap on a revealed number is ignored`,
  `ChimpGameTest > invalid tap or tap after the end is rejected`.
- **AC-3** — Métricas, com rótulos em português como as dos outros jogos:
  `Números` (N), `Alcançado` (último número certo, 0 antes do 1) e
  `Memorização (ms)` (tempo até tocar o 1, 0 antes dele).
  *Testes:* `ChimpGameTest > record carries count and memorize time`.
- **AC-4** — Tela: `GridBoard` com os números durante a memorização;
  depois do 1, os números revelados continuam à vista e as outras células
  com número viram quadrados lisos (cor primária), que dizem "Coberta" ao
  leitor de tela; as vazias ficam lisas, na cor do fundo.
  *Testes:* `ChimpScreenTest > numbers hide after tapping one`,
  `ChimpScreenTest > wrong tap ends match`,
  `ChimpScreenTest > numbers in order win the match`.
- **AC-5** — O jogo está instalado: aparece na Home, em Memória.
  *Testes:* `MainActivityTest > main activity lists chimp test under memory`,
  `HomeFlowTest > appLaunchesOnHome` (instrumentado).

## Out of scope

- Limite de tempo para memorizar (fica para um nível avançado futuro).

## Files owned

- `core/src/main/kotlin/**/games/chimp/**` e testes
- `app/src/main/kotlin/**/ui/games/chimp/**` e testes
- registro do jogo em `GameRegistry` e no mapa de telas:
  `app/src/main/kotlin/dev/game/app/MainActivity.kt` (`installedGames`).
- `app/src/main/res/values/strings.xml` — textos da tela.
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`,
  `app/src/androidTest/kotlin/dev/game/app/HomeFlowTest.kt` (AC-5).
- `app/build.gradle.kts` — limiar de cobertura do `:app`, se ela subir.
- `docs/decisions/ADR-T07-1 Chimp test starts on the one and stands upright.md`

## Subtasks (one commit each)

- [x] spec — `docs(T07): specify chimp test acceptance criteria`
- [x] tests — `test(T07): add failing tests for chimp test`
- [x] models — `feat(T07): add chimp test types`
- [x] behaviour — `feat(T07): implement chimp test`
- [x] quality — `chore(T07): pass lint and coverage ratchet`
- [x] docs — `docs(T07): record chimp test log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03, T04 e T05 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — Branch `task/T07-chimp-test` sai de `task/T11-lights-out`
  (branches empilhadas, trabalho sem acompanhamento do dono). Usa o
  `LocalMatchClock` do ADR-T15-1, ainda `proposed`.
- 2026-12-09 — Spec detalhado. **DECISÃO PENDENTE DO DONO:**
  - a grade "5 × 8" em pé, com 8 linhas e 5 colunas: num celular de
    360 dp, 5 colunas dão células de ~62 dp, e 8 colunas dariam ~39 dp,
    abaixo dos 48 dp mínimos de toque;
  - toques antes do 1 em célula vazia também são ignorados (a nota só
    falava de outro número), e o toque no 1 é o único que encerra a
    memorização;
  - tocar de novo uma célula já revelada é ignorado, e não derrota (um
    toque duplo no 1 encerraria a partida sem querer);
  - o tempo de memorização entra no jogo puro pela ação
    (`ChimpTap.atMillis`), medido desde o primeiro desenho do tabuleiro;
  - 12 níveis (N de 4 a 15) com a escada comum, e os rótulos das
    métricas (`Números`, `Alcançado`, `Memorização (ms)`);
  - as células cobertas dizem "Coberta" ao leitor de tela;
  - o nome na Home é o título da task, "Teste do chimpanzé".
  Registrado em
  [[ADR-T07-1 Chimp test starts on the one and stands upright]]
  (`proposed`). A nota original não pedia o AC-5 (Home), que entra como
  nas T06, T10, T11, T14 e T15; *Files owned* ganhou os arquivos do
  registro e dos textos.
- 2026-12-09 — **Testes além dos nomeados no spec:**
  `ChimpGameTest > game is a memory game named chimp test` e
  `ChimpGameTest > initial board places each number at its position`.
  Num commit `test` próprio, depois dos modelos, o `MainActivityTest` e
  o `HomeFlowTest` passaram a rolar a lista até o grupo de lógica: com o
  terceiro jogo de memória ele sai da tela padrão do Robolectric. As
  expectativas são as mesmas.
- 2026-12-09 — **Implementação:** as N células saem das N primeiras
  posições de um Fisher–Yates parcial sobre as 40 células da grade 8 × 5.
  A exibição é `Exposure.Whole` com `endsOnInput`: o tabuleiro fica
  aberto até o toque no 1, e o `atMillis` desse toque é o tempo de
  memorização. Antes do 1, qualquer toque é ignorado; depois dele, tocar
  um número já revelado é ignorado, e tocar o número errado ou uma célula
  vazia encerra com `Lost`.
- 2026-12-09 — **Execução em lote:** a execução sem acompanhamento parou
  no limite de uso logo depois do commit de qualidade (10:50). O passo de
  docs foi feito depois, com os gates rodados de novo no último commit.
- 2026-12-09 — **Cobertura:** o `:app` subiu para 96,14%, e o limiar foi
  de 95% para 96%.
- 2026-12-09 — **Gates:**
  - `./gradlew check`: verde no último commit. 289 testes: core 212
    (incluindo 43 de propriedade), app 77 (Robolectric).
  - `./gradlew koverVerify`: verde. `:core` 100%; `:app` 96,14% (limiar
    96%).
  - `./gradlew :core:test -Pfuzz`: verde, seed `6823907942616187752`.
  - `./gradlew connectedDebugAndroidTest`: **PENDENTE**. Nenhum aparelho
    conectado (`adb devices` vazio), então o `HomeFlowTest` não rodou.
    Rodar de novo com o dono presente.
- 2026-12-09 — Revisão aprovada pelo dono, que aceitou as decisões
  marcadas como pendentes neste *Log* e o [[ADR-T07-1 Chimp test starts on the one and stands upright]] (agora `accepted`). Testes instrumentados rodados no aparelho depois da integração (ver o merge da T12). Status `done`, integrada na `main`.
