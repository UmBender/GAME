---
id: ADR-T04-1
title: Flash phases driven by the injected clock
status: proposed
kind: decision
date: 2026-12-09
task: T04
builds_on: ["[[ADR-0002 Pure core module and Android app module]]", "[[ADR-T02-1 Game contract and match flow]]"]
amends: []
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T04-1 Flash phases driven by the injected clock

## Context

Os jogos de memória (T06 a T09) mostram algo, às vezes transformam, e
depois escondem e liberam a entrada. A T04 cria essa máquina de fases
comum. O contrato `Game` do ADR-T02-1 é puro (`apply(state, action)`), sem
tempo; o tempo da partida já é lido do `Clock` pela `MatchSession`. Falta
decidir onde mora a máquina, como ela lê o tempo, como a tela acompanha as
mudanças sem `delay` solto e como os testes de tela controlam o tempo.

## Decision

**No `:core` (pacote `dev.game.core.flash`):**

- `Exposure` diz o que se memoriza:
  - `Exposure.Whole(millis)`: o estado inteiro, por `millis` ou, com
    `millis = null`, até o primeiro toque;
  - `Exposure.Sequence(count, onMillis, gapMillis)`: `count` itens, um de
    cada vez, cada um aceso `onMillis` e seguido de `gapMillis` apagado. A
    recordação começa quando o último item apaga, sem intervalo depois
    dele.
- `FlashConfig(exposure, endsOnInput = false, transformMillis = 0)`:
  `endsOnInput` faz o primeiro toque encerrar a memorização;
  `transformMillis > 0` liga a fase de transformação, com duração fixa.
  Tempos negativos, `count < 1`, `onMillis` ou `millis` iguais a zero e
  `Whole(null)` sem `endsOnInput` (memorização sem fim) são rejeitados.
- `FlashPhase` é `Memorize(visibleItem)`, `Transform` ou `Recall`.
  `visibleItem` é o índice do item aceso, ou `null` no intervalo entre
  itens; em `Whole` é sempre `0` (o estado inteiro é o item 0).
- `FlashPhases(config, clock)` lê o `Clock` na criação e a cada consulta:
  `phase()` dá a fase do instante atual; `input()` devolve
  `FlashInput.Ignored` (memorização sem `endsOnInput`, ou transformação),
  `FlashInput.EndsMemorize` (o toque que encerra a memorização) ou
  `FlashInput.Accepted` (na recordação); `millisToNextChange()` dá quanto
  falta para a fase ou o item visível mudar, ou `null` quando só um toque
  (ou nada) a muda.
- A máquina não decide o que o toque faz no jogo: quem a usa repassa a
  ação ao `Game` quando o retorno não é `Ignored` (no teste do chimpanzé,
  o toque no 1 encerra a memorização e também é jogada).

**No `:app` (pacote `dev.game.app.ui.flash`):**

- `FlashHost(phases, content)` guarda a fase como estado de Compose e
  chama `content(phase, onInput)`. Enquanto `millisToNextChange()` não é
  `null`, ele espera quadros com `withFrameNanos` e relê a fase a cada
  quadro; sem mudança pendente, não pede quadro nenhum. `onInput` chama
  `phases.input()` e atualiza a fase na hora.
- Os testes de tela desligam o `autoAdvance` do `mainClock` e injetam um
  `Clock` que lê `mainClock.currentTime`: avançar o `mainClock` avança os
  quadros e o relógio juntos.

## Alternatives considered

- **Fases dentro do estado do `Game`** — mudaria o contrato puro do
  ADR-T02-1 (o tempo entraria como ação) e cada jogo repetiria a conta.
- **`delay` numa corrotina do host** — é o "`delay` solto" que a nota da
  task proíbe; com quadros, a tela e o relógio andam juntos e um passo do
  `mainClock` basta nos testes.
- **Pedir quadro sempre até a recordação** — com `Whole(null)` a tela
  pediria quadros para sempre e o `waitForIdle` dos testes com
  `autoAdvance` nunca terminaria.

## Consequences

- Cada jogo de memória cria um `FlashPhases` por partida (por exemplo com
  `remember(params)`) e desenha a partir da fase.
- O `content` do `PlayableGame` (ADR-T02-1) não recebe o `Clock`. A
  primeira task de jogo que usar o `FlashHost` (T06) decide como o relógio
  chega até ela, por exemplo um `CompositionLocal` fornecido pelo
  `MatchScreen`.
- A fase depende do relógio, não do estado do `Game`: girar a tela e
  recriar a activity reinicia a memorização, como a partida inteira hoje.

## Rollback plan

Um ADR novo que mova as fases para o estado do jogo ou troque o laço de
quadros; o pacote `flash` é usado só pelos jogos de memória, que mudariam
junto.
