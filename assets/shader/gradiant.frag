#version 120

#ifdef GL_ES
precision mediump float;
#endif

uniform vec4 u_mainColor;
uniform vec4 u_spotColor;
uniform vec2 u_spotPos;   // normalized 0..1
uniform float u_falloff;  // controls softness

varying vec2 v_texCoords;

void main() {
    float dist = distance(v_texCoords, u_spotPos);
    float t = clamp(pow(dist, u_falloff), 0.0, 1.0);
    gl_FragColor = mix(u_spotColor, u_mainColor, t);
}
