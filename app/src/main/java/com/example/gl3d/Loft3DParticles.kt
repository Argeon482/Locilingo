package com.example.gl3d

import android.opengl.GLES30
import com.example.KitchenGameEngine
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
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
 * Real-time 3D OpenGL ES 3.0 point-sprite particle engine synchronized across all 10 rooms
 * (kitchen steam/frost/embers/bubbles, living room hearth sparks, bathroom shower mist,
 * laundry steam/suds, rooftop grill smoke & fountain droplets, and ambient architectural dust).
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
            when (engine.activeRoomId) {
                1 -> emitKitchenParticles(engine)
                3 -> emitLivingRoomParticles(engine)
                7 -> emitBathroomParticles(engine)
                8 -> emitLaundryParticles(engine)
                9 -> emitTerraceParticles(engine)
                else -> emitGeneralRoomPulseParticles(engine)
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

    private fun emitKitchenParticles(engine: KitchenGameEngine) {
        if (engine.doorOpen && rng.nextFloat() < 0.55f) {
            emit(-3.45f + randRange(-0.22f, 0.22f), 1.25f + randRange(-0.45f, 0.45f), 1.15f + randRange(-0.30f, 0.30f), 0.22f + rng.nextFloat() * 0.18f, randRange(-0.04f, 0.08f), randRange(-0.08f, 0.08f), 1.0f, 0.86f, 0.55f, 0.65f, 0.09f, 1.2f)
        }
        if (engine.windowOpen) {
            emit(-1.25f + randRange(-0.75f, 0.75f), 1.95f + randRange(-0.55f, 0.55f), -2.95f, randRange(0.10f, 0.32f), randRange(-0.08f, 0.06f), 0.45f + rng.nextFloat() * 0.35f, 0.88f, 0.94f, 1.0f, 0.45f, 0.085f, 1.4f)
        }
        if (engine.fridgeOpen) {
            emit(-3.05f + randRange(-0.32f, 0.32f), 1.35f + randRange(-0.40f, 0.35f), -2.02f, randRange(-0.08f, 0.12f), -0.18f - rng.nextFloat() * 0.12f, 0.16f + rng.nextFloat() * 0.12f, 0.74f, 0.91f, 1.0f, 0.52f, 0.13f, 1.2f)
        }
        if (engine.stoveLit) {
            emit(0.65f + randRange(-0.14f, 0.14f), 1.22f, -2.55f + randRange(-0.12f, 0.12f), randRange(-0.05f, 0.05f), 0.36f + rng.nextFloat() * 0.18f, randRange(-0.05f, 0.05f), 0.95f, 0.96f, 0.98f, 0.34f, 0.22f, 1.35f)
            if (rng.nextFloat() < 0.45f) {
                emit(0.65f + randRange(-0.18f, 0.18f), 0.96f, -2.55f + randRange(-0.15f, 0.15f), randRange(-0.14f, 0.14f), 0.42f + rng.nextFloat() * 0.22f, randRange(-0.14f, 0.14f), 1.0f, 0.66f, 0.22f, 0.85f, 0.07f, 0.55f)
            }
        }
        if (engine.sinkRunning) {
            emit(2.42f + randRange(-0.20f, 0.20f), 0.92f, -2.58f + randRange(-0.14f, 0.14f), randRange(-0.08f, 0.08f), 0.24f + rng.nextFloat() * 0.18f, randRange(-0.08f, 0.08f), 0.78f, 0.94f, 1.0f, 0.58f, 0.11f, 1.15f)
        }
        if (engine.coffeeWarm) {
            emit(3.04f + randRange(-0.06f, 0.06f), 1.08f, -0.35f + randRange(-0.06f, 0.06f), randRange(-0.04f, 0.04f), 0.26f + rng.nextFloat() * 0.12f, randRange(-0.04f, 0.04f), 0.98f, 0.94f, 0.88f, 0.36f, 0.16f, 1.25f)
        }
        if (engine.tableCrumbPulse > 0.45f) {
            repeat(2) {
                emit(-0.35f + randRange(-0.14f, 0.14f), 0.94f, 0.70f + randRange(-0.12f, 0.12f), randRange(-0.45f, 0.45f), 0.35f + rng.nextFloat() * 0.25f, randRange(-0.45f, 0.45f), 0.86f, 0.65f, 0.36f, 0.92f, 0.065f, 1.4f, -1.6f, 0.83f)
            }
        }
        if (engine.knifeSlashTimer > 0.50f) {
            emit(0.62f + randRange(-0.06f, 0.06f), 0.92f, 0.48f + randRange(-0.06f, 0.06f), randRange(-0.45f, 0.45f), 0.42f + rng.nextFloat() * 0.28f, randRange(-0.45f, 0.45f), 1.0f, 0.68f, 0.18f, 0.88f, 0.07f, 0.65f, -1.8f, 0.83f)
        }
        if (engine.platterGlintTimer > 0.35f) {
            emit(2.35f + randRange(-0.26f, 0.26f), 2.38f + randRange(-0.12f, 0.18f), -2.74f, randRange(-0.08f, 0.08f), 0.10f, 0.08f, 0.98f, 0.90f, 0.66f, 0.78f, 0.10f, 0.75f)
        }
    }

    private fun emitLivingRoomParticles(engine: KitchenGameEngine) {
        if (engine.slotAnim[0] > 0.2f || rng.nextFloat() < 0.25f) {
            emit(-3.46f + randRange(-0.14f, 0.14f), 0.56f, 0.55f + randRange(-0.22f, 0.22f), randRange(0.02f, 0.12f), 0.35f + rng.nextFloat() * 0.25f, randRange(-0.08f, 0.08f), 1.0f, 0.64f, 0.22f, 0.82f, 0.075f, 0.75f)
        }
        if (engine.slotAnim[8] > 0.2f) {
            emit(2.75f, 0.98f, 0.25f, randRange(-0.03f, 0.03f), 0.24f, randRange(-0.03f, 0.03f), 1.0f, 0.84f, 0.40f, 0.68f, 0.065f, 0.70f)
        }
    }

    private fun emitBathroomParticles(engine: KitchenGameEngine) {
        if (engine.slotAnim[0] > 0.2f) {
            emit(-3.30f + randRange(-0.28f, 0.28f), 0.22f, -1.65f + randRange(-0.28f, 0.28f), randRange(-0.12f, 0.12f), 0.32f, randRange(-0.12f, 0.12f), 0.84f, 0.94f, 1.0f, 0.38f, 0.18f, 1.2f)
        }
        if (engine.slotAnim[3] > 0.2f) {
            emit(-0.65f + randRange(-0.55f, 0.55f), 0.68f, 0.35f + randRange(-0.25f, 0.25f), randRange(-0.05f, 0.05f), 0.22f, randRange(-0.05f, 0.05f), 0.92f, 0.96f, 1.0f, 0.34f, 0.20f, 1.35f)
        }
    }

    private fun emitLaundryParticles(engine: KitchenGameEngine) {
        if (engine.slotAnim[5] > 0.2f) {
            emit(1.05f + randRange(-0.18f, 0.18f), 1.02f, 0.25f, randRange(-0.06f, 0.06f), 0.32f, randRange(-0.06f, 0.06f), 0.94f, 0.96f, 0.98f, 0.38f, 0.18f, 1.15f)
        }
        if (engine.slotAnim[0] > 0.2f) {
            emit(-3.10f + randRange(-0.14f, 0.14f), 0.54f, -1.82f, randRange(-0.06f, 0.06f), 0.16f, 0.08f, 0.78f, 0.94f, 1.0f, 0.55f, 0.09f, 0.95f)
        }
    }

    private fun emitTerraceParticles(engine: KitchenGameEngine) {
        if (engine.slotAnim[0] > 0.2f) {
            emit(-3.20f + randRange(-0.22f, 0.22f), 0.98f, -1.65f + randRange(-0.16f, 0.16f), randRange(-0.06f, 0.06f), 0.36f, randRange(-0.06f, 0.06f), 0.88f, 0.86f, 0.84f, 0.34f, 0.22f, 1.45f)
        }
        if (engine.slotAnim[7] > 0.2f || rng.nextFloat() < 0.35f) {
            emit(2.25f + randRange(-0.20f, 0.20f), 0.86f, -1.75f + randRange(-0.20f, 0.20f), randRange(-0.18f, 0.18f), 0.26f, randRange(-0.18f, 0.18f), 0.68f, 0.90f, 1.0f, 0.62f, 0.085f, 0.85f, -1.2f, 0.52f)
        }
    }

    private fun emitGeneralRoomPulseParticles(engine: KitchenGameEngine) {
        val landmarks = LoftSceneLayout.landmarksForRoom(engine.activeRoomId)
        for (i in 0 until 10) {
            if (engine.slotPulse[i] > 0.55f) {
                val targetId = (engine.activeRoomId - 1) * 10 + i + 1
                val sp = landmarks.firstOrNull { it.locusId == targetId }?.spotlightPos ?: continue
                emit(sp.x + randRange(-0.18f, 0.18f), sp.y + randRange(-0.10f, 0.20f), sp.z + randRange(-0.18f, 0.18f), randRange(-0.10f, 0.10f), 0.24f, randRange(-0.10f, 0.10f), 1.0f, 0.88f, 0.56f, 0.72f, 0.09f, 0.85f)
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
            r = 0.98f, g = 0.90f, b = 0.72f, alpha = 0.30f,
            size = 0.052f + rng.nextFloat() * 0.030f,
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
