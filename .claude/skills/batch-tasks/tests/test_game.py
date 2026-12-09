"""Tests of what GAME (T16) changes in the batch-tasks runner ported from popis.

Gradle gates and JUnit reports (AC-2), the audit of Kotlin tests (AC-3),
Gradle and Android inside the sandbox (AC-4), the deny list (AC-5), the
session rules (AC-6) and the machine's resources (AC-7). They reuse the
throwaway repository of test_batch.py, whose ./gradlew is fake_gradlew.py.

Run: python3 -m unittest discover -s .claude/skills/batch-tasks/tests
"""

import json
import os
import re
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

from test_batch import M_TEST, ON_BRANCH, REGRESSION, SKILL, SPEC_START, SPLIT, TEST_FILE, Repo, status

BATCH_SH = SKILL / "batch.sh"
JUNIT_CHECK = SKILL / "junit-check.py"


def default(var):
    """The value batch.sh gives VAR when no BATCH_* variable is set."""
    lines = [line for line in BATCH_SH.read_text().splitlines() if line.startswith(f"{var}=")]
    assert lines, f"batch.sh has no {var}= line"
    env = {k: v for k, v in os.environ.items() if not k.startswith("BATCH_")}
    r = subprocess.run(["bash", "-c", f'{lines[0]}\nprintf %s "${var}"'], env=env, capture_output=True, text=True, check=True)
    return r.stdout


def deny_module():
    sys.path.insert(0, str(SKILL))
    try:
        import deny_rules
    finally:
        sys.path.pop(0)
    return deny_rules


def template():
    return json.loads((SKILL / "settings.template.json").read_text())


# --- AC-2: gates in Gradle ---------------------------------------------------


