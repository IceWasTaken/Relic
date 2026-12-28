#version 460
#extension GL_EXT_buffer_reference: require
#extension GL_EXT_buffer_reference2: enable
#extension GL_EXT_scalar_block_layout: require

layout (location = 0) in vec3 inPosition;
layout (location = 1) in vec3 inNormal;
layout (location = 2) in vec3 inTangent;
layout (location = 3) in vec3 inBitangent;
layout (location = 4) in vec2 inTexCoord;

layout(location = 0) out vec2 outTextCoord;
layout(location = 1) out flat uint outMaterialIndex;

struct Instance {
    mat4 modelMatrix;
    int materialIndex;
};

layout(std430, buffer_reference, buffer_reference_align=16) buffer InstancesDataBuffer {
    Instance[] instances;
};


layout(push_constant) uniform pushConstant {
    InstancesDataBuffer instancesDataBuffer;
} push_constants;


void main()
{
    uint entityIndex = gl_InstanceIndex;

    InstancesDataBuffer instancesDataBuffer = push_constants.instancesDataBuffer;
    Instance instance = instancesDataBuffer.instances[entityIndex];

    outTextCoord = inTexCoord;
    outMaterialIndex = instance.materialIndex;

    gl_Position = instance.modelMatrix * vec4(inPosition, 1.0f);
}