# Bug T20: Repo.env copied BATCH_ROOT from the caller's environment, so
# inside a batch session (BATCH_ROOT = the real repository) approve.py wrote
# its log into the real .batch/out/ and the approval test failed; the test
# environment should drop an inherited BATCH_ROOT and keep every write
# inside the temporary repository.

import os
import shutil
import tempfile
import unittest
from pathlib import Path
from unittest import mock

import test_batch
from test_batch import Repo


class T20BatchRootEnvRegressionTest(unittest.TestCase):
    def setUp(self):
        self.decoy = Path(tempfile.mkdtemp(prefix="batch-decoy-"))
        self.addCleanup(shutil.rmtree, self.decoy, True)

    def test_repo_env_drops_inherited_batch_root(self):
        repo = Repo(self)

        with mock.patch.dict(os.environ, {"BATCH_ROOT": str(self.decoy)}):
            env = repo.env()

        self.assertIsNone(env.get("BATCH_ROOT"))

    def test_approve_tool_logs_into_the_test_repo_with_batch_root_set(self):
        repo = Repo(self)

        with mock.patch.dict(os.environ, {"BATCH_ROOT": str(self.decoy)}):
            test_batch.ApproveToolTest.ask(self, repo, "true")

        self.assertTrue((repo.root / ".batch/out/T1-approvals.jsonl").exists())
        self.assertFalse((self.decoy / ".batch").exists())
