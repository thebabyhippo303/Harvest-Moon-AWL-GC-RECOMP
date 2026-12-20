# Harvest Moon: A Wonderful Life · GameCube

The Linux port is playable. Windows x64 and Android arm64 builds are in
testing. This is a single-player port of the USA revision 0 disc. Bring
your own copy of the game. The [test record](docs/STATUS.md) distinguishes
what has run on each platform.

A native static-recompilation port of **Harvest Moon: A Wonderful Life**
(GameCube, `GYWEE9`, USA, revision 0) built with the TNRP method: the game's
PowerPC code is lifted ahead of time to C (**Nimbus Lifter Kit 07**) and
compiled to a native module, and a fresh host supplies guest RAM, the
Flipper device registers, timing/interrupts, pads, memory card, disc and
the audio DSP's work. Graphics go only through **Eye of Providence (EoP)**,
the TNRP Vulkan renderer, opened as a GX window session. There is no
emulator and no interpreter anywhere in this tree, and no fallback path:
an unlifted guest address, an unknown device register or an unrecognised
DSP command is a loud stop that names itself.

## Farm and valley gameplay

| | |
|---|---|
| ![Title screen: the logo over the valley, "New Game" and "Continue" below](docs/screenshots/title.png) | ![The opening narration on the beach: "He wasn't unhappy."](docs/screenshots/opening-beach.png) |
| ![New Game: Takakura and the player at the fence by the grass field: "This land you see here..."](docs/screenshots/farm.png) | ![Continue: "Select a Diary to Load", two diaries, Spring Day 1, 9:49 and 12:47](docs/screenshots/diary-list.png) |
| ![The second diary loaded: the player in the farmhouse by the bed and the TV](docs/screenshots/farmhouse-continue.png) | ![Takakura and the player on a path by a log house: "Your dad and I shared the same dream, you know."](docs/screenshots/takakura-dialog.png) |
| ![Takakura in the village: "That's about it... Oh yeah! You"](docs/screenshots/town-dialog.png) | ![Takakura's tour: a neighbour at her door, a music note over her head](docs/screenshots/village.png) |
| ![The first morning in the farmhouse, with the HUD and the clock](docs/screenshots/first-morning.png) | ![Outside at dawn on the first morning, the puppy in its doghouse](docs/screenshots/farm-morning.png) |
| ![The barn: chalkboard, trough and the cow](docs/screenshots/barn.png) | ![The farmhouse TV: the News Hour drawn into the set's screen](docs/screenshots/tv-news.png) |
| ![A building fades in a fine screen-door dissolve so the player shows through](docs/screenshots/see-through-fade.png) | |

All pictures are from the native port in the EoP window on Linux (the
laptop), played live with the keyboard on 2026-12-18. Which renderer each
came from:

- The first five (title, beach, Takakura at the fence, diary list,
  farmhouse) are from **Eye of Providence 0.1.4**, the release used for that
  launcher run. The performance overlay (F3) was on;
  its readings are not a measurement.
- Takakura on the path, the village, the first morning and outside at dawn
  are from development builds of EoP `main` with the TMEM fix, before
  `ffd4dc9`.
- The barn, the TV and the see-through fade are from development builds of
  EoP `main` with `ffd4dc9`. With 0.1.4 the fade is still the coarse
  checker; see "Changes made to Eye of Providence".

## Launcher

![The Linux launcher with a verified disc, controller menu selector and ready core](docs/screenshots/launcher-017.webp)

**PLAY** starts the game. **Controller menu** selects a button for the
Eye of Providence menu. Back + Start also opens the menu. On the keyboard
press F5 to save the current state and F7 to reload the newest one. Keep
your farm progress in the in-game diary. A state depends on the exact
core that produced it, while the diary is stored on the memory card.

## Supply your own disc

You need your own disc of the USA release, revision 0 (`GYWEE9`): a plain
ISO, an NKit ISO, or the 7z/zip archive it came in. Setup checks the game ID
and the SHA-256 of its `main.dol`. Everything made from the disc (the lifted
C, the compiled core, saves, renderer caches) is written to `../work` next to
this checkout and is never committed (see `.gitignore`).

## Windows x64

Install Python 3 with Tcl/Tk. From the extracted package, open
`PLAY.cmd`. From source, use `scripts\launcher.cmd`. Choose the disc,
then click **Set up**. The Windows build uses LLVM-MinGW and the pinned
public Nimbus Lifter to generate a DLL locally. Plain ISO files require
no archive extractor. For a supplied build, place the matching
`GYWEE9.dll` in `work/GYWEE9/core` next to the package's `app` directory.
Use only a core you built or trust. The host loads it as native code.

## Android arm64

The launcher targets Android 11 or newer. To build it on Linux, set
`ANDROID_NDK` to NDK r29, `ANDROID_BUILD_TOOLS` to build-tools 35,
`ANDROID_JAR` to the API 35 platform jar and `JAVA_HOME` to a JDK 17+
installation. Run these commands in the checkout.

```sh
android/build.sh
android/make_core.sh /path/to/your-disc.iso
```

Install `../work/android/hm-awl.apk`. Copy your disc image and
`../work/GYWEE9/android-core/GYWEE9.so` to the handheld. Use **Choose disc**
and **Choose core** in the launcher. Choose an uncompressed disc image
on the device. The launcher retains access to the disc, copies the
selected library into app storage, and keeps saves in the app's data.
Install updates in place to keep them. If you build the APK yourself,
retain the signing files in the Android work folder for future updates.

## Linux requirements

- Linux x86-64 with a Vulkan driver (the renderer needs `libvulkan.so.1`,
  `libpng16` and `libfreetype`; see EoP's `REQUIREMENTS.txt`).
- Clang 20 (or clang), CMake, Ninja, Python 3, git, curl, tar, patch,
  binutils (`nm`), `sha256sum`.
- For the launcher window: `python3-gi` with GTK 3. For archives: `7z`.

On Ubuntu:

```sh
sudo apt-get install build-essential git cmake ninja-build clang-20 python3 python3-gi \
  gir1.2-gtk-3.0 p7zip-full curl libvulkan1 libpng16-16t64 libfreetype6
```

## Linux quick start

```sh
# 1. Once: download Eye of Providence 0.1.7 (checksum pinned), build the host,
#    unpack and check your disc, lift and compile the game (all into ../work).
scripts/setup.sh "/path/to/your/Harvest Moon disc or archive"

# 2. Play: the graphical launcher ...
scripts/launcher.sh
#    ... or straight from the command line (host options pass through)
scripts/run.sh [DISC] [host options...]

# optional: a "Play Harvest Moon: A Wonderful Life" desktop entry with your
# disc's banner as icon (default folder ~/.local/share/applications)
scripts/desktop.py [DIRECTORY]
```

The lift (Nimbus Lifter, pinned) makes one native core: `main.dol` plus the
game's REL modules built into the same `.so`. The game loads its modules at
more than one address, so a module is lifted once per address it is linked
at: `wlp1.rel` at the boot slot `0x8035CFA0` (`rel2_`) and at the scene slot
`0x8097CE40` (`rel2b_`), and `wlp2.rel` at the scene slot (`rel3b_`).
`scripts/run.sh` hands those to the host with `--rel-image`. `wlp0.rel` (the
minigames) has not been linked by the game yet, so it is not lifted: when a
minigame first starts, the host will stop and name its address. The first
lift took 11 minutes on the gaming desktop.

To build Eye of Providence from source instead of downloading the release,
run `EOP_FROM_SOURCE=1 scripts/setup.sh …` (see its `BUILD.md`; about half an
hour). `EOP_DIR=CHECKOUT` uses a checkout you already built, and
`EOP_LIB=/path/to/libsagas_live_graphics.so` a library you already have.
The source build checks out the same tag as the release (`v0.1.7`).

### Launcher

![The launcher: disc, renderer, host and game ready; internal resolution, full screen, vertical sync, overlay and volume](docs/screenshots/launcher.png)

The SETUP card shows four rows: Disc, Renderer, Host and Game, each ready
or missing. **Choose disc…** takes an ISO, NKit ISO, GCM or an archive
(unpacked once into `../work/disc`); the cover is your disc's own banner.
**Set up…** runs `scripts/setup.sh` with a live log. **PLAY** is enabled
when all four rows are ready and starts `scripts/run.sh` with the settings
on the right: internal resolution 1x to 6x (default 2x), full screen,
vertical sync, the performance overlay (F3) and volume. These are Eye of
Providence settings: the launcher writes them to the renderer's files in
`../work/eop/user` before each start, and the in-game **F1** menu changes the
same files. **Controls** lists the keys, **Saves folder** opens
`../work/saves`, **About** links this repository. If the game stops, the
launcher shows the last lines of its log (kept in `../work/logs`).
`launcher.py --check` prints the same four rows without a window.

## Controls

These are Eye of Providence's keyboard defaults; they can be rebound in
F1 → Controls.

| Keyboard | GameCube |
|---|---|
| Arrow keys | Control stick: walk |
| `X` | A: talk, use, confirm |
| `Z` | B: cancel |
| `C` / `S` | X / Y |
| `D` | Z |
| `Q` / `W` | L / R |
| `Return` | Start |
| `I` / `J` / `K` / `L` | C-stick |
| `T` / `F` / `G` / `H` | D-pad |
| `F1` / `F3` / `F11` | Renderer menu / performance overlay / full screen |

A controller works as player 1 (through the renderer's SDL3 input).

- **Saving:** the diary by the bed saves to the memory card
  (`../work/saves/GYWEE9-A.raw`). Continue on the title screen loads it.
- **Sleeping:** the bedside menu. A sleep before evening is a nap to 6 PM;
  sleeping on runs the night through to 7 AM.

## Status

**Playable from boot through the intro to the first days on the farm,
natively.** Verified live in the EoP window on Linux (laptop): the title
screen, the opening on the beach, the farm tour, the puppy and its naming,
the cow, Takakura's tour of the valley and the neighbours, the first
morning in control (walking, doors, outside at dawn), the barn interior,
the river path and the bridge, sleeping (nap, the night, the bedside save),
the farmhouse TV, the see-through fade. The diary saves to the memory card
and Continue loads it back; the same card image loads in Dolphin, used as
the reference. The intro matches the reference scene by scene. AX sound
plays (measured as signal into the stream, about -18 dB mean). Recorded
routes from boot replay to 26,000 video fields with no stop.

With the released Eye of Providence 0.1.4, started from the launcher on the
laptop: `launcher.py --check` shows all four rows ready, PLAY starts the
game, the boot logos wait for Start, and the opening narration, the title
menu, the diary list and Takakura's dialog on the farm read cleanly;
loading a diary puts the player in the farmhouse. With 0.1.3 all of this
text was garbled.

Open or not yet verified:

- The see-through fade is a coarse 40-pixel checker with Eye of
  Providence 0.1.4. `ffd4dc9` fixed it but put colour garbage over the
  village's fenced field from about 7 PM, so it is not in 0.1.4. See
  "Changes made to Eye of Providence".
- The village field at dusk has not been looked at with 0.1.4. It is
  expected to be clean (it was with 0.1.3 and with EoP `main` without
  `ffd4dc9`).
- `wlp0.rel` (the minigames) is not lifted yet.
- The game prints `StateConvert.cpp(827): Failed to set texture in
  GEOSetTexture()` now and then; whether it does so on the reference is
  not known.
- A few boot-block words still differ from the reference (the OS thread
  context pointers, time words); the font archive mounts 0x80 bytes lower
  than on the reference.
- Route replays are exact only with a warm renderer shader cache.
- The original game is single-player. The remaining checks include the performance
  pass. Nobody has listened to the audio for quality.

`docs/STATUS.md` has the exact record, with the addresses and probes.

## Performance

The lift marks the entry to `SelectThread` at `0x801B6E7C`. The Linux,
Windows and Android launchers pass `0x801B6FC8:-21320` from
`lift/idle.txt` to the host. This is the inner run-queue check. The host
checks the three instructions in memory before it enables the shortcut.
It can then advance to the next scheduled event while the queue is empty
and interrupts are enabled. It rechecks the queue and interrupt sources
after each event. Loading a state clears the idle latch.

The host uses the existing GX buffer for complete draws and keeps a
scratch buffer for draws that span flushes. Android shares one mapping
of the core across the main executable and the three scene placements.
A matched gameplay performance comparison is still pending.

## Replay and diagnostics

Run options (`build/hm-gc --help`): `--rel-image ID:BASE:BSS:PREFIX` (a REL
module lifted into the main core), `--rel-core ID:BASE:BSS:PATH` (a REL
module's core in its own file), `--idle ADDR:SDA`, `--frames N`,
`--seconds N`, `--uncapped`, `--status-every N`,
`--trace-{mmio,spr,di,si,dsp,exi} N`, `--save-dir DIR`, `--card-a FILE`,
`--eop-dir DIR`. `scripts/run.sh` passes any of them through. `--frames`
and `--seconds` only stop a run; only `--uncapped` lifts the real-speed
pacing.

The pad of channel 1 can be recorded and replayed by video field:
`HM_PAD_RECORD=FILE` writes `FIELD BUTTONS X Y` lines on each change,
`HM_PAD_REPLAY=FILE` plays them back and then hands the pad back to live
input, and `HM_PAD_SCRIPT="FIELD:BUTTONS:FIELDS,..."` holds buttons (hex)
for headless runs. A run is deterministic, so a recorded route replays
exactly while the renderer's shader cache is warm; give each replay its own
empty `--save-dir`.

Other switches, all read by `host/gc_host.cpp`:

| Switch | What |
|---|---|
| `HM_DUMP_RAM=FILE` | Guest RAM at any stop (loud stop, frame limit, window closed) |
| `HM_WATCH_PC=ADDR,...` | Print `pc`, `lr`, `r3`-`r5` when a CPU slice starts at one of these guest addresses (hex) |
| `HM_TRACE_PAD` · `HM_TRACE_MC` | Pad reads and changes · memory-card commands |
| `HM_TRACE_ARAM=N` | The first N ARAM DMAs |
| `HM_TRACE_AI` · `HM_TRACE_IRQ` · `HM_TRACE_PIMASK` | Audio interface control · interrupts · PI mask changes |
| `HM_TRACE_VI=LO:HI` · `HM_TRACE_FIN=LO:HI` | Every VI register access · the GPU sync state, per field in that range |
| `HM_TRACE_IPL` · `HM_TRACE_FONT` | IPL/RTC commands · IPL font reads |
| `HM_TRACE_VEC` · `HM_TRACE_SLICE` | Exception vector stubs · each CPU slice |
| `HM_TRACE_PERF` | The overlay's numbers once a second |
| `HM_THREADS` | The SDK thread list at exit |
| `HM_AUDIO_DUMP=FILE` | Every audio block pushed to the renderer |
| `HM_FRAME_LOG=FILE` | One line per game picture, for frame-time statistics |
| `HM_DET_SYNC=0` | GPU draw-done / token interrupts when the renderer reports them (replays no longer exact) |
| `HM_EFB_PEEK=0` | EFB depth peeks answer 0 instead of the renderer's depth |
| `HM_PLACE=off` · `HM_HUGETEXT=0` · `HM_HUGERAM=0` | No thread placement · no 2 MiB pages for the core's code · for guest RAM |

The scripts read `HM_WORK` (the work folder), `HM_DISC`, `HM_CORE`,
`HM_OPT` (the core's optimisation, default `O2`), `EOP_LIB`, `EOP_DIR` and
`EOP_FROM_SOURCE`.

## Smoke test

```sh
tests/smoke.sh ../work/ppc/native/*.so /path/to/disc.iso /path/to/libsagas_live_graphics.so 120
ctest --test-dir build --output-on-failure   # Hashi gc-dev contract test
scripts/gate.sh                               # source rules (EoP required, no emulator path, no game data)
```

`tests/smoke.sh` boots the core headless (under `xvfb-run` without a
display) for the given number of fields, with the three REL images
`run.sh` passes, and fails on any loud stop. It passes 300 fields on the
0.1.4 release.

## Source layout

| Path | What |
|---|---|
| `host/gc_host.cpp` | The host: DOL/disc loader, Flipper device model (CP/PE/VI/PI/MI/DSP+ARAM+AI/DI/SI/EXI/GP), timing and interrupts, EoP session (Direct GX records, audio, pads, overlay numbers), memory card, IPL RTC/SRAM/font, REL core switching |
| `host/gc_ax.cpp` | The AX DSP microcode's frame work: command lists, voice decode, resampling, mixing, AI-DMA output |
| `host/gc_disc.cpp` | Disc reading, the boot block and the FST placement |
| `host/cpu_abi.h` · `host/gx_abi.h` | The lifted module's ABI · the EoP Direct GX ABI declarations |
| `host/ipl_font_ansi.inc` | The IPL ROM font, made from DejaVu Sans by `scripts/make_ipl_font.py` |
| `lift/` | Lift profiles: the main one (with the REL images), one per REL placement, and the Direct GX descriptors |
| `launcher/launcher.py` | The GTK launcher (`--check` prints what is ready without a window) |
| `scripts/setup.sh` · `run.sh` · `launcher.sh` · `desktop.py` | One-time setup, command-line play, the launcher, a desktop entry |
| `scripts/build_eop.sh` · `build_host.sh` · `make_core.sh` · `build_all.sh` | The renderer (release download or source build), the host, the lift, host plus lift |
| `scripts/hmdisc.py` | Disc check, archive import, banner |
| `scripts/gate.sh` | Source gate: EoP required, no emulator path, no game data |
| `tests/smoke.sh` | Headless smoke run |
| `third_party/hashi/` | Vendored Hashi components (GPL-3.0): `gc-dev` (DTK, memory card, SRAM) and `gc-cheats` |
| `third_party/fonts/` | The DejaVu font license |
| `docs/STATUS.md` | What is verified, what is open |

## Timeline

Times from this repository's history (CST, 2026-12-18), from the first
commit (08:06).

- **T+0 (08:06)**: The repository, with its license.
- **T+1h12m**: The host, scripts, launcher and tests from the Super Mario
  Sunshine port, renamed; the `GYWEE9` disc check; the Direct GX profile.
- **T+1h26m**: First boot. The disc check reads the disc magic word (the
  maker code `E9` is not digits); the DSP program is AX; `wlp1.rel` links
  at `0x8035CFA0` and is lifted there.
- **T+1h53m**: The title screen, natively.
- **T+2h14m**: The opening on the beach and the farm.
- **T+2h18m**: The game moves `wlp1.rel` to `0x8097CE40`: one core per
  address the game links it at. A recorded route from boot to that point.
- **T+3h15m**: The text fixed: the font lives in TMEM (EoP `8d5b4ef`).
- **T+3h27m**: `wlp2.rel` at the scene slot; the title is clean; route 2.
- **T+3h52m**: Past `wlp2`: the cow, the tour, the neighbours (EoP
  `09f3cde`).
- **T+3h56m**: The first morning on the farm, in control.
- **T+4h12m**: Saving and loading work.
- **T+5h01m**: The see-through fade fixed (EoP `ffd4dc9`).
- **T+5h10m**: Our memory-card image loads in the reference.
- **T+6h02m**: The barn interior and the valley paths; sleeping, the
  bedtime save and the night.
- **T+6h22m**: The FST and the arena top placed as this disc's apploader
  leaves them.
- **T+6h39m**: The intro matches the reference scene by scene.
- **T+6h44m**: The boot block and ARAM size as on the reference.
- **T+6h50m**: The TV news; the bedtime save loads.
- **T+7h27m**: Colour garbage over the village field at dusk, bisected to
  EoP `ffd4dc9` and narrowed to one draw (T+7h40m); `ffd4dc9` held from any
  release.
- **T+10h58m (19:04)**: Eye of Providence 0.1.4 released with `8d5b4ef`,
  `09f3cde` and `b6b670d`, without `ffd4dc9` (reverted on EoP `main` as
  `2ed54ae`). The scripts pin it.
- **T+11h00m to T+11h04m**: Played from the launcher with 0.1.4: the
  opening narration, the title menu, the diary list, loading into the
  farmhouse and Takakura's dialog on the farm all read cleanly.

## Changes made to Eye of Providence

Eye of Providence belongs to the same owner. Each change was made in the
renderer's own repository; none is carried here as a patch. Three are in
the **0.1.4** release; the fourth, `ffd4dc9`, was reverted on EoP `main`
(`2ed54ae`) and is not released. EoP's 69 tests pass on 0.1.4, and its
bundled trial scene renders pixel-identical to 0.1.3.

- **`8d5b4ef` and `09f3cde`: TMEM preloads.** The game preloads its font
  into TMEM at boot and reuses that RAM; later it streams font rows into
  TMEM in 16 KiB pieces. EoP read textures from RAM at draw time, so the
  text was garbled and dialog boxes black. EoP now models TMEM (1 MiB)
  filled by the preload commands, and a map bound from TMEM reads its bytes
  from there. Released in 0.1.4.
- **`b6b670d`: NaN light attenuation.** A light with all-zero terms gave
  0/0 attenuation and blacked the whole lit colour (found in Super Mario
  Sunshine). Released in 0.1.4.
- **`ffd4dc9`: hand-set texcoord scale. Reverted on `main` (`2ed54ae`), not
  released.** TEV
  sampling now honours a texture coordinate scale set by hand. It fixes the
  see-through fade on the farm (a 16x16 mask with scale 640x448), but breaks
  the village field at dusk: one draw samples a 320x224 EFB copy
  (`00AB97E0`) through texcoord 0 while texcoord 0's scale register still
  says 512x512, a leftover scale, so the copy is sampled far outside its own
  coordinates. It stays out until its rule is right.

Setup uses **Eye of Providence 0.1.7** for Linux. The older 0.1.4
launcher run established the text fix and showed a coarse checker during
the see-through fade. See [the test record](docs/STATUS.md) for the scenes
and the renderer versions used in each run.

## License and provenance

The host, scripts, launcher and documents are **GPL-3.0-only** (`LICENSE`).
The vendored Hashi components are GPL-3.0, as upstream Hashi now is
(`third_party/hashi/LICENSE`); the IPL font is drawn from DejaVu Sans
(`third_party/fonts/DejaVu-LICENSE`). Nimbus Lifter (pinned Kit 07 commit),
Eye of Providence (0.1.7 release) and the game disc are not bundled and stay
under their own terms. No emulator code is used. Exact revisions, digests and
borrowed components are in `PROVENANCE.md`.
