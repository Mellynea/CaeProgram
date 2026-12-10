#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float SuppressBlack;

in vec2 localPos;
in vec4 vertexColor;
out vec4 fragColor;

void main() {
    vec2 edgeDistance = min(localPos, 1.0 - localPos);
    vec2 featherWidth = max(fwidth(localPos) * 2.0, vec2(0.000001));
    vec2 glassFade = smoothstep(vec2(0.0), featherWidth, edgeDistance);
    vec2 texel = 1.0 / vec2(textureSize(Sampler0, 0));
    vec2 inset = min(texel * 1.5, vec2(0.25));
    vec2 edgeCoverage = smoothstep(inset, inset + max(fwidth(localPos), texel), edgeDistance);
    float imageCoverage = edgeCoverage.x * edgeCoverage.y;
    vec2 gradientX = dFdx(localPos), gradientY = dFdy(localPos);
    vec2 sampleInset = min(inset + 0.75 * (abs(gradientX) + abs(gradientY)), vec2(0.49));
    if (imageCoverage == 0.0) discard;
    vec2 safeUv = clamp(localPos, sampleInset, 1.0 - sampleInset);
    vec4 original = texture(Sampler0, safeUv);
    float signal = max(original.r, max(original.g, original.b));
    float coverage = mix(1.0, smoothstep(0.0, 0.025, signal), SuppressBlack);
    if (coverage == 0.0) discard;

    vec2 pixel = 1.0 / vec2(textureSize(Sampler0, 0));
    vec3 left = texture(Sampler0, clamp(localPos - vec2(pixel.x, 0.0), sampleInset, 1.0 - sampleInset)).rgb;
    vec3 right = texture(Sampler0, clamp(localPos + vec2(pixel.x, 0.0), sampleInset, 1.0 - sampleInset)).rgb;
    vec3 above = texture(Sampler0, clamp(localPos - vec2(0.0, pixel.y), sampleInset, 1.0 - sampleInset)).rgb;
    vec3 below = texture(Sampler0, clamp(localPos + vec2(0.0, pixel.y), sampleInset, 1.0 - sampleInset)).rgb;
    vec3 average = (left + right + above + below) * 0.25;
    vec3 low = min(original.rgb, min(min(left, right), min(above, below)));
    vec3 high = max(original.rgb, max(max(left, right), max(above, below)));
    vec3 detailed = clamp(original.rgb + (original.rgb - average) * 0.18, low, high);
    // Precompose the tint and projected image to avoid drawing the full film twice.
    float glassAlpha = mix(13.0, 6.0, localPos.y) / 255.0 * coverage * glassFade.x * glassFade.y;
    vec3 glass = mix(vec3(156.0, 223.0, 255.0), vec3(115.0, 181.0, 219.0), localPos.y) / 255.0;
    float imageAlpha = original.a * coverage * vertexColor.a * ColorModulator.a;
    vec3 image = detailed * vertexColor.rgb * ColorModulator.rgb * imageAlpha;
    float blendAlpha = imageAlpha * (1.0 - SuppressBlack);
    fragColor = vec4(image + glass * glassAlpha * (1.0 - blendAlpha),
                     blendAlpha + glassAlpha * (1.0 - blendAlpha)) * imageCoverage;
}
