---
id: T45
title: Retângulos de área
status: ready
wave: 5
branch: task/T45-area-rectangles
depends_on: ["[[T05 Grade e tabuleiro comum]]", "[[T22 Opções de partida]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T45 Retângulos de área

## Goal

Particionar uma grade N × N em retângulos sem sobreposição que cubram
todas as casas, de modo que cada retângulo contenha exatamente um número
igual à sua área em casas (Shikaku). Treina fatoração de áreas e
particionamento geométrico. Catálogo lógico-matemático (N15 em
[[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.arearect` e
`dev.game.app.ui.games.arearect`. Id `area_rectangles`, nome "Retângulos
de área", em Lógica. Usa `GridBoard` (T05).

Opção (T22): `side` (lado da grade), valores 5, 6, 7, 8, **visível**,
`fromLevel` = 5, 5, 6, 7, 8 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`):

| Nível | Lado padrão | Área máxima de um retângulo |
|-------|-------------|-----------------------------|
| 1 | 5 | 6 |
| 2 | 5 | 9 |
| 3 | 6 | 12 |
| 4 | 7 | 15 |
| 5 | 8 | 18 |

Gerador: particiona a grade `side × side` por cortes recursivos
(horizontais ou verticais) com o `Rng` da seed até todo retângulo ter
área dentro de `2..maxArea` (permitindo área 1 apenas se inevitável). Em
cada retângulo da partição, sorteia uma casa para receber o número igual
à área daquele retângulo.

**Sem sorte:** o verificador confere as regras, não o gabarito:
1. cada retângulo está dentro da grade;
2. não há sobreposição entre retângulos;
3. toda casa da grade pertence a exatamente um retângulo;
4. cada retângulo contém exatamente uma pista numérica, e sua área
   (`altura × largura`) é igual a essa pista.

Partida: o jogador cria um retângulo selecionando dois cantos opostos
(toque no canto A, depois toque no canto B — ou arrastando de A até B).
Se o novo retângulo se sobrepuser a retângulos existentes, substitui ou
rejeita (definido de forma consistente no spec). Tocar um retângulo já
desenhado (ou botão "Desfazer") permite removê-lo. Vence quando a
partição completa satisfaz todas as regras. "Desistir" é `Lost` e revela
o gabarito.

- **AC-1** — Gerador: partição cobre exatamente todas as `side²` casas
  sem sobreposição, cada retângulo contém sua pista com área correta e
  respeita o limite do nível; mesma seed e opções → mesmo tabuleiro.
  Nível fora de `1..5` é erro.
  *Testes:*
  `AreaRectGeneratorPropTest > partition covers grid with valid area clues for any seed level and side`,
  `AreaRectGeneratorPropTest > same seed yields same puzzle for any seed level and side`,
  `AreaRectGameTest > generate rejects a level outside the game`.
- **AC-2** — Verificador: aceita o gabarito e outra partição válida com
  as mesmas pistas; rejeita retângulo com área errada, retângulo com
  duas pistas ou nenhuma pista, sobreposição e cobertura incompleta.
  *Testes:*
  `AreaRectCheckerTest > checker accepts any valid partition`,
  `AreaRectCheckerTest > checker rejects wrong area overlap and missing cells`.
- **AC-3** — Jogadas: adicionar retângulo por dois cantos, remover
  retângulo, desfazer, completar partição válida vence, desistir perde.
  *Testes:*
  `AreaRectGameTest > adding a rectangle records it on the board`,
  `AreaRectGameTest > removing or undoing clears the rectangle`,
  `AreaRectGameTest > valid full partition wins`,
  `AreaRectGameTest > giving up loses`.
- **AC-4** — Métricas: `Lado`, `Jogadas`, `Retângulos`.
  *Testes:* `AreaRectGameTest > record carries side moves and rectangles`.
- **AC-5** — Tela: `GridBoard` mostrando os números de área, bordas e
  preenchimento translúcido dos retângulos desenhados, seleção de dois
  cantos, e botões "Desfazer" e "Desistir".
  *Testes:*
  `AreaRectScreenTest > tapping two corners draws a rectangle`,
  `AreaRectScreenTest > undo removes the last rectangle`.
- **AC-6** — Ícone `ic_game_area_rectangles.xml`
  ([[ADR-T21-1 Every game has its own icon]]): vermelho-tijolo `#B71C1C`,
  grade dividida em retângulos assimétricos com seus números de área.
  Cor e desenho podem mudar no spec, desde que não repitam os de outro
  jogo e o branco tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-7** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists area rectangles under logic`.

## Out of scope

- Garantia de solução única via resolvedor (toda partição válida vence).
- Retângulos em formato não-retangular (poliominós).

## Files owned

- `core/src/main/kotlin/**/games/arearect/**` e testes
- `app/src/main/kotlin/**/ui/games/arearect/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_area_rectangles.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [ ] spec — `docs(T45): specify area rectangles acceptance criteria`
- [ ] tests — `test(T45): add failing tests for area rectangles`
- [ ] models — `feat(T45): add area rectangles types`
- [ ] behaviour — `feat(T45): implement area rectangles`
- [ ] quality — `chore(T45): pass check`
- [ ] docs — `docs(T45): record area rectangles log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N15).
