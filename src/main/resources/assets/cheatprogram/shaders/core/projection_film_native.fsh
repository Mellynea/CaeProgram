#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float SuppressBlack;

in vec2 localPos;
in vec4 vertexColor;
out vec4 fragColor;

void main() {
    vec2 texel = 1.0 / vec2(textureSize(Sampler0, 0));
    vec2 edgeDistance = min(localPos, 1.0 - localPos);
    vec2 inset = min(texel * 1.5, vec2(0.25));
    vec2 feather = max(fwidth(localPos), texel);
    vec2 edgeCoverage = smoothstep(inset, inset + feather, edgeDistance);
    float coverage = edgeCoverage.x * edgeCoverage.y;
    if (coverage == 0.0) discard;

    // Native pixels keep their existing filtering, color and blend behavior.
    // Exclude only the outer source row/column and its sampling footprint.
    vec2 safeUv = clamp(localPos, inset, 1.0 - inset);
    vec4 color = texture(Sampler0, safeUv) * vertexColor * ColorModulator;
    fragColor = vec4(color.rgb * color.a, color.a * (1.0 - SuppressBlack)) * coverage;
}
