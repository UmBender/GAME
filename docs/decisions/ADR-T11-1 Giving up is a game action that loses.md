---
id: ADR-T11-1
title: Giving up is a game action that loses
status: accepted
kind: decision
date: 2026-12-09
task: T11
builds_on: ["[[ADR-T02-1 Game contract and match flow]]", "[[ADR-T03-2 Level rules and progress wiring]]"]
amends: []
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T11-1 Giving up is a game action that loses

## Context

O Apaga-luzes (T11) não tem derrota: o tabuleiro sempre tem solução, não
há relógio nem limite de toques. A nota pede um botão "Desistir" que
termina a partida como `Lost`. O `MatchSession` do ADR-T02-1 já tem
`abandon()`, que o voltar do aparelho usa (com confirmação) e que vira
`Abandoned`; a escada de níveis (ADR-T03-2) ignora partidas abandonadas,
mas conta derrotas: a segunda seguida desce um nível. Sem um jeito de
perder, um tabuleiro difícil demais só sairia por abandono, e o nível
nunca desceria. É o primeiro jogo sem derrota natural. Esta decisão foi
tomada sem o dono, pela regra de trabalho sem acompanhamento: **DECISÃO
PENDENTE DO DONO**.

## Decision

- Desistir é uma **ação do jogo** (`LightsOutAction.GiveUp`), e não uma
  operação do `MatchSession`. O estado guarda `gaveUp`, e `outcome` dá
  `Lost` quando ele é verdadeiro. O `MatchSession` encerra a partida como
  em qualquer derrota, e o registro carrega as métricas do momento.
- O botão "Desistir" faz parte do desenho do jogo, e não do
  `MatchScreen`. Um toque basta, sem diálogo de confirmação: é o que a
  nota pede, e o voltar do aparelho continua sendo o caminho para
  abandonar sem perder.
- Abandonar (`Abandoned`, não mexe no nível) e desistir (`Lost`, conta
  para a escada) continuam coisas diferentes.

## Alternatives considered

- **Desistir = abandonar** — nenhuma ação nova, mas o nível nunca desce
  num jogo sem derrota, e a nota pede `Lost`.
- **`MatchSession.giveUp()` comum a todos os jogos** — mexe no motor e no
  `MatchScreen` de todos os jogos por causa de um; os jogos que já têm
  derrota não precisam dele.
- **Confirmação antes de desistir** — protege de um toque sem querer, mas
  a nota não pede e é um diálogo a mais; fica para o dono decidir.

## Consequences

- Outros jogos sem derrota (T12 Deslizante, T13 Somas) podem seguir o
  mesmo molde: uma ação de desistir no próprio jogo.
- Um toque sem querer em "Desistir" conta como derrota.
- A tela de resultado não distingue "perdeu" de "desistiu"; as métricas
  (toques contra o par) mostram o quanto faltou.

## Rollback plan

Um ADR que reverta este tira `GiveUp` e `gaveUp` do Apaga-luzes, e o botão
da tela passa a chamar o abandono do `MatchSession` (ou some); as regras e
o gerador não mudam.
