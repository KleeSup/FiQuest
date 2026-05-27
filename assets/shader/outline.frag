#ifdef GL_ES
precision mediump float;
#endif

varying vec4 v_color;
varying vec2 v_texCoords;

uniform sampler2D u_texture;
uniform vec2 u_texelSize;    // 1.0 / textureSize
uniform vec4 u_outlineColor;
uniform float u_outlineWidth; // in texels, e.g. 1.0

void main() {
    vec4 texColor = texture2D(u_texture, v_texCoords);

    // Sample the 4 cardinal neighbours
    float up    = texture2D(u_texture, v_texCoords + vec2(0.0,  u_outlineWidth) * u_texelSize).a;
    float down  = texture2D(u_texture, v_texCoords + vec2(0.0, -u_outlineWidth) * u_texelSize).a;
    float left  = texture2D(u_texture, v_texCoords + vec2(-u_outlineWidth, 0.0) * u_texelSize).a;
    float right = texture2D(u_texture, v_texCoords + vec2( u_outlineWidth, 0.0) * u_texelSize).a;

    // A pixel is on the outline if it's transparent but a neighbour is opaque
    float maxNeighbour = max(max(up, down), max(left, right));
    float isOutline = (1.0 - texColor.a) * step(0.1, maxNeighbour);

    gl_FragColor = mix(v_color * texColor, u_outlineColor, isOutline);
}
