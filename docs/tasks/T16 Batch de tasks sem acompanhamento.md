---
id: T16
title: Batch de tasks sem acompanhamento
status: done
wave: 0
branch: task/T16-batch-runner
depends_on: ["[[T01 Fundação do projeto Android]]"]
adrs: ["[[ADR-T16-1 Unattended batch runner ported from popis]]", "[[ADR-T16-2 Gradle and Android inside the batch sandbox]]"]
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

O ponto de partida é a cópia fiel do skill do popis (commit `73c2b87`, sem
mudanças até `fdce63a`). As adaptações abaixo são o que muda. Decisões:
[[ADR-T16-1 Unattended batch runner ported from popis]] e
[[ADR-T16-2 Gradle and Android inside the batch sandbox]].

Os testes ficam em `.claude/skills/batch-tasks/tests/`:
`test_batch.py` é a suíte do popis portada (classes `SandboxTest`,
`SessionTest`, `GuardTest`, `SpecGateTest`, `AuditTest`, `RepairTest`,
`BlockTest`, `AgyGateTest`, `ApproveToolTest`, `CheckTest`,
`FastBatchTest`, `StopTest`, `NotifyTest`); `test_game.py` tem os testes
novos do GAME. Os repositórios descartáveis dos testes não têm Gradle de
verdade: `tests/fake_gradlew.py` faz as vezes do `./gradlew`. Ele registra
os argumentos, falha a compilação quando um arquivo de teste tem a linha
`// fake: compile error` e, em `test`, grava um XML JUnit no formato do
Gradle (`<módulo>/build/test-results/test/TEST-<pacote>.<Classe>.xml`)
para cada `*Test.kt`, com um caso por linha `// fake: <nome> pass` ou
`// fake: <nome> fail <tipo>: <mensagem>`.

- **AC-1** — **Paridade com o popis.** Todos os comportamentos do runner
  do popis continuam valendo no GAME, com os testes portados passando:
  fila, estados, retomada depois de crash, espera de limite de uso e de
  rede, `stop`, `unblock`/`reset`, relatório, proteção de refs, cópia do
  runner a partir da `main`, sessões por fase, orçamento por sessão,
  modo split, reparo auditado de testes e gate do agy. Na suíte portada,
  só o que é de npm muda: os testes de gate de spec e de auditoria usam
  arquivos Kotlin e o `fake_gradlew.py` em vez de vitest, e o teste do
  `--changed {base}` do vitest sai (o Gradle não tem esse filtro; quem o
  substitui é `TestGradleGates`).
  *Testes:* `test_batch.py`, inteiro.
- **AC-2** — **Gates em Gradle.** `BATCH_VERIFY` padrão é
  `./gradlew check`; `BATCH_VERIFY_FULL` é
  `./gradlew check koverVerify && ./gradlew :core:test -Pfuzz`. O gate de
  spec compila (`BATCH_SPEC_TYPECHECK`, padrão
  `./gradlew :core:compileTestKotlin :app:compileDebugUnitTestKotlin`),
  apaga os resultados antigos, roda `./gradlew test --continue`
  (`BATCH_SPEC_TESTS`) e lê todos os XML JUnit de
  `BATCH_SPEC_JUNIT` (padrão `core/build/test-results app/build/test-results`;
  `junit-check.py` aceita diretórios). Um teste conta como do arquivo
  `core/src/test/kotlin/dev/game/core/FooTest.kt` quando a `classname` é
  `dev.game.core.FooTest` (ou `FooTest$Inner`). Falha que conta como spec
  ruim: `ClassNotFoundException`, `NoClassDefFoundError`,
  `NoSuchMethodError`, `NoSuchFieldError`, `AbstractMethodError`,
  `Resources$NotFoundException`, `UnsatisfiedLinkError`,
  `ExceptionInInitializerError`; erro de compilação reprova pelo passo de
  compilação. Contam como vermelho aceitável: falha de asserção e
  `NotImplementedError` (`TODO()`).
  *Testes:* `TestGradleGates.test_verify_defaults_to_gradle_check`,
  `TestGradleGates.test_verify_full_adds_kover_and_fuzz`,
  `TestGradleGates.test_spec_gate_reads_gradle_junit_reports`,
  `TestGradleGates.test_spec_gate_rejects_a_compile_error`,
  `TestJunitCheck.test_todo_and_assertion_failures_pass_the_spec_gate`,
  `TestJunitCheck.test_compile_and_missing_class_failures_reject_the_spec`,
  `TestJunitCheck.test_kotlin_test_file_maps_to_its_gradle_class`,
  `TestJunitCheck.test_reads_every_report_under_a_directory`.
