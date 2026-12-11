---
id: T29
title: Robôs deslizantes
status: done
wave: 4
branch: task/T29-sliding-robots
depends_on: ["[[T22 Opções de partida]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T29 Robôs deslizantes

## Goal

Um tabuleiro 8 × 8 com paredes e alguns robôs. Um robô escolhido anda em
linha reta até bater numa parede, na borda ou em outro robô. O jogador
leva o robô-alvo até a casa marcada, de preferência no menor número de
movimentos. É busca num espaço de estados. Catálogo lógico-matemático,
categoria F (N25 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.robots` e `dev.game.app.ui.games.robots`. Id
`sliding_robots`, nome "Robôs deslizantes", em Lógica.

Sem opções: o tabuleiro tem tamanho fixo, e a dificuldade é o par.

Tabela de níveis (`maxLevel = 5`):

| Nível | Robôs | Par (mínimo de movimentos) |
|-------|-------|----------------------------|
| 1 | 1 | 2–3 |
| 2 | 2 | 3–4 |
| 3 | 2 | 5–6 |
| 4 | 3 | 5–6 |
| 5 | 3 | 7–8 |

Gerador, com o `Rng` da seed: sorteia paredes (segmentos entre casas,
cerca de 12 % das bordas internas, mais alguns "cantos" em L) e as
posições dos robôs. Faz uma busca em largura sobre o estado de **todos**
os robôs (qualquer robô se move, e um robô parado serve de anteparo). O
alvo é uma casa sorteada entre as que o robô-alvo alcança com mínimo
dentro da faixa do par. Se nenhuma casa cair na faixa, sorteia o
tabuleiro de novo. O par fica nos parâmetros.

**Sem sorte:** o alvo é sempre alcançável, e o par é o mínimo exato, que
o gerador conhece.

Jogada: tocar um robô e depois uma direção (ou deslizar o dedo sobre o
robô). Um movimento que não desloca o robô não conta. "Desfazer" volta um
movimento, mas a contagem total continua (métrica `Movimentos`).
"Recomeçar" volta ao início. Vence quando o robô-alvo para no alvo.
Resultado: "no par" quando os movimentos do caminho final igualam o par.
"Desistir" é `Lost` e mostra uma solução mínima.

- **AC-1** — Movimento: tabela (robô para antes da parede, antes de outro
  robô e na borda; robô encostado não se move).
  *Testes:* `RobotsRulesTest > robot slides until a wall`,
  `RobotsRulesTest > robot stops next to another robot`,
  `RobotsRulesTest > robot stops at the edge`,
  `RobotsRulesTest > blocked move does not count`.
- **AC-2** — Busca: num tabuleiro feito à mão, o mínimo da busca é o
  conhecido (incluindo um caso que exige mover outro robô antes).
  *Testes:* `RobotsSolverTest > solver finds the minimum on known boards`,
  `RobotsSolverTest > solver uses a helper robot when needed`.
- **AC-3** — Gerador: robôs pelo nível; par dentro da faixa e igual ao
  mínimo da busca; a solução guardada leva o robô-alvo ao alvo com par
  movimentos; mesma seed → mesmo tabuleiro. Nível fora de `1..5` é erro.
  *Testes:*
  `RobotsGeneratorPropTest > par is the minimum and fits the level for any seed and level`,
  `RobotsGeneratorPropTest > stored solution reaches the target for any seed and level`,
  `RobotsGeneratorPropTest > same seed yields same board for any seed and level`,
  `RobotsGameTest > generate rejects a level outside the game`.
- **AC-4** — Jogo: chegar ao alvo vence; desfazer e recomeçar voltam o
  estado e mantêm a contagem total; desistir perde; ação depois do fim é
  erro.
  *Testes:* `RobotsGameTest > target robot on target wins`,
  `RobotsGameTest > undo keeps the total move count`,
  `RobotsGameTest > giving up loses`,
  `RobotsGameTest > action after the end is rejected`.
- **AC-5** — Métricas: `Movimentos` (total), `Caminho` (movimentos do
  caminho final), `Par`.
  *Testes:* `RobotsGameTest > record carries moves path and par`.
- **AC-6** — Tela: grade com paredes grossas, robôs coloridos (o alvo com
  a mesma cor da casa-alvo), setas de direção para o robô selecionado e
  "Movimentos: 3 / par 4".
  *Testes:* `RobotsScreenTest > selecting a robot and a direction moves it`,
  `RobotsScreenTest > reaching the target wins`,
  `RobotsScreenTest > swiping a robot moves it`,
  `RobotsScreenTest > undo and restart move the robot back`,
  `RobotsScreenTest > give up loses the match`,
  `RobotsScreenTest > reveal lists a minimal solution`,
  `RobotsBoardViewTest > walls are drawn between the cells`,
  `RobotsBoardViewTest > a swipe moves the robot along the axis of the finger`.
- **AC-7** — Ícone `ic_game_sliding_robots.xml`
  ([[ADR-T21-1 Every game has its own icon]]): oliva `#556B2F`, um robô
  simples com uma seta de deslize até uma parede. Cor e desenho podem
  mudar no spec, desde que não repitam os de outro jogo e o branco tenha
  contraste.
  *Testes:* `GameIconsTest`.
- **AC-8** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists sliding robots under logic`.

### Contrato

`core` (`dev.game.core.games.robots`; reusa `grid.Cell`):

- `enum Direction { UP, DOWN, LEFT, RIGHT }`
- `RobotsBoard(side, wallsRight: Set<Cell>, wallsBelow: Set<Cell>)`: parede
  à direita ou abaixo da casa.
- `RobotMove(robot: Int, direction)`. O robô **0** é o robô-alvo.
- `RobotsRules.slide(board, robots, robot, direction): Cell`.
- `RobotsSolver.solve(board, robots, target, maxMoves): List<RobotMove>?`
  (mínimo; `null` se não há solução em `maxMoves`) e
  `reachable(board, robots, maxMoves): Map<Cell, List<RobotMove>>`.
- `RobotsGame : Game<RobotsParams, RobotsState, RobotsAction>`;
  `RobotsGame.levelFor(level): RobotsLevel(robots, par: IntRange)`.
- `RobotsParams(level, seed, board, robots, target, par, solution)`.
- `RobotsState(board, start, target, par, robots, history, moves, gaveUp)`.
- `RobotsAction`: `Move(robot, direction)`, `Undo`, `Restart`, `GiveUp`.
  Movimento bloqueado e "Desfazer" sem histórico não mudam o estado.

Paredes sorteadas: 13 segmentos distintos mais 4 cantos em L (de 13 a 21
paredes no total). O alvo nunca é uma casa ocupada no início.

Tela (`robotsPlayable`, `RobotsScreen`): cada casa tem a `stateDescription`
"Vazia", "Alvo", "Robô <cor>" (+ ", alvo" sobre o alvo, + ", selecionado"),
com cores vermelho (robô 0), azul e verde. Setas com `contentDescription`
"Mover para cima", "Mover para baixo", "Mover para a esquerda" e "Mover para
a direita", desabilitadas sem robô selecionado; a seleção continua depois do
movimento. Botões "Desfazer", "Recomeçar" e "Desistir". A tela de resultado
revela "Uma solução mínima:" e uma linha por movimento
("1. Azul para cima").

## Out of scope

- Tabuleiro 16 × 16 e vários alvos por partida.
- A variante de memória ("mental", M da primeira leva).

## Files owned

- `core/src/main/kotlin/**/games/robots/**` e testes
- `app/src/main/kotlin/**/ui/games/robots/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_sliding_robots.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [x] spec — `docs(T29): specify sliding robots acceptance criteria`
- [x] tests — `test(T29): add failing tests for sliding robots`
- [x] models — `feat(T29): add sliding robots types`
- [x] behaviour — `feat(T29): implement sliding robots`
- [x] quality — `chore(T29): pass check`
- [x] docs — `docs(T29): record sliding robots log`

## Log

- 2026-12-10 — Aceita pelo dono em [[Segunda leva de jogos]] (N25).
  Busca sobre 3 robôs num 8 × 8: até 64³ estados. O teste de propriedade
  precisa caber no tempo do `check`; se não couber, o spec reduz as
  paredes ou os robôs do nível, nunca as iterações.
- 2026-12-10 — DECISÃO PENDENTE DO DONO: o texto "no par" no resultado. A
  tela de resultado é comum, mostra só métricas e a revelação (que não vê
  o estado final). Opções: mudar a tela comum; uma métrica 0/1; ou deixar
  `Caminho` e `Par` lado a lado. Escolhida a última, a mais conservadora
  (não toca arquivos fora da task). Sem ADR novo: desistir segue
  ADR-T11-1 e a revelação, ADR-T10-1.
- 2026-12-10 — Implementada. O gerador fica em `RobotsGenerator`; a busca
  usa vetores planos (um dígito em base 64 por robô). Os testes de
  propriedade levam cerca de 9 s, sem reduzir paredes, robôs ou
  iterações.
- 2026-12-10 — A cobertura do `app` caiu para 96,3 %, porque o desenho das
  paredes não roda no modo gráfico padrão do Robolectric. O
  `RobotsBoardViewTest` (modo nativo) confere os pixels das paredes e o
  gesto nas quatro direções. Cobertura final: `app` 97,66 % (limiar 97),
  `core` 100 % (limiar 100). Nenhum limiar mudou.
- 2026-12-10 — `./gradlew check koverVerify` verde.
- 2026-12-10 — PENDENTE: `./gradlew connectedDebugAndroidTest` (sem
  aparelho no sandbox; a task não criou teste instrumentado).
- 2026-12-10 — *Manual checks* no celular (`./gradlew installDebug`):
  paredes e robôs legíveis no tabuleiro 8 × 8; deslizar o dedo sobre o
  robô; setas e botões cabendo na tela; ícone na Home.
- 2026-12-10 — O dono pediu a integração da onda 4: status `done`,
  integrada na `main`. As decisões pendentes e checagens manuais acima
  continuam abertas para o dono conferir no celular.
- 2026-12-10 — O dono aceitou as escolhas das decisões pendentes acima,
  como implementadas. Decisões pendentes da T29 resolvidas.
