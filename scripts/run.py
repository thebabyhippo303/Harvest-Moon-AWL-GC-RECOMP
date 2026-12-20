#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Play from the command line on any system (scripts/run.sh does the same with bash on Linux).

  run.py [DISC.iso | DISC.nkit.iso | ARCHIVE.7z/.zip] [host options...]

The disc is checked (GYWEE9, main.dol digest); an archive is unpacked once into ../work/disc.
Without an argument, use the disc in ../work/disc. Existing memory cards remain in ../work/saves.
A supplied core can live under ../work/GYWEE9/core. The original Linux layout is also supported.

Environment: HM_WORK, HM_CORE (main core), EOP_LIB (renderer library), HM_HOST (the host program), HM_IDLE.
"""
import os
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import hmdisc  # noqa: E402

WINDOWS = os.name == "nt"
LIB = ".dll" if WINDOWS else ".so"
PLATFORM = "windows-x86_64" if WINDOWS else "linux-x86_64"


def work_dir():
    return Path(os.environ.get("HM_WORK") or ROOT.parent / "work")


def host_program():
    """The host: HM_HOST, else this checkout's build, else bin/ beside it (a Windows package)."""
    name = "kami-gc.exe" if WINDOWS else "kami-gc"
    for c in (os.environ.get("HM_HOST", ""), ROOT / "build" / name, ROOT / "bin" / name):
        if c and Path(c).is_file():
            return Path(c)
    return None


def renderer_library(work):
    """The newest downloaded or included Eye of Providence release for this system, else a local build."""
    if os.environ.get("EOP_LIB"):
        lib = Path(os.environ["EOP_LIB"])
        return lib if lib.is_file() else None
    name = "libsagas_live_graphics" + LIB
    sub = "bin" if WINDOWS else "lib"
    found = [*work.glob(f"eye-of-providence-*-{PLATFORM}/{sub}/{name}"),
             *ROOT.glob(f"eye-of-providence-*-{PLATFORM}/{sub}/{name}")]
    releases = sorted(found, key=lambda p: [int(n) for n in re.findall(r"\d+", p.parents[1].name)], reverse=True)
    local = [work / "eye-of-providence/build/renderer/base/native/sagas" / name]
    return next((p for p in [*releases, *local] if p.is_file()), None)


def game_core(work, gid):
    if os.environ.get("HM_CORE"):
        core = Path(os.environ["HM_CORE"])
        return core if core.is_file() else None
    for d in (work / gid / "core", work / gid / "ppc" / "native", work / "ppc" / "native"):
        cores = sorted(d.glob("*" + LIB))
        if cores:
            return cores[0]
    return None


def command(disc_arg=None, extra=()):
    """(argv, None) for the host, or (None, the reason it cannot start)."""
    work = work_dir()
    disc = disc_arg or os.environ.get("HM_DISC", "")
    if not disc:
        staged = sorted([*work.glob("disc/*.iso"), *work.glob("disc/*.gcm")])
        if not staged:
            return None, "give your disc (ISO, NKit ISO, or the 7z/zip it came in)"
        disc = str(staged[0])
    try:
        disc = str(hmdisc.import_disc(disc))
    except (ValueError, OSError, subprocess.CalledProcessError) as e:
        return None, f"the disc could not be used: {e}"
    valid, reason = hmdisc.check(disc)
    if not valid:
        return None, reason
    gid = hmdisc.GAME_ID
    host = host_program()
    if not host:
        return None, "the host is not built (scripts/setup.sh, or bin/ of the Windows package)"
    core = game_core(work, gid)
    if not core:
        how = "scripts\\make_core.ps1" if WINDOWS else "scripts/make_core.sh"
        return None, f"no core for {gid}: put the core you have in {work / gid / 'core'} or run {how}"
    eop = renderer_library(work)
    if not eop:
        return None, "Eye of Providence is required: run the setup, or set EOP_LIB"
    perf = work / "eop" / "user" / "performance.ini"
    if not perf.is_file():  # the overlay is on by default, as the launcher sets it
        perf.parent.mkdir(parents=True, exist_ok=True)
        perf.write_text("".join(f"{k}=1\n" for k in ("fps", "speed", "maximum", "load", "frametime", "vi", "resolution")))
    saves = work / "saves"
    saves.mkdir(parents=True, exist_ok=True)
    argv = [str(host), "--core", str(core)]
    for spec in (ROOT / "lift" / "rel-images.txt").read_text().split():
        argv += ["--rel-image", spec]
    idle = os.environ.get("HM_IDLE") or (ROOT / "lift" / "idle.txt").read_text().strip()
    argv += ["--idle", idle]
    if os.environ.get("HM_RETRACE_WAIT") == "1" and "--retrace-wait" not in extra:
        argv += ["--retrace-wait", (ROOT / "lift/retrace-wait.txt").read_text().strip()]
    argv += ["--disc", disc, "--eop", str(eop), "--eop-dir", str(work / "eop"), "--save-dir", str(saves), *extra]
    return argv, None


def main(args):
    disc = args[0] if args and not args[0].startswith("-") else None
    argv, why = command(disc, args[1:] if disc else args)
    if not argv:
        print(f"run: {why}", file=sys.stderr)
        return 2
    if WINDOWS:  # Windows has no exec: wait for the game and pass on how it ended (the host is a console program:
        # no console window of its own, its output goes where run.py's goes)
        out = {}
        if sys.stdout is not None:  # hand the host our output (the launcher's log) explicitly: Windows passes no handles otherwise
            sys.stdout.flush()
            out = {"stdout": sys.stdout, "stderr": sys.stderr or sys.stdout}
        return subprocess.call(argv, creationflags=subprocess.CREATE_NO_WINDOW, **out)
    os.execv(argv[0], argv)


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
