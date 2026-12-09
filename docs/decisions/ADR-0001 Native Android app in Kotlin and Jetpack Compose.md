---
id: ADR-0001
title: Native Android app in Kotlin and Jetpack Compose
status: accepted
kind: decision
date: 2026-12-08
task: T01
builds_on: []
amends: []
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-0001 Native Android app in Kotlin and Jetpack Compose

## Context

O app é um conjunto de jogos de lógica matemática e memória, para uso
pessoal num celular Android. Não vai para a Play Store: o APK é gerado
localmente e instalado à mão (`adb install` ou arquivo). Os jogos têm
animação, toque e cronômetro, e o núcleo (geradores, verificadores,
pontuação) precisa de muitos testes, incluindo testes de propriedade.

## Decision

- **App nativo**, sem backend. Os dados ficam só no aparelho.
- **Kotlin** (JVM 21) e **Jetpack Compose** com Material 3 para a interface.
- Build com **Gradle** (Kotlin DSL) e **version catalog**
  (`gradle/libs.versions.toml`); as versões exatas de AGP, Kotlin e Compose
  BOM são fixadas na T01 com as estáveis do dia.
- `minSdk` e `targetSdk` cobrem o aparelho do dono; `compileSdk 35`.
- Distribuição: APK `debug` (ou `release` assinado com chave local, fora do
  git). Sem Play Services, sem rede.
- Testes: **JUnit 5** + **Kotest** (assertions e property testing) no
  `core`; **Robolectric** + Compose UI test para telas na JVM; Compose UI
  test instrumentado para fluxos críticos no aparelho.
- Qualidade: **ktlint**, **detekt**, **Android Lint** e **Kover**, todos
  sem avisos.
- Todos os gates rodam com `./gradlew check` (ver `AGENTS.md`).

## Alternatives considered

- **Vite + React + TS empacotado com Capacitor** — reaproveitaria a stack do
  popis, mas o dono escolheu nativo: melhor fluidez de animação e toque, e
  um app Android de fato.
- **PWA instalável** — mais simples, mas não é um APK e depende do Chrome.
- **Flutter** — também nativo e fluido, mas outra linguagem (Dart) sem ganho
  para um app de uma plataforma só.

## Consequences

- Os testes de tela rodam na JVM com Robolectric; só fluxos críticos pedem
  aparelho ou emulador.
- O núcleo em Kotlin puro (ADR-0002) pode ser reaproveitado em outro alvo
  (desktop, KMP) se um dia fizer sentido.

## Rollback plan

Um ADR de rollback que troque a camada de UI; o módulo `core` não muda.
