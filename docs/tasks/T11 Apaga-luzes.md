---
id: T11
title: Apaga-luzes
status: done
wave: 3
branch: task/T11-lights-out
depends_on: ["[[T03 Progressão de nível e histórico]]", "[[T05 Grade e tabuleiro comum]]"]
adrs: ["[[ADR-T11-1 Giving up is a game action that loses]]"]
feature:
tutorial:
tags: [task, game, logic]
---

# T11 Apaga-luzes

## Goal

Grade de luzes; tocar uma célula inverte ela e as 4 vizinhas. Objetivo:
apagar todas. É álgebra linear sobre 𝔽₂: tocar duas vezes desfaz e a ordem
não importa. Catálogo lógico-matemático, categoria F (L1 em
[[Primeira leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.lightsout` e `dev.game.app.ui.games.lightsout`.
O tabuleiro é um `Grid<Boolean>` da T05 (`true` = acesa), com
`Cell(row, col)` a partir de 0 no `:core` e "Linha L, coluna C" a partir
de 1 na tela ([[ADR-T05-1 Grid coordinates and board sizing]]). Desistir
é uma ação do jogo que termina em `Lost`:
[[ADR-T11-1 Giving up is a game action that loses]].

Tabela de níveis (`maxLevel = 5`):

| Nível | Lado | Toques do embaralhamento (`K`) |
|-------|------|--------------------------------|
| 1 | 3 | 3 |
| 2 | 4 | 5 |
| 3 | 5 | 7 |
| 4 | 6 | 9 |
| 5 | 7 | 11 |

O gerador sorteia `K` células distintas da grade com o `Rng` da seed
(embaralhamento parcial das células em ordem de linha) e as toca a partir
da grade apagada; se o resultado sair todo apagado, sorteia de novo com o
mesmo `Rng`. Os toques sorteados ficam nos parâmetros (`scramble`). Nome
na Home: "Apaga-luzes", em Lógica.

- **AC-1** — Gerador por embaralhamento: lado e `K` pela tabela; `K`
  células distintas dentro da grade; o tabuleiro nunca começa resolvido;
  tocar de novo as mesmas `K` células resolve; mesma seed → mesmo
  tabuleiro. Nível fora de `1..5` é erro.
  *Testes:*
  `LightsOutGeneratorPropTest > board fits the level and never starts solved for any seed and level`,
  `LightsOutGeneratorPropTest > tapping the scramble again solves the board for any seed and level`,
  `LightsOutGeneratorPropTest > same seed yields same board for any seed and level`,
  `LightsOutGameTest > levels go from side three to side seven`,
  `LightsOutGameTest > generate rejects a level outside the game`.
- **AC-2** — Regras: um toque inverte a célula e as vizinhas ortogonais
  dentro da grade (`neighbors4`); tocar duas vezes a mesma célula volta ao
  estado anterior; a ordem dos toques não muda o resultado. Célula fora da
  grade é erro.
  *Testes:*
  `LightsOutRulesTest > tap on a corner toggles it and two neighbors`,
  `LightsOutRulesTest > tap on an edge toggles it and three neighbors`,
  `LightsOutRulesTest > tap in the center toggles it and four neighbors`,
  `LightsOutRulesTest > tap outside the board fails`,
  `LightsOutRulesTest > all off tells whether every light is off`,
  `LightsOutRulesPropTest > tapping a cell twice restores the board for any board and cell`,
  `LightsOutRulesPropTest > order of taps does not change the board for any board and taps`.
- **AC-3** — Vitória quando tudo apaga; não há derrota pelas regras, mas a
  ação `GiveUp` (botão "Desistir") termina a partida em `Lost`. Ação
  depois do fim é erro.
  *Testes:*
  `LightsOutGameTest > tap toggles the cross and counts`,
  `LightsOutGameTest > turning every light off wins`,
  `LightsOutGameTest > giving up loses`,
  `LightsOutGameTest > action after the end is rejected`.
- **AC-4** — Métricas, com rótulos em português como as da T10 e da T14:
  `Lado`, `Toques` (todos os toques do jogador, repetidos inclusive) e
  `Par` (= `K`).
  *Testes:* `LightsOutGameTest > record carries taps and par`.
- **AC-5** — Tela: `GridBoard` com cada célula acesa (cor primária) ou
  apagada; a célula diz o estado ao leitor de tela ("Acesa"/"Apagada").
  Acima do tabuleiro, o contador "Toques: 2 / par 3" e o botão
  "Desistir".
  *Testes:* `LightsOutScreenTest > tap toggles cross`,
  `LightsOutScreenTest > all off wins`,
  `LightsOutScreenTest > give up loses the match`.
- **AC-6** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists lights out under logic`,
  `HomeFlowTest > appLaunchesOnHome` (instrumentado).

## Out of scope

- Variante com 3 estados (𝔽₃) e solucionador/dica.

## Files owned

- `core/src/main/kotlin/**/games/lightsout/**` e testes
- `app/src/main/kotlin/**/ui/games/lightsout/**` e testes
- registro do jogo em `GameRegistry` e no mapa de telas:
  `app/src/main/kotlin/dev/game/app/MainActivity.kt` (`installedGames`).
- `app/src/main/res/values/strings.xml` — textos da tela.
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`,
  `app/src/androidTest/kotlin/dev/game/app/HomeFlowTest.kt` (AC-6).
- `app/build.gradle.kts` — limiar de cobertura do `:app`, se ela subir.
- `docs/decisions/ADR-T11-1 Giving up is a game action that loses.md`

## Subtasks (one commit each)

- [x] spec — `docs(T11): specify lights out acceptance criteria`
- [x] tests — `test(T11): add failing tests for lights out`
- [x] models — `feat(T11): add lights out types`
- [x] behaviour — `feat(T11): implement lights out`
- [x] quality — `chore(T11): pass lint and coverage ratchet`
- [x] docs — `docs(T11): record lights out log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03 e T05 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — Branch `task/T11-lights-out` sai de `task/T14-nim`
  (branches empilhadas, trabalho sem acompanhamento do dono).
- 2026-12-09 — Spec detalhado. **DECISÃO PENDENTE DO DONO:**
  - desistir como ação do jogo que vira `Lost`, com um toque e sem
    confirmação:
    [[ADR-T11-1 Giving up is a game action that loses]] (`proposed`);
  - a tabela de 5 níveis (lado 3 a 7, um por nível; `K = 2·lado − 3`);
  - as `K` células do embaralhamento são distintas e sorteadas por
    embaralhamento parcial; o sorteio se repete inteiro quando o
    tabuleiro sai apagado;
  - os rótulos das métricas em português (`Lado`, `Toques`, `Par`) e o
    texto do contador, "Toques: 2 / par 3";
  - o nome na Home é o título da task, "Apaga-luzes".
  O `Par` é o `K`, como diz a nota; nas grades com combinações nulas (4×4
  e 5×5, por exemplo), a solução mínima pode ter menos toques que o par.
  A nota original não pedia o AC-6 (Home), que entra como nas T10, T14 e
  T15; *Files owned* ganhou os arquivos do registro e dos textos.
- 2026-12-09 — **Testes além dos nomeados no spec:**
  `LightsOutGameTest > game is a logic game named lights out` (id,
  nome, categoria e nível máximo) e
  `LightsOutGameTest > initial board is the scramble applied to a dark board`.
  O `record carries taps and par` também cobre a desistência (métricas
  no momento em que o jogador desiste). O teste de propriedade "tocar de
  novo o embaralhamento resolve" aplica os toques pelas regras, e não
  pelo jogo: nas grades com combinações nulas, uma parte dos `K` toques
  já pode apagar tudo, e o jogo acabaria antes do último toque. Pelo
  mesmo motivo, `LightsOutScreenTest > all off wins` para de tocar quando
  a partida acaba e não confere o número de toques.
- 2026-12-09 — **Implementação:** o toque inverte `neighbors4(célula)`
  mais a própria célula com `Grid.map`. O gerador faz um Fisher–Yates
  parcial nas células em ordem de linha e fica com as `K` primeiras; se
  o tabuleiro sair apagado, sorteia de novo com o mesmo `Rng`. O estado
  inicial é calculado dos parâmetros (`scramble` sobre a grade apagada),
  então a seed reproduz o tabuleiro. O `apply` recusa qualquer ação
  depois do fim; `GiveUp` marca `gaveUp`, e `outcome` dá `Lost` antes de
  olhar o tabuleiro. Na tela, o contador e o botão "Desistir" ficam numa
  linha acima do tabuleiro, para não sumirem num 7×7 em tela pequena; a
  tela não rola, e o `GridBoard` ocupa a largura. Cada luz é uma caixa
  arredondada, na cor primária quando acesa, com `stateDescription`
  "Acesa"/"Apagada", que o nó da célula (`mergeDescendants`) junta à
  descrição "Linha L, coluna C". Todos os arquivos tocados estão em
  *Files owned*. Nenhum bug achado.
- 2026-12-09 — **Cobertura:** o `:app` foi de 95,71% para 95,92%. Fica
  abaixo do próximo limiar inteiro, então o limiar continua em 95% e o
  `app/build.gradle.kts` não mudou.
- 2026-12-09 — **Gates:**
  - `./gradlew check`: verde no último commit. 269 testes: core 196
    (incluindo 40 de propriedade), app 73 (Robolectric).
  - `./gradlew koverVerify`: verde. `:core` 100%; `:app` 95,92% (limiar
    95%).
  - `./gradlew :core:test -Pfuzz`: verde, seed `6823654906420902335`.
  - `./gradlew connectedDebugAndroidTest`: **PENDENTE**. O aparelho
    recusou de novo a instalação com `INSTALL_FAILED_USER_RESTRICTED`
    (pede confirmação na tela, e não havia ninguém para tocar). Nenhum
    teste instrumentado rodou; o `HomeFlowTest` mudado nesta task não foi
    verificado no aparelho. Rodar de novo com o dono presente.
- 2026-12-09 — Revisão aprovada pelo dono, que aceitou as decisões
  marcadas como pendentes neste *Log* e o [[ADR-T11-1 Giving up is a game action that loses]] (agora `accepted`). Testes instrumentados rodados no aparelho depois da integração (ver o merge da T12). Status `done`, integrada na `main`.
