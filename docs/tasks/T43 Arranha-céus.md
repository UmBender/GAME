---
id: T43
title: Arranha-céus
status: ready
wave: 5
branch: task/T43-skyscrapers
depends_on: ["[[T22 Opções de partida]]", "[[T25 Quadrado latino com blocos]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T43 Arranha-céus

## Goal

Preencher uma grade N × N com prédios de alturas `1..N` sem repetir em
linha nem coluna, de modo que cada pista nas quatro bordas indique
quantos prédios são visíveis olhando naquela direção (prédios mais altos
escondem os mais baixos atrás). Reusa `dev.game.core.latin` e
`dev.game.app.ui.digits` da [[T25 Quadrado latino com blocos]]. Catálogo
lógico-matemático (N12 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.skyscrapers` e
`dev.game.app.ui.games.skyscrapers`. Id `skyscrapers`, nome
"Arranha-céus", em Lógica. Reusa `dev.game.core.latin` e `DigitPad` da
T25.

Opção (T22): `size` (lado da grade), valores 4, 5, 6, **visível**,
`fromLevel` = 4, 4, 5, 5, 6 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`):

| Nível | Pistas nas bordas reveladas | Casas dadas |
|-------|-----------------------------|-------------|
| 1 | 100 % | 20 % |
| 2 | 100 % | 0 % |
| 3 | 85 % | 0 % |
| 4 | 70 % | 0 % |
| 5 | 55 % | 0 % |

Função de visibilidade: para uma sequência de alturas `h₁, …, hₙ`, a
contagem visível é o número de máximos estritos acumulados (quantas
vezes `hᵢ > max(h₁..hᵢ₋₁)`).

Gerador: gera um quadrado latino `size × size` com `LatinSquare.generate`
e o `Rng` da seed, calcula as `4 × size` pistas de visibilidade nas
bordas (topo, base, esquerda, direita) e mantém a fração de pistas e de
casas dadas do nível.

**Sem sorte:** o verificador confere as regras (quadrado latino, dadas
intactas e todas as pistas de visibilidade reveladas satisfeitas), não o
gabarito. Toda grade completa e válida vence.

Partida: igual à T25 (`Place`, `Note`, `Erase`, `GiveUp`). Conflitos de
linha/coluna e bordas completas cuja visibilidade não bate com a pista
ficam destacados. "Desistir" é `Lost` e revela o gabarito.

- **AC-1** — Visibilidade: tabela de casos conhecidos (ex.: `[1,2,3,4] →
  4`, `[4,1,2,3] → 1`, `[2,4,1,3] → 2`, `[3,1,4,2] → 2`).
  *Testes:* `SkyscrapersRulesTest > visible count matches strict running maximums`.
- **AC-2** — Gerador: pistas e dadas concordam com o gabarito; frações
  seguem o nível; mesma seed e opções → mesmo tabuleiro. Nível fora de
  `1..5` é erro.
  *Testes:*
  `SkyscrapersGeneratorPropTest > clues and givens agree with solution for any seed level and size`,
  `SkyscrapersGeneratorPropTest > same seed yields same puzzle for any seed level and size`,
  `SkyscrapersGameTest > generate rejects a level outside the game`.
- **AC-3** — Verificador: aceita o gabarito e outra solução válida;
  rejeita repetição em linha/coluna, pista de visibilidade violada ou
  grade incompleta.
  *Testes:*
  `SkyscrapersCheckerTest > checker accepts any valid completion`,
  `SkyscrapersCheckerTest > checker rejects latin and visibility violations`.
- **AC-4** — Jogadas: preencher, anotar, apagar; dadas imutáveis; grade
  completa válida vence; desistir perde.
  *Testes:*
  `SkyscrapersGameTest > placing and erasing digits updates grid`,
  `SkyscrapersGameTest > valid full grid wins`,
  `SkyscrapersGameTest > giving up loses`.
- **AC-5** — Métricas: `Tamanho`, `Jogadas`, `Conflitos`.
  *Testes:* `SkyscrapersGameTest > record carries size moves and conflicts`.
- **AC-6** — Tela: grade com pistas nas quatro bordas (topo, base,
  esquerda, direita), destaque de pistas satisfeitas/violadas e
  `DigitPad` da T25.
  *Testes:*
  `SkyscrapersScreenTest > edge clues render around the grid`,
  `SkyscrapersScreenTest > selecting a cell and digit fills it`.
- **AC-7** — Ícone `ic_game_skyscrapers.xml`
  ([[ADR-T21-1 Every game has its own icon]]): azul-aço `#004C8C`, três
  prédios de alturas crescentes vistos de lado com seta e número de
  visibilidade. Cor e desenho podem mudar no spec, desde que não repitam
  os de outro jogo e o branco tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-8** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists skyscrapers under logic`.

## Out of scope

- Garantia de solução única via resolvedor (toda solução que satisfaz
  todas as pistas reveladas é aceita).
- Visualização 3D dos prédios.

## Files owned

- `core/src/main/kotlin/**/games/skyscrapers/**` e testes
- `app/src/main/kotlin/**/ui/games/skyscrapers/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_skyscrapers.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [ ] spec — `docs(T43): specify skyscrapers acceptance criteria`
- [ ] tests — `test(T43): add failing tests for skyscrapers`
- [ ] models — `feat(T43): add skyscrapers types`
- [ ] behaviour — `feat(T43): implement skyscrapers`
- [ ] quality — `chore(T43): pass check`
- [ ] docs — `docs(T43): record skyscrapers log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N12).
