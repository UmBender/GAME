---
id: ADR-T10-1
title: Games reveal text on the result screen
status: accepted
kind: decision
date: 2026-12-09
task: T10
builds_on: ["[[ADR-T02-1 Game contract and match flow]]", "[[ADR-T03-2 Level rules and progress wiring]]"]
amends: ["[[ADR-T02-1 Game contract and match flow]]"]
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T10-1 Games reveal text on the result screen

## Context

A Senha oculta (T10) perde quando os palpites acabam, e a nota da task pede
que a senha apareça no resultado. A tela de resultado do ADR-T02-1 só mostra
o que está no `MatchRecord`: as métricas, um `Map<String, Int>`. Uma senha
como inteiro perde o zero à esquerda, e nenhum jogo tem como pôr texto
próprio no resultado. O `MatchScreen` chama `onFinished` assim que a
partida acaba, então o desenho do jogo não chega a mostrar o estado final.
Outros jogos vão querer o mesmo (o gabarito das Somas de linha e coluna, da
T13). O dono escolheu esta opção em 2026-12-09.

## Decision

- `PlayableGame` ganha `reveal: @Composable (params: P) -> String?`, entre o
  `game` e o `content` (assim o `content` continua sendo o lambda final), com
  padrão `{ null }`. É composable para poder ler os textos de
  `strings.xml`.
- `PlayableGame.revealOf(record)` refaz os parâmetros com
  `game.generate(record.level, record.seed)` e chama o `reveal`. O
  `generate` é determinístico (ADR-T02-1), então não é preciso guardar
  nada novo no `MatchRecord` nem no arquivo de progresso.
- **Emenda ao ADR-T02-1:** `ResultScreen` recebe `reveal: String?` (padrão
  `null`) e, quando não é nulo, mostra o texto logo abaixo de "Vitória" ou
  "Derrota". `GameApp` passa `revealOf(record)` do jogo da partida.
- O texto aparece em vitórias e derrotas: o jogo decide o que mostrar a
  partir dos parâmetros. Partidas abandonadas não têm tela de resultado.

## Alternatives considered

- **Senha como métrica inteira** — sem mudar o contrato, mas o zero à
  esquerda some, e o alfabeto teria de parar em 9 símbolos, contra o spec
  (6 casas, 10 símbolos).
- **Mostrar a senha no desenho do jogo antes do resultado** — fica dentro
  dos arquivos da T10, mas a partida só acabaria num toque a mais, e a
  duração contaria o tempo olhando a senha.
- **Campo de texto no `MatchRecord`** — muda o formato gravado
  (ADR-T03-1) para guardar algo que a seed já reconstrói.

## Consequences

- Cada jogo pode mostrar no resultado o que ficou escondido (senha,
  gabarito), sem mudar o `:core` nem o formato gravado.
- A tela de resultado gera os parâmetros da partida de novo. Isso é barato
  para os geradores da primeira leva. Um gerador caro pediria guardar os
  parâmetros (um ADR novo).
- Se um gerador mudar entre versões do app, o texto revelado de uma partida
  antiga mudaria. Isso não acontece hoje: o resultado só mostra a partida
  que acabou de terminar, não o histórico.

## Rollback plan

Um ADR que reverta este tira o `reveal` do `PlayableGame` e o parâmetro do
`ResultScreen`. A T10 passaria a mostrar a senha de outro jeito (por
exemplo, como métrica, com o alfabeto limitado a 9).
