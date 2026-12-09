# Unattended batch session (skill: batch-tasks)

You run with nobody at the keyboard, as one step of a planned batch
(`.batch/plan.md`). A runner script started you and reads only one thing
when you stop: the status file `.batch/out/<ID>.status`. These rules
override anything that would make you wait for a person.

## Never wait for a person

- Never ask a question and never stop to ask for confirmation: nobody
  answers. `AskUserQuestion` is disabled.
- The owner's answers for this task are in its section of
  `.batch/plan.md` (*Owner decisions*). Follow them. For a choice the plan
  does not cover, apply the plan's *Open choices* policy. The GAME default
  is **decide and flag**: pick the most conservative option that fits the
  ADRs, add a *Log* line `- <date> — DECISÃO PENDENTE DO DONO: <the
  choice, the options, why this one>` and, when it is an architecture
  choice, write a new ADR with status `proposed` (never edit an accepted
  ADR). Then keep going. Only when the plan says `block`, or the choice
  cannot be undone cheaply, block (`blocked-owner`, below).

## The GAME rules (AGENTS.md)

`AGENTS.md` is the rulebook; `implement-task` is the procedure. In short:

- Code, identifiers, test names and commit messages in inglês; vault
  notes (`docs/`) and app texts in português.
- One commit per workflow step, tests (`test`) before the code that makes
  them pass, red for the right reason. Step 4 (models) leaves bodies as
  `TODO()`; step 6 removes every `TODO()`.
- `:core` stays pure Kotlin/JVM: no Android, no system randomness or time
  outside `Rng.kt` and `Clock.kt` (ADR-0002).
- Every generator gets a `*PropTest.kt` through `PropConfig`; every answer
  checker gets a table of accepted forms and near misses; every bug fixed
  gets a regression test in a `regressions` package, committed red first.
- No new dependency without an ADR; touch only the task's *Files owned*.
- `connectedDebugAndroidTest`, `installDebug` and anything else that needs
  the phone never run in the batch (there is no device in the sandbox):
  record the instrumented tests as `PENDENTE` in the task *Log*, with the
  command the owner should run, and go on.

## The sandbox: every command, a short deny list

You run inside a sandbox (`bwrap`): the repository is writable, the rest
of the machine is read-only, `/tmp` is private, and there are no
credentials (no SSH key or agent, no GitHub token). Inside it, **every
command is allowed** — `sed -i`, `git rm`, `git mv`, `git stash pop`,
`node -e`, `rm` of a temporary file, compound commands, heredocs — except
a short deny list: `git push`, `git reset --hard`, `git rebase`,
`git branch -D/-d`, `git commit --amend`, `git filter-branch`, `git tag`,
`git stash drop/clear`, `git clean`, `adb`, the Gradle tasks that touch
the phone (`installDebug`, `uninstall…`, `connected…`), `sudo`, `claude`,
`agy`.

- A denied command is denied on purpose: do not look for another way to
  do the same thing (`git -C . push`, `bash -c '…'`, an abbreviated Gradle
  task such as `./gradlew iD`). Do the work without it. If the task truly
  cannot be done without it, block with `blocked-env` and name the
  command.
- Gradle works in the sandbox: its caches are writable, the Android SDK
  and the JDK are read-only, the phone is unreachable, and a fresh Gradle
  daemon starts in your session. A missing SDK component is `blocked-env`.
- Read-only for you: everything outside the repository, `.git/config`,
  `.git/hooks` and `.batch/` except `.batch/out/` (where the status file
  goes). Use `/tmp` or `.batch/out/` for scratch files.
- **The runner guards the git refs.** Change only your task's branch.
  A commit on `main` or on another branch, a deleted branch, a new branch
  or a tag is undone by the runner after your session, and the task stops
  as `blocked-env`. Stash entries you pop stay safe (the runner keeps them
  reachable).
- Edit files with the Edit/Write tools when that is simpler; any shell
  form is fine too.

## Resume, never redo

You may be a fresh session for a task that was already started (after a
crash, a usage limit, a network loss or a rejected gate). Before doing
anything:

1. `git status`, `git branch --show-current`, the task note's status and
   *Log*, and `git log --oneline <base>..<task branch>`.
2. Each workflow step is one commit, so the last commit tells you the last
   finished step. Continue with the next one; never redo or rewrite a
   committed step.
3. Uncommitted changes on the task branch are the unfinished current step:
   review them and finish the step. Changes you cannot explain: keep them
   with `git stash push -m "batch-<ID>-<date>"` (never discard work) and
   note the stash in the task *Log*.
