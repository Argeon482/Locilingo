package com.example.gl3d

import android.opengl.Matrix
import kotlin.math.abs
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
            if (abs(d) < 1e-6f) {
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
    val spotlightPos: Vec3,
    val pickBias: Float = 0f
)

object LoftSceneLayout {

    /**
     * Balanced architectural loft overview pose centered so all 10 fixtures (far-left #1
     * to far-right #10) remain clearly framed and comfortably tappable.
     */
    val heroOverviewPose = CameraPose(
        target = Vec3(0.0f, 1.05f, -0.35f),
        yawDeg = 12f,
        pitchDeg = 24f,
        distance = 8.25f
    )

    /**
     * Generous mid-range spotlight framing pose used during Find It Spotlight Hints so corner
     * and side fixtures (such as #10 Espresso Counter / la taza) glide smoothly into plain sight
     * without over-zooming or trapping the user's camera.
     */
    fun spotlightFramingPose(roomId: Int, locusId: Int): CameraPose {
        val lm = get(locusId) ?: return heroOverviewPose
        val sp = lm.spotlightPos
        val yaw = when {
            sp.x > 2.0f -> -24f
            sp.x > 0.8f -> -6f
            sp.x < -2.2f -> 36f
            sp.x < -0.8f -> 20f
            else -> 12f
        }
        return CameraPose(
            target = Vec3(
                x = sp.x * 0.72f,
                y = sp.y.coerceIn(0.85f, 1.75f),
                z = (sp.z * 0.60f).coerceIn(-2.2f, 1.2f)
            ),
            yawDeg = yaw,
            pitchDeg = 21f,
            distance = 4.95f
        )
    }

    /**
     * Helper to build a well-proportioned landmark for Rooms 2–10 with generous AABB hitbox
     * and an intimate close-up camera pose aimed cleanly at the object.
     */
    private fun makeLandmark(
        id: Int,
        x: Float,
        y: Float,
        z: Float,
        hx: Float = 0.56f,
        hy: Float = 0.65f,
        hz: Float = 0.56f,
        pinOffsetY: Float = 0.52f,
        closeDist: Float = 2.65f,
        closeYaw: Float? = null,
        closePitch: Float = 18f,
        pickBias: Float = 0f
    ): LoftLandmark3D {
        val autoYaw = closeYaw ?: when {
            x <= -2.4f -> 38f
            x <= -0.8f -> 18f
            x >= 2.4f -> -36f
            x >= 0.8f -> -16f
            else -> 8f
        }
        return LoftLandmark3D(
            locusId = id,
            pinAnchor = Vec3(x, (y + pinOffsetY).coerceIn(0.65f, 2.75f), z),
            hitBox = Aabb3D(
                min = Vec3(x - hx, (y - hy).coerceAtLeast(0f), z - hz),
                max = Vec3(x + hx, y + hy, z + hz)
            ),
            closeUpPose = CameraPose(
                target = Vec3(x, (y - 0.08f).coerceAtLeast(0.45f), z),
                yawDeg = autoYaw,
                pitchDeg = closePitch,
                distance = closeDist
            ),
            spotlightPos = Vec3(x, y.coerceAtLeast(0.75f), z),
            pickBias = pickBias
        )
    }

