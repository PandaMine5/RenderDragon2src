#ifndef BGFX_FUNCTIONS_H_HEADER_GUARD
#define BGFX_FUNCTIONS_H_HEADER_GUARD

#if BGFX_SHADER_LANGUAGE_GLSL
    precision mediump float;
    precision highp   int;
#endif


#define vec2s(_x) vec2_splat(_x)
#define vec3s(_x) vec3_splat(_x)
#define vec4s(_x) vec4_splat(_x)

#define uvec2s(_x) uvec2_splat(_x)
#define uvec3s(_x) uvec3_splat(_x)
#define uvec4s(_x) uvec4_splat(_x)

ivec2 ivec2s(int _x) { return ivec2(_x, _x); }
ivec3 ivec3s(int _x) { return ivec3(_x, _x, _x); }
ivec4 ivec4s(int _x) { return ivec4(_x, _x, _x, _x); }

vec2 bvec2s(bool _x) { return vec2(_x, _x); }
vec3 bvec3s(bool _x) { return vec3(_x, _x, _x); }
vec4 bvec4s(bool _x) { return vec4(_x, _x, _x, _x); }

#endif //