# Status — 2026-12-18 (bring-up, live)

## Done

- **Disc intake:** `GYWEE9`, disc 0, revision 0; `main.dol` SHA-256
  `4f2fea4d…b919`, 3,060,224 bytes; text at `0x80003100` (`0x25C0`) and
  `0x80005980` (`0x238400`), BSS `0x802E8E00` (`0x641A0`), entry
  `0x80003154`. 1,660 files: three REL modules (`wlp0.rel` 310,164 bytes,
  `wlp1.rel` 433,296, `wlp2.rel` 239,180), 24 `.adp` music streams, DSP sound
  banks (`.arc`, `.samp`, `.idsp`), THP movies, and a leftover `test/` tree
  with the developers' CVS folders.
- **SDK:** Dolphin SDK `0x2301` (2003): GX built Jul 23 2003, OS Jul 23 2003,
  DVD Sep 16 2003; THP Aug 27 2002. No AX or JAudio library name in the
  program: the DSP program is identified when the game uploads it.
- **Names:** no symbol map ships. decomp-toolkit found 11,998 functions;
  the Nimbus Lifter's `sig_name.py` named the SDK's by code signature
  against Super Mario Sunshine (CC0 decomp map) and the Sagas reference
  (285 by analysis, 307 by signature, 57 by call graph, 62 by anchored
  similarity).
- **Direct GX profile** (`lift/dgx.json`): `GXBegin` was not named (its code
  differs between SDK years); it was found in the GX library as the only
  function with the write-gather `stb` + `sth -0x8000` pair of a draw header
  (`0x801CE2CC`, `0xD0` bytes, count in `r30`, `sth` at `+0xAC`: the Sagas
  layout). `dgx_game.py` against Sagas: `GXBegin_sth` `801CE378`, `__GXData`
  at `r2 - 24392`, GX library `801CB1C4..801D3338`.
- **Host:** from the Super Mario Sunshine port (`hm-gc`).
- **REL modules** (headers, version 3): `wlp0.rel` = module 1 (22 sections,
  text `0x2EF18` bytes, BSS `0x4144`, imports modules 3, 1, 0), `wlp1.rel` =
  module 2 (text `0x46154`, BSS `0x4AF4`, imports 3, 2, 0), `wlp2.rel` =
  module 3 (text `0x21880`, BSS `0x304`, imports the main program only). So
  `wlp2` is a shared base loaded with `wlp0` or `wlp1`, which import from it;
  those two may take turns at one address, as Beyblade's menu and battle
  modules do.

## First boot (Linux, live)

- Core `GYWEE9.so` (Nimbus Lifter `c88fc71`, `-O2`): 12,191 functions, 230
  compile units, 11 minutes on the gaming desktop.
- `hm-gc` took the disc for a bare DOL: the disc check wanted the id's last two
  characters to be digits; they are the maker code (Natsume `E9`). It now reads
  the disc magic word at `0x1C`.