    // ROOM 1: The Kitchen (La Cocina) — Reordered strictly Left -> Right (IDs 1..10)
    private val room1Kitchen: List<LoftLandmark3D> = listOf(
        // #6 Fruit Bowl & Knife (el cuchillo) — checked before Table (#5) for accurate foreground tap
        LoftLandmark3D(
            locusId = 6,
            pinAnchor = Vec3(0.62f, 1.08f, 0.48f),
            hitBox = Aabb3D(Vec3(0.16f, 0.78f, 0.06f), Vec3(1.06f, 1.32f, 0.92f)),
            closeUpPose = CameraPose(Vec3(0.60f, 0.76f, 0.46f), 18f, 30f, 1.88f),
            spotlightPos = Vec3(0.62f, 1.12f, 0.48f),
            pickBias = -0.35f
        ),
        // #1 Front Door (la puerta) — Far-left architectural wall
        LoftLandmark3D(
            locusId = 1,
            pinAnchor = Vec3(-3.72f, 1.48f, 1.15f),
            hitBox = Aabb3D(Vec3(-4.08f, 0.0f, 0.42f), Vec3(-2.70f, 2.55f, 1.88f)),
            closeUpPose = CameraPose(Vec3(-3.65f, 0.96f, 1.15f), 64f, 10f, 3.15f),
            spotlightPos = Vec3(-3.35f, 1.35f, 1.15f)
        ),
        // #2 Refrigerator (el refrigerador) — Back-left charcoal steel fridge
        LoftLandmark3D(
            locusId = 2,
            pinAnchor = Vec3(-3.08f, 1.58f, -2.02f),
            hitBox = Aabb3D(Vec3(-3.70f, 0.0f, -3.12f), Vec3(-2.45f, 2.52f, -1.85f)),
            closeUpPose = CameraPose(Vec3(-3.05f, 1.05f, -2.45f), 32f, 10f, 3.30f),
            spotlightPos = Vec3(-3.05f, 1.35f, -2.10f)
        ),
        // #3 Wooden Chair (la silla) — Front-left mid-century oak chair
        LoftLandmark3D(
            locusId = 3,
            pinAnchor = Vec3(-1.58f, 0.95f, 1.08f),
            hitBox = Aabb3D(Vec3(-2.12f, 0.0f, 0.56f), Vec3(-1.05f, 1.22f, 1.62f)),
            closeUpPose = CameraPose(Vec3(-1.55f, 0.56f, 1.08f), 42f, 20f, 2.45f),
            spotlightPos = Vec3(-1.55f, 1.05f, 1.08f)
        ),
        // #4 Loft Window (la ventana) — Back-center-left tall steel-mullioned window
        LoftLandmark3D(
            locusId = 4,
            pinAnchor = Vec3(-1.25f, 1.98f, -3.02f),
            hitBox = Aabb3D(Vec3(-2.35f, 0.68f, -3.28f), Vec3(-0.15f, 3.18f, -2.45f)),
            closeUpPose = CameraPose(Vec3(-1.25f, 1.56f, -3.05f), 14f, 8f, 3.40f),
            spotlightPos = Vec3(-1.25f, 1.90f, -2.75f)
        ),
        // #5 Dining Table (la mesa) — Center white-oak slab table
        LoftLandmark3D(
            locusId = 5,
            pinAnchor = Vec3(-0.36f, 1.02f, 0.72f),
            hitBox = Aabb3D(Vec3(-1.22f, 0.0f, -0.02f), Vec3(1.12f, 0.92f, 1.38f)),
            closeUpPose = CameraPose(Vec3(-0.18f, 0.62f, 0.68f), 22f, 27f, 3.05f),
            spotlightPos = Vec3(-0.20f, 1.20f, 0.68f)
        ),
        // #7 Gas Stove (la estufa) — Back-center-right honed range + copper stockpot
        LoftLandmark3D(
            locusId = 7,
            pinAnchor = Vec3(0.65f, 1.28f, -2.55f),
            hitBox = Aabb3D(Vec3(0.02f, 0.0f, -3.15f), Vec3(1.38f, 1.75f, -2.05f)),
            closeUpPose = CameraPose(Vec3(0.65f, 0.88f, -2.55f), 12f, 22f, 2.50f),
            spotlightPos = Vec3(0.65f, 1.25f, -2.40f)
        ),
        // #8 Wall Shelf (el plato) — Back-right floating white-oak shelf + cobalt platter
        LoftLandmark3D(
            locusId = 8,
            pinAnchor = Vec3(2.35f, 2.38f, -2.82f),
            hitBox = Aabb3D(Vec3(1.48f, 1.92f, -3.22f), Vec3(3.25f, 2.86f, -2.48f)),
            closeUpPose = CameraPose(Vec3(2.35f, 2.02f, -2.85f), -10f, 10f, 2.55f),
            spotlightPos = Vec3(2.35f, 2.35f, -2.62f)
        ),
        // #9 Stone Sink (el fregadero) — Back-right undermount basin
        LoftLandmark3D(
            locusId = 9,
            pinAnchor = Vec3(2.42f, 1.22f, -2.58f),
            hitBox = Aabb3D(Vec3(1.75f, 0.45f, -3.15f), Vec3(3.12f, 1.62f, -2.08f)),
            closeUpPose = CameraPose(Vec3(2.40f, 0.86f, -2.55f), -16f, 24f, 2.38f),
            spotlightPos = Vec3(2.42f, 1.20f, -2.45f)
        ),
        // #10 Espresso Counter (la taza) — Far-right stoneware mug & espresso peninsula
        LoftLandmark3D(
            locusId = 10,
            pinAnchor = Vec3(3.08f, 1.26f, -0.35f),
            hitBox = Aabb3D(Vec3(2.48f, 0.0f, -1.25f), Vec3(3.72f, 1.68f, 0.65f)),
            closeUpPose = CameraPose(Vec3(3.05f, 0.90f, -0.35f), -52f, 20f, 2.40f),
            spotlightPos = Vec3(2.95f, 1.25f, -0.35f)
        )
    )