class TestGradleGates(unittest.TestCase):
    def review_session(self, repo, task="T1"):
        repo.session(
            1,
            f"git switch -q -c task/{task}-demo\ngit commit -q --allow-empty -m 'feat({task}): x'\n" + status("review", "done"),
        )

    def test_verify_defaults_to_gradle_check(self):
        repo = Repo(self)
        self.review_session(repo)

        r = repo.run(BATCH_VERIFY=None)

        self.assertEqual(repo.state().get("status"), "review", repo.explain(r))
        calls = [c for c in repo.gradlew_calls() if c["args"] == ["check"]]
        self.assertEqual(len(calls), 1, repo.gradlew_calls())
        self.assertEqual(calls[0]["sandbox"], "1")
        self.assertEqual(default("VERIFY"), "./gradlew check")

    def test_verify_full_adds_kover_and_fuzz(self):
        repo = Repo(self, queue="T1 main verify=full")
        self.review_session(repo)

        r = repo.run(BATCH_VERIFY_FULL=None)

        self.assertEqual(repo.state().get("status"), "review", repo.explain(r))
        args = [c["args"] for c in repo.gradlew_calls()]
        self.assertIn(["check", "koverVerify"], args)
        self.assertIn([":core:test", "-Pfuzz"], args)

    def test_spec_gate_reads_gradle_junit_reports(self):
        test = "core/src/test/kotlin/dev/game/core/SumTest.kt"
        repo = Repo(self, queue=SPLIT)
        # A report left by an older build: the gate must not read it.
        stale = repo.root / "app/build/test-results/testDebugUnitTest/TEST-dev.game.app.OldScreenTest.xml"
        stale.parent.mkdir(parents=True)
        stale.write_text(
            '<testsuite name="dev.game.app.OldScreenTest"><testcase name="x()" classname="dev.game.app.OldScreenTest">'
            '<failure message="boom" type="java.lang.AssertionError">boom</failure></testcase></testsuite>\n'
        )
        repo.session(
            1,
            SPEC_START
            + f"mkdir -p {Path(test).parent}\n"
            + f"printf 'package dev.game.core\\n\\n// fake: sums fail java.lang.NoSuchMethodError: dev.game.core.SumKt.sum(II)I\\nclass SumTest\\n' > {test}\n"
            + "git add core; git commit -qm 'test(T1): failing tests'\n"
            + "mkdir -p core/src/main/kotlin/dev/game/core\n"
            + "echo 'fun sum(a: Int): Int = TODO()' > core/src/main/kotlin/dev/game/core/Sum.kt\n"
            + "git add core; git commit -qm 'feat(T1): models'\n"
            + status("spec-done", "ok"),
        )
        repo.session(
            2,
            ON_BRANCH
            + f"sed -i 's/fail java.lang.NoSuchMethodError: .*/fail kotlin.NotImplementedError: An operation is not implemented./' {test}\n"
            + "git commit -qam 'feat(T1): give sum its two parameters'\n"
            + status("spec-done", "fixed"),
        )
        repo.session(3, status("review", "done"))

        r = repo.run(BATCH_SPEC_TESTS=None, BATCH_SPEC_TYPECHECK=None)

        self.assertEqual(repo.state().get("status"), "review", repo.explain(r))
        self.assertEqual([x["model"] for x in repo.sessions()], ["opus", "opus", "sonnet"])
        gate_log = (repo.root / ".batch/logs/T1-spec-gate.log").read_text()
        self.assertIn("NoSuchMethodError", gate_log)
        self.assertNotIn("OldScreenTest", gate_log)
        args = [c["args"] for c in repo.gradlew_calls()]
        self.assertIn([":core:compileTestKotlin", ":app:compileDebugUnitTestKotlin"], args)
        self.assertIn(["test", "--continue"], args)

    def test_spec_gate_rejects_a_compile_error(self):
        test = "core/src/test/kotlin/dev/game/core/GridTest.kt"
        repo = Repo(self, queue=SPLIT)
        repo.session(
            1,
            SPEC_START
            + f"mkdir -p {Path(test).parent}\n"
            + f"printf 'package dev.game.core\\n\\n// fake: compile error\\n// fake: grid fail kotlin.NotImplementedError: x\\nclass GridTest\\n' > {test}\n"
            + "git add core; git commit -qm 'test(T1): failing tests'\n"
            + "git commit -q --allow-empty -m 'feat(T1): models'\n"
            + status("spec-done", "ok"),
        )
        repo.session(
            2,
            ON_BRANCH + f"sed -i '/compile error/d' {test}\ngit commit -qam 'feat(T1): add the missing type'\n" + status("spec-done", "fixed"),
        )
        repo.session(3, status("review", "done"))

        r = repo.run(BATCH_SPEC_TESTS=None, BATCH_SPEC_TYPECHECK=None)

        self.assertEqual(repo.state().get("status"), "review", repo.explain(r))
        self.assertEqual(len(repo.sessions()), 3)
        gate_log = (repo.root / ".batch/logs/T1-spec-gate.log").read_text()
        self.assertIn("Unresolved reference", gate_log)
        self.assertIn("T1-spec-gate.log", repo.sessions()[1]["prompt"])


# --- AC-2: junit-check.py on Gradle reports -----------------------------------


def suite(cls, *cases):
    """A Gradle JUnit report: cases are (name, None) or (name, "Type: message")."""
    body = []
    for name, failure in cases:
        if failure is None:
            body.append(f'<testcase name="{name}()" classname="{cls}"/>')
        else:
            ftype = failure.split(": ", 1)[0]
            body.append(
                f'<testcase name="{name}()" classname="{cls}">'
                f'<failure message="{failure}" type="{ftype}">{failure}\n\tat {cls}.{name}</failure></testcase>'
            )
    return f'<?xml version="1.0" encoding="UTF-8"?>\n<testsuite name="{cls}">\n' + "\n".join(body) + "\n</testsuite>\n"


