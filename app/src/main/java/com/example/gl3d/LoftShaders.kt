package com.example.gl3d

import android.opengl.GLES30
import android.util.Log

/**
 * Custom GLSL ES 3.00 procedural architectural PBR-style surface shader and 3D particle shader.
 * Optimized for 60fps across both mobile GPUs and cloud Android emulators while rendering
 * honed dark slate veining, quarter-sawn white oak grain, brushed blackened steel, antique brass,
 * warm translucent glass, and multi-light chiaroscuro atmosphere.
 */
object LoftShaders {

    const val MAT_PLASTER = 0
    const val MAT_SLATE = 1
    const val MAT_OAK = 2
    const val MAT_STEEL = 3
    const val MAT_BRASS_COPPER = 4
    const val MAT_GLASS = 5
    const val MAT_CERAMIC = 6
    const val MAT_EMISSIVE = 7

    val ARCHITECTURAL_VERTEX_SHADER = """
        #version 300 es
        precision highp float;

        layout(location = 0) in vec3 aPosition;
        layout(location = 1) in vec3 aNormal;

        uniform mat4 uMVP;
        uniform mat4 uModel;
        uniform mat3 uNormalMatrix;

        out vec3 vWorldPos;
        out vec3 vNormal;

        void main() {
            vec4 world = uModel * vec4(aPosition, 1.0);
            vWorldPos = world.xyz;
            vNormal = normalize(uNormalMatrix * aNormal);
            gl_Position = uMVP * vec4(aPosition, 1.0);
        }
    """.trimIndent()