    // ROOM 2: Entry Foyer (El Recibidor) — IDs 11..20 (Left -> Right)
    private val room2Foyer: List<LoftLandmark3D> = listOf(
        makeLandmark(11, -3.65f, 1.35f, 0.80f, 0.45f, 1.05f, 0.72f, 0.52f, 2.9f, 58f, 12f), // Mirror
        makeLandmark(12, -2.85f, 1.25f, -2.35f, 0.48f, 1.15f, 0.48f, 0.62f, 2.9f, 28f, 14f), // Coat Rack
        makeLandmark(13, -2.25f, 1.18f, -1.85f, 0.45f, 0.75f, 0.45f, 0.42f, 2.5f, 22f, 16f, -0.25f), // Wool Coat
        makeLandmark(14, -1.55f, 0.58f, 0.95f, 0.42f, 0.62f, 0.42f, 0.58f, 2.4f, 26f, 22f), // Umbrella Stand
        makeLandmark(15, -0.45f, 0.14f, 0.75f, 1.15f, 0.28f, 0.85f, 0.62f, 3.1f, 14f, 32f), // Woven Rug
        makeLandmark(16, 0.15f, 0.96f, -2.55f, 0.56f, 0.48f, 0.46f, 0.42f, 2.2f, 6f, 24f, -0.2f), // Key Tray
        makeLandmark(17, 1.05f, 0.32f, 0.90f, 0.55f, 0.42f, 0.50f, 0.48f, 2.3f, -12f, 26f), // Leather Shoes
        makeLandmark(18, 1.85f, 1.28f, -2.25f, 0.95f, 1.20f, 0.85f, 0.65f, 3.5f, -18f, 16f), // Floating Stairs
        makeLandmark(19, 2.65f, 2.15f, -2.92f, 0.55f, 0.55f, 0.35f, 0.38f, 2.5f, -14f, 10f), // Wall Clock
        makeLandmark(20, 3.10f, 0.96f, -0.20f, 0.58f, 0.52f, 0.62f, 0.42f, 2.3f, -46f, 22f)  // Mail Envelope
    )

    // ROOM 3: Living Room (La Sala) — IDs 21..30 (Left -> Right)
    private val room3Living: List<LoftLandmark3D> = listOf(
        makeLandmark(21, -3.50f, 1.05f, 0.55f, 0.65f, 1.20f, 0.95f, 0.58f, 3.2f, 56f, 14f), // Fireplace
        makeLandmark(22, -2.45f, 1.98f, -2.95f, 0.88f, 0.68f, 0.32f, 0.44f, 2.9f, 22f, 10f), // Painting
        makeLandmark(24, -0.82f, 0.68f, 0.55f, 0.42f, 0.38f, 0.42f, 0.42f, 2.1f, 16f, 24f, -0.35f), // Cushion (before sofa!)
        makeLandmark(23, -1.45f, 0.58f, 0.65f, 1.25f, 0.58f, 0.72f, 0.54f, 3.2f, 24f, 22f), // Sofa
        makeLandmark(25, -0.25f, 1.75f, -2.92f, 0.82f, 1.25f, 0.45f, 0.55f, 3.3f, 8f, 10f), // Curtain
        makeLandmark(26, 0.72f, 1.45f, -2.15f, 0.52f, 1.15f, 0.52f, 0.62f, 3.0f, -8f, 16f), // Floor Lamp
        makeLandmark(27, 1.85f, 1.48f, -2.95f, 0.98f, 0.64f, 0.34f, 0.48f, 2.9f, -12f, 12f), // Television
        makeLandmark(28, 1.95f, 0.58f, 0.85f, 0.66f, 0.62f, 0.66f, 0.54f, 2.6f, -28f, 22f), // Armchair
        makeLandmark(29, 2.75f, 0.82f, 0.25f, 0.44f, 0.52f, 0.44f, 0.46f, 2.2f, -38f, 22f, -0.25f), // Candle
        makeLandmark(30, 3.20f, 1.05f, -1.45f, 0.56f, 1.05f, 0.56f, 0.62f, 2.9f, -44f, 16f)  // Plant
    )

