$input  a_position, a_texcoord0
$output v_albedoUV

#include "bgfx_shader.h"

void main() {
    v_albedoUV = a_texcoord0;
    
    gl_Position = mul(u_modelViewProj, vec4(a_position, 1.0));
}