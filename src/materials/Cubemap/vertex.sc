$input  a_position
$output v_albedoUV

#include "bgfx_shader.h"

uniform mediump mat4 CubemapRotation;


void main() {
    vec4 worldPos = mul(u_model[0], vec4(a_position, 1.0));

    
    // Rotates panorama when "Screen Animations" enabled
    v_albedoUV  = mul(CubemapRotation, vec4(worldPos.xyz, 0.0)).xyz;

    gl_Position = mul(u_viewProj, mul(worldPos, 1.0));
}