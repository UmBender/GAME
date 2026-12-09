---
id: T01
title: Fundação do projeto Android
status: ready
wave: 0
branch: task/T01-android-foundation
depends_on: []
adrs: ["[[ADR-0001 Native Android app in Kotlin and Jetpack Compose]]", "[[ADR-0002 Pure core module and Android app module]]"]
feature:
tutorial:
tags: [task]
---

# T01 Fundação do projeto Android

## Goal

Um projeto Gradle com os módulos `:core` e `:app` que gera um APK
instalável com uma tela inicial vazia ("Nenhum jogo ainda"), e toda a
infraestrutura de testes e gates do `AGENTS.md` funcionando. Nenhum jogo
entra nesta task: os jogos chegam depois, um por task.

## Spec

- **AC-0** — `./gradlew check` roda compilação com avisos como erro,
  ktlint, detekt, Android Lint, testes de `core` e `app` e `assembleDebug`.
  Existem `connectedDebugAndroidTest`, `koverVerify` e a flag `-Pfuzz`.
  *Teste:* o próprio `./gradlew check` verde num clone limpo (registrado
  no *Log*).
- **AC-1** — `Rng` com seed: mesma seed → mesma sequência; `nextInt(a, b)`
  sempre dentro de `[a, b]`; `split()` gera fluxos independentes e
  determinísticos.
  *Testes:* `RngTest`, `RngPropTest`.
- **AC-2** — `Clock` injetável com implementação falsa (`FakeClock`, avança
  à mão) para testes.
  *Testes:* `FakeClockTest`.
- **AC-3** — Pureza: fontes de acaso ou tempo do sistema fora de
  `Rng.kt`/`Clock.kt` em `core/src/main` (e fora do ponto de injeção em
  `app/src/main`) fazem o teste falhar.
  *Testes:* `PurityTest > core sources use only Rng and Clock`,
  `PurityTest > app sources create the system clock in one place`.
- **AC-4** — Testes focados ou desligados fazem o build falhar.
  *Testes:* `FocusedTest > no disabled or focused tests are committed`.
- **AC-5** — O `:core` não depende de Android: o `build.gradle.kts` dele usa
  só `kotlin("jvm")`.
  *Testes:* `ModuleBoundaryTest > core build applies no android plugin`.
- **AC-6** — O app abre na tela inicial com o título do app e o texto
  "Nenhum jogo ainda".
  *Testes:* `HomeScreenTest > home shows empty game list` (Robolectric),
  `HomeFlowTest > app launches on home` (instrumentado).
- **AC-7** — `./gradlew installDebug` instala o APK num aparelho plugado
  (verificação manual registrada no *Log*).

## Out of scope

- Qualquer jogo, pontuação ou persistência (tasks próprias).
- Tema visual além do Material 3 padrão (decisão de tema vira ADR próprio).
- Assinatura `release`.

## Files owned

- `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`,
  `gradle/libs.versions.toml`, `gradle/wrapper/**`, `gradlew`, `gradlew.bat`
- `config/detekt/**`, `.editorconfig`, `.gitignore`
- `core/**`, `app/**`

## Subtasks (one commit each)

- [ ] spec — `docs(T01): specify android foundation acceptance criteria`
- [ ] tests — `test(T01): add failing tests for rng, clock and purity`
- [ ] models — `feat(T01): add gradle modules, rng and clock types`
- [ ] behaviour — `feat(T01): implement rng, clock and home screen`
- [ ] quality — `chore(T01): pass ktlint, detekt, lint and coverage`
- [ ] docs — `docs(T01): record android foundation log`

## Log

- 2026-12-08 — Nota criada no setup do vault. Pronta para implementar.
