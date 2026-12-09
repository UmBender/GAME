---
id: T01
title: Fundação do projeto Android
status: done
wave: 0
branch: task/T01-android-foundation
depends_on: []
adrs: ["[[ADR-0001 Native Android app in Kotlin and Jetpack Compose]]", "[[ADR-0002 Pure core module and Android app module]]", "[[ADR-T01-1 Toolchain versions and test wiring]]", "[[ADR-T01-2 Compile against SDK 37]]"]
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

Versões, pacotes e ligação dos testes: [[ADR-T01-1 Toolchain versions and test wiring]].

- **AC-0** — `./gradlew check` roda compilação com avisos como erro,
  ktlint, detekt, Android Lint, testes de `core` e `app` e `assembleDebug`.
  Existem `connectedDebugAndroidTest`, `koverVerify` e a flag `-Pfuzz`
  (com `-PpropSeed=<seed>` para reproduzir).
  *Teste:* o próprio `./gradlew check` verde num clone limpo, mais
  `./gradlew koverVerify` e `./gradlew :core:test -Pfuzz` (registrados no
  *Log*).
- **AC-1** — `Rng` com seed (`dev.game.core.Rng`): mesma seed → mesma
  sequência; `nextInt(a, b)` sempre dentro de `[a, b]` (inclusivo) e
  rejeita `a > b`; `split()` gera fluxos independentes e determinísticos.
  *Testes:*
  `RngTest > rng with same seed yields same sequence`,
  `RngTest > rng with different seeds yields different sequences`,
  `RngTest > nextInt with equal bounds returns that bound`,
  `RngTest > nextInt with inverted bounds throws`,
  `RngTest > nextInt over a small range hits every value`,
  `RngTest > split child differs from parent continuation`,
  `RngPropTest > same seed yields same sequence for any seed`,
  `RngPropTest > nextInt stays within inclusive bounds for any range`,
  `RngPropTest > split is deterministic and independent of the parent`.
- **AC-2** — `Clock` injetável (`fun interface Clock { fun nowMillis() }`)
  com implementação falsa (`FakeClock`, avança à mão) para testes.
  *Testes:*
  `FakeClockTest > fake clock starts at the given time`,
  `FakeClockTest > fake clock does not move by itself`,
  `FakeClockTest > advance moves the fake clock forward`,
  `FakeClockTest > advance with negative duration throws`.
- **AC-3** — Pureza: fontes de acaso ou tempo do sistema fora de
  `Rng.kt`/`Clock.kt` em `core/src/main` (e fora de `RealClock.kt` em
  `app/src/main`) fazem o teste falhar.
  *Testes:* `PurityTest > core sources use only Rng and Clock`,
  `PurityTest > app sources create the system clock in one place`,
  `SourceRulesTest > purity rule flags system randomness and time`,
  `SourceRulesTest > purity rule ignores allowed files and comments`.
- **AC-4** — Testes focados ou desligados fazem o build falhar.
  *Testes:* `FocusedTest > no disabled or focused tests are committed`,
  `SourceRulesTest > focus rule flags disabled and focused tests`,
  `SourceRulesTest > focus rule accepts plain tests`.
- **AC-5** — O `:core` não depende de Android: o `build.gradle.kts` dele usa
  só `kotlin("jvm")` (mais plugins de qualidade) e nenhuma dependência
  Android.
  *Testes:* `ModuleBoundaryTest > core build applies no android plugin`,
  `SourceRulesTest > boundary rule flags android plugins and dependencies`.
- **AC-6** — O app abre na tela inicial com o título do app ("GAME") e o
  texto "Nenhum jogo ainda".
  *Testes:* `HomeScreenTest > home shows empty game list` (Robolectric),
  `HomeFlowTest > appLaunchesOnHome` (instrumentado; camelCase por causa
  do DEX, ver [[ADR-T01-1 Toolchain versions and test wiring]]).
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
- `docs/decisions/ADR-T01-1 Toolchain versions and test wiring.md`,
  `docs/decisions/ADR-T01-2 Compile against SDK 37.md`

## Subtasks (one commit each)

- [x] spec — `docs(T01): specify android foundation acceptance criteria`
- [x] tests — `test(T01): add failing tests for rng, clock and purity`
- [x] models — `feat(T01): add gradle modules, rng and clock types`
- [x] behaviour — `feat(T01): implement rng, clock and home screen`
- [x] quality — `chore(T01): pass ktlint, detekt, lint and coverage`
- [x] docs — `docs(T01): record android foundation log`

