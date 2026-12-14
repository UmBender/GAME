---
id: T38
title: Campo minado relâmpago
status: done
wave: 5
branch: task/T38-flash-mines
depends_on: ["[[T04 Fases de exibição e recordação]]", "[[T05 Grade e tabuleiro comum]]", "[[T22 Opções de partida]]"]
adrs: []
feature:
tutorial:
tags: [task, game, memory]
---

# T38 Campo minado relâmpago

## Goal

As minas de um tabuleiro aparecem por alguns segundos e depois somem. O
jogador atravessa o campo de memória, da borda de cima até a borda de
baixo, andando uma casa ortogonal por vez sem pisar em nenhuma mina.
Catálogo de memória (N31 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.flashmines` e
`dev.game.app.ui.games.flashmines`. Id `flash_mines`, nome "Campo minado
relâmpago", em Memória. Usa `GridBoard` (T05) e fases de exibição (T04,
[[ADR-T04-1 Flash phases driven by the injected clock]]).

Opção (T22): `side` (lado da grade), valores 5, 6, 7, **visível**,
`fromLevel` = 5, 5, 6, 6, 7 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`):

| Nível | Densidade de minas | Tempo de exibição (ms) |
|-------|--------------------|------------------------|
| 1 | 22 % | 3000 |
| 2 | 26 % | 2600 |
| 3 | 30 % | 2300 |
| 4 | 34 % | 2000 |
| 5 | 38 % | 1700 |

Gerador: sorteia a casa de saída na linha 0 (sempre livre) e
`floor(side * side * densidade)` minas (limitado a no máximo
`side * side - side` para sempre caber um caminho livre) com o `Rng` da
seed, garantindo por busca em largura (BFS) que existe ao menos um
caminho ortogonal sem minas da saída até alguma casa da última linha
(`side - 1`).

**Sem sorte:** todas as minas são mostradas antes de o jogador começar a
andar, e o gerador garante que há caminho até a borda oposta.

Partida: fase de exibição (minas visíveis, toques ignorados) → fase de
travessia (minas ocultas). O jogador toca uma casa ortogonalmente
adjacente à posição atual para avançar (pode voltar em casas já
visitadas, incrementando `Passos`). Toques durante o flash ou fora das
casas ortogonais adjacentes são ignorados sem alterar o estado. Pisar em
uma mina perde na hora (`Outcome.Lost`) e revela todas as minas no
tabuleiro (e na tela de resultado via `PlayableGame.reveal`, conforme
[[ADR-T10-1 Games reveal text on the result screen]]). Chegar a qualquer
casa segura da última linha vence. "Desistir" é `Lost`.

- **AC-1** — Gerador: saída na linha 0 sem mina, contagem de minas
  conforme densidade do nível (`floor(side * side * densidade)`), caminho
  livre até a última linha sempre existente (BFS); mesma seed e opções →
  mesmo campo. Nível fora de `1..5` é erro.
  *Testes:*
  `FlashMinesGeneratorPropTest > board always has a safe path to the bottom for any seed level and side`,
  `FlashMinesGeneratorPropTest > same seed yields same board for any seed level and side`,
  `FlashMinesGameTest > generate rejects a level outside the game`,
  `FlashMinesGameTest > game is a memory game named flash mines with exposed side option`.
- **AC-2** — Jogadas: toques durante a exibição são ignorados; só aceita
  movimento ortogonal adjacente; pisar em mina perde; chegar à última
  linha vence; desistir perde.
  *Testes:*
  `FlashMinesGameTest > taps during flash phase are ignored`,
  `FlashMinesGameTest > only orthogonal adjacent moves are accepted`,
  `FlashMinesGameTest > stepping back onto a visited safe cell is allowed`,
  `FlashMinesGameTest > stepping on a mine loses`,
  `FlashMinesGameTest > reaching the bottom row wins`,
  `FlashMinesGameTest > giving up loses`.
- **AC-3** — Métricas: `Lado`, `Passos`, `Minas`.
  *Testes:* `FlashMinesGameTest > record carries side steps and mines`.
- **AC-4** — Tela: `GridBoard` que mostra minas durante o tempo do
  relógio, esconde após o flash, destaca posição atual e trilha
  percorrida, e revela todas as minas ao perder.
  *Testes:*
  `FlashMinesScreenTest > mines hide after the flash duration`,
  `FlashMinesScreenTest > tapping an adjacent safe cell moves the player`,
  `FlashMinesScreenTest > stepping on a mine reveals all mines`.
- **AC-5** — Ícone `ic_game_flash_mines.xml`
  ([[ADR-T21-1 Every game has its own icon]]): bordô-magenta `#880E4F`,
  raio sobre trilha pontilhada desviando de uma mina. Cor e desenho
  podem mudar no spec, desde que não repitam os de outro jogo e o branco
  tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-6** — O jogo está instalado: aparece na Home, em Memória.
  *Testes:* `MainActivityTest > main activity lists flash mines under memory`.

## Out of scope

- Movimento diagonal ou marcação de bandeiras.
- Múltiplas rodadas na mesma partida.

## Files owned

- `core/src/main/kotlin/**/games/flashmines/**` e testes
- `app/src/main/kotlin/**/ui/games/flashmines/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_flash_mines.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir
- `docs/Home.md`: status da task T38

## Subtasks (one commit each)

- [x] spec — `docs(T38): specify flash mines acceptance criteria`
- [x] tests — `test(T38): add failing tests for flash mines`
- [x] models — `feat(T38): add flash mines types`
- [x] behaviour — `feat(T38): implement flash mines`
- [x] quality — `chore(T38): pass check`
- [x] docs — `docs(T38): record flash mines log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N31).
- 2026-12-14 — TEST REPAIR: `FlashMinesGameTest > record carries side steps and mines`, chamava `clock.advanceBy(...)` em vez de `clock.advance(...)` da API de `FakeClock`, conforme contrato existente do módulo `:core`.
- 2026-12-14 — Implementados `FlashMinesRules` (adjacência ortogonal e caminho mínimo por BFS), `FlashMinesGame` (gerador por seed com até 256 tentativas verificadas por BFS, regras de jogada e métricas `Lado`, `Passos`, `Minas`), `FlashMinesScreen` (`FlashHost` + `GridBoard` com fase de memorização, trilha visitada e revelação das minas ao perder) e `flashMinesReveal` (`ADR-T10-1`).
- 2026-12-14 — `./gradlew check` e `./gradlew koverVerify` verdes (`:core` em 100% e `:app` em 98,19% de cobertura de linhas, mantendo limiar 98 em `app/build.gradle.kts`).
- 2026-12-14 — PENDENTE (testes instrumentados no aparelho): `./gradlew connectedDebugAndroidTest` (não roda no sandbox sem aparelho conectado).
- 2026-12-14 — Manual checks: visibilidade do relâmpago das minas, contraste da trilha percorrida e aparência do ícone `ic_game_flash_mines` na Home.
- 2026-12-14 — O dono pediu a integração das tasks do batch: status `done`,
  integrada na `main`. As checagens manuais acima continuam abertas para
  o dono conferir no celular.
