$input v_albedoUV, v_color0

#include "bgfx_shader.h"
#include "func/generic.h"


uniform vec4 TintColor;
uniform vec4 ChangeColor;
uniform vec4 HudOpacity;

SAMPLER2D_AUTOREG(s_MatTexture);

void main() {
    vec4 albedo = texture2D(s_MatTexture, v_albedoUV);


    #ifdef MULTI_COLOR_TINT__ON
        albedo = applyMultiColorChange(albedo, v_color0.rgb, ChangeColor.rgb);
    #else
        albedo.rgb *= mix(vec3s(1.0), v_color0.rgb, albedo.a);
    #endif

    // Cobwebs, bones
    #ifdef ALPHA_TEST_PASS
        if (albedo.a < 0.5) discard;
    #endif

    // For firework star's texture masking
    #ifndef BLEND_PASS
        if (v_color0.a > 0.0) albedo.a = ceil(albedo.a);
    #endif

 
    albedo *= TintColor;
    albedo.a *= HudOpacity.x;


    gl_FragColor = albedo;
} 