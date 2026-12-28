#version 460
#extension GL_EXT_buffer_reference: require
#extension GL_EXT_buffer_reference2: enable
#extension GL_EXT_scalar_block_layout: require

layout (location = 0) in vec3 inPosition;
layout (location = 1) in vec3 inNormal;
layout (location = 2) in vec3 inTangent;
layout (location = 3) in vec3 inBitangent;
layout (location = 4) in vec2 inTexCoord;

layout (location = 0) out vec4 outPos;
layout (location = 1) out vec3 outNormal;
layout (location = 2) out vec3 outTangent;
layout (location = 3) out vec3 outBitangent;
layout (location = 4) out vec2 outTextureCoords;
layout (location = 5) out uint outMaterialIndex;

struct Vertex {
    vec3 inPosition;
    vec3 inNormal;
    vec3 inTangent;
    vec3 inBitangent;
    vec2 inTexCoord;
};

struct SceneInfo {
    mat4 projectionMatrix;
    mat4 viewMatrix;
    vec3 cameraPos;
    int lightCount;
    vec3 ambientLightColor;
    float ambientLightStrength;
};

struct Instance {
    mat4 modelMatrix;
    int materialIndex;
};

layout(set = 0, binding = 0) readonly buffer SceneInfoBuffer {
    SceneInfo sceneInfo;
};

layout(std430, buffer_reference, buffer_reference_align=16) buffer InstanceBuffer {
    Instance[] instances;
};

layout(push_constant) uniform pushConstant {
    InstanceBuffer instancesDataBuffer;
} push_constants;

void main() {
    Instance instance = push_constants.instancesDataBuffer.instances[gl_InstanceIndex];

    mat4 modelMatrix = instance.modelMatrix;

    vec3 inPos = inPosition;

    vec4 worldPos = modelMatrix * vec4(inPos, 1);
    mat3 mNormal  = transpose(inverse(mat3(modelMatrix)));

    outPos = worldPos;
    outNormal = mNormal * normalize(inNormal);
    outTangent = mNormal * normalize(inTangent);
    outBitangent = mNormal * normalize(inBitangent);
    outTextureCoords = inTexCoord;
    outMaterialIndex = instance.materialIndex;

    gl_Position = sceneInfo.projectionMatrix * sceneInfo.viewMatrix * worldPos;
}