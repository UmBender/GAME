---
id: T18
title: Ensaio do batch
status: done
wave: 0
branch: task/T18-batch-rehearsal
depends_on: ["[[T01 Fundação do projeto Android]]", "[[T16 Batch de tasks sem acompanhamento]]"]
adrs: []
feature:
tutorial:
tags: [task, tooling, rehearsal]
---

# T18 Ensaio do batch

## Goal

Task de teste para o ensaio do runner do batch na máquina de verdade
(AC-9 da [[T16 Batch de tasks sem acompanhamento]]). Ela existe para
passar pelo fluxo inteiro sem ninguém olhando, em modo split (Sonnet faz
spec e testes, Haiku implementa): branch, spec, testes vermelhos, modelos
com `TODO()`, gate de spec com o Gradle real, implementação, `check` e
docs. O código é pequeno de propósito. **A branch não é integrada**:
depois do ensaio, o dono decide se apaga a branch e marca esta nota como
`dropped`.

O que ela entrega: uma função pura do `:core` que escreve um tempo
decorrido como relógio, no formato que um placar de jogo mostraria.

## Spec

`dev.game.core.rehearsal.formatClock(millis: Long): String`, em
`core/src/main/kotlin/dev/game/core/rehearsal/ClockText.kt`.

- **AC-1** — Menos de uma hora: `m:ss`, minutos sem zero à esquerda,
  segundos com dois dígitos. `0` → `"0:00"`, `999` → `"0:00"`,
  `1_000` → `"0:01"`, `61_000` → `"1:01"`, `3_599_999` → `"59:59"`.
  Testes: ``clock text under one hour is minutes and two digit seconds``
  e a tabela ``clock text table writes each elapsed time as expected``.
- **AC-2** — Uma hora ou mais: `h:mm:ss`. `3_600_000` → `"1:00:00"`,
  `36_061_000` → `"10:01:01"`. Testes:
  ``clock text from one hour on has hours and two digit minutes`` e a
  mesma tabela.
- **AC-3** — Trunca, nunca arredonda: frações de segundo são descartadas
  (`59_999` → `"0:59"`). Teste:
  ``clock text with a partial second truncates instead of rounding``.
- **AC-4** — Tempo negativo é erro: `formatClock(-1)` lança
  `IllegalArgumentException`. Teste:
  ``clock text with negative time throws IllegalArgumentException``.

Os testes ficam em
`core/src/test/kotlin/dev/game/core/rehearsal/ClockTextTest.kt`. Não é
gerador nem verificador de resposta: não precisa de teste de
propriedade.

### Como implementar

- Função de topo `fun formatClock(millis: Long): String`.
- `require(millis >= 0)` para o AC-4.
- Só aritmética inteira (sem `java.time`). Preencha com `padStart(2, '0')`,
  sem `String.format` (depende de `Locale`).
- Os divisores (1000, 60) são `private const val` no mesmo arquivo, para o
  `detekt` não acusar números mágicos.
- A cobertura do `:core` tem limiar 100 (`koverVerify`): não deixe ramo
  sem teste.

## Out of scope

- Usar o formatador em alguma tela.
- Qualquer mudança fora dos arquivos abaixo.

## Files owned

- `core/src/main/kotlin/dev/game/core/rehearsal/ClockText.kt`
- `core/src/test/kotlin/dev/game/core/rehearsal/ClockTextTest.kt`
- esta nota
- `docs/Home.md` (só a linha da T18 na tabela, no passo de docs)

## Subtasks (one commit each)

- [x] spec — `docs(T18): specify clock text acceptance criteria`
- [x] tests — `test(T18): add failing tests for clock text`
- [x] models — `feat(T18): add clock text signature`
- [x] behaviour — `feat(T18): implement clock text` (d9d1d5e)
- [ ] quality — `chore(T18): pass check` — sem commit: `check` e
  `koverVerify` verdes sem nenhuma mudança a fazer (o `TODO()` saiu no
  passo de comportamento).
- [x] docs — `docs(T18): record clock text log`

## Log

- 2026-12-09 — Criada a pedido do dono para o ensaio do batch (AC-9 da
  T16): modo split (`model=sonnet`, `impl=haiku`), sem prazo
  (`BATCH_STOP_AT` vazio), sem merge e sem push.
- 2026-12-09 — Spec: `docs/Home.md` entrou em *Files owned* porque o passo
  de docs atualiza o status da task nessa tabela (skill `implement-task`).
  Nenhum ADR novo.
- 2026-12-09 — Sessão de fase 2 (impl, modelo haiku). Passo de
  comportamento em d9d1d5e: `formatClock` com aritmética inteira,
  `require(millis >= 0)` e `padStart`, sem `String.format`. Nenhum teste
  foi reparado: `TEST REPAIR:` não se aplica, e nenhuma decisão de
  comportamento foi contestada. `DECISÃO PENDENTE DO DONO:` não se aplica.
- 2026-12-09 — Gates: `./gradlew :core:test --tests '*ClockTextTest'`
  verde. `./gradlew check koverVerify` verde **só com `BATCH_ROOT`
  desligado no ambiente** (`env -u BATCH_ROOT`): BUILD SUCCESSFUL; cobertura
  do `:core` em 100% (limiar mantido, sem subir); `:app` (limiar 91) sem
  mudança. Com `BATCH_ROOT` definido (como o runner exporta na sessão),
  `batchToolTest` falha em 1 de 81 testes (`ApproveToolTest`), porque o
  helper `Repo.env` herda `BATCH_ROOT` e `approve.py` escreve no
  repositório real. Bug que já está na `main`: `docs/tasks/T20 Teste do
  runner herda BATCH_ROOT.md`. Não foi corrigido aqui.
- 2026-12-09 — BLOCKED (batch, owner): o gate `./gradlew check` fica
  vermelho dentro do batch por causa do bug de T20, que está fora de
  *Files owned* desta task. Opções: (a) o dono autoriza T20 a rodar antes
  e esta task é retomada depois dela; (b) aceitar o `review` com este
  achado registrado. Recomendado: (a) — a correção é uma linha no
  `Repo.env` de `test_batch.py`, mais um teste de regressão, e não toca o
  comportamento do `approve.py`. Os passos de docs (status `review`,
  `docs/Home.md`) continuam pendentes até a decisão.
- 2026-12-09 — Manual checks: nenhum (sem tela). Instrumentado:
  `connectedDebugAndroidTest` **PENDENTE** (esta task não tem testes
  instrumentados; não foi rodado no batch, por regra).
- 2026-12-09 — Decisão do dono: opção (a). A T20 foi corrigida na
  branch `fix/batch-test-root-env` e integrada na `main` (e6d5f36); a
  `main` entrou nesta branch por merge. Gates com `BATCH_ROOT` definido
  (como dentro do batch): `./gradlew check koverVerify` BUILD SUCCESSFUL;
  `batchToolTest --rerun` com 83 testes OK, sem escrita no `.batch/` real.
  Status `review`. Passo de qualidade sem commit (nada a mudar).
- 2026-12-09 — Revisão aprovada pelo dono, que decidiu integrar o ensaio
  na `main` (apesar do plano inicial de não integrar). Status `done`.
