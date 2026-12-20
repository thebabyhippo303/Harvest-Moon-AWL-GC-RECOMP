#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Lift Harvest Moon: A Wonderful Life (GYWEE9) with the Nimbus Lifter (Kit 07, pinned) into
# one native core. The disc image and everything generated from it stay
# OUTSIDE this repository (see .gitignore): this script writes only to $WORK
# (default ../work next to this checkout).
#
#   scripts/make_core.sh /path/to/game.iso
#
# One lift, one module: main.dol plus the game's REL modules, taken from the
# disc by the lifter's "images" option (lift/lift-profile.json). Each REL is
# lifted for the base and BSS the game links it at (OSLink, read from guest
# RAM: the host stops and names the address of a module with no lifted core)
# and linked into the same .so with its symbols prefixed (rel2_ ...); the host
# selects them with --rel-image ID:BASE:BSS:PREFIX (scripts/run.sh). The
# Direct GX profile (lift/dgx.json) was checked by the lifter's dgx_game.py
# against Dragon Ball Z: Sagas (the same 2003 SDK GXBegin).
#
# The core is compiled at -O2 (HM_OPT=O0..O3 overrides; the lifter's own
# default is O0, a debugging build).
#
# Inputs decided by tools, not by eye: the lifter reads the disc, finds the
# functions and refuses (non-zero exit) if any reached instruction is
# unsupported. Two runs of the same inputs produce byte-identical source
# (result.json records the digests).
set -euo pipefail

KIT_COMMIT=70c9e2c9b58d974e8929e955878f051981de7795
REPO_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
WORK="${HM_WORK:-$(dirname "$REPO_ROOT")/work}"
DISC="${1:?usage: make_core.sh /path/to/game.iso}"

LIFTER="${NIMBUS_LIFTER:-$WORK/Nimbus-Lifter-kit07}"
if [ ! -x "$LIFTER/nimbus-lift" ]; then
  mkdir -p "$WORK"
  git clone https://github.com/thebabyhippo303/Nimbus-Lifter.git "$LIFTER"
fi
if [ -z "${NIMBUS_LIFTER:-}" ] && [ "$(git -C "$LIFTER" rev-parse HEAD)" != "$KIT_COMMIT" ]; then
  git -C "$LIFTER" fetch -q origin
  git -C "$LIFTER" checkout -q "$KIT_COMMIT"
fi
"$LIFTER/nimbus-lift" --verify >/dev/null
cp "$REPO_ROOT"/lift/*.json "$WORK/"
# REL modules another module imports from (rel_imports in lift/rel-*-profile.json) are read from the disc
python3 -I - "$REPO_ROOT/scripts" "$DISC" "$WORK" <<'PY'
import sys
sys.path.insert(0, sys.argv[1])
import hmdisc
for name in ("wlp2.rel",):
    open(f"{sys.argv[3]}/{name}", "wb").write(hmdisc.read_file(sys.argv[2], name))
PY

OUT="$WORK/ppc"
if [ -e "$OUT" ]; then
  echo "make_core: $OUT already exists; remove it (or set HM_WORK) to relift" >&2
  exit 1
fi
echo "make_core: lifting $DISC (Nimbus Lifter $(git -C "$LIFTER" rev-parse --short HEAD 2>/dev/null || echo local)) -> $OUT"
(cd "$WORK" && "$LIFTER/nimbus-lift" --profile "$WORK/lift-profile.json" --input "$DISC" --out "$OUT" --compile --opt "${HM_OPT:-O2}" --jobs "${JOBS:-$(nproc)}")

python3 - "$OUT/result.json" <<'PY'
import json, sys
r = json.load(open(sys.argv[1]))
assert r["status"] == "compiled", r
print("make_core: lifted", r["metrics"]["functions"], "guest functions, module",
      r["module"], "sha256", r["module_sha256"][:16] + "...")
for i in r.get("images", []):
    print("make_core: image", i["prefix"], i["id"], i.get("member"), i["metrics"]["functions"], "guest functions")
print("make_core: one core .so at", r["module"], "inside the lift output (keep it outside the repo)")
PY
