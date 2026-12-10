$input v_albedoUV, v_lightmapUV, v_color0, v_fog, v_clipPosition, v_worldPosition, v_ditheringAndMaskTinting

#include "bgfx_shader.h"
#include "func/generic.h"

SAMPLER2D_AUTOREG(s_MatTexture);
SAMPLER2D_AUTOREG(s_LightMapTexture);
SAMPLER2D_AUTOREG(s_SeasonsTexture);

uniform vec4 FogColor;
uniform vec4 DitherParams;
uniform vec4 DitherParams2[3];
uniform vec4 ViewPositionAndTime;

void main() {
    highp vec4 albedo   = texture2D(s_MatTexture, v_albedoUV);
    lowp  vec4 lightmap = texture2D(s_LightMapTexture, v_lightmapUV);
    lowp  vec4 seasons  = texture2D(s_SeasonsTexture,  v_color0.xy);


    bool ditherCutout = false; 

    #ifdef DITHERING__ON
        if (v_ditheringAndMaskTinting.x > 0.5) {
            ditherCutout = applyDithering(v_clipPosition, v_worldPosition.xyz, ViewPositionAndTime.xyz, DitherParams, DitherParams2[2]);
        }
    #endif

    
    // Dithering code
    #ifdef ALPHA_TEST_PASS
        if (albedo.a < 0.5 || ditherCutout) discard;
    #endif

    #ifdef TRANSPARENT_PASS
        if (ditherCutout) albedo.a = 0.0;
    #endif
 

    #ifdef SEASONS__ON
        albedo.rgb *= mix(vec3s(1.0), seasons.rgb * 2.0, v_color0.b);
        albedo.rgb *= v_color0.aaa;
    #else
        albedo.rgba *= v_color0.rgba;
    #endif

    albedo.rgb *= lightmap.rgb;
    albedo.rgb = mix(albedo.rgb, v_fog.rgb, v_fog.a);
  
    gl_FragColor = albedo; 
}