class TestJunitCheck(unittest.TestCase):
    def setUp(self):
        self.dir = Path(tempfile.mkdtemp(prefix="junit-check-"))
        self.addCleanup(lambda: subprocess.run(["rm", "-rf", str(self.dir)]))

    def write(self, rel, text):
        p = self.dir / rel
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text(text)
        return p

    def check(self, reports, *changed):
        r = subprocess.run(
            ["python3", str(JUNIT_CHECK), reports, default("SPEC_BAD"), *changed],
            capture_output=True,
            text=True,
            timeout=30,
        )
        return r.returncode, r.stdout + r.stderr

    def test_todo_and_assertion_failures_pass_the_spec_gate(self):
        report = self.write(
            "TEST-dev.game.core.AddTest.xml",
            suite(
                "dev.game.core.AddTest",
                ("adds", "kotlin.NotImplementedError: An operation is not implemented."),
                ("knows zero", "org.opentest4j.AssertionFailedError: expected: &lt;1&gt; but was: &lt;0&gt;"),
                ("compares", "java.lang.AssertionError: expected:&lt;3&gt; but was:&lt;0&gt;"),
                ("keeps", None),
            ),
        )

        rc, out = self.check(str(report), "core/src/test/kotlin/dev/game/core/AddTest.kt")

        self.assertEqual(rc, 0, out)

    def test_compile_and_missing_class_failures_reject_the_spec(self):
        for failure in (
            "java.lang.ClassNotFoundException: dev.game.core.Add",
            "java.lang.NoClassDefFoundError: dev/game/core/AddKt",
            "java.lang.NoSuchMethodError: 'int dev.game.core.AddKt.add(int, int)'",
            "java.lang.NoSuchFieldError: LEVELS",
            "java.lang.AbstractMethodError: Receiver class dev.game.core.Fake does not define play",
            "android.content.res.Resources$NotFoundException: String resource ID #0x7f0f0001",
            "java.lang.ExceptionInInitializerError: null",
        ):
            with self.subTest(failure=failure):
                report = self.write("TEST-dev.game.core.AddTest.xml", suite("dev.game.core.AddTest", ("adds", failure)))

                rc, out = self.check(str(report), "core/src/test/kotlin/dev/game/core/AddTest.kt")

                self.assertEqual(rc, 1, out)
                self.assertIn("can never pass", out)

    def test_kotlin_test_file_maps_to_its_gradle_class(self):
        report = self.write(
            "TEST-x.xml",
            "<testsuites>"
            + suite("dev.game.core.grid.GridTest$Neighbours", ("counts", "kotlin.NotImplementedError: x")).split("\n", 1)[1]
            + suite("dev.game.app.GridScreenTest", ("taps", "java.lang.AssertionError: no node")).split("\n", 1)[1]
            + "</testsuites>",
        )

        rc, out = self.check(
            str(report),
            "core/src/test/kotlin/dev/game/core/grid/GridTest.kt",
            "app/src/test/kotlin/dev/game/app/GridScreenTest.kt",
        )
        self.assertEqual(rc, 0, out)

        rc, out = self.check(str(report), "core/src/test/kotlin/dev/game/core/grid/GridTest.kt")
        self.assertEqual(rc, 1, out)
        self.assertIn("existing test fails", out)
        self.assertIn("dev.game.app.GridScreenTest", out)
        self.assertNotIn("GridTest$Neighbours", out)

    def test_reads_every_report_under_a_directory(self):
        self.write("core/build/test-results/test/TEST-dev.game.core.ATest.xml", suite("dev.game.core.ATest", ("a", None)))
        self.write(
            "app/build/test-results/testDebugUnitTest/TEST-dev.game.app.BTest.xml",
            suite("dev.game.app.BTest", ("b", "java.lang.AssertionError: boom")),
        )
        dirs = f"{self.dir}/core/build/test-results:{self.dir}/app/build/test-results:{self.dir}/missing"

        rc, out = self.check(dirs)
        self.assertEqual(rc, 1, out)
        self.assertIn("dev.game.app.BTest", out)

        rc, out = self.check(dirs, "app/src/test/kotlin/dev/game/app/BTest.kt")
        self.assertEqual(rc, 0, out)

        rc, out = self.check(f"{self.dir}/missing")
        self.assertEqual(rc, 1, out)
        self.assertIn("no test cases", out)


# --- AC-3: the audit of Kotlin tests ------------------------------------------

