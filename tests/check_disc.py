#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Compare every file's path, byte offset and size in the host and launcher."""
import subprocess
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
import hmdisc


def main():
    if len(sys.argv) != 3:
        raise SystemExit("usage: check_disc.py DISC_LISTING_PROGRAM GAME_DISC")
    tool, image = sys.argv[1:]
    expected = hmdisc.files(image)
    data = subprocess.check_output([tool, image]).decode("latin1")
    seen = set()
    for row in data.splitlines():
        offset, size, name = row.split("\t", 2)
        name = name.lower()
        if name in seen or expected.get(name) != (int(offset), int(size)):
            raise SystemExit(f"unexpected entry or range: {name}")
        seen.add(name)
    if not seen or seen != set(expected):
        raise SystemExit(f"incomplete file table: {len(seen)} / {len(expected)}")
    print(f"disc listing matches: {len(seen)} files")


if __name__ == "__main__":
    main()
