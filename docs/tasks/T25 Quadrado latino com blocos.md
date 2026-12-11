---
id: T25
title: Quadrado latino com blocos
status: done
wave: 4
branch: task/T25-latin-blocks
depends_on: ["[[T22 Opções de partida]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T25 Quadrado latino com blocos

## Goal

O quebra-cabeça clássico de números: completar a grade N × N para que
cada linha, cada coluna e cada bloco tenham 1..N uma vez só. Esta task
também cria duas peças comuns que a [[T26 Gaiolas aritméticas]] reusa: o
gerador de quadrado latino e a entrada de dígito por casa, com anotações.
Catálogo lógico-matemático, categoria B (N27 em
[[Segunda leva de jogos]]).

## Spec

Pacotes:

- `dev.game.core.latin`: quadrado latino comum (gerador e regras de linha
  e coluna);
- `dev.game.core.games.latinblocks`: o jogo;
- `dev.game.app.ui.digits`: a entrada comum (teclado 1..N e modo de
  anotação);
- `dev.game.app.ui.games.latinblocks`: a tela.

Id `latin_blocks`, nome "Quadrado latino", em Lógica.

Opção (T22): `size`, valores 4 (blocos 2 × 2), 6 (blocos 2 × 3), 9
(blocos 3 × 3), **visível**, `fromLevel` = 4, 6, 9, 9, 9 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`): fração de casas dadas, 60 %, 50 %,
45 %, 38 %, 32 % (arredondada para baixo).

Gerador: parte de um quadrado base válido para os blocos (padrão
deslocado) e aplica, com o `Rng` da seed, permutações que preservam as
regras: trocar símbolos, trocar linhas dentro de uma faixa de blocos,
trocar faixas, e o mesmo para colunas. Depois mantém a fração de dadas do
nível, sorteadas.

**Sem sorte:** o verificador confere as regras, não o gabarito. Toda
grade completa e válida vence, e o gabarito garante que existe uma.

Entrada (`ui.digits`): tocar uma casa vazia (as dadas não mudam) e depois
um dígito. "Apagar" esvazia a casa. Com o modo "Notas" ligado, o dígito
liga ou desliga uma anotação pequena na casa, em vez de preenchê-la. Um
dígito que repete na linha, coluna ou bloco fica destacado. Vence quando
a grade está completa e válida. "Desistir" é `Lost` e mostra o gabarito
([[ADR-T11-1 Giving up is a game action that loses]]).

- **AC-1** — Quadrado latino comum: o gerador dá um quadrado latino N × N
  (com blocos, quando pedidos) para muitas seeds; mesma seed → mesmo
  quadrado. As regras dizem quais casas conflitam.
  *Testes:*
  `LatinSquarePropTest > generated square is latin for any seed and size`,
  `LatinSquarePropTest > generated square respects blocks for any seed and block shape`,
  `LatinSquarePropTest > same seed yields same square for any seed and size`,
  `LatinRulesTest > conflicts lists repeated digits in rows columns and blocks`.
- **AC-2** — Gerador do jogo: tamanho da opção; fração de dadas do nível;
  dadas iguais ao gabarito; mesma seed e opções → mesmo tabuleiro. Nível
  fora de `1..5` é erro.
  *Testes:*
  `LatinBlocksGeneratorPropTest > givens agree with a valid answer for any seed level and size`,
  `LatinBlocksGeneratorPropTest > given count follows the level for any seed level and size`,
  `LatinBlocksGeneratorPropTest > same seed yields same puzzle for any seed level and size`,
  `LatinBlocksGameTest > generate rejects a level outside the game`.
- **AC-3** — Verificador: aceita o gabarito e outra grade válida com as
  mesmas dadas (construída à mão num 4 × 4 com poucas dadas); rejeita
  repetição na linha, na coluna, no bloco e grade incompleta.
  *Testes:* `LatinBlocksCheckerTest > checker accepts any valid completion`,
  `LatinBlocksCheckerTest > checker rejects near misses`.
- **AC-4** — Jogadas: preencher, apagar e anotar numa casa vazia; casa
  dada não muda; grade válida vence; desistir perde; ação depois do fim é
  erro.
  *Testes:* `LatinBlocksGameTest > digit fills an empty cell`,
  `LatinBlocksGameTest > note mode toggles a pencil mark`,
  `LatinBlocksGameTest > given cells cannot change`,
  `LatinBlocksGameTest > valid full grid wins`,
  `LatinBlocksGameTest > giving up loses`,
  `LatinBlocksGameTest > action after the end is rejected`.
- **AC-5** — Métricas: `Tamanho`, `Jogadas`, `Conflitos` (vezes em que um
  dígito colocado repetiu).
  *Testes:* `LatinBlocksGameTest > record carries size moves and conflicts`.
- **AC-6** — Tela: `GridBoard` com bordas grossas entre os blocos, dadas
  em negrito, anotações em miniatura, conflito destacado, o teclado de
  `ui.digits` e os botões "Notas", "Apagar" e "Desistir".
  *Testes:* `DigitPadTest > note mode switches what a digit does`,
  `LatinBlocksScreenTest > selecting a cell and a digit fills it`,
  `LatinBlocksScreenTest > repeated digit is highlighted`.
- **AC-7** — Ícone `ic_game_latin_blocks.xml`
  ([[ADR-T21-1 Every game has its own icon]]): azul-petróleo `#01579B`,
  grade 3 × 3 de blocos com bordas grossas e alguns dígitos. Cor e desenho
  podem mudar no spec, desde que não repitam os de outro jogo e o branco
  tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-8** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists latin blocks under logic`.

## Contrato (assinaturas)

`dev.game.core.latin`:

- `data class BlockShape(val rows: Int, val cols: Int)`, com `val size = rows * cols`;
- `LatinSquare.generate(size: Int, rng: Rng, blocks: BlockShape? = null): Grid<Int>`
  (`blocks.size` tem de ser `size`; sem blocos, linhas e colunas permutam
  livremente);
- `LatinRules.conflicts(grid: Grid<Int?>, blocks: BlockShape? = null): Set<Cell>`:
  toda casa preenchida cujo dígito aparece de novo na linha, coluna ou bloco.

`dev.game.core.games.latinblocks`:

- `LatinBlocksAction`: `Place(cell, digit)`, `Note(cell, digit)`,
  `Erase(cell)`, `GiveUp`;
- `LatinBlocksState(blocks, givens: Grid<Int?>, values: Grid<Int?>,
  notes: Grid<Set<Int>>, moves, conflicts, gaveUp)`;
- `LatinBlocksParams(level, seed, blocks, solution: Grid<Int>, givens: Grid<Int?>)`;
- `LatinBlocksRules.solves(givens, values, blocks): Boolean`: grade
  completa, dígitos em `1..N`, dadas intactas e sem conflito;
- `LatinBlocksGame`, com `LatinBlocksGame.blocksFor(size)` e
  `LatinBlocksGame.givenCount(level, size)`.

`dev.game.app.ui.digits`: `DigitPad(digits, onDigit, onNote, onErase,
modifier)`. O modo "Notas" é estado do próprio teclado; cada dígito é um
botão com descrição "Dígito N". `dev.game.app.ui.games.latinblocks`:
`latinBlocksPlayable` e `LatinBlocksScreen(state, onAction)`.

Descrições de estado de uma casa: "Vazia", "Notas 1, 3", "Valor 2",
"Valor 2, dada", com o sufixo ", repetido" em conflito. A casa escolhida
tem `selected`. Contador: "Jogadas: N".

UNATTENDED CHOICE (regras de borda das jogadas):

- `Place`, `Note` e `Erase` numa casa dada não mudam nada;
- `Place` pode trocar um dígito do jogador e apaga as anotações da casa;
  repetir o mesmo dígito não muda nada;
- `Note` numa casa preenchida não muda nada;
- `Erase` tira o dígito e as anotações; numa casa já vazia não muda nada;
- "Jogadas" conta `Place` e `Erase` que mudaram um dígito (anotações não);
- dígito fora de `1..N` é erro;
- `size` fora de {4, 6, 9} é erro.

## Out of scope

- Dica e anotação automática dos candidatos.
- Nível por técnica de dedução (precisaria de um resolvedor; o nível mede
  só a fração de dadas).

## Files owned

- `core/src/main/kotlin/**/latin/**`, `core/src/main/kotlin/**/games/latinblocks/**` e testes
- `app/src/main/kotlin/**/ui/digits/**`, `app/src/main/kotlin/**/ui/games/latinblocks/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_latin_blocks.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [x] spec — `docs(T25): specify latin blocks acceptance criteria`
- [x] tests — `test(T25): add failing tests for latin blocks`
- [x] models — `feat(T25): add latin square and latin blocks types`
- [x] behaviour — `feat(T25): implement latin blocks`
- [x] quality — `chore(T25): pass check`
- [x] docs — `docs(T25): record latin blocks log`

## Log

- 2026-12-10 — Aceita pelo dono em [[Segunda leva de jogos]] (N27).
- 2026-12-10 — Implementada. `./gradlew check` e `koverVerify` verdes
  (`core` no limiar de 100 %; `app` acima do limiar de 97 %, que não muda).
- 2026-12-10 — Testes além dos nomeados no spec, em commits `test(T25)`
  próprios: `LatinBlocksScreenTest > reveal shows the solution` (o gabarito
  na tela de resultado, escrito antes do código dele),
  `> notes mode marks the cell and erase empties it` e
  `> give up button reports giving up` (escritos depois da tela, para
  cobrir esses caminhos).
- 2026-12-10 — O gabarito aparece na tela de resultado pelo `reveal` do
  `PlayableGame` (texto "Gabarito:"), como no Somas, ao vencer ou desistir.
- 2026-12-10 — Testes instrumentados: PENDENTE (sem aparelho). Rodar
  `./gradlew connectedDebugAndroidTest`.
- 2026-12-10 — *Manual checks*, com o app instalado no celular: bordas
  grossas dos blocos (o desenho não roda nos testes), anotações legíveis
  no 9 × 9, tamanho das casas e do teclado, o gabarito 9 × 9 na tela de
  resultado e o ícone na Home.
- 2026-12-10 — O dono pediu a integração da onda 4: status `done`,
  integrada na `main`. As decisões pendentes e checagens manuais acima
  continuam abertas para o dono conferir no celular.