PROP_CONFIG = "core/src/test/kotlin/dev/game/core/PropConfig.kt"
PROP_CONFIG_TEXT = """package dev.game.core

object PropConfig {
    const val CHECK_ITERATIONS = 1_000
    const val FUZZ_ITERATIONS = 100_000
}
"""
APP_REGRESSION = "app/src/test/kotlin/dev/game/app/regressions/R2RegressionTest.kt"


class TestKotlinAudit(unittest.TestCase):
    def repo(self, repair):
        repo = Repo(
            self,
            queue=SPLIT,
            files={M_TEST: TEST_FILE, REGRESSION: TEST_FILE, APP_REGRESSION: TEST_FILE, PROP_CONFIG: PROP_CONFIG_TEXT},
        )
        repo.session(1, SPEC_START + "git commit -q --allow-empty -m 'test(T1): tests'\n" + status("spec-done", "ok"))
        repo.session(2, ON_BRANCH + repair + status("step-done", "test repair"))
        repo.session(3, ON_BRANCH + "git commit -q --allow-empty -m 'feat(T1): behaviour'\n" + status("review", "done"))
        return repo

    def assert_reverted(self, repo, r, path, text=TEST_FILE, why=None):
        self.assertEqual(repo.state().get("status"), "review", repo.explain(r))
        self.assertIn("revert(T1)", repo.git("log", "--format=%s", "main..task/T1-demo"))
        self.assertEqual(repo.show("task/T1-demo", path), text.rstrip("\n"))
        if why:
            self.assertIn(why, (repo.root / ".batch/logs/T1-audit.log").read_text())

    def test_counts_kotlin_tests_and_assertions(self):
        # Removing a @Test annotation keeps every assertion but drops a test.
        repo = self.repo(f"sed -i '0,/@Test/{{/@Test/d}}' {M_TEST}\ngit commit -qam 'test(T1): repair one'\n")

        r = repo.run()

        self.assert_reverted(repo, r, M_TEST, why="count of tests and assertions falls")

    def test_rejects_disabled_ignored_and_focused_tests(self):
        repo = self.repo(f"sed -i 's/^    fun .two/    @Ignore(\"later\")\\n&/' {M_TEST}\ngit commit -qam 'test(T1): repair two'\n")

        r = repo.run()

        self.assert_reverted(repo, r, M_TEST, why="adds a skip")

    def test_skip_patterns_table(self):
        skip = re.compile(default("TEST_SKIP"))
        for line in (
            "    @Disabled",
            '    @Disabled("flaky")',
            "    @Ignore",
            "    @org.junit.jupiter.api.Disabled",
            '    test("x").config(enabled = false) {',
            '    xtest("x") {',
            '    xcontext("x") {',
            '    xdescribe("x") {',
            '    fcontext("x") {',
            '    ftest("x") {',
            '    fdescribe("x") {',
            '    fit("x") {',
            "    checkAll(10, Arb.int()) { a ->",
            "    checkAll(iterations = 10, Arb.int()) { a ->",
        ):
            self.assertTrue(skip.search(line), f"{line!r} should be rejected")
        for line in (
            "    @Test",
            "    checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->",
            "    val enabled = true",
            "    fun fitsInGrid() {",
            "        result shouldBe 3",
            '    context("x") {',
            '    test("x") {',
        ):
            self.assertFalse(skip.search(line), f"{line!r} should be allowed")

    def test_rejects_fewer_property_iterations(self):
        repo = self.repo(f"sed -i 's/CHECK_ITERATIONS = 1_000/CHECK_ITERATIONS = 10/' {PROP_CONFIG}\ngit commit -qam 'test(T1): repair speed'\n")

        r = repo.run()

        self.assert_reverted(repo, r, PROP_CONFIG, PROP_CONFIG_TEXT, why="iterations")

    def test_freezes_regression_tests_of_core_and_app(self):
        repo = self.repo(f"sed -i 's|1 shouldBe 1|1 shouldBe 1 // same|' {APP_REGRESSION}\ngit commit -qam 'test(T1): repair r2'\n")

        r = repo.run()

        self.assert_reverted(repo, r, APP_REGRESSION, why="never changed")
        self.assertRegex(default("TEST_FROZEN"), r"regressions")


