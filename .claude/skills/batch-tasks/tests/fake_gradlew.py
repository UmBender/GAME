#!/usr/bin/env python3
"""A stand-in for ./gradlew in the batch-tasks tests (GAME T16).

The throwaway repositories of the tests have no Gradle build: their
./gradlew runs this script, inside the same sandbox as the real one would
run. It logs every call to .batch/out/fake/gradlew.jsonl, then behaves
like the part of Gradle the runner relies on:

- FAKE_GRADLEW_FAIL (a regex): a call whose arguments match it fails;
- a task whose name contains `compile`: fails when a Kotlin test file
  (`<module>/src/test|androidTest/**.kt`) has the line
  `// fake: compile error`, like a Kotlin compile error;
- `test` (or `:<module>:test…`): writes one JUnit report per
  `<module>/src/test/**/<Name>Test.kt`, in Gradle's format and place
  (`<module>/build/test-results/test/TEST-<package>.<Name>Test.xml`),
  with one test case per line `// fake: <case> <outcome>`:
    pass
    fail <Type>: <message>
    pass-unless-todo <path> <Type>: <message>  (fails while <path> has TODO())
  and fails, like Gradle, when a case fails;
- anything else (`check`, `help`, `koverVerify`, …) succeeds.
"""

import glob
import json
import os
import re
import sys
from xml.sax.saxutils import escape, quoteattr

CASE = re.compile(r"^\s*// fake: (\S+) (pass-unless-todo (\S+) |fail )?(.*)$")


def log(argv):
    state = os.path.join(".batch", "out", "fake")
    try:
        os.makedirs(state, exist_ok=True)
        with open(os.path.join(state, "gradlew.jsonl"), "a") as f:
            f.write(json.dumps({"args": argv, "sandbox": os.environ.get("BATCH_SANDBOX")}) + "\n")
    except OSError:
        pass


def test_files(kind="test"):
    return sorted(glob.glob(f"*/src/{kind}/**/*.kt", recursive=True))


def compile_tests():
    for path in test_files("test") + test_files("androidTest"):
        if "// fake: compile error" in open(path).read():
            print(f"e: file://{os.path.abspath(path)}:1:1 Unresolved reference 'Missing'.")
            return 1
    return 0


def run_tests():
    failed = 0
    for path in test_files("test"):
        if not path.endswith("Test.kt"):
            continue
        text = open(path).read()
        module = path.split("/", 1)[0]
        package = re.search(r"^package\s+([\w.]+)", text, re.M)
        cls = (package.group(1) + "." if package else "") + os.path.basename(path)[:-3]
        cases = []
        for line in text.splitlines():
            m = CASE.match(line)
            if not m or m.group(1) == "compile":
                continue
            name, kind, todo_path, rest = m.groups()
            failure = None
            if kind == "fail ":
                failure = rest
            elif kind and os.path.exists(todo_path) and "TODO()" in open(todo_path).read():
                failure = rest
            cases.append((name, failure))
        out = os.path.join(module, "build", "test-results", "test")
        os.makedirs(out, exist_ok=True)
        fails = sum(1 for _, f in cases if f)
        failed += fails
        body = []
        for name, failure in cases:
            attrs = f"name={quoteattr(name + '()')} classname={quoteattr(cls)} time=\"0.01\""
            if failure is None:
                body.append(f"  <testcase {attrs}/>")
                continue
            ftype, _, message = failure.partition(": ")
            body.append(
                f"  <testcase {attrs}>\n"
                f"    <failure message={quoteattr(failure)} type={quoteattr(ftype)}>{escape(failure)}\n"
                f"\tat {cls}.{name}({os.path.basename(path)}:1)</failure>\n"
                "  </testcase>"
            )
        with open(os.path.join(out, f"TEST-{cls}.xml"), "w") as f:
            f.write(
                '<?xml version="1.0" encoding="UTF-8"?>\n'
                f'<testsuite name={quoteattr(cls)} tests="{len(cases)}" skipped="0" failures="{fails}" errors="0">\n'
                + "\n".join(body)
                + "\n</testsuite>\n"
            )
    if failed:
        print(f"{failed} tests completed, {failed} failed\n\nFAILURE: Build failed with an exception.")
        return 1
    return 0


def main(argv):
    log(argv)
    pattern = os.environ.get("FAKE_GRADLEW_FAIL")
    if pattern and re.search(pattern, " ".join(argv)):
        print(f"FAILURE: fake failure for {' '.join(argv)}")
        return 1
    tasks = [a for a in argv if not a.startswith("-")]
    testing = any(re.fullmatch(r"(:\w+)*:?test\w*", t) for t in tasks)
    if (testing or any("compile" in t.lower() for t in tasks)) and compile_tests():
        return 1
    if testing and run_tests():
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
