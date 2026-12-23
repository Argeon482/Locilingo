package com.example.gl3d

import android.opengl.Matrix
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
    fun length(): Float = sqrt(x * x + y * y + z * z)
    fun normalized(): Vec3 {
        val len = length().coerceAtLeast(1e-6f)
        return Vec3(x / len, y / len, z / len)
    }
}

data class Aabb3D(
    val min: Vec3,
    val max: Vec3
) {
    /**
     * Slab method Ray-AABB intersection test; returns ray distance t >= 0 or null if missed.
     */
    fun intersectRay(origin: Vec3, dir: Vec3): Float? {
        var tMin = 0f
        var tMax = 100f

        val axes = arrayOf(
            Triple(origin.x, dir.x, min.x to max.x),
            Triple(origin.y, dir.y, min.y to max.y),
            Triple(origin.z, dir.z, min.z to max.z)
        )
        for ((o, d, bounds) in axes) {
            if (kotlin.math.abs(d) < 1e-6f) {
                if (o < bounds.first || o > bounds.second) return null
            } else {
                val invD = 1f / d
                var t1 = (bounds.first - o) * invD
                var t2 = (bounds.second - o) * invD
                if (t1 > t2) {
                    val tmp = t1
                    t1 = t2
                    t2 = tmp
                }
                tMin = max(tMin, t1)
                tMax = min(tMax, t2)
                if (tMin > tMax) return null
            }
        }
        return tMin
    }
}

data class CameraPose(
    val target: Vec3,
    val yawDeg: Float,
    val pitchDeg: Float,
    val distance: Float
) {
    fun eyePosition(): Vec3 {
        val yawRad = Math.toRadians(yawDeg.toDouble()).toFloat()
        val pitchRad = Math.toRadians(pitchDeg.toDouble()).toFloat()
        val horiz = distance * cos(pitchRad)
        return Vec3(
            x = target.x + horiz * sin(yawRad),
            y = target.y + distance * sin(pitchRad),
            z = target.z + horiz * cos(yawRad)
        )
    }
}

data class ProjectedPin(
    val locusId: Int,
    val screenX: Float,
    val screenY: Float,
    val isVisible: Boolean,
    val depth: Float
)

data class LoftLandmark3D(
    val locusId: Int,
    val pinAnchor: Vec3,
    val hitBox: Aabb3D,
    val closeUpPose: CameraPose,
    val spotlightPos: Vec3
)

object LoftSceneLayout {

    val heroOverviewPose = CameraPose(
        target = Vec3(0.05f, 1.05f, -0.35f),
        yawDeg = 23f,
        pitchDeg = 22f,
        distance = 7.75f
    )

