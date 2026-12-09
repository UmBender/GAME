---
id: ADR-T07-1
title: Chimp test starts on the one and stands upright
status: accepted
kind: decision
date: 2026-12-09
task: T07
builds_on: ["[[ADR-T04-1 Flash phases driven by the injected clock]]", "[[ADR-T05-1 Grid coordinates and board sizing]]", "[[ADR-T15-1 Timed games read the match clock]]"]
amends: []
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T07-1 Chimp test starts on the one and stands upright

## Context

O Teste do chimpanzé (T07) é o primeiro jogo em que um toque encerra a
memorização e também é jogada: o ADR-T04-1 prevê o caso ("o toque no 1
encerra a memorização e também é jogada"), mas não diz quem decide qual
toque conta, nem o que acontece com os outros toques antes do 1. A nota
pede ainda a métrica `memorizeMs` (tempo até tocar o 1), e o `Game` é puro
(ADR-T02-1). Por fim, a nota fala em grade "5 × 8" sem dizer qual lado é
a linha; o ADR-T05-1 escreve `rows × cols`, mas o app é usado em pé, num
celular de 360 dp de largura. Esta decisão foi tomada sem o dono, pela
regra de trabalho sem acompanhamento: **DECISÃO PENDENTE DO DONO**.

## Decision

- **O jogo decide o que um toque faz.** A ação é `ChimpTap(cell,
  atMillis)`. Antes do 1, o jogo ignora todo toque que não seja no 1
  (outro número ou célula vazia): o estado não muda. Depois do 1, o jogo
  ignora o toque numa célula já revelada (toque duplo); o próximo número
  avança; qualquer outra célula perde.
- **A tela só encerra a memorização com o toque no 1.** Durante
  `Memorize`, ela chama o `onInput` do `FlashHost` apenas quando a célula
  tocada tem o 1; os outros toques vão ao jogo, que os ignora. Assim a
  fase da T04 e o estado do jogo mudam juntos, no mesmo toque.
- **O tempo entra pela ação** (ADR-T15-1): `atMillis` são os ms desde o
  primeiro desenho do tabuleiro, medidos com o `LocalMatchClock`. O jogo
  guarda o `atMillis` do toque no 1 como tempo de memorização.
- **A grade fica em pé:** 8 linhas × 5 colunas. Com 312 dp úteis de
  largura, 5 colunas dão células de ~62 dp; 8 colunas dariam ~39 dp,
  abaixo dos 48 dp mínimos de toque. As 40 células e a regra de tamanho
  do `GridBoard` (ADR-T05-1) não mudam.

## Alternatives considered

- **Qualquer toque encerra a memorização** — é o padrão do `FlashHost`,
  mas um toque sem querer numa célula vazia esconderia os números antes
  do 1 e deixaria a tela e o jogo fora de sincronia.
- **Toque antes do 1 fora do 1 perde** — mais rígido; a nota só diz que
  o primeiro toque válido é o 1 e que outro número antes dele é
  ignorado.
- **Toque numa célula revelada perde** — leitura literal de "outra célula
  ocupada", mas um toque duplo no 1 acabaria a partida.
- **Tempo medido fora do jogo (na tela)** — a métrica tem de sair de
  `Game.metrics(state)`, então o tempo precisa chegar ao estado.
- **Grade deitada (5 linhas × 8 colunas)** — fiel ao teste original com
  macacos, mas com células pequenas demais em pé.

## Consequences

- O `apply` às vezes devolve o mesmo estado (toque ignorado); a
  `MatchSession` aceita isso sem mudança.
- Os testes do `:core` medem o tempo de memorização sem relógio, só com o
  `atMillis` das ações.
- T08 e T09, se usarem grades de 40 células, podem seguir o mesmo lado
  em pé.

## Rollback plan

Um ADR novo que mude as regras de toque (o `apply` do `ChimpGame` e o
`onTap` da tela) ou deite a grade (as constantes de linhas e colunas do
`ChimpGame`); o contrato `Game`, as fases da T04 e o `GridBoard` não
mudam.
