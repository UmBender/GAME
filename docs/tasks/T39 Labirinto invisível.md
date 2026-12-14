---
id: T39
title: Labirinto invisível
status: ready
wave: 5
branch: task/T39-blind-maze
depends_on: ["[[T04 Fases de exibição e recordação]]", "[[T05 Grade e tabuleiro comum]]", "[[T22 Opções de partida]]"]
adrs: []
feature:
tutorial:
tags: [task, game, memory]
---

# T39 Labirinto invisível

## Goal

Um labirinto perfeito aparece inteiro por alguns segundos e depois suas
paredes somem. O jogador guia o marcador da entrada até a saída de
memória; bater numa parede oculta a revela e conta um erro. Catálogo de
memória (N32 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.blindmaze` e
`dev.game.app.ui.games.blindmaze`. Id `blind_maze`, nome "Labirinto
invisível", em Memória. Usa `GridBoard` (T05) e fases de exibição (T04,
[[ADR-T04-1 Flash phases driven by the injected clock]]).

Opção (T22): `side` (lado do labirinto), valores 5, 6, 7, 8,
**visível**, `fromLevel` = 5, 5, 6, 7, 8 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`):

| Nível | Tempo de exibição (ms) | Limite de batidas (erros) |
|-------|------------------------|---------------------------|
| 1 | 4500 | 5 |
| 2 | 4000 | 4 |
| 3 | 3500 | 3 |
| 4 | 3000 | 2 |
| 5 | 2500 | 1 |

Gerador: constrói um labirinto perfeito (árvore geradora, ex.: busca em
profundidade randomizada) numa grade `side × side` com o `Rng` da seed,
entrada em `(0, 0)` e saída em `(side - 1, side - 1)`. Por ser árvore
geradora, toda casa é alcançável e existe caminho único sem ciclos entre
entrada e saída.

**Sem sorte:** o labirinto inteiro é mostrado antes de as paredes
sumirem, e sempre existe caminho da entrada à saída.

Partida: fase de exibição (paredes visíveis, toques ignorados) → fase de
navegação (paredes ocultas, exceto borda externa e paredes já batidas).
O jogador move tocando uma casa ortogonal adjacente (ou botões
direcionais). Se não houver parede entre a casa atual e a vizinha,
avança; se houver parede, permanece na casa, revela aquela parede e soma
1 erro. Chegar à saída vence; ultrapassar o limite de batidas perde e
revela o labirinto inteiro. "Desistir" é `Lost`.

- **AC-1** — Gerador: labirinto perfeito (conexo e sem ciclos) com
  caminho de `(0, 0)` até `(side - 1, side - 1)`; mesma seed e opções →
  mesmo labirinto. Nível fora de `1..5` é erro.
  *Testes:*
  `BlindMazeGeneratorPropTest > maze connects start to exit for any seed level and side`,
  `BlindMazeGeneratorPropTest > same seed yields same maze for any seed level and side`,
  `BlindMazeGameTest > generate rejects a level outside the game`.
- **AC-2** — Jogadas: toques na exibição são ignorados; mover por
  passagem aberta avança; bater numa parede revela a parede e conta
  erro; exceder o limite de erros perde; chegar à saída vence; desistir
  perde.
  *Testes:*
  `BlindMazeGameTest > moves during flash phase are ignored`,
  `BlindMazeGameTest > moving through open passage advances`,
  `BlindMazeGameTest > hitting a wall reveals it and counts a bump`,
  `BlindMazeGameTest > exceeding bump limit loses`,
  `BlindMazeGameTest > reaching the exit wins`,
  `BlindMazeGameTest > giving up loses`.
- **AC-3** — Métricas: `Lado`, `Passos`, `Batidas`.
  *Testes:* `BlindMazeGameTest > record carries side steps and bumps`.
- **AC-4** — Tela: `GridBoard` com paredes desenhadas na fase de
  exibição, ocultas depois, entrada/saída e posição atual marcadas, e
  contador de batidas restantes.
  *Testes:*
  `BlindMazeScreenTest > walls hide after the flash duration`,
  `BlindMazeScreenTest > tapping an adjacent cell moves or bumps`.
- **AC-5** — Ícone `ic_game_blind_maze.xml`
  ([[ADR-T21-1 Every game has its own icon]]): índigo profundo `#311B92`,
  labirinto simples com paredes tracejadas e ponto de saída. Cor e
  desenho podem mudar no spec, desde que não repitam os de outro jogo e
  o branco tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-6** — O jogo está instalado: aparece na Home, em Memória.
  *Testes:* `MainActivityTest > main activity lists blind maze under memory`.

## Out of scope

- Névoa parcial (lanterna em torno do jogador).
- Labirintos com laços ou portas/chaves.

## Files owned

- `core/src/main/kotlin/**/games/blindmaze/**` e testes
- `app/src/main/kotlin/**/ui/games/blindmaze/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_blind_maze.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [ ] spec — `docs(T39): specify blind maze acceptance criteria`
- [ ] tests — `test(T39): add failing tests for blind maze`
- [ ] models — `feat(T39): add blind maze types`
- [ ] behaviour — `feat(T39): implement blind maze`
- [ ] quality — `chore(T39): pass check`
- [ ] docs — `docs(T39): record blind maze log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N32).
