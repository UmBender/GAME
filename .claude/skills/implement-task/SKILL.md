---
name: implement-task
description: Implement one task from docs/tasks (e.g. "T02") in the GAME Android repo following the SDD+TDD workflow of AGENTS.md — task branch, spec → failing tests → models → behaviour → quality → docs, one atomic commit per step, all quality gates green. Use whenever asked to implement, continue or finish a task by id.
argument-hint: <task-id, e.g. T02>
---

# implement-task

Implements task `$ARGUMENTS` end to end. The source of truth for the process
is `AGENTS.md` and the Obsidian vault in `docs/`. Read before starting:

- `AGENTS.md` — workflow, tests, regression tests, gates, commits, decisions
- `docs/tasks/$ARGUMENTS *.md` — the task note (spec, files owned, subtasks)
- `docs/decisions/` — ADRs the task builds on (listed in its `adrs`)

## Hard rules

1. **Authorship**: commits are by the configured git user only. Never add
   `Co-Authored-By`, "Generated with", or any mention of an AI/agent to a
   commit message, branch name, PR or doc. Never pass `--author` or trailers.
2. **Tests before code**: the `test` commit comes before any commit that adds
   the code under test, and the new tests fail for the right reason.
3. **Never weaken a test** (AGENTS.md): no changed expectations, loosened
   assertions, deleted cases, `@Disabled`/`@Ignore`, fewer property
   iterations. A test that is wrong is fixed in its own `test(...)` commit
   with the reason.
4. **Files owned**: touch only files listed in the task note plus its own
   docs (task note, new ADRs). Needing another file means the plan is wrong:
   add it to *Files owned* with the reason in the *Log*, or stop and report.
5. **Never rewrite an accepted ADR.** New decisions → new
   `docs/decisions/ADR-$ARGUMENTS-<n> <Title>.md` from `docs/templates/ADR.md`.
6. **`:core` stays pure** (ADR-0002): no Android, no system randomness or
   time outside `Rng.kt` and `Clock.kt`.
7. **No new dependency** without an ADR.
8. **Bugs found on the way** (AGENTS.md → *Testes de regressão*): a bug this
   task introduced is fixed on its branch, regression test first. A bug that
   already exists on the base branch gets its own task note (`status: todo`)
   and is not fixed here; the new note is allowed outside *Files owned*.
9. A pipe hides a gate's exit code: never trust the status of
   `./gradlew check | tail`. Run the gate without a pipe when you need its
   status. Use one simple command per call (no `;`, `&&`).

## Procedure

0. **Preflight** — every `depends_on` task has `status: done`; the working
   tree is clean; `./gradlew check` is green on `main` (skip for T01).
1. **Branch** — `git switch -c task/$ARGUMENTS-<slug> main`.
2. **Spec** (`docs`) — each `AC-n` names its test(s); new ADRs; set
   `status: in-progress`; fill *Files owned* and *Subtasks*.
   Commit `docs($ARGUMENTS): specify <topic> acceptance criteria`.
3. **Tests** (`test`) — unit tests in `core/src/test`, `*PropTest.kt` with
   Kotest property for every generator (canonical answer accepted, limits of
   the level respected, same seed → same problem), screen tests with
   Robolectric in `app/src/test`, instrumented tests in `app/src/androidTest`
   only for flows the real device shows. Run `./gradlew test` and confirm
   they fail for the right reason.
   Commit `test($ARGUMENTS): add failing tests for <topic>`.
4. **Models** (`feat`) — types, signatures, registry entries; bodies are
   `TODO()`. `./gradlew compileDebugKotlin :core:compileKotlin` passes.
   Commit `feat($ARGUMENTS): add <types>`.
5. **Behaviour** (`feat`) — implement until `./gradlew test` is green (and
   `connectedDebugAndroidTest` when the task has instrumented tests).
   Commit `feat($ARGUMENTS): implement <behaviour>`.
6. **Quality** (`chore`/`refactor`) — `./gradlew check`, `./gradlew
   koverVerify` (raise a threshold when coverage rose, never lower one),
   `./gradlew :core:test -Pfuzz`. Remove every `TODO()`.
   Commit `chore($ARGUMENTS): pass lint, format and coverage ratchet`.
7. **Docs** (`docs`) — tick the subtasks, fill the *Log* (deviations, why,
   gate results), set `status: review`, update `docs/Home.md`.
   Commit `docs($ARGUMENTS): record <topic> log`.
8. **Report** — branch, `git log --oneline main..`, gate results, deviations
   from the spec or *Files owned*, new ADRs.

## Commit message template

```
<type>(<ID>): <imperative summary ≤ 72 chars>

<what and why, wrapped at 72>

Refs: docs/tasks/<ID> <Title>.md
```

Use `git commit -F -` with a heredoc.
