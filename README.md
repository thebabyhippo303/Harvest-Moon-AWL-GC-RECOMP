<div align="center">

# Harvest Moon: A Wonderful Life

**Native static recompilation of *Harvest Moon: A Wonderful Life* (GameCube, USA rev 0 · `GYWEE9`)**

[![License: GPL-3.0-only](https://img.shields.io/badge/license-GPL--3.0--only-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Linux%20x86--64%20%7C%20Windows%2011%20x64%20%7C%20Android%20arm64-2f81f7.svg)](#quick-start)
[![Host: Kami-No-Shinden](https://img.shields.io/badge/host-Kami--No--Shinden%20dc3b262-8957e5.svg)](https://github.com/thebabyhippo303/Kami-No-Shinden)
[![Lifter: Nimbus Lifter](https://img.shields.io/badge/lifter-Nimbus%20Lifter%20Kit%2007-d29922.svg)](https://github.com/thebabyhippo303/Nimbus-Lifter)
[![Renderer: Eye of Providence](https://img.shields.io/badge/renderer-Eye%20of%20Providence%200.1.7-0e8a16.svg)](https://github.com/thebabyhippo303/eye-of-providence)
[![Single-Player](https://img.shields.io/badge/mode-single--player-lightgrey.svg)](#status)

<br>

<img src="docs/screenshots/farm-morning.png" alt="Harvest Moon: A Wonderful Life running natively outside the farmhouse at dawn" width="760">

*Outside at dawn on the first morning in Forget-Me-Not Valley — native PowerPC-to-C lift rendered directly through **Eye of Providence** (zero emulation, zero interpreter fallback).*

</div>

---

The Linux port is playable from boot through the opening and the first days on the farm; Windows 11 x64 (`c60a0a4` / `Kami 3a2ebd5`) loads diaries, plays outside, and saves/reloads `F5`/`F7` states (`0` FIFO bytes). Android arm64 builds are in testing (all three target the shared [**Kami-No-Shinden**](https://github.com/thebabyhippo303/Kami-No-Shinden) `3a2ebd5` host). Bring your own USA revision 0 disc (`GYWEE9`). See [`docs/STATUS.md`](docs/STATUS.md) for the exact per-platform test record.

A native static-recompilation port built with the TNRP method: the game's PowerPC code is lifted ahead of time to C (**Nimbus Lifter Kit 07**) and compiled to a native module; **Kami-No-Shinden** (`kami-gc` / `kami-gc.exe`) supplies guest RAM, Flipper device registers, timing/interrupts, pads, memory card, disc, and AX audio DSP work. Graphics go only through **Eye of Providence (EoP)**, the TNRP Vulkan renderer, opened as a Direct GX window session. There is no emulator and no interpreter anywhere in this tree, and no fallback path: an unlifted guest address, an unknown device register, or an unrecognised DSP command is a loud stop that names itself.

---

## Screenshots

### Windows 11 x64 — Shared `Kami-No-Shinden` (`c60a0a4` / `Kami 3a2ebd5` / EoP `0.1.7`)

<p align="center">
  <img src="docs/screenshots/windows-kami-farm.png" alt="Harvest Moon: A Wonderful Life running on Windows 11 x64 via kami-gc.exe outside the cabin at PM 01:52" width="560"><br>
  <em>Packaged <code>PLAY</code> run on Windows 11 x64 (<code>c60a0a4</code> / <code>Kami-No-Shinden 3a2ebd5</code> / EoP <code>0.1.7</code>): loaded the <code>13:18</code> diary, walked outside to the cabin &amp; puppy (<code>PM 01:52</code>), saved/reloaded state at field <code>5200</code> (<code>F5</code>/<code>F7</code>), and quit cleanly from the menu (<code>2,927,235</code> typed Direct GX draws, <code>0</code> FIFO bytes).</em>
</p>

<details>
<summary>Earlier Windows 11 x64 captures (<code>307f533</code> / EoP <code>0.1.7</code>, pre-Kami build)</summary>

<br>

| Windows Launcher (Tk) | Diary List (`13:18` & `12:47`) | Farmhouse Loaded (`PM 01:23`) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/windows-launcher.png" alt="Harvest Moon Windows 11 launcher with all 4 checks green" width="265"> | <img src="docs/screenshots/windows-diary.jpg" alt="Select a Diary to load on Windows 11" width="265"> | <img src="docs/screenshots/windows-farmhouse.jpg" alt="Loaded Diary 1 inside the farmhouse on Windows 11" width="265"> |
| All 4 setup rows ready (`GYWEE9.dll`) | Copy of Linux card: Diary 1 at `13:18`, Diary 2 at `12:47` | Moved inside the farmhouse after cold restart |

</details>

### Linux x86-64 — Farm & Valley Gallery

| | |
| :---: | :---: |
| ![Title screen: the logo over the valley, "New Game" and "Continue" below](docs/screenshots/title.png) <br> *Title screen over the valley (EoP `0.1.4`)* | ![The opening narration on the beach: "He wasn't unhappy."](docs/screenshots/opening-beach.png) <br> *Opening narration on the beach (EoP `0.1.4`)* |
| ![New Game: Takakura and the player at the fence by the grass field](docs/screenshots/farm.png) <br> *Takakura at the fence by the grass field (EoP `0.1.4`)* | ![Continue: "Select a Diary to Load", two diaries, Spring Day 1, 9:49 and 12:47](docs/screenshots/diary-list.png) <br> *Continue: two diaries on Memory Card Slot A (EoP `0.1.4`)* |
| ![The second diary loaded: the player in the farmhouse by the bed and the TV](docs/screenshots/farmhouse-continue.png) <br> *Diary 2 loaded inside the farmhouse (EoP `0.1.4`)* | ![Takakura and the player on a path by a log house](docs/screenshots/takakura-dialog.png) <br> *Takakura on the path (EoP `main` dev + TMEM)* |
| ![Takakura in the village](docs/screenshots/town-dialog.png) <br> *Takakura in the village (EoP `main` dev + TMEM)* | ![Takakura's tour: a neighbour at her door, a music note over her head](docs/screenshots/village.png) <br> *Village tour (EoP `main` dev + TMEM)* |
| ![The first morning in the farmhouse, with the HUD and the clock](docs/screenshots/first-morning.png) <br> *First morning HUD inside the farmhouse (EoP `main` dev + TMEM)* | ![Outside at dawn on the first morning, the puppy in its doghouse](docs/screenshots/farm-morning.png) <br> *Outside at dawn with the puppy (EoP `main` dev + TMEM)* |
| ![The barn: chalkboard, trough and the cow](docs/screenshots/barn.png) <br> *Barn interior with the cow (EoP `main` dev + `ffd4dc9`)* | ![The farmhouse TV: the News Hour drawn into the set's screen](docs/screenshots/tv-news.png) <br> *Farmhouse TV News Hour (EoP `main` dev + `ffd4dc9`)* |
| ![A building fades in a fine screen-door dissolve so the player shows through](docs/screenshots/see-through-fade.png) <br> *Screen-door see-through fade (EoP `main` dev + `ffd4dc9`)* | ![The Linux launcher with verified disc, controller menu selector and ready core](docs/screenshots/launcher-017.webp) <br> *Linux launcher with EoP `0.1.7` and Controller menu selector* |

*All Linux pictures are from the native port in the EoP window on the laptop, played live with the keyboard on 2026-12-18. First five (title, beach, fence, diary list, farmhouse) are from **Eye of Providence 0.1.4** (overlay readings on those shots are not a measurement). The next four (path, village, first morning, dawn) are from EoP `main` development builds with the TMEM fix, before `ffd4dc9`. The barn, TV, and see-through fade are from EoP `main` development builds with `ffd4dc9` (reverted on `main`, see [Changes made to Eye of Providence](#changes-made-to-eye-of-providence)).*

---

## Supply Your Own Disc

You need your own disc of the USA release, revision 0 (`GYWEE9`): a plain ISO, an NKit ISO, or the `.7z`/`.zip` archive it came in. Setup checks the game ID and the SHA-256 of its `main.dol`. Everything made from the disc (lifted C, compiled core, saves, renderer caches) is written to `../work/` next to this checkout and is never committed (see `.gitignore`).

## Quick Start

### Linux x86-64

Requirements: Vulkan driver (`libvulkan.so.1`, `libpng16`, `libfreetype`), Clang 20 (or clang), CMake, Ninja, Python 3, `git`, `curl`, `tar`, `patch`, `binutils` (`nm`), `sha256sum`, `python3-gi` + GTK 3 (launcher), and `7z` (archives).

```sh
sudo apt-get install build-essential git cmake ninja-build clang-20 python3 python3-gi \
  gir1.2-gtk-3.0 p7zip-full curl libvulkan1 libpng16-16t64 libfreetype6
```

```sh
# 1. Once: download Eye of Providence 0.1.7 (checksum pinned), fetch Kami-No-Shinden
#    (dc3b262), build kami-gc, unpack/check your disc, lift and compile the game (../work).
scripts/setup.sh "/path/to/your/Harvest Moon disc or archive"

# 2. Play via the graphical launcher...
scripts/launcher.sh
# ...or straight from the command line (host options pass through)
scripts/run.sh [DISC] [host options...]

# Optional: desktop entry with your disc's banner as icon
scripts/desktop.py [DIRECTORY]
```

The lift (Nimbus Lifter, pinned) produces one native core combining `main.dol` and the game's linked REL placements: `wlp1.rel` at the boot slot `0x8035CFA0` (`rel2_`) and scene slot `0x8097CE40` (`rel2b_`), and `wlp2.rel` at the scene slot (`rel3b_`). `scripts/run.sh` passes them via `--rel-image`. `wlp0.rel` (minigames) has not been linked by the game yet, so it is not lifted; entering a minigame will stop loudly and name its address.

To build Eye of Providence from source instead of downloading the release, run `EOP_FROM_SOURCE=1 scripts/setup.sh …` (`EOP_DIR=CHECKOUT` or `EOP_LIB=/path/to/libsagas_live_graphics.so` also supported). Source builds check out tag `v0.1.7`.

### Windows 11 x64

Install Python 3 with Tcl/Tk. From an extracted Windows package, double-click `PLAY.cmd` (or `app\scripts\launcher.cmd` from source). Choose the disc and click **Set up…** to build locally with LLVM-MinGW and the pinned public Nimbus Lifter, or place a core you built in `work\GYWEE9\core\GYWEE9.dll`. Use only a core you built or trust — the host loads it as native code.

### Android arm64

Targets Android 11+. Set `ANDROID_NDK` (NDK r29), `ANDROID_BUILD_TOOLS` (`35`), `ANDROID_JAR` (API 35 jar), and `JAVA_HOME` (JDK 17+):

```sh
android/build.sh
android/make_core.sh /path/to/your-disc.iso
```

Install `../work/android/hm-awl.apk`, copy your uncompressed disc image and `../work/GYWEE9/android-core/GYWEE9.so` to the device, select them in the launcher, and tap **PLAY**. Updates install in place to preserve saves; keep the signing files inside the Android work folder for future updates.

### Launcher

![The Linux launcher with disc, renderer, host and game ready](docs/screenshots/launcher.png)

- **SETUP:** four rows (`Disc`, `Renderer`, `Host`, `Game`). **Choose disc…** accepts ISO, NKit ISO, GCM, or archives (unpacked once into `../work/disc/`); cover art is read from your disc's banner.
- **Controller menu:** selects a single controller button to open the Eye of Providence menu (`Back + Start` always opens it too).
- **Quick states & saves:** `F5` saves state, `F7` reloads newest state (v2 states on `Kami 8694df3`+ preserve preloaded TMEM across cold restarts on both Linux and Windows; tied to the exact core build). Keep long-term farm progress in the **in-game diary** (`../work/saves/GYWEE9-A.raw`).
- **Diagnostics:** `launcher.py --check` prints readiness without opening a window.

## Controls

Eye of Providence keyboard defaults (rebindable in `F1 → Controls`; controllers work automatically as Player 1):

| Keyboard | GameCube / Host |
| :--- | :--- |
| Arrow keys | Control stick: walk |
| `X` / `Z` | `A` (talk, use, confirm) / `B` (cancel) |
| `C` / `S` / `D` | `X` / `Y` / `Z` |
| `Q` / `W` | `L` / `R` |
| `I` / `J` / `K` / `L` | C-stick |
| `T` / `F` / `G` / `H` | D-pad |
| `Return` | Start |
| `F5` / `F7` | Save state / Reload newest state |
| `F1` / `F3` / `F11` | Renderer menu / Performance overlay / Full screen |

- **Saving:** the diary by the bed saves to the memory card; **Continue** on the title screen loads it.
- **Sleeping:** the bedside menu naps to 6 PM before evening, or advances through the night to 7 AM.

## Status

**Playable from boot through the intro to the first days on the farm, natively.** Verified live in the EoP window on Linux (laptop): title screen, beach opening, farm tour, puppy naming, cow, Takakura's valley tour and neighbours, first morning in control, barn interior, river path/bridge, sleeping & bedside save, farmhouse TV, and see-through fade. Diary saves load back via Continue and in Dolphin (used as reference). AX audio plays (`~-18 dB` mean signal). Recorded routes replay to `26,000` video fields with no loud stop.

**Open or not yet verified:**
- The see-through fade and the colours of buildings and lit windows after 7 PM are right since EoP `0.1.22`. Up to `0.1.21` the fade is a coarse checkerboard and buildings can show other textures at night ([`docs/STATUS.md`](docs/STATUS.md)).
- Lift with Nimbus Lifter `66c75eb` or newer: cores lifted between `bd8f7e0` and `3afce85` stretch the bodies.
- Older version 1 states can scramble the clock digits after a fresh start.
  Load the diary through Continue and make a new F5 save. Version 2 retains
  preloaded texture memory. A farm save made on Linux at 2:03 PM restored
  the clock, dog and player on a fresh Linux process and on Windows 11.
- `wlp0.rel` (minigames) is not lifted yet.
- Occasional `StateConvert.cpp(827): Failed to set texture in GEOSetTexture()` message (not checked against reference).
- Minor boot-block word differences (OS thread context pointers, time words) and font archive mounted `0x80` bytes lower than reference.
- Route replays are exact only with a warm renderer shader cache.
- Original game is single-player; formal matched performance pass and listening to audio quality remain open.

See [`docs/STATUS.md`](docs/STATUS.md) for the exact record, addresses, and probes.

## Performance & Idle Skip

New builds use `-O3`, paired-single inlining and checked memory accesses.
Existing `-O2` cores are also accepted. On ELF targets the builder separates
cold fallback code. Set `HM_PSFAST=0` or `HM_SPLIT_COLD=0` to disable a
pass. Linux and Android can opt into experimental arena memory with
`HM_FASTMEM=1`. In handheld testing, frequent memory-mapped device
accesses made this path slower. Windows uses checked memory because the
fixed arena overlaps a reserved address range.

**Optional retrace wait.** Set `HM_RETRACE_WAIT=1` before starting a
desktop launcher or building the Android APK to enable the counter wait
at `0x8000AD14`. Kami verifies the instructions in the loaded game, then
checks the live counter and period at each event. This option is off by
default. It is independent of the scheduler idle loop.

The lift marks the entry to `SelectThread` at `0x801B6E7C`. Linux, Windows, and Android pass `0x801B6FC8:-21320` from `lift/idle.txt` to `kami-gc` — the inner run-queue check. After verifying the three instructions in memory, the host skips idle spins while the queue is empty and interrupts are enabled, rechecking queue and interrupts after every event. Loading a state clears the idle latch.

The host reuses the existing GX buffer for complete draws and keeps a scratch buffer for draws spanning flushes. Android shares one mapped copy of the core across `main.dol` and all three REL scene placements (`12,020 → 13` jump slots, `5,907 → 0` lifted-function slots on `arm64-v8a`). ### Android arm64 B2 Check (Retroid Pocket 5 · `psfast` + `-O3` + Cold Split, Checked Memory)

Matched live-driving `4,000 Hz` PMU comparison on the outdoor farm (locked `30.0 FPS` / `100%` speed, `Kami 66909d0`, zero ART `libsigchain` traps with fastmem disabled):

| Metric | Baseline A | B2 (`psfast` + `-O3` + Cold Split) | Delta |
| :--- | :---: | :---: | :---: |
| **CPU load / Max headroom** | `66%` / `152%` | `48%` / `209%` | **`+37.5%` headroom** |
| **Out-of-line runtime helpers (`SDLThread`)** | `14.86%` | `1.85%` | **`8.0×` lower** |

*Android fastmem is disabled by default because ART's `libsigchain` intercepts every `SIGSEGV` MMIO/EFB fault with `rt_sigprocmask`. Windows x64 and desktop also default to checked memory (`HM_FASTMEM=0`). An opt-in verified `--retrace-wait 0x8000AD14` path (`6731f6b`) targets the remaining `~13.8%` 30 FPS retrace spin loop.*

## Replay, Diagnostics & Environment Variables

Project scripts keep their `HM_*` environment variables unchanged:

- `HM_WORK`, `HM_DISC`, `HM_HOST`, `HM_CORE`, `HM_OPT` (default `O3`), `HM_IDLE`, `EOP_LIB`, `EOP_DIR`, `EOP_FROM_SOURCE`, `KAMI_HOST_DIR` (local `Kami-No-Shinden` override).

The shared **`kami-gc`** host binary (`Kami-No-Shinden`) uses **`KAMI_*`** diagnostic switches (replacing the pre-migration `HM_*` host flags):

| Flag / Switch | Purpose |
| :--- | :--- |
| `--rel-image ID:BASE:BSS:PREFIX` · `--rel-core ID:BASE:BSS:PATH` | Linked REL image or standalone REL core |
| `--idle ADDR:SDA` · `--frames N` · `--seconds N` · `--uncapped` | Idle skip, stop limits, uncapped pacing |
| `--save-dir DIR` · `--card-a FILE` · `--eop-dir DIR` · `--status-every N` | Saves, renderer directory, status interval |
| `KAMI_PAD_RECORD=FILE` · `KAMI_PAD_REPLAY=FILE` · `KAMI_PAD_SCRIPT=…` | Deterministic pad record/replay/script |
| `KAMI_DUMP_RAM=FILE` · `KAMI_WATCH_PC=ADDR,…` | Guest RAM dump on stop · slice PC watch |
| `KAMI_TRACE_{PAD,MC,ARAM,AI,IRQ,PIMASK,VI,FIN,IPL,FONT,VEC,SLICE,PERF}` | Hardware & overlay tracing |
| `KAMI_THREADS` · `KAMI_AUDIO_DUMP=FILE` · `KAMI_FRAME_LOG=FILE` | Thread list · audio dump · per-picture timing log |
| `KAMI_DET_SYNC=0` · `KAMI_EFB_PEEK=0` · `KAMI_PLACE=off` · `KAMI_HUGE{TEXT,RAM}=0` | Sync, depth peek, pinning, hugepage toggles |

> *Run `build/kami-gc --help` for the exact flag list shipped with the pinned `Kami-No-Shinden` commit.*

## Smoke Test & Source Gate

```sh
tests/smoke.sh ../work/ppc/native/*.so /path/to/disc.iso /path/to/libsagas_live_graphics.so 120
ctest --test-dir build --output-on-failure   # Hashi gc-dev + disc_table tests
scripts/gate.sh                               # EoP required, no emulator path, no game data
```

## Source Layout

| Path | Purpose |
| :--- | :--- |
| `scripts/kami.py` | Fetches & verifies pinned `Kami-No-Shinden` (`dc3b262`, supports `KAMI_HOST_DIR` & `--stage`) |
| `lift/` | Lift profiles (`main.dol` + three REL placements) and Direct GX descriptors |
| `launcher/launcher.py` | Graphical launcher (`--check` prints readiness without a window) |
| `scripts/{setup,run,launcher,desktop}.*` | Setup, command-line play, launcher, desktop entry |
| `scripts/{build_eop,build_host,make_core,build_all}.*` | Renderer, shared host, core lift |
| `scripts/{hmdisc,package_windows,gate}.*` | Disc check/import, Windows packaging, source gate |
| `android/` | Android arm64 launcher & core build scripts |
| `tests/` | Headless smoke test & launcher tests |
| `docs/STATUS.md` | Exact verification record and open items |

## Timeline (2026-12-18, CST)

- **T+0 (08:06)** — Repository initialized with GPL-3.0-only license.
- **T+1h12m** — Port scaffold, `GYWEE9` disc check, and Direct GX profile.
- **T+1h26m** — First boot; AX DSP recognized; `wlp1.rel` linked at `0x8035CFA0`.
- **T+1h53m** — Title screen natively.
- **T+2h14m** — Beach opening and farm.
- **T+2h18m** — `wlp1.rel` second placement at `0x8097CE40` lifted.
- **T+3h15m** — Font text fixed via TMEM preload modeling (EoP `8d5b4ef`).
- **T+3h27m** — `wlp2.rel` at scene slot; clean title screen.
- **T+3h52m–3h56m** — Cow, tour, neighbours (EoP `09f3cde`), and first morning in control.
- **T+4h12m–5h10m** — Save/load working and verified in Dolphin.
- **T+6h02m–6h50m** — Barn, valley, sleeping/bedtime save, FST/arena/boot-block alignment, TV news.
- **T+7h27m–11h04m** — Dusk field artifact bisected to `ffd4dc9` (reverted); EoP `0.1.4` released and launcher-verified.
- **2026-12-20** — Multi-REL Windows x64 + Android arm64 builders landed; desktop and Android migrated to shared **`Kami-No-Shinden` `dc3b262`** (`c60a0a4`).

## Changes Made to Eye of Providence

All renderer changes were committed upstream in [Eye of Providence](https://github.com/thebabyhippo303/eye-of-providence):

- **`8d5b4ef` & `09f3cde` (released in `0.1.4`):** 1 MiB TMEM preload modeling so streamed font rows render cleanly instead of reading overwritten RAM.
- **`b6b670d` (released in `0.1.4`):** NaN light attenuation fix (`0/0` when all light terms are zero).
- **`d788f3f` & `ea28048` (released in `0.1.22`):** a texture coordinate counts in the texels its scale register says (the see-through fade's `16×16` mask at `640×448`), and preloaded textures: a map follows its texture-memory registers, and a draw keeps the texels it was made with (building and window colours at night).

Setup uses **Eye of Providence `0.1.7`** on desktop.

## License and Provenance

This repository is **GPL-3.0-only** ([`LICENSE`](LICENSE)). `Kami-No-Shinden`, vendored Hashi components, and the DejaVu-derived IPL font generator carry their respective licenses in the pinned `Kami-No-Shinden` archive. Nimbus Lifter (pinned Kit 07 commit), Eye of Providence (`0.1.7`), and the game disc are not bundled. No emulator code is used. Exact revisions and digests are in [`PROVENANCE.md`](PROVENANCE.md).
