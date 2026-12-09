---
id: T06
title: Span de dígitos
status: done
wave: 3
branch: task/T06-digit-span
depends_on: ["[[T03 Progressão de nível e histórico]]", "[[T04 Fases de exibição e recordação]]"]
adrs: ["[[ADR-T04-1 Flash phases driven by the injected clock]]", "[[ADR-T15-1 Timed games read the match clock]]"]
feature:
tutorial:
tags: [task, game, memory]
---

# T06 Span de dígitos

## Goal

Dígitos aparecem um a um e somem; o jogador digita a sequência na ordem
(modo direto) ou de trás para frente (modo inverso). O tamanho cresce com o
nível. Catálogo de memória, categoria 1 (M3 em [[Primeira leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.digitspan` e `dev.game.app.ui.games.digitspan`.
A exibição usa as fases da T04 ([[ADR-T04-1 Flash phases driven by the injected clock]])
com `Exposure.Sequence(k, aceso, 250 ms)`; o desenho cria as fases com o
relógio da partida ([[ADR-T15-1 Timed games read the match clock]]).

Níveis `1..10`: `k = nível + 2` dígitos (3 a 12); tempo aceso
`1000 − (nível − 1) × 500 / 9` ms, em inteiros (1000, 944, 888, 833, 777,
722, 666, 611, 555, 500); 250 ms apagado entre dois dígitos. Do nível 5 em
diante, o modo (direto ou inverso) sai da seed, metade das partidas para
cada lado; antes do nível 5 é sempre direto.

A resposta é a lista de dígitos digitada. A tela a envia sozinha quando o
K-ésimo dígito é digitado, sem botão de enviar; antes disso, "Apagar"
corrige. O verificador compara com a sequência (ou com a invertida, no
modo inverso), e a primeira posição diferente, contando de 1, é o erro.

- **AC-1** — Gerador: nível `n` dá `k = n + 2` dígitos (3 a 12), sem dígito
  igual ao anterior; modo inverso a partir do nível 5, sorteado pela seed.
  Tempo aceso cai de 1000 ms para 500 ms ao longo dos níveis.
  *Testes:*
  `DigitSpanGeneratorPropTest > sequence has k digits without equal neighbours for any seed and level`,
  `DigitSpanGeneratorPropTest > canonical answer wins for any seed and level`,
  `DigitSpanGeneratorPropTest > same seed yields same params for any seed and level`,
  `DigitSpanGeneratorPropTest > reverse mode appears only from level five for any seed`,
  `DigitSpanGameTest > lit time falls from one second to half a second`,
  `DigitSpanGameTest > levels from five draw both modes`,
  `DigitSpanGameTest > generate rejects a level outside the game`.
- **AC-2** — Verificador: aceita só a sequência exata (ou a invertida no
  modo inverso); erro na primeira posição diferente encerra com `Lost`.
  *Testes:* `DigitSpanCheckerTest > checker finds the first wrong position`
  (tabela: certa, inverso certo, um dígito trocado, faltando, sobrando,
  direto no lugar do inverso),
  `DigitSpanGameTest > right answer wins`,
  `DigitSpanGameTest > wrong answer loses`,
  `DigitSpanGameTest > answer of the wrong length or after the end is rejected`.
- **AC-3** — Métricas: `Dígitos` (k), `Inverso` (1 no modo inverso, 0 no
  direto) e `Erro na posição` (0 sem erro).
  *Testes:* `DigitSpanGameTest > record carries span and mode`.
- **AC-4** — Tela: exibição pelo `FlashHost` (um dígito por vez, grande),
  o modo ("Digite na mesma ordem" ou "Digite na ordem inversa"), o que
  já foi digitado ("1 2 _"), depois teclado numérico 0–9 com "Apagar";
  acerta ao completar `k` dígitos, sem botão de enviar.
  *Testes:* `DigitSpanScreenTest > full correct entry wins`,
  `DigitSpanScreenTest > keypad disabled while digits show`,
  `DigitSpanScreenTest > digits show one at a time`,
  `DigitSpanScreenTest > wrong entry loses at its first wrong digit`,
  `DigitSpanScreenTest > erase removes the last digit`.
- **AC-5** — O jogo está instalado: aparece na Home, em Memória.
  *Testes:* `MainActivityTest > main activity lists digit span under memory`,
  `HomeFlowTest > appLaunchesOnHome` (instrumentado).

## Out of scope

- Letras ou palavras; áudio.

## Files owned

- `core/src/main/kotlin/**/games/digitspan/**` e testes
- `app/src/main/kotlin/**/ui/games/digitspan/**` e testes
- registro do jogo em `GameRegistry` e no mapa de telas:
  `app/src/main/kotlin/dev/game/app/MainActivity.kt` (`installedGames`).
- `app/src/main/res/values/strings.xml` — textos da tela.
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`,
  `app/src/androidTest/kotlin/dev/game/app/HomeFlowTest.kt` (AC-5).
- `app/build.gradle.kts` — limiar de cobertura do `:app`, se ela subir.

## Subtasks (one commit each)

- [x] spec — `docs(T06): specify digit span acceptance criteria`
- [x] tests — `test(T06): add failing tests for digit span`
- [x] models — `feat(T06): add digit span types`
- [x] behaviour — `feat(T06): implement digit span`
- [x] quality — `chore(T06): pass lint, format and coverage ratchet`
- [x] docs — `docs(T06): record digit span log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03 e T04 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — Branch `task/T06-digit-span` sai de `task/T15-binary-blitz`
  (branches empilhadas, trabalho sem acompanhamento do dono). Usa o
  `LocalMatchClock` do ADR-T15-1, ainda `proposed`.
- 2026-12-09 — Spec detalhado. **DECISÃO PENDENTE DO DONO:**
  - "modo inverso em partidas alternadas": o gerador só conhece nível e
    seed, então do nível 5 em diante o modo sai da seed (metade das
    partidas para cada lado). Alternar de verdade pediria o histórico no
    `generate` (mudança do contrato, ADR-T02-1);
  - 250 ms apagado entre dígitos (o spec só fixava o tempo aceso) e a
    queda linear do tempo aceso entre os níveis 1 e 10;
  - "erro na primeira posição diferente" convive com "Apagar": a resposta
    é conferida inteira quando o K-ésimo dígito é digitado, e o erro é a
    primeira posição diferente dela.
  As métricas usam rótulos em português, como as da T10.
- 2026-12-09 — **Testes além dos nomeados no spec:**
  `DigitSpanCheckerTest > mode orders the expected answer` e
  `DigitSpanGameTest > game is a memory game named digit span`.
- 2026-12-09 — **Implementação:** o primeiro dígito sai de `0..9`; cada
  um dos seguintes sai entre os nove diferentes do anterior (sorteia
  `0..8` e pula o anterior). O modo é sorteado depois dos dígitos, só do
  nível 5 em diante. O tempo aceso é a reta de 1000 a 500 ms arredondada
  para baixo. O verificador devolve a primeira posição diferente
  (dígito faltando ou sobrando conta na sua posição); o `apply` só aceita
  respostas com `k` dígitos de 0 a 9. A tela cria as fases com o
  `LocalMatchClock`, mostra o dígito aceso pelo `visibleItem` da fase,
  liga o teclado só na recordação e envia a resposta no `k`-ésimo dígito.
  Todos os arquivos tocados estão em *Files owned*.
- 2026-12-09 — **Cobertura:** o `:app` foi de 94,82% para 95,32%, e o
  limiar foi de 94% para 95%.
- 2026-12-09 — **Gates:**
  - `./gradlew check`: verde no último commit. 222 testes: core 157
    (incluindo 30 de propriedade), app 65 (Robolectric).
  - `./gradlew koverVerify`: verde. `:core` 100%; `:app` 95,32% (limiar
    95%).
  - `./gradlew :core:test -Pfuzz`: verde, seed `5658236161890452973`.
  - `./gradlew connectedDebugAndroidTest`: **PENDENTE**. Nenhum aparelho
    conectado (`adb devices` vazio), então o `HomeFlowTest` não rodou.
    Rodar de novo com o dono presente.
- 2026-12-09 — Revisão aprovada pelo dono, que aceitou as decisões
  marcadas como pendentes neste *Log*. Testes instrumentados rodados no aparelho depois da integração (ver o merge da T12). Status `done`, integrada na `main`.
