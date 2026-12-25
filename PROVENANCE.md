# Provenance

## Game input (not in this repository)

- Harvest Moon: A Wonderful Life, GameCube `GYWEE9`, SHA-256 of `main.dol`: `4f2fea4d578bd4001b4f6646bde55c6fb41956a422cfd72dd556a8c8bcc9b919`

`build.py` checks the game ID and `main.dol` before it uses a disc.

## Finished programs, version 0.1.0

| System | File | SHA-256 |
| :--- | :--- | :--- |
| Linux x86-64 | `harvest-moon-a-wonderful-life-gywee9-linux-x86_64.run` | `dc0fd24238153832101988bf2b3b421b41fbe7c66b836d7497ef68e6532788d9` |
| Windows x64 | `harvest-moon-a-wonderful-life-gywee9-windows-x86_64.exe` | `8d72e193a9761513530e88f29e8a4a6b3ad6cf4ee94d7c968bfbd755ee3bbafb` |
| Android arm64 | `harvest-moon-a-wonderful-life-gywee9-android-arm64.apk` | `332de8f408b1e67b36e91fdd9712237a60a91e16e4b5d11079988c2ecf62b95e` |

These record how the programs were made. They don't say how far the game has been played.

## Parts fetched when building

| Part | Source | Revision |
| :--- | :--- | :--- |
| Host | https://github.com/thebabyhippo303/Kami-No-Shinden | `5edcd97a8040bb4d02544514998df20b15785244` |
| Renderer | https://github.com/thebabyhippo303/eye-of-providence | `v0.1.23` |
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
