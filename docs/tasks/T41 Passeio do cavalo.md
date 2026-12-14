---
id: T41
title: Passeio do cavalo
status: ready
wave: 5
branch: task/T41-knight-tour
depends_on: ["[[T05 Grade e tabuleiro comum]]", "[[T22 Opções de partida]]"]
adrs: []
feature:
tutorial:
tags: [task, game, logic]
---

# T41 Passeio do cavalo

## Goal

Mover um cavalo de xadrez por um tabuleiro N × N visitando cada casa
exatamente uma vez, a partir de uma casa inicial sorteada. Treina
planejamento antecipado e heurística de grau mínimo (Warnsdorff).
Catálogo lógico-matemático (N7 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.knighttour` e
`dev.game.app.ui.games.knighttour`. Id `knight_tour`, nome "Passeio do
cavalo", em Lógica. Usa `GridBoard` (T05).

Opção (T22): `side` (lado do tabuleiro), valores 5, 6, 7, 8,
**visível**, `fromLevel` = 5, 6, 6, 7, 8 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`):

| Nível | Lado padrão | Dica de alcançáveis | Regra de fechamento |
|-------|-------------|---------------------|---------------------|
| 1 | 5 | sim | passeio aberto |
| 2 | 6 | sim | passeio aberto |
| 3 | 6 | não | passeio aberto |
| 4 | 7 | não | passeio aberto |
| 5 | 8 | não | passeio aberto |

Gerador: sorteia a casa inicial com o `Rng` da seed entre as casas a
partir das quais existe um passeio completo (em tabuleiros `5 × 5` e
`7 × 7` a soma `row + col` precisa ser par para existir passeio aberto;
em `6 × 6` e `8 × 8` qualquer casa tem passeio). Valida ou constrói um
passeio testemunha determinístico (heurística de Warnsdorff com
backtracking limitado) para garantir existência.

**Sem sorte:** informação completa; qualquer sequência válida de saltos
de cavalo que visite todas as `side²` casas vence, e o gerador garante
que existe pelo menos uma.

Partida: o cavalo começa na casa inicial (passo 1). O jogador toca uma
casa não visitada a distância de salto de cavalo (`|Δr|·|Δc| = 2`) para
avançar. Há botão "Desfazer" (remove o último passo, exceto o inicial)
e "Desistir" (`Lost`). Vence ao visitar todas as `side²` casas.

- **AC-1** — Gerador: casa inicial dentro do tabuleiro com passeio
  válido garantido; mesma seed e opções → mesma casa inicial. Nível
  fora de `1..5` é erro.
  *Testes:*
  `KnightTourGeneratorPropTest > start cell admits a complete tour for any seed level and side`,
  `KnightTourGeneratorPropTest > same seed yields same start for any seed level and side`,
  `KnightTourGameTest > generate rejects a level outside the game`.
- **AC-2** — Regras de salto: aceita exatamente os 8 saltos em L dentro
  do tabuleiro para casas não visitadas e rejeita casas adjacentes,
  diagonais ou já visitadas.
  *Testes:* `KnightTourRulesTest > legal moves match unvisited knight jumps`.
- **AC-3** — Jogo: salto válido avança e numera a casa; salto inválido é
  ignorado/rejeitado; desfazer volta um passo; visitar todas as casas
  vence; desistir perde.
  *Testes:*
  `KnightTourGameTest > valid jump advances the knight`,
  `KnightTourGameTest > undo steps back one move`,
  `KnightTourGameTest > visiting every cell wins`,
  `KnightTourGameTest > giving up loses`.
- **AC-4** — Métricas: `Lado`, `Visitadas`, `Desfeitas`.
  *Testes:* `KnightTourGameTest > record carries side visited and undos`.
- **AC-5** — Tela: `GridBoard` numerando as casas visitadas, destacando
  a posição atual do cavalo (e casas alcançáveis nos níveis 1–2), com
  botões "Desfazer" e "Desistir".
  *Testes:*
  `KnightTourScreenTest > tapping a reachable knight cell moves there`,
  `KnightTourScreenTest > undo button restores previous position`.
- **AC-6** — Ícone `ic_game_knight_tour.xml`
  ([[ADR-T21-1 Every game has its own icon]]): marrom-café `#4E342E`,
  silhueta de cavalo com seta em L sobre casas de tabuleiro. Cor e
  desenho podem mudar no spec, desde que não repitam os de outro jogo e
  o branco tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-7** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists knight tour under logic`.

## Out of scope

- Exigência de passeio fechado (reencontrar a casa inicial no último
  salto).
- Destaque automático de grau de Warnsdorff nas casas.

## Files owned

- `core/src/main/kotlin/**/games/knighttour/**` e testes
- `app/src/main/kotlin/**/ui/games/knighttour/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_knight_tour.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [ ] spec — `docs(T41): specify knight tour acceptance criteria`
- [ ] tests — `test(T41): add failing tests for knight tour`
- [ ] models — `feat(T41): add knight tour types`
- [ ] behaviour — `feat(T41): implement knight tour`
- [ ] quality — `chore(T41): pass check`
- [ ] docs — `docs(T41): record knight tour log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N7).
