#version 460

layout (location = 0) out vec2 outTextureCoord;

void main() {
    outTextureCoord = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
    gl_Position = vec4(outTextureCoord.x * 2.0f - 1.0f, outTextureCoord.y * - 2.0f + 1.0f, 0.0f, 1.0f);
    outTextureCoord.y = outTextureCoord.y * -1;
}