    val ARCHITECTURAL_FRAGMENT_SHADER = """
        #version 300 es
        precision mediump float;

        in vec3 vWorldPos;
        in vec3 vNormal;

        uniform vec4 uBaseColor;
        uniform int uMaterialType;
        uniform float uRoughness;
        uniform float uMetallic;
        uniform float uTime;

        uniform vec3 uCameraPos;
        uniform vec3 uSunDir;
        uniform vec3 uSunColor;
        uniform vec3 uSkyAmbient;
        uniform vec3 uGroundAmbient;
        uniform vec3 uFogColor;
        uniform float uWarmLightStrength;

        uniform vec3 uPointPos0;
        uniform vec3 uPointColor0;
        uniform vec3 uPointPos1;
        uniform vec3 uPointColor1;
        uniform vec3 uPointPos2;
        uniform vec3 uPointColor2;

        uniform float uDimFactor;
        uniform vec3 uFocusPos;
        uniform float uFocusRadius;

        out vec4 fragColor;

        float hash21(vec2 p) {
            p = fract(p * vec2(123.34, 456.21));
            p += dot(p, p + 45.32);
            return fract(p.x * p.y);
        }

        float noise2(vec2 p) {
            vec2 i = floor(p);
            vec2 f = fract(p);
            f = f * f * (3.0 - 2.0 * f);
            float a = hash21(i);
            float b = hash21(i + vec2(1.0, 0.0));
            float c = hash21(i + vec2(0.0, 1.0));
            float d = hash21(i + vec2(1.0, 1.0));
            return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
        }

        float fbm2(vec2 p) {
            return noise2(p) * 0.65 + noise2(p * 2.13) * 0.35;
        }

        vec3 evalPointLight(vec3 lightPos, vec3 lightCol, vec3 pos, vec3 N, vec3 V, vec3 albedo, float rough, float metal) {
            vec3 L = lightPos - pos;
            float dist = length(L);
            L /= max(dist, 0.001);
            float atten = 1.0 / (1.0 + 0.34 * dist + 0.16 * dist * dist);
            float ndl = max(dot(N, L), 0.0);
            vec3 H = normalize(L + V);
            float specPow = mix(84.0, 10.0, rough);
            float spec = pow(max(dot(N, H), 0.0), specPow) * mix(0.35, 1.15, metal);
            vec3 specCol = mix(vec3(1.0), albedo, metal);
            return lightCol * atten * (albedo * ndl * (1.0 - metal * 0.55) + specCol * spec * 0.65);
        }

        void main() {
            vec3 N = normalize(vNormal);
            vec3 V = normalize(uCameraPos - vWorldPos);
            vec3 albedo = uBaseColor.rgb;
            float alpha = uBaseColor.a;
            float rough = clamp(uRoughness, 0.06, 0.96);
            float metal = clamp(uMetallic, 0.0, 1.0);

            // Emissive architectural light, flames, water, or LED strips
            if (uMaterialType == 7) {
                float shimmer = 0.94 + 0.06 * sin(uTime * 6.5 + vWorldPos.x * 12.0 + vWorldPos.y * 9.0);
                vec3 em = albedo * shimmer;
                if (uDimFactor > 0.01) {
                    float fd = length(vWorldPos - uFocusPos);
                    float spot = 1.0 - smoothstep(uFocusRadius * 0.5, uFocusRadius * 1.4, fd);
                    em *= mix(1.0 - uDimFactor * 0.65, 1.08, spot);
                }
                fragColor = vec4(em, alpha);
                return;
            }

            // Procedural 3D world-space architectural materials
            if (uMaterialType == 0) {
                float grain = fbm2(vWorldPos.xy * 2.2 + vWorldPos.zy * 2.2);
                albedo *= mix(0.91, 1.07, grain);
            } else if (uMaterialType == 1) {
                vec2 uv = vWorldPos.xz * 1.25 + vWorldPos.xy * 0.35;
                float vein = fbm2(uv * 2.6);
                float subtleVein = smoothstep(0.55, 0.72, vein);
                albedo = mix(albedo * 0.92, albedo * 1.18 + vec3(0.03), subtleVein);
                if (abs(vWorldPos.y) < 0.03 && abs(N.y) > 0.85) {
                    vec2 tile = fract(vWorldPos.xz * 0.95);
                    float seam = step(0.978, tile.x) + step(0.978, tile.y);
                    albedo = mix(albedo, albedo * 0.58, clamp(seam, 0.0, 1.0));
                    rough = mix(rough, 0.85, clamp(seam, 0.0, 1.0));
                }
            } else if (uMaterialType == 2) {
                float coord = (vWorldPos.x + vWorldPos.z) * 7.0 + fbm2(vWorldPos.xz * 2.8 + vWorldPos.xy * 2.0) * 2.2;
                float rings = 0.5 + 0.5 * sin(coord * 3.14159);
                float fineFibers = noise2(vec2(vWorldPos.x * 24.0 + vWorldPos.z * 24.0, vWorldPos.y * 4.5));
                albedo *= mix(0.84, 1.08, rings * 0.65 + fineFibers * 0.35);
            } else if (uMaterialType == 3) {
                float brush = noise2(vec2(vWorldPos.y * 38.0, (vWorldPos.x + vWorldPos.z) * 3.0));
                albedo *= mix(0.93, 1.08, brush);
            } else if (uMaterialType == 4) {
                float hammer = fbm2(vWorldPos.xy * 12.0 + vWorldPos.yz * 12.0);
                albedo *= mix(0.89, 1.12, hammer);
            } else if (uMaterialType == 5) {
                float fresnel = pow(1.0 - max(dot(N, V), 0.0), 3.0);
                vec3 glassCol = mix(albedo, uSkyAmbient * 1.45 + vec3(0.20, 0.24, 0.28), fresnel);
                alpha = clamp(alpha + fresnel * 0.42, 0.16, 0.92);
                albedo = glassCol;
            } else if (uMaterialType == 6) {
                float glaze = noise2(vWorldPos.xz * 10.0 + vWorldPos.xy * 10.0);
                albedo *= mix(0.96, 1.04, glaze);
            }

            float wallEdgeX = smoothstep(-4.0, -3.55, vWorldPos.x);
            float wallEdgeZ = smoothstep(-3.2, -2.75, vWorldPos.z);
            float floorAo = smoothstep(0.0, 0.28, vWorldPos.y);
            float ao = mix(0.68, 1.0, wallEdgeX * 0.45 + 0.55) *
                       mix(0.68, 1.0, wallEdgeZ * 0.45 + 0.55) *
                       mix(0.78, 1.0, floorAo);

            float hemi = N.y * 0.5 + 0.5;
            vec3 ambient = mix(uGroundAmbient, uSkyAmbient, hemi) * albedo * ao;

            vec3 L = normalize(uSunDir);
            float ndl = max(dot(N, L), 0.0);
            vec3 H = normalize(L + V);
            float specPow = mix(96.0, 12.0, rough);
            float spec = pow(max(dot(N, H), 0.0), specPow);
            float fresnel = pow(1.0 - max(dot(N, V), 0.0), 4.0);

            vec3 specColor = mix(vec3(0.96, 0.95, 0.92), albedo, metal);
            vec3 directSun = uSunColor * (
                albedo * ndl * (1.0 - metal * 0.6) +
                specColor * spec * mix(0.32, 1.35, metal)
            );

            vec3 rim = uSkyAmbient * fresnel * mix(0.28, 0.85, metal) * (0.45 + 0.55 * hemi);

            vec3 pointSum =
                evalPointLight(uPointPos0, uPointColor0 * uWarmLightStrength, vWorldPos, N, V, albedo, rough, metal) +
                evalPointLight(uPointPos1, uPointColor1 * uWarmLightStrength, vWorldPos, N, V, albedo, rough, metal) +
                evalPointLight(uPointPos2, uPointColor2, vWorldPos, N, V, albedo, rough, metal);

            vec3 color = ambient + directSun + pointSum + rim;

            if (uDimFactor > 0.01) {
                float fd = length(vWorldPos - uFocusPos);
                float spot = 1.0 - smoothstep(uFocusRadius * 0.45, uFocusRadius * 1.45, fd);
                float dimMul = mix(1.0 - uDimFactor * 0.68, 1.18, spot);
                color *= dimMul;
                color += vec3(0.22, 0.16, 0.08) * spot * fresnel * uDimFactor;
            }

            float camDist = length(uCameraPos - vWorldPos);
            float fog = smoothstep(8.5, 19.0, camDist) * 0.35;
            color = mix(color, uFogColor, fog);

            color = (color * (2.51 * color + 0.03)) / (color * (2.43 * color + 0.59) + 0.14);
            color = pow(clamp(color, 0.0, 1.0), vec3(1.0 / 2.15));

            fragColor = vec4(color, alpha);
        }
    """.trimIndent()

