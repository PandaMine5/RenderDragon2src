$input v_albedoUV, v_color0, v_light, v_fog

#include "bgfx_shader.h"
#include "func/generic.h"

uniform vec4 AlphaMaskedTint;
uniform vec4 ChangeColor;
uniform vec4 OverlayColor;
uniform vec4 ColorBased;
uniform vec4 MultiplicativeTintColor;
uniform vec4 MatColor;

SAMPLER2D_AUTOREG(s_MatTexture);

void main() {
    vec4 albedo = MatColor * texture2D(s_MatTexture, v_albedoUV);
    vec4 lightmap = v_light;

    if (AlphaMaskedTint.x != 0.0)
    {
        albedo.rgb = mix(albedo.rgb, albedo.rgb * v_color0.rgb, albedo.a);
        albedo.rgb *= v_color0.aaa;
        albedo.a = 1.0;
    }
    else
    {
        albedo.rgb *= v_color0.rgb;
    }


    #ifdef ALPHA_TEST_PASS
        if (albedo.a < 0.5) discard;
    #endif


    #ifdef MULTI_COLOR_TINT__ON
        albedo = applyMultiColorChange(albedo, ChangeColor.rgb, MultiplicativeTintColor.rgb);
    #else
        albedo = mix(albedo, albedo * ChangeColor, albedo.a);
        albedo.a *= ChangeColor.a;
    #endif

 
    albedo.rgb *= lightmap.rgb;
    albedo.rgb *= mix(vec3s(1.0), v_color0.rgb, ColorBased.x);
    albedo.rgb = mix(albedo.rgb, OverlayColor.rgb, OverlayColor.a);
    albedo.rgb = mix(albedo.rgb, v_fog.rgb, v_fog.a);

    gl_FragColor = albedo;
}