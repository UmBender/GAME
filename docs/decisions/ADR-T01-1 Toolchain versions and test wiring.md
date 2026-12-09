---
id: ADR-T01-1
title: Toolchain versions and test wiring
status: proposed
kind: decision
date: 2026-12-08
task: T01
builds_on: ["[[ADR-0001 Native Android app in Kotlin and Jetpack Compose]]", "[[ADR-0002 Pure core module and Android app module]]"]
amends: []
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T01-1 Toolchain versions and test wiring

## Context

O ADR-0001 deixou para a T01 fixar as versões de AGP, Kotlin e Compose BOM
com as estáveis do dia, e escolheu as ferramentas (JUnit 5, Kotest,
Robolectric, ktlint, detekt, Kover) sem dizer como ligá-las ao Gradle.
Algumas peças pedem dependências e plugins que nenhum ADR cita, e o
`AGENTS.md` exige um ADR para toda dependência nova.

## Decision

**Versões** (estáveis em 2026-12-08, no `gradle/libs.versions.toml`):

| Peça | Versão |
|------|--------|
| Gradle wrapper | 9.9.3 |
| Android Gradle Plugin | 9.5.3 |
| Kotlin (KGP, plugin Compose) | 2.5.0 |
| Compose BOM | 2026.12.00 |
| `androidx.activity:activity-compose` | 1.13.0 |
| JUnit Jupiter (`:core`) | 5.14.5 |
| Kotest assertions + property | 6.2.7 |
| `kotlinx-coroutines-core` (testes do `:core`) | 1.11.0 |
| Robolectric | 4.18.1 |
| JUnit 4 + `androidx.test.ext:junit` (testes do `:app`) | 4.13.2 / 1.3.0 |
| `androidx.test:runner` (instrumentado) | 1.7.0 |
| ktlint (plugin `org.jlleitschuh.gradle.ktlint`) | 1.8.0 (plugin 15.0.0) |
| detekt | 1.23.8 |
| Kover | 0.9.11 |

Se uma versão não fechar com as outras, a T01 usa a estável anterior e
registra no *Log*.

**Ligações:**

- Pacotes `dev.game.core` e `dev.game.app`; `applicationId` `dev.game`.
  `minSdk 26`, `targetSdk 35`; `compileSdk` em
  [[ADR-T01-2 Compile against SDK 37]].
- O AGP 9 compila Kotlin sozinho (*built-in Kotlin*): o `:app` não aplica
  `org.jetbrains.kotlin.android`, só o plugin do compilador Compose.
- `:core` testa com **JUnit Jupiter 5** e Kotest. As propriedades são
  chamadas de `checkAll` dentro de testes JUnit, com `runBlocking`; por
  isso `kotlinx-coroutines-core` entra como dependência de teste.
- `:app` testa telas com **Robolectric sobre JUnit 4**
  (`@RunWith(AndroidJUnit4::class)`): o Robolectric não tem runner para
  JUnit 5. O mesmo vale para os testes instrumentados.
- Testes instrumentados usam nomes em camelCase (`appLaunchesOnHome`), não
  em crases com espaços: com `minSdk` abaixo de 30 o D8 gera DEX anterior à
  versão 040, que não aceita espaço em nome de método. Testes na JVM
  (`:core` e Robolectric) seguem a regra de crases do `AGENTS.md`.
- Configuração das propriedades: o `check` usa seed fixa e 1 000
  iterações. `-Pfuzz` sobe para 100 000 iterações e sorteia uma seed (no
  script do Gradle, impressa no console); `-PpropSeed=<seed>` fixa a seed.
  Os testes leem isso de propriedades de sistema (`game.fuzz`,
  `game.propSeed`).
- `PurityTest`, `FocusedTest` e `ModuleBoundaryTest` são testes do `:core`
  que leem os fontes do repositório inteiro a partir da propriedade de
  sistema `game.rootDir`. As regras de varredura ficam em
  `core/src/test/.../rules/SourceRules.kt`, com testes próprios.
- O relógio real do app é `app/src/main/.../RealClock.kt`
  (`SystemClock.elapsedRealtime()`), o único arquivo do `:app` que pode
  ler o tempo do sistema.
- O `Rng` é SplitMix64 escrito à mão em `Rng.kt`: não usa
  `kotlin.random`, então a sequência de uma seed não muda com a versão do
  Kotlin.
- Kover: um limiar de cobertura de linhas por módulo, no `build.gradle.kts`
  de cada módulo.

## Alternatives considered

- **Plugin `android-junit5` para rodar o Robolectric em JUnit 5** — mais um
  plugin de terceiros, e a extensão de Robolectric para JUnit 5 não é
  oficial. JUnit 4 no `:app` é o caminho suportado.
- **Kotest como runner (specs `FunSpec`)** — o `AGENTS.md` pede nomes de
  teste em crases no estilo JUnit; manter um runner só no `:core` é mais
  simples.
- **`kotlin.random.Random(seed)` dentro de `Rng`** — funciona, mas a
  sequência pode mudar entre versões do Kotlin e quebrar regressões
  gravadas com seed.

## Consequences

- Subir AGP, Kotlin ou Compose é editar o catálogo e rodar o `check`.
- O detekt 1.23.8 foi compilado com Kotlin 2.0.21; o build força essa
  versão na configuração `detekt` para ele rodar ao lado do Kotlin 2.5.
- O `:app` tem dois estilos de teste (JUnit 4) e o `:core` outro
  (JUnit 5); o `FocusedTest` cobre as anotações dos dois.

## Rollback plan

Voltar as versões no catálogo; trocar a ligação de testes do `:app` exige um
ADR novo que substitua este.
