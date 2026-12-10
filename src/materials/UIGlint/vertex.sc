$input  a_position, a_texcoord0
$output v_albedoUV, v_glintUV

#include "bgfx_shader.h"
#include "func/generic.h"

uniform vec4 UVRotation;
uniform vec4 UVScale;
uniform vec4 UVOffset;

void main() {
    vec4 glintuv; 

    glintuv.xy = applyGlintUV(a_texcoord0, UVOffset.x, UVRotation.z, UVScale.xy); // Layer #1
    glintuv.zw = applyGlintUV(a_texcoord0, UVOffset.y, UVRotation.w, UVScale.xy); // Layer #2
    
    
    v_glintUV  = glintuv;
    v_albedoUV = a_texcoord0;
    
    gl_Position = mul(u_modelViewProj, vec4(a_position, 1.0));
}