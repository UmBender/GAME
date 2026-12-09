---
id: ADR-T17-1
title: Minimal Gradle memory and CPU
status: proposed
kind: decision
date: 2026-12-09
task: T17
builds_on: ["[[ADR-T01-1 Toolchain versions and test wiring]]"]
amends: ["[[ADR-T16-1 Unattended batch runner ported from popis]]"]
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T17-1 Minimal Gradle memory and CPU

## Context

A máquina tem 7 GB de RAM e roda, ao mesmo tempo, várias sessões do
agente e um navegador (~3,5 GB). Ela trava quando a memória acaba. O
`gradle.properties` tem `-Xmx4g` desde a T01, sem medição. O daemon do
Kotlin herda esses argumentos e vira um segundo processo, que pode
chegar a 4 GB. Os dois ficam ociosos por horas segurando memória. O
escopo do batch (ADR-T16-1, decisão 5) foi dimensionado a partir disso:
5G para começar a frear e 6G de teto.

Medições de 2026-12-09 (detalhes na [[T17 Memória do Gradle medida]]),
com um build do zero, Kotlin em processo e um worker: em 1 GB o build
morre compilando o `:app`; em 2 GB, nos testes Robolectric; em 3 GB
passa, com heap de 1g e pico de 2,3 a 2,5 GB.

O dono decidiu (2026-12-09): **minimizar memória e CPU, aceitando builds
mais lentos**. Um build rápido que trava a máquina não serve.

## Decision

1. **Um processo de JVM a menos.** O Kotlin compila dentro do daemon do
   Gradle (`kotlin.compiler.execution.strategy=in-process`): não há
   daemon do Kotlin.
2. **Daemon do Gradle enxuto:** `-Xmx1280m -XX:MaxMetaspaceSize=768m`
   (o heap de 1g passou, mais uma margem para o reuso; o metaspace de
   384m esgotou), `-XX:+UseSerialGC` (uma thread de coleta e menos
   memória fora do heap), `-XX:ActiveProcessorCount=2` e
   `-XX:CICompilerCount=2` (menos threads de GC, JIT e pools).
3. **Uma coisa de cada vez:** `org.gradle.workers.max=1` e
   `org.gradle.parallel=false`.
4. **Daemon não fica parado:** `org.gradle.daemon.idletimeout=600000`
   (10 min, em vez de 3 h).
5. **JVMs de teste enxutas** (todas as tasks `Test` de `core` e `app`,
   pelo `subprojects` do build raiz): `maxHeapSize = 512m`,
   `maxParallelForks = 1`, `-XX:+UseSerialGC -XX:ActiveProcessorCount=1
   -XX:TieredStopAtLevel=1` (só o compilador JIT rápido: menos CPU e
   memória de compilação, testes longos mais lentos).
6. **Batch com teto baixo e prioridade baixa** (emenda a decisão 5 do
   ADR-T16-1): `MemoryHigh` 3G, `MemoryMax` 3584M, `MemorySwapMax` 512M,
   `CPUQuota` 200% (`BATCH_CPU_QUOTA`), `CPUWeight` e `IOWeight` 20. Se
   algo estourar, o kernel mata o batch, não a máquina, e as sessões
   interativas ganham a disputa por CPU e disco.

## Alternatives considered

- **Manter `-Xmx4g`** — dois daemons podem passar de 8 GB de teto numa
  máquina de 7 GB; é o cenário que trava.
- **Dimensionar pelo pico medido** (heap 1536m, daemon do Kotlin com 1g,
  workers padrão; a primeira versão deste ADR) — mais rápido, mas mantém
  dois processos e paralelismo.
- **Caber em 1 GB** — medido: o build do zero morre compilando o `:app`.
- **Mudar `~/.gradle/gradle.properties`** — valeria para todos os
  projetos, mas fica fora do repositório e o sandbox do batch o deixa
  só leitura.

## Consequences

- Builds e testes mais lentos (uma thread de GC, um worker, JIT C1 nos
  testes, sem daemon do Kotlin para compilações incrementais).
- Se a margem não bastar, o sintoma é `OutOfMemoryError` ou o aviso de
  metaspace num build, não a máquina travada. A correção é medir de novo
  e escrever um ADR que emende este.
- O teste `TestRunner.test_memory_defaults_fit_the_machine` (T16) muda de
  expectativa, em commit próprio da T17.

## Rollback plan

Voltar o `gradle.properties` e o bloco de testes do build raiz ao estado
anterior, devolver os limites antigos ao `batch.sh` (5G/6G, sem limite de
CPU), com um ADR `rollback` e um commit `revert(T17)`.
