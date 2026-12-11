---
id: T28
title: Pontes
status: done
wave: 4
branch: task/T28-bridges
depends_on: ["[[T22 Opções de partida]]"]
adrs: ["[[ADR-T22-1 Match options beside the level]]", "[[ADR-T21-1 Every game has its own icon]]", "[[ADR-T11-1 Giving up is a game action that loses]]"]
feature:
tutorial:
tags: [task, game, logic]
---

# T28 Pontes

## Goal

Ilhas numeradas numa grade. O jogador liga as ilhas com pontes
horizontais ou verticais, com até 2 pontes entre o mesmo par, sem cruzar
pontes. O número de cada ilha é a quantidade de pontes que saem dela, e
no fim todas as ilhas estão conectadas. É um grafo planar com graus
dados. Catálogo lógico-matemático, categoria C (N24 em
[[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.bridges` e `dev.game.app.ui.games.bridges`.
Id `bridges`, nome "Pontes", em Lógica.

Opção (T22): `side`, valores 7, 9, 11, 13, **visível**, `fromLevel` = 7,
7, 9, 11, 13 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`):

| Nível | Ilhas (% das casas) | Pontes duplas | Arestas extras (ciclos) |
|-------|---------------------|---------------|-------------------------|
| 1 | 12 % | não | 0 |
| 2 | 15 % | sim | 0 |
| 3 | 18 % | sim | 10 % |
| 4 | 20 % | sim | 20 % |
| 5 | 22 % | sim | 30 % |

Gerador, com o `Rng` da seed: começa com uma ilha numa casa sorteada. Até
chegar ao número de ilhas do nível, sorteia uma ilha existente, uma
direção e uma distância ≥ 2, e põe uma ilha nova se o caminho estiver
livre: sem ilha no meio, sem cruzar ponte e sem ilha vizinha encostada.
Liga as duas. Isso dá uma árvore. Depois acrescenta as arestas extras
entre pares de ilhas alinhadas e visíveis que não cruzam nada. Cada ponte
é simples ou, se o nível permitir, dupla, por sorteio. O número de cada
ilha é o grau. Se o crescimento empacar antes do número de ilhas, aceita
o que tiver desde que seja ≥ 80 % da meta, e senão sorteia de novo.

**Sem sorte:** o verificador confere as regras (graus, sem cruzamento,
até 2 por par, conexo), não o gabarito. Toda solução válida vence.

Jogada: tocar uma ilha e depois outra alinhada a ela, sem ilha no meio,
cicla as pontes entre as duas: 0 → 1 → 2 → 0 (ou 0 → 1 → 0 sem pontes
duplas). Uma ponte que cruzaria outra é recusada. Ilha com o grau certo
fica esmaecida, e ilha com grau a mais fica destacada. Vence quando tudo
está válido. "Desistir" é `Lost` e mostra o gabarito.

### Escolhas fechadas no spec (UNATTENDED CHOICE)

- **Alvo de ilhas** = `side² × % / 100` (arredonda para baixo); o gerador
  entrega entre `ceil(80 % do alvo)` e o alvo.
- **Encostada** = vizinha na horizontal ou vertical; diagonal é permitida.
- **Arestas extras** = `%` das arestas da árvore (`ilhas − 1`), arredondado
  ao mais próximo (meio para cima), limitado aos pares disponíveis.
- **Dupla** por sorteio de 1 em 2, quando o nível permite.
- **Jogada recusada** (par não alinhado, ilha no meio ou cruzamento):
  `apply` devolve o mesmo estado, sem contar toque.
- **Seleção** é estado da tela: tocar a ilha selecionada desfaz a seleção;
  tocar uma ilha que não pode ser ligada a ela passa a seleção para a nova.
- **Gabarito** é texto (o `reveal` só dá texto): `linha.coluna` das duas
  pontas, `-` simples e `=` dupla, separados por `, `, ordenados pela
  primeira ponta e depois pela segunda (por linha, depois coluna).

### Contrato

`core/.../games/bridges`:

- `Bridges.kt`: `Link(a: Cell, b: Cell)` (`a` antes de `b` por linha e
  coluna; `Link.of(x, y)` ordena); `BridgesAction.Connect(first, second)` e
  `.GiveUp`; `BridgesLevel(side, islandPercent, doubles, extraPercent)`;
  `BridgesState(side, islands: Map<Cell, Int>, doubles, bridges:
  Map<Link, Int> = emptyMap(), taps = 0, gaveUp = false)` (par sem ponte não
  tem entrada); `BridgesParams(level, seed, side, islands, solution:
  Map<Link, Int>)`.
- `BridgesRules.kt` (`object`): `canConnect(islands: Set<Cell>, a, b)`,
  `crosses(x: Link, y: Link)`, `canBridge(islands: Set<Cell>, bridges:
  Map<Link, Int>, link)` (alinhado e sem cruzar; par que já tem ponte
  sempre pode), `cycle(bridges, link, doubles): Map<Link, Int>`,
  `degree(bridges, island): Int`, `solves(islands: Map<Cell, Int>,
  bridges): Boolean`.
- `BridgesGame.kt`: `BridgesGame : Game<BridgesParams, BridgesState,
  BridgesAction>`; `levelFor(level)` e `islandTarget(level, side)` no
  companion.

`app/.../ui/games/bridges/BridgesScreen.kt`: `bridgesPlayable` e
`BridgesScreen(state, onAction)` sobre o `GridBoard` (`side × side`).
`stateDescription` das casas: ilha `Ilha N, pontes: M`, `Ilha N, completa`
ou `Ilha N, pontes: M, a mais`; casa atravessada `Ponte simples` ou
`Ponte dupla`. A ilha selecionada tem `selected = true`. Contador
`Toques: N` e botão `Desistir`.

- **AC-1** — Gerador: lado da opção; ilhas dentro da faixa do nível, sem
  ilhas encostadas; o gabarito é planar, conexo e bate todos os números;
  sem duplas no nível 1; mesma seed e opções → mesmo tabuleiro. Nível fora
  de `1..5` é erro.
  *Testes:*
  `BridgesGeneratorPropTest > answer is connected planar and meets every island for any seed level and side`,
  `BridgesGeneratorPropTest > islands fit the level for any seed level and side`,
  `BridgesGeneratorPropTest > same seed yields same puzzle for any seed level and side`,
  `BridgesGameTest > generate rejects a level outside the game`,
  `BridgesGameTest > side is a visible option following the level`.
- **AC-2** — Regras de ponte: tabela (par alinhado aceito; par com ilha no
  meio recusado; ponte que cruza outra recusada; ciclo 0 → 1 → 2 → 0).
  *Testes:* `BridgesRulesTest > aligned pair without island between can be bridged`,
  `BridgesRulesTest > crossing bridge is refused`,
  `BridgesRulesTest > tapping a pair cycles the bridge count`,
  `BridgesGameTest > refused connection changes nothing`.
- **AC-3** — Verificador: aceita o gabarito e outra solução válida
  (construída à mão com um ciclo); rejeita grau errado, desconexo (duas
  ilhas "2" ligadas por ponte dupla, isoladas do resto) e mais de 2 pontes.
  *Testes:* `BridgesCheckerTest > checker accepts any valid solution`,
  `BridgesCheckerTest > checker rejects near misses`.
- **AC-4** — Jogo: tudo válido vence; desistir perde; ação depois do fim
  é erro.
  *Testes:* `BridgesGameTest > valid bridges win`,
  `BridgesGameTest > giving up loses`,
  `BridgesGameTest > action after the end is rejected`.
- **AC-5** — Métricas: `Lado`, `Ilhas`, `Toques`.
  *Testes:* `BridgesGameTest > record carries side islands and taps`.
- **AC-6** — Tela: ilhas como círculos numerados, pontes como uma ou duas
  linhas, ilha selecionada destacada, estados de grau certo e a mais.
  *Testes:* `BridgesScreenTest > tapping two islands draws a bridge`,
  `BridgesScreenTest > completing the puzzle wins`,
  `BridgesScreenTest > island states follow its degree`,
  `BridgesScreenTest > a bridge is drawn as one line and a double bridge as two`,
  `BridgesScreenTest > selection is highlighted and can be undone`,
  `BridgesScreenTest > giving up loses and the reveal lists a solution`.
- **AC-7** — Ícone `ic_game_bridges.xml`
  ([[ADR-T21-1 Every game has its own icon]]): verde-petróleo `#004D40`,
  três círculos ligados por uma ponte simples e uma dupla. Cor e desenho
  podem mudar no spec, desde que não repitam os de outro jogo e o branco
  tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-8** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists bridges under logic`.

## Out of scope

- Arrastar de uma ilha à outra (o toque em duas ilhas basta).

## Files owned

- `core/src/main/kotlin/**/games/bridges/**` e testes
- `app/src/main/kotlin/**/ui/games/bridges/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_bridges.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [x] spec — `docs(T28): specify bridges acceptance criteria`
- [x] tests — `test(T28): add failing tests for bridges`
- [x] models — `feat(T28): add bridges types`
- [x] behaviour — `feat(T28): implement bridges`
- [x] quality — `chore(T28): pass check`
- [x] docs — `docs(T28): record bridges log`

## Log

- 2026-12-10 — Aceita pelo dono em [[Segunda leva de jogos]] (N24).
- 2026-12-10 — DECISÃO PENDENTE DO DONO: gabarito mostrado como lista de
  pontes (`linha.coluna`), porque o `reveal` só dá texto; a opção era um
  desenho do tabuleiro, que pede mudar o `PlayableGame` (fora de *Files
  owned*). Ficou a lista, que não toca no que é comum a todos os jogos.
- 2026-12-10 — DECISÃO PENDENTE DO DONO: as escolhas da seção *Escolhas
  fechadas no spec* (alvo de ilhas, arestas extras, jogada recusada,
  seleção) são as leituras mais conservadoras da nota.
- 2026-12-10 — Passos 1–4 feitos. Falta: comportamento (regras, gerador,
  tela, gabarito), qualidade e docs. A tela deve desenhar as linhas de ponte
  atravessando o `CellGap` do `GridBoard`.
- 2026-12-10 — Passos 5–7 feitos. O gerador ficou em `BridgesGenerator.kt`
  (interno), com um teto de tentativas (`20 × lado²`) para saber que o
  crescimento empacou. `./gradlew check koverVerify` verde; cobertura de
  linhas: core 100 % (limiar 100), app 97,6 % (limiar 97, não muda).
- 2026-12-10 — O teste do desenho das pontes (AC-6) entrou no passo de
  qualidade, depois do código: sem renderizar, as linhas não eram provadas
  por teste nenhum e a cobertura do app caía abaixo do limiar. Ele usa
  `GraphicsMode.NATIVE` do Robolectric e conta os traços nos pixels.
- 2026-12-10 — PENDENTE: testes instrumentados no aparelho
  (`./gradlew connectedDebugAndroidTest`).
- 2026-12-10 — Verificações manuais, no celular com o APK novo:
  legibilidade das ilhas no lado 13, pontes encostando nos círculos, e os
  destaques de ilha selecionada, completa e a mais nos temas claro e escuro.
- 2026-12-10 — O dono pediu a integração da onda 4: status `done`,
  integrada na `main`. As decisões pendentes e checagens manuais acima
  continuam abertas para o dono conferir no celular.
- 2026-12-10 — O dono aceitou as escolhas das decisões pendentes acima,
  como implementadas. Decisões pendentes da T28 resolvidas.