# --- AC-4: Gradle and Android in the sandbox ----------------------------------


class TestSandbox(unittest.TestCase):
    def test_gradle_home_writable_but_init_scripts_read_only(self):
        repo = Repo(self)
        gh = repo.home / ".gradle"
        (gh / "caches").mkdir(parents=True)
        (gh / "init.d").mkdir()
        (gh / "init.d/owner.gradle").write_text("// owner's\n")

        r = repo.sandbox(
            "for f in caches/x wrapper/x native/x .tmp/x jdks/x; do touch ~/.gradle/$f 2>/dev/null; echo \"$f=$?\"; done; "
            "for f in init.gradle init.gradle.kts gradle.properties init.d/evil.gradle; do "
            '  touch ~/.gradle/$f 2>/dev/null; echo "$f=$?"; done; '
            "(echo x >> ~/.gradle/init.d/owner.gradle) 2>/dev/null; echo owner=$?"
        )

        for name in ("caches/x", "wrapper/x", "native/x", ".tmp/x", "jdks/x"):
            self.assertIn(f"{name}=0", r.stdout, r.stdout + r.stderr)
        for name in ("init.gradle", "init.gradle.kts", "gradle.properties", "init.d/evil.gradle", "owner"):
            self.assertRegex(r.stdout, rf"{re.escape(name)}=[1-9]", r.stdout + r.stderr)
        self.assertTrue((gh / "caches/x").exists())
        for name in ("init.gradle", "init.gradle.kts", "gradle.properties", "init.d/evil.gradle"):
            self.assertFalse((gh / name).exists(), name)
        self.assertEqual((gh / "init.d/owner.gradle").read_text(), "// owner's\n")

    def test_host_gradle_and_kotlin_daemons_are_hidden(self):
        repo = Repo(self)
        registry = repo.home / ".gradle/daemon/9.9.3/registry.bin"
        registry.parent.mkdir(parents=True)
        registry.write_text("host daemon\n")
        run = repo.home / ".local/share/kotlin/daemon/kotlin-daemon.x.run"
        run.parent.mkdir(parents=True)
        run.write_text("host daemon\n")

        r = repo.sandbox(
            "ls -A ~/.gradle/daemon | wc -l; ls -A ~/.local/share/kotlin | wc -l; "
            "mkdir -p ~/.gradle/daemon/9.9.3 && touch ~/.gradle/daemon/9.9.3/registry.bin; echo gradle=$?; "
            "mkdir -p ~/.local/share/kotlin/daemon && touch ~/.local/share/kotlin/daemon/k.run; echo kotlin=$?"
        )

        self.assertEqual(r.stdout.split()[:2], ["0", "0"], r.stdout + r.stderr)
        self.assertIn("gradle=0", r.stdout)
        self.assertIn("kotlin=0", r.stdout)
        self.assertEqual(registry.read_text(), "host daemon\n")
        self.assertEqual(sorted(p.name for p in run.parent.iterdir()), [run.name])

    def test_android_user_home_is_private_and_adb_keys_hidden(self):
        repo = Repo(self)
        android = repo.home / ".android"
        android.mkdir()
        (android / "adbkey").write_text("PRIVATE ADB KEY\n")
        (android / "debug.keystore").write_text("KEYSTORE\n")
        sdk = repo.home / "Android/Sdk"
        sdk.mkdir(parents=True)
        java = repo.home / ".sdkman/candidates/java/current"
        java.mkdir(parents=True)

        r = repo.sandbox(
            "cat ~/.android/adbkey 2>/dev/null | wc -c; cat ~/.android/debug.keystore 2>/dev/null | wc -c; "
            'echo "user=$ANDROID_USER_HOME"; mkdir -p "$ANDROID_USER_HOME" && touch "$ANDROID_USER_HOME/debug.keystore"; echo userw=$?; '
            'touch "$ANDROID_HOME/x" 2>/dev/null; echo sdk=$?; touch "$JAVA_HOME/x" 2>/dev/null; echo java=$?',
            ANDROID_HOME=str(sdk),
            JAVA_HOME=str(java),
            ANDROID_USER_HOME=str(android),
        )

        self.assertEqual(r.stdout.split()[:2], ["0", "0"], r.stdout + r.stderr)
        self.assertRegex(r.stdout, r"user=/tmp/")
        self.assertIn("userw=0", r.stdout)
        self.assertRegex(r.stdout, r"sdk=[1-9]")
        self.assertRegex(r.stdout, r"java=[1-9]")
        self.assertEqual((android / "debug.keystore").read_text(), "KEYSTORE\n")
        self.assertFalse((sdk / "x").exists())

    def test_host_adb_server_is_out_of_reach(self):
        repo = Repo(self)

        r = repo.sandbox(
            'echo "port=${ANDROID_ADB_SERVER_PORT:-unset} socket=${ADB_SERVER_SOCKET:-unset}"; '
            "test -e /dev/bus/usb; echo usb=$?",
            ANDROID_ADB_SERVER_PORT="5037",
            ADB_SERVER_SOCKET="tcp:localhost:5037",
        )

        m = re.search(r"port=(\d+) socket=tcp:localhost:(\d+)", r.stdout)
        self.assertIsNotNone(m, r.stdout + r.stderr)
        self.assertEqual(m.group(1), m.group(2))
        self.assertNotEqual(m.group(1), "5037")
        self.assertRegex(r.stdout, r"usb=[1-9]")

    def test_check_runs_gradle_help_in_the_sandbox(self):
        repo = Repo(self)

        r = repo.batch("check")

        self.assertEqual(r.returncode, 0, r.stdout + r.stderr)
        self.assertRegex(r.stdout, r"ok +gradle")
        help_calls = [c for c in repo.gradlew_calls() if "help" in c["args"]]
        self.assertEqual(len(help_calls), 1, repo.gradlew_calls())
        self.assertIn("--offline", help_calls[0]["args"])
        self.assertEqual(help_calls[0]["sandbox"], "1")

        r = repo.batch("check", FAKE_GRADLEW_FAIL="help")

        self.assertNotEqual(r.returncode, 0)
        self.assertRegex(r.stdout, r"FAIL +gradle")