    val landmarks: List<LoftLandmark3D> = listOf(
        // 1. Front Door (la puerta) — Left architectural wall with 3D brass porthole
        LoftLandmark3D(
            locusId = 1,
            pinAnchor = Vec3(-3.72f, 1.48f, 1.15f),
            hitBox = Aabb3D(Vec3(-4.08f, 0.0f, 0.42f), Vec3(-2.70f, 2.55f, 1.88f)),
            closeUpPose = CameraPose(
                target = Vec3(-3.65f, 0.96f, 1.15f),
                yawDeg = 66f,
                pitchDeg = 10f,
                distance = 3.15f
            ),
            spotlightPos = Vec3(-3.35f, 1.35f, 1.15f)
        ),
        // 2. Wall Window (la ventana) — Tall steel-mullioned loft window
        LoftLandmark3D(
            locusId = 2,
            pinAnchor = Vec3(-1.25f, 1.98f, -3.02f),
            hitBox = Aabb3D(Vec3(-2.35f, 0.68f, -3.28f), Vec3(-0.15f, 3.18f, -2.45f)),
            closeUpPose = CameraPose(
                target = Vec3(-1.25f, 1.56f, -3.05f),
                yawDeg = 14f,
                pitchDeg = 8f,
                distance = 3.40f
            ),
            spotlightPos = Vec3(-1.25f, 1.90f, -2.75f)
        ),
        // 3. Refrigerator (el refrigerador) — Brushed-charcoal architectural built-in fridge
        LoftLandmark3D(
            locusId = 3,
            pinAnchor = Vec3(-3.08f, 1.58f, -2.02f),
            hitBox = Aabb3D(Vec3(-3.70f, 0.0f, -3.12f), Vec3(-2.45f, 2.52f, -1.85f)),
            closeUpPose = CameraPose(
                target = Vec3(-3.05f, 1.05f, -2.45f),
                yawDeg = 32f,
                pitchDeg = 10f,
                distance = 3.30f
            ),
            spotlightPos = Vec3(-3.05f, 1.35f, -2.10f)
        ),
        // 4. Gas Stove (la estufa) — Honed black-slate range + hammered-copper stockpot
        LoftLandmark3D(
            locusId = 4,
            pinAnchor = Vec3(0.65f, 1.24f, -2.55f),
            hitBox = Aabb3D(Vec3(0.02f, 0.0f, -3.15f), Vec3(1.38f, 1.75f, -2.05f)),
            closeUpPose = CameraPose(
                target = Vec3(0.65f, 0.88f, -2.55f),
                yawDeg = 12f,
                pitchDeg = 22f,
                distance = 2.50f
            ),
            spotlightPos = Vec3(0.65f, 1.25f, -2.40f)
        ),
        // 5. Sink (el fregadero) — Undermount stone basin + matte-black gooseneck faucet
        LoftLandmark3D(
            locusId = 5,
            pinAnchor = Vec3(2.42f, 1.22f, -2.58f),
            hitBox = Aabb3D(Vec3(1.75f, 0.45f, -3.15f), Vec3(3.12f, 1.62f, -2.08f)),
            closeUpPose = CameraPose(
                target = Vec3(2.40f, 0.86f, -2.55f),
                yawDeg = -16f,
                pitchDeg = 24f,
                distance = 2.38f
            ),
            spotlightPos = Vec3(2.42f, 1.20f, -2.45f)
        ),
        // 6. Coffee Counter (la taza) — Slate espresso peninsula + stoneware mug
        LoftLandmark3D(
            locusId = 6,
            pinAnchor = Vec3(3.08f, 1.26f, -0.35f),
            hitBox = Aabb3D(Vec3(2.55f, 0.0f, -1.25f), Vec3(3.68f, 1.62f, 0.55f)),
            closeUpPose = CameraPose(
                target = Vec3(3.05f, 0.90f, -0.35f),
                yawDeg = -58f,
                pitchDeg = 20f,
                distance = 2.30f
            ),
            spotlightPos = Vec3(2.95f, 1.25f, -0.35f)
        ),
        // 9. Fruit Bowl & Knife (el cuchillo) — Checked before Table so foreground tap wins!
        LoftLandmark3D(
            locusId = 9,
            pinAnchor = Vec3(0.62f, 1.06f, 0.48f),
            hitBox = Aabb3D(Vec3(0.16f, 0.78f, 0.06f), Vec3(1.06f, 1.32f, 0.92f)),
            closeUpPose = CameraPose(
                target = Vec3(0.60f, 0.72f, 0.46f),
                yawDeg = 18f,
                pitchDeg = 32f,
                distance = 1.80f
            ),
            spotlightPos = Vec3(0.62f, 1.15f, 0.48f)
        ),
        // 10. Wall Shelf (el plato) — Floating white-oak shelf + artisanal cobalt platters
        LoftLandmark3D(
            locusId = 10,
            pinAnchor = Vec3(2.35f, 2.38f, -2.82f),
            hitBox = Aabb3D(Vec3(1.48f, 1.92f, -3.22f), Vec3(3.25f, 2.86f, -2.48f)),
            closeUpPose = CameraPose(
                target = Vec3(2.35f, 2.02f, -2.85f),
                yawDeg = -10f,
                pitchDeg = 10f,
                distance = 2.55f
            ),
            spotlightPos = Vec3(2.35f, 2.35f, -2.62f)
        ),
        // 8. Wooden Chair (la silla) — Mid-century sculptural oak & leather chair
        LoftLandmark3D(
            locusId = 8,
            pinAnchor = Vec3(-1.58f, 0.92f, 1.08f),
            hitBox = Aabb3D(Vec3(-2.12f, 0.0f, 0.56f), Vec3(-1.05f, 1.22f, 1.62f)),
            closeUpPose = CameraPose(
                target = Vec3(-1.55f, 0.56f, 1.08f),
                yawDeg = 42f,
                pitchDeg = 20f,
                distance = 2.45f
            ),
            spotlightPos = Vec3(-1.55f, 1.05f, 1.08f)
        ),
        // 7. Dining Table (la mesa) — Architectural white-oak slab dining table
        LoftLandmark3D(
            locusId = 7,
            pinAnchor = Vec3(-0.36f, 1.00f, 0.72f),
            hitBox = Aabb3D(Vec3(-1.22f, 0.0f, -0.02f), Vec3(1.12f, 0.92f, 1.38f)),
            closeUpPose = CameraPose(
                target = Vec3(-0.18f, 0.62f, 0.68f),
                yawDeg = 22f,
                pitchDeg = 27f,
                distance = 3.05f
            ),
            spotlightPos = Vec3(-0.20f, 1.25f, 0.68f)
        )
    )