- **AC-3** — **Auditoria de testes em Kotlin.** Arquivos de teste são
  `*/src/test/**`, `*/src/androidTest/**` e os `test_*.py` do runner. A
  contagem que não pode cair soma `@Test`, `checkAll(`/`forAll(`,
  asserções Kotest (`shouldBe`, `shouldThrow`, `should…`) e `assert…(`.
  Linha adicionada com `@Disabled`, `@Ignore`, `enabled = false`,
  `xtest(`/`xcontext(`/f-prefix do Kotest (`fcontext(`, `ftest(`, …), ou
  `checkAll(<número>` (iterações fora do `PropConfig`), é reprovada; um
  commit em que a soma dos literais `iterations = N`/`ITERATIONS = N`
  adicionados é menor que a dos removidos também. Ficam congelados os
  arquivos de qualquer diretório `regressions/` sob `src/test` ou
  `src/androidTest` (de `core` e de `app`) que já existiam na base
  (`BATCH_TEST_FROZEN` passa a ser uma regex).
  *Testes:* `TestKotlinAudit.test_counts_kotlin_tests_and_assertions`,
  `TestKotlinAudit.test_rejects_disabled_ignored_and_focused_tests`,
  `TestKotlinAudit.test_skip_patterns_table`,
  `TestKotlinAudit.test_rejects_fewer_property_iterations`,
  `TestKotlinAudit.test_freezes_regression_tests_of_core_and_app`.
- **AC-4** — **Gradle e Android no sandbox.** Dentro do `sandbox.sh`:
  - o `GRADLE_USER_HOME` (`~/.gradle`) tem a raiz só leitura e as
    subpastas de trabalho graváveis (`caches`, `wrapper`, `native`,
    `jdks`, `.tmp`, …): `init.d/`, `init.gradle*` e `gradle.properties`
    não podem ser criados nem mudados (um init script rodaria em todo
    build, inclusive nos gates do runner);
  - o registro de daemons do Gradle (`~/.gradle/daemon`) e o do daemon do
    Kotlin (`~/.local/share/kotlin`) ficam vazios e privados: um build no
    sandbox nunca fala com um daemon de fora dele;
  - a SDK (`ANDROID_HOME`) e o Java do sdkman ficam só leitura;
  - `ANDROID_USER_HOME` aponta para o `/tmp` privado, `~/.android`
    (`adbkey`, `debug.keystore`) fica escondido, e o `adb` aponta para uma
    porta sem servidor (`ANDROID_ADB_SERVER_PORT`, `ADB_SERVER_SOCKET`),
    sem `/dev/bus/usb`: o servidor do `adb` do dono, em
    `localhost:5037`, fica fora de alcance.
  O `batch.sh check` roda `./gradlew --offline -q help` no sandbox.
  *Testes:* `TestSandbox.test_gradle_home_writable_but_init_scripts_read_only`,
  `TestSandbox.test_host_gradle_and_kotlin_daemons_are_hidden`,
  `TestSandbox.test_android_user_home_is_private_and_adb_keys_hidden`,
  `TestSandbox.test_host_adb_server_is_out_of_reach`,
  `TestSandbox.test_check_runs_gradle_help_in_the_sandbox`.
