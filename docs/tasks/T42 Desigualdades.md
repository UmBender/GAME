---
id: T42
title: Desigualdades
status: done
wave: 5
branch: task/T42-inequalities
depends_on: ["[[T22 Opções de partida]]", "[[T25 Quadrado latino com blocos]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T42 Desigualdades

## Goal

Completar uma grade N × N com os dígitos `1..N` sem repetir em linha nem
coluna (quadrado latino), respeitando sinais de desigualdade (`<` / `>`)
entre casas vizinhas (Futoshiki). Reusa o gerador de quadrado latino e o
teclado de dígitos da [[T25 Quadrado latino com blocos]]. Catálogo
lógico-matemático (N11 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.inequalities` e
`dev.game.app.ui.games.inequalities`. Id `inequalities`, nome
"Desigualdades", em Lógica. Reusa `dev.game.core.latin` e
`dev.game.app.ui.digits` (`DigitPad`) da T25.

Opção (T22): `size` (lado da grade), valores 4, 5, 6, 7, **visível**,
`fromLevel` = 4, 5, 5, 6, 7 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`):

| Nível | Fração de casas dadas | Fração de desigualdades reveladas |
|-------|-----------------------|-----------------------------------|
| 1 | 30 % | 50 % |
| 2 | 22 % | 42 % |
| 3 | 15 % | 35 % |
| 4 | 10 % | 30 % |
| 5 | 5 % | 25 % |

Gerador: gera um quadrado latino `size × size` com `LatinSquare.generate`
e o `Rng` da seed. Extrai os sinais de desigualdade verdadeiros entre
pares adjacentes (horizontal e vertical) e sorteia, conforme o nível, a
fração de casas dadas e a fração de sinais revelados.

**Sem sorte:** o verificador confere as regras (quadrado latino, dadas
intactas e todas as desigualdades satisfeitas), não o gabarito. Toda
solução válida vence, e o gabarito garante que existe uma.

Partida: igual à T25 (`Place`, `Note`, `Erase`, `GiveUp`). Sinais
violados e dígitos repetidos na linha/coluna ficam destacados. Vence
quando a grade está completa e satisfaz todas as restrições. "Desistir"
é `Lost` e revela o gabarito.

- **AC-1** — Gerador: gera quadrado latino com dadas e desigualdades
  consistentes com o gabarito, nas frações do nível (arredondadas para
  baixo); mesma seed e opções → mesmo tabuleiro. Nível fora de `1..5` ou
  tamanho fora de `{4, 5, 6, 7}` é erro.
  *Testes:*
  `InequalitiesGeneratorPropTest > givens and clues agree with solution for any seed level and size`,
  `InequalitiesGeneratorPropTest > given and clue counts follow the level for any seed level and size`,
  `InequalitiesGeneratorPropTest > same seed yields same puzzle for any seed level and size`,
  `InequalitiesGameTest > game is a logic game with an exposed size option`,
  `InequalitiesGameTest > generate rejects a level outside the game`.
- **AC-2** — Verificador: aceita o gabarito e outra solução válida com
  as mesmas pistas; rejeita repetição em linha/coluna, desigualdade
  violada (`<`, `>`, `^`, `v`, ou dígitos iguais), dígito fora de
  `1..N`, casa dada alterada ou grade incompleta.
  *Testes:*
  `InequalitiesCheckerTest > checker accepts any valid completion`,
  `InequalitiesCheckerTest > checker rejects latin and inequality violations`.
- **AC-3** — Jogadas: preencher, anotar e apagar casa vazia; casa dada
  não muda; grade completa válida vence; desistir perde; ação depois do
  fim é erro.
  *Testes:*
  `InequalitiesGameTest > digit fills empty cell and notes toggle`,
  `InequalitiesGameTest > given cells cannot change`,
  `InequalitiesGameTest > valid full grid wins`,
  `InequalitiesGameTest > giving up loses`,
  `InequalitiesGameTest > action after the end is rejected`.
- **AC-4** — Métricas: `Tamanho`, `Jogadas`, `Conflitos`.
  *Testes:* `InequalitiesGameTest > record carries size moves and conflicts`.
- **AC-5** — Tela: `GridBoard` com sinais `<`, `>`, `^`, `v` desenhados
  nas bordas entre casas, destaque de conflitos e desigualdades
  violadas, e `DigitPad` da T25. O resultado mostra o gabarito.
  *Testes:*
  `InequalitiesScreenTest > selecting a cell and digit fills it`,
  `InequalitiesScreenTest > violated inequality is highlighted`,
  `InequalitiesScreenTest > notes mode marks the cell and erase empties it`,
  `InequalitiesScreenTest > give up button reports giving up`,
  `InequalitiesScreenTest > reveal shows the solution`.
- **AC-6** — Ícone `ic_game_inequalities.xml`
  ([[ADR-T21-1 Every game has its own icon]]): verde-floresta `#1B5E20`,
  grade 2 × 2 com sinais `<` e `>` entre as casas. Cor e desenho podem
  mudar no spec, desde que não repitam os de outro jogo e o branco tenha
  contraste.
  *Testes:* `GameIconsTest`.
- **AC-7** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists inequalities under logic`.

## Contrato (assinaturas)

`dev.game.core.games.inequalities`:

- `data class InequalityClue(val smaller: Cell, val larger: Cell)`:
  duas casas ortogonalmente vizinhas onde `values[smaller] < values[larger]`.
- `InequalitiesAction`: `Place(cell, digit)`, `Note(cell, digit)`,
  `Erase(cell)`, `GiveUp`.
- `InequalitiesState(givens: Grid<Int?>, clues: List<InequalityClue>,
  values: Grid<Int?>, notes: Grid<Set<Int>>, moves: Int = 0,
  conflicts: Int = 0, gaveUp: Boolean = false)` com `val size = values.rows`.
- `InequalitiesParams(level, seed, givens: Grid<Int?>,
  clues: List<InequalityClue>, solution: Grid<Int>)`.
- `InequalitiesRules`:
  - `violatedClues(values: Grid<Int?>, clues: List<InequalityClue>): List<InequalityClue>`:
    pistas em que ambas as casas estão preenchidas e `values[smaller] >= values[larger]`.
  - `solves(givens: Grid<Int?>, values: Grid<Int?>, clues: List<InequalityClue>): Boolean`:
    grade completa com dígitos em `1..N`, dadas intactas, sem repetição em
    linha/coluna e sem desigualdades violadas.
- `InequalitiesGame : Game<InequalitiesParams, InequalitiesState, InequalitiesAction>`,
  com `InequalitiesGame.SIZE = "size"`,
  `InequalitiesGame.givenCount(level, size)` (`size * size * givenPercent / 100`) e
  `InequalitiesGame.clueCount(level, size)` (`2 * size * (size - 1) * cluePercent / 100`).

`dev.game.app.ui.games.inequalities`: `inequalitiesPlayable` e
`InequalitiesScreen(state, onAction)`.

Descrições de estado de uma casa: "Vazia", "Notas 1, 3", "Valor 2",
"Valor 2, dada", com os sufixos ", repetido" em conflito e
", desigualdade violada" quando participa de pista violada. Cada sinal
na borda (`<`, `>`, `^`, `v`) é desenhado sobre a divisão entre as duas
casas em `Canvas` proporcional ao lado da casa (sem recorte no 7 × 7),
com nó semântico descrevendo a pista e seu estado ("Violada" quando
quebrada). Contador: "Jogadas: N".

UNATTENDED CHOICE (espelhando T25 e T26 conforme `.batch/plan.md`):

- Regras de borda de `Place`, `Note` e `Erase` seguem T25 (`Place` em
  dada ou no mesmo dígito não muda nada; `Note` em preenchida não muda
  nada; `Erase` em dada ou já vazia não muda nada; `Jogadas` conta
  `Place` e `Erase` que alteraram dígito).
- `Conflitos` conta jogadas `Place` que repetem dígito na linha ou
  coluna (`LatinRules.conflicts`, como na T25 e T26); desigualdades
  violadas são destacadas na tela e impedem a vitória até serem
  corrigidas.
- Frações de dadas e de desigualdades por nível arredondadas para baixo
  (`divisão inteira`).

## Out of scope

- Garantir solução única via resolvedor de restrições (toda solução que
  respeita as regras é aceita).
- Dica automática ou preenchimento de candidatos.

## Files owned

- `core/src/main/kotlin/**/games/inequalities/**` e testes
- `app/src/main/kotlin/**/ui/games/inequalities/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_inequalities.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [x] spec — `docs(T42): specify inequalities acceptance criteria`
- [x] tests — `test(T42): add failing tests for inequalities`
- [x] models — `feat(T42): add inequalities types`
- [x] behaviour — `feat(T42): implement inequalities`
- [x] quality — `chore(T42): pass check`
- [x] docs — `docs(T42): record inequalities log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N11).
- 2026-12-14 — Implementados `InequalitiesRules` (`violatedClues` e `solves`), `InequalitiesGame` (gerador sobre `LatinSquare.generate` com amostragem determinística de dadas e desigualdades por nível, validação de ações `Place`/`Note`/`Erase`/`GiveUp`, métricas `Tamanho`, `Jogadas` e `Conflitos`), `InequalitiesScreen` (grade com marcadores `<`, `>`, `^`, `v` em `Canvas` proporcional entre casas e `DigitPad` reutilizado da T25) e `inequalitiesSolution` (`ADR-T10-1`).
- 2026-12-14 — Ajustes de qualidade: simplificado `BoardWithClues` para respeitar o limite de parâmetros do `detekt`, substituído `chevronPath` por `CHEVRON_POINTS` com pré-cálculo em `LocalDensity` para manter a cobertura de `:app` acima de 98% no `koverVerify`, adicionado `inequalities_clue_satisfied` em `strings.xml` e aplicado `ktlintFormat` em `InequalitiesScreen.kt` e `InequalitiesGeneratorPropTest.kt` (preservando todas as asserções).
- 2026-12-14 — `./gradlew check` (incluindo `:app:koverVerify` e `:core:koverVerify`, `ktlintCheck`, `detekt`, `lintDebug`, `assembleDebug` e `batchToolTest`) verde no commit `ac598b1`.
- 2026-12-14 — PENDENTE (testes instrumentados no aparelho): `./gradlew connectedDebugAndroidTest` (não roda no sandbox sem aparelho conectado).
- 2026-12-14 — Manual checks: legibilidade dos sinais de desigualdade entre casas no 7 × 7, destaque de conflitos e desigualdades violadas e aparência do ícone `ic_game_inequalities` na Home.
- 2026-12-14 — O dono pediu a integração das tasks do batch: status `done`,
  integrada na `main`. As checagens manuais acima continuam abertas para
  o dono conferir no celular.
