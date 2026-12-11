---
id: T08
title: Padrão visual
status: done
wave: 3
branch: task/T08-visual-pattern
depends_on: ["[[T03 Progressão de nível e histórico]]", "[[T04 Fases de exibição e recordação]]", "[[T05 Grade e tabuleiro comum]]"]
adrs: ["[[ADR-T08-1 Wrong pattern is reviewed on the board before the result]]"]
feature:
tutorial:
tags: [task, game, memory]
---

# T08 Padrão visual

## Goal

Uma grade com algumas células pintadas aparece por pouco tempo e some; o
jogador pinta as mesmas células e confirma. Catálogo de memória,
categoria 2 (M5 em [[Primeira leva de jogos]]).

## Spec

- **AC-1** — Gerador: o nível (1 a 12) define o lado da grade (3 a 8),
  quantas células pintar (de 3 até metade da grade) e a exposição:

  | Nível | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 |
  |---|---|---|---|---|---|---|---|---|---|---|---|---|
  | Lado | 3 | 3 | 4 | 4 | 5 | 5 | 6 | 6 | 7 | 7 | 8 | 8 |
  | Células | 3 | 4 | 5 | 6 | 9 | 11 | 14 | 16 | 20 | 24 | 28 | 32 |

  Níveis pares usam um padrão simétrico em relação a um eixo (vertical ou
  horizontal, sorteado pela seed); ímpares, aleatório (`axis == null`).
  Exposição: `1500 - 700 * (nível - 1) / 11` ms (1500 → 800).
  *Testes:* `VisualPatternGeneratorPropTest` (lado, quantidade exata de
  células dentro da grade, padrão simétrico de fato quando pedido, mesma
  seed → mesmo padrão, resposta certa vence),
  `VisualPatternGameTest > levels follow the table`.
- **AC-2** — Verificador: `Toggle` pinta/despinta; `Confirm` com o conjunto
  exato vence na hora. Com qualquer diferença a partida fica em revisão
  (nada mais pode ser pintado) e o `Finish` a encerra como derrota
  ([[ADR-T08-1 Wrong pattern is reviewed on the board before the result]]).
  Cada célula a mais ou a menos conta um erro na métrica (a escada da T03,
  padrão, só desce após duas derrotas seguidas).
  *Testes:* `VisualPatternCheckerTest` (exato, uma a mais, uma a menos,
  trocada, todas erradas),
  `VisualPatternGameTest > toggle paints and unpaints a cell`,
  `VisualPatternGameTest > actions out of turn are rejected`.
- **AC-3** — Métricas: `Lado` (side), `Células` (cells), `Erros` (errors).
  *Testes:* `VisualPatternGameTest > record carries size and errors`.
- **AC-4** — Tela: o padrão aparece pela exposição do nível (tabuleiro
  travado); depois o `GridBoard` alterna pintado/vazio no toque e o botão
  "Pronto" confirma. Se houver erro, a resposta certa aparece por cima da
  do jogador (células "Certa", "Faltou" e "Sobrando", com marcas além da
  cor) e o botão "Continuar" leva ao resultado.
  *Testes:* `VisualPatternScreenTest > toggled cells are confirmed`,
  `VisualPatternScreenTest > board locked while pattern shows`,
  `VisualPatternScreenTest > wrong answer shows the right cells over the player's`,
  `MainActivityTest > main activity lists visual pattern under memory`.

- **AC-5** — Ícone `ic_game_pattern.xml`
  ([[ADR-T21-1 Every game has its own icon]]): rosa `#AD1457`, grade 4 × 4
  com algumas células pintadas e um olho. Cor e desenho podem mudar no
  spec, desde que não repitam os de outro jogo e o branco tenha contraste
  de 4,5 : 1.
  *Testes:* `GameIconsTest` (o jogo entra em `installedGames`).

## Out of scope

- Grades não quadradas.

## Files owned

- `core/src/main/kotlin/**/games/pattern/**` e testes
- `app/src/main/kotlin/**/ui/games/pattern/**` e testes
- `app/src/main/res/drawable/ic_game_pattern.xml`
- registro do jogo em `installedGames` (`MainActivity.kt`)
- `app/src/main/res/values/strings.xml` (textos `pattern_*`)
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt` (o jogo na lista)

## Subtasks (one commit each)

- [x] spec — `docs(T08): specify visual pattern acceptance criteria`
- [x] tests — `test(T08): add failing tests for visual pattern`
- [x] models — `feat(T08): add visual pattern types`
- [x] behaviour — `feat(T08): implement visual pattern`
- [x] quality — `chore(T08): pass lint and coverage ratchet`
- [x] docs — `docs(T08): record visual pattern log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03, T04 e T05 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — T21: o ícone do jogo entrou no spec como AC-5 (regra do
  [[ADR-T21-1 Every game has its own icon]]).
- 2026-12-10 — DECISÃO PENDENTE DO DONO: onde mostrar a resposta certa "no
  resultado". Opções: revisão no próprio tabuleiro com botão "Continuar"
  (escolhida: não muda o contrato nem a tela de resultado), ou mudar a
  `ResultScreen` para desenhar o tabuleiro. Ver ADR-T08-1 (`proposed`).
- 2026-12-10 — DECISÃO PENDENTE DO DONO: tabela de níveis (12 níveis,
  células do AC-1; pares com lado par pedem quantidade par). Sem opções de
  partida: lado e quantidade seguem o nível.
- 2026-12-10 — Implementado. `./gradlew check` e `koverVerify` verdes
  (core 100%, app 97,04%; limiar do app subiu de 96 para 97 em
  `app/build.gradle.kts`). Sem bugs achados.
- 2026-12-10 — Testes instrumentados PENDENTE (sem aparelho no batch):
  `./gradlew connectedDebugAndroidTest`.
- 2026-12-10 — *Manual checks:* o tempo de exposição parece certo no
  celular; as marcas da revisão (✓ certa, ○ faltou, ✕ sobrando) são
  legíveis na grade 8 × 8. Confirmar o ADR-T08-1 (`proposed`).
- 2026-12-10 — O dono pediu a integração da onda 4: status `done`,
  integrada na `main`. As decisões pendentes e checagens manuais acima
  continuam abertas para o dono conferir no celular.
- 2026-12-10 — O dono aceitou o ADR-T08-1 (revisão no tabuleiro antes do
  resultado) e a tabela de níveis do AC-1. Decisões pendentes da T08
  resolvidas.
