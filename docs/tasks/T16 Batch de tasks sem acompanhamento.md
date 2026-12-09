---
id: T16
title: Batch de tasks sem acompanhamento
status: ready
wave: 0
branch: task/T16-batch-runner
depends_on: ["[[T01 Fundação do projeto Android]]"]
adrs: []
feature:
tutorial:
tags: [task, tooling]
---

# T16 Batch de tasks sem acompanhamento

## Goal

Trazer para o GAME o skill `batch-tasks` do popis
(`~/repos/org/popis/.claude/skills/batch-tasks/`), adaptado a Gradle,
Kotlin e Android. Ele tem duas fases. Na primeira, o dono planeja uma
fila de tasks e responde de antemão às decisões que elas pedirão. Na
segunda, um runner (`batch.sh run`) implementa a fila sem ninguém olhando:
uma sessão do agente por fase do fluxo, cada uma num sandbox `bwrap`.
O runner sobrevive a limite de uso, queda de rede, crash e reboot,
confere ele mesmo os gates e desfaz o que a sessão fizer fora da branch
da task. Depois da T16, as tasks restantes da onda 3 (T13, T08, T09)
rodam pelo batch, sem que o dono precise intervir.

## Decisões do dono (2026-12-09)

- **Agentes:** Claude Code **e** agy, como no popis (`agy-gate.py`,
  `.agents/hooks.json`, `unattended-agy.md`).
- **Testes do runner no `check`:** os testes Python do runner
  (`python3 -m unittest`) viram uma task Gradle ligada ao
  `./gradlew check`.
- **Modo split** (modelo forte faz spec e testes, modelo barato
  implementa) **mantido**, com o gate de spec e a auditoria de testes
  adaptados a Gradle e Kotlin.

## Spec

O ponto de partida é a cópia fiel do skill do popis (commit `73c2b87`),
com os testes dele passando. As adaptações abaixo são o que muda. No passo
de spec, cada AC ganha o nome final dos testes. Os nomes abaixo são os
previstos, em `.claude/skills/batch-tasks/tests/test_batch.py` (classe e
método).

- **AC-1** — **Paridade com o popis.** Todos os comportamentos do runner
  do popis continuam valendo no GAME, com os testes portados passando:
  fila, estados, retomada depois de crash, espera de limite de uso e de
  rede, `stop`, `unblock`/`reset`, relatório, proteção de refs, cópia do
  runner a partir da `main`, sessões por fase, orçamento por sessão,
  modo split, reparo auditado de testes e gate do agy.
  *Testes:* a suíte portada de `test_batch.py`, inteira.
- **AC-2** — **Gates em Gradle.** `BATCH_VERIFY` padrão é
  `./gradlew check`; `BATCH_VERIFY_FULL` é `./gradlew check koverVerify`
  mais `./gradlew :core:test -Pfuzz`. O gate de spec compila
  (`:core:compileTestKotlin :app:compileDebugUnitTestKotlin`) e lê os
  XML JUnit que o Gradle grava em `*/build/test-results/`. Falha que
  conta como spec ruim: erro de compilação, classe ou recurso ausente,
  `ClassNotFoundException`, `NoSuchMethodError`. Contam como vermelho
  aceitável: falha de asserção e `NotImplementedError` (`TODO()`).
  *Testes previstos:* `TestGradleGates.test_verify_defaults_to_gradle_check`,
  `TestGradleGates.test_spec_gate_reads_gradle_junit_reports`,
  `TestJunitCheck.test_todo_and_assertion_failures_pass_the_spec_gate`,
  `TestJunitCheck.test_compile_and_missing_class_failures_reject_the_spec`.
- **AC-3** — **Auditoria de testes em Kotlin.** Arquivos de teste são
  `*/src/test/**` e `*/src/androidTest/**`. A contagem que não pode cair
  soma `@Test`, `checkAll(` e asserções Kotest (`shouldBe`,
  `shouldThrow`, …). Linha adicionada com `@Disabled`, `@Ignore`,
  `enabled = false`, `xtest`/`fcontext`/f-prefix do Kotest, ou com menos
  iterações em `PropConfig`, é reprovada. Ficam congelados os arquivos
  dos pacotes `regressions` de `core` e `app` que já existiam na base.
  *Testes previstos:* `TestKotlinAudit.test_counts_kotlin_tests_and_assertions`,
  `TestKotlinAudit.test_rejects_disabled_ignored_and_focused_tests`,
  `TestKotlinAudit.test_freezes_regression_tests_of_core_and_app`.
- **AC-4** — **Gradle e Android no sandbox.** Dentro do `sandbox.sh`:
  - `~/.gradle` é gravável, menos `init.d/`, `init.gradle*` e
    `gradle.properties`, que ficam só leitura (um init script rodaria em
    todo build, inclusive nos gates do runner);
  - a SDK (`ANDROID_HOME`) e o Java do sdkman ficam só leitura;
  - `ANDROID_USER_HOME` aponta para o `/tmp` privado, e `~/.android`
    (`adbkey`, `debug.keystore`) fica escondido.
  O autoteste do `batch.sh check` roda `./gradlew --offline help` no
  sandbox.
  *Testes previstos:* `TestSandbox.test_gradle_home_writable_but_init_scripts_read_only`,
  `TestSandbox.test_android_user_home_is_private_and_adb_keys_hidden`.
