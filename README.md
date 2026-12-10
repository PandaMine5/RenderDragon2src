# RenderDragon2src

A MCBE template for [`RenderDragon`](https://www.minecraft.net/en-us/article/render-dragon-and-nvidia-ray-tracing) shaders that <ins>reduces</ins> bloatware to get much smaller shaders. `(26.60)`

> [!TIP]
> **4.28×** *faster* compilation: `105.2s → 24.6s`
> 
> **3.75×** *smaller* shaders: `9.20MB → 2.45MB`
<br>

## Windows Setup

*Requires Python 3.12+*

### 1. Install Lazurite

Open this repository in Cmd, then run:

```sh
python -m pip install lazurite==0.12.0
lazurite --help
```

### 2. Install Shaderc

Download and extract [`shaderc.exe`](https://github.com/PandaMine5/optimized-bgfx-mcbe-shaderc/releases) in the repository root.
> Unblock `.exe` on Windows before running 

<br>

## Compile

Run this from the repository root:

```sh
lazurite build "src" -p all_platform_compatibility
```

Or compile directly in MCBE:

```sh
lazurite build "src" -p all_platform_compatibility -o "C:\XboxGames\Minecraft for Windows\Content\data\renderer\materials"
```

<br>

## Build Profiles

| Profile | Platforms | Use |
|---|---|---|
| `android` | ESSL 3.00, ESSL 3.10 | Complete Android build |
| `android_tiny` | ESSL 3.00 | Android compatibility build *(Smaller size)* |
| `ios` | Metal | iOS, MacOS build |
| `windows` | DirectX 11,  12,  12.2 | Complete Windows build |
| `windows_tiny` | DirectX 11 | Compatibility for older devices *(Smaller size)* |
| `all_platform` | ESSL 3.10,  DirectX 12.2,  Metal | Newer Android, Windows, and iOS |
| `all_platform_compatibility` | ESSL 3.00,  DirectX 11,  Metal | Compatibility for more devices __*(recommended)*__ |

Run a profile by changing `-p`:

```sh
lazurite build "src" -p windows
```

<br>

## Edit the Shaders

Shader materials located in `src/materials/<MaterialName>/`:

- `fragment.sc`: fragment shader
- `vertex.sc`: vertex shader
- `varying.def.sc`: varyings (data passed between shaders)
- `config.json`: source file mapping
- `meta.txt`: metadata file with material information

Shared headers: `src/include/`

<br>

## Minify ".material.json"

`minify_mb_jsons.py` allows to remove or change some data (Flags, Passes, Uniforms, Varyings) from .material.json files.
> Keep a backup of the original files.

Examples: 
```sh
python minify_mb_jsons.py --remove-flags "Instancing" --remove-uniforms "LightDiffuseColorAndIlluminance,LightWorldSpaceDirection" -i "src/vanilla/Clouds.material.json"
```

```sh
python minify_mb_jsons.py --remove-flags "Instancing" --remove-passes "DepthOnlyAlphaTest,DepthOnlyOpaque" --remove-uniforms "GlobalRoughness,LightDiffuseColorAndIlluminance,LightWorldSpaceDirection" --remove-flags-per-pass "Opaque=Dithering,RenderAsBillboards;Transparent=RenderAsBillboards,Seasons" --set-varying-precision "clipPosition=mediump;color0=lowp;ditheringAndMaskTinting=lowp;fog=lowp;lightmapUV=lowp;position=highp;texcoord0=highp;worldPosition=mediump" -i "src/vanilla/RenderChunk.material.json"
```

> Script shows amount of changed: `flags`, `passes`, `variants`, `uniforms`, `varyings`


## Credits

- [Mcbe-shader-codebase](https://github.com/veka0/mcbe-shader-codebase)
- [BGFX Shader Compiler](https://bkaradzic.github.io/bgfx/tools.html#shader-compiler-shaderc)

## License

[`LICENSE`](LICENSE)