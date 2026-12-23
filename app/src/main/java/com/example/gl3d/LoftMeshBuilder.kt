package com.example.gl3d

import android.opengl.GLES30
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interleaved 3D mesh stored in GPU VBO/VAO with (posX, posY, posZ, normX, normY, normZ).
 */
class GpuMesh(
    private val vaoId: Int,
    private val vboId: Int,
    val vertexCount: Int
) {
    fun draw() {
        GLES30.glBindVertexArray(vaoId)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, vertexCount)
        GLES30.glBindVertexArray(0)
    }

    fun release() {
        GLES30.glDeleteBuffers(1, intArrayOf(vboId), 0)
        GLES30.glDeleteVertexArrays(1, intArrayOf(vaoId), 0)
    }
}

/**
 * Procedural 3D primitive mesh builder for architectural fixtures and props.
 */
object LoftMeshBuilder {

    fun createUnitBox(): GpuMesh {
        val data = ArrayList<Float>(36 * 6)
        fun quad(
            nx: Float, ny: Float, nz: Float,
            ax: Float, ay: Float, az: Float,
            bx: Float, by: Float, bz: Float,
            cx: Float, cy: Float, cz: Float,
            dx: Float, dy: Float, dz: Float
        ) {
            fun v(x: Float, y: Float, z: Float) {
                data.add(x); data.add(y); data.add(z)
                data.add(nx); data.add(ny); data.add(nz)
            }
            v(ax, ay, az); v(bx, by, bz); v(cx, cy, cz)
            v(ax, ay, az); v(cx, cy, cz); v(dx, dy, dz)
        }
        val h = 0.5f
        // Front (+Z)
        quad(0f, 0f, 1f, -h, -h, h, h, -h, h, h, h, h, -h, h, h)
        // Back (-Z)
        quad(0f, 0f, -1f, h, -h, -h, -h, -h, -h, -h, h, -h, h, h, -h)
        // Left (-X)
        quad(-1f, 0f, 0f, -h, -h, -h, -h, -h, h, -h, h, h, -h, h, -h)
        // Right (+X)
        quad(1f, 0f, 0f, h, -h, h, h, -h, -h, h, h, -h, h, h, h)
        // Top (+Y)
        quad(0f, 1f, 0f, -h, h, h, h, h, h, h, h, -h, -h, h, -h)
        // Bottom (-Y)
        quad(0f, -1f, 0f, -h, -h, -h, h, -h, -h, h, -h, h, -h, -h, h)

        return uploadInterleaved(data.toFloatArray())
    }