    val PARTICLE_VERTEX_SHADER = """
        #version 300 es
        precision highp float;

        layout(location = 0) in vec3 aPosition;
        layout(location = 1) in vec4 aColor;
        layout(location = 2) in float aSize;

        uniform mat4 uVP;
        uniform float uViewportHeight;

        out vec4 vColor;

        void main() {
            vec4 clip = uVP * vec4(aPosition, 1.0);
            gl_Position = clip;
            float dist = max(clip.w, 0.4);
            gl_PointSize = clamp((aSize * uViewportHeight) / dist, 2.5, 42.0);
            vColor = aColor;
        }
    """.trimIndent()

    val PARTICLE_FRAGMENT_SHADER = """
        #version 300 es
        precision mediump float;

        in vec4 vColor;
        out vec4 fragColor;

        void main() {
            vec2 c = gl_PointCoord - vec2(0.5);
            float r = length(c);
            if (r > 0.5) discard;
            float soft = smoothstep(0.5, 0.08, r);
            fragColor = vec4(vColor.rgb, vColor.a * soft);
        }
    """.trimIndent()

    fun compileProgram(vertexSrc: String, fragmentSrc: String): Int {
        val vs = compileShader(GLES30.GL_VERTEX_SHADER, vertexSrc)
        val fs = compileShader(GLES30.GL_FRAGMENT_SHADER, fragmentSrc)
        val program = GLES30.glCreateProgram()
        GLES30.glAttachShader(program, vs)
        GLES30.glAttachShader(program, fs)
        GLES30.glLinkProgram(program)

        val linked = IntArray(1)
        GLES30.glGetProgramiv(program, GLES30.GL_LINK_STATUS, linked, 0)
        if (linked[0] == 0) {
            Log.e("LoftShaders", "Link error: ${GLES30.glGetProgramInfoLog(program)}")
            GLES30.glDeleteProgram(program)
            return 0
        }
        GLES30.glDeleteShader(vs)
        GLES30.glDeleteShader(fs)
        return program
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, src)
        GLES30.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            Log.e("LoftShaders", "Compile error ($type): ${GLES30.glGetShaderInfoLog(shader)}")
            GLES30.glDeleteShader(shader)
            return 0
        }
        return shader
    }
}
