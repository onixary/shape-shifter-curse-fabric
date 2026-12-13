#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
in vec2 uv;
out vec4 fragColor;
void main() {
    int slot = int(round(texture(Sampler0, uv).r * 255.0));
    if (slot < 1 || slot > 16) discard;
    fragColor = texelFetch(Sampler1, ivec2(slot - 1, 0), 0);
}
