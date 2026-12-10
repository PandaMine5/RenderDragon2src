$input  a_color0, a_position
$output v_color0


#include "bgfx_shader.h"

uniform vec4 CloudColor;
uniform vec4 FogColor; 
uniform vec4 DistanceControl;

void main() {
  vec4 worldPos = mul(u_model[0], a_position);


  lowp float fadeStartRange = 0.90; // Fade at 90% of visibility
  lowp float fogFade = saturate(1.0 - max(length(worldPos) / DistanceControl.x - fadeStartRange, 0.0));

  vec4 cloudTint    = a_color0 * CloudColor;
       cloudTint.a *= fogFade;

  v_color0 = cloudTint;
  gl_Position = mul(u_viewProj, vec4(worldPos.xyz, 1.0));
} 