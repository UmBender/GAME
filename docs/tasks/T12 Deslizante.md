---
id: T12
title: Deslizante
status: done
wave: 3
branch: task/T12-sliding-puzzle
depends_on: ["[[T03 Progressão de nível e histórico]]", "[[T05 Grade e tabuleiro comum]]"]
adrs: ["[[ADR-T05-1 Grid coordinates and board sizing]]", "[[ADR-T11-1 Giving up is a game action that loses]]"]
feature:
tutorial:
tags: [task, game, logic]
---

# T12 Deslizante

## Goal

Peças numeradas numa grade com uma casa vazia; tocar uma peça na mesma
linha ou coluna da vazia desliza a fileira até ela. Objetivo: ordenar
1..n²−1. Catálogo lógico-matemático, categoria F (L5 em
[[Primeira leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.sliding` e `dev.game.app.ui.games.sliding`.
O tabuleiro é um `Grid<Int>` da T05: as peças são `1..n²−1` e `0` é a casa
vazia. Resolvido é a ordem de linha `1, 2, …, n²−1` com a vazia no canto
inferior direito. `Cell(row, col)` começa em 0 no `:core` e a tela diz
"Linha L, coluna C" a partir de 1
([[ADR-T05-1 Grid coordinates and board sizing]]). Desistir segue o molde
da T11: [[ADR-T11-1 Giving up is a game action that loses]].

Tabela de níveis (`maxLevel = 6`):

| Nível | Lado | Movimentos do embaralhamento (`K`) |
|-------|------|------------------------------------|
| 1 | 3 | 10 |
| 2 | 3 | 20 |
| 3 | 4 | 30 |
| 4 | 4 | 50 |
| 5 | 5 | 60 |
| 6 | 5 | 90 |

O gerador parte do tabuleiro resolvido e faz `K` passos da casa vazia, cada
um para uma vizinha ortogonal (`neighbors4`) sorteada com o `Rng` da seed,
sem voltar para a casa de onde ela acabou de sair. O caminho da vazia fica
nos parâmetros (`path`); o estado inicial é o caminho aplicado ao tabuleiro
resolvido. Se o resultado sair resolvido, sorteia o caminho de novo com o
mesmo `Rng`.

**Invariante de solubilidade** (`SlidingRules.isSolvable`): a paridade da
permutação das `n²` casas (a vazia contando como `n²`) é igual à paridade
da distância (linhas + colunas) da vazia até o canto inferior direito. Vale
para todo tabuleiro alcançável a partir do resolvido, porque cada troca da
vazia com uma vizinha muda as duas paridades.

Nome na Home: "Deslizante", em Lógica.

- **AC-1** — Gerador por embaralhamento: lado e `K` pela tabela; o caminho
  tem `K` passos, cada um vizinho ortogonal da posição anterior da vazia
  (o primeiro, do canto inferior direito), e nenhum volta à casa de dois
  passos antes; o tabuleiro tem cada número de `0` a `n²−1` uma vez, vale
  o invariante e nunca começa resolvido; mesma seed → mesmo tabuleiro.
  Nível fora de `1..6` é erro.
  *Testes:*
  `SlidingGeneratorPropTest > path walks the empty cell without undoing a step for any seed and level`,
  `SlidingGeneratorPropTest > board fits the level is solvable and never starts solved for any seed and level`,
  `SlidingGeneratorPropTest > same seed yields same board for any seed and level`,
  `SlidingGameTest > levels go from side three to side five`,
  `SlidingGameTest > generate rejects a level outside the game`.
- **AC-2** — Regras: tocar uma peça na mesma linha ou coluna da vazia
  desliza todas as peças entre elas uma casa na direção da vazia, e a
  vazia vai para a casa tocada; tocar a vazia ou uma peça fora da linha e
  da coluna dela não muda nada. Célula fora da grade é erro. O
  invariante distingue um tabuleiro alcançável de um com duas peças
  trocadas.
  *Testes:*
  `SlidingRulesTest > tap on a neighbor slides one tile`,
  `SlidingRulesTest > tap two cells away slides two tiles`,
  `SlidingRulesTest > tap in the same column slides tiles vertically`,
  `SlidingRulesTest > tap on a diagonal or on the empty cell changes nothing`,
  `SlidingRulesTest > tap outside the board fails`,
  `SlidingRulesTest > solved board is in row order with the empty cell last`,
  `SlidingRulesTest > swapping two tiles breaks solvability`,
  `SlidingRulesPropTest > a slide and the tap back restore the board for any board and cell`,
  `SlidingRulesPropTest > a tap keeps solvability for any board and cell`.
- **AC-3** — Vitória quando ordenado; não há derrota pelas regras, mas a
  ação `GiveUp` (botão "Desistir") termina a partida em `Lost`. Um toque
  que desliza conta 1 movimento, não importa quantas peças andem; um toque
  que não muda nada não conta. Ação depois do fim é erro.
  *Testes:*
  `SlidingGameTest > slide counts one move however many tiles move`,
  `SlidingGameTest > tap that changes nothing does not count`,
  `SlidingGameTest > sorting the board wins`,
  `SlidingGameTest > giving up loses`,
  `SlidingGameTest > action after the end is rejected`.
- **AC-4** — Métricas, com rótulos em português como as da T10, T11 e
  T14: `Lado`, `Movimentos` e `Embaralhamento` (= `K`).
  *Testes:* `SlidingGameTest > record carries moves`.
- **AC-5** — Tela: `GridBoard` com o número de cada peça e a casa vazia
  sem peça (diz "Vazia" ao leitor de tela); acima do tabuleiro, o
  contador "Movimentos: 3" e o botão "Desistir".
  *Testes:* `SlidingScreenTest > tap in row slides tiles`,
  `SlidingScreenTest > sorted board wins`,
  `SlidingScreenTest > give up loses the match`.
- **AC-6** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists sliding puzzle under logic`,
  `HomeFlowTest > appLaunchesOnHome` (instrumentado).

## Out of scope

- Modo toroidal (Loopover) e arrastar.

## Files owned

- `core/src/main/kotlin/**/games/sliding/**` e testes
- `app/src/main/kotlin/**/ui/games/sliding/**` e testes
- registro do jogo em `GameRegistry` e no mapa de telas:
  `app/src/main/kotlin/dev/game/app/MainActivity.kt` (`installedGames`).
- `app/src/main/res/values/strings.xml` — textos da tela.
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`,
  `app/src/androidTest/kotlin/dev/game/app/HomeFlowTest.kt` (AC-6).
- `app/build.gradle.kts` — limiar de cobertura do `:app`, se ela subir.

## Subtasks (one commit each)

- [x] spec — `docs(T12): specify sliding puzzle acceptance criteria`
- [x] tests — `test(T12): add failing tests for sliding puzzle`
- [x] models — `feat(T12): add sliding puzzle types`
- [x] behaviour — `feat(T12): implement sliding puzzle`
- [x] quality — `chore(T12): pass lint and coverage ratchet`
- [x] docs — `docs(T12): record sliding puzzle log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03 e T05 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — Branch `task/T12-sliding-puzzle` sai de
  `task/T07-chimp-test` (branches empilhadas, trabalho sem
  acompanhamento do dono). Usa o `GiveUp` do ADR-T11-1, ainda `proposed`.
- 2026-12-09 — Spec detalhado. **DECISÃO PENDENTE DO DONO:**
  - a tabela de 6 níveis (lado 3, 4 e 5, dois níveis cada; `K` de 10 a
    90);
  - um "movimento" do embaralhamento é um passo da vazia para uma
    vizinha (uma peça), e o jogador pode deslizar várias peças num
    toque; por isso `Embaralhamento` não é um par: dá para resolver com
    menos movimentos;
  - o sorteio se repete inteiro quando o tabuleiro sai resolvido;
  - desistir com um toque, sem confirmação, como na T11;
  - os rótulos das métricas (`Lado`, `Movimentos`, `Embaralhamento`), o
    texto do contador, "Movimentos: 3", e a casa vazia dizendo "Vazia";
  - o nome na Home é o título da task, "Deslizante".
  A nota original não pedia o AC-6 (Home), que entra como nas T07, T10,
  T11, T14 e T15; *Files owned* ganhou os arquivos do registro e dos
  textos. O AC-3 ganhou a desistência e a contagem de movimentos que a
  nota já sugeria; o AC-4 usa rótulos em português no lugar de `side`,
  `moves` e `scramble`.
- 2026-12-09 — **Testes além dos nomeados no spec:**
  `SlidingGameTest > game is a logic game named sliding puzzle` (id,
  nome, categoria e nível máximo),
  `SlidingGameTest > initial board is the path applied to the solved board`
  e o caso de toque na casa vazia e fora da linha em
  `SlidingGameTest > tap that changes nothing does not count`. O
  `record carries moves` também cobre um toque que não conta e a
  desistência. `SlidingScreenTest > sorted board wins` leva a vazia de
  volta pelo caminho do embaralhamento e para de tocar quando a partida
  acaba, porque o caminho pode passar por um tabuleiro ordenado antes do
  fim. As propriedades das regras usam permutações quaisquer (solúveis
  ou não), de lado 2 a 6: o invariante se mantém nos dois casos.
- 2026-12-09 — **Implementação:** o `slide` troca a vazia com a casa
  seguinte na direção do toque até chegar nela, com `Grid.swap`; toque
  fora da linha e da coluna da vazia devolve o mesmo tabuleiro, e o
  `apply` só conta um movimento quando o tabuleiro muda. O invariante
  conta as inversões da ordem de linha (a vazia vale `n²`) e compara a
  paridade com a distância da vazia ao canto inferior direito. O gerador
  anda com a vazia por `neighbors4`, tirando a casa de onde ela acabou
  de sair, e sorteia de novo com o mesmo `Rng` se o tabuleiro sair
  ordenado; o estado inicial é calculado dos parâmetros (`path` sobre o
  tabuleiro resolvido). Na tela, o contador e o botão "Desistir" ficam
  numa linha acima do tabuleiro, como no Apaga-luzes; cada peça é uma
  caixa arredondada em `primaryContainer` com o número, e a casa vazia
  não desenha nada e diz "Vazia" (`stateDescription`), que o nó da
  célula junta a "Linha L, coluna C". Todos os arquivos tocados estão em
  *Files owned*. Nenhum bug achado.
- 2026-12-09 — **Qualidade:** detekt e ktlint pediram quebra de linha em
  três trechos dos testes novos; só formatação, nenhuma expectativa
  mudou.
- 2026-12-09 — **Cobertura:** o `:app` foi de 96,14% para 96,35%. Fica
  abaixo do próximo limiar inteiro, então o limiar continua em 96% e o
  `app/build.gradle.kts` não mudou.
- 2026-12-09 — **Gates:**
  - `./gradlew check`: verde no último commit. 315 testes: core 234
    (incluindo 48 de propriedade), app 81 (Robolectric).
  - `./gradlew koverVerify`: verde. `:core` 100%; `:app` 96,35% (limiar
    96%).
  - `./gradlew :core:test -Pfuzz`: verde, seed `2665465138329478175`.
  - `./gradlew connectedDebugAndroidTest`: **PENDENTE**. Nenhum aparelho
    conectado (`adb devices` vazio), então o `HomeFlowTest` mudado nesta
    task não rodou. Rodar de novo com o dono presente.
- 2026-12-09 — Revisão aprovada pelo dono, que aceitou as decisões
  marcadas como pendentes neste *Log*. Testes instrumentados rodados no aparelho depois da integração (ver o merge da T12). Status `done`, integrada na `main`.