    // ROOM 4: Dining Gallery (El Comedor) — IDs 31..40 (Left -> Right)
    private val room4Dining: List<LoftLandmark3D> = listOf(
        makeLandmark(31, -3.25f, 1.10f, -1.65f, 0.44f, 0.62f, 0.48f, 0.46f, 2.3f, 44f, 18f), // Bottle
        makeLandmark(32, -2.45f, 1.06f, -1.65f, 0.42f, 0.56f, 0.46f, 0.44f, 2.2f, 34f, 18f), // Wine Glass
        makeLandmark(34, -1.10f, 0.90f, 0.48f, 0.42f, 0.34f, 0.42f, 0.38f, 2.0f, 22f, 28f, -0.35f), // Napkin
        makeLandmark(35, -0.45f, 0.90f, 0.62f, 0.38f, 0.32f, 0.40f, 0.38f, 1.9f, 14f, 30f, -0.38f), // Fork
        makeLandmark(36, 0.35f, 0.90f, 0.62f, 0.38f, 0.32f, 0.40f, 0.38f, 1.9f, -8f, 30f, -0.38f), // Spoon
        makeLandmark(37, 1.10f, 0.96f, 0.45f, 0.38f, 0.38f, 0.38f, 0.40f, 2.0f, -16f, 26f, -0.35f), // Water Glass
        makeLandmark(38, 1.65f, 1.12f, -0.05f, 0.46f, 0.55f, 0.46f, 0.48f, 2.3f, -18f, 22f, -0.25f), // Vase
        makeLandmark(33, -1.65f, 0.66f, 0.38f, 0.85f, 0.55f, 0.82f, 0.56f, 2.9f, 28f, 24f), // Tablecloth
        makeLandmark(39, 2.15f, 2.38f, -1.25f, 0.95f, 0.45f, 0.58f, 0.32f, 3.0f, -16f, 8f), // Chandelier
        makeLandmark(40, 3.05f, 0.98f, -0.15f, 0.58f, 0.48f, 0.65f, 0.44f, 2.4f, -46f, 22f)  // Serving Tray
    )

    // ROOM 5: Home Study (El Estudio) — IDs 41..50 (Left -> Right)
    private val room5Study: List<LoftLandmark3D> = listOf(
        makeLandmark(42, -2.50f, 1.38f, -2.10f, 0.42f, 0.45f, 0.46f, 0.44f, 2.2f, 32f, 14f, -0.35f), // Hardcover Book
        makeLandmark(41, -3.35f, 1.38f, -1.45f, 0.62f, 1.28f, 0.98f, 0.68f, 3.4f, 48f, 12f), // Bookshelf
        makeLandmark(43, -1.65f, 1.24f, -2.45f, 0.48f, 0.58f, 0.48f, 0.46f, 2.3f, 20f, 18f), // Brass Globe
        makeLandmark(45, -0.15f, 1.16f, -0.22f, 0.58f, 0.52f, 0.38f, 0.48f, 2.3f, 8f, 20f, -0.32f), // Computer
        makeLandmark(46, 0.42f, 0.86f, 0.35f, 0.45f, 0.28f, 0.36f, 0.38f, 1.9f, -6f, 32f, -0.38f), // Keyboard
        makeLandmark(47, 1.15f, 0.86f, 0.32f, 0.42f, 0.28f, 0.38f, 0.38f, 1.9f, -16f, 32f, -0.35f), // Notebook
        makeLandmark(48, 1.72f, 0.88f, 0.22f, 0.36f, 0.28f, 0.36f, 0.36f, 1.8f, -22f, 30f, -0.38f), // Pen
        makeLandmark(44, -0.82f, 0.62f, 0.15f, 1.05f, 0.56f, 0.72f, 0.52f, 3.0f, 22f, 24f), // Desk
        makeLandmark(49, 2.45f, 0.96f, -1.45f, 0.48f, 0.48f, 0.48f, 0.42f, 2.2f, -28f, 22f), // Telephone
        makeLandmark(50, 3.05f, 1.88f, -2.85f, 0.62f, 0.68f, 0.34f, 0.42f, 2.5f, -24f, 10f)  // Calendar
    )

