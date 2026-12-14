---
id: T40
title: Jarras às cegas
status: done
wave: 5
branch: task/T40-blind-jugs
depends_on: ["[[T22 Opções de partida]]"]
adrs: ["[[ADR-T02-1 Game contract and match flow]]", "[[ADR-T10-1 Games reveal text on the result screen]]", "[[ADR-T11-1 Giving up is a game action that loses]]", "[[ADR-T21-1 Every game has its own icon]]", "[[ADR-T22-1 Match options beside the level]]"]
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

Partida: todas as jarras começam vazias (`0`). Ações do jogador
(`BlindJugsAction`):
- `Fill(index: Int)`: enche a jarra `index` até `capacities[index]` e
  incrementa `moves` em 1 (mesmo se já cheia, para não vazar o estado pelo
  contador de jogadas);
- `Empty(index: Int)`: esvazia a jarra `index` para `0` e incrementa
  `moves` em 1 (mesmo se já vazia);
- `Pour(from: Int, to: Int)`: se `from == to`, é no-op (não altera volumes
  nem `moves`); caso contrário, despeja da jarra `from` para `to` até
  `from` esvaziar ou `to` encher e incrementa `moves` em 1;
- `Declare(index: Int)`: declara que a jarra `index` contém exatamente
  `target` (não incrementa `moves`);
- `GiveUp`: desiste (`Outcome.Lost`, [[ADR-T11-1 Giving up is a game action that loses]]).

Índices fora de `capacities.indices` lançam `IllegalArgumentException`.
Ações recebidas quando `outcome(state) != Outcome.Playing` são ignoradas.

Durante a partida (`!state.volumesRevealed`), a tela mostra apenas a
**capacidade** de cada jarra (`Capacidade: X L` e `Volume: ?`), nunca o
volume atual. Ao chamar `Declare(index)`: se `volumes[index] == target`,
vence (`Outcome.Won`); caso contrário, perde (`Outcome.Lost`) e marca
`volumesRevealed = true` para mostrar os volumes reais (`Volume: V L`) na
tela da partida. Exceder o limite de jogadas (`moves > moveLimit`) ou
desistir (`GiveUp`) também perde e marca `volumesRevealed = true`. Na tela
de resultado, `PlayableGame.reveal` exibe o alvo e a menor sequência de
passos obtida pelo BFS a partir dos parâmetros
([[ADR-T10-1 Games reveal text on the result screen]]).

Na interface (`BlindJugsScreen`): tocar numa jarra a seleciona (tocar na
mesma jarra desmarca; tocar em outra jarra executa `Pour(selecionada, outra)`
e limpa a seleção). Os botões "Encher", "Esvaziar" e "Declarar alvo"
atuam sobre a jarra selecionada ("Encher" e "Esvaziar" mantêm a seleção
para facilitar despejar em seguida). "Desistir" fica sempre disponível
enquanto a partida estiver em andamento.

Tipos e assinaturas principais:
- `core`: `BlindJugsStep` (`Fill`, `Empty`, `Pour`), `BlindJugsAction`
  (`Fill`, `Empty`, `Pour`, `Declare`, `GiveUp`), `BlindJugsParams`,
  `BlindJugsState` (com `volumes`, `capacities`, `target`, `minMoves`,
  `moveLimit`, `moves`, `declaredJug`, `gaveUp`, `volumesRevealed`),
  `BlindJugsRules` (`fill`, `empty`, `pour`, `reachableTargets`,
  `shortestPath`), `BlindJugsGame`.
- `app`: `blindJugsPlayable`, `BlindJugsScreen`, `ic_game_blind_jugs.xml`.

- **AC-1** — Gerador: capacidades válidas (`3..12`, distintas), alvo
  alcançável pelo BFS no intervalo de passos mínimos do nível (diferente
  de `0` e das capacidades); mesma seed → mesmo problema. Nível fora de
  `1..5` é erro.
  *Testes:*
  `BlindJugsGeneratorPropTest > target is reachable within level bounds for any seed and level`,
  `BlindJugsGeneratorPropTest > same seed yields same puzzle for any seed and level`,
  `BlindJugsGeneratorPropTest > canonical bfs path solves puzzle for any seed and level`,
  `BlindJugsGameTest > generate rejects a level outside the game`.
- **AC-2** — Regras de despejo: tabela de casos para `Fill`, `Empty` e
  `Pour` (transbordo parcial, esvaziamento total, jarra já cheia/vazia,
  despejar na mesma jarra).
  *Testes:* `BlindJugsRulesTest > fill empty and pour update volumes accurately`.
