---
id: ADR-T21-1
title: Every game has its own icon
status: accepted
kind: decision
date: 2026-12-09
task: T21
builds_on: ["[[ADR-T02-1 Game contract and match flow]]", "[[ADR-0002 Pure core module and Android app module]]"]
amends: ["[[ADR-T02-1 Game contract and match flow]]"]
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T21-1 Every game has its own icon

## Context

O dono quer reconhecer cada jogo só de bater o olho, na Home e durante a
partida, e quer que isso valha para todo jogo novo, não só para os que já
existem. Pelo ADR-T02-1, um jogo é um `Game` puro em `core` mais um
`PlayableGame` no `app`, que diz como ele é desenhado. Um ícone é um
recurso Android, então não pode ir para `core` (ADR-0002).

## Decision

- O ícone é parte do `PlayableGame`: um parâmetro `icon` (`@DrawableRes`)
  **sem valor padrão**. Um jogo sem ícone não compila.
- Cada ícone é um vetor de 48 × 48 em `res/drawable/ic_game_<id>.xml`: um
  quadrado de cantos arredondados na cor própria do jogo, com um desenho
  chapado em branco que mostra a mecânica do jogo. A cor tem contraste de
  pelo menos 4,5 : 1 com o branco.
- Os ícones são únicos: um teste (`GameIconsTest`) falha se dois jogos de
  `installedGames` usarem o mesmo recurso, a mesma cor de fundo ou o mesmo
  desenho.
- O ícone aparece no cartão da Home, no topo da partida e no topo do
  resultado, sempre ao lado do nome do jogo. Ele é decorativo: o nome ao
  lado é o que o leitor de tela lê.
- Toda task de jogo nova tem um AC de ícone no spec, com cor e desenho
  escolhidos ali, e cria o seu `ic_game_<id>.xml`.

## Alternatives considered

- **Ícone em `GameInfo` (core)** — `core` não conhece recursos Android
  (ADR-0002); seria preciso um nome solto, sem checagem do compilador.
- **Ícones do Material (`material-icons-extended`)** — dependência nova
  e grande, e nenhum ícone pronto mostra a mecânica destes jogos.
- **Desenho de uma cor só, na cor do tema** — mais sóbrio, mas os jogos se
  distinguem só pela forma; o dono escolheu a cor por jogo.

## Consequences

- Todo jogo novo custa também um vetor desenhado à mão.
- O `GameIconsTest` impede repetir cor ou desenho; com mais jogos, escolher
  cores distintas fica mais difícil, e o teste de contraste limita a
  paleta a tons escuros.

## Rollback plan

Um ADR novo que reverta este; tirar o parâmetro `icon` do `PlayableGame`,
o `GameIcon` das telas e os `ic_game_*.xml`.
