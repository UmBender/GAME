---
id: T20
title: Teste do runner herda BATCH_ROOT
status: done
wave: 0
branch: fix/batch-test-root-env
depends_on: ["[[T16 Batch de tasks sem acompanhamento]]"]
adrs: []
feature:
tutorial:
tags: [task, bug, tooling]
---

# T20 Teste do runner herda BATCH_ROOT

## Goal

Corrigir um bug de isolamento nos testes do runner do batch
(`.claude/skills/batch-tasks/tests/test_batch.py`): o helper `Repo.env`
herda a variável `BATCH_ROOT` do ambiente de quem roda os testes. Dentro
de uma sessão do batch, `BATCH_ROOT` aponta para o repositório real, então
o teste de aprovações escreve no `.batch/out/` real em vez do repositório
temporário e falha.

## Bug

- **Reprodução:** dentro de uma sessão do batch (onde `BATCH_ROOT` está
  definido), rodar `./gradlew batchToolTest` ou `./gradlew check`.
- **Esperado:** os 81 testes do runner passam, em qualquer ambiente.
- **Obtido:** `ERROR: test_approve_tool_allows_commands_outside_the_deny_list`
  (`FileNotFoundError` em `.batch/out/T1-approvals.jsonl` do repositório
  temporário). O arquivo `T1-approvals.jsonl` aparece no repositório real.
- **Confirmado:** com `env -u BATCH_ROOT ./gradlew batchToolTest` os 81
  testes passam (T18, 2026-12-09).
- **Causa provável:** `Repo.env` faz `dict(os.environ)` e só sobrescreve
  as chaves que cita; `BATCH_ROOT` herdado sobrevive, e `approve.py` usa
  `BATCH_ROOT` antes do `cwd`.

## Spec

- **AC-1** — `Repo.env` remove `BATCH_ROOT` do ambiente herdado; quem
  quiser o valor passa `BATCH_ROOT=` explicitamente (como já faz
  `test_batch.py:189`). Teste: a suíte inteira passa com `BATCH_ROOT`
  definido no ambiente de quem chama (`BATCH_ROOT=/algum/lugar ./gradlew batchToolTest`).
  Teste: `T20BatchRootEnvRegressionTest.test_repo_env_drops_inherited_batch_root`.
- **AC-2** — Regressão: um teste novo em `test_batch.py` (ou módulo de
  regressão do runner) que define `BATCH_ROOT` no ambiente, chama o
  helper e confirma que o `approve.py` não escreve fora do repositório
  temporário. Commitado vermelho antes da correção. Teste:
  `T20BatchRootEnvRegressionTest.test_approve_tool_logs_into_the_test_repo_with_batch_root_set`
  em `tests/test_t20_batch_root_env_regression.py`.

## Out of scope

- Mudar o comportamento de `approve.py` ou do `batch.sh`.

## Files owned

- `.claude/skills/batch-tasks/tests/test_batch.py`
- `.claude/skills/batch-tasks/tests/test_t20_batch_root_env_regression.py`
- esta nota

## Subtasks (one commit each)

- [x] test — `test(T20): add failing regression test for inherited BATCH_ROOT`
- [x] fix — `fix(T20): clear inherited BATCH_ROOT in the runner test env`
- [x] docs — `docs(T20): record batch root env log`

## Log

- 2026-12-09 — Achado durante a T18 (ensaio do batch). Não é da T18: já
  está na base (`main`), por isso não foi corrigido na branch da T18.
  Esta nota foi criada conforme o AGENTS.md (*Bug achado durante uma
  task*).
- 2026-12-09 — Causa confirmada: `Repo.env` partia de `dict(os.environ)`
  e só removia `BATCH_AGENT`, `BATCH_MODEL`, `BATCH_STOP_AT` e `TMUX`.
  Correção: `BATCH_ROOT` entra nessa lista. Testes:
  `T20BatchRootEnvRegressionTest` (vermelho em commit próprio antes da
  correção), em `tests/test_t20_batch_root_env_regression.py`, arquivo
  somado a *Files owned* seguindo o formato da T19. Suíte do runner com
  `BATCH_ROOT=/tmp/nowhere` definido: 83 testes OK. `./gradlew check`
  verde. O `.batch/out/T1-approvals.jsonl` que o teste deixou no
  repositório real foi apagado. Integrada na `main` antes de a T18
  voltar, porque a T18 precisa do gate verde dentro do batch.
