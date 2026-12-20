#version 150
#moj_import <fog.glsl>
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform float GlintAlpha;
in float vertexDistance;
in vec2 texCoord0;
out vec4 fragColor;
void main() {
    vec4 sampleColor=texture(Sampler0,texCoord0);
    vec4 color;
    if(ColorModulator.a<0.0) {
        float brightness=max(sampleColor.r,max(sampleColor.g,sampleColor.b));
        color=vec4(vec3(brightness)*ColorModulator.rgb,sampleColor.a);
    } else color=sampleColor*ColorModulator;
    if(color.a<0.1)discard;
    float fade=linear_fog_fade(vertexDistance,FogStart,FogEnd)*GlintAlpha;
    fragColor=vec4(color.rgb*fade,color.a);
}
