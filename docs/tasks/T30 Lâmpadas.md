---
id: T30
title: Lâmpadas
status: done
wave: 4
branch: task/T30-lamps
depends_on: ["[[T22 Opções de partida]]"]
adrs: ["[[ADR-T10-1 Games reveal text on the result screen]]"]
feature:
tutorial:
tags: [task, game, logic]
---

# T30 Lâmpadas

## Goal

Grade com paredes pretas, algumas numeradas. O jogador põe lâmpadas nas
casas brancas. Cada lâmpada ilumina sua linha e sua coluna até uma
parede. Vence quando toda casa branca está iluminada, nenhuma lâmpada
ilumina outra e cada parede numerada tem exatamente esse número de
lâmpadas encostadas. Catálogo lógico-matemático, categoria E (N20 em
[[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.lamps` e `dev.game.app.ui.games.lamps`. Id
`lamps`, nome "Lâmpadas", em Lógica.

Opção (T22): `side`, valores 7, 10, 14, **visível**, `fromLevel` = 7, 7,
10, 10, 14 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`): paredes ≈ 20 % das casas em todos os
níveis; fração das paredes que mostram número, 100 %, 80 %, 60 %, 45 %,
30 %. Menos números dá menos pistas.

Gerador, com o `Rng` da seed: sorteia as paredes. Percorre as casas
brancas em ordem sorteada e põe uma lâmpada em cada casa ainda não
iluminada. Essa casa não é vista por nenhuma lâmpada, então nunca há
conflito, e no fim tudo está iluminado. Calcula o número de cada parede
(lâmpadas nas 4 vizinhas) e mostra a fração do nível, sorteada.

**Sem sorte:** o verificador confere as regras, não o gabarito. Toda
solução válida vence.

Toque numa casa branca: vazia → lâmpada → ponto (marca de "sem lâmpada")
→ vazia. Casas iluminadas ficam claras. Lâmpadas que se veem ficam
vermelhas, e parede com lâmpadas a mais também. Vence quando tudo está
válido. "Desistir" é `Lost` e mostra o gabarito.

### Detalhes do contrato

- Paredes: `round(side² / 5)` casas (10, 20 e 39 para os lados 7, 10 e
  14), posições sorteadas. Paredes numeradas:
  `round(paredes × percentual / 100)` pelo percentual do nível (meio
  arredonda para cima).
- Core (`dev.game.core.games.lamps`):
  - `LampsSquare`: `White(mark: LampsMark)` ou `Wall(number: Int?)`;
    `LampsMark`: `EMPTY`, `LAMP`, `DOT`.
  - `LampsState(board: Grid<LampsSquare>, taps, gaveUp)`.
  - `LampsParams(level, seed, answer: Set<Cell>, initialState)`: o
    gabarito são as casas das lâmpadas.
  - `LampsAction`: `Tap(cell)`, `GiveUp`.
  - `LampsRules`: `lamps(board)`, `sight(board, cell)` (casas brancas que
    uma lâmpada em `cell` ilumina, com a própria), `lit(board)`,
    `conflicts(board)` (lâmpadas que veem outra),
    `adjacentLamps(board, cell)`, `overfilled(board)` (paredes com
    lâmpadas a mais), `solved(board)`.
  - `LampsGame`: `levelFor(level): LampsLevel(side, numberedPercent)`,
    `SIDE = "side"`. Tocar numa parede é erro.
- Métricas: `Lâmpadas` é o número de lâmpadas no tabuleiro no fim.
- Tela: descrição de estado de cada casa. Branca: "Vazia", "Vazia,
  iluminada", "Lâmpada", "Lâmpada em conflito", "Ponto", "Ponto,
  iluminado". Parede: "Parede", "Parede 2", "Parede 0, com lâmpadas
  demais". Acima do tabuleiro, "Toques: N" e o botão "Desistir".
- Gabarito: a tela de resultado o mostra pelo `reveal`
  ([[ADR-T10-1 Games reveal text on the result screen]]), como "Uma
  solução (linha: colunas) 1: 2, 5; 3: 1" (linhas e colunas a partir de
  1; linhas sem lâmpada ficam de fora).

- **AC-1** — Gerador: lado da opção; o gabarito ilumina tudo sem
  conflito e bate os números; fração de números do nível; mesma seed e
  opções → mesmo tabuleiro. Nível fora de `1..5` é erro.
  *Testes:*
  `LampsGeneratorPropTest > answer lights every cell without conflict for any seed level and side`,
  `LampsGeneratorPropTest > shown numbers follow the level for any seed level and side`,
  `LampsGeneratorPropTest > same seed yields same puzzle for any seed level and side`,
  `LampsGameTest > generate rejects a level outside the game`.
- **AC-2** — Luz: tabela (lâmpada ilumina até a parede e não atravessa;
  duas lâmpadas na mesma linha sem parede entre elas conflitam; com parede
  entre elas não conflitam).
  *Testes:* `LampsRulesTest > lamp lights its row and column up to walls`,
  `LampsRulesTest > lamps facing each other conflict`.
- **AC-3** — Verificador: aceita o gabarito e outra solução válida
  (construída à mão); rejeita casa escura, conflito e parede com número
  errado.
  *Testes:* `LampsCheckerTest > checker accepts any valid solution`,
  `LampsCheckerTest > checker rejects near misses`.
- **AC-4** — Jogo: o toque cicla vazia → lâmpada → ponto → vazia; tudo
  válido vence; desistir perde; ação depois do fim é erro.
  *Testes:* `LampsGameTest > tap cycles empty lamp and dot`,
  `LampsGameTest > valid lamps win`,
  `LampsGameTest > giving up loses`,
  `LampsGameTest > action after the end is rejected`.
- **AC-5** — Métricas: `Lado`, `Lâmpadas`, `Toques`.
  *Testes:* `LampsGameTest > record carries side lamps and taps`.
- **AC-6** — Tela: `GridBoard` com paredes pretas (número em branco),
  casas iluminadas claras, conflitos em vermelho; o leitor de tela diz o
  estado de cada casa.
  *Testes:* `LampsScreenTest > placing a lamp lights its lines`,
  `LampsScreenTest > solving the grid wins`,
  `LampsScreenTest > screen reader tells each cell state`,
  `LampsScreenTest > giving up loses and the result reveals a solution`.
- **AC-7** — Ícone `ic_game_lamps.xml`
  ([[ADR-T21-1 Every game has its own icon]]): azul-noite `#1A237E`, uma
  lâmpada com raios em cruz entre duas paredes. Cor e desenho podem mudar
  no spec, desde que não repitam os de outro jogo e o branco tenha
  contraste.
  *Testes:* `GameIconsTest`.
- **AC-8** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists lamps under logic`.

## Out of scope

- Paredes simétricas (estética), dica.

## Files owned

- `core/src/main/kotlin/**/games/lamps/**` e testes
- `app/src/main/kotlin/**/ui/games/lamps/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_lamps.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir
- `core/build.gradle.kts`: idem, para o `core`

## Subtasks (one commit each)

- [x] spec — `docs(T30): specify lamps acceptance criteria`
- [x] tests — `test(T30): add failing tests for lamps`
- [x] models — `feat(T30): add lamps types`
- [x] behaviour — `feat(T30): implement lamps`
- [x] quality — `chore(T30): pass check`
- [x] docs — `docs(T30): record lamps log`

## Log

- 2026-12-10 — Aceita pelo dono em [[Segunda leva de jogos]] (N20).
- 2026-12-10 — DECISÃO PENDENTE DO DONO: como mostrar o gabarito ao
  desistir. Opções: texto na tela de resultado (`reveal`, ADR-T10-1) ou
  um tabuleiro resolvido (muda a tela de resultado ou o motor da
  partida). Escolhido o texto: não mexe em código comum. Como os outros
  `reveal`, ele aparece também quando o jogador vence.
- 2026-12-10 — Implementada. `./gradlew check koverVerify` verde;
  cobertura 100 % no `core` e 97,35 % no `app`, limiares mantidos. Sem
  ADR novo.
- 2026-12-10 — Testes instrumentados: PENDENTE (sem aparelho no batch).
  Rodar a tarefa instrumentada do `AGENTS.md` com o celular plugado.
- 2026-12-10 — *Manual checks*, com o app instalado no celular: no lado
  14, conferir se as casas são tocáveis e os números das paredes
  legíveis; conferir as cores (amarela, cinza, vermelha) nos temas claro
  e escuro.
- 2026-12-10 — O dono pediu a integração da onda 4: status `done`,
  integrada na `main`. As decisões pendentes e checagens manuais acima
  continuam abertas para o dono conferir no celular.
- 2026-12-10 — O dono aceitou as escolhas das decisões pendentes acima,
  como implementadas. Decisões pendentes da T30 resolvidas.