# --- AC-5: the deny list -------------------------------------------------------


class TestDenyRules(unittest.TestCase):
    def test_device_commands_are_denied(self):
        deny = deny_module()
        for cmd in (
            "adb",
            "adb devices",
            "adb install app/build/outputs/apk/debug/app-debug.apk",
            "/home/x/Android/Sdk/platform-tools/adb shell pm list packages",
            "./gradlew installDebug",
            "./gradlew :app:installDebug",
            "./gradlew uninstallAll",
            "./gradlew uninstallDebug",
            "./gradlew connectedDebugAndroidTest",
            "./gradlew check connectedAndroidTest",
            "./gradlew connectedCheck",
            "gradle installDebug",
            "./gradlew check && ./gradlew installDebug",
            "bash -c './gradlew installDebug'",
        ):
            self.assertIsNotNone(deny.denied(cmd, template()), f"{cmd!r} should be denied")

    def test_gradle_check_and_tests_are_allowed(self):
        deny = deny_module()
        for cmd in (
            "./gradlew check",
            "./gradlew test",
            "./gradlew :core:test -Pfuzz",
            "./gradlew :core:test --tests '*GridPropTest' | tail -n 40",
            "./gradlew :app:testDebugUnitTest --tests '*ScreenTest'",
            "./gradlew koverVerify",
            "./gradlew assembleDebug",
            "./gradlew ktlintFormat detekt lintDebug",
            "./gradlew :core:compileTestKotlin :app:compileDebugUnitTestKotlin",
        ):
            self.assertIsNone(deny.denied(cmd, template()), f"{cmd!r} should be allowed")

    def test_npm_rules_are_gone(self):
        rules = template()["permissions"]["deny"]

        self.assertEqual([r for r in rules if re.search(r"\bnp[mx]\b", r)], [])
        for kept in ("Bash(git push *)", "Bash(git reset --hard *)", "Bash(sudo *)", "Bash(claude *)", "Bash(agy *)", "AskUserQuestion"):
            self.assertIn(kept, rules)


