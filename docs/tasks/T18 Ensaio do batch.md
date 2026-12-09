---
id: T18
title: Ensaio do batch
status: in-progress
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
- [ ] behaviour — `feat(T18): implement clock text`
- [ ] quality — `chore(T18): pass check`
- [ ] docs — `docs(T18): record clock text log`

## Log

- 2026-12-09 — Criada a pedido do dono para o ensaio do batch (AC-9 da
  T16): modo split (`model=sonnet`, `impl=haiku`), sem prazo
  (`BATCH_STOP_AT` vazio), sem merge e sem push.
- 2026-12-09 — Spec: `docs/Home.md` entrou em *Files owned* porque o passo
  de docs atualiza o status da task nessa tabela (skill `implement-task`).
  Nenhum ADR novo.
