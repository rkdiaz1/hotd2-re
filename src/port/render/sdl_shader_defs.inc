// Shader table shared by the SDL_GPU backend and tools/export_shaders.cpp (SPIR-V for Vulkan).
    const D3D_SHADER_MACRO vsIn[] = { { "IN0", "TEXCOORD0" }, { "IN1", "TEXCOORD1" }, { "IN2", "TEXCOORD2" } };
    std::vector<D3D_SHADER_MACRO> vs(std::begin(vsIn), std::end(vsIn));
    vs.push_back({ "CB_REG", "register(b0, space1)" });
    std::vector<D3D_SHADER_MACRO> spriteVs = vs;
    spriteVs.push_back({ "SDLGPU_UBYTE4", "1" });
    const std::vector<D3D_SHADER_MACRO> ps = { { "CB_REG", "register(b0, space3)" }, { "TEX_REG", "register(t0, space2)" },
        { "SAMP_REG", "register(s0, space2)" }, {"TEX1_REG","register(t1, space2)"},{"TEX2_REG","register(t2, space2)"},
        {"POINT_SAMP_REG","register(s1, space2)"},{"DEPTH_TEX_REG","register(t1, space2)"},{"DEPTH_SAMP_REG","register(s1, space2)"},
        {"MATERIAL_TEX_REG","register(t2, space2)"},{"MATERIAL_SAMP_REG","register(s2, space2)"},
        {"PREVIOUS_DEPTH_REG","register(t1, space2)"},{"TEX3_REG","register(t3, space2)"},{"TEX4_REG","register(t4, space2)"} };
    const auto smaa=SmaaShaderSource(),fsr=FsrShaderSource();
    auto aoMacros=ps;aoMacros.push_back({"AO_MODULATE_ONLY","1"});
    const auto reactiveModel=ReactiveModelShaderSource(true),reactiveSprite=ReactiveSpriteShaderSource();
    auto shadowVs=vs;shadowVs.push_back({"SHADOW_CB_REG","register(b1, space1)"});
    auto modelPs=ps;modelPs.push_back({"RASTER_SHADOW_MAP","1"});
    modelPs.push_back({"SHADOW_CB_REG","register(b1, space3)"});modelPs.push_back({"SHADOW_TEX_REG","register(t3, space2)"});modelPs.push_back({"SHADOW_SAMP_REG","register(s3, space2)"});
    auto prelitVs=vs;prelitVs.push_back({"NAOMI_PRELIT","1"});prelitVs.push_back({"IN3","TEXCOORD3"});
    Def defs[] = {
        {kSceneEffectsShaderHlsl,sizeof(kSceneEffectsShaderHlsl)-1,"reflectionps","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,4,1,&sceneEffectsPs_[0]},
        {kSceneEffectsShaderHlsl,sizeof(kSceneEffectsShaderHlsl)-1,"fogps","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,4,1,&sceneEffectsPs_[1]},
        {kSceneEffectsShaderHlsl,sizeof(kSceneEffectsShaderHlsl)-1,"dofps","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,4,1,&sceneEffectsPs_[2]},
        {kReflectionSurfaceShaderHlsl,sizeof(kReflectionSurfaceShaderHlsl)-1,"vsmain","vs_5_1",vs,SDL_GPU_SHADERSTAGE_VERTEX,0,1,&reflectionSurfaceVs_},
        {kReflectionSurfaceShaderHlsl,sizeof(kReflectionSurfaceShaderHlsl)-1,"psmain","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,2,1,&reflectionSurfacePs_},

        { kModelShaderHlsl, sizeof(kModelShaderHlsl) - 1, "vsmain", "vs_5_1", vs, SDL_GPU_SHADERSTAGE_VERTEX, 0, 1, &modelVs_ },
        { kModelShaderHlsl, sizeof(kModelShaderHlsl)-1,"vsmain","vs_5_1",prelitVs,SDL_GPU_SHADERSTAGE_VERTEX,0,1,&naomiPrelitVs_ },
        { kModelShaderHlsl, sizeof(kModelShaderHlsl) - 1, "psmain", "ps_5_1", modelPs, SDL_GPU_SHADERSTAGE_FRAGMENT, 4, 2, &modelPs_ },
        { kSpriteShaderHlsl, sizeof(kSpriteShaderHlsl) - 1, "vsmain", "vs_5_1", spriteVs, SDL_GPU_SHADERSTAGE_VERTEX, 0, 0, &spriteVs_ },
        { kSpriteShaderHlsl, sizeof(kSpriteShaderHlsl) - 1, "psmain", "ps_5_1", ps, SDL_GPU_SHADERSTAGE_FRAGMENT, 1, 1, &spritePs_ },
        { kPresentShaderHlsl, sizeof(kPresentShaderHlsl) - 1, "vsmain", "vs_5_1", vs, SDL_GPU_SHADERSTAGE_VERTEX, 0, 0, &presentVs_ },
        { kPresentShaderHlsl, sizeof(kPresentShaderHlsl) - 1, "psmain", "ps_5_1", ps, SDL_GPU_SHADERSTAGE_FRAGMENT, 1, 1, &presentPs_ },
        {smaa.data(),smaa.size(),"edgeps","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,3,1,&smaaPs_[0]},
        {smaa.data(),smaa.size(),"weightps","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,3,1,&smaaPs_[1]},
        {smaa.data(),smaa.size(),"blendps","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,3,1,&smaaPs_[2]},
        {fsr.data(),fsr.size(),"easups","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,3,1,&fsrPs_[0]},
        {fsr.data(),fsr.size(),"rcasps","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,3,1,&fsrPs_[1]},
        {kDepthShaderHlsl,sizeof(kDepthShaderHlsl)-1,"vsmain","vs_5_1",vs,SDL_GPU_SHADERSTAGE_VERTEX,0,1,&depthVs_},
        {kDepthShaderHlsl,sizeof(kDepthShaderHlsl)-1,"psmain","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,1,1,&depthPs_},
        {kAoShaderHlsl,sizeof(kAoShaderHlsl)-1,"psmain","ps_5_1",aoMacros,SDL_GPU_SHADERSTAGE_FRAGMENT,2,1,&aoPs_},
        {kMotionShaderHlsl,sizeof(kMotionShaderHlsl)-1,"vsmain","vs_5_1",vs,SDL_GPU_SHADERSTAGE_VERTEX,0,1,&motionVs_},
        {kMotionShaderHlsl,sizeof(kMotionShaderHlsl)-1,"psmain","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,2,1,&motionPs_},
        {kTaaShaderHlsl,sizeof(kTaaShaderHlsl)-1,"psmain","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,5,1,&taaPs_},
        {kTaaCopyShaderHlsl,sizeof(kTaaCopyShaderHlsl)-1,"psmain","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,1,0,&taaCopyPs_},
        {reactiveModel.data(),reactiveModel.size(),"psmain","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,1,1,&reactiveModelPs_},
        {reactiveSprite.data(),reactiveSprite.size(),"psmain","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,1,1,&reactiveSpritePs_},
        {kShadowMapShaderHlsl,sizeof(kShadowMapShaderHlsl)-1,"vsmain","vs_5_1",shadowVs,SDL_GPU_SHADERSTAGE_VERTEX,0,2,&shadowMapVs_},
        {kShadowMapShaderHlsl,sizeof(kShadowMapShaderHlsl)-1,"psmain","ps_5_1",ps,SDL_GPU_SHADERSTAGE_FRAGMENT,0,0,&shadowMapPs_},
    };
