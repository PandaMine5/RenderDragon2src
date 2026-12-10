$input  a_position, a_color0, a_texcoord0, a_texcoord1
$output v_albedoUV, v_lightmapUV, v_color0, v_fog, v_clipPosition, v_worldPosition, v_ditheringAndMaskTinting

#include "bgfx_shader.h"
#include "func/generic.h"
#include "func/fog.h"

uniform vec4 FogAndDistanceControl;
uniform vec4 FogColor;
uniform vec4 MeshContext;
uniform vec4 RenderChunkFogAlpha;
uniform vec4 ViewPositionAndTime;


//  1-4 bit - sky light   [x]
//  4-8 bit - block light [y]
vec2 unpackLightmap(vec2 packed_uv) {
    float unpacked = round(packed_uv.y * 65535.0) * (1.0 / 16.0);

    float lm_block = fract(floor(unpacked) * 0.0625) * (16.0 / 15.0); // 0..15 → [0..1]
    float lm_sky   = fract(unpacked) * (16.0 / 15.0);                 // 0..15 → [0..1]

    return vec2(lm_block, lm_sky);
} 
 
 
void main() {
    highp vec4 worldPos = mul(u_model[0], vec4(a_position, 1.0));
    
    vec4 fogControl = (MeshContext.x > 0.5) ? vec4(0.99, 1.0, 1E5, 1E5) : FogAndDistanceControl;
    float fogStart  = fogControl.x;
    float fogEnd    = fogControl.y;
    float renderDistance = fogControl.z;
    float cameraDist = length(ViewPositionAndTime.xyz - worldPos.xyz);
    vec4 color;

    
    // For rotating light blocks & barriers, removed from RenderChunk at 26.70
    #ifdef RENDER_AS_BILLBOARDS__ON
        worldPos.xyz += 0.5; // Center
        vec3 forward = normalize(worldPos.xyz - ViewPositionAndTime.xyz);
        vec3 right   = normalize(cross(vec3(0, 1, 0), forward));
        vec3 up      = cross(forward, right);
        
        worldPos.xyz -= right * (a_color0.x - 0.5) + up * (a_color0.z - 0.5);

        color = vec4s(1.0);
    #else
        color = a_color0; 
    #endif 


    vec4 clipPos = mul(u_viewProj, vec4(worldPos.xyz, 1.0));
    

    #ifdef TRANSPARENT_PASS
        if (a_color0.a < 0.95) {
            color.a = mix(color.a, 1.0, saturate(cameraDist / fogControl.w));
        }
    #endif


    v_color0 = color;
    v_albedoUV = unpackAlbedo(a_texcoord0); 
    v_lightmapUV = unpackLightmap(a_texcoord1); 
    v_fog = vec4(FogColor.rgb, applyFogFadeAlpha(cameraDist, fogStart, fogEnd, renderDistance, RenderChunkFogAlpha.x));
    v_ditheringAndMaskTinting = vec2((uvec2(round(a_texcoord1 * 65535.0)) & 256u) != uvec2_splat(0u));
    v_clipPosition = clipPos;
    v_worldPosition = vec4(worldPos.xyz, 1.0);

    gl_Position = clipPos;
}