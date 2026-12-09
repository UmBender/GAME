---
id: ADR-T16-1
title: Unattended batch runner ported from popis
status: accepted
kind: decision
date: 2026-12-09
task: T16
builds_on: ["[[ADR-0002 Pure core module and Android app module]]", "[[ADR-T01-1 Toolchain versions and test wiring]]"]
amends: []
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T16-1 Unattended batch runner ported from popis

## Context

A onda 3 rodou de madrugada com o agente numa sessão interativa só, e
parou na T12: uma sessão longa gasta o limite de uso, não sobrevive a
queda de rede nem a reboot, e nada impede que ela mexa na `main` ou dê
push. O popis já resolveu isso com o skill `batch-tasks` (commit
`73c2b87`). As decisões dele estão nos ADRs do popis:

- **ADR-0003** — suíte rápida no gate diário e uma sessão por fase do
  fluxo (passos 1–4, depois 5–7), com `verify=full` para tasks grandes;
- **ADR-T73-1** — sessões pequenas, com teto de gasto, sem `--resume`;
  sem progresso é tentativa falha;
- **ADR-T81-1** — toda sessão num `bwrap` (repositório gravável, resto só
  leitura, sem credenciais), uma lista curta de negação no lugar de uma
  lista de permitidos, e proteção de refs pelo runner;
- **ADR-T81-2** — modo split: gate de spec objetivo, reparo de teste
  auditado, dois motivos de bloqueio (`blocked-owner`, `blocked-env`);
- **ADR-T81-3** — os prompts que restam são respondidos por `approve.py`,
  que reconfere a lista de negação;
- **ADR-T108-1** — a auditoria congela só os testes de regressão que já
  existiam na base da task.

O dono decidiu (nota da T16, 2026-12-09) trazer o skill inteiro, com
Claude Code e agy, modo split mantido e os testes do runner no
`./gradlew check`.

## Decision

1. O skill vem do popis para `.claude/skills/batch-tasks/` com todos os
   comportamentos acima. As decisões do popis valem aqui como estão,
   salvo o que este ADR e o [[ADR-T16-2 Gradle and Android inside the batch sandbox]]
   adaptam.
2. **Gates em Gradle.** `BATCH_VERIFY` = `./gradlew check`;
   `BATCH_VERIFY_FULL` = `./gradlew check koverVerify && ./gradlew
   :core:test -Pfuzz`. O gate de spec compila os testes de `core` e `app`,
   apaga os resultados antigos, roda `./gradlew test --continue` e lê os
   XML JUnit de `*/build/test-results/`. Contam como spec ruim as falhas
   de ligação da JVM (`ClassNotFoundException`, `NoClassDefFoundError`,
   `NoSuchMethodError`, `NoSuchFieldError`, `AbstractMethodError`,
   recurso Android ausente, `ExceptionInInitializerError`); asserção e
   `NotImplementedError` (o `TODO()` dos modelos) são vermelho aceitável.
3. **Auditoria em Kotlin.** Testes são `src/test` e `src/androidTest`; a
   contagem soma `@Test`, `checkAll`/`forAll`, `should…` e `assert…`;
   `@Disabled`, `@Ignore`, `enabled = false`, `x`/`f`-prefix do Kotest,
   `checkAll(<número>` e queda nos literais de `iterations` reprovam o
   commit. `BATCH_TEST_FROZEN` vira uma regex que pega os pacotes
   `regressions` de `core` e de `app`.
4. **Regras de sessão do GAME** em `unattended.md`: o fluxo do AGENTS.md
   (inglês no código, português nas notas, `TODO()` nos modelos), escolha
   aberta como `DECISÃO PENDENTE DO DONO` no *Log* (ADR `proposed` se for
   de arquitetura), `connectedDebugAndroidTest` sempre **PENDENTE** no
   batch, branches empilhadas com `after:<ID>` no plano.
5. **Recursos:** escopo systemd com `MemoryHigh` 5G e `MemoryMax` 6G
   (máquina de 7 GB, Gradle a `-Xmx4g`) e 10 GB livres no disco.
6. **Testes do runner no `check`:** a task `batchToolTest` do build raiz
   roda `python3 -m unittest discover` na pasta de testes do skill, com
   entradas e saída declaradas.

## Alternatives considered

- **Continuar com uma sessão interativa longa** — foi o que parou a onda
  3: sem retomada, sem teto, sem proteção da `main`.
- **Ferramentas prontas** (nightlight, tarefas agendadas na nuvem,
  orquestradores tipo kanban) — avaliadas na nota da T16: dependem de PRs
  e `gh`, não alcançam a SDK local ou são feitas para o dono presente.
- **Reescrever o runner em Kotlin/Gradle** — duplicaria um runner que já
  tem uma suíte de integração; bash e Python da biblioteca padrão já
  estão na máquina e não entram no APK.
- **Deixar os testes do runner fora do `check`** — o dono pediu que
  entrassem: um runner quebrado na `main` estraga a noite inteira.

## Consequences

- T13, T08 e T09 podem rodar pelo batch depois que a T16 entrar na
  `main` (o runner roda de uma cópia tirada da `main`).
- `./gradlew check` passa a exigir `python3`, `git` e `bwrap` na máquina,
  e fica uns minutos mais lento quando o skill muda (a task fica em dia
  quando ele não muda).
- Mudanças no runner do popis não chegam aqui sozinhas: portar de novo é
  uma task.
- A lista de negação é de texto; abreviações de tasks do Gradle escapam
  dela, e quem segura o aparelho é o sandbox (ADR-T16-2).

## Rollback plan

Apagar `.claude/skills/batch-tasks/`, a task `batchToolTest` e o plugin
`base` do build raiz, e as linhas do `.gitignore`, com um ADR `rollback`
e um commit `revert(T16)`. Nada fora do skill depende dele.
