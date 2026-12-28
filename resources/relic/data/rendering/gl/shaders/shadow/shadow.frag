#version 460

#extension GL_ARB_bindless_texture : require
#extension GL_ARB_gpu_shader_int64 : require

layout(location = 0) in vec2 textureCoords;
layout(location = 1) in flat uint materialIndex;

out vec2 outFragColor;

@import Material

layout(std430, binding = 1) readonly buffer MaterialBuffer {
    Material materials[];
};

layout(std430, binding = 2) buffer MapBuffer {
    uint64_t textures[];
};

void main() {
    Material material = materials[materialIndex];
    vec4 albedo;

    uint64_t albedoMap = textures[material.textureMapIdx];

    if(albedoMap != 0) {
        albedo = texture(sampler2D(albedoMap), textureCoords);
    } else {
        albedo = material.diffuse;
    }

    if(albedo.a < 0.5) {
        discard;
    }

    float depth = (gl_FragCoord.z * 2.0) - 1;
    //float depth = 0.5 * gl_FragCoord.z + 0.5;
    //float depth = gl_FragCoord.z;
    float moment1 = depth;
    float moment2 = depth * depth;

    float dx = dFdx(depth);
    float dy = dFdy(depth);
    moment2 += 0.25 * (dx * dx + dy * dy);

    outFragColor = vec2(moment1, moment2);
}