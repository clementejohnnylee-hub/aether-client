#version 330

uniform sampler2D InSampler;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec3 c = texture(InSampler, texCoord).rgb;
    fragColor = vec4(mix(vec3(dot(c, vec3(0.299, 0.587, 0.114))), c, 0.0), 1.0);
}
