#version 150

uniform sampler2D Sampler0;
uniform float BlurStrength;
uniform float CenterRadius;
uniform float ExtremeIntensity;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 center = vec2(0.5, 0.5);
    vec2 direction = texCoord - center;

    float distanceFromCenter = length(direction);

    float intensity = smoothstep(
        CenterRadius * 0.5,
        0.7,
        distanceFromCenter
    );

    vec4 color = vec4(0.0);

    int SAMPLES = ExtremeIntensity > 0.0 ? 16 : 8;

    for (int i = 0; i < SAMPLES; i++) {
        float amount = float(i) / float(SAMPLES - 1);

        vec2 sampleUV = texCoord -
            direction * amount * BlurStrength * intensity;

        color += texture(Sampler0, sampleUV);
    }

    fragColor = color / float(SAMPLES);
}