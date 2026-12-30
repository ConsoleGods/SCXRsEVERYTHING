#version 150

uniform sampler2D DiffuseSampler;   // the screen
uniform sampler2D TrailSampler;     // the last frame of this effect

uniform vec2 OutSize;
uniform float Trip;                 // seconds
uniform float Strength;             // 0 = sober, 1 = full trip
uniform float Distort;              // "Distortion Effects" slider
uniform float Trail;                // how much of the last frame stays

in vec2 texCoord;

out vec4 fragColor;

const float TAU = 6.2831853;

// mirrored at the borders, so the bent picture never wraps around to the other side of the screen
vec3 screen(vec2 uv) {
    return texture(DiffuseSampler, 1.0 - abs(1.0 - abs(uv))).rgb;
}

vec3 rainbow(float h) {
    return 0.5 + 0.5 * cos(TAU * (h + vec3(0.0, 0.67, 0.33)));
}

// turns every colour around the colour wheel, greys stay grey
vec3 hueTurn(vec3 c, float turn) {
    float a = TAU * turn;
    vec3 k = vec3(0.57735);
    return c * cos(a) + cross(k, c) * sin(a) + k * dot(k, c) * (1.0 - cos(a));
}

void main() {
    float t = Trip, warp = Strength * Distort;
    float aspect = OutSize.x / OutSize.y;
    vec2 p = (texCoord - 0.5) * vec2(aspect, 1.0);
    float r = length(p);

    // breathing zoom, a slow swirl at the edges and wavy walls
    float swirl = warp * 0.07 * sin(t * 0.45) * r;
    vec2 q = mat2(cos(swirl), sin(swirl), -sin(swirl), cos(swirl)) * p;
    q *= 1.0 - warp * (0.055 + 0.025 * sin(t * 0.9));
    q += warp * 0.0085 * vec2(sin(q.y * 9.0 + t * 1.3) + 0.6 * sin(q.y * 21.0 - t * 1.9), cos(q.x * 8.0 - t * 1.1) + 0.6 * cos(q.x * 19.0 + t * 1.7));
    vec2 uv = q / vec2(aspect, 1.0) + 0.5;

    // colour fringes that slowly turn around
    vec2 split = warp * (0.0022 + 0.007 * r) * vec2(cos(t * 0.7) / aspect, sin(t * 0.7));
    vec3 c = vec3(screen(uv + split).r, screen(uv).g, screen(uv - split).b);

    // dreamy glow around bright things
    vec3 glow = vec3(0.0);
    for (int i = 0; i < 12; i++) {
        float a = TAU * float(i) / 12.0, d = (i % 2 == 0) ? 0.008 : 0.018;
        vec3 g = screen(uv + d * vec2(cos(a) / aspect, sin(a)));
        glow += g * g;
    }
    glow /= 12.0;

    // rainbow bands flowing out from the middle, bent by angle, waves and brightness. Slow on purpose: no flashing
    float lum = dot(c, vec3(0.299, 0.587, 0.114));
    float band = 0.75 * r - 0.09 * t + 0.10 * sin(p.x * 3.0 + t * 0.5) + 0.10 * sin(p.y * 4.0 - t * 0.4) + 0.35 * lum;
    vec3 hue = rainbow(band);

    vec3 turned = hueTurn(c, 0.18 * sin(t * 0.35 + r * 3.0));
    vec3 vivid = max(mix(vec3(dot(turned, vec3(0.333))), turned, 1.55), 0.0);
    vec3 painted = hue * (0.10 + 1.35 * lum);                       // gives stone, snow and night sky their colour
    vec3 trip = mix(vivid, painted, 0.52) + glow * (0.18 + 0.32 * hue);
    trip += hue * 0.10 * smoothstep(0.45, 1.0, r);                  // coloured edges

    vec3 col = mix(screen(uv), trip, Strength);
    col = mix(clamp(col, 0.0, 1.0), texture(TrailSampler, texCoord).rgb, clamp(Trail, 0.0, 0.92));
    fragColor = vec4(col, 1.0);
}
