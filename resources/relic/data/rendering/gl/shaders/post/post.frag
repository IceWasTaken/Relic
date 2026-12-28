#version 460 core

layout (location = 0) in vec2 inTextureCoords;

layout(binding = 0) uniform sampler2D inputSampler;

out vec4 outFragColor;

//const vec2 targetResolution = vec2(320.0, 240.0);
//const vec2 targetResolution = vec2(640.0, 480.0);
//const vec2 targetResolution = vec2(1280.0, 960.0);

void main() {
    //vec2 uv = floor(inTextureCoords * targetResolution) / targetResolution;

    //vec2 distortion = vec2(0.08, 0.06);

    //vec4 color = texture2D(inputSampler, uv);

    //color.r = floor(color.r * 31.0 + 0.5) / 31.0;
    //color.g = floor(color.g * 31.0 + 0.5) / 31.0;
    //color.b = floor(color.b * 31.0 + 0.5) / 31.0;


    //float vignette = uv.x * uv.x + uv.y * uv.y;
    //color.rgb *= 1.0 - (vignette * 0.4);

    //outFragColor = color;

    outFragColor = texture(inputSampler, inTextureCoords);
}