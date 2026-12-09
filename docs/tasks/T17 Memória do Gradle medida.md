---
id: T17
title: Memória do Gradle medida
status: done
wave: 0
branch: task/T17-gradle-memory
depends_on: ["[[T01 Fundação do projeto Android]]", "[[T16 Batch de tasks sem acompanhamento]]"]
adrs: ["[[ADR-T17-1 Minimal Gradle memory and CPU]]"]
feature:
tutorial:
tags: [task, tooling]
---

# T17 Memória do Gradle medida

## Goal

Fazer o build gastar o mínimo de memória e CPU, para a máquina (7 GB,
várias sessões do agente e um navegador abertos ao mesmo tempo) não
travar. **Mais devagar é aceitável; travar não** (dono, 2026-12-09).
Depois da T17, um `./gradlew check` usa um processo de JVM a menos (sem
daemon do Kotlin), um worker, heaps e threads limitados, e o daemon não
fica horas ocioso segurando memória. O runner do batch roda com teto de
memória e CPU menores e prioridade baixa: se algo estourar, morre o
batch, não a máquina.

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

Decisão: [[ADR-T17-1 Minimal Gradle memory and CPU]].

- **AC-1** — **`gradle.properties` mínimo.** `org.gradle.jvmargs` com
  `-Xmx1280m -XX:MaxMetaspaceSize=768m -XX:+UseSerialGC
  -XX:ActiveProcessorCount=2 -XX:CICompilerCount=2`;
  `kotlin.compiler.execution.strategy=in-process` (sem daemon do Kotlin);
  `org.gradle.workers.max=1`; `org.gradle.parallel=false`;
  `org.gradle.daemon.idletimeout=600000` (10 min).
  *Teste:* `TestResources.test_gradle_properties_minimize_memory_and_cpu`.
- **AC-2** — **JVMs de teste enxutas.** Toda task `Test` de `core` e
  `app` roda com `maxHeapSize = 512m`, `maxParallelForks = 1` e
  `-XX:+UseSerialGC -XX:ActiveProcessorCount=1 -XX:TieredStopAtLevel=1`
  (configurado no `subprojects` do build raiz).
  *Teste:* `TestResources.test_test_jvms_are_capped`.
- **AC-3** — **Batch com teto baixo e prioridade baixa.** O escopo do
  runner passa a `MemoryHigh` 3G, `MemoryMax` 3584M, `MemorySwapMax`
  512M, `CPUQuota` 200% (`BATCH_CPU_QUOTA`) e `CPUWeight`/`IOWeight` 20
  (o interativo ganha a disputa).
  *Teste:* `TestRunner.test_memory_defaults_fit_the_machine` (expectativa
  nova: mudança de spec, em commit `test(T17)` próprio) e
  `TestRunner.test_batch_scope_caps_cpu_and_yields_priority`.
- **AC-4** — **Ainda passa.** `./gradlew check --rerun-tasks` do zero,
  sem nenhuma sobreposição de argumentos, num escopo de 3 GB e 3 núcleos,
  passa; pico, tempo e o `-Pfuzz` vão para o *Log*.
  *Teste:* manual, com a saída no *Log*.

## Out of scope

- Configurações fora do repositório (`~/.gradle/gradle.properties`, o
  navegador, as outras sessões).
- Encerrar daemons que outras sessões estejam usando.

## Files owned

- `gradle.properties`
- `build.gradle.kts` (raiz: JVMs de teste no bloco `subprojects`)
- `.claude/skills/batch-tasks/batch.sh` (escopo do batch e cabeçalho)
- `.claude/skills/batch-tasks/SKILL.md`
- `.claude/skills/batch-tasks/tests/test_game.py` (`TestRunner`, `TestResources`)
- `docs/decisions/ADR-T17-1 Minimal Gradle memory and CPU.md`
- `docs/Home.md`

## Subtasks (one commit each)

- [x] spec — `docs(T17): specify minimal gradle memory and cpu`
- [x] tests — `test(T17): expect minimal memory and cpu settings`
- [x] models — pulado: não há tipos novos
- [x] behaviour — `feat(T17): minimize gradle and batch memory and cpu`
- [x] quality — pulado se o `check` passar sem ajuste
- [x] docs — `docs(T17): record gradle memory log`

## Log

- 2026-12-09 — Criada a pedido do dono, depois das medições acima (feitas
  com permissão para subir até 3 GB só para medir; o resto da sessão
  ficou em 1 GB e 1 núcleo, depois 3 núcleos). As medições usaram
  `-Pkotlin.compiler.execution.strategy=in-process` e um worker, então
  subestimam o caso real: por isso o AC-1 mede de novo com os padrões.
- 2026-12-09 — Escopo revisto a pedido do dono: em vez de dimensionar a
  memória pelo pico medido, **minimizar** memória e CPU, aceitando builds
  mais lentos. Na hora, o Chromium usava ~3,5 GB e só ~2 GB estavam
  disponíveis; não havia daemon do Gradle rodando. O ADR-T17-1, ainda
  `proposed`, foi reescrito com essa decisão.
- 2026-12-09 — Passos: spec (`9652810`), mudança de expectativa do teste
  da T16 em commit próprio (`67d7539`: 5G/6G → 3G/3584M, mudança de spec
  do ADR-T17-1, não enfraquecimento; o teste continua limitando os dois
  valores), testes novos vermelhos (`c3d356a`: valores antigos e
  configuração ausente), comportamento (`6c700fa`). Modelos pulados: não
  há tipos novos. Qualidade pulada: o `check` passou sem ajuste.
- 2026-12-09 — AC-4, com as configurações do repositório e nenhuma
  sobreposição de memória (`--no-daemon` só para não deixar daemon
  parado), num escopo de 3 GB, sem swap e com 3 núcleos:
  - `./gradlew check --rerun-tasks`: verde, 138 tasks, pico do cgroup
    2,3 GB (inclui o cache de arquivos do kernel), 5 min 8 s, 8 min de
    CPU (média de 1,6 núcleo);
  - `./gradlew :core:test -Pfuzz`: verde, pico 895 MB, 5 min 2 s.
  A comparação com a configuração antiga (`-Xmx4g`, daemon do Kotlin
  separado, workers padrão) não foi medida do zero: a tabela acima já
  usava Kotlin em processo e um worker. O ganho de verdade está no que
  deixa de existir: o segundo processo (daemon do Kotlin, que herdava
  4g), os workers em paralelo e o daemon parado por 3 h.
- 2026-12-09 — Integrada na `main` a pedido do dono ("apenas faça
  alterações"), sem push. ADR-T17-1 aceito. Daemons que outras sessões
  já tenham aberto com a configuração antiga continuam até expirar (3 h
  ociosos) ou até um `./gradlew --stop`; não os encerrei para não
  derrubar um build em andamento.