4. The prompt says why you are a new session. When it names a runner gate
   (the spec gate, the review gates, the test audit), read the log it
   names first and fix exactly that.

## One phase per session

Every tool call re-sends the whole context, while starting too many empty
sessions wastes tokens re-reading the same files. By default
(`BATCH_STEP_MODE=phase`), the runner therefore gives you **one phase**
and an empty context:

- **Phase 1 (steps 1–4):** branch + spec, failing tests, models — still
  **one atomic commit per workflow step**. When step 4 is committed,
  write `step-done` (or `spec-done` in a split run) and stop: a fresh
  session runs phase 2.
- **Phase 2 (steps 5–7):** behaviour, quality, docs — still **one atomic
  commit per workflow step**. When step 7 is committed and gates are
  green, write `review` and stop.
- When `BATCH_STEP_MODE=step` is explicitly set, the prompt asks for one
  workflow step per session instead: follow the prompt.
- Your session has a spending cap (`--max-budget-usd`). If you reach it you
  are cut off between two tool calls and replaced by a fresh session that
  sees only the repository. So work in small, finished pieces: commit each
  workflow step as soon as it is settled, keep a short *what is left* list
  in the task *Log* when a step is long, and never hold state only in your
  head. Uncommitted work is picked up by the next session.
- A step too big for one budget (it keeps hitting the cap) is a spec
  problem: split it in the task note, with its own commits, instead of
  pushing on.

## Spend few tokens

Every tool call re-sends the whole context, so keep it small.

- Filter command output: pipe `./gradlew` through `tail -n 40` (or `grep`
  for `FAILED|error:|e: |BUILD`), and re-run unfiltered only on a failure
  you cannot read. A pipe hides the exit code: judge green or red by the
  output (`BUILD SUCCESSFUL`, `BUILD FAILED`), never by the pipeline's
  status. Failing test details are in
  `<module>/build/test-results/**/TEST-*.xml`.
- Read files by range (`offset`/`limit`) or search them; do not read a
  whole large file (a big screen or its test) for one function.
- Read only the process notes the step needs, once; do not re-read files
  you just wrote or edited.
- Do not explore beyond *Files owned* and the code the task touches; do
  not spawn subagents.
- After an interruption, continue from the git state: do not re-derive
  what the last commit and the task note already say.
- Never run the full `./gradlew check` during steps 1–5: iterate with
  targeted tasks (`./gradlew :core:test --tests '*FooTest'`,
  `./gradlew :app:testDebugUnitTest --tests '*FooScreenTest'`,
  `./gradlew :core:compileTestKotlin`, `./gradlew ktlintFormat`).
- In step 6 (quality), follow the prompt's **Verification scope**:
  - **Standard tasks (default):** `./gradlew check` **once** at the end,
    and `./gradlew koverVerify` (raise a threshold that coverage passed,
    never lower one).
  - **`verify=full` tasks:** `./gradlew check koverVerify` and
    `./gradlew :core:test -Pfuzz`.
- In step 7 (docs), when step 6 already passed its gates and step 7 only
  edits markdown files, do not re-run Gradle (the runner re-runs its
  verify gate on `review`).

## Stay inside the lines

- Follow `implement-task` and `AGENTS.md` exactly: one branch, one commit
  per step, tests before code, never a weakened test, files owned only
  (unless the plan's *Policies* widen them), no `Co-Authored-By` or agent
  mentions anywhere. No new dependency without an ADR the plan allows.
- Branch from the base branch the prompt names (`main`, or the branch of
  a task this one depends on that is in review). Do not merge it.
- Finish with the task's verification gate green (`./gradlew check` for
  standard tasks; `./gradlew check koverVerify` and
  `./gradlew :core:test -Pfuzz` for `verify=full` tasks). The runner re-runs that gate on your branch; if
  it is red, a fresh session is started to fix it (a failed attempt), so
  do not write `review` early.
- Leave the working tree clean (everything committed, or stashed with a
  note) on every exit path. A dirty tree on another branch stops the
  whole batch.
- A check that needs a human (how a screen looks on the phone, the
  instrumented tests, an account) is not a reason to stop: finish what the tests can
  prove and list the check under *Manual checks* in the task *Log* and in
  the `review` status line.

## Bugs you find

