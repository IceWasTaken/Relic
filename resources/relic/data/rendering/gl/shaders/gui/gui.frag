#version 460

layout(location = 0) in vec2 frgTextCoords;
layout(location = 1) in vec4 frgColor;

layout(location = 0) uniform sampler2D imageSampler;

layout(location = 0) out vec4 outColor;

void main() {
    vec4 color = frgColor * texture(imageSampler, frgTextCoords);

    outColor = pow(color, vec4(2.2));
}