    fun createCylinder(segments: Int = 24): GpuMesh {
        val data = ArrayList<Float>(segments * 12 * 6)
        val halfH = 0.5f
        val r = 0.5f

        fun v(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float) {
            data.add(x); data.add(y); data.add(z)
            data.add(nx); data.add(ny); data.add(nz)
        }

        for (i in 0 until segments) {
            val a0 = (2.0 * PI * i / segments).toFloat()
            val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)

            // Side wall
            v(c0 * r, -halfH, s0 * r, c0, 0f, s0)
            v(c1 * r, -halfH, s1 * r, c1, 0f, s1)
            v(c1 * r, halfH, s1 * r, c1, 0f, s1)

            v(c0 * r, -halfH, s0 * r, c0, 0f, s0)
            v(c1 * r, halfH, s1 * r, c1, 0f, s1)
            v(c0 * r, halfH, s0 * r, c0, 0f, s0)

            // Top cap
            v(0f, halfH, 0f, 0f, 1f, 0f)
            v(c1 * r, halfH, s1 * r, 0f, 1f, 0f)
            v(c0 * r, halfH, s0 * r, 0f, 1f, 0f)

            // Bottom cap
            v(0f, -halfH, 0f, 0f, -1f, 0f)
            v(c0 * r, -halfH, s0 * r, 0f, -1f, 0f)
            v(c1 * r, -halfH, s1 * r, 0f, -1f, 0f)
        }
        return uploadInterleaved(data.toFloatArray())
    }

    fun createCone(segments: Int = 20): GpuMesh {
        val data = ArrayList<Float>(segments * 6 * 6)
        val r = 0.5f
        val halfH = 0.5f

        fun v(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float) {
            data.add(x); data.add(y); data.add(z)
            data.add(nx); data.add(ny); data.add(nz)
        }

        for (i in 0 until segments) {
            val a0 = (2.0 * PI * i / segments).toFloat()
            val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            val cm = cos((a0 + a1) * 0.5f); val sm = sin((a0 + a1) * 0.5f)

            v(c0 * r, -halfH, s0 * r, c0, 0.45f, s0)
            v(c1 * r, -halfH, s1 * r, c1, 0.45f, s1)
            v(0f, halfH, 0f, cm, 0.45f, sm)

            v(0f, -halfH, 0f, 0f, -1f, 0f)
            v(c0 * r, -halfH, s0 * r, 0f, -1f, 0f)
            v(c1 * r, -halfH, s1 * r, 0f, -1f, 0f)
        }
        return uploadInterleaved(data.toFloatArray())
    }

    fun createSphere(stacks: Int = 14, slices: Int = 22, halfOnly: Boolean = false): GpuMesh {
        val data = ArrayList<Float>()
        val maxStack = if (halfOnly) stacks / 2 else stacks
        val r = 0.5f

        fun emit(phi: Float, theta: Float) {
            val nx = sin(phi) * cos(theta)
            val ny = cos(phi)
            val nz = sin(phi) * sin(theta)
            data.add(nx * r); data.add(ny * r); data.add(nz * r)
            data.add(nx); data.add(ny); data.add(nz)
        }

        for (i in 0 until maxStack) {
            val phi0 = (PI * i / stacks).toFloat()
            val phi1 = (PI * (i + 1) / stacks).toFloat()
            for (j in 0 until slices) {
                val theta0 = (2.0 * PI * j / slices).toFloat()
                val theta1 = (2.0 * PI * (j + 1) / slices).toFloat()

                emit(phi0, theta0); emit(phi1, theta0); emit(phi1, theta1)
                emit(phi0, theta0); emit(phi1, theta1); emit(phi0, theta1)
            }
        }

        // Flat cap if hemisphere (e.g., sliced orange half)
        if (halfOnly) {
            for (j in 0 until slices) {
                val t0 = (2.0 * PI * j / slices).toFloat()
                val t1 = (2.0 * PI * (j + 1) / slices).toFloat()
                data.add(0f); data.add(0f); data.add(0f); data.add(0f); data.add(-1f); data.add(0f)
                data.add(cos(t0) * r); data.add(0f); data.add(sin(t0) * r); data.add(0f); data.add(-1f); data.add(0f)
                data.add(cos(t1) * r); data.add(0f); data.add(sin(t1) * r); data.add(0f); data.add(-1f); data.add(0f)
            }
        }

        return uploadInterleaved(data.toFloatArray())
    }

    /**
     * Smooth 3D torus lying in the X-Y plane (ideal for the 3D brass ship's porthole bezel on the door!).
     */
    fun createTorus(majorRadius: Float = 0.5f, minorRadius: Float = 0.10f, majorSegs: Int = 28, minorSegs: Int = 14): GpuMesh {
        val data = ArrayList<Float>()

        fun emit(u: Float, v: Float) {
            val cu = cos(u); val su = sin(u)
            val cv = cos(v); val sv = sin(v)
            val x = (majorRadius + minorRadius * cv) * cu
            val y = (majorRadius + minorRadius * cv) * su
            val z = minorRadius * sv
            val nx = cv * cu
            val ny = cv * su
            val nz = sv
            data.add(x); data.add(y); data.add(z)
            data.add(nx); data.add(ny); data.add(nz)
        }

        for (i in 0 until majorSegs) {
            val u0 = (2.0 * PI * i / majorSegs).toFloat()
            val u1 = (2.0 * PI * (i + 1) / majorSegs).toFloat()
            for (j in 0 until minorSegs) {
                val v0 = (2.0 * PI * j / minorSegs).toFloat()
                val v1 = (2.0 * PI * (j + 1) / minorSegs).toFloat()
                emit(u0, v0); emit(u1, v0); emit(u1, v1)
                emit(u0, v0); emit(u1, v1); emit(u0, v1)
            }
        }
        return uploadInterleaved(data.toFloatArray())
    }

    private fun uploadInterleaved(vertices: FloatArray): GpuMesh {
        val vao = IntArray(1)
        val vbo = IntArray(1)
        GLES30.glGenVertexArrays(1, vao, 0)
        GLES30.glGenBuffers(1, vbo, 0)

        GLES30.glBindVertexArray(vao[0])
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo[0])

        val buffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(vertices)
        buffer.position(0)

        GLES30.glBufferData(
            GLES30.GL_ARRAY_BUFFER,
            vertices.size * 4,
            buffer,
            GLES30.GL_STATIC_DRAW
        )

        val stride = 6 * 4
        // aPosition (location = 0)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, stride, 0)
        // aNormal (location = 1)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, stride, 3 * 4)

        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
        GLES30.glBindVertexArray(0)

        return GpuMesh(vao[0], vbo[0], vertices.size / 6)
    }
}
