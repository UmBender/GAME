---
id: T42
title: Desigualdades
status: ready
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
  consistentes com o gabarito, nas frações do nível; mesma seed e opções
  → mesmo tabuleiro. Nível fora de `1..5` é erro.
  *Testes:*
  `InequalitiesGeneratorPropTest > givens and clues agree with solution for any seed level and size`,
  `InequalitiesGeneratorPropTest > same seed yields same puzzle for any seed level and size`,
  `InequalitiesGameTest > generate rejects a level outside the game`.
- **AC-2** — Verificador: aceita o gabarito e outra solução válida com
  as mesmas pistas; rejeita repetição em linha/coluna, desigualdade
  violada, casa dada alterada ou grade incompleta.
  *Testes:*
  `InequalitiesCheckerTest > checker accepts any valid completion`,
  `InequalitiesCheckerTest > checker rejects latin and inequality violations`.
- **AC-3** — Jogadas: preencher, anotar e apagar casa vazia; casa dada
  não muda; grade completa válida vence; desistir perde.
  *Testes:*
  `InequalitiesGameTest > digit fills empty cell and notes toggle`,
  `InequalitiesGameTest > given cells cannot change`,
  `InequalitiesGameTest > valid full grid wins`,
  `InequalitiesGameTest > giving up loses`.
- **AC-4** — Métricas: `Tamanho`, `Jogadas`, `Conflitos`.
  *Testes:* `InequalitiesGameTest > record carries size moves and conflicts`.
- **AC-5** — Tela: `GridBoard` com sinais `<`, `>`, `^`, `v` desenhados
  nas bordas entre casas, destaque de conflitos e desigualdades
  violadas, e `DigitPad` da T25.
  *Testes:*
  `InequalitiesScreenTest > selecting a cell and digit fills it`,
  `InequalitiesScreenTest > violated inequality is highlighted`.
- **AC-6** — Ícone `ic_game_inequalities.xml`
  ([[ADR-T21-1 Every game has its own icon]]): verde-floresta `#1B5E20`,
  grade 2 × 2 com sinais `<` e `>` entre as casas. Cor e desenho podem
  mudar no spec, desde que não repitam os de outro jogo e o branco tenha
  contraste.
  *Testes:* `GameIconsTest`.
- **AC-7** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists inequalities under logic`.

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

- [ ] spec — `docs(T42): specify inequalities acceptance criteria`
- [ ] tests — `test(T42): add failing tests for inequalities`
- [ ] models — `feat(T42): add inequalities types`
- [ ] behaviour — `feat(T42): implement inequalities`
- [ ] quality — `chore(T42): pass check`
- [ ] docs — `docs(T42): record inequalities log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N11).
