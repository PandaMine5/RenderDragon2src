$input v_albedoUV

#include "bgfx_shader.h"
#include "func/generic.h"

SAMPLERCUBE_AUTOREG(s_MatTexture);

void main() {
    vec4 panorama = textureCube(s_MatTexture, getCubemapFace(v_albedoUV));

    gl_FragColor = panorama;
} 