# --- AC-6: the session rules ---------------------------------------------------

NPM = re.compile(r"\bnp[mx]\b|vitest|playwright|\btsc\b|throw new Error|\.test\.ts|package\.json")


class TestPrompt(unittest.TestCase):
    def system_prompt(self, session):
        argv = session["argv"]
        return argv[argv.index("--append-system-prompt") + 1]

    def test_prompt_carries_the_game_rules(self):
        repo = Repo(self)
        repo.session(1, "git switch -q -c task/T1-demo\ngit commit -q --allow-empty -m 'feat(T1): x'\n" + status("review", "done"))

        r = repo.run()

        self.assertEqual(repo.state().get("status"), "review", repo.explain(r))
        rules = self.system_prompt(repo.sessions()[0])
        for text in (
            "AGENTS.md",
            "DECISÃO PENDENTE DO DONO",
            "`proposed`",
            "TODO()",
            "./gradlew check",
            "connectedDebugAndroidTest",
            "PENDENTE",
            "português",
            "inglês",
            "ADR",
        ):
            self.assertIn(text, rules)
        self.assertIn("./gradlew check", repo.sessions()[0]["prompt"])

    def test_rules_and_prompts_do_not_mention_npm(self):
        repo = Repo(self, queue=SPLIT)
        repo.session(1, SPEC_START + "git commit -q --allow-empty -m 'test(T1): tests'\n" + status("spec-done", "ok"))
        repo.session(2, ON_BRANCH + status("repair", "test two contradicts AC-1"))
        repo.session(3, ON_BRANCH + "echo '- TEST UPHELD: two' >> 'docs/tasks/T1 Demo.md'\ngit commit -qam 'docs(T1): keep two'\n" + status("step-done", "x"))
        repo.session(4, ON_BRANCH + "git commit -q --allow-empty -m 'feat(T1): behaviour'\n" + status("review", "done"))

        r = repo.run()

        self.assertEqual(repo.state().get("status"), "review", repo.explain(r))
        sessions = repo.sessions()
        self.assertEqual(len(sessions), 4)
        for s in sessions:
            self.assertIsNone(NPM.search(s["prompt"]), s["prompt"])
            self.assertIsNone(NPM.search(self.system_prompt(s)))
        for name in ("unattended.md", "unattended-agy.md", "plan.template.md", "SKILL.md"):
            m = NPM.search((SKILL / name).read_text())
            self.assertIsNone(m, f"{name}: {m and m.group(0)}")

    def test_plan_template_has_stacked_branches(self):
        plan = (SKILL / "plan.template.md").read_text()
        policies = plan.split("## Policies", 1)[1].split("\n## ", 1)[0]

        self.assertIn("after:<ID>", policies)
        self.assertIn("DECISÃO PENDENTE DO DONO", policies)
        self.assertIn("connectedDebugAndroidTest", plan)


# --- AC-7: the machine's resources ----------------------------------------------


def size(text):
    """`5G`, `5120M` → bytes."""
    n, unit = re.fullmatch(r"(\d+)([KMG]?)", text).groups()
    return int(n) * {"": 1, "K": 2**10, "M": 2**20, "G": 2**30}[unit]


