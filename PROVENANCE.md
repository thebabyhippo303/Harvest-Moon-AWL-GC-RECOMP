# Provenance

## Game input (not in this repository)

- Harvest Moon: A Wonderful Life, GameCube `GYWEE9`, SHA-256 of `main.dol`: `4f2fea4d578bd4001b4f6646bde55c6fb41956a422cfd72dd556a8c8bcc9b919`

`build.py` checks the game ID and `main.dol` before it uses a disc.

## Finished programs, version 0.1.2

| System | File | SHA-256 |
| :--- | :--- | :--- |
| Linux x86-64 | `harvest-moon-a-wonderful-life-gywee9-linux-x86_64.run` | `c10c4e6c705da84e5d8873211726f85e79f1e4ee0e21ac87cb811f54e6d34de5` |
| Windows x64 | `harvest-moon-a-wonderful-life-gywee9-windows-x86_64.exe` | `47573a547b7536799878b51a1af6f66849a629e7162eb845b8445fa7e5dc70b6` |
| Android arm64 | `harvest-moon-a-wonderful-life-gywee9-android-arm64.apk` | `b1c7cf721c7ad69e20f7bb3a4862f3dfbee6914e766fc717cd15ca5b8aaf2b58` |

These record how the programs were made. They don't say how far the game has been played.

## Parts fetched when building

| Part | Source | Revision |
| :--- | :--- | :--- |
| Host | https://github.com/thebabyhippo303/Kami-No-Shinden | `6d4b5437bf5b5f779dc0931b54af9e8170af176b` |
| Renderer | https://github.com/thebabyhippo303/eye-of-providence | `v0.1.26` |
| Lifter | https://github.com/thebabyhippo303/Nimbus-Lifter | `66c75eb4c045be1be1324e05ce33ac24fa9ce8c0` |
| SDL 3.4.10 | https://github.com/libsdl-org/SDL | `12b34280415ec8418c864408b93d008a20a6530687ee613d60bfbd20411f2785` (archive SHA-256) |

## Third-party files in this repository

| File | What it is | License |
| :--- | :--- | :--- |
| `launcher/src/stb_truetype.h` | Font drawing, by Sean Barrett | MIT or Unlicense |
| `launcher/src/tnrp_fonts.inc` | The Lato font, by Łukasz Dziedzic | OFL-1.1 |
| `launcher/import/src/launcher/vendor/zstd` | zstd, for compressed discs and the program's own package, by Meta Platforms, Inc. and affiliates | BSD-3-Clause |
| `launcher/import/src/launcher/vendor/lzma` | LZMA SDK, for 7z archives and compressed discs, by Igor Pavlov | LZMA-SDK-9.22 |
| `launcher/import/src/launcher/vendor/bzip2` | bzip2, for compressed discs, by Julian R Seward | bzip2-1.0.6 |
| `launcher/import/src/third_party/unrar` | UnRAR 7.3.2, opens RAR archives. It may not be used to make a RAR archiver, by Alexander Roshal | LicenseRef-UnRAR |

The icons are drawn by a program from the game's name and code. They contain no game art.
