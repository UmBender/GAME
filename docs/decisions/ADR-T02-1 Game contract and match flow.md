---
id: ADR-T02-1
title: Game contract and match flow
status: accepted
kind: decision
date: 2026-12-08
task: T02
builds_on: ["[[ADR-0002 Pure core module and Android app module]]", "[[ADR-T01-1 Toolchain versions and test wiring]]"]
amends: []
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T02-1 Game contract and match flow

## Context

A T02 cria o contrato que todos os jogos implementam e as três telas
comuns (Home, partida, resultado). A nota da task fixa a forma geral
(`Game<P, S, A>`, `GameRegistry`, `MatchRecord`), mas deixa em aberto como
o tempo da partida é medido, como o `:app` desenha um jogo sem conhecer os
tipos dele, como se navega entre as telas, de onde vem a seed de cada
partida e onde fica o `FakeGame`, que é usado pelos testes dos dois
módulos.

## Decision

**No `:core` (pacote `dev.game.core.game`):**

- `GameInfo(id, name, category, maxLevel)`: id estável e não vazio, nome em
  português, `Category.MEMORY` ou `Category.LOGIC`, `maxLevel >= 1`.
- `interface GameParams<S> { level; seed; initialState: S }`: o que
  `generate` devolve guarda o nível e a seed que o geraram.
- `interface Game<P : GameParams<S>, S, A>` com `info`,
  `generate(level, seed): P` (rejeita nível fora de `1..maxLevel`),
  `apply(state, action): S` (pura), `outcome(state): Outcome`
  (`Playing`, `Won`, `Lost`) e `metrics(state): Map<String, Int>` (rótulo
  em português → valor inteiro; percentuais entram como inteiros).
- `GameRegistry(games)` guarda a ordem dada, falha com ids repetidos e
  agrupa por categoria na ordem do enum (Memória, depois Lógica).
- `MatchSession(game, params, clock)` é o motor da partida: lê o `Clock`
  no início e quando a partida termina (vitória, derrota ou `abandon()`) e
  gera o `MatchRecord(gameId, level, seed, durationMillis, result,
  metrics)`, com `MatchResult.Won`, `Lost` ou `Abandoned`. Jogar depois do
  fim, ou pedir o registro antes dele, é erro.
- `FakeGame` mora em `core/src/main`, como o `FakeClock`: os testes do
  `:core` e do `:app` usam o mesmo jogo de exemplo sem `testFixtures` nem
  mudança de build. Ele **nunca** entra na lista de jogos do app.

**No `:app`:**

- `PlayableGame(game, content)` liga um `Game` ao composable que desenha
  o estado e emite ações. A lista de jogos instalados é uma
  `List<PlayableGame<*, *, *>>` em `MainActivity.kt`; nesta task ela é
  vazia (a Home continua com "Nenhum jogo ainda" no aparelho).
- Navegação: um composable `GameApp` guarda a tela atual (Home, partida,
  resultado) num estado simples. Sem biblioteca de navegação: são três
  telas, e uma dependência nova pediria outro ADR.
- A seed de cada partida vem de um `Rng` do `:core` criado na abertura do
  app com `RealClock.nowMillis()` como seed. `GameApp` recebe a função que
  dá a próxima seed, e os testes passam uma fixa.
- Até a T03 o nível atual de todo jogo é 1 (`GameApp` recebe a função que
  dá o nível de um jogo).
- "Voltar" no meio da partida abre um diálogo; confirmar gera o registro
  `Abandoned` e volta para a Home, sem tela de resultado. Vitória e derrota
  levam à tela de resultado, onde "De novo" abre outra partida do mesmo
  jogo, no nível atual e com seed nova.
- Todo registro de partida terminada sai por um callback `onRecord` de
  `GameApp`; a T03 o liga ao armazenamento.

## Alternatives considered

- **Navigation Compose** — resolve pilha e argumentos, mas é uma
  dependência nova para três telas.
- **`FakeGame` em `testFixtures` do `:core`** — tira o jogo falso do APK,
  mas muda o build do `:core` e o plugin de fixtures; o `FakeClock` já abriu
  o precedente de dublê de teste no `main`.
- **Métricas como `Map<String, Double>`** — cobre frações, mas exige
  formatar casas decimais em toda tela; nenhum jogo da primeira leva
  precisa de fração que não caiba em inteiro ou percentual.
- **Seed do relógio a cada partida** — duas partidas abertas no mesmo
  milissegundo teriam a mesma seed; um `Rng` por sessão do app não repete.

## Consequences

- Cada task de jogo entrega um `Game` no `:core` e um `PlayableGame` no
  `:app`, e adiciona o segundo à lista de `MainActivity.kt`.
- O `MatchScreen` não conhece os tipos de nenhum jogo: chama o `content`
  do `PlayableGame` com o estado da `MatchSession`.
- O `FakeGame` vai no APK. É pequeno e nunca aparece na Home.

## Rollback plan

Um ADR novo que troque a navegação (por exemplo, Navigation Compose) ou mova
o `FakeGame` para `testFixtures`; o contrato `Game` só muda com um ADR que
substitua este.
