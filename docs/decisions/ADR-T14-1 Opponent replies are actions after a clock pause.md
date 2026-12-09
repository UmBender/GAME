---
id: ADR-T14-1
title: Opponent replies are actions after a clock pause
status: proposed
kind: decision
date: 2026-12-09
task: T14
builds_on: ["[[ADR-T02-1 Game contract and match flow]]", "[[ADR-T15-1 Timed games read the match clock]]"]
amends: []
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T14-1 Opponent replies are actions after a clock pause

## Context

No Nim contra o app (T14) o app é um adversário: depois de cada lance do
jogador ele responde, e a nota pede que a resposta apareça "com uma pausa
curta pelo `Clock`". O `Game` do ADR-T02-1 é puro e só muda o estado por
`apply(state, action)`, e as ações vêm do desenho do jogo. A resposta do
app de uma posição com XOR zero é sorteada pelo `Rng`, mas o estado precisa
ser um valor (igualdade, reprodução pela seed) e não pode guardar um `Rng`
mutável. É o primeiro jogo com adversário. Esta decisão foi tomada sem o
dono, pela regra de trabalho sem acompanhamento: **DECISÃO PENDENTE DO
DONO**.

## Decision

- O lance do adversário é uma **ação** do jogo (`NimAction.Reply`), como o
  `Tick` do ADR-T15-1. O estado diz de quem é a vez; `apply` aceita `Take`
  só na vez do jogador e `Reply` só na vez do app. O `Reply` calcula o
  lance pela estratégia, dentro do `apply`, então a resposta é pura e
  testável sem relógio.
- O sorteio do adversário vem de uma **seed guardada no estado**
  (`replySeed`). O `generate` a tira do `Rng` da seed da partida; cada
  `Reply` cria `Rng(replySeed)`, sorteia o que precisar e guarda o próximo
  valor desse `Rng` como a nova `replySeed`. O estado continua um valor, e
  a seed da partida reproduz todas as respostas para os mesmos lances do
  jogador.
- O desenho do jogo, quando a vez é do app, conta a pausa com o
  `LocalMatchClock` (ADR-T15-1), quadro a quadro, e emite o `Reply` quando
  ela passa. Os testes de tela avançam o `mainClock`.

## Alternatives considered

- **`apply(Take)` já aplica a resposta do app** — uma ação a menos, mas a
  pausa vira só desenho: o estado já teria o lance do app enquanto a tela
  finge pensar, e o fim da partida (derrota) chegaria ao `MatchScreen`
  antes de a tela mostrar o lance.
- **`Rng` derivado da seed e do número do lance** — também puro, mas
  repete no estado a conta de como derivar a seed; guardar a próxima seed
  é mais direto.
- **Pausa com `delay` de corrotina** — não lê o relógio injetado; os testes
  dependeriam do relógio de corrotinas, e não do `mainClock` (ADR-T04-1).

## Consequences

- Outros jogos com adversário seguem o mesmo molde: a vez no estado, o
  lance do adversário como ação, a seed do sorteio no estado.
- A duração da partida inclui as pausas do app.
- O desenho do jogo só emite o `Reply` dentro do `MatchScreen` (ou de um
  teste que forneça o `LocalMatchClock`).

## Rollback plan

Um ADR que reverta este junta o lance do app ao `apply(Take)` e deixa a
pausa só no desenho; a estratégia e as regras não mudam.