- Then: the DSP program is **AX** (`fnv 22f550c4a656ede8`, the host's AX path),
  and within 25 ms the game links **`wlp1.rel` (module 2) at `0x8035CFA0`**, BSS
  `0x803C6C40` (read from guest RAM at the stop). Only module 2 was linked then.
- `wlp1` imports from `wlp2` (module 3), which links later: the lifter needs its
  address to resolve those calls (`unresolved REL import 3`). Provisional base
  `0x803CB740` (the first 32-byte boundary after `wlp1`'s BSS); the host names
  the real one if it differs.

## Title screen (Linux, live)

- Core with `wlp1` as an image (`rel2_`, 1,355 functions; `wlp2` imported at the
  provisional `0x803CB740`): the game runs 150 guest seconds (8,905 fields)
  with no stop and reaches its **title screen** (`docs/screenshots/title.png`),
  drawn through Eye of Providence; AX runs; the game reads depth through the EFB
  (159 peeks answered from the renderer's depth).
- Faults seen: the menu text under the logo is garbled; a pink striped patch in
  the top-right corner.
- **The text** (title menu garbled, dialog text as black boxes): the font is
  `font.tpl` image 0, I4 1008x648, drawn from `0x8100E060` (renderer probe:
  one quad per glyph, texture matrix picks the 23-pixel cell, TEXC x RASC,
  alpha TEXA x RASA). The atlas is intact in guest RAM at fields 300 and 900;
  between fields 900 and 1,100 it is overwritten: the game reads `title.tpl`
  (0x55520 bytes to `0x81048AA0`) and `map1-doorcol.oqt` (to `0x8100E7E0`)
  into that memory, and heap bookkeeping appears there. `font.tpl` itself never
  arrives by a disc read (DI trace, first 1,100 fields), so it comes another
  way. ARAM (`HM_TRACE_ARAM`) does not put it there either; the game itself
  streams ARAM data over that area at field 1,029 (`pc 801c1f58`, 0x1000-byte
  pieces to `0x81021EC0`..). Disc reads are sound (`--trace-di`: command
  length = DMA length in all 382 reads). Not a renderer fault: decode,
  palettes, deferral and GPU decode were ruled out. Open: where the font comes
  from and why the game draws text from memory it has reused.

## In-game (Linux, live)

- Start, the menu's second choice, then A through the dialogs: the opening
  scene on a beach (`docs/screenshots/opening-beach.png`), then **the farm**:
  the player and Takakura at the fence by the grass field, water trough and
  buildings (`docs/screenshots/farm.png`), all drawn through Eye of
  Providence, no stop. `wlp2` and `wlp0` have not linked yet. Sound plays
  (AX; about -18 dB mean into the stream's sink).
- 340 guest seconds in (after the puppy scene) the game **unloads `wlp1` and
  links it again at `0x8097CE40`** (BSS `0x809E6AE0`): it loads the module
  wherever its heap has room. The host now keeps one core per address and
  runs the one lifted for where the module is; the lift adds that placement
  (`rel2b_`). If the game keeps finding new addresses, the module's placement
  has to be made deterministic instead.
- A recorded route (`HM_PAD_RECORD`, 140 input changes) from boot to that
  point, kept in the work folder, so each new core is checked by replay.
- With `wlp1` lifted at both addresses (core `c41bf405…`), the route replays
  through the move and on to 434 guest seconds (26,000 fields, uncapped) with
  no stop; at the end only module 2 (`wlp1`, at `0x8097CE40`) is linked.

## Text fixed (TMEM preloads)

- The font (`font.tpl` image 0, I4 1008x648) is preloaded into TMEM at boot
  (`GXPreLoadEntireTexture`) and its RAM reused before the title screen; the
  game draws text from TMEM. Confirmed against the reference: guest RAM at the
  moment the font archive is mounted (frame 1013) shows the same reuse there.
- Eye of Providence did not model TMEM preloads and read the texture from RAM
  at draw time: garbled menus, black boxes. Fixed in Eye of Providence
  `8d5b4ef` (a preloaded map reads the bytes of its load). Text now reads
  correctly (`docs/screenshots/takakura-dialog.png`). Needs an Eye of
  Providence build with that commit (0.1.3 does not have it).
- The title's pink patch was the same stale memory: with the fix the title is
  clean (`docs/screenshots/title.png`). The puppy choice and the naming screen
  work (the puppy is called Nimbus).
- After the naming the game links **`wlp2` (module 3) at the scene slot
  `0x8097CE40`** (BSS `0x809B74A0`, read from guest RAM: base + the file size
  rounded to 32 bytes). Route 2 (`HM_PAD_RECORD`, 376 input changes, the title
  menu's first choice, Pointy Ears, "Nimbus") runs from boot to that link.


## Past wlp2 (Linux, live)

- Core `09506c10…` with `wlp2` at the scene slot (`rel3b_`, 889 functions):
  route 2 replays through the `wlp2` link to 26,000 fields (uncapped) with
  no stop; then live play: the cow (named Sunny), Takakura's tour of the
  valley and the neighbours (`docs/screenshots/town-dialog.png`,
  `docs/screenshots/village.png`).
- Later the game streams the font into TMEM in 16 KiB pieces (the rows it
  needs, at the font's TMEM offset); the first snapshot fix could not serve
  that and the renderer stopped. Eye of Providence `09f3cde` models TMEM
  itself (1 MiB); its 69 tests pass with today's three commits.
- Then "A few days later...": **the first morning, in control**: the
  farmhouse with the HUD and clock (`docs/screenshots/first-morning.png`),
  walking (the camera follows), the door, outside at dawn with the puppy in its
  doghouse (`docs/screenshots/farm-morning.png`). No stop from boot to here.
- The barn interior (a `wlp2` scene: chalkboard, trough, the cow) loads and
  draws (`docs/screenshots/barn.png`); off the farm: the river path, the bridge,
  villagers walking about. Still no stop.
- Sleeping: the bedside menu saves to the card at bedtime (diary 2 written),
  a sleep before evening is a nap to 6 PM, and sleeping on runs the clock
  through the night to 7 AM with the room's lighting following the hour.
- The farmhouse TV: the News Hour (newscaster, aerial picture, topics)
  drawn into the set's screen (`docs/screenshots/tv-news.png`); loading the
  bedtime save (diary 2) works.

## The see-through fade (fixed)

- When a building stands between the camera and the player the game fades it
  with a screen-door dissolve: four 16x16 I4 masks (dots, checker, denser
  grids) on texcoord 1, projected from position onto the screen, with the
  coordinate's scale register set by hand to 640x448, so the mask repeats
  every 16 pixels. Eye of Providence ignored a hand-set coordinate scale
  outside indirect texturing and stretched the mask once over the screen
  (40-pixel blocks). Fixed in Eye of Providence `ffd4dc9`: the building now
  fades finely and the player shows through
  (`docs/screenshots/see-through-fade.png`). Found by elimination (the
  indirect offsets, the VI timing and frame pacing ruled out) and the
  renderer's texture dump.
- The game's sea (the opening beach) also depends on its indirect stage: with
  the offsets forced to zero (renderer probe) it turns white.
- Route replays are exact while the renderer's shader cache is warm; with a cold
  cache, compile stalls moved the title inputs and the replay started a New
  Game. Replays for checks run with the cache warm.
- Saving works: the diary writes the memory card (`saves/GYWEE9-A.raw`) and
  Continue loads it back (route 3: boot, Continue, load, walk to the fade).
- The same memory-card image also loaded in Dolphin.

## The intro against the reference

- The whole intro, scene by scene, against the reference (Dolphin headless,
  New Game by A presses with
  the day-1 card) and against route 2 replayed here: the same scenes in the
  same order (beach, arrival, barn, tool shelf, food storage, chicken coop,
  the puppy and its naming, the house), the same lighting and colours, and
  the highlighted words drawn blue in both. (With an empty card the reference
  asks to create a system file first, the loop seen here on the first boot.)

## Colour garbage over the fenced field at dusk (fixed in Eye of Providence 0.1.22)

The notes below are from the search on December 18 and blame the coordinate scale rule (`ffd4dc9`). That was wrong: the rule is
right, and without it the coarse checkerboard only hid the fault. The causes, found on December 24, are described under
"See-through buildings, night colours and bodies" at the end of this file.

### The search on December 18 (found live, 15:27)


- Diary 2, into the village, by the log house with the doghouse: from about
  7 PM the fenced field fills with blocks of colourful garbage
  (`docs/screenshots/village-field-garbage.png`, Eye of Providence at
  `ffd4dc9`). It holds frame after frame.
- Same spot with Eye of Providence 0.1.3 (no `8d5b4ef`/`09f3cde`/`ffd4dc9`):
  no garbage, but the old 40-pixel checkerboard of the see-through fade
  (`docs/screenshots/village-field-eop013.png`; its HUD clock garbled, the
  old TMEM font fault). So the garbage is the see-through fade draw as the
  new renderer does it there. First suspect: `ffd4dc9` scaling a coordinate
  whose scale register does not belong to the map it samples (scale taken by
  texcoord, size by map). Second: a preloaded-map bind reading TMEM.
- Repro: `../work/walk-village.sh` after loading diary 2 (the walk drifts;
  steer the last steps by hand), or route 5 (recorded on the way, 0.1.3).
- Bisected (15:38): Eye of Providence main with only `ffd4dc9` reverted
  shows the old checker there and no garbage. So `ffd4dc9` (TEV sampling at
  coordinate x scale / map size) is the cause at this spot, while it fixes the
  fade on the farm. Likely a draw whose coordinate scale register is not the
  one that belongs to the bound map (stale, or set for another map), so a
  colour texture is sampled far outside its own coordinates. Next: probe the
  draws there (map sizes against `texdims.zw`), and limit the rule to the
  case it was made for, or follow the hardware fully (the scale always
  applies, with the registers kept exactly as GX writes them).
- Probe at that spot (renderer, draws where the new rule changes the
  coordinate): exactly one, stage 1, texcoord 0, map 0 = `00AB97E0`, a
  320x224 RGB5A3 texture (an EFB-copy size), with the coordinate's scale
  register at 512x512. Scaling by 512/320, 512/224 sends it far outside the
  copy: the garbage. On the farm the rule's case is a 16x16 mask with scale
  640x448. Next: whether the game's texture object here is really 512x512
  (and the renderer reports the copy's size instead), which would make the
  ratio 1 on hardware; then size the rule from the texture object, not the
  resolved copy.
- Second probe (every stage of the draws that bind `00AB97E0`): the first
  such draws are the see-through draws themselves (8x4 mask on texcoord 2,
  the copy on texcoord 1, the object texture on texcoord 0), all with scale
  equal to size, so unchanged by the rule. The changed draw is a different
  one (24 vertices) that samples the copy through texcoord 0 while
  texcoord 0's scale register still says 512x512. Lead for next time: a scale
  register left over from an earlier binding of texcoord 0 (the SDK rewrites
  it only when its dirty state says so), or seen by the renderer at a
  different point in the command stream than the hardware sees it. Compare
  with the reference's behaviour at this spot before changing the rule.
- `ffd4dc9` was held out of the releases up to 0.1.21 because of this. It is back in 0.1.22.

## Leads (not yet checked)

- Boot block (fixed, compared word by word with the reference's low memory
  300 frames in): the FST at the top of RAM (`0x817F47C0`), ArenaHi 0x20 lower
  (`0x817f47a0`, as the game's boot report on the reference), bi2 (disc
  0x440) below the FST with its pointer at `0xF4`, the simulated memory size
  at `0xF0` and the memory top at `0xEC`. Left different: the OS's thread
  context pointers (`0x800000C0..E4`: `0x80317F70` there, `0x80318288` here)
  and time words.
- ARAM (fixed): the SDK's size probe found a 4 MiB expansion (the game's
  `0x800000D0` read 20 MiB) because DMA addresses past 16 MiB wrapped into
  ARAM; they now go to an empty expansion port (writes dropped, reads zero) and
  the game sees 16 MiB, as on the reference. Route 2 replays to 26,000 fields;
  `wlp2` links at the scene slot. The font archive still mounts at
  `0x8100DE80`, the reference's at `0x8100DF00` (0x80 apart: the thread
  context placement is the next suspect).
  The FST rule differs between apploader builds (Sunshine's 2002 apploader
  leaves out the 12 bytes; its arena already matched), so the robust fix for
  every host of this family is to run the disc's own apploader at boot, as the
  reference does, rather than reproduce its result per game.
- The game reports `StateConvert.cpp(827): Failed to set texture in
  GEOSetTexture()` (about 11 s in, then now and then); whether the reference
  prints it too is open (its console log stopped after the SDK banners).

## Next

1. On into the first days. The three modules, by their own strings: `wlp1`
   the farm menus (seeds, crops, cooking, treasure), `wlp2` the house and barn
   interiors (`jitaku-*`, `doubutsugoya`, `torigoya`), `wlp0` the minigames
   (`BoardGame.cpp`, `RelocationMinigame.cpp`, `ObjectSyoMini.cpp`): later in
   the game, so its link address comes when a minigame first starts (the host
   names it). An Eye of Providence release with `8d5b4ef`, `b6b670d`, `09f3cde`
   and `ffd4dc9` for the README's run instructions.
2. The AX command lists this game sends (the host's AX path comes from
   Beyblade, where MusyX drives AX).

## Eye of Providence 0.1.4 through the launcher (2026-12-18, 19:04-19:10 CST)

- Eye of Providence 0.1.4 released at 19:04 (GitHub pre-release; tag commit
  `c0dd6c3daf0f74c8ac731071de3ef3f93c670fcd`, tarball SHA-256
  `6c8d4ec6…44d8`). It is 0.1.3 plus `8d5b4ef`, `09f3cde` (TMEM preloads) and
  `b6b670d` (NaN light attenuation). `ffd4dc9` is not in it: reverted on EoP
  `main` as `2ed54ae` until its rule is right. EoP's 69 tests pass; its
  bundled trial scene renders pixel-identical to 0.1.3.
  `scripts/build_eop.sh` pins 0.1.4.
- On Linux at 19:06–19:10, `launcher --check` showed all four rows ready, "Eye of Providence
  0.1.4 (release)". PLAY started `hm-gc` as the launcher's child with
  `--eop .../eye-of-providence-0.1.4-linux-x86_64/lib/libsagas_live_graphics.so`.
- Seen on screen: the boot logos wait for a Start press; the opening
  narration on the beach, the title menu ("New Game" / "Continue") and the
  diary list (two diaries, Spring Day 1, 9:49 and 12:47) read cleanly;
  loading the second diary puts the player in the farmhouse. In a New Game,
  Takakura's dialog on the farm reads cleanly. With 0.1.3 all of this text
  was garbled.
- Pictures from this run: `docs/screenshots/title.png`, `opening-beach.png`
  and `farm.png` now hold the 0.1.4 pictures of those scenes (they were
  development-renderer pictures; the beach and farm ones had garbled text);
  new: `diary-list.png`, `farmhouse-continue.png`. `launcher.png` is from
  the same launcher.
- Not checked on 0.1.4: the village field at dusk (expected clean, as with
  0.1.3 and with EoP `main` without `ffd4dc9`, but not looked at).
- Open: the see-through fade is the coarse 40-pixel checker again on 0.1.4
  (no `ffd4dc9`).
- Performance: not measured.
- 2026-12-19 02:35 Eye of Providence 0.1.5 (tag commit `2da1430`, the CPU-written XFB) pinned in `scripts/build_eop.sh`. This game's boot checked on the published 0.1.5 library off screen: no flashed frame.
- 2026-12-19 08:35 Eye of Providence 0.1.6 (tag commit `d5b8fdf`: a texture copy sampled through a larger texture descriptor sits at its top-left, which puts Budokai's projected shadows back under the fighters) pinned in `scripts/build_eop.sh`. This game was not re-run on 0.1.6.

## Portable host and launcher, December 20, 2026

The Linux x86-64 and Windows x64 hosts compile from the same C++ source.
The listing from the Linux host matched the Python reader on all 1,660
regular files of the USA disc. To repeat this check after building the host,
run `cmake --build build --target disc_listing`, then
`python3 tests/check_disc.py build/disc_listing GAME.iso`.

The Android launcher builds for arm64 with API 30 or newer. Its APK
contains the host and Eye of Providence 0.1.8. The disc and native game
module are separate inputs. The Android signature and package alignment
checks passed. Device play and save results are recorded separately.

### Linux launcher, December 20

A fresh build with Nimbus Lifter 70c9e2c produced a Linux module with
12,191 main functions and three additional images (1,355, 1,355 and 889
functions). The launcher started the USA disc on Eye of Providence 0.1.7.
New Game created an independent memory card. F5 saved field 6187 on the
beach. After advancing the dialogue, F7 restored that field and the
earlier line. The farm tour reached the barn and tool shed. The process
then received a termination signal before the in-game diary check.

## See-through buildings, night colours and bodies, December 24, 2026

Three faults found and fixed. The first two are in Eye of Providence 0.1.22, the third in Nimbus Lifter `66c75eb`.

- **Checkerboard:** a building between the camera and the player fades through a 16x16 mask whose coordinate scale the game sets by
  hand to 640x448. The renderer now uses the scale registers for every texture coordinate, so the mask repeats every 16 pixels.
- **Wrong colours on buildings, doors and lit windows from about 7 PM:** the game preloads the lit windows into texture memory and
  draws them between ordinary textures. (1) Going back to the ordinary texture at the same address changes only `TX_SETIMAGE1`; the
  renderer did not bind the map again and read the big building texture in the window's format. (2) Copies of preloaded textures
  were thrown away after 64 more, before the draws that use them had been decoded, so a window could show another texture.
- **Stretched bodies** with cores lifted between December 21 and 24: the fast path for paired singles lost the minus sign of
  `ps_nmadd`. `PSMTXInverse` returned its translation with the wrong sign, so the rest pose was added instead of taken off. Each of the
  394 rewritten functions was run against its original form: only this one differed.

Checked live from a fresh start with a new lift (Nimbus Lifter `66c75eb`) and the released Eye of Providence 0.1.22: farm by day, the
barn, the silo and the stone house between camera and player, forest, spring and river, dialogs, menu and map, and the fenced field
behind the barn from 6:26 to 7:19 PM, where the colours were wrong before (`docs/screenshots/barn-at-dusk.png`).
