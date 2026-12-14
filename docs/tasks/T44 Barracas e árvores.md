---
id: T44
title: Barracas e árvores
status: ready
wave: 5
branch: task/T44-tents
depends_on: ["[[T05 Grade e tabuleiro comum]]", "[[T22 Opções de partida]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T44 Barracas e árvores

## Goal

Colocar barracas numa grade com árvores de modo que exista um
emparelhamento 1-para-1 entre barracas e árvores ortogonalmente
adjacentes, nenhuma barraca toque outra (nem na diagonal), e a contagem
de barracas em cada linha e coluna bata com os totais nas bordas.
Catálogo lógico-matemático (N21 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.tents` e `dev.game.app.ui.games.tents`. Id
`tents`, nome "Barracas e árvores", em Lógica. Usa `GridBoard` (T05) e
totais nas bordas (como na T13).

Opção (T22): `side` (lado da grade), valores 6, 8, 10, **visível**,
`fromLevel` = 6, 6, 8, 8, 10 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`):

| Nível | Lado padrão | Fração de pistas de borda reveladas |
|-------|-------------|-------------------------------------|
| 1 | 6 | 100 % |
| 2 | 6 | 100 % (maior densidade de árvores) |
| 3 | 8 | 100 % |
| 4 | 8 | 85 % |
| 5 | 10 | 80 % |

Gerador: com o `Rng` da seed, posiciona primeiro um conjunto de barracas
que não se tocam (nem em 8-vizinhança), e para cada barraca escolhe uma
casa ortogonal livre para colocar sua árvore. Depois calcula os totais
de barracas por linha e coluna (revelando conforme o nível) e descarta
barracas, entregando só as árvores e as pistas de borda.

**Sem sorte:** o verificador confere as regras (não o gabarito):
1. nenhuma barraca sobre árvore;
2. nenhuma dupla de barracas se toca em 8-vizinhança;
3. todos os totais revelados de linha e coluna batem;
4. existe emparelhamento perfeito entre o conjunto de barracas e o
   conjunto de árvores por adjacência ortogonal (verificado por
   emparelhamento bipartido máximo, ex.: Kuhn/Hopcroft-Karp).

Partida: tocar uma casa sem árvore alterna entre `Vazia → Barraca →
Grama (marcada como vazia) → Vazia`. Barracas que se tocam ou
linhas/colunas que estouram o total ficam destacadas. Vence quando todas
as regras acima são satisfeitas. "Desistir" é `Lost` e revela o
gabarito.

- **AC-1** — Gerador: árvores e barracas do gabarito formam solução
  válida (emparelhadas, sem barracas adjacentes em 8-vizinhança, totais
  corretos); mesma seed e opções → mesmo tabuleiro. Nível fora de `1..5`
  é erro.
  *Testes:*
  `TentsGeneratorPropTest > generated solution satisfies every rule for any seed level and side`,
  `TentsGeneratorPropTest > same seed yields same puzzle for any seed level and side`,
  `TentsGameTest > generate rejects a level outside the game`.
- **AC-2** — Verificador: aceita o gabarito e outro emparelhamento
  válido; rejeita barracas que se tocam na diagonal, contagem de linha
  ou coluna errada, e caso em que cada barraca toca uma árvore mas não
  existe emparelhamento 1-para-1 (duas barracas dividindo a mesma
  árvore única).
  *Testes:*
  `TentsCheckerTest > checker accepts any valid tent placement`,
  `TentsCheckerTest > checker rejects diagonal touch count mismatch and broken matching`.
- **AC-3** — Jogadas: tocar casa vazia cicla `Empty → Tent → Grass →
  Empty`; tocar árvore não muda nada; configuração válida vence;
  desistir perde.
  *Testes:*
  `TentsGameTest > tapping empty cell cycles tent and grass`,
  `TentsGameTest > tapping a tree does nothing`,
  `TentsGameTest > valid placement wins`,
  `TentsGameTest > giving up loses`.
- **AC-4** — Métricas: `Lado`, `Jogadas`, `Barracas`.
  *Testes:* `TentsGameTest > record carries side moves and tents`.
- **AC-5** — Tela: `GridBoard` com árvores, barracas, marca de grama,
  totais nas bordas direita/topo (ou esquerda/topo) e botão "Desistir".
  *Testes:*
  `TentsScreenTest > tapping an empty cell places a tent`,
  `TentsScreenTest > row and column targets are displayed`.
- **AC-6** — Ícone `ic_game_tents.xml`
  ([[ADR-T21-1 Every game has its own icon]]): verde-musgo `#33691E`,
  pinheiro estilizado ao lado de uma barraca triangular. Cor e desenho
  podem mudar no spec, desde que não repitam os de outro jogo e o branco
  tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-7** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists tents under logic`.

## Out of scope

- Preenchimento automático de grama em volta de barracas colocadas.
- Garantia de solução única.

## Files owned

- `core/src/main/kotlin/**/games/tents/**` e testes
- `app/src/main/kotlin/**/ui/games/tents/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_tents.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [ ] spec — `docs(T44): specify tents and trees acceptance criteria`
- [ ] tests — `test(T44): add failing tests for tents and trees`
- [ ] models — `feat(T44): add tents and trees types`
- [ ] behaviour — `feat(T44): implement tents and trees`
- [ ] quality — `chore(T44): pass check`
- [ ] docs — `docs(T44): record tents and trees log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N21).
