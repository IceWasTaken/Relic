#version 460

layout(set = 1, binding = 0) uniform CenterUniform {
    vec3 color;
} colorUniform;

layout(location = 0) out vec4 fragColor;

void main() {
    fragColor = vec4(colorUniform.color, 1.0f);
}