- **AC-5** — **Lista de proibições do GAME.** Ficam as do popis que
  valem aqui (`git push`, `reset --hard`, `rebase`, `branch -D/-d`,
  `commit --amend`, `filter-branch`, `tag`, `stash drop/clear`, `clean`,
  `sudo`, `claude`, `agy`). Saem as de `npm`. Entram `adb` e as tasks
  Gradle que mexem no celular (`installDebug`, `uninstallAll`,
  `connected*AndroidTest`): o servidor do `adb` responde em
  `localhost:5037` mesmo dentro do sandbox, e o teste instrumentado
  desinstala o app do dono. "Dependência nova só com ADR" é regra de
  processo e fica em `unattended.md`, não na lista.
  *Testes previstos:* `TestDenyRules.test_device_commands_are_denied`,
  `TestDenyRules.test_gradle_check_and_tests_are_allowed`.
- **AC-6** — **Regras de sessão do GAME.** `unattended.md` passa a citar
  o fluxo do AGENTS.md do GAME: commits em inglês, notas em português,
  `TODO()` no passo de modelos. Uma escolha aberta vira linha
  `DECISÃO PENDENTE DO DONO` no *Log* e, se for de arquitetura, um ADR
  `proposed`. `connectedDebugAndroidTest` nunca roda no batch: fica
  **PENDENTE** no *Log*. O `plan.template.md` ganha a política de branches
  empilhadas (`after:<ID>`), que já existe no runner.
  *Testes previstos:* `TestPrompt.test_prompt_carries_the_game_rules`.
- **AC-7** — **Recursos da máquina.** Os limites de memória padrão
  cabem nos 7 GB desta máquina (`BATCH_MEMORY_HIGH`/`BATCH_MEMORY_MAX`,
  com o daemon do Gradle a `-Xmx4g`). O espaço livre mínimo leva em conta
  os caches do Gradle.
  *Testes previstos:* `TestRunner.test_memory_defaults_fit_the_machine`.
- **AC-8** — **Ligação no `check`.** Uma task Gradle `batchToolTest` no
  build raiz roda a suíte com `python3 -m unittest discover` e entra no
  `./gradlew check`. Ela declara entradas e saídas para ser cacheável.
  *Teste:* `./gradlew check --dry-run` lista `:batchToolTest`
  (conferido no *Log*), e a suíte passa.
- **AC-9** — **Na máquina de verdade.** `batch.sh check` dá tudo `ok`.
  Um ensaio com uma fila de uma task de teste (`plan` → `run` com
  `BATCH_STOP_AT` curto) termina em `review` ou para de forma limpa, e o
  `report` sai coerente.
  *Teste:* manual, com a saída registrada no *Log*.

## Out of scope

- Rodar tasks em paralelo (o popis roda uma sessão por vez, de
  propósito).
- Abrir PRs ou dar push: o sandbox não tem credenciais, e integrar
  continua sendo do dono.
- Teste instrumentado no aparelho durante o batch.

## Files owned

- `.claude/skills/batch-tasks/**` (novo: runner, sandbox, gates, regras,
  modelos e testes).
- `.agents/hooks.json` (gate do agy), se o runner não o instalar sozinho.
- `.gitignore`: `/.batch/`, `/.batch-*/`, `__pycache__/`.
- `build.gradle.kts` (raiz): task `batchToolTest` no `check`.
- `AGENTS.md`: seção *Skills de agente* e tabela de gates.
- `docs/decisions/ADR-T16-*`: adoção do runner (com o contexto dos ADRs
  do popis: ADR-0003, ADR-T73-1, ADR-T81-1..3, ADR-T108-1) e Gradle no
  sandbox.
- `docs/Home.md`.

## Subtasks (one commit each)

- [ ] spec — `docs(T16): specify batch runner acceptance criteria`
- [ ] tests — `test(T16): add failing tests for the gradle batch runner`
- [ ] models — `feat(T16): import the batch runner from popis`
- [ ] behaviour — `feat(T16): adapt the batch runner to gradle and kotlin`
- [ ] quality — `chore(T16): wire runner tests into check`
- [ ] docs — `docs(T16): record batch runner log`

## Log

- 2026-12-09 — Criada a pedido do dono, depois da T12. A **onda 3 está
  pausada** depois da T12 (`task/T12-sliding-puzzle`, em `review`); T13,
  T08 e T09 rodam pelo batch quando a T16 estiver integrada na `main`
  (o runner roda a partir de uma cópia tirada da `main`). T13 continua
  empilhada sobre a T12 (`after:T12` na fila).
- 2026-12-09 — Ferramentas prontas avaliadas e descartadas:
  [nightlight](https://github.com/c0d3ster/nightlight) depende de
  `gh`/PRs e não tem sandbox; as tarefas agendadas na nuvem não alcançam
  a SDK local nem o aparelho; NachtSchicht, claude-overnight e os
  orquestradores tipo kanban são imaturos ou feitos para trabalho com o
  dono presente.
- 2026-12-09 — A branch sai da `main`, e não da pilha da onda 3: a T16
  não depende de nenhum jogo. Ao integrar, o `docs/Home.md` deve dar um
  conflito simples com as branches da onda 3 (linhas vizinhas da tabela).