- **AC-5** — **Lista de proibições do GAME.** Ficam as do popis que
  valem aqui (`git push`, `reset --hard`, `rebase`, `branch -D/-d`,
  `commit --amend`, `filter-branch`, `tag`, `stash drop/clear`, `clean`,
  `sudo`, `claude`, `agy`). Saem as de `npm`. Entram `adb` e as tasks
  Gradle que mexem no celular (`installDebug`, `uninstallAll`,
  `connected*AndroidTest`): o servidor do `adb` responde em
  `localhost:5037`, e o teste instrumentado desinstala o app do dono. A
  regra de texto não pega abreviações do Gradle (`./gradlew iD`); quem
  fecha esse buraco é o `adb` sem servidor do AC-4. "Dependência nova só
  com ADR" é regra de processo e fica em `unattended.md`, não na lista.
  *Testes:* `TestDenyRules.test_device_commands_are_denied`,
  `TestDenyRules.test_gradle_check_and_tests_are_allowed`,
  `TestDenyRules.test_npm_rules_are_gone`.
- **AC-6** — **Regras de sessão do GAME.** `unattended.md` (e
  `unattended-agy.md`) passa a citar o fluxo do AGENTS.md do GAME:
  commits em inglês, notas em português, `TODO()` no passo de modelos,
  `./gradlew` filtrado no lugar de npm. Uma escolha aberta vira linha
  `DECISÃO PENDENTE DO DONO` no *Log* e, se for de arquitetura, um ADR
  `proposed`. `connectedDebugAndroidTest` nunca roda no batch: fica
  **PENDENTE** no *Log*. O `plan.template.md` ganha a política de branches
  empilhadas (`after:<ID>`), que já existe no runner. Os prompts que o
  runner monta não citam npm.
  *Testes:* `TestPrompt.test_prompt_carries_the_game_rules`,
  `TestPrompt.test_rules_and_prompts_do_not_mention_npm`,
  `TestPrompt.test_plan_template_has_stacked_branches`.
- **AC-7** — **Recursos da máquina.** Os limites de memória padrão
  cabem nos 7 GB desta máquina, com o daemon do Gradle a `-Xmx4g`:
  `BATCH_MEMORY_HIGH` 5G e `BATCH_MEMORY_MAX` 6G. O espaço livre mínimo
  (`BATCH_MIN_FREE_GB`) passa a 10 GB, por causa dos caches do Gradle e
  dos `build/`.
  *Testes:* `TestRunner.test_memory_defaults_fit_the_machine`,
  `TestRunner.test_min_free_disk_counts_gradle_caches`.
- **AC-8** — **Ligação no `check`.** Uma task Gradle `batchToolTest` no
  build raiz (que passa a aplicar o plugin `base`) roda
  `python3 -m unittest discover -s .claude/skills/batch-tasks/tests` e
  entra no `./gradlew check`. Ela declara entradas (a pasta do skill, sem
  `__pycache__`) e uma saída (um marcador em `build/batchToolTest/`) para
  ficar em dia quando nada muda.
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
  modelos e testes, incluindo `tests/fake_gradlew.py`).
- `.gitignore`: `/.batch/`, `/.batch-*/`, `__pycache__/`.
- `build.gradle.kts` (raiz): plugin `base` e task `batchToolTest` no
  `check`.
- `AGENTS.md`: seção *Skills de agente* e tabela de gates.
- `docs/decisions/ADR-T16-1 Unattended batch runner ported from popis.md`
  e `docs/decisions/ADR-T16-2 Gradle and Android inside the batch sandbox.md`.
- `docs/Home.md`.

O `.agents/hooks.json` não entra: o runner o instala sozinho (`install_agy`)
e o ignora em `.git/info/exclude`.

## Subtasks (one commit each)

- [x] spec — `docs(T16): specify batch runner acceptance criteria`
- [x] tests — `test(T16): add failing tests for the gradle batch runner`
- [x] models — `feat(T16): import the batch runner from popis`
- [x] behaviour — `feat(T16): adapt the batch runner to gradle and kotlin`
- [x] quality — `chore(T16): wire runner tests into check`
- [x] docs — `docs(T16): record batch runner log`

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
- 2026-12-09 — Spec: além dos testes previstos, entram os que fecham
  buracos achados ao portar: daemons do Gradle e do Kotlin de fora do
  sandbox (um build no sandbox poderia rodar num daemon do dono, fora do
  `bwrap`) e o servidor do `adb` (abreviações de task do Gradle escapam
  da lista de texto). Os testes novos foram para `test_game.py`, e não
  para `test_batch.py`, para a suíte portada continuar comparável com a
  do popis.
