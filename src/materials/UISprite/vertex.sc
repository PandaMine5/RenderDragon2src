$input  a_position, a_texcoord0, a_color0
$output v_albedoUV, v_color0

#include "bgfx_shader.h"

void main() {
    v_albedoUV = a_texcoord0;
    v_color0 = a_color0;
    
    gl_Position = mul(u_modelViewProj, vec4(a_position, 1.0));
}