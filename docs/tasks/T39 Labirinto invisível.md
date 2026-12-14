---
id: T39
title: Labirinto invisível
status: done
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
O jogador move tocando uma casa ortogonal adjacente. Toques fora do
tabuleiro lançam erro e toques em casas não adjacentes são ignorados. Se
não houver parede entre a casa atual e a vizinha, avança e soma 1 passo;
se houver parede, permanece na casa, revela aquela parede e soma 1 erro
(mesmo que a parede já tenha sido revelada antes). Chegar à saída
vence; ultrapassar o limite de batidas (`bumps > bumpLimit`) perde e
revela o labirinto inteiro. "Desistir" é `Lost`.

- **AC-1** — Gerador: labirinto perfeito (conexo e sem ciclos, com
  `(side - 1)²` paredes internas) com caminho único de `(0, 0)` até
  `(side - 1, side - 1)`; mesma seed e opções → mesmo labirinto. Nível
  fora de `1..5` é erro.
  *Testes:*
  `BlindMazeGeneratorPropTest > maze connects start to exit for any seed level and side`,
  `BlindMazeGeneratorPropTest > same seed yields same maze for any seed level and side`,
  `BlindMazeGeneratorPropTest > canonical path solves maze for any seed level and side`,
  `BlindMazeGameTest > generate rejects a level outside the game`,
  `BlindMazeGameTest > game is a memory game named blind maze with exposed side option`.
- **AC-2** — Jogadas: toques na exibição são ignorados; mover por
  passagem aberta avança; bater numa parede revela a parede e conta
  erro (inclusive em parede já revelada); toques não adjacentes são
  ignorados e fora do tabuleiro falham; exceder o limite de erros perde;
  chegar à saída vence; desistir perde; ações após o fim são ignoradas.
  *Testes:*
  `BlindMazeGameTest > moves during flash phase are ignored`,
  `BlindMazeGameTest > non adjacent moves are ignored and out of bounds throws`,
  `BlindMazeGameTest > moving through open passage advances`,
  `BlindMazeGameTest > hitting a wall reveals it and counts a bump`,
  `BlindMazeGameTest > hitting an already revealed wall still counts a bump`,
  `BlindMazeGameTest > exceeding bump limit loses`,
  `BlindMazeGameTest > reaching the exit wins`,
  `BlindMazeGameTest > giving up loses`,
  `BlindMazeGameTest > actions after match ends are ignored`.
- **AC-3** — Métricas: `Lado`, `Passos`, `Batidas`.
  *Testes:* `BlindMazeGameTest > record carries side steps and bumps`.
- **AC-4** — Tela: `GridBoard` com paredes desenhadas na fase de
  exibição, ocultas depois (exceto borda externa e paredes já batidas),
  entrada/saída e posição atual marcadas, contador de batidas restantes
  e revelação do labirinto inteiro ao perder.
  *Testes:*
  `BlindMazeScreenTest > walls hide after the flash duration`,
  `BlindMazeScreenTest > tapping an adjacent cell moves or bumps`,
  `BlindMazeScreenTest > exceeding bump limit reveals all walls`.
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
- `docs/Home.md`: status da task T39

## Subtasks (one commit each)

- [x] spec — `docs(T39): specify blind maze acceptance criteria`
- [x] tests — `test(T39): add failing tests for blind maze`
- [x] models — `feat(T39): add blind maze types`
- [x] behaviour — `feat(T39): implement blind maze`
- [x] quality — `chore(T39): pass check`
- [x] docs — `docs(T39): record blind maze log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N32).
- 2026-12-14 — Spec refinado na fase 1: movimento por toque em casa ortogonal adjacente no `GridBoard` (sem D-pad separado), batida em parede já revelada ainda conta erro e perda ao exceder o limite revela o labirinto inteiro (`.batch/plan.md`).
- 2026-12-14 — Implementados `BlindMazeRules` (adjacência ortogonal, consulta de paredes, validação de árvore geradora e caminho mínimo por BFS), `BlindMazeGame` (labirinto perfeito por DFS randomizada com `Rng`, regras de batidas e métricas `Lado`, `Passos`, `Batidas`), `BlindMazeScreen` (`FlashHost` + `GridBoard` com fase de memorização, borda externa, paredes batidas reveladas em destaque e revelação completa ao perder) e `blindMazeReveal` (`ADR-T10-1`).
- 2026-12-14 — `./gradlew check` e `./gradlew koverVerify` verdes (`:core` em 100% e `:app` acima do limiar 98% — 98,03% de linhas no relatório XML — mantendo os limiares atuais). Adicionados dois testes em `BlindMazeScreenTest` (`Desistir` e `reveal`) e um caso desconexo em `BlindMazeGameTest` para cobrir os caminhos da tela e de busca.
- 2026-12-14 — PENDENTE (testes instrumentados no aparelho): `./gradlew connectedDebugAndroidTest` (não roda no sandbox sem aparelho conectado).
- 2026-12-14 — Manual checks: espessura do traço das paredes durante a exibição e após batida, e aparência do ícone `ic_game_blind_maze` na Home.
- 2026-12-14 — O dono pediu a integração das tasks do batch: status `done`,
  integrada na `main`. As checagens manuais acima continuam abertas para
  o dono conferir no celular.
