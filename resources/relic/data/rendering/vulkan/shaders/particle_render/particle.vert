#version 430 core
#extension GL_EXT_scalar_block_layout: require

layout(location = 0) in vec3 position;
layout (location = 0) out vec2 textureCoords;

struct Particle {
    vec4 color;
    vec3 position;
    float life;
    vec3 velocity;
    float collisionSize;
    vec2 scale;
    int dead;
};

layout(scalar, set = 4, binding = 0) readonly buffer ParticleBuffer {
    Particle particles[];
};

layout(push_constant) uniform pushConstant {
    int index;
    vec2 billboardSize;
    vec3 cameraUp;
    vec3 cameraRight;
} push_constants;


layout(scalar, set = 3, binding = 0) uniform SceneInfo {
    mat4 projectionMatrix;
    mat4 viewMatrix;
    vec3 cameraPos;
    int lightCount;
    vec3 ambientLightColor;
    float ambientLightStrength;
} sceneInfo;

void main() {
    int index = push_constants.index;

    vec3 particleCenter = particles[index].position;

    vec3 vertexPos = particleCenter +
        push_constants.cameraRight * position.x * push_constants.billboardSize.x +
        push_constants.cameraUp * position.y * push_constants.billboardSize.y;

    gl_Position = (sceneInfo.projectionMatrix * sceneInfo.viewMatrix) * vec4(vertexPos, 1.0f);

    textureCoords = position.xy + vec2(0.5, 0.5);
}