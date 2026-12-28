#version 460

layout (location = 0) in vec3 inPosition;
layout (location = 1) in vec3 inNormal;
layout (location = 2) in vec3 inTangent;
layout (location = 3) in vec3 inBitangent;
layout (location = 4) in vec2 inTexCoord;

layout(location=0) in vec3 position;
layout(location=1) in vec3 normal;
layout(location=2) in vec3 tangent;
layout(location=3) in vec3 bitangent;
layout(location=4) in vec2 texCoord;

layout(location = 0) out vec2 outTextCoord;
layout(location = 1) out flat uint outMaterialIndex;

@import Instance

layout(std430, binding = 10) buffer InstanceBuffer {
    Instance instances[];
};

void main()
{
    uint index = gl_BaseInstance + gl_InstanceID;

    Instance instance = instances[index];

    outTextCoord = texCoord;
    outMaterialIndex = instance.materialIndex;

    gl_Position = instance.modelMatrix * vec4(position, 1.0f);
}