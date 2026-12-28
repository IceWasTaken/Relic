struct SceneInfo {
    mat4 projectionMatrix;
    mat4 viewMatrix;
    vec3 cameraPos;
    int lightCount;
    vec3 ambientLightColor;
    float ambientLightStrength;
};

struct Material {
    vec4 diffuse;
    vec4 specular;
    float reflectance;
    float roughnessFactor;
    float metallicFactor;
    int textureMapIdx;
    int normalMapIdx;
    int pbrMapIdx;
};

struct Instance {
    mat4 modelMatrix;
    int materialIndex;
};

struct CascadeShadow {
    mat4 shadowProjectionMatrix;
    vec4 splitDistance;
};

struct Fog {
    vec3 color;
    int activeFog;
    float density;
};

struct Light {
    vec3 position;
    float intensity;
    vec3 color;
    int directional;
};