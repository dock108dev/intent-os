"""Exercise the console and the manual job without an account or a runner registration."""
from pathlib import Path
import subprocess
import tempfile
import textwrap
import unittest

VM = Path("linux/vm")
FLOW = Path(".github/workflows/runner-trial.yml").read_text()


class Trial(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory(dir=".cloud")
        self.addCleanup(temp.cleanup)
        self.base = Path(temp.name).resolve()
        self.env = {"HOME": str(self.base), "PATH": "/usr/bin:/bin"}

    def console(self, keys, *, online=True, authenticated=False, fail=False, setup=False):
        # Relocate fixed paths only in the test copy. Do not add guest overrides.
        command = self.base / "codex"
        command.write_text("""#!/bin/sh
set -eu
printf '%s\\n' "$*" >>"$HOME/commands"
case "$*" in
    'login status') test -e "$HOME/ok" && echo 'Logged in using ChatGPT' ;;
    'login --device-auth') test ! -e "$HOME/refuse" && touch "$HOME/ok" ;;
    'logout') rm "$HOME/ok" ;;
esac
""")
        command.chmod(0o700)
        for flag, name in [(setup, "setup"), (online, "online"), (authenticated, "ok"), (fail, "refuse")]:
            if flag:
                (self.base / name).touch()
        script = (VM / "codex-console").read_text()
        for source, dest in [("/home/assistant", self.base), ("/intent-os/codex/bin", self.base),
                             ("/run/assistant-online", self.base / "online"),
                             ("/run/first-setup", self.base / "setup"),
                             ("/intent-os/runner-request", (VM / "runner-request").resolve())]:
            script = script.replace(source, str(dest))
        result = subprocess.run(["sh", "-c", script], env=self.env, input=keys, text=True,
                       capture_output=True, timeout=5)
        self.assertEqual(result.returncode, 10 if setup else 0, result.stderr)
        return (self.base / "commands").read_text().splitlines()

    def test_first_run(self):
        self.assertEqual(self.console("yes\n\n", setup=True),
                         ["--version", "login status", "login --device-auth", "login status"])

    def test_skip_at_first_run(self):
        self.assertEqual(self.console("\n", setup=True), ["--version", "login status"])

    def test_first_run_offline(self):
        self.assertEqual(self.console("\n", setup=True, online=False), ["--version"])

    def test_disconnected(self):
        self.assertEqual(self.console("yes\n", online=False), ["--version"])

    def test_cancel(self):
        self.assertEqual(self.console("no\n"), ["--version", "login status"])

    def test_failed_login_stops(self):
        self.assertEqual(self.console("yes\n\n", fail=True),
                         ["--version", "login status", "login --device-auth"])

    def test_account_and_trial(self):
        calls = self.console("yes\nr\n")
        self.assertEqual(calls[:4], ["--version", "login status", "login --device-auth", "login status"])
        self.assertIn("--sandbox workspace-write --ask-for-approval on-request", calls[4])
        self.assertIn("Never register it", calls[4])
        self.assertEqual((VM / "runner-repositories").read_text().splitlines(),
                         ["dock108dev/" + name for name in
                          ["dock108-engineering", "predict", "game-store-sim", "intent-os"]])

    def test_sign_out(self):
        self.assertEqual(self.console("l\n", authenticated=True), ["--version", "login status", "logout"])
        self.assertFalse((self.base / "ok").exists())

    def test_job_body(self):
        self.assertIn("on:\n  workflow_dispatch:", FLOW)
        self.assertIn("permissions: {}", FLOW)
        self.assertNotIn("uses:", FLOW)
        body = textwrap.dedent(FLOW.split("        run: |\n")[1])
        # Hosted CI runners have their own Docker socket. Model both states
        # on disposable paths without giving the job access to host services.
        forbidden = ["intent-os", "home/assistant", "var/run/docker.sock"]
        for path in forbidden:
            body = body.replace("! -e /" + path, '! -e "$RUNNER_TEMP/' + path + '"')
        name = "intent-s9-0123456789abcdef"
        env = dict(self.env, RUNNER_NAME=name, EXPECTED_WORKER=name, RUNNER_OS="Linux",
                   RUNNER_ARCH="X64", RUNNER_TEMP=str(self.base), GITHUB_RUN_ID="12345")
        for overrides in [{}, {"RUNNER_NAME": "other"}, {"RUNNER_ARCH": "ARM64"},
                          {"CODEX_HOME": "synthetic"}, {"GH_TOKEN": "synthetic"}]:
            result = subprocess.run(["bash", "-c", body], env=env | overrides,
                                    text=True, capture_output=True, timeout=5)
            self.assertEqual(result.returncode == 0, not overrides, result.stderr)
            self.assertEqual(list(self.base.iterdir()), [])
        for path in forbidden:
            marker = self.base / path
            marker.parent.mkdir(parents=True, exist_ok=True)
            marker.touch()
            result = subprocess.run(["bash", "-c", body], env=env, timeout=5)
            self.assertNotEqual(result.returncode, 0)
            marker.unlink()


if __name__ == "__main__":
    unittest.main()
