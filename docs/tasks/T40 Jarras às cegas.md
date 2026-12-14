---
id: T40
title: Jarras às cegas
status: ready
wave: 5
branch: task/T40-blind-jugs
depends_on: ["[[T22 Opções de partida]]"]
adrs: []
feature:
tutorial:
tags: [task, game, memory]
---

# T40 Jarras às cegas

## Goal

Medir exatamente uma quantidade alvo usando duas ou três jarras de
capacidades conhecidas (encher, esvaziar, despejar de uma na outra),
sem ver quanto há em cada jarra: o jogador acompanha os níveis de
cabeça e declara quando atingiu o alvo. Junta memória de trabalho e
aritmética. Catálogo de memória (N33 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.blindjugs` e
`dev.game.app.ui.games.blindjugs`. Id `blind_jugs`, nome "Jarras às
cegas", em Memória.

Sem opções visíveis. Declara opção oculta `jugCount` (número de jarras),
valores 2 e 3, `fromLevel` = 2, 2, 2, 3, 3 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`):

| Nível | Jarras | Passos mínimos do alvo (BFS) | Limite de jogadas |
|-------|--------|------------------------------|-------------------|
| 1 | 2 | 2..3 | mínimo + 4 |
| 2 | 2 | 4..5 | mínimo + 4 |
| 3 | 2 | 6..7 | mínimo + 4 |
| 4 | 3 | 4..5 | mínimo + 5 |
| 5 | 3 | 6..8 | mínimo + 5 |

Gerador: sorteia capacidades distintas (entre 3 e 12, com MDC apropriado)
com o `Rng` da seed, roda BFS a partir do estado todas-vazias para achar
todos os volumes alcançáveis e sua distância mínima em passos, e sorteia
um alvo cuja distância mínima caia na faixa do nível (diferente de 0 e
das capacidades individuais).

**Sem sorte:** todas as operações são determinísticas e o gerador prova
por BFS que o alvo é alcançável dentro do limite de jogadas.

Partida: todas as jarras começam vazias (`0`). Ações do jogador:
- `Fill(i)`: enche a jarra `i` até a capacidade;
- `Empty(i)`: esvazia a jarra `i`;
- `Pour(from, to)`: despeja da jarra `from` para `to` até `from` esvaziar
  ou `to` encher;
- `Declare(i)`: declara que a jarra `i` contém exatamente o alvo;
- `GiveUp`: desiste (`Lost`).

Durante a partida, a tela mostra apenas a **capacidade** de cada jarra,
nunca o volume atual. Ao chamar `Declare(i)`: se o volume real da jarra
`i` for igual ao alvo, vence; caso contrário, perde e revela os volumes
reais ([[ADR-T10-1 Games reveal text on the result screen]]). Estourar o
limite de jogadas também perde.

- **AC-1** — Gerador: capacidades válidas, alvo alcançável pelo BFS no
  intervalo de passos mínimos do nível; mesma seed → mesmo problema.
  Nível fora de `1..5` é erro.
  *Testes:*
  `BlindJugsGeneratorPropTest > target is reachable within level bounds for any seed and level`,
  `BlindJugsGeneratorPropTest > same seed yields same puzzle for any seed and level`,
  `BlindJugsGameTest > generate rejects a level outside the game`.
- **AC-2** — Regras de despejo: tabela de casos para `Fill`, `Empty` e
  `Pour` (transbordo parcial, esvaziamento total, jarra já cheia/vazia).
  *Testes:* `BlindJugsRulesTest > fill empty and pour update volumes accurately`.
- **AC-3** — Jogo: `Declare` na jarra com o alvo vence; `Declare` com
  volume errado perde e revela os volumes; exceder limite de jogadas
  perde; desistir perde.
  *Testes:*
  `BlindJugsGameTest > declaring the jug with target volume wins`,
  `BlindJugsGameTest > declaring a wrong jug loses and reveals volumes`,
  `BlindJugsGameTest > exceeding move limit loses`,
  `BlindJugsGameTest > giving up loses`.
- **AC-4** — Métricas: `Alvo`, `Jogadas`, `Mínimo`.
  *Testes:* `BlindJugsGameTest > record carries target moves and minimum`.
- **AC-5** — Tela: mostra o alvo, as jarras com sua capacidade (sem
  revelar o volume atual), seleção de jarra para encher, esvaziar,
  despejar em outra ou declarar alvo, além de "Desistir".
  *Testes:*
  `BlindJugsScreenTest > jugs hide current volume during play`,
  `BlindJugsScreenTest > filling pouring and declaring finishes the match`.
- **AC-6** — Ícone `ic_game_blind_jugs.xml`
  ([[ADR-T21-1 Every game has its own icon]]): azul-cobalto `#0D47A1`,
  duas jarras despejando uma na outra com um ponto de interrogação. Cor
  e desenho podem mudar no spec, desde que não repitam os de outro jogo
  e o branco tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-7** — O jogo está instalado: aparece na Home, em Memória.
  *Testes:* `MainActivityTest > main activity lists blind jugs under memory`.

## Out of scope

- Mostrar o histórico de operações na tela (revelaria o estado e
  anularia o treino de memória).
- Modo com níveis visíveis.

## Files owned

- `core/src/main/kotlin/**/games/blindjugs/**` e testes
- `app/src/main/kotlin/**/ui/games/blindjugs/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_blind_jugs.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [ ] spec — `docs(T40): specify blind jugs acceptance criteria`
- [ ] tests — `test(T40): add failing tests for blind jugs`
- [ ] models — `feat(T40): add blind jugs types`
- [ ] behaviour — `feat(T40): implement blind jugs`
- [ ] quality — `chore(T40): pass check`
- [ ] docs — `docs(T40): record blind jugs log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N33).
