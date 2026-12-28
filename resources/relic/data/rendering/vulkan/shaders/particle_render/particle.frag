#version 460
#extension GL_EXT_buffer_reference: require
#extension GL_EXT_buffer_reference2: enable
#extension GL_EXT_scalar_block_layout: require

layout(location = 0) in vec2 textureCoords;

layout(location = 0) out vec4 fragColor;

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

layout(binding = 0) uniform sampler2D sprite;

layout(push_constant) uniform pushConstant {
    int index;
} push_constants;



void main() {
    int index = push_constants.index;

    if(particles[index].dead == 1) {
        discard;
    }

    fragColor = (texture(sprite, textureCoords) * particles[index].color) * particles[index].life;
}