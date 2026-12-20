// SPDX-License-Identifier: GPL-3.0-only
// Print only the file records for a comparison with the launcher's disc reader.
#include "gc_disc.h"
#include <cstdio>
#include <string>
int main(int argc, char** argv) {
    if (argc != 2) return 2;
    tnrp::Disc disc;
    std::string error;
    if (!disc.load(argv[1], error) || !disc.is_disc()) {
        std::fprintf(stderr, "Cannot read disc: %s\n", error.c_str());
        return 1;
    }
    for (const auto& file : disc.files())
        if (!file.is_dir)
            std::printf("%u\t%u\t%s\n", file.offset, file.length, file.name.c_str());
    return 0;
}
