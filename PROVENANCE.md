# Provenance

Exact revisions used to produce the recorded lift/run, and what was
borrowed from where. Game inputs, generated code and saves are **not** in
this repository (see `.gitignore`); they live in the per-user work folder
(`../work/` next to this checkout, or `$HM_WORK`). Everything in this
repository is GPL-3.0-only unless a file says otherwise.

## Shared GameCube host

Linux, Windows and Android build the same
[Kami-No-Shinden revision](https://github.com/thebabyhippo303/Kami-No-Shinden/tree/8694df3e9df9e67e0264fb220f055ea1f6aca771).
`scripts/kami.py` checks the paths and contents of the source tree before
use. The Windows archive includes the matching host source under
`app/Kami-No-Shinden`. For local development, `KAMI_HOST_DIR` can select a
checkout. Packaging checks that its contents match the pinned version.

The launcher supplies the disc and core paths, the three REL placements
and the verified idle poll. The common runtime implements instruction
dispatch, device timing, GX submission, audio, pads and memory cards.
The Linux and Windows program is `kami-gc`. Android builds the shared
SDL entry point with the Harvest Moon surface callback. The earlier
in-tree host is preserved in the project history.

## Game input (user-local, not committed)

- Title: Harvest Moon: A Wonderful Life (USA), GameCube `GYWEE9`, disc 0,
  revision 0 (maker code `E9`, Natsume).
- Extracted `main.dol` SHA-256:
  `4f2fea4d578bd4001b4f6646bde55c6fb41956a422cfd72dd556a8c8bcc9b919`
  (3,060,224 bytes; checked by `scripts/hmdisc.py`, `DOL_SHA256`).
- DOL entry `0x80003154`; text at `0x80003100` and `0x80005980`, BSS
  `0x802E8E00`.
- REL modules on the disc: `wlp0.rel` (module 1), `wlp1.rel` (module 2),
  `wlp2.rel` (module 3). Dolphin SDK `0x2301` (2003). The disc ships no
  symbol map.

## Lift (pinned Nimbus Lifter)

- Nimbus Lifter (Kit 07), commit `70c9e2c9b58d974e8929e955878f051981de7795`
  (pinned by `scripts/make_core.sh`):
  https://github.com/thebabyhippo303/Nimbus-Lifter/tree/70c9e2c9b58d974e8929e955878f051981de7795
- `scripts/make_core.sh` emits the Linux source with
  `nimbus-lift --profile lift-profile.json --input <disc.iso> --out <work>/ppc --jobs N`.
  `scripts/make_core.py` links the main and scene objects on desktop.
  `android/make_core.sh` uses the Android NDK for the arm64 library.
  The scheduler entry is `0x801B6E7C` and the inner wait reads
  `-21320(r13)` at `0x801B6FC8`.
- One module, `GYWEE9.so`: `main.dol` plus REL images lifted for the address
  the game links each at (`lift/lift-profile.json`): `wlp1.rel` at
  `0x8035CFA0` (`rel2_`) and at `0x8097CE40` (`rel2b_`), `wlp2.rel` at
  `0x8097CE40` (`rel3b_`). `wlp0.rel` is not lifted yet.
- Earlier results with Kit 07 revision `c88fc71` (`docs/STATUS.md`): the first core, 12,191 guest
  functions, 230 compile units, 11 minutes on the gaming desktop; `rel2_`
  1,355 functions; `rel3b_` 889 functions; the core used for the recorded
  play is `09506c10…`. Full digests were not recorded in this repository.
- Direct GX profile (`lift/dgx.json`, `lift/dgx-rel.json`) from the
  lifter's `dgx_game.py`, checked against Dragon Ball Z: Sagas (the same
  2003 SDK `GXBegin` layout).
- The generated source tree and `.so` stay in the work folder. They are
  derived from the copyrighted game binary and are never committed here.

## Renderer (required, no fallback)

- Eye of Providence: https://github.com/thebabyhippo303/eye-of-providence
- Linux setup downloads [Eye of Providence 0.1.7](https://github.com/thebabyhippo303/eye-of-providence/releases/tag/v0.1.7)
  at commit `340f33740e2a06bfb231335857808e48faa7e612`. The SHA-256 of
  `eye-of-providence-0.1.7-linux-x86_64.tar.gz` is
  `ea74ce409f82907837926d9fe31f11786a188b437f9a3e8efc8e5474760cd87a`.
  The setup script verifies it before extracting the library.
- `ffd4dc9` (hand-set texcoord scale) is not in 0.1.4: it was reverted on
  EoP `main` as `2ed54ae` until its rule is right. It fixed the see-through
  fade but broke this game's village field at dusk (one draw samples a
  320x224 EFB copy, `00AB97E0`, through texcoord 0 with a leftover 512x512
  scale).
- The earlier live runs and pictures used local builds of EoP `main`
  as those commits landed, some with
  `ffd4dc9`, and 0.1.3 for comparisons. The launcher run on 0.1.4 and its
  pictures used the release. Which picture came from which renderer:
  README "Farm and valley gameplay". Details: README "Changes made to Eye of Providence" and `docs/STATUS.md`.
