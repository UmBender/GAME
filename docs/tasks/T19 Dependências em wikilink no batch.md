---
id: T19
title: Dependências em wikilink no batch
status: done
wave: 0
branch: fix/wikilink-depends-on
depends_on: ["[[T16 Batch de tasks sem acompanhamento]]"]
adrs: []
feature:
tutorial:
tags: [task, bug, tooling]
---

# T19 Dependências em wikilink no batch

## Goal

Corrigir a leitura do `depends_on` no runner do batch (T16). No popis o
campo é `[T73, T74]`; no GAME é uma lista de wikilinks
(`["[[T01 Fundação do projeto Android]]", "[[T16 …]]"]`). O
`task_deps` do `batch.sh` junta os títulos e devolve cada palavra como
dependência.

## Reprodução

Na `main` (`8908775`), com `.batch/queue` = `T18 main …` e a T18
dependendo de T01 e T16, `batch.sh check` imprime
`WARN T18: depends on Fundação, which is not done and not in the queue`,
uma linha para cada palavra dos títulos (`do`, `projeto`, `Android`,
`Batch`, `de`, `tasks`, `sem`, `acompanhamento`).

- **Esperado:** as dependências são `T01 T16`; nenhum aviso, porque as
  duas estão `done`.
- **Obtido:** `T01 Fundação do projeto Android T16 Batch de tasks sem
  acompanhamento`.

Os ids certos estão na lista, então `skip_reason` ainda funciona; o dano
é o ruído no `check` e uma dependência falsa se um título tiver uma
palavra igual a um id da fila.

## Spec

- **AC-1** — `task_deps` devolve só os ids, na ordem, sem repetir, para
  `[T73, T74]` e para a lista de wikilinks do GAME.
  *Teste:* `tests/test_t19_wikilink_deps_regression.py`
  (`T19WikilinkDepsRegressionTest`).

## Files owned

- `.claude/skills/batch-tasks/batch.sh` (`task_deps`)
- `.claude/skills/batch-tasks/tests/test_t19_wikilink_deps_regression.py`
- esta nota, `docs/Home.md`

## Subtasks (one commit each)

- [x] regression test — `test(T19): add regression test for wikilink depends_on`
- [x] fix — `fix(T19): read task ids from wikilink depends_on`
- [x] docs — `docs(T19): record wikilink depends_on fix`

## Log

- 2026-12-09 — Achado no `batch.sh check` da fase de plano do ensaio
  (T18). O bug veio da T16 (porte do popis), que já está na `main`: por
  isso task própria e branch `fix/`, e não correção na branch da T18.
- 2026-12-09 — Causa: `task_deps` (porte do popis) tirava `[`/`]`, trocava
  vírgulas por espaços e passava pelo `xargs`, que tratava cada título
  entre aspas como uma palavra só; o último `xargs` quebrava o título de
  novo em palavras. Correção: só um `T<n>` no começo de um item da lista
  (depois de `[`, `[[`, `"` ou `,`), sem repetir. Teste:
  `T19WikilinkDepsRegressionTest` (vermelho em commit próprio antes da
  correção). Suíte do runner: 81 testes OK. Integrada na `main` antes do
  ensaio da T18, porque o runner roda de uma cópia da `main`.
