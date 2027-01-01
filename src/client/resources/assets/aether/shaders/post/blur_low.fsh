#version 330

uniform sampler2D InSampler;
uniform sampler2D PrevSampler;

in vec2 texCoord;
out vec4 fragColor;

// Mixes the new frame with what was shown last frame.
void main() {
    fragColor = vec4(mix(texture(InSampler, texCoord).rgb, texture(PrevSampler, texCoord).rgb, 0.35), 1.0);
}
