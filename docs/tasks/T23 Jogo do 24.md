---
id: T23
title: Jogo do 24
status: done
wave: 4
branch: task/T23-twenty-four
depends_on: ["[[T22 Opções de partida]]"]
adrs: ["[[ADR-T10-1 Games reveal text on the result screen]]", "[[ADR-T15-1 Timed games read the match clock]]", "[[ADR-T22-1 Match options beside the level]]"]
feature:
tutorial:
tags: [task, game, logic]
---

# T23 Jogo do 24

## Goal

Quatro cartas com números. O jogador combina duas por vez com + − × ÷, e
o resultado vira uma carta nova, até sobrar uma. Vence a rodada quem
chega a 24. Uma partida tem várias rodadas. Catálogo lógico-matemático,
categoria A (N10 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.twentyfour` e
`dev.game.app.ui.games.twentyfour`. Id `twenty_four`, nome na Home
"Jogo do 24", em Lógica.

Aritmética com **frações exatas** (numerador e denominador inteiros,
sempre reduzidos), para que `8 ÷ (3 − 8 ÷ 3) = 24` funcione. Divisão por
zero é uma jogada recusada, que não muda o estado.

Tabela de níveis (`maxLevel = 5`):

| Nível | Números | Exigência sobre as soluções |
|-------|---------|-----------------------------|
| 1 | 1–6 | existe solução só com + − × |
| 2 | 1–9 | existe solução só com + − × |
| 3 | 1–9 | existe solução (qualquer operação) |
| 4 | 1–13 | existe solução |
| 5 | 1–13 | existe solução, e **toda** solução passa por uma fração não inteira |

Opção (T22): `rounds` (rodadas por partida), valores 5, 10, 15,
**visível**, `fromLevel` = 5 em todos os níveis.

A rodada `i` (contando de 0) vem de uma seed derivada da seed da partida e
de `i`. O gerador sorteia 4 números da faixa e confirma por força bruta
(todas as ordens e operações) a exigência do nível. Se não cumpre, sorteia
de novo com o mesmo `Rng`.

**Sem sorte:** toda rodada tem solução, então o jogador sempre pode
chegar a 24.

Jogada: tocar uma carta, um operador e outra carta. As duas somem e a
carta do resultado aparece. "Desfazer" volta uma jogada, e "Recomeçar"
volta às 4 cartas. Quando sobra uma carta: se for 24, a rodada é acertada
e a próxima começa. Se não for, a carta fica marcada como errada até o
jogador desfazer ou recomeçar. "Pular" passa a rodada como não resolvida.
"Desistir" termina a partida em `Lost`
([[ADR-T11-1 Giving up is a game action that loses]]).

Fim: depois da última rodada. Vence com acertos ≥ 80 % das rodadas
(arredondado para cima: 4 de 5, 8 de 10, 12 de 15). Na tela de resultado
([[ADR-T10-1 Games reveal text on the result screen]]), cada rodada
pulada mostra uma solução. O `reveal` só recebe os parâmetros da partida,
então o texto lista uma solução de **todas** as rodadas ("Rodada 2: …"),
o que inclui as puladas. A tela de resultado passa a rolar, para os botões
continuarem alcançáveis com 15 linhas.

### Tipos e assinaturas

Em `core/games/twentyfour`:

- `Fraction(numerator: Long, denominator: Long)`: sempre reduzida, com
  denominador positivo (o construtor recusa o resto); `Fraction.of(n, d = 1)`
  reduz; `+`, `-`, `*`; `dividedBy(other): Fraction?` (`null` se `other` é
  zero); `isInteger`; texto `8/3` ou `6`.
- `Operator`: `ADD "+"`, `SUBTRACT "−"`, `MULTIPLY "×"`, `DIVIDE "÷"`.
- `Combination(first, operator, second)`: índices de duas cartas.
  `combine(cards, combination): List<Fraction>?`: o resultado fica no lugar
  da primeira carta e a segunda sai; `null` na divisão por zero; índices
  iguais ou fora da lista são erro.
- `TwentyFourSolver.solve(numbers, operators = todos, integersOnly = false):
  List<Combination>?` e `TwentyFourSolver.expression(numbers, steps)`, com
  parênteses em toda subconta menos a de fora: `8 ÷ (3 − (8 ÷ 3))`.
- `SolutionRule` (`WITHOUT_DIVISION`, `ANY`, `ONLY_WITH_FRACTIONS`) e
  `TwentyFourLevel(maxNumber, rule)`.
- `TwentyFourAction`: `Combine(combination, atMillis)`, `Undo`, `Restart`,
  `Skip(atMillis)`, `GiveUp`. `atMillis` conta do início da partida
  (ADR-T15-1).
- `TwentyFourState`, `TwentyFourParams(level, seed, rounds)` e
  `TwentyFourGame` (`ROUNDS = "rounds"`, `levelFor(level)`,
  `roundAt(level, seed, round): List<Int>`).

O sorteio tem um limite de 10 000 tentativas por rodada; estourar é erro.

Em `app/ui/games/twentyfour`: `twentyFourPlayable` e
`TwentyFourScreen(state, onAction)`. Cada carta tem a descrição "Carta N"
(de 1), fica `selected` depois do toque e, quando errada, tem o estado
"Errada". Tocar de novo a carta escolhida desfaz a escolha; tocar outra
carta sem operador escolhe a outra.

- **AC-1** — Gerador por nível, pela tabela: 4 números na faixa; a
  exigência do nível vale; mesma seed e rodada → mesmos números. Nível fora
  de `1..5` é erro.
  *Testes:*
  `TwentyFourGeneratorPropTest > numbers fit the level range for any seed level and round`,
  `TwentyFourGeneratorPropTest > every round has a solution meeting the level rule for any seed level and round`,
  `TwentyFourGeneratorPropTest > same seed yields same round for any seed level and round`,
  `TwentyFourGeneratorPropTest > the canonical solution solves the round in the game`,
  `TwentyFourGameTest > generate rejects a level outside the game`.
- **AC-2** — Resolvedor e frações: o resolvedor acha uma solução quando há
  e diz que não há quando não há (tabela: `1 1 1 1` sem solução; `3 3 8 8`
  só com fração; `4 6 1 1`, `12 12 1 1` com solução inteira). A aritmética
  reduz frações e recusa a divisão por zero.
  *Testes:* `TwentyFourSolverTest > solver finds or rules out a solution`,
  `FractionTest > fractions stay reduced through every operation`,
  `FractionTest > dividing by zero is refused`,
  `TwentyFourSolverTest > expression brackets every inner operation`.
- **AC-3** — Jogadas: combinar duas cartas troca as duas pelo resultado;
  desfazer e recomeçar voltam o estado; última carta igual a 24 acerta e
  passa de rodada; diferente de 24 fica marcada errada; pular conta a
  rodada como não resolvida; desistir perde; ação depois do fim é erro.
  *Testes:* `TwentyFourGameTest > combining two cards leaves their result`,
  `TwentyFourGameTest > undo and restart bring cards back`,
  `TwentyFourGameTest > last card of twenty four solves the round`,
  `TwentyFourGameTest > last card not twenty four is marked wrong`,
  `TwentyFourGameTest > skip moves on unsolved`,
  `TwentyFourGameTest > giving up loses`,
  `TwentyFourGameTest > action after the end is rejected`,
  `TwentyFourGameTest > dividing by zero leaves the state unchanged`.
- **AC-4** — Fim e opção: a partida tem `rounds` rodadas; vence com
  acertos ≥ 80 % (para cima).
  *Testes:* `TwentyFourGameTest > rounds option sets the number of rounds`,
  `TwentyFourGameTest > solving eighty percent wins`,
  `TwentyFourGameTest > solving fewer loses`.
- **AC-5** — Métricas: `Acertos`, `Pulos`, `Média (ms)` (tempo médio por
  rodada acertada).
  *Testes:* `TwentyFourGameTest > record carries solved skipped and mean time`.
- **AC-6** — Tela: as cartas em linha (fração mostrada como `8/3`), os
  quatro operadores, os botões "Desfazer", "Recomeçar", "Pular" e
  "Desistir", e o contador "Rodada 3 / 5".
  *Testes:* `TwentyFourScreenTest > tapping card operator card combines them`,
  `TwentyFourScreenTest > reaching twenty four starts the next round`,
  `TwentyFourScreenTest > wrong last card is marked until undone`,
  `TwentyFourScreenTest > reveal lists a solution for every round`,
  `TwentyFourScreenTest > result buttons are reachable below a long reveal`.
- **AC-7** — Ícone `ic_game_twenty_four.xml`
  ([[ADR-T21-1 Every game has its own icon]]): cinza-azulado `#37474F`,
  quatro cartas em leque com "24" no centro. Cor e desenho podem mudar no
  spec, desde que não repitam os de outro jogo e o branco tenha contraste.
  *Testes:* `GameIconsTest` (o jogo entra em `installedGames`).
- **AC-8** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists twenty four under logic`.

## Out of scope

- O alvo com seis números (N17), que pode reusar o resolvedor depois.
- Dica durante a rodada.

## Files owned

- `core/src/main/kotlin/**/games/twentyfour/**` e testes
- `app/src/main/kotlin/**/ui/games/twentyfour/**` e testes
- registro em `GameRegistry` e em `app/src/main/kotlin/dev/game/app/MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_twenty_four.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/src/main/kotlin/dev/game/app/ui/result/ResultScreen.kt`: só a
  rolagem da coluna
- `app/build.gradle.kts` e `core/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [x] spec — `docs(T23): specify twenty four acceptance criteria`
- [x] tests — `test(T23): add failing tests for twenty four`
- [x] models — `feat(T23): add twenty four types`
- [x] behaviour — `feat(T23): implement twenty four`
- [x] quality — `chore(T23): pass check`
- [x] docs — `docs(T23): record twenty four log`

## Log

- 2026-12-10 — Aceita pelo dono em [[Segunda leva de jogos]] (N10).
- 2026-12-10 — DECISÃO PENDENTE DO DONO: o spec pede, no resultado, uma
  solução de cada rodada pulada, mas o `reveal` (ADR-T10-1) só recebe os
  parâmetros e não sabe o que foi pulado. Opções: (a) listar a solução de
  todas as rodadas; (b) pôr as rodadas puladas nas métricas; (c) mudar o
  `PlayableGame`/`MatchRecord`. Escolhida (a): não muda contratos nem o
  formato gravado.
- 2026-12-10 — `ResultScreen.kt` entrou em *Files owned*: com até 15 linhas
  de solução a tela precisa rolar para os botões não sumirem.
- 2026-12-10 — Implementada. `+` e `×` são buscados numa ordem só, e o
  veredito do nível é memorizado por conjunto ordenado de números: sem isso
  o sorteio do nível 5 (poucas mãos exigem fração) levava minutos nos testes
  de propriedade. A sequência de sorteios e o limite de 10 000 não mudam.
- 2026-12-10 — `./gradlew check koverVerify` verde. Cobertura: `core` 100 %,
  `app` 97,56 % (limiar 97, mantido). Nenhum ADR novo.
- 2026-12-10 — PENDENTE: `./gradlew connectedDebugAndroidTest` (sem aparelho
  no batch; a task não adiciona teste instrumentado).
- 2026-12-10 — *Manual checks*, com o app instalado no celular: aparência
  das cartas, dos operadores e do ícone; no nível 5, se a troca de rodada e
  a tela de resultado com 15 rodadas respondem sem engasgo.
- 2026-12-10 — O dono pediu a integração da onda 4: status `done`,
  integrada na `main`. As decisões pendentes e checagens manuais acima
  continuam abertas para o dono conferir no celular.
- 2026-12-10 — O dono aceitou as escolhas das decisões pendentes acima,
  como implementadas. Decisões pendentes da T23 resolvidas.