## Log

- 2026-12-08 — Nota criada no setup do vault. Pronta para implementar.
- 2026-12-08 — `main` não tinha commits: commit inicial `docs: bootstrap
  process docs and obsidian vault` com o vault e o processo, base da
  branch. Spec detalhado e ADR-T01-1 criado.
- 2026-12-08 — **compileSdk.** O Compose BOM estável (2026.12.00) exige
  `compileSdk` 37.1+, em conflito com o `compileSdk 35` do ADR-0001. O dono
  escolheu compilar contra 37.2 e manter `targetSdk 35`:
  [[ADR-T01-2 Compile against SDK 37]] (emenda o ADR-0001). Plataforma
  `android-37.2` e build-tools 37.0.0 instaladas via `sdkmanager`.
- 2026-12-08 — **Build no commit de testes.** O passo de testes trouxe o
  build do Gradle (wrapper, catálogo, módulos, manifesto mínimo): sem ele
  nenhum teste roda. Vermelho pelo motivo certo: só faltavam `Rng`,
  `FakeClock`, `SourceRules`, `HomeScreen` e `MainActivity`.
- 2026-12-08 — **Testes corrigidos em commits `test` próprios** (nenhum
  afrouxado):
  - `PropConfig`: opt-in de `ExperimentalKotest` (o `PropTestConfig` é
    experimental na Kotest 6 e o aviso quebrava `allWarningsAsErrors`).
  - Telas: `createComposeRule`/`createAndroidComposeRule` v1 estão
    depreciados; troca para os de `junit4.v2`.
  - `RngPropTest` **não rodava**: o corpo `= runBlocking { checkAll(...) }`
    devolvia o resultado do `checkAll`, e o JUnit Jupiter ignora sem aviso
    métodos de teste que não retornam `void`. Corpos em bloco; os 3 testes
    passaram a rodar (e falharam com `TODO()` antes do comportamento).
    Todo `*PropTest` futuro precisa do corpo em bloco.
  - `HomeFlowTest`: o D8 recusa espaço em nome de método antes do DEX 040
    (`minSdk` < 30). Nome `appLaunchesOnHome`; exceção registrada no
    ADR-T01-1 e no AC-6.
- 2026-12-08 — **Testes além do spec:** `RngTest > rng with a known seed
  yields the pinned SplitMix64 values`, `RngTest > nextInt over the full int
  range stays within bounds`, `FakeClockTest > fake clock is usable where a
  clock is injected`, `MainActivityTest > main activity opens on home`
  (Robolectric, AC-6).
- 2026-12-08 — **Qualidade.** Lint: regras de backup
  (`data_extraction_rules.xml`, `backup_rules.xml`: nada sai do aparelho);
  `OldTargetApi` desligado (decisão do ADR-T01-2); `ObsoleteSdkInt`
  ignorado só para `mipmap-anydpi-v26` em `app/lint.xml`, porque mover o
  ícone adaptativo para `mipmap-anydpi` faz o AGP 9.5 descartá-lo e o
  manifesto não linka. Detekt: `UnusedPrivateMember` ignora `@Preview`.
  `testReleaseUnitTest` não roda no `check` (o AGP 9 só liga os testes de
  unidade do `debug`).
- 2026-12-08 — **Gates:**
  - `./gradlew check`: verde no último commit e num clone limpo da branch
    (AC-0). 27 testes: core 25 (incluindo 3 de propriedade), app 2
    (Robolectric).
  - `./gradlew koverVerify`: verde. Limiares novos: `:core` 100%, `:app`
    80% (medido 80,77%).
  - `./gradlew :core:test -Pfuzz`: verde, 100 000 iterações, seed
    `5715863718066179815`.
  - `./gradlew assembleDebugAndroidTest`: verde.
- 2026-12-08 — **Pendente (sem aparelho plugado):**
  `./gradlew connectedDebugAndroidTest` (`HomeFlowTest`, AC-6) e
  `./gradlew installDebug` (AC-7) não foram rodados. O dono precisa
  rodá-los com o celular no `adb` antes de marcar `done`.
- 2026-12-08 — **Verificado no aparelho** (`24094RAD4G`, Android 16, via
  `adb`): `./gradlew installDebug` instalou o APK (AC-7) e
  `./gradlew connectedDebugAndroidTest` passou com
  `HomeFlowTest > appLaunchesOnHome` (AC-6). Nada mais pendente.
- 2026-12-08 — Revisada pelo dono e integrada na `main` (`--no-ff`). Status `done`.
