---
id: T13
title: Somas de linha e coluna
status: done
wave: 3
branch: task/T13-row-column-sums
depends_on: ["[[T03 Progressão de nível e histórico]]", "[[T05 Grade e tabuleiro comum]]"]
adrs: ["[[ADR-T10-1 Games reveal text on the result screen]]", "[[ADR-T11-1 Giving up is a game action that loses]]", "[[ADR-T21-1 Every game has its own icon]]"]
feature:
tutorial:
tags: [task, game, logic]
---

# T13 Somas de linha e coluna

## Goal

Grade de números com um alvo em cada linha e coluna. O jogador desliga
células até a soma das ligadas bater todos os alvos (soma de subconjuntos
em duas direções). Catálogo lógico-matemático, categoria A (L2 em
[[Primeira leva de jogos]]).

## Spec

Pacote `dev.game.core.games.sums`; id do jogo `sums`, nome "Somas de linha
e coluna", categoria Lógica, 5 níveis:

| Nível | Lado | Números |
|-------|------|---------|
| 1 | 4 | 1 a 9 |
| 2 | 5 | 1 a 9 |
| 3 | 5 | 1 a 19 |
| 4 | 6 | −19 a 19, sem zero |
| 5 | 7 | −19 a 19, sem zero |

Tipos: `SumsLevel(side, maxNumber, negatives)`;
`SumsAction.Toggle(cell)` e `SumsAction.GiveUp`;
`SumsState(numbers, on, rowTargets, colTargets, toggles, gaveUp)`;
`SumsParams(level, seed, numbers, solution)`; `SumsRules.rowSums`,
`colSums` e `solves`; `SumsGame.levelFor`.

- **AC-1** — Gerador construtivo: sorteia números e uma máscara de
  células ligadas (gabarito, `solution`) e calcula os alvos a partir dela.
  A partida começa com todas as células ligadas e nunca já resolvida (o
  gerador sorteia de novo nesse caso).
  *Testes:* `SumsGeneratorPropTest` (o gabarito satisfaz todos os alvos;
  números na faixa do nível; começa em jogo; mesma seed → mesmo
  tabuleiro; nível fora de 1..5 é erro).
- **AC-2** — Verificador `SumsRules.solves`: qualquer máscara que bata
  todos os alvos vence, mesmo diferente do gabarito.
  *Testes:* `SumsCheckerTest` (gabarito aceito; solução alternativa
  construída à mão aceita; uma célula a mais rejeitada; linha certa e
  coluna errada rejeitada; negativos somam).
- **AC-3** — Tocar liga/desliga a célula; vitória quando todas as linhas e
  colunas batem; "Desistir" é `Lost`; ação depois do fim é erro. A tela de
  resultado mostra o gabarito (`reveal`, ADR-T10-1): uma linha de texto
  por linha da grade, números separados por espaço e `·` no lugar das
  desligadas.
  *Testes:* `SumsGameTest`;
  `SumsScreenTest > give up loses the match`,
  `SumsScreenTest > reveal shows one solution row by row`.
- **AC-4** — Métricas: lado e toques, com os rótulos `Lado` e `Toques`
  (o contrato do jogo pede rótulos em português).
  *Testes:* `SumsGameTest > record carries toggles`.
- **AC-5** — Tela: um `GridBoard` de `(lado + 1) × (lado + 1)`: os números
  (desligada = esmaecida, estado "Ligada"/"Desligada"), os alvos na última
  coluna e na última linha com a soma atual junto de cada um, e o canto
  vazio. Alvo atingido fica destacado, com o estado
  "Soma S, alvo A, certo" (senão "Soma S, alvo A"). Acima, "Toques: N" e
  "Desistir"; tocar um alvo não faz nada.
  *Testes:* `SumsScreenTest > toggling updates row and column sums`,
  `SumsScreenTest > solving the board wins`.
- **AC-6** — Ícone `ic_game_sums.xml`
  ([[ADR-T21-1 Every game has its own icon]]): vermelho `#C62828`, grade 2
  × 2 de células com um sinal de soma e um alvo na ponta de uma linha e de
  uma coluna (grade menor que a 3 × 3 da proposta, para ler no tamanho do
  ícone).
  *Testes:* `GameIconsTest` (o jogo entra em `installedGames`),
  `MainActivityTest > main activity lists sums under logic`.

## Out of scope

- Modo contra o relógio; travar células (marca de "certeza").

## Files owned

- `core/src/main/kotlin/**/games/sums/**` e testes
- `app/src/main/kotlin/**/ui/games/sums/**` e testes
- `app/src/main/res/drawable/ic_game_sums.xml`
- registro do jogo: `installedGames` em `MainActivity.kt`, textos
  `sums_*` em `strings.xml` e o caso novo em `MainActivityTest.kt`

## Subtasks (one commit each)

- [x] spec — `docs(T13): specify row and column sums acceptance criteria`
- [x] tests — `test(T13): add failing tests for row and column sums`
- [x] models — `feat(T13): add row and column sums types`
- [x] behaviour — `feat(T13): implement row and column sums`
- [x] quality — `refactor(T13): read the rows once when adding columns`
- [x] docs — `docs(T13): record row and column sums log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03 e T05 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — T21: o ícone do jogo entrou no spec como AC-6 (regra do
  [[ADR-T21-1 Every game has its own icon]]).
- 2026-12-10 — Spec detalhado (batch). Arquivos de registro nomeados em
  *Files owned*.
- 2026-12-10 — Implementado (AC-1 a AC-6). `./gradlew check koverVerify`
  verde. Cobertura de linhas: `core` 100% (limiar 100) e `app` 96,8%
  (limiar 96, mantido).
- 2026-12-10 — Detalhes de tela que o spec não fixava: o texto do gabarito
  começa com "Uma solução (· = desligada):"; em cada alvo, o número grande
  é o alvo e o pequeno, abaixo, é a soma atual; alvo atingido ganha fundo
  na cor `tertiary`.
- 2026-12-10 — PENDENTE: testes instrumentados, com o celular plugado:
  `./gradlew connectedDebugAndroidTest`.
- 2026-12-10 — *Manual checks* (com o app instalado no celular):
  legibilidade da grade 8 × 8 do nível 5 (números negativos, alvo e soma);
  contraste entre célula ligada e desligada e do alvo atingido; ícone na
  tela inicial.
- 2026-12-10 — O dono pediu a integração da onda 4: status `done`,
  integrada na `main`. As decisões pendentes e checagens manuais acima
  continuam abertas para o dono conferir no celular.
