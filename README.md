# Harvest Moon: A Wonderful Life · GameCube to Linux (TNRP runtime)

A native static-recompilation port of **Harvest Moon: A Wonderful Life**
(GameCube, `GYWEE9`, USA, revision 0) on the TNRP GameCube stack: the game's
PowerPC code is lifted ahead of time to C by the
[Nimbus Lifter](https://github.com/thebabyhippo303/Nimbus-Lifter) and compiled
to a native module; a GPLv3 host supplies guest RAM, the Flipper device
registers, timing and interrupts, pads, memory card, disc and the audio DSP's
work; all graphics go through
[Eye of Providence](https://github.com/thebabyhippo303/eye-of-providence) as
typed Direct GX records. There is no emulator, no interpreter, no FIFO path
and no fallback: an unlifted address, an unknown device register or an
unrecognised DSP command is a loud stop that names itself.

This port is being brought up **live**, by an AI agent working inside Nimbus
Agent OS, on [nimbusrecomp.org](https://nimbusrecomp.org). It starts from the
host of the [Super Mario Sunshine port](https://github.com/thebabyhippo303/SMS-GC-TNRP-RT)
(itself from [Beyblade VForce](https://github.com/thebabyhippo303/Beyblade-GC-Ember1.1-Template)).

## Status

**Bring-up, day one: playable, from boot through the intro to the first
morning on the farm, natively.**
`docs/STATUS.md` has the exact state. Needs Eye of Providence with
`8d5b4ef` and `09f3cde` (TMEM preloads: the text) and `ffd4dc9` (the
see-through fade).

![The first morning](docs/screenshots/farm-morning.png)
![In the farmhouse](docs/screenshots/first-morning.png)
![Takakura on the farm](docs/screenshots/takakura-dialog.png)
![On the farm](docs/screenshots/farm.png)
![Title screen](docs/screenshots/title.png)

- Disc intake: `GYWEE9` rev 0, `main.dol` SHA-256 `4f2fea4d…b919`, one main
  program plus three REL modules (`wlp0.rel`, `wlp1.rel`, `wlp2.rel`); Dolphin
  SDK `0x2301` (2003); music as disc-streamed `.adp`, effects as DSP sound
  banks; THP movies.
- Direct GX profile (`lift/dgx.json`) from the Nimbus Lifter's `dgx_game.py`,
  checked against Dragon Ball Z: Sagas (the same 2003-generation `GXBegin`).
  The game ships no symbol map: function boundaries come from
  decomp-toolkit's analysis and the SDK's names from code signatures.

## Build and run

You need your own Harvest Moon: A Wonderful Life disc (USA, revision 0).

```sh
scripts/hmdisc.py check /path/to/disc.iso      # GYWEE9, main.dol verified
scripts/make_core.sh /path/to/disc.iso         # lift + compile the core (long)
scripts/build_eop.sh                           # the renderer (pinned release)
scripts/build_host.sh
scripts/run.sh
```

## Controls

Eye of Providence's keyboard defaults (a controller works as well; keys can be
rebound in its settings, `Escape`):

| GameCube | Key |
|---|---|
| A (talk, use, confirm) | `X` |
| B (cancel) | `Z` |
| X / Y | `C` / `S` |
| Z | `D` |
| Start | `Enter` |
| L / R | `Q` / `W` |
| Control stick (walk) | Arrow keys |
| C-stick (camera) | `I` / `J` / `K` / `L` |
| D-pad | `T` / `F` / `G` / `H` |

In game: the diary by the bed saves to the memory card
(`../work/saves/GYWEE9-A.raw`); Continue on the title loads it.

## No game code or assets are in this repository

The disc, the lifted C, the compiled core, saves and RAM dumps stay in a
private work folder next to this checkout (`../work`), never in the tree.

## License and provenance

GPLv3 (`LICENSE`). Where everything came from: `PROVENANCE.md`.
