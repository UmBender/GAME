---
id: T17
title: Memória do Gradle medida
status: ready
wave: 0
branch: task/T17-gradle-memory
depends_on: ["[[T01 Fundação do projeto Android]]", "[[T16 Batch de tasks sem acompanhamento]]"]
adrs: ["[[ADR-T17-1 Gradle memory sized from measured peaks]]"]
feature:
tutorial:
tags: [task, tooling]
---

# T17 Memória do Gradle medida

## Goal

Trocar o `-Xmx4g` do `gradle.properties`, que entrou na T01 sem medição,
por valores tirados de builds medidos nesta máquina (7 GB de RAM), e
baixar junto os limites de memória do runner do batch (T16), que foram
calculados a partir dos 4g. Depois da T17, um `./gradlew check` do zero
cabe com folga em 3 GB, e o batch deixa mais memória livre para o resto
da máquina.

## Medições de partida (2026-12-09)

`./gradlew check --rerun-tasks -x batchToolTest`, build do zero, Kotlin
em processo, `--max-workers=1`, até 3 núcleos, num escopo systemd com
`MemoryMax` e sem swap. O pico é o do cgroup inteiro (todos os processos
do build e o cache de arquivos do kernel).

| Limite | JVM do Gradle | Resultado | Pico | Tempo |
|---|---|---|---|---|
| 1 GB | `-Xmx640m` | OOM em `:app:compileDebugKotlin` | 1 GB | ~8 min |
| 1 GB | `-Xmx512m`, metaspace 256m, SerialGC | OOM em `:app:compileDebugKotlin` | 1 GB | 49 s |
| 2 GB | `-Xmx1g` | OOM em `:app:testDebugUnitTest` (Robolectric) | 2 GB | 2 min 46 s |
| 3 GB | `-Xmx1g`, metaspace 384m | passa, aviso de metaspace esgotado | 2,5 GB | 3 min 25 s |
| 3 GB | `-Xmx1g`, metaspace 768m | passa, sem aviso | 2,3 GB | 4 min 25 s |

O que pesa: a compilação do `:app` (Kotlin + plugin do Compose + AGP)
passa de 1 GB no total; os testes Robolectric rodam numa JVM própria, ao
lado do daemon; e o metaspace dos plugins passa de 384 MB. Falta medir o
caso real: daemons do Gradle e do Kotlin separados (sem `in-process`),
workers em paralelo e o daemon reaproveitado entre builds.

## Spec

Valores de partida (ADR-T17-1, `proposed`): `org.gradle.jvmargs=-Xmx1536m
-XX:MaxMetaspaceSize=768m -Dfile.encoding=UTF-8`; daemon do Kotlin
`kotlin.daemon.jvmargs=-Xmx1g -XX:MaxMetaspaceSize=512m`; runner com
`BATCH_MEMORY_HIGH` 3G e `BATCH_MEMORY_MAX` 4G. O passo de spec confirma
ou ajusta esses números com as medições do AC-1 antes de qualquer código,
e o ADR vai para `accepted` com os números finais.

- **AC-1** — **Medição do caso real.** Com os valores novos, num escopo
  de 3 GB sem swap, com as estratégias padrão (daemon do Gradle e do
  Kotlin, workers padrão): (a) `./gradlew check --rerun-tasks` do zero
  passa; (b) um segundo `./gradlew check` com o mesmo daemon passa sem o
  aviso "running out of JVM Metaspace"; (c) `./gradlew :core:test -Pfuzz`
  passa. Pico e tempo de cada um no *Log*, ao lado dos de `-Xmx4g`.
  *Teste:* manual, com a saída no *Log*.
- **AC-2** — **`gradle.properties`.** `org.gradle.jvmargs` e
  `kotlin.daemon.jvmargs` com os valores do ADR.
  *Teste:* `TestRunner.test_gradle_jvmargs_match_the_measured_budget`
  (lê o `gradle.properties` do repositório: heap e metaspace explícitos,
  e a soma dos dois daemons mais a JVM de teste cabe em `BATCH_MEMORY_HIGH`).
- **AC-3** — **Limites do runner.** `batch.sh` passa a `MemoryHigh` 3G e
  `MemoryMax` 4G (ou o que o AC-1 mostrar), ainda com espaço para a
  sessão do agente.
  *Teste:* `TestRunner.test_memory_defaults_fit_the_machine`, com os
  valores esperados novos. Mudar a expectativa de um teste existente é
  mudança de spec, não enfraquecimento: vai num commit `test(T17)`
  próprio, com o motivo no *Log*, antes do código.
- **AC-4** — **Documentação.** O ADR-T16-2/ADR-T16-1 não são reescritos;
  o ADR-T17-1 os emenda. O `SKILL.md` e o cabeçalho do `batch.sh` citam
  os valores novos.
  *Teste:* revisão.

## Out of scope

- Mudar a memória da JVM dos testes Robolectric (`maxHeapSize`), a não ser
  que o AC-1 mostre que é ela que estoura.
- Paralelismo do Gradle (`org.gradle.parallel`, `--max-workers`).

## Files owned

- `gradle.properties`
- `.claude/skills/batch-tasks/batch.sh` (padrões de memória e cabeçalho)
- `.claude/skills/batch-tasks/SKILL.md`
- `.claude/skills/batch-tasks/tests/test_game.py` (`TestRunner`)
- `docs/decisions/ADR-T17-1 Gradle memory sized from measured peaks.md`
- `docs/Home.md`

## Subtasks (one commit each)

- [ ] spec — `docs(T17): specify measured gradle memory`
- [ ] tests — `test(T17): expect the measured memory budget`
- [ ] models — pulado se não houver tipos novos (dizer no *Log*)
- [ ] behaviour — `feat(T17): size gradle and the batch from measurements`
- [ ] quality — `chore(T17): pass check with the new memory budget`
- [ ] docs — `docs(T17): record gradle memory log`

## Log

- 2026-12-09 — Criada a pedido do dono, depois das medições acima (feitas
  com permissão para subir até 3 GB só para medir; o resto da sessão
  ficou em 1 GB e 1 núcleo, depois 3 núcleos). As medições usaram
  `-Pkotlin.compiler.execution.strategy=in-process` e um worker, então
  subestimam o caso real: por isso o AC-1 mede de novo com os padrões.
