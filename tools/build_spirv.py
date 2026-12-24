#!/usr/bin/env python3
"""Compile the exported HLSL to SPIR-V with DXC and write spirv_blobs.h."""
import pathlib
import subprocess
import sys

work, dxc, header = pathlib.Path(sys.argv[1]), sys.argv[2], pathlib.Path(sys.argv[3])
out = ["#pragma once", "#include <cstddef>", "#include <cstdint>",
       "struct SpirvShader { const uint8_t* code; size_t size; };"]
names, failed = [], []
for line in (work / "manifest.tsv").read_text().splitlines():
    index, entry, profile, *macros = line.split("\t")
    spv = work / f"{index}.spv"
    cmd = [dxc, "-spirv", "-HV", "2018", "-fvk-use-dx-layout", "-fvk-use-dx-position-w", "-fspv-target-env=vulkan1.0", "-T", profile, "-E", entry,
           "-Fo", str(spv), str(work / f"{index}.hlsl")]
    for macro in macros:
        cmd += ["-D", macro]
    if subprocess.run(cmd).returncode:
        failed.append(f"{index}:{entry}")
        continue
    data = spv.read_bytes()
    out.append(f"alignas(4) static const uint8_t kSpirv{index}[] = {{{','.join(map(str, data))}}};")
    names.append(f"{{kSpirv{index}, sizeof(kSpirv{index})}}")
if failed:
    sys.exit("shaders that failed to compile: " + ", ".join(failed))
out.append("static const SpirvShader kSpirvShaders[] = {" + ",".join(names) + "};")
out.append(f"constexpr size_t kSpirvShaderCount = {len(names)};")
header.parent.mkdir(parents=True, exist_ok=True)
header.write_text("\n".join(out) + "\n")
print(f"{len(names)} shaders -> {header}")