    // ROOM 6: Primary Bedroom (El Dormitorio) — IDs 51..60 (Left -> Right)
    private val room6Bedroom: List<LoftLandmark3D> = listOf(
        makeLandmark(52, -2.55f, 1.38f, -1.95f, 0.44f, 0.62f, 0.46f, 0.46f, 2.4f, 34f, 14f, -0.32f), // Linen Shirt
        makeLandmark(51, -3.45f, 1.28f, -1.05f, 0.62f, 1.25f, 0.95f, 0.64f, 3.3f, 52f, 12f), // Oak Wardrobe
        makeLandmark(54, -1.55f, 0.86f, -2.18f, 0.38f, 0.38f, 0.38f, 0.38f, 2.0f, 22f, 22f, -0.36f), // Alarm Clock
        makeLandmark(53, -1.85f, 0.48f, -2.25f, 0.56f, 0.48f, 0.54f, 0.48f, 2.5f, 26f, 22f), // Nightstand
        makeLandmark(56, -0.15f, 0.88f, -1.88f, 0.58f, 0.38f, 0.45f, 0.42f, 2.3f, 8f, 24f, -0.35f), // Pillow
        makeLandmark(57, 0.45f, 0.68f, 0.45f, 0.72f, 0.36f, 0.54f, 0.44f, 2.5f, -8f, 28f, -0.32f), // Blanket
        makeLandmark(58, 1.05f, 0.68f, -0.65f, 0.58f, 0.36f, 0.65f, 0.44f, 2.5f, -18f, 26f, -0.30f), // Bedsheet
        makeLandmark(55, -0.58f, 0.54f, -0.55f, 0.95f, 0.54f, 1.15f, 0.56f, 3.3f, 18f, 24f), // Platform Bed
        makeLandmark(60, 2.88f, 0.76f, -1.15f, 0.54f, 0.42f, 0.56f, 0.42f, 2.3f, -42f, 20f, -0.32f), // Sliding Drawer
        makeLandmark(59, 2.65f, 0.62f, -2.25f, 0.78f, 0.62f, 0.58f, 0.58f, 2.9f, -26f, 18f)  // Oak Dresser
    )

    // ROOM 7: Spa Bathroom (El Baño) — IDs 61..70 (Left -> Right)
    private val room7Bathroom: List<LoftLandmark3D> = listOf(
        makeLandmark(61, -3.30f, 1.55f, -1.65f, 0.68f, 1.25f, 0.82f, 0.62f, 3.3f, 44f, 14f), // Rain Shower
        makeLandmark(62, -2.42f, 1.05f, -2.65f, 0.38f, 0.36f, 0.38f, 0.38f, 2.0f, 26f, 20f, -0.30f), // Artisan Soap
        makeLandmark(63, -1.78f, 1.18f, -2.65f, 0.38f, 0.44f, 0.38f, 0.40f, 2.1f, 20f, 18f, -0.30f), // Shampoo
        makeLandmark(64, -0.65f, 0.52f, 0.35f, 1.08f, 0.56f, 0.66f, 0.56f, 3.1f, 16f, 26f), // Bathtub
        makeLandmark(65, 0.42f, 1.08f, -2.45f, 0.52f, 0.52f, 0.48f, 0.44f, 2.3f, -6f, 22f), // Brass Faucet
        makeLandmark(66, 1.15f, 1.32f, -2.78f, 0.52f, 0.64f, 0.38f, 0.48f, 2.4f, -12f, 16f), // Waffle Towel
        makeLandmark(67, 1.72f, 1.02f, -2.35f, 0.38f, 0.38f, 0.38f, 0.38f, 2.0f, -18f, 24f, -0.32f), // Toothbrush
        makeLandmark(68, 2.28f, 0.98f, -2.25f, 0.38f, 0.36f, 0.38f, 0.36f, 2.0f, -24f, 24f, -0.32f), // Horn Comb
        makeLandmark(69, 2.85f, 0.58f, -0.65f, 0.56f, 0.62f, 0.58f, 0.50f, 2.6f, -44f, 22f), // Modern Toilet
        makeLandmark(70, 2.95f, 0.16f, 0.95f, 0.54f, 0.30f, 0.54f, 0.48f, 2.3f, -38f, 32f)  // Glass Scale
    )