- **AC-3** — Jogo: `Declare` na jarra com o alvo vence; `Declare` com
  volume errado perde e revela os volumes; exceder limite de jogadas
  perde e revela os volumes; desistir perde e revela os volumes;
  despejar na mesma jarra é no-op.
  *Testes:*
  `BlindJugsGameTest > declaring the jug with target volume wins`,
  `BlindJugsGameTest > declaring a wrong jug loses and reveals volumes`,
  `BlindJugsGameTest > exceeding move limit loses`,
  `BlindJugsGameTest > giving up loses`,
  `BlindJugsGameTest > pouring a jug into itself is a no-op`.
- **AC-4** — Métricas: `Alvo`, `Jogadas`, `Mínimo`.
  *Testes:* `BlindJugsGameTest > record carries target moves and minimum`.
- **AC-5** — Tela: mostra o alvo, as jarras com sua capacidade (sem
  revelar o volume atual), seleção de jarra para encher, esvaziar,
  despejar em outra ou declarar alvo, além de "Desistir", e revela os
  volumes reais ao perder por declaração errada ou desistência.
  *Testes:*
  `BlindJugsScreenTest > jugs hide current volume during play`,
  `BlindJugsScreenTest > filling pouring and declaring finishes the match`,
  `BlindJugsScreenTest > wrong declare and give up lose and reveal actual volumes`,
  `BlindJugsScreenTest > reveal shows target and shortest bfs solution`.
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

- [x] spec — `docs(T40): specify blind jugs acceptance criteria`
- [x] tests — `test(T40): add failing tests for blind jugs`
- [x] models — `feat(T40): add blind jugs types`
- [x] behaviour — `feat(T40): implement blind jugs`
- [x] quality — `chore(T40): pass check`
- [x] docs — `docs(T40): record blind jugs log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N33).
- 2026-12-14 — DECISÃO PENDENTE DO DONO: `PlayableGame.reveal` ([[ADR-T10-1 Games reveal text on the result screen]]) recebe apenas `params` (não o estado final da partida nem `PlayableGame.kt` é dono da T40). Opções: (a) manter `PlayableGame` e revelar os volumes reais na `BlindJugsScreen` quando `volumesRevealed = true` (derrota/desistência), enquanto `PlayableGame.reveal` mostra o alvo e a menor solução BFS na tela de resultado; (b) alterar `PlayableGame`/`MatchRecord` em ADR futuro para persistir os volumes finais no resultado. Escolhida (a) por ser conservadora e respeitar `ADR-T10-1` e `Files owned`.
- 2026-12-14 — TEST REPAIR: `BlindJugsGeneratorPropTest > target is reachable within level bounds for any seed and level`, corrigida chamada sem ponto (`shouldNotBeIn`) para asserções Kotest `shouldNotBe 0` e `shouldNotContain params.target`, mantendo AC-1 inalterado.
- 2026-12-14 — Implementados `BlindJugsRules` (transições `fill`, `empty`, `pour` e BFS único para `reachableTargets` e `shortestPath`), `BlindJugsGame` (gerador determinístico com `Rng`, validação de ações, limite de jogadas, revelação ao perder/desistir e métricas `Alvo`, `Jogadas`, `Mínimo`), `BlindJugsScreen` (cartões com capacidade e `Volume: ?` durante a partida, seleção para encher/esvaziar/despejar/declarar, `Desistir` e revelação de volumes ao perder) e `blindJugsReveal` (`ADR-T10-1`).
- 2026-12-14 — Ajustes de qualidade: `blind_jugs_jug_description` trocado de `"litros"` para `"L"` em `strings.xml` para satisfazer o lint `PluralsCandidate` (com `warningsAsErrors = true`), `@JvmField` em `JUG_COUNT_VALUES` para evitar getter sintético não exercitado no Kover (`:core` em 100%) e simplificação de `JugCard`/`bfs` para o Detekt.
- 2026-12-14 — `./gradlew check` e `./gradlew koverVerify` verdes no commit `99443c0` (`:core` em 100%, `:app` acima de 98%, `ktlintCheck`, `detekt`, `lintDebug`, `assembleDebug`, `batchToolTest`).
- 2026-12-14 — PENDENTE (testes instrumentados no aparelho): `./gradlew connectedDebugAndroidTest` (não roda no sandbox sem aparelho conectado).
- 2026-12-14 — Manual checks: ergonomia da interface de selecionar e despejar jarras, clareza do indicador de volume oculto (`Volume: ?`) e aparência do ícone `ic_game_blind_jugs` na Home.
- 2026-12-14 — O dono pediu a integração das tasks do batch: status `done`,
  integrada na `main`. A decisão pendente e as checagens manuais acima
  continuam abertas para o dono conferir no celular.
