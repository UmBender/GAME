---
id: T26
title: Gaiolas aritméticas
status: todo
wave: 4
branch: task/T26-cages
depends_on: ["[[T22 Opções de partida]]", "[[T25 Quadrado latino com blocos]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T26 Gaiolas aritméticas

## Goal

Um quadrado latino N × N dividido em gaiolas. Cada gaiola mostra um alvo
e uma operação (ex.: `12×`, `3−`), e os números dela, combinados por essa
operação, dão o alvo. Junta fatoração e dedução. Catálogo
lógico-matemático, categoria B (N18 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.cages` e `dev.game.app.ui.games.cages`.
Reusa o gerador e as regras de `dev.game.core.latin` (sem blocos) e a
entrada `dev.game.app.ui.digits` da T25. Id `cages`, nome "Gaiolas
aritméticas", em Lógica.

Opção (T22): `size`, valores 4, 5, 6, 7, **visível**, `fromLevel` = 4, 4,
5, 6, 6 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`):

| Nível | Operações | Tamanho das gaiolas |
|-------|-----------|---------------------|
| 1 | + | 1–2 |
| 2 | + − | 1–3 |
| 3 | + − × | 1–3 |
| 4 | + − × ÷ | 1–3 |
| 5 | + − × ÷ | 1–4 |

Gerador, com o `Rng` da seed: sorteia o quadrado latino. Particiona a
grade em gaiolas conexas (crescimento aleatório por vizinhas ortogonais,
até o tamanho máximo do nível). No máximo 10 % das casas ficam em gaiolas
de uma casa, que mostram o próprio número, sem operação. Para cada gaiola,
sorteia uma operação do nível que seja válida: − e ÷ só em gaiolas de
duas casas (maior − menor; ÷ só se a divisão for exata). Calcula o alvo.

**Sem sorte:** o verificador confere as regras (quadrado latino e alvos
das gaiolas), não o gabarito. Toda solução válida vence.

Entrada, notas, conflito e "Desistir" como na T25. Uma gaiola completa
cujo resultado não bate fica destacada.

- **AC-1** — Gerador: tamanho da opção; as gaiolas cobrem a grade sem se
  sobrepor, são conexas e respeitam o tamanho do nível; operações só do
  nível; − e ÷ só em gaiolas de duas casas, ÷ exata; o gabarito bate todo
  alvo; mesma seed e opções → mesmo tabuleiro. Nível fora de `1..5` é erro.
  *Testes:*
  `CagesGeneratorPropTest > cages partition the grid into connected regions for any seed level and size`,
  `CagesGeneratorPropTest > operations and cage sizes fit the level for any seed level and size`,
  `CagesGeneratorPropTest > answer meets every cage target for any seed level and size`,
  `CagesGeneratorPropTest > same seed yields same puzzle for any seed level and size`,
  `CagesGameTest > generate rejects a level outside the game`.
- **AC-2** — Verificador de gaiola: tabela por operação (`+` em qualquer
  ordem; `−` e `÷` aceitam as duas ordens das casas; `×` com 1; gaiola de
  uma casa; quase-acertos rejeitados: soma a mais, divisão inexata).
  *Testes:* `CageCheckerTest > cage accepts values reaching its target`,
  `CageCheckerTest > cage rejects near misses`.
- **AC-3** — Verificador do tabuleiro: aceita o gabarito e outra solução
  válida (construída à mão num 4 × 4); rejeita repetição em linha ou coluna
  e uma gaiola errada.
  *Testes:* `CagesCheckerTest > checker accepts any valid solution`,
  `CagesCheckerTest > checker rejects near misses`.
- **AC-4** — Jogadas: preencher, apagar, anotar; tudo válido vence;
  desistir perde; ação depois do fim é erro.
  *Testes:* `CagesGameTest > valid full grid wins`,
  `CagesGameTest > giving up loses`,
  `CagesGameTest > action after the end is rejected`.
- **AC-5** — Métricas: `Tamanho`, `Jogadas`, `Conflitos`.
  *Testes:* `CagesGameTest > record carries size moves and conflicts`.
- **AC-6** — Tela: `GridBoard` com bordas grossas entre gaiolas e o alvo
  com a operação no canto da primeira casa de cada gaiola (a de cima, à
  esquerda), gaiola errada destacada, entrada de `ui.digits`.
  *Testes:* `CagesScreenTest > cage label shows target and operation`,
  `CagesScreenTest > wrong full cage is highlighted`.
- **AC-7** — Ícone `ic_game_cages.xml`
  ([[ADR-T21-1 Every game has its own icon]]): roxo-escuro `#4527A0`,
  grade 3 × 3 com contornos grossos de duas gaiolas e um rótulo "6×". Cor
  e desenho podem mudar no spec, desde que não repitam os de outro jogo e
  o branco tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-8** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists cages under logic`.

## Out of scope

- Gaiolas sem operação mostrada (variante "sem sinal").
- Mudanças no pacote `latin` ou em `ui.digits`, além de extensões
  compatíveis com a T25.

## Files owned

- `core/src/main/kotlin/**/games/cages/**` e testes
- `app/src/main/kotlin/**/ui/games/cages/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_cages.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [ ] spec — `docs(T26): specify cages acceptance criteria`
- [ ] tests — `test(T26): add failing tests for cages`
- [ ] models — `feat(T26): add cages types`
- [ ] behaviour — `feat(T26): implement cages`
- [ ] quality — `chore(T26): pass check`
- [ ] docs — `docs(T26): record cages log`

## Log

- 2026-12-10 — Aceita pelo dono em [[Segunda leva de jogos]] (N18).
