---
id: ADR-0002
title: Pure core module and Android app module
status: accepted
kind: decision
date: 2026-12-08
task: T01
builds_on: ["[[ADR-0001 Native Android app in Kotlin and Jetpack Compose]]"]
amends: []
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-0002 Pure core module and Android app module

## Context

As regras dos jogos (gerar a partida, verificar a resposta, pontuar,
ajustar a dificuldade) são a parte que mais precisa de testes, e eles têm
de ser determinísticos e rápidos. No popis isso foi garantido por
convenção (`src/ui/` é o único lugar com DOM) e por um teste de pureza.

## Decision

- Dois módulos Gradle:
  - **`:core`** — `kotlin("jvm")`, sem nenhuma dependência Android. RNG com
    seed (`Rng`), relógio injetável (`Clock`), tipos base dos jogos,
    geradores, verificadores, motor da partida e pontuação.
  - **`:app`** — `com.android.application` com Compose. Telas, navegação,
    persistência e o relógio real. Depende de `:core`.
- Toda aleatoriedade vem de `Rng` (seed explícita) e todo tempo de `Clock`.
  `PurityTest` falha se `Random`, `Math.random`, `System.currentTimeMillis`,
  `System.nanoTime` ou `*.now()` aparecerem em `core/src/main` fora de
  `Rng.kt` e `Clock.kt`, ou em `app/src/main` fora do arquivo que cria o
  relógio real.
- Toda partida guarda a `seed` e os parâmetros que a geraram.

## Alternatives considered

- **Um módulo só, com pacotes** — mais simples, mas a separação vira só
  convenção; um import de Android em código de regra passaria despercebido.
- **Kotlin Multiplatform** — permite outros alvos, mas é complexidade sem
  uso hoje.

## Consequences

- `core` compila e testa sem Android SDK, em segundos.
- O `app` fica fino: estado de tela e desenho; a lógica mora no `core`.

## Rollback plan

Mover `core` para dentro de `app` como pacote e manter `PurityTest`.
