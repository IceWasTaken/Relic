#version 460

const vec2 scale = vec2(0.001563, -0.002778);

layout(location = 0) in vec2 position;
layout(location = 1) in vec2 textureCoords;
layout(location = 2) in vec4 color;

layout(location = 0) out vec2 outTextureCoords;
layout(location = 1) out vec4 outColor;

void main() {
    outTextureCoords = textureCoords;
    outColor = color;
    gl_Position = vec4(vec2(position * scale) + vec2(-1.0, 1.0), 0.0, 1.0);
}