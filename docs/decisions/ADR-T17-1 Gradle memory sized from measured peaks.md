---
id: ADR-T17-1
title: Gradle memory sized from measured peaks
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

# ADR-T17-1 Gradle memory sized from measured peaks

## Context

O `gradle.properties` tem `org.gradle.jvmargs=-Xmx4g` desde a T01, um
valor comum em projetos Android que nunca foi medido aqui. O
ADR-T16-1 (decisão 5) calculou a partir dele os limites do escopo do
batch: `MemoryHigh` 5G e `MemoryMax` 6G, numa máquina de 7 GB. Com isso,
um batch pode tomar quase toda a memória da máquina.

Em 2026-12-09 o dono pediu que o trabalho do agente coubesse em 1 GB, e
depois autorizou até 3 GB só para medir. Um `./gradlew check` do zero
(`--rerun-tasks`, Kotlin em processo, um worker) deu (detalhes na
[[T17 Memória do Gradle medida]]):

- em 1 GB, morre por falta de memória compilando o `:app`, com heap de
  640m ou de 512m;
- em 2 GB com heap 1g, morre nos testes Robolectric (JVM própria);
- em 3 GB com heap 1g passa, com pico de 2,3 a 2,5 GB; com metaspace 384m
  o Gradle avisa que o metaspace esgotou e descarta o daemon, e com 768m
  não avisa.

O `-Xmx` é um teto. O que importa para a máquina é a soma dos processos:
daemon do Gradle, daemon do Kotlin (que por padrão herda os argumentos do
Gradle, ou seja, outro processo de até 4g) e JVMs de teste.

## Decision

Proposta, a confirmar pelas medições do AC-1 da T17 (o número final
entra aqui quando o ADR for aceito):

1. `org.gradle.jvmargs=-Xmx1536m -XX:MaxMetaspaceSize=768m
   -Dfile.encoding=UTF-8`: 50% de folga sobre o heap de 1g que passou, e
   metaspace com folga sobre o que esgotou.
2. `kotlin.daemon.jvmargs=-Xmx1g -XX:MaxMetaspaceSize=512m`: o daemon do
   Kotlin deixa de herdar o heap do Gradle e ganha um teto próprio.
3. A JVM dos testes (Robolectric) fica no padrão do Gradle (512m de heap),
   salvo se a medição mostrar que é ela que estoura.
4. O runner do batch passa a `MemoryHigh` 3G e `MemoryMax` 4G (emenda a
   decisão 5 do ADR-T16-1), o que deixa uns 3 GB para o resto da máquina
   e ainda cobre o build medido mais a sessão do agente.
5. Um número de memória do build só muda com uma medição registrada
   (pico do cgroup de um build do zero), não por costume.

## Alternatives considered

- **Manter `-Xmx4g`** — funciona, mas dois daemons podem chegar a 8 GB
  de teto numa máquina de 7 GB, e o batch reserva 6G por causa disso.
- **Caber em 1 GB** (heap pequena, Kotlin em processo, um worker) — medido:
  o build do zero morre compilando o `:app`.
- **Heap de 1g, exatamente o que passou** — sem folga para o daemon
  reaproveitado entre builds nem para workers em paralelo.
- **Desligar o daemon do Kotlin** (`in-process` fixo) — economiza um
  processo, mas deixa os builds incrementais mais lentos; fica para a
  medição decidir.

## Consequences

- Builds deixam mais memória livre; se a folga for pouca, o sintoma é
  `OutOfMemoryError` ou o aviso de metaspace, e a correção é uma nova
  medição e um ADR que emende este.
- O teste `TestRunner.test_memory_defaults_fit_the_machine` (T16) muda de
  expectativa em commit próprio da T17.
- Builds incrementais podem ficar um pouco mais lentos com menos heap
  (mais GC); a T17 registra o tempo ao lado do pico.

## Rollback plan

Voltar `gradle.properties` para `-Xmx4g`, tirar `kotlin.daemon.jvmargs`
e devolver 5G/6G ao `batch.sh`, com um ADR `rollback` e um commit
`revert(T17)`.
