// Host tool: writes each SDL_GPU shader's HLSL and macros for tools/build_spirv.py.
#include <SDL3/SDL.h>
#include <cstdio>
#include <fstream>
#include <string>
#include <vector>

#include "render/hlsl_shaders.h"
#include "render/shadow_map.h"
#include "render/scene_effects.h"
#include "render/postprocess_shaders.h"
#include "render/depth_shaders.h"
#include "render/ao_shaders.h"
#include "render/motion_shaders.h"
#include "render/taa_shaders.h"
#include "render/hud_composition.h"

namespace { struct D3D_SHADER_MACRO { const char* Name; const char* Definition; }; }

using namespace port;

int main(int argc, char** argv) {
    if (argc != 2) return 2;
    const std::string out = argv[1];
    SDL_GPUShader *sceneEffectsPs_[3], *reflectionSurfaceVs_, *reflectionSurfacePs_, *modelVs_, *naomiPrelitVs_, *modelPs_,
        *spriteVs_, *spritePs_, *presentVs_, *presentPs_, *smaaPs_[3], *fsrPs_[2], *depthVs_, *depthPs_, *aoPs_, *motionVs_,
        *motionPs_, *taaPs_, *taaCopyPs_, *reactiveModelPs_, *reactiveSpritePs_, *shadowMapVs_, *shadowMapPs_;
    struct Def {
        const char* src; size_t size; const char* entry; const char* target;
        std::vector<D3D_SHADER_MACRO> macros;
        SDL_GPUShaderStage stage; Uint32 samplers, uniforms; SDL_GPUShader** out;
    };
#include "render/sdl_shader_defs.inc"
    std::ofstream manifest(out + "/manifest.tsv", std::ios::binary);
    int index = 0;
    for (const Def& d : defs) {
        std::ofstream src(out + "/" + std::to_string(index) + ".hlsl", std::ios::binary);
        src.write(d.src, static_cast<std::streamsize>(d.size));
        manifest << index << '\t' << d.entry << '\t' << (d.stage == SDL_GPU_SHADERSTAGE_VERTEX ? "vs_6_0" : "ps_6_0");
        for (const auto& m : d.macros) manifest << '\t' << m.Name << '=' << m.Definition;
        manifest << '\n';
        ++index;
    }
    return manifest ? 0 : 1;
}
