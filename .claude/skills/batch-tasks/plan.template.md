# Batch plan — <date>

Written in the plan phase with the owner; read by every unattended
session (`unattended.md`). The order and bases are in `.batch/queue`.

## Policies

- **Merge:** no — tasks stop at `status: review`; the owner merges
  `--no-ff` in queue order.
- **Stacked branches:** a task that depends on another task of this batch,
  or that must sit on top of a branch still in review (a game task on the
  previous game's branch, since every game touches the `GameRegistry`),
  branches from that task's branch: `after:<ID>` in `.batch/queue`
  (e.g. `T13 after:T12`). Otherwise its base is `main`.
- **Push:** no (impossible from the sandbox: no credentials).
- **Open choices** (decisions the plan does not cover):
  `decide-and-record` (GAME default) — pick the most conservative option
  that fits the ADRs, add a `DECISÃO PENDENTE DO DONO:` *Log* line and,
  for an architecture choice, an ADR with `status: proposed` — or
  `block` (`blocked-owner`).
- **Device:** `connectedDebugAndroidTest` and `installDebug` never run in
  the batch; instrumented tests are recorded as `PENDENTE` in the *Log*
  for the owner to run with the phone plugged in.
- **Commands:** every command runs in the sandbox except the deny list of
  `.batch/settings.json`; changes to that list: <none, or which and why>.
- **Test repairs:** wrong tests are repaired in audited
  `test(<ID>): repair` commits (`TEST REPAIR:` in the *Log*); a behaviour
  disagreement goes to `repair`. <Narrower rules for this batch, if any.>
- **Time:** stop starting new attempts after <time or "none">
  (`BATCH_STOP_AT`).

## Prerequisites (done by the owner before `run`)

- [ ] `./gradlew check` green on `main` once outside the batch (fills the
      Gradle caches; the SDK and JDK are read-only in the sandbox, so any
      SDK component a task needs is installed now).
- [ ] The phone unplugged, or at least nothing on it the batch could
      break (the sandbox cannot reach `adb`, but unplugging is cheaper
      than trusting that).
- [ ] Logged in to Claude Code (`claude` works), network up, `bwrap`
      installed.
- [ ] Working tree clean on `main`.
- [ ] `batch.sh check` green (includes the sandbox self-test).

## Order

| # | Task | Base | Depends on | Expected | Risk of blocking |
|---|------|------|------------|----------|------------------|
| 1 | T… | main | — | <size> | <low/medium/high: owner decision or machine, why> |

## T… <title>

- **Owner decisions:** <answers to the questions asked in the plan phase>
- **Recommended defaults** for choices likely to come up: <…>
- **Tools** the task needs (installed, in `.batch/requires`): <tool → why>
- **Block if** (`blocked-owner` or `blocked-env` only): <a decision the
  plan leaves open, or a machine condition>
- **Manual checks left for the owner** (never a reason to block): <…>
