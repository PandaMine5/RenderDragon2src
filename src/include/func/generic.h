#ifndef ACTOR_HEADER_GUARD
#define ACTOR_HEADER_GUARD


// Unpack albedo's UV from a packed 16bit
vec2 unpackAlbedo(vec2 albedo_uv) {
    vec2 unorm_uv = round(albedo_uv * 65535.0);

    vec2 unpacked = (2.0 * unorm_uv - 2.0 - 65532.0 * step(32768.0, unorm_uv)) * (1.0 / 65535.0);

    return unpacked;
} 


bool applyDithering(vec4 clipPos, vec3 worldPos, vec3 cameraPos, vec4 ditherParams, vec4 ditherRange) {
    lowp float ditherSize = ditherRange.z;
    vec2 screenCoords = floor((clipPos.xy / clipPos.w * 0.5 + 0.5) * ditherParams.xy / ditherSize) * ditherSize;

    // Dither resolution %
    vec2 a100 = floor(screenCoords);
    vec2 a50  = floor(screenCoords * 0.50);
    vec2 a25  = floor(screenCoords * 0.25);

    float bayerPattern = fract(a25.x  * 0.5 + a25.y  * a25.y  * 0.75) * 0.0625 +   // 0.25 * 0.25
                         fract(a50.x  * 0.5 + a50.y  * a50.y  * 0.75) * 0.25   +
                         fract(a100.x * 0.5 + a100.y * a100.y * 0.75) + 0.0078125; // 1/128


    // GLSL:  mat[col][row]
    // HLSL:  mat[row][col]

    #if BGFX_SHADER_LANGUAGE_GLSL
        vec3 cameraDir = -normalize(vec3(u_view[0][2], u_view[1][2], u_view[2][2]));
    #else
        vec3 cameraDir = -normalize(vec3(u_view[2][0], u_view[2][1], u_view[2][2]));
    #endif

    lowp float startDitherFade = ditherRange.x;
    lowp float endDitherFade   = ditherRange.y;
    lowp float distance = dot(cameraDir, worldPos - cameraPos);
    
    return smoothstep(startDitherFade, endDitherFade, distance) <= bayerPattern;
}

vec3 getCubemapFace(vec3 cubemap_uv) {
    vec3 dir = normalize(cubemap_uv);
    
    dir.x *= -1.0; // Flip
    return dir;
}


vec2 applyGlintUV(vec2 glint_uv, float offset, float rotation, vec2 scale) {
    float rcos = cos(rotation);
    float rsin = sin(rotation);

    // Center pivot point
    vec2 uv = mul(glint_uv - 0.5, mat2(rcos, -rsin, rsin, rcos));
    uv.x += offset;

    return (uv + 0.5) * scale;
}

vec4 applyGlint(vec4 albedo, vec4 layer_uv, sampler2D glintTexture, vec4 glintColor, vec4 tileLightColor) {
    vec4 layer1 = texture2D(glintTexture, fract(layer_uv.xy)).rgbr;
    vec4 layer2 = texture2D(glintTexture, fract(layer_uv.zw)).rgbr;
    vec4 glint  = (layer1 + layer2) * glintColor;

    glint = vec4( glint.rgb * glint.rgb, abs(glint.a)) + 
            vec4(albedo.rgb, 0.0);

    return glint * tileLightColor;
}


vec4 applyMultiColorChange(vec4 albedo, vec3 changeColor, vec3 multiplicativeTintColor) {
    vec2 colorMask = albedo.rg;

    albedo.rgb = colorMask.rrr * changeColor.rgb;
    albedo.rgb = mix(albedo.rgb, colorMask.ggg * multiplicativeTintColor.rgb, ceil(colorMask.g));

    return albedo;
}


vec4 applyMultiTexture(sampler2D texture1, sampler2D texture2, vec2 uv, vec4 matColor) {
    vec4 tex1 = matColor * texture2D(texture1, uv);

    #ifdef MASKED_MULTITEXTURE__ON
        vec4 tex2 = texture2D(texture2, uv);
        float maskedTexture = float((tex2.r + tex2.g + tex2.b) * (1.0 - tex2.a) > 0.0);

        tex1 = mix(tex2, tex1, maskedTexture);
    #endif

    return tex1;
}


bool shouldDiscardAlpha(vec3 albedo, float alpha, float epsilon) {
    bool result = false;

    #ifdef EMISSIVE__EMISSIVE
        result = dot(vec4(albedo, alpha), vec4_splat(1.0)) < epsilon;
    #endif

    #ifdef EMISSIVE__EMISSIVE_ONLY
        result = alpha < epsilon || alpha > 1.0 - epsilon;
    #endif

    

    #if !defined(CHANGE_COLOR__OFF) && defined(EMISSIVE__OFF)
        result = alpha < epsilon;
    #endif

    #if  defined(CHANGE_COLOR__OFF) && defined(EMISSIVE__OFF)
        result = alpha < 0.5;
    #endif

    return result;
}


float applyEntityLighting(vec3 N, vec4 lightDir, float overlayAlpha) {
    #ifdef FANCY__ON
        N.y *= lightDir.w;

        const float xFactor = -0.1;
        const float yFactor =  0.275;
        const float zFactor =  0.1;

        float ambient = 0.45 + overlayAlpha * 0.35;

        float xLight = (N.x * N.x) * xFactor;
        float yLight = (1.0 + N.y) * yFactor;
        float zLight = (N.z * N.z) * zFactor;

        return ambient + xLight + yLight + zLight;
    #else
        return 1.0;
    #endif
}

#endif //