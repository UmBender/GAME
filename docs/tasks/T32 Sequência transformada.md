---
id: T32
title: Sequência transformada
status: done
wave: 4
branch: task/T32-transformed-sequence
depends_on: ["[[T22 Opções de partida]]"]
adrs: []
feature:
tutorial:
tags: [task, game, memory]
---

# T32 Sequência transformada

## Goal

Casas de uma grade acendem uma a uma, numa sequência que cresce uma casa
por rodada. O jogador repete a sequência, mas **transformada**: na mesma
ordem, invertida, espelhada ou girada, conforme o nível. Junta memória de
trabalho e manipulação espacial. Catálogo de memória, categoria 2 (N30 em
[[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.sequence` e `dev.game.app.ui.games.sequence`.
Id `transformed_sequence`, nome "Sequência transformada", em Memória.
Grade da T05; a exibição usa as fases da T04
([[ADR-T04-1 Flash phases driven by the injected clock]]).

Sem opções visíveis. Declara a opção oculta `target` (comprimento a
alcançar) = 8 em todos os níveis, para poder ser exposta depois (T22).

Tabela de níveis (`maxLevel = 6`):

| Nível | Grade | Transformação | Aceso / intervalo (ms) |
|-------|-------|---------------|------------------------|
| 1 | 3 × 3 | nenhuma (repetir) | 600 / 250 |
| 2 | 3 × 3 | ordem inversa | 600 / 250 |
| 3 | 3 × 3 | espelho horizontal (esquerda ↔ direita) | 600 / 250 |
| 4 | 4 × 4 | giro de 90° no sentido horário | 600 / 250 |
| 5 | 4 × 4 | espelho + ordem inversa | 500 / 200 |
| 6 | 4 × 4 | uma das anteriores, sorteada e mostrada antes de cada rodada | 500 / 200 |

Gerador: a sequência inteira (comprimento `target`) é sorteada no início
com o `Rng` da seed, e a rodada `r` mostra os `r + 1` primeiros passos
(começa com 2 casas na rodada 1). A mesma casa pode repetir, mas não duas
vezes seguidas. No nível 6, a transformação de cada rodada também vem da
seed, sorteada uniformemente entre as cinco transformações dos níveis 1–5.

**Sem sorte:** a sequência e a transformação são mostradas inteiras antes
da resposta.

Partida: rodada = exibição → resposta. O jogador toca as casas da
sequência transformada, e cada toque é conferido na hora. O primeiro
toque errado perde a partida e revela a resposta esperada na tela de
resultado via `PlayableGame.reveal` ([[ADR-T10-1 Games reveal text on the result screen]]).
Completar a rodada passa à seguinte, mais longa. Vence ao completar a
rodada de comprimento `target`. A transformação vigente fica escrita na
tela durante a exibição e a resposta ("Repita na ordem", "Repita
invertido", "Repita espelhado", "Repita girado 90°" ou "Repita
espelhado e invertido"). Ao tocar durante a resposta, a casa acende
brevemente pelo relógio da partida (200 ms) como retorno visual.

- **AC-1** — Transformações: tabela por transformação numa grade 3 × 3 e
  4 × 4 (casa e ordem esperadas para uma sequência conhecida).
  *Testes:* `SequenceTransformTest > each transform maps cells and order as expected`.
- **AC-2** — Gerador: sequência de comprimento `target`, sem a mesma casa
  duas vezes seguidas, dentro da grade do nível; mesma seed → mesma
  sequência e transformações. Nível fora de `1..6` é erro.
  *Testes:*
  `SequenceGeneratorPropTest > sequence fits the grid without immediate repeats for any seed and level`,
  `SequenceGeneratorPropTest > same seed yields same sequence for any seed and level`,
  `SequenceGeneratorPropTest > canonical answer wins for any seed and level`,
  `SequenceGameTest > generate rejects a level outside the game`.
- **AC-3** — Jogo: a resposta certa passa de rodada; um toque errado
  perde; completar `target` vence; toque durante a exibição é ignorado;
  desistir perde.
  *Testes:* `SequenceGameTest > correct answer moves to a longer round`,
  `SequenceGameTest > wrong tap loses`,
  `SequenceGameTest > completing the target length wins`,
  `SequenceGameTest > taps during display are ignored`,
  `SequenceGameTest > giving up loses`.
- **AC-4** — Métricas: `Rodadas` (rodadas completas), `Comprimento`
  (maior sequência acertada).
  *Testes:* `SequenceGameTest > record carries rounds and length`.
- **AC-5** — Tela: grade com casas que acendem pelo relógio, a
  transformação escrita acima ("Repita invertido"), toque com retorno
  visual.
  *Testes:* `SequenceScreenTest > cells light up with the clock`,
  `SequenceScreenTest > answering a round starts the next one`.
- **AC-6** — Ícone `ic_game_transformed_sequence.xml`
  ([[ADR-T21-1 Every game has its own icon]]): caramelo `#7B3F00`, grade
  3 × 3 com três casas numeradas e uma seta curva de giro. Cor e desenho
  podem mudar no spec, desde que não repitam os de outro jogo e o branco
  tenha contraste.
  *Testes:* `GameIconsTest`.
- **AC-7** — O jogo está instalado: aparece na Home, em Memória.
  *Testes:* `MainActivityTest > main activity lists transformed sequence under memory`.

## Out of scope

- Som ou cores por casa (a variante clássica de quatro cores).
- Transformação aritmética de posição (deslocar em k casas).

## Files owned

- `core/src/main/kotlin/**/games/sequence/**` e testes
- `app/src/main/kotlin/**/ui/games/sequence/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_transformed_sequence.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [x] spec — `docs(T32): specify transformed sequence acceptance criteria`
- [x] tests — `test(T32): add failing tests for transformed sequence`
- [x] models — `feat(T32): add transformed sequence types`
- [x] behaviour — `feat(T32): implement transformed sequence`
- [x] quality — `chore(T32): pass check`
- [x] docs — `docs(T32): record transformed sequence log`

## Log

- 2026-12-10 — Aceita pelo dono em [[Segunda leva de jogos]] (N30).
- 2026-12-14 — Spec refinado para a implementação: revelação via `PlayableGame.reveal` ([[ADR-T10-1 Games reveal text on the result screen]]), sorteio uniforme das 5 transformações no nível 6 e retorno visual do toque de 200 ms pelo relógio da partida.
- 2026-12-14 — TEST REPAIR: `SequenceGeneratorPropTest > sequence fits the grid without immediate repeats for any seed and level`, faltavam parênteses em `(0 until expectedSide)` ao passar para `shouldBeInRange`, AC-2.
- 2026-12-14 — BLOCKED (batch, env): Faltam `ANDROID_HOME` (ausente no ambiente do sandbox e sem `local.properties`) e o componente `build-tools;36.0.0` em `/home/bender/.local/share/android-sdk` (apenas `35.0.0` e `37.0.0` estão instalados, e a pasta da SDK é só leitura no sandbox). Tentado `./gradlew :core:compileKotlin :core:compileTestKotlin compileDebugKotlin compileDebugUnitTestKotlin` com e sem `ANDROID_HOME=/home/bender/.local/share/android-sdk`: `:core` compila, mas `:app:compileDebugKotlin` falha tentando instalar `build-tools;36.0.0`. Correção recomendada: instalar `build-tools;36.0.0` via `sdkmanager "build-tools;36.0.0"` (ou criar `local.properties` / fixar `buildToolsVersion = "37.0.0"` na `main` se for a intenção do [[ADR-T01-2 Compile against SDK 37]]) e rodar `./gradlew check` na `main` antes de retomar o batch.
- 2026-12-14 — Desbloqueada após merge da `main` (`buildToolsVersion = "37.0.0"` e ajustes do sandbox). Implementados `SequenceTransform`, `SequenceParams`, `SequenceState`, `SequenceGame` e `SequenceScreen` (com fases da T04, retorno visual de 200 ms pelo relógio e revelação da resposta esperada via `PlayableGame.reveal`). Sem desvios do spec.
- 2026-12-14 — `./gradlew check` e `./gradlew koverVerify` verdes: `:core` em 100% de cobertura de linhas e `:app` em 98,26% (limiar em `app/build.gradle.kts` elevado de 97 para 98).
- 2026-12-14 — PENDENTE (testes instrumentados no aparelho): `./gradlew connectedDebugAndroidTest` (não roda no sandbox sem aparelho conectado).
- 2026-12-14 — Manual checks: sensação de tempo dos flashes (600/250 ms e 500/200 ms), legibilidade do enunciado de transformação acima da grade e aparência do ícone `ic_game_transformed_sequence` na Home.
- 2026-12-14 — O dono pediu a integração das tasks do batch: status `done`,
  integrada na `main`. As checagens manuais acima continuam abertas para
  o dono conferir no celular.