    // ROOM 8: Laundry Room (La Lavandería) — IDs 71..80 (Left -> Right)
    private val room8Laundry: List<LoftLandmark3D> = listOf(
        makeLandmark(71, -3.10f, 0.62f, -2.35f, 0.62f, 0.66f, 0.62f, 0.56f, 2.8f, 34f, 18f), // Washing Machine
        makeLandmark(72, -1.85f, 0.62f, -2.35f, 0.62f, 0.66f, 0.62f, 0.56f, 2.8f, 20f, 18f), // Tumble Dryer
        makeLandmark(73, -1.22f, 1.98f, -2.75f, 0.46f, 0.48f, 0.40f, 0.40f, 2.3f, 14f, 12f), // Detergent
        makeLandmark(74, -0.62f, 0.45f, 0.92f, 0.54f, 0.48f, 0.54f, 0.52f, 2.4f, 14f, 26f), // Woven Basket
        makeLandmark(75, 0.18f, 1.06f, -2.25f, 0.56f, 0.42f, 0.52f, 0.42f, 2.3f, 0f, 22f), // Folded Clothes
        makeLandmark(76, 1.05f, 1.02f, 0.25f, 0.58f, 0.48f, 0.46f, 0.44f, 2.3f, -14f, 24f), // Steam Iron
        makeLandmark(77, 1.72f, 1.08f, -2.58f, 0.42f, 0.95f, 0.42f, 0.58f, 2.8f, -18f, 14f), // Oak Broom
        makeLandmark(78, 2.15f, 0.42f, 0.72f, 0.46f, 0.46f, 0.46f, 0.48f, 2.3f, -28f, 26f), // Steel Bucket
        makeLandmark(79, 2.75f, 1.02f, -2.10f, 0.44f, 0.92f, 0.44f, 0.54f, 2.7f, -32f, 16f), // Stick Vacuum
        makeLandmark(80, 3.15f, 0.52f, -0.35f, 0.48f, 0.56f, 0.48f, 0.52f, 2.4f, -46f, 22f)  // Trash Bin
    )

    // ROOM 9: Rooftop Terrace (La Terraza) — IDs 81..90 (Left -> Right)
    private val room9Terrace: List<LoftLandmark3D> = listOf(
        makeLandmark(81, -3.20f, 0.85f, -1.65f, 0.65f, 0.78f, 0.62f, 0.56f, 2.9f, 40f, 20f), // Outdoor Grill
        makeLandmark(83, -1.95f, 0.98f, 0.92f, 0.42f, 0.48f, 0.42f, 0.42f, 2.1f, 26f, 24f, -0.32f), // Flower
        makeLandmark(82, -2.35f, 0.48f, 0.92f, 0.52f, 0.52f, 0.52f, 0.52f, 2.4f, 32f, 24f), // Stone Planter
        makeLandmark(84, -1.25f, 1.52f, -2.15f, 0.72f, 1.25f, 0.72f, 0.65f, 3.5f, 16f, 16f), // Olive Tree
        makeLandmark(85, -0.15f, 0.78f, 0.55f, 1.15f, 0.62f, 0.68f, 0.55f, 3.2f, 12f, 24f), // Hammock
        makeLandmark(86, 0.68f, 2.05f, -1.95f, 1.05f, 0.95f, 0.95f, 0.42f, 3.6f, -8f, 12f), // Sun Parasol
        makeLandmark(87, 1.38f, 0.52f, -1.55f, 0.85f, 0.52f, 0.58f, 0.52f, 2.8f, -18f, 22f), // Teak Bench
        makeLandmark(88, 2.25f, 0.78f, -1.75f, 0.58f, 0.72f, 0.58f, 0.54f, 2.7f, -26f, 20f), // Stone Fountain
        makeLandmark(89, 2.65f, 1.12f, 0.45f, 0.44f, 0.65f, 0.44f, 0.48f, 2.3f, -38f, 20f), // Brass Lantern
        makeLandmark(90, 3.15f, 0.72f, -0.55f, 0.62f, 0.72f, 0.88f, 0.56f, 2.9f, -48f, 20f)  // City Bicycle
    )

