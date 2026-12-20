#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Play from the command line.
#
#   scripts/run.sh [DISC.iso | DISC.nkit.iso | ARCHIVE.7z/.zip] [host options...]
#
# The disc is checked (GYWEE9, main.dol digest); an archive is unpacked once
# into ../work/disc. Without a disc argument the staged disc in ../work/disc
# is used. Missing pieces are built first: the host (scripts/build_host.sh)
# and the lifted core (scripts/make_core.sh). Saves go to ../work/saves, the
# renderer's settings and caches to ../work/eop.
#
# Environment: HM_WORK, HM_CORE (main core .so), EOP_LIB (renderer library).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
WORK="${HM_WORK:-$(dirname "$ROOT")/work}"
export HM_WORK="$WORK"

DISC=""
if [ $# -gt 0 ] && [ "${1#-}" = "$1" ]; then DISC="$1"; shift; fi
DISC="${DISC:-${HM_DISC:-}}"
if [ -z "$DISC" ]; then
  DISC="$(ls "$WORK"/disc/*.iso "$WORK"/disc/*.gcm 2>/dev/null | head -1 || true)"
  [ -n "$DISC" ] || { echo "run: give your disc (ISO, NKit ISO, or the 7z/zip it came in)" >&2; exit 2; }
fi
DISC="$(python3 -I "$ROOT/scripts/hmdisc.py" import "$DISC")"

HOST="${HM_HOST:-$ROOT/build/kami-gc}"
[ -x "$HOST" ] || "$ROOT/scripts/build_host.sh"

# The GUI and the command line must select the same core, including a
# supplied module under GYWEE9/core and a cross-platform build.
CORE="$(python3 -IB - "$ROOT/scripts" <<'PYCORE'
import sys
sys.path.insert(0, sys.argv[1])
import run
print(run.game_core(run.work_dir(), run.hmdisc.GAME_ID) or "")
PYCORE
)"
if [ -z "$CORE" ]; then
  "$ROOT/scripts/make_core.sh" "$DISC"
  CORE="$(ls "$WORK"/ppc/native/*.so | head -1)"
fi
# One core: main.dol plus the three scene placements. A core from an older lift (no Direct GX hooks) is refused.
if command -v nm >/dev/null; then
  SYMS="$(nm -D --defined-only "$CORE")"
  for s in nimbus_gx_stream rel2_nimbus_get_module rel2b_nimbus_get_module rel3b_nimbus_get_module; do
    printf '%s\n' "$SYMS" | grep -w "$s" >/dev/null || { echo "run: $CORE is an older lift (no $s); remove $WORK/ppc and run scripts/make_core.sh" >&2; exit 1; }
  done
fi

if [ -z "${EOP_LIB:-}" ]; then
  # the newest downloaded release first (version order: 0.1.10 after 0.1.9)
  for c in $(ls -d "$WORK"/eye-of-providence-*-linux-x86_64 2>/dev/null | sort -rV | sed 's|$|/lib/libsagas_live_graphics.so|') \
           "$WORK/eye-of-providence/build/renderer/base/native/sagas/libsagas_live_graphics.so" \
           "$HOME/eye-of-providence-public/build/renderer/base/native/sagas/libsagas_live_graphics.so"; do
    [ -f "$c" ] && { EOP_LIB="$c"; break; }
  done
fi
[ -n "${EOP_LIB:-}" ] && [ -f "$EOP_LIB" ] || { echo "run: Eye of Providence is required: run scripts/setup.sh or set EOP_LIB" >&2; exit 1; }

IDLE="${HM_IDLE:-$(<"$ROOT/lift/idle.txt")}"
# --rel-image: wlp1.rel (module 2) at each address the game links it (OSLink base and BSS, read from guest RAM at the
# stop that named it): at boot, and after the opening (the game loads it wherever its heap has room)
REL_IMAGES=()
while IFS= read -r spec; do
  [ -z "$spec" ] || REL_IMAGES+=(--rel-image "$spec")
done < "$ROOT/lift/rel-images.txt"
WAIT=()
if [ "${HM_RETRACE_WAIT:-0}" = 1 ]; then
  WAIT=(--retrace-wait "$(<"$ROOT/lift/retrace-wait.txt")")
fi
exec "$HOST" --core "$CORE" --idle "$IDLE" "${WAIT[@]}" "${REL_IMAGES[@]}" \
  --disc "$DISC" --eop "$EOP_LIB" \
  --eop-dir "$WORK/eop" --save-dir "$WORK/saves" "$@"
