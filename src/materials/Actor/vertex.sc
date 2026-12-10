$input  a_position, a_indices, a_texcoord0, a_color0, a_normal
$output v_albedoUV, v_color0, v_fog, v_light, v_clipPosition, v_worldPosition

#include "bgfx_shader.h"
#include "func/generic.h"
#include "func/fog.h"

uniform mat4 Bones[8];
uniform vec4 FogColor;
uniform vec4 FogControl;
uniform vec4 OverlayColor;
uniform vec4 TileLightColor;
uniform vec4 UVAnimation;
 
void main() {
    mat4 model = mul(u_model[0], Bones[int(a_indices)]);
    vec4 worldPos = mul(model, vec4(a_position, 1.0));

    vec4 clipPos = mul(u_viewProj, vec4(worldPos.xyz, 1.0));

    vec3  N = normalize(mul(model, vec4(a_normal.xyz, 0.0))).xyz; 
    float L = applyEntityLighting(N, TileLightColor, OverlayColor.a);


    float camDistance = clipPos.z;
    float fogStart = FogControl.x;
    float fogEnd   = FogControl.y;
    float renderDistance = FogControl.z;


    v_albedoUV = UVAnimation.xy + a_texcoord0 * UVAnimation.zw;
    v_light  = vec4(TileLightColor.rgb * L, 1.0);
    v_color0 = a_color0;
    v_fog = vec4(FogColor.rgb, applyFogFade(camDistance, fogStart, fogEnd, renderDistance));
    v_clipPosition = clipPos;
    v_worldPosition = worldPos.xyz;
    
    gl_Position = clipPos;
}