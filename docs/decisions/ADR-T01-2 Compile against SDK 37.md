---
id: ADR-T01-2
title: Compile against SDK 37
status: proposed
kind: decision
date: 2026-12-08
task: T01
builds_on: ["[[ADR-T01-1 Toolchain versions and test wiring]]"]
amends: ["[[ADR-0001 Native Android app in Kotlin and Jetpack Compose]]"]
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T01-2 Compile against SDK 37

## Context

O ADR-0001 pede as versões estáveis do dia para AGP, Kotlin e Compose BOM e,
na mesma decisão, fixa `compileSdk 35`. Em 2026-12-08 o Compose BOM estável
(2026.12.00) traz bibliotecas (`foundation` 1.13.1, `material3-ripple`
1.5.0) que exigem `compileSdk` 37.1 ou maior: o `checkDebugAarMetadata`
falha com 35. As duas partes do ADR-0001 não cabem juntas.

## Decision

- `compileSdk` passa a ser **37.2** (plataforma `android-37.2`, estável),
  com build-tools 37.0.0. Isto emenda só o item `compileSdk 35` do
  ADR-0001.
- `targetSdk 35` e `minSdk 26` não mudam: o comportamento do app no
  aparelho continua o mesmo.
- O dono decidiu por esta opção em 2026-12-08, durante a T01.

## Alternatives considered

- **Manter `compileSdk 35` e fixar um Compose BOM antigo** — cumpre o
  número do ADR-0001, mas deixa de usar as estáveis do dia e obriga a
  rebaixar AndroidX junto.

## Consequences

- O SDK local precisa de `platforms;android-37.2` (`sdkmanager`).
- O Android Lint acusa `OldTargetApi` (o `targetSdk` está atrás do mais
  novo). Como o `targetSdk 35` é decisão do dono, essa checagem fica
  desligada no `lint { }` do `:app`, só ela. Subir o `targetSdk` é uma
  decisão própria (muda comportamento em tempo de execução) e religa a
  checagem.

## Rollback plan

Um ADR que reverta este volta para `compileSdk 35` junto com um Compose BOM
compatível com ele.
