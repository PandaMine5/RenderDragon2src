$input  a_position, a_texcoord0, a_color0, a_normal
$output v_albedoUV, v_color0, v_fog, v_light

#include "bgfx_shader.h"
#include "func/generic.h"
#include "func/fog.h"

uniform vec4 FogColor;
uniform vec4 FogControl;
uniform vec4 OverlayColor;
uniform vec4 TileLightColor;

void main() {
    mat4 world = u_model[0];
    vec4 worldPos = mul(world, vec4(a_position, 1.0));

    vec4 clipPos = mul(u_viewProj, vec4(worldPos.xyz, 1.0));


    float camDistance = clipPos.z;
    float fogStart = FogControl.x;
    float fogEnd   = FogControl.y;
    float renderDistance = FogControl.z;

    vec3  N = normalize(mul(world, vec4(a_normal.xyz, 0.0))).xyz;
    float L = applyEntityLighting(N, TileLightColor, OverlayColor.a);

 
    v_albedoUV = unpackAlbedo(a_texcoord0);
    v_light = vec4(TileLightColor.rgb * L, 1.0);
    v_color0 = a_color0;
    v_fog = vec4(FogColor.rgb, applyFogFade(camDistance, fogStart, fogEnd, renderDistance));

    gl_Position = clipPos;
}