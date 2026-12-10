$input v_albedoUV, v_light, v_color0, v_fog, v_clipPosition, v_worldPosition


#include "bgfx_shader.h"
#include "func/generic.h"


uniform vec4 MatColor;
uniform vec4 ColorBased;
uniform vec4 ChangeColor;
uniform vec4 OverlayColor;
uniform vec4 MultiplicativeTintColor;
uniform vec4 TintedAlphaTestEnabled;
uniform vec4 ActorFPEpsilon;
uniform vec4 UseAlphaRewrite;
uniform vec4 HudOpacity;
uniform vec4 DitherParams;
uniform vec4 DitherParams2[3];
uniform vec4 DitheringEnabledToggle;

SAMPLER2D_AUTOREG(s_MatTexture);
SAMPLER2D_AUTOREG(s_MatTexture1);


void main() {
    // Multi-texture for villagers
    vec4 albedo = applyMultiTexture(s_MatTexture, s_MatTexture1, v_albedoUV, MatColor);
    vec4 lightmap = v_light;


    bool ditherCutout = false;
    
    if (DitheringEnabledToggle.x != 0.0) {
        ditherCutout = applyDithering(v_clipPosition, v_worldPosition, u_invView[3].xyz, DitherParams, DitherParams2[0]);
    }

    #ifdef ALPHA_TEST_PASS
        float alpha = mix(albedo.a, albedo.a * OverlayColor.a, TintedAlphaTestEnabled.x);
        
        if (ditherCutout || shouldDiscardAlpha(albedo.rgb, alpha, ActorFPEpsilon.x)) {
            discard;
        }
        albedo.a = max(UseAlphaRewrite.r, albedo.a);
    #endif


    // For sheep
    #ifdef CHANGE_COLOR__MULTI
        albedo = applyMultiColorChange(albedo, ChangeColor.rgb, MultiplicativeTintColor.rgb);
    #elif CHANGE_COLOR__ON
        albedo = mix(albedo, albedo * ChangeColor, albedo.a);
        albedo.a *= ChangeColor.a;
    #endif


    #if defined(EMISSIVE__EMISSIVE) || defined(EMISSIVE__EMISSIVE_ONLY)
        lightmap = mix(vec4s(1.0), lightmap, albedo.a);
    #endif


    #ifdef TRANSPARENT_PASS
        if (ditherCutout) albedo.a = 0.0;

        albedo.a *= HudOpacity.x;
    #endif


    albedo.rgb *= lightmap.rgb;
    albedo.rgb *= mix(vec3s(1.0), v_color0.rgb, ColorBased.x);
    albedo.rgb = mix(albedo.rgb, OverlayColor.rgb, OverlayColor.a); // XP Orbs
    albedo.rgb = mix(albedo.rgb, v_fog.rgb, v_fog.a);
    
    gl_FragColor = albedo;
}