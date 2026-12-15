#version 150
uniform mat4 WorldVP;
in vec3 Position;
in vec4 Color;
in vec2 UV0;
out vec2 uv;
flat out float id;
void main() {
    gl_Position = WorldVP * vec4(Position, 1.0);
    uv = UV0;
    id = Color.r;
}
