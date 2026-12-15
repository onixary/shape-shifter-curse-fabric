#version 150

uniform sampler2D Sampler0;
uniform mat4 InvViewProj;
uniform vec3 Origin;
uniform float Radius;
in vec2 uv;
out vec4 fragColor;

void main() {
    float depth = texture(Sampler0, uv).r;
    // Sky has no surface. Iris hand depth occupies the very near end of the range.
    if (depth >= 1.0 || depth < 0.56) discard;
    vec4 p = InvViewProj * vec4(uv * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    float offset = abs(length(p.xyz / p.w - Origin) - Radius);
    if (offset >= 0.7) discard;
    fragColor = vec4(0.27, 0.93, 1.0, 0.9 * (1.0 - smoothstep(0.12, 0.7, offset)));
    // Respect the vanilla hand drawn between depth capture and this overlay.
    gl_FragDepth = max(0.0, depth - 0.000001);
}