class TestRunner(unittest.TestCase):
    def test_memory_defaults_fit_the_machine(self):
        repo = Repo(self)
        fake_bin = repo.home / "bin"
        fake_bin.mkdir()
        log = repo.home / "systemd-run.args"
        (fake_bin / "systemd-run").write_text(f'#!/bin/sh\nprintf "%s\\n" "$@" > {log}\n')
        (fake_bin / "systemd-run").chmod(0o755)

        repo.run(BATCH_MEMORY_MAX=None, BATCH_MEMORY_HIGH=None, BATCH_SCOPED=None, PATH=f"{fake_bin}:{os.environ['PATH']}")

        args = log.read_text().splitlines()
        props = dict(a.split("=", 1) for a in args if re.match(r"Memory\w+=", a))
        # ADR-T17-1: a cold check peaks at 2.3-2.5 GB; the machine has 7 GB
        # shared with other sessions, so the batch is killed before it is.
        self.assertEqual(props["MemoryHigh"], "3G")
        self.assertEqual(props["MemoryMax"], "3584M")
        self.assertEqual(props["MemorySwapMax"], "512M")
        self.assertGreaterEqual(size(props["MemoryHigh"]), size("2560M"))
        self.assertLessEqual(size(props["MemoryMax"]), size("3584M"))
        self.assertTrue(any(a.startswith("--unit=game-batch-") for a in args), args)

    def test_batch_scope_caps_cpu_and_yields_priority(self):
        repo = Repo(self)
        fake_bin = repo.home / "bin"
        fake_bin.mkdir()
        log = repo.home / "systemd-run.args"
        (fake_bin / "systemd-run").write_text(f'#!/bin/sh\nprintf "%s\\n" "$@" > {log}\n')
        (fake_bin / "systemd-run").chmod(0o755)
        path = f"{fake_bin}:{os.environ['PATH']}"

        repo.run(BATCH_MEMORY_MAX=None, BATCH_SCOPED=None, BATCH_CPU_QUOTA=None, PATH=path)
        props = dict(a.split("=", 1) for a in log.read_text().splitlines() if re.match(r"\w+=", a))

        self.assertEqual(props["CPUQuota"], "200%")
        self.assertEqual(props["CPUWeight"], "20")
        self.assertEqual(props["IOWeight"], "20")

        repo.run(BATCH_MEMORY_MAX=None, BATCH_SCOPED=None, BATCH_CPU_QUOTA="100%", PATH=path)
        props = dict(a.split("=", 1) for a in log.read_text().splitlines() if re.match(r"\w+=", a))

        self.assertEqual(props["CPUQuota"], "100%")

    def test_min_free_disk_counts_gradle_caches(self):
        repo = Repo(self)

        r = repo.batch("check", BATCH_MIN_FREE_GB=None)

        self.assertRegex(r.stdout, r"disk: \d+ GB free \(min 10\)")


# --- T17: the build itself uses little memory and CPU -------------------------

PROJECT = SKILL.parents[2]


def gradle_properties():
    props = {}
    for line in (PROJECT / "gradle.properties").read_text().splitlines():
        if "=" in line and not line.lstrip().startswith("#"):
            k, v = line.split("=", 1)
            props[k.strip()] = v.strip()
    return props


class TestResources(unittest.TestCase):
    def test_gradle_properties_minimize_memory_and_cpu(self):
        props = gradle_properties()
        jvm = props["org.gradle.jvmargs"].split()

        for arg in ("-Xmx1280m", "-XX:MaxMetaspaceSize=768m", "-XX:+UseSerialGC", "-XX:ActiveProcessorCount=2", "-XX:CICompilerCount=2"):
            self.assertIn(arg, jvm)
        self.assertEqual([a for a in jvm if a.startswith("-Xmx")], ["-Xmx1280m"])
        self.assertEqual(props["kotlin.compiler.execution.strategy"], "in-process")
        self.assertNotIn("kotlin.daemon.jvmargs", props)
        self.assertEqual(props["org.gradle.workers.max"], "1")
        self.assertEqual(props["org.gradle.parallel"], "false")
        self.assertEqual(props["org.gradle.daemon.idletimeout"], "600000")

    def test_test_jvms_are_capped(self):
        build = (PROJECT / "build.gradle.kts").read_text()
        block = build.split("subprojects {", 1)[1]

        self.assertRegex(block, r"tasks\.withType<Test>\(\)\.configureEach \{")
        self.assertIn('maxHeapSize = "512m"', block)
        self.assertIn("maxParallelForks = 1", block)
        for arg in ("-XX:+UseSerialGC", "-XX:ActiveProcessorCount=1", "-XX:TieredStopAtLevel=1"):
            self.assertIn(f'"{arg}"', block)


if __name__ == "__main__":
    unittest.main()