- The host opens exactly one EoP GX window session and refuses to start
  without it.

## Earlier port history

- **Super Mario Sunshine GameCube port** (same owner, GPL-3.0-only),
  https://github.com/thebabyhippo303/SMS-GC-TNRP-RT at `bf47a12` (its newest
  commit when this repository's host was copied; its host files are the same
  through `52db36d`): the host (`host/`), scripts, launcher, tests and build
  files, renamed (`hm-gc`, `HM_*` switches) and adapted to this game (this
  disc's ID and `main.dol` digest), in this repository's second commit
  (`4d0d486`; the first, `2f5d2b7`, holds only `LICENSE`). Its copyright
  lines are kept as they are. That port's own provenance carries over with
  the files: it started from the
  [Beyblade VForce port](https://github.com/thebabyhippo303/Beyblade-GC-Ember1.1-Template)
  (the AX path, the Hashi components, the IPL font, code adapted from the
  Nimbus host by the owner's permission, the VI interrupt rule following the
  public description of the GameCube VI). Its JAudio path (not used by this
  game, which runs AX) was written from the CC0 Super Mario Sunshine
  decompilation's CPU side and from reading that game's DSP program.

## Components in the shared host

The paths below are relative to the Kami-No-Shinden source tree.

- **Hashi `gc-dev`** (`third_party/hashi/components/gc-dev/`): DTK ADPCM
  decoder, memory-card format/checksum/flash-id, SRAM defaults. GPL-3.0,
  `third_party/hashi/LICENSE`.
- **Hashi `gc-cheats`** (`third_party/hashi/components/gc-cheats/`): vendored
  (Action Replay `.ini` decrypt/apply); linked but not applied by the host.
  MIT, same notice file. Its test fixtures keep their own `.license`
  sidecars.
- **DejaVu Sans** glyphs for the IPL ROM font (`src/ipl_font_ansi.inc`,
  made by `scripts/make_ipl_font.py`): `third_party/fonts/DejaVu-LICENSE`.
  Nintendo's ROM font is not used or shipped.

## Tools and inputs used, not bundled

- **Nimbus Lifter** (above) and its `sig_name.py` / `dgx_game.py`.
- **decomp-toolkit** 1.9.1 (`dtk`, MIT / Apache-2.0),
  https://github.com/encounter/decomp-toolkit, run as a tool to find the
  function boundaries of `main.dol` (11,998 functions).
- To name the SDK's functions by code signature: the symbol map of the Super
  Mario Sunshine decompilation (https://github.com/doldecomp/sms, CC0-1.0)
  and the Dragon Ball Z: Sagas reference map the Nimbus Lifter checks Direct
  GX against. The maps and the named result stay in the work folder.
- **Dolphin**, run headless as the reference to compare the intro, the boot
  block, the arena and the memory card. No Dolphin code is used.

## Hashi

In the shared host, `third_party/hashi` holds Hashi components (`gc-dev`: memory card, DTK, SRAM;
`gc-cheats`). Upstream, https://github.com/thebabyhippo303/hashi-lib, is now
licensed GPL-3.0 (its `LICENSE` at `5759a7031c9cbeef36b8af0333ca1bca4ca06981`,
copied to `third_party/hashi/LICENSE`); its source files still carry the MIT SPDX
header they had in the original port.

## Earlier portable host and build scripts

The Windows loader, platform wrappers, Android surface handoff, CPU placement,
save-state machinery and typed graphics updates were adapted from the
[public SBK v0.1.0 source](https://github.com/thebabyhippo303/SAGAS-BK-BK2-RECOMP-Rebuilt-on-the-new-Dev-Stack-to-feed-the-other-ports-made-with-it-/tree/eed8fe3d5da963e1b077d27f2405937f6dfa56e6)
under GPL-3.0-only. This host retains the original Harvest Moon boot layout,
scene bindings and memory card name. The disc listing test compares every
file against the launcher reader using a local copy of the game.

Android packaging and the platform entry point adapt the same GPL-3.0-only
release. The APK uses the published Eye of Providence 0.1.8 Android arm64
archive, verified against the digest pinned in `android/build.sh`. Its
SDL3 runtime, C++ runtime and graphics library come from that archive.
The launcher icon is an original vector drawing.

The Windows, Tk and Android build routes reuse the public SBK template.
Support for multiple images comes from the GPL-3.0-only
[Beyblade VForce builder](https://github.com/thebabyhippo303/Beyblade-GC-Ember1.1-Template/commit/6148009).
For Harvest Moon the staging step also extracts the dependency named in
the two scene profiles. This keeps all three module placements available
to the linker, including when the emission runs in WSL.

## Code generation

The staged paired-single pass and image builder are adapted from the
[GPL-3.0-only GameCube template](https://github.com/thebabyhippo303/Beyblade-GC-Ember1.1-Template/commit/fc110cdae561d1a0d57dc04056b7f25b0de88d7e).
They compile a separate view of the generated sources. They leave the
original lift intact. Optional unstripped libraries contain game-derived
code and stay with the local build.
