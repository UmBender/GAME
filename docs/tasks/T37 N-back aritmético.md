---
id: T37
title: N-back aritmético
status: ready
wave: 5
branch: task/T37-arithmetic-nback
depends_on: ["[[T09 Dual N-Back]]", "[[T22 Opções de partida]]"]
adrs: []
feature:
tutorial:
tags: [task, game, memory]
---

# T37 N-back aritmético

## Goal

Uma sequência de números aparece um a um pelo relógio; a partir do passo
N + 1, o jogador informa a soma do número atual com o número exibido N
passos atrás. Treina memória de trabalho e atualização aritmética ao
mesmo tempo. Catálogo de memória (N3 em [[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.arithnback` e
`dev.game.app.ui.games.arithnback`. Id `arithmetic_nback`, nome "N-back
aritmético", em Memória. Reusa o ritmo pelo relógio da T04/T09
([[ADR-T04-1 Flash phases driven by the injected clock]]).

Opção (T22): `steps` (estímulos por partida), valores 12, 18, 24,
**visível**, `fromLevel` = 12, 12, 18, 18, 24 (níveis 1 a 5).

Tabela de níveis (`maxLevel = 5`):

| Nível | N | Faixa dos números | Intervalo (ms) |
|-------|---|-------------------|----------------|
| 1 | 1 | 1..9 | 3500 |
| 2 | 2 | 1..9 | 3500 |
| 3 | 2 | 1..15 | 3200 |
| 4 | 3 | 1..9 | 3200 |
| 5 | 3 | 1..15 | 3000 |

Gerador: sorteia `steps` números na faixa do nível com o `Rng` da seed.
Nos primeiros `N` passos o jogador apenas memoriza (não há resposta
esperada). A partir do passo `i ≥ N`, a resposta esperada é
`seq[i] + seq[i - N]`.

**Sem sorte:** todos os estímulos aparecem em ordem determinística;
quem mantém a fila de N números em mente acerta 100 %.

Partida: o jogador digita a soma no teclado numérico e confirma (ou a
resposta fecha ao atingir o valor / pressionar confirmar) antes do
próximo passo, ou avança quando responde. Um passo sem resposta quando o
relógio avança conta como erro. Vence se atingir pelo menos 80 % de
acertos nas `steps - N` perguntas. "Desistir" é `Lost`.

- **AC-1** — Gerador: gera `steps` números dentro da faixa do nível;
  mesma seed e opções → mesma sequência. Nível fora de `1..5` é erro.
  *Testes:*
  `ArithmeticNBackGeneratorPropTest > sequence stays within level bounds for any seed level and steps`,
  `ArithmeticNBackGeneratorPropTest > same seed yields same sequence for any seed level and steps`,
  `ArithmeticNBackGameTest > generate rejects a level outside the game`.
- **AC-2** — Verificador e pontuação: os primeiros N passos não pedem
  resposta; passo `i ≥ N` aceita `seq[i] + seq[i - N]` e rejeita qualquer
  outro valor; omissão no avanço do relógio conta erro; 80 %+ de acertos
  vence, abaixo disso perde; desistir perde.
  *Testes:*
  `ArithmeticNBackGameTest > first n steps only show numbers`,
  `ArithmeticNBackGameTest > answering sum of current and n-back counts as hit`,
  `ArithmeticNBackGameTest > wrong answer or timeout counts as miss`,
  `ArithmeticNBackGameTest > eighty percent accuracy wins`,
  `ArithmeticNBackGameTest > giving up loses`.
- **AC-3** — Métricas: `N`, `Acertos`, `Precisão` (%).
  *Testes:* `ArithmeticNBackGameTest > record carries n hits and accuracy`.
- **AC-4** — Tela: exibe o número atual, o indicador de passo e valor de
  N, teclado numérico para responder após os N passos iniciais e botão
  "Desistir".
  *Testes:*
  `ArithmeticNBackScreenTest > clock advances through initial steps`,
  `ArithmeticNBackScreenTest > submitting the sum records a hit`.
- **AC-5** — Ícone `ic_game_arithmetic_nback.xml`
  ([[ADR-T21-1 Every game has its own icon]]): verde-petróleo `#00574B`,
  sinal `+` com seta curva voltando N casas. Cor e desenho podem mudar
  no spec, desde que não repitam os de outro jogo e o branco tenha
  contraste.
  *Testes:* `GameIconsTest`.
- **AC-6** — O jogo está instalado: aparece na Home, em Memória.
  *Testes:* `MainActivityTest > main activity lists arithmetic nback under memory`.

## Out of scope

- Outras operações além de soma (subtração ou multiplicação).
- Áudio / TTS dos números.

## Files owned

- `core/src/main/kotlin/**/games/arithnback/**` e testes
- `app/src/main/kotlin/**/ui/games/arithnback/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_arithmetic_nback.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [ ] spec — `docs(T37): specify arithmetic n-back acceptance criteria`
- [ ] tests — `test(T37): add failing tests for arithmetic n-back`
- [ ] models — `feat(T37): add arithmetic n-back types`
- [ ] behaviour — `feat(T37): implement arithmetic n-back`
- [ ] quality — `chore(T37): pass check`
- [ ] docs — `docs(T37): record arithmetic n-back log`

## Log

- 2026-12-14 — Aceita pelo dono a partir de [[Segunda leva de jogos]] (N3).
