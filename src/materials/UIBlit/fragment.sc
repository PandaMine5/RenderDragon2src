$input v_albedoUV

#include "bgfx_shader.h"

uniform vec4 TintColor;
uniform vec4 HudOpacity;

SAMPLER2D_AUTOREG(s_MatTexture);

void main() {
    vec4 albedo = texture2D(s_MatTexture, v_albedoUV);

    // Soon, for 26.70 preview
    #ifdef GRAYSCALE__ON
        albedo.rgb = vec3s(dot(albedo.rgb, vec3(0.3, 0.59, 0.11)));
    #endif


    albedo *= TintColor;
    albedo.a *= HudOpacity.x;

    gl_FragColor = albedo;
} 