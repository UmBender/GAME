---
id: T15
title: Blitz binário
status: done
wave: 3
branch: task/T15-binary-blitz
depends_on: ["[[T03 Progressão de nível e histórico]]"]
adrs: ["[[ADR-T15-1 Timed games read the match clock]]"]
feature:
tutorial:
tags: [task, game, logic]
---

# T15 Blitz binário

## Goal

Rodada de 60 s de conversões e operações bit a bit, no formato do popis:
a resposta é aceita sem Enter assim que fica certa, e o placar é o número
de acertos. Catálogo lógico-matemático, categoria A (L4 em
[[Primeira leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.binary` e `dev.game.app.ui.games.binary`. O
tempo chega ao jogo pelas ações (`atMillis` desde o início da rodada) e o
desenho lê o relógio da partida pelo `LocalMatchClock`:
[[ADR-T15-1 Timed games read the match clock]].

Tabela de níveis (`maxLevel = 7`, rodada de 60 s, meta de 10 acertos em
todos os níveis):

| Nível | Questões | Bits | Base dos operandos e da resposta |
|-------|----------|------|----------------------------------|
| 1 | binário → decimal | 4 | — |
| 2 | decimal → binário | 4 | — |
| 3 | hexadecimal → decimal ou decimal → hexadecimal | 8 | — |
| 4 | `AND`, `OR`, `XOR` | 8 | binário |
| 5 | `<<`, `>>` (deslocamento de 1 a 3) | 8 | binário |
| 6 | `AND`, `OR`, `XOR`, `<<`, `>>` | 8 | binário |
| 7 | `AND`, `OR`, `XOR`, `<<`, `>>` | 16 | hexadecimal |

Operandos ficam em `0 until 2^bits`. O deslocamento para a esquerda não é
cortado nos bits do nível (`11111111 << 3` = `11111111000`); números
negativos ficam fora. A questão `i` da partida (contando de 0) vem de uma
seed derivada da seed da partida e de `i`, então a seed e o número da
questão a reproduzem. A questão aparece com os operandos na base pedida
(binário com zeros à esquerda até os bits do nível; hexadecimal em
maiúsculas); a quantidade de um deslocamento aparece em decimal.

- **AC-1** — Gerador por nível, pela tabela.
  *Testes:*
  `BinaryGeneratorPropTest > operands fit the bits of the level for any seed level and index`,
  `BinaryGeneratorPropTest > canonical answer is accepted for any seed level and index`,
  `BinaryGeneratorPropTest > same seed yields same question for any seed level and index`,
  `BinaryBlitzGameTest > levels go from four-bit binary to sixteen-bit operations`,
  `BinaryBlitzGameTest > generate rejects a level outside the game`.
- **AC-2** — Verificador: aceita a resposta na base pedida, ignorando
  zeros à esquerda e caixa do hexa; rejeita a base errada, sinais,
  prefixos, espaços e o texto vazio.
  *Testes:* `BinaryCheckerTest > checker accepts the answer in the asked base`
  (tabela: `0101` = `101`, `ff` = `FF`, `007` = `7`, `000` = `0`),
  `BinaryCheckerTest > checker rejects near misses and the wrong base`
  (decimal no lugar de binário, binário no lugar de decimal, `+101`,
  `0x1F`, um a mais, vazio).
- **AC-3** — Rodada: termina em 60 s (a primeira ação com `atMillis ≥
  60 000`); vence com acertos ≥ meta do nível (10), senão perde. A
  resposta é conferida a cada tecla: certa, conta o acerto e passa na hora
  para a próxima questão; errada, fica digitada. Resposta depois do fim
  da rodada não conta.
  *Testes:* `BinaryBlitzGameTest > round ends at duration`,
  `BinaryBlitzGameTest > reaching target wins`,
  `BinaryBlitzGameTest > missing the target loses`,
  `BinaryBlitzGameTest > correct answer moves to the next question`,
  `BinaryBlitzGameTest > wrong answer keeps the question and the typed text`,
  `BinaryBlitzGameTest > answer after the round is ignored`.
- **AC-4** — Métricas: `Acertos`, `Média (ms)` (tempo médio por acerto,
  da questão aparecer à resposta aceita), `Mais lenta (ms)` e
  `Mais lenta (nº)` (o número da questão, a partir de 1, que com a seed da
  partida a reproduz; métricas são inteiras e a seed de uma questão não
  cabe num `Int`). Sem acertos, as três de tempo valem 0.
  *Testes:* `BinaryBlitzGameTest > record carries correct and mean time`.
- **AC-5** — Tela: tempo restante ("Tempo: 0:42"), acertos e meta
  ("Acertos: 3 de 10"), a questão e o que ela pede ("binário → decimal",
  "resposta em binário"), o texto digitado, teclado adequado à base da
  resposta (0/1, 0–9 ou 0–9 e A–F) e "Apagar". Aceite automático, próxima
  questão na hora; a partida acaba sozinha quando o tempo zera.
  *Testes:* `BinaryScreenTest > correct answer advances without enter`,
  `BinaryScreenTest > keypad matches answer base`,
  `BinaryScreenTest > erase removes the last digit`,
  `BinaryScreenTest > round ends when time runs out`.
- **AC-6** — O desenho de um jogo lê o relógio da partida
  (`LocalMatchClock`, ADR-T15-1).
  *Testes:* `MatchScreenTest > game content reads the match clock`.
- **AC-7** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists binary blitz under logic`,
  `HomeFlowTest > appLaunchesOnHome` (instrumentado).

## Out of scope

- Complemento de dois e números negativos.
- Pular uma questão.

## Files owned

- `core/src/main/kotlin/**/games/binary/**` e testes
- `app/src/main/kotlin/**/ui/games/binary/**` e testes
- registro do jogo em `GameRegistry` e no mapa de telas:
  `app/src/main/kotlin/dev/game/app/MainActivity.kt` (`installedGames`).
- `app/src/main/res/values/strings.xml` — textos da tela.
- Relógio da partida (ADR-T15-1):
  `app/src/main/kotlin/dev/game/app/ui/match/MatchScreen.kt`,
  `app/src/main/kotlin/dev/game/app/ui/match/LocalMatchClock.kt` e
  `app/src/test/kotlin/dev/game/app/ui/match/MatchScreenTest.kt`.
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`,
  `app/src/androidTest/kotlin/dev/game/app/HomeFlowTest.kt` (AC-7).
- `app/build.gradle.kts` — limiar de cobertura do `:app`, se ela subir.
- `docs/decisions/ADR-T15-1 Timed games read the match clock.md`

## Subtasks (one commit each)

- [x] spec — `docs(T15): specify binary blitz acceptance criteria`
- [x] tests — `test(T15): add failing tests for binary blitz`
- [x] models — `feat(T15): add binary blitz types`
- [x] behaviour — `feat(T15): implement binary blitz`
- [x] quality — `chore(T15): pass lint and coverage ratchet`
- [x] docs — `docs(T15): record binary blitz log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — Branch `task/T15-binary-blitz` sai de `task/T10-hidden-code`
  (branches empilhadas, trabalho sem acompanhamento do dono).
- 2026-12-09 — Spec detalhado. **DECISÃO PENDENTE DO DONO:**
  - como o desenho de um jogo lê o relógio e como o tempo entra num jogo
    puro: [[ADR-T15-1 Timed games read the match clock]] (`proposed`);
  - a tabela de 7 níveis, com 16 bits em hexadecimal no último (16 dígitos
    binários por operando ficariam longos demais na tela);
  - a meta fixa de 10 acertos em todos os níveis: o spec dizia "começa em
    10" e não dizia como cresce. As questões é que ficam mais difíceis, e
    a escada de nível ajusta o resto;
  - "slowest (com seed da questão)" virou o número da questão: a seed de
    uma questão é um `Long` e as métricas são `Int`, mas o número da
    questão e a seed da partida a reproduzem;
  - o deslocamento para a esquerda não é cortado nos bits do nível.
  As métricas usam rótulos em português, como as da T10.
- 2026-12-09 — **Testes além dos nomeados no spec:**
  `BinaryCheckerTest > base writes a value padded and in capitals`,
  `BinaryBlitzGameTest > game is a logic game named binary blitz`,
  `BinaryBlitzGameTest > operations compute their answer`,
  `BinaryBlitzGameTest > record without correct answers has zero times` e,
  num commit `test` próprio depois do comportamento, `BinaryTextsTest`
  (texto das questões em cada base, teclas por base, arredondamento do
  tempo). O `BinaryTextsTest` cobre o que os testes de tela só tocavam em
  parte: com ele a cobertura do `:app` subiu em vez de cair.
- 2026-12-09 — **Implementação:** a seed da questão `i` é o `i`-ésimo
  valor da sequência do `Rng` da seed da partida. O verificador aceita só
  os dígitos da base (sem sinal, prefixo ou espaço) e compara o texto sem
  os zeros à esquerda com a resposta escrita na base. Uma ação com
  `atMillis ≥ 60 000` só avança o tempo, e a rodada acaba nela. A tela
  guarda o instante em que a rodada começou, pede quadros enquanto ela
  corre, atualiza o tempo restante e manda o `Tick` quando o tempo zera.
  As questões de conversão mostram a base como subscrito ("0101₂"). Isso
  também evita que o texto da questão seja igual ao de uma tecla. Os
  testes de tela usam a tela de 360 × 640 dp, como os da T10.
- 2026-12-09 — **Cobertura:** o `:app` foi de 93,93% para 94,82%, e o
  limiar foi de 93% para 94%.
- 2026-12-09 — **Gates:**
  - `./gradlew check`: verde no último commit. 202 testes: core 143
    (incluindo 26 de propriedade), app 59 (Robolectric).
  - `./gradlew koverVerify`: verde. `:core` 100%; `:app` 94,82% (limiar
    94%).
  - `./gradlew :core:test -Pfuzz`: verde, 100 000 iterações, seed
    `-3008117870829072525`.
  - `./gradlew connectedDebugAndroidTest`: **PENDENTE**. O aparelho
    conectado agora (modelo 24094RAD4G, outro que o da T10) recusou a
    instalação com `INSTALL_FAILED_USER_RESTRICTED`: ele pede confirmação
    na tela para instalar por USB, e não havia ninguém para tocar. Nenhum
    teste instrumentado rodou (0 testes, apesar do código de saída 0). Rodar
    de novo com o dono presente.
- 2026-12-09 — Revisão aprovada pelo dono, que aceitou as decisões
  marcadas como pendentes neste *Log* e o [[ADR-T15-1 Timed games read the match clock]] (agora `accepted`). Testes instrumentados rodados no aparelho depois da integração (ver o merge da T12). Status `done`, integrada na `main`.
