#version 460

const int MAX_TEXTURES = 1000;

layout(location = 0) in vec2 textureCoords;
layout(location = 1) in flat uint materialIndex;

layout(location = 0) out vec2 outFragColor;

@import Material

layout(set = 1, binding = 0) readonly buffer MaterialBuffer {
    Material materials[];
};

layout(set = 2, binding = 0) uniform sampler2D albedoMaps[MAX_TEXTURES];
layout(set = 2, binding = 1) uniform sampler2D normalMaps[MAX_TEXTURES];
layout(set = 2, binding = 2) uniform sampler2D pbrMaps[MAX_TEXTURES];

void main() {
    Material material = materials[materialIndex];
    vec4 albedo;

    if(material.maps.x != 0) {
        albedo = texture(albedoMaps[materialIndex], textureCoords);
    } else {
        albedo = material.diffuse;
    }

    if(albedo.a < 0.5) {
        discard;
    }

    float depth = (gl_FragCoord.z * 2.0) - 1;
    float moment1 = depth;
    float moment2 = depth * depth;

    float dx = dFdx(depth);
    float dy = dFdy(depth);
    moment2 += 0.25 * (dx * dx + dy * dy);

    outFragColor = vec2(moment1, moment2);
}