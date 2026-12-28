#version 460

const int MAX_TEXTURES = 1024;

layout (location = 0) in vec4 pos;
layout (location = 1) in vec3 normal;
layout (location = 2) in vec3 tangent;
layout (location = 3) in vec3 bitangent;
layout (location = 4) in vec2 textureCoords;
layout (location = 5) flat in uint materialIndex;

layout (location = 0) out vec4 outPos;
layout (location = 1) out vec4 outAlbedo;
layout (location = 2) out vec4 outNormal;
layout (location = 3) out vec4 outPBR;

struct Material {
    vec4 diffuse;
    vec4 maps;
    float reflectance;
    float roughnessFactor;
    float metallicFactor;
};


layout(set = 1, binding = 0) readonly buffer MaterialBuffer {
    Material materials[];
};

layout(set = 2, binding = 0) uniform sampler2D albedoMaps[MAX_TEXTURES];
layout(set = 2, binding = 1) uniform sampler2D normalMaps[MAX_TEXTURES];
layout(set = 2, binding = 2) uniform sampler2D pbrMaps[MAX_TEXTURES];

vec3 calculateNormals(Material material, vec3 normal, vec2 textCoords, mat3 TBN) {
    vec3 newNormal = normal;

    if(material.maps.y != 0) {
        newNormal = texture(normalMaps[materialIndex], textCoords).rgb;
        newNormal = normalize(newNormal * 2.0 - 1.0);
        newNormal = normalize(TBN * newNormal);
    }

    return newNormal;
}

void main() {
    outPos = pos;

    Material material = materials[materialIndex];

    if(material.maps.x != 0) {
        outAlbedo = texture(albedoMaps[materialIndex], textureCoords);
    } else {
        outAlbedo = material.diffuse;
    }

    if(outAlbedo.a < 0.5) {
        discard;
    }

    mat3 TBN = mat3(tangent, bitangent, normal);
    vec3 newNormal = calculateNormals(material, normal, textureCoords, TBN);
    outNormal = vec4(newNormal, 1.0);

    float ao = 0.5f;
    float roughnessFactor = 0.0f;
    float metallicFactor = 0.0f;
    if(material.maps.z != 0) {
        vec4 pbrMapValue = texture(pbrMaps[materialIndex], textureCoords);
        roughnessFactor = pbrMapValue.g;
        metallicFactor = pbrMapValue.b;
    } else {
        roughnessFactor = material.roughnessFactor;
        metallicFactor = material.metallicFactor;
    }

    outPBR = vec4(ao, roughnessFactor, metallicFactor, 1.0f);
}