    // ROOM 10: Workshop Garage (El Garaje) — IDs 91..100 (Left -> Right)
    private val room10Garage: List<LoftLandmark3D> = listOf(
        makeLandmark(92, -1.78f, 0.48f, 1.15f, 0.48f, 0.52f, 0.46f, 0.48f, 2.4f, 28f, 22f, -0.35f), // Spare Wheel
        makeLandmark(91, -2.55f, 0.72f, 0.15f, 1.15f, 0.72f, 1.45f, 0.68f, 3.7f, 44f, 20f), // Parked Car
        makeLandmark(93, -0.95f, 1.42f, -2.65f, 0.46f, 0.46f, 0.46f, 0.42f, 2.2f, 14f, 16f), // Cycling Helmet
        makeLandmark(94, -0.05f, 1.88f, -2.92f, 0.78f, 0.64f, 0.34f, 0.46f, 2.7f, 4f, 12f), // Tool Rack
        makeLandmark(95, 0.42f, 0.98f, -2.05f, 0.42f, 0.40f, 0.42f, 0.42f, 2.0f, -6f, 24f, -0.32f), // Oak Hammer
        makeLandmark(96, 1.05f, 0.96f, -2.02f, 0.40f, 0.38f, 0.40f, 0.40f, 2.0f, -14f, 24f, -0.32f), // Screwdriver
        makeLandmark(97, 1.75f, 1.68f, -2.85f, 0.54f, 0.52f, 0.36f, 0.42f, 2.4f, -18f, 14f), // Hand Saw
        makeLandmark(98, 2.05f, 0.65f, 0.65f, 0.62f, 0.52f, 0.54f, 0.52f, 2.5f, -30f, 24f), // Steel Toolbox
        makeLandmark(99, 2.72f, 1.55f, -2.45f, 0.48f, 0.52f, 0.42f, 0.44f, 2.4f, -32f, 16f), // Coiled Rope
        makeLandmark(100, 3.12f, 0.52f, 0.15f, 0.48f, 0.54f, 0.48f, 0.52f, 2.3f, -46f, 24f) // Paint Can
    )

    private val roomsMap: Map<Int, List<LoftLandmark3D>> = mapOf(
        1 to room1Kitchen,
        2 to room2Foyer,
        3 to room3Living,
        4 to room4Dining,
        5 to room5Study,
        6 to room6Bedroom,
        7 to room7Bathroom,
        8 to room8Laundry,
        9 to room9Terrace,
        10 to room10Garage
    )

    val allLandmarks: List<LoftLandmark3D> = roomsMap.values.flatten()
    private val byId: Map<Int, LoftLandmark3D> = allLandmarks.associateBy { it.locusId }

    fun landmarksForRoom(roomId: Int): List<LoftLandmark3D> = roomsMap[roomId] ?: room1Kitchen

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

        if (abs(nearWorld[3]) < 1e-6f || abs(farWorld[3]) < 1e-6f) return null
        val near = Vec3(nearWorld[0] / nearWorld[3], nearWorld[1] / nearWorld[3], nearWorld[2] / nearWorld[3])
        val far = Vec3(farWorld[0] / farWorld[3], farWorld[1] / farWorld[3], farWorld[2] / farWorld[3])
        return near to (far - near).normalized()
    }
}
