# Bug T19: batch.sh read GAME's wikilink depends_on
# (`["[[T01 Fundação do projeto Android]]"]`) as one dependency per word of
# the titles; it should read only the task ids (T01), as it does for the
# popis form `[T73, T74]`.

import unittest

from test_batch import NOTE, Repo


class T19WikilinkDepsRegressionTest(unittest.TestCase):
    def test_check_reads_only_task_ids_from_wikilink_depends_on(self):
        repo = Repo(self, queue="T2 main", tasks=("T1",))
        note = NOTE.format(id="T2", deps='"[[T1 Demo T1]]", "[[T3 Batch de tasks]]", "[[T1 Demo T1]]"')
        (repo.root / "docs/tasks/T2 Demo.md").write_text(note)
        (repo.root / "docs/tasks/T3 Demo.md").write_text(NOTE.format(id="T3", deps="").replace("status: ready", "status: done"))
        repo.git("add", "-A")
        repo.git("commit", "-qm", "notes")

        r = repo.batch("check")

        warns = [line for line in r.stdout.splitlines() if line.startswith("WARN") and "depends on" in line]
        self.assertEqual(warns, ["WARN   T2: depends on T1, which is not done and not in the queue"], r.stdout)

    def test_check_still_reads_plain_id_lists(self):
        repo = Repo(self, queue="T2 main", tasks=("T1",))
        (repo.root / "docs/tasks/T2 Demo.md").write_text(NOTE.format(id="T2", deps="T1, T9"))
        repo.git("add", "-A")
        repo.git("commit", "-qm", "notes")

        r = repo.batch("check")

        warns = [line for line in r.stdout.splitlines() if line.startswith("WARN") and "depends on" in line]
        self.assertEqual(
            warns,
            [
                "WARN   T2: depends on T1, which is not done and not in the queue",
                "WARN   T2: depends on T9, which is not done and not in the queue",
            ],
            r.stdout,
        )


if __name__ == "__main__":
    unittest.main()