- 2026-12-09 — Pedido do dono nesta sessão: todo o trabalho roda com no
  máximo 1 GB de RAM e 1 núcleo (`systemd-run --scope -p MemoryMax=1G
  -p MemorySwapMax=0 -p CPUQuota=100%` + `taskset -c 0`; Gradle com
  `--no-daemon --max-workers=1`, heap de 640 MB e Kotlin em processo).
  O preflight `./gradlew check` na `main` passou assim. Isso vale para
  esta sessão; os padrões do runner (AC-7) continuam os da máquina.
- 2026-12-09 — Passos: spec (`ad7bd58`), testes vermelhos (`14449c4`:
  76 testes, todos com `FileNotFoundError` porque o skill não existia),
  modelos (`13b84f8`: cópia fiel do popis; os testes portados caem no
  pre-flight do popis, "node_modules missing", e os do GAME nos
  comportamentos de npm), comportamento (`8eecc70`), qualidade
  (`1aecd24`) e docs.
- 2026-12-09 — TEST REPAIR (commit próprio `79ff9f0`, antes do código que
  o faz passar): `TestKotlinAudit.test_freezes_regression_tests_of_core_and_app`
  usava `sed 's/…/… // same/'`; o `//` fechava o comando do `sed`, a
  sessão falsa não commitava nada e a auditoria não tinha o que reverter.
  O delimitador virou `|`; a expectativa é a mesma (AC-3).
- 2026-12-09 — Desvios do spec, todos pequenos: (1) o `junit-check.py`
  recebe a lista de relatórios separada por `:` (o runner junta as
  palavras de `BATCH_SPEC_JUNIT`), e um caminho ausente é pulado em vez
  de dar erro 2: sem nenhum caso, o gate reprova com "no test cases";
  (2) a contagem do AC-3 também soma `def test_` (os testes Python do
  runner são arquivos de teste); (3) a linha de disco do `check` mostra
  `(min N)` também quando falha; (4) a porta do `adb` no sandbox é
  `BATCH_ADB_PORT` (padrão 15037); (5) `.agents/hooks.json` saiu dos
  *Files owned*: o `install_agy` do runner já o grava e o ignora.
- 2026-12-09 — Gates, todos sob o limite pedido pelo dono (1 GB, 1
  núcleo): `./gradlew check` verde (5 min, `:batchToolTest` com 76 testes
  OK em 250 s); `./gradlew check --dry-run` lista `:batchToolTest` antes
  de `:check` (AC-8); `./gradlew batchToolTest` de novo: `UP-TO-DATE`;
  `./gradlew koverVerify` verde (sem código Kotlin novo, limiares
  iguais); `./gradlew :core:test -Pfuzz` verde (seed
  231689678699965883).
- 2026-12-09 — **PENDENTE (AC-9), para o dono depois de integrar na
  `main`:** `run` e `check` se reexecutam de uma cópia do skill tirada da
  `main` (`git archive main`), que ainda não tem a T16; e um ensaio de
  verdade abre uma sessão paga do Claude e precisa de mais que o 1 GB
  desta sessão (o escopo do runner é de 6G). Depois do merge:
  `/batch-tasks plan <uma task pequena>` (ou uma task de teste), então
  `.claude/skills/batch-tasks/batch.sh check` (tudo `ok`, incluindo
  `gradle: ./gradlew --offline help runs in the sandbox`) e
  `BATCH_STOP_AT=$(date -d '+40 min' +%s) .claude/skills/batch-tasks/batch.sh run`;
  conferir `batch.sh report`. Registrar a saída aqui.
- 2026-12-09 — **DECISÃO PENDENTE DO DONO:** a lista de negação pega
  `install`/`connected` em qualquer linha que comece por `gradlew`, então
  `./gradlew test --tests '*installs*'` também seria negado (falso
  positivo, raro). Escolhi a regra larga porque o `adb` sem servidor do
  sandbox é a proteção de verdade e a lista é só a primeira barreira.
- 2026-12-09 — Revisada pelo dono e integrada na `main` (`--no-ff`). Status `done`. AC-9 (ensaio na máquina) continua PENDENTE: roda agora que o runner está na `main`.