    private val byId: Map<Int, LoftLandmark3D> = landmarks.associateBy { it.locusId }

    fun get(locusId: Int): LoftLandmark3D? = byId[locusId]

    fun projectPoint(
        worldPoint: Vec3,
        vpMatrix: FloatArray,
        viewportWidth: Int,
        viewportHeight: Int
    ): Triple<Float, Float, Float>? {
        if (viewportWidth <= 0 || viewportHeight <= 0) return null
        val input = floatArrayOf(worldPoint.x, worldPoint.y, worldPoint.z, 1f)
        val clip = FloatArray(4)
        Matrix.multiplyMV(clip, 0, vpMatrix, 0, input, 0)
        if (clip[3] <= 0.05f) return null
        val ndcX = clip[0] / clip[3]
        val ndcY = clip[1] / clip[3]
        val ndcZ = clip[2] / clip[3]
        if (ndcZ < -1f || ndcZ > 1f) return null
        val screenX = (ndcX * 0.5f + 0.5f) * viewportWidth
        val screenY = (1f - (ndcY * 0.5f + 0.5f)) * viewportHeight
        return Triple(screenX, screenY, ndcZ)
    }

    fun screenPointToRay(
        screenX: Float,
        screenY: Float,
        viewportWidth: Int,
        viewportHeight: Int,
        invVpMatrix: FloatArray
    ): Pair<Vec3, Vec3>? {
        if (viewportWidth <= 0 || viewportHeight <= 0) return null
        val ndcX = (2f * screenX) / viewportWidth - 1f
        val ndcY = 1f - (2f * screenY) / viewportHeight

        val nearClip = floatArrayOf(ndcX, ndcY, -1f, 1f)
        val farClip = floatArrayOf(ndcX, ndcY, 1f, 1f)
        val nearWorld = FloatArray(4)
        val farWorld = FloatArray(4)
        Matrix.multiplyMV(nearWorld, 0, invVpMatrix, 0, nearClip, 0)
        Matrix.multiplyMV(farWorld, 0, invVpMatrix, 0, farClip, 0)

        if (kotlin.math.abs(nearWorld[3]) < 1e-6f || kotlin.math.abs(farWorld[3]) < 1e-6f) return null
        val near = Vec3(nearWorld[0] / nearWorld[3], nearWorld[1] / nearWorld[3], nearWorld[2] / nearWorld[3])
        val far = Vec3(farWorld[0] / farWorld[3], farWorld[1] / farWorld[3], farWorld[2] / farWorld[3])
        return near to (far - near).normalized()
    }
}
