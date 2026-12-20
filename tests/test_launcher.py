# SPDX-License-Identifier: GPL-3.0-only
"""Launcher checks use disposable paths. No game files are required."""
import json
import os
from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "launcher"))
import launcher as ui
from launcher import hmrun as run


class LauncherTest(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.work = Path(tmp.name) / "a folder with spaces"
        self.work.mkdir()
        for ctx in (patch.multiple(ui, WORK=self.work, SETTINGS=self.work / "prefs.json",
                                   EOP_USER=self.work / "eop/user"),
                    patch.dict(os.environ, {"HM_WORK": str(self.work), "HM_CORE": "", "EOP_LIB": "", "HM_IDLE": "", "HM_RETRACE_WAIT": ""})):
            ctx.start()
            self.addCleanup(ctx.stop)

    def test_controller_menu_roundtrip(self):
        settings = ui.load_settings()
        settings["pad_menu"] = "leftstick"
        ui.write_renderer_settings(settings)
        self.assertEqual(ui.load_settings()["pad_menu"], "leftstick")
        (ui.EOP_USER / "settings.ini").write_text("padkey:menu=back\n")
        self.assertTrue(ui.sync_renderer_settings(settings))
        self.assertEqual(ui.load_settings()["pad_menu"], "back")

    def test_windows_package(self):
        app = self.work / "app"
        host = app / "bin/kami-gc.exe"
        renderer = app / "eye-of-providence-0.1.7-windows-x86_64/bin/libsagas_live_graphics.dll"
        core = self.work / "GYWEE9/ppc/native/GYWEE9.dll"
        for item in (host, renderer, core):
            item.parent.mkdir(parents=True)
            item.touch()
        with patch.multiple(run, ROOT=app, WINDOWS=True, LIB=".dll", PLATFORM="windows-x86_64"):
            self.assertEqual(run.host_program(),host)
            self.assertEqual(run.renderer_library(self.work),renderer)
            self.assertEqual(run.game_core(self.work,"GYWEE9"),core)

    def test_all_placements_and_legacy_save_path(self):
        with patch.object(run.hmdisc, "import_disc", return_value="game.iso"), \
             patch.object(run.hmdisc, "check", return_value=(True,"OK")), \
             patch.object(run, "host_program", return_value="host"), \
             patch.object(run, "game_core", return_value="game.so"), \
             patch.object(run, "renderer_library", return_value="renderer"):
            argv, why = run.command("game.iso")
            self.assertIsNone(why)
            pc, sda = argv[argv.index("--idle") + 1].split(":")
            lift = json.loads((run.ROOT / "lift/lift-profile.json").read_text())
            # Yield at the scheduler entry, fast-forward only at its inner queue poll.
            self.assertIn("0x801B6E7C", lift["options"]["yield_points"])
            self.assertEqual((int(pc, 16), int(sda)), (0x801B6FC8, -21320))
            with patch.dict(os.environ, {"HM_IDLE":"0x801B6FC8:-21320"}):
                override, _ = run.command("game.iso")
                self.assertEqual(override.count("--idle"), 1)
            self.assertNotIn("--retrace-wait", argv)
            with patch.dict(os.environ, {"HM_RETRACE_WAIT": "1"}):
                waiting, _ = run.command("game.iso")
                self.assertEqual(waiting[waiting.index("--retrace-wait") + 1], "0x8000AD14")
                explicit, _ = run.command("game.iso", ["--retrace-wait", "0x80001000"])
                self.assertEqual(explicit.count("--retrace-wait"), 1)
            images = [argv[i+1] for i, flag in enumerate(argv) if flag == "--rel-image"]
            self.assertEqual([v.split(":")[-1] for v in images], ["rel2_", "rel2b_", "rel3b_"])
            self.assertEqual(Path(argv[argv.index("--save-dir")+1]), self.work/"saves")

    def test_wrong_disc_does_not_launch(self):
        with patch.object(run.hmdisc, "import_disc", return_value="wrong.iso"), \
             patch.object(run.hmdisc, "check", return_value=(False,"wrong disc")):
            self.assertEqual(run.command("wrong.iso"),(None,"wrong disc"))


if __name__ == "__main__":
    unittest.main()
