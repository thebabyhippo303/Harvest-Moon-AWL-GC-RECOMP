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

## In progress

- Lifting the main program on the gaming desktop (12,191 functions, `-O2`).

## Next

1. First boot of the main program; note where the game links `wlp0..2`
   (the host stops and names the address of a REL with no lifted core).
2. Lift the three RELs at those addresses (Beyblade's `images` route).
3. The DSP program the game uploads: identify it, then its protocol.
