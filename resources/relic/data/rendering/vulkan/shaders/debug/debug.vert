#version 460
#extension GL_EXT_buffer_reference: require
#extension GL_EXT_buffer_reference2: enable
#extension GL_EXT_scalar_block_layout: require

layout(location = 0) in vec3 inPos;

layout(set = 0, binding = 0) uniform ViewUniform {
    mat4 viewMatrix;
} viewUniform;

layout(set = 1, binding = 0) uniform CenterUniform {
    mat4 centerPos;
} centerUniform;


layout(set = 2, binding = 0) uniform ProjUniform {
    mat4 projectionMatrix;
} projUniform;

void main() {
    vec4 worldPos = centerUniform.centerPos * vec4(inPos, 1);
    gl_Position = (projUniform.projectionMatrix * viewUniform.viewMatrix * worldPos);
}