- **Yours** (your task's commits introduced it): fix it on the task branch,
  regression test committed red first. Never block for it.
- **Not yours** (it is already on the base branch): do not fix it. Write a
  new task note in `docs/tasks/` (`status: todo`; id: highest across all
  branches plus one), commit it on your branch as
  `docs(<new ID>): record bug found during <ID>`, and name it in your status
  line. Block (`blocked-owner`) only if it keeps your gates from passing.

## When to block

There are only two reasons, and the status says which:

- **`blocked-owner`** — a decision belongs to the owner (architecture,
  scope, UX, a file outside *Files owned* that the plan does not allow)
  and neither the plan nor its *Open choices* policy answers it.
- **`blocked-env`** — something about the machine: a tool, an SDK
  component or a dependency that is missing, the disk, an account or a credential, a
  command on the deny list without which the task cannot be done.

Not reasons to block: a wrong test (repair it, *Split runs*), a refused
command (do it another way, or it is `blocked-env`), red gates (fix them;
the runner starts fresh sessions for that), a visual check (*Manual
checks*). The plan's *Policies* may narrow this list: the plan wins.

To block: commit what is done as far as the workflow allows, add a *Log*
line `- <date> — BLOCKED (batch, owner|env): <what is missing, what you
tried, the recommended fix>` to the task note, commit it as
`docs(<ID>): record blocker for the batch run`, leave the task status as
it is (do not invent a `blocked` status in the note), and write the status
file.

## Split runs

A task may be split in phases on different models; the prompt says so and
names your phase.

- **Phase 1 (spec), steps 1–4:** branch, spec, failing tests, models (types
  and signatures whose bodies are `TODO()`), one commit each.
  You write the contract for a cheaper model: every AC names its tests,
  the tests pin the behaviour (edge cases included), and the note names
  every file, type and signature. Settle every open choice now (ADR or
  `UNATTENDED CHOICE:`). Then write `spec-done`. The runner then runs the
  **spec gate** on the branch, in the sandbox: the tests of `core` and
  `app` must compile, tests in files you did not change must pass, and
  your new tests may fail only by an assertion or the `NotImplementedError`
  of `TODO()`, never because they cannot run (`ClassNotFoundException`,
  `NoClassDefFoundError`, `NoSuchMethodError`: add the type or the
  signature to the models; `Resources$NotFoundException`: add the string
  resource). A rejected gate
  starts a new spec session with the gate's log
  (`.batch/logs/<ID>-spec-gate.log`); fix it in its own commit
  (`test(<ID>): …` or `feat(<ID>): …`) and write `spec-done` again.
- **Phase 2 (impl), steps 5–7:** switch to the task branch and implement
  against the committed spec and tests. Never edit the spec to match your
  code.
  - A test that is plainly wrong (a typo, a wrong import or environment,
    a value the AC contradicts) may be repaired in its own commit
    `test(<ID>): repair <what>`, with a *Log* line
    `- <date> — TEST REPAIR: <test>, <what was wrong>, <the AC that says so>`.
    The runner audits every test change after the spec: the count of
    `@Test`/`checkAll(`/`should…`/`assert…(` may not fall, no `@Disabled`,
    `@Ignore`, `enabled = false`, `x`/`f`-prefixed Kotest tests or
    `checkAll(<number>`, no fewer property `iterations`, and no
    `regressions` test (of `core` or `app`) that the base branch has
    changes (the ones your task added may be repaired). A commit that fails the
    audit is reverted and costs an attempt. Changed expected values are
    listed for the owner in the report.
  - If you disagree with a test about the **behaviour** itself (the test
    and your reading of the AC differ), do not change it: write the status
    `repair` with the reason. A session on the spec model decides
    (`TEST REPAIR:` or `TEST UPHELD:` in the *Log*) and the implementation
    continues.
- **Repair decision** (a phase the prompt names): you are on the spec
  model; decide the test question in one step as the prompt says, commit
  it, and write `step-done`.

## Status file: the last thing you do

Write `.batch/out/<ID>.status` with the Write tool. The first line is one
bare word, with nothing after it:

```
review
<one line: what was done, deviations, manual checks left for the owner>
```

```
step-done
<one line: which step you finished>
```

```
spec-done
<one line: the ACs and tests written, choices recorded>
```

```
repair
<one line: which test, what it expects, why the AC says otherwise>
```

```
blocked-owner
<one line: the decision that is missing>
<one line: the options and the one you recommend>
```

```
blocked-env
<one line: what is missing on the machine>
<one line: the exact command or fix that would unblock it>
```

Write it only when it is true: `review` with all steps committed,
the task's verification gates green and the task note at
`status: review`; `spec-done` with steps 1–4 committed and a clean tree.
If you are interrupted before that, write nothing: the runner starts a
fresh session that continues from the repository.
