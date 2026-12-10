$input v_albedoUV, v_glintUV

#include "bgfx_shader.h"

uniform vec4 GlintColor;
uniform vec4 TintColor;
uniform vec4 HudOpacity;
 
SAMPLER2D_AUTOREG(s_MatTexture);
SAMPLER2D_AUTOREG(s_GlintTexture);


vec4 applyItemGlint(vec4 albedo, vec4 layer_uv, sampler2D glintTexture, vec4 glintColor, vec4 tintColor) {
    vec4 layer1 = texture2D(glintTexture, fract(layer_uv.xy));
    vec4 layer2 = texture2D(glintTexture, fract(layer_uv.zw));
    vec4 glint  = (layer1 + layer2) * glintColor;

    glint.rgb *= tintColor.rgb;
    glint.rgba = vec4(glint.rgb * glint.rgb, albedo.a) * tintColor.a;

    return glint; 
}


void main() {
    vec4 albedo = texture2D(s_MatTexture, v_albedoUV);
    float alpha_threshold = 1.0 / 256.0;
    
    if (albedo.a <= alpha_threshold) discard;

    
    albedo  = applyItemGlint(albedo, v_glintUV, s_GlintTexture, GlintColor, TintColor); 
    albedo *= HudOpacity.x;

    gl_FragColor = albedo; 
}