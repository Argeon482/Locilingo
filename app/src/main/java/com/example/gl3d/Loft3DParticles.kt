package com.example.gl3d

import android.opengl.GLES30
import com.example.KitchenGameEngine
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private class Particle3D(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var r: Float,
    var g: Float,
    var b: Float,
    var baseAlpha: Float,
    var size: Float,
    var life: Float,
    var maxLife: Float,
    var gravity: Float = 0f,
    var floorY: Float = 0.02f
)

/**
 * Real-time 3D OpenGL ES 3.0 point-sprite particle engine synchronized with the loft kitchen's
 * 10 interactive fixtures (sunlight dust motes, steam, frost, embers, bubbles, crumbs, sparks).
 */
class Loft3DParticles {

    private val particles = ArrayList<Particle3D>(MAX_PARTICLES)
    private val rng = Random(2026)
    private var ambientTimer = 0f
    private var fxTimer = 0f

    private var program = 0
    private var vao = 0
    private var vbo = 0
    private var uVpLoc = -1
    private var uHeightLoc = -1

    private val vertexData = FloatArray(MAX_PARTICLES * FLOATS_PER_PARTICLE)
    private val vertexBuffer = ByteBuffer.allocateDirect(vertexData.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()

    init {
        repeat(24) { spawnAmbientDust(initialRandomLife = true) }
    }

    fun initGl() {
        program = LoftShaders.compileProgram(
            LoftShaders.PARTICLE_VERTEX_SHADER,
            LoftShaders.PARTICLE_FRAGMENT_SHADER
        )
        uVpLoc = GLES30.glGetUniformLocation(program, "uVP")
        uHeightLoc = GLES30.glGetUniformLocation(program, "uViewportHeight")

        val vaos = IntArray(1)
        val vbos = IntArray(1)
        GLES30.glGenVertexArrays(1, vaos, 0)
        GLES30.glGenBuffers(1, vbos, 0)
        vao = vaos[0]
        vbo = vbos[0]

        GLES30.glBindVertexArray(vao)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo)
        GLES30.glBufferData(
            GLES30.GL_ARRAY_BUFFER,
            vertexData.size * 4,
            null,
            GLES30.GL_DYNAMIC_DRAW
        )

        val stride = FLOATS_PER_PARTICLE * 4
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, stride, 0)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 4, GLES30.GL_FLOAT, false, stride, 3 * 4)
        GLES30.glEnableVertexAttribArray(2)
        GLES30.glVertexAttribPointer(2, 1, GLES30.GL_FLOAT, false, stride, 7 * 4)

        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
        GLES30.glBindVertexArray(0)
    }

    fun step(dt: Float, engine: KitchenGameEngine) {
        ambientTimer += dt
        if (ambientTimer >= 0.28f) {
            ambientTimer = 0f
            if (particles.size < MAX_PARTICLES - 25) {
                spawnAmbientDust(initialRandomLife = false)
            }
        }

        fxTimer += dt
        if (fxTimer >= 0.11f) {
            fxTimer = 0f
            // #1 Open brass-porthole door warm dust sparkles
            if (engine.doorOpen && rng.nextFloat() < 0.55f) {
                emit(
                    x = -3.45f + randRange(-0.22f, 0.22f),
                    y = 1.25f + randRange(-0.45f, 0.45f),
                    z = 1.15f + randRange(-0.30f, 0.30f),
                    vx = 0.22f + rng.nextFloat() * 0.18f,
                    vy = randRange(-0.04f, 0.08f),
                    vz = randRange(-0.08f, 0.08f),
                    r = 1.0f, g = 0.86f, b = 0.55f, alpha = 0.65f,
                    size = 0.09f, maxLife = 1.2f
                )
            }
            // #2 Open loft window breeze motes
            if (engine.windowOpen) {
                emit(
                    x = -1.25f + randRange(-0.75f, 0.75f),
                    y = 1.95f + randRange(-0.55f, 0.55f),
                    z = -2.95f,
                    vx = randRange(0.10f, 0.32f),
                    vy = randRange(-0.08f, 0.06f),
                    vz = 0.45f + rng.nextFloat() * 0.35f,
                    r = 0.88f, g = 0.94f, b = 1.0f, alpha = 0.45f,
                    size = 0.085f, maxLife = 1.4f
                )
            }
            // #3 Open fridge cold frost mist
            if (engine.fridgeOpen) {
                emit(
                    x = -3.05f + randRange(-0.32f, 0.32f),
                    y = 1.35f + randRange(-0.40f, 0.35f),
                    z = -2.02f,
                    vx = randRange(-0.08f, 0.12f),
                    vy = -0.18f - rng.nextFloat() * 0.12f,
                    vz = 0.16f + rng.nextFloat() * 0.12f,
                    r = 0.74f, g = 0.91f, b = 1.0f, alpha = 0.52f,
                    size = 0.13f, maxLife = 1.2f
                )
            }
            // #4 Lit gas stove steam & warm embers
            if (engine.stoveLit) {
                emit(
                    x = 0.65f + randRange(-0.14f, 0.14f),
                    y = 1.22f,
                    z = -2.55f + randRange(-0.12f, 0.12f),
                    vx = randRange(-0.05f, 0.05f),
                    vy = 0.36f + rng.nextFloat() * 0.18f,
                    vz = randRange(-0.05f, 0.05f),
                    r = 0.95f, g = 0.96f, b = 0.98f, alpha = 0.34f,
                    size = 0.22f, maxLife = 1.35f
                )
                if (rng.nextFloat() < 0.45f) {
                    emit(
                        x = 0.65f + randRange(-0.18f, 0.18f),
                        y = 0.96f,
                        z = -2.55f + randRange(-0.15f, 0.15f),
                        vx = randRange(-0.14f, 0.14f),
                        vy = 0.42f + rng.nextFloat() * 0.22f,
                        vz = randRange(-0.14f, 0.14f),
                        r = 1.0f, g = 0.66f, b = 0.22f, alpha = 0.85f,
                        size = 0.07f, maxLife = 0.55f
                    )
                }
            }
            // #5 Running sink translucent bubbles
            if (engine.sinkRunning) {
                emit(
                    x = 2.42f + randRange(-0.20f, 0.20f),
                    y = 0.92f,
                    z = -2.58f + randRange(-0.14f, 0.14f),
                    vx = randRange(-0.08f, 0.08f),
                    vy = 0.24f + rng.nextFloat() * 0.18f,
                    vz = randRange(-0.08f, 0.08f),
                    r = 0.78f, g = 0.94f, b = 1.0f, alpha = 0.58f,
                    size = 0.11f, maxLife = 1.15f
                )
            }
            // #6 Warm stoneware espresso mug steam
            if (engine.coffeeWarm) {
                emit(
                    x = 3.04f + randRange(-0.06f, 0.06f),
                    y = 1.08f,
                    z = -0.35f + randRange(-0.06f, 0.06f),
                    vx = randRange(-0.04f, 0.04f),
                    vy = 0.26f + rng.nextFloat() * 0.12f,
                    vz = randRange(-0.04f, 0.04f),
                    r = 0.98f, g = 0.94f, b = 0.88f, alpha = 0.36f,
                    size = 0.16f, maxLife = 1.25f
                )
            }
            // #7 Bread crumbs tumbling onto the oak dining table
            if (engine.tableCrumbPulse > 0.45f) {
                repeat(2) {
                    emit(
                        x = -0.35f + randRange(-0.14f, 0.14f),
                        y = 0.94f,
                        z = 0.70f + randRange(-0.12f, 0.12f),
                        vx = randRange(-0.45f, 0.45f),
                        vy = 0.35f + rng.nextFloat() * 0.25f,
                        vz = randRange(-0.45f, 0.45f),
                        r = 0.86f, g = 0.65f, b = 0.36f, alpha = 0.92f,
                        size = 0.065f, maxLife = 1.4f, gravity = -1.6f, floorY = 0.83f
                    )
                }
            }
            // #9 Citrus droplets when chef's knife slices orange
            if (engine.knifeSlashTimer > 0.50f) {
                emit(
                    x = 0.62f + randRange(-0.06f, 0.06f),
                    y = 0.92f,
                    z = 0.48f + randRange(-0.06f, 0.06f),
                    vx = randRange(-0.45f, 0.45f),
                    vy = 0.42f + rng.nextFloat() * 0.28f,
                    vz = randRange(-0.45f, 0.45f),
                    r = 1.0f, g = 0.68f, b = 0.18f, alpha = 0.88f,
                    size = 0.07f, maxLife = 0.65f, gravity = -1.8f, floorY = 0.83f
                )
            }
            // #10 Glaze sheen glint on wall platter
            if (engine.platterGlintTimer > 0.35f) {
                emit(
                    x = 2.35f + randRange(-0.26f, 0.26f),
                    y = 2.38f + randRange(-0.12f, 0.18f),
                    z = -2.74f,
                    vx = randRange(-0.08f, 0.08f),
                    vy = 0.10f,
                    vz = 0.08f,
                    r = 0.98f, g = 0.90f, b = 0.66f, alpha = 0.78f,
                    size = 0.10f, maxLife = 0.75f
                )
            }
        }

        val it = particles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.life += dt
            if (p.life >= p.maxLife) {
                it.remove()
                continue
            }
            p.vy += p.gravity * dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.z += p.vz * dt
            if (p.gravity < 0f && p.y <= p.floorY) {
                p.y = p.floorY
                p.vy = -p.vy * 0.32f
                p.vx *= 0.65f
                p.vz *= 0.65f
            }
        }
    }

    fun draw(vpMatrix: FloatArray, viewportHeight: Int) {
        if (program == 0 || particles.isEmpty()) return

        val count = particles.size.coerceAtMost(MAX_PARTICLES)
        var idx = 0
        for (i in 0 until count) {
            val p = particles[i]
            val t = (p.life / p.maxLife).coerceIn(0f, 1f)
            val env = sin(t * PI.toFloat())
            vertexData[idx++] = p.x
            vertexData[idx++] = p.y
            vertexData[idx++] = p.z
            vertexData[idx++] = p.r
            vertexData[idx++] = p.g
            vertexData[idx++] = p.b
            vertexData[idx++] = p.baseAlpha * env
            vertexData[idx++] = p.size
        }

        vertexBuffer.position(0)
        vertexBuffer.put(vertexData, 0, count * FLOATS_PER_PARTICLE)
        vertexBuffer.position(0)

        GLES30.glUseProgram(program)
        GLES30.glUniformMatrix4fv(uVpLoc, 1, false, vpMatrix, 0)
        GLES30.glUniform1f(uHeightLoc, viewportHeight.toFloat())

        GLES30.glDepthMask(false)
        GLES30.glBindVertexArray(vao)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo)
        GLES30.glBufferSubData(
            GLES30.GL_ARRAY_BUFFER,
            0,
            count * FLOATS_PER_PARTICLE * 4,
            vertexBuffer
        )
        GLES30.glDrawArrays(GLES30.GL_POINTS, 0, count)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
        GLES30.glBindVertexArray(0)
        GLES30.glDepthMask(true)
    }

    private fun spawnAmbientDust(initialRandomLife: Boolean) {
        val maxLife = 4.5f + rng.nextFloat() * 3.5f
        emit(
            x = randRange(-2.6f, 2.4f),
            y = randRange(0.55f, 2.85f),
            z = randRange(-2.5f, 1.8f),
            vx = 0.04f + rng.nextFloat() * 0.05f,
            vy = randRange(-0.02f, 0.03f),
            vz = 0.03f + rng.nextFloat() * 0.04f,
            r = 0.98f, g = 0.90f, b = 0.72f, alpha = 0.34f,
            size = 0.055f + rng.nextFloat() * 0.035f,
            maxLife = maxLife,
            initialLife = if (initialRandomLife) rng.nextFloat() * maxLife else 0f
        )
    }

    private fun emit(
        x: Float, y: Float, z: Float,
        vx: Float, vy: Float, vz: Float,
        r: Float, g: Float, b: Float, alpha: Float,
        size: Float, maxLife: Float,
        gravity: Float = 0f, floorY: Float = 0.02f,
        initialLife: Float = 0f
    ) {
        if (particles.size >= MAX_PARTICLES) {
            particles.removeAt(0)
        }
        particles.add(
            Particle3D(x, y, z, vx, vy, vz, r, g, b, alpha, size, initialLife, maxLife, gravity, floorY)
        )
    }

    private fun randRange(min: Float, max: Float): Float = min + rng.nextFloat() * (max - min)

    companion object {
        private const val MAX_PARTICLES = 140
        private const val FLOATS_PER_PARTICLE = 8
    }
}
