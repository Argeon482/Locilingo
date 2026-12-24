package com.example.gl3d

import android.opengl.GLES30
import android.opengl.Matrix
import com.example.KitchenGameEngine
import kotlin.math.cos
import kotlin.math.sin

/**
 * Real-time OpenGL ES 3.0 architectural builders for Rooms 2–5:
 * Room 2: Entry Foyer (El Recibidor)
 * Room 3: Living Room (La Sala)
 * Room 4: Dining Gallery (El Comedor)
 * Room 5: Home Study (El Estudio)
 */
class LoftRoomBuilders(
    private val d: LoftDrawContext
) {
    fun drawOpaqueRoom(roomId: Int, vp: FloatArray, engine: KitchenGameEngine) {
        when (roomId) {
            2 -> drawEntryFoyerOpaque(vp, engine)
            3 -> drawLivingRoomOpaque(vp, engine)
            4 -> drawDiningGalleryOpaque(vp, engine)
            5 -> drawHomeStudyOpaque(vp, engine)
        }
    }

    fun drawTranslucentRoom(roomId: Int, vp: FloatArray, engine: KitchenGameEngine) {
        GLES30.glDepthMask(false)
        when (roomId) {
            2 -> drawEntryFoyerTranslucent(vp, engine)
            3 -> drawLivingRoomTranslucent(vp, engine)
            4 -> drawDiningGalleryTranslucent(vp, engine)
            5 -> drawHomeStudyTranslucent(vp, engine)
        }
        GLES30.glDepthMask(true)
    }

    // =========================================================================
    // ROOM 2: Entry Foyer (El Recibidor) — Slots 0..9 (IDs 11..20)
    // =========================================================================
    private fun drawEntryFoyerOpaque(vp: FloatArray, engine: KitchenGameEngine) {
        // Warm travertine stone floor & warm limestone-plaster walls with walnut slats
        d.drawStandardLoftShell(
            vp = vp,
            floorRgb = Triple(0.32f, 0.30f, 0.27f),
            floorMat = LoftShaders.MAT_SLATE,
            wallRgb = Triple(0.24f, 0.24f, 0.26f),
            accentWoodSlatsX = -0.75f
        )

        val t = engine.elapsedSeconds

        // Slot 0 (#11 Mirror): Tall brass-framed architectural mirror on left wall (-3.65, 1.35, 0.80)
        val mirrorTilt = engine.slotPulse[0] * 4f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -3.90f, 1.38f, 0.80f)
        Matrix.rotateM(d.parentMatrix, 0, mirrorTilt, 0f, 1f, 0f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0f, 0f, 0.08f, 1.98f, 1.06f, 0.82f, 0.65f, 0.32f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.92f)
        d.drawChild(d.box, vp, d.parentMatrix, 0.035f, 0f, 0f, 0.025f, 1.84f, 0.92f, 0.62f, 0.72f, 0.78f, 1f, LoftShaders.MAT_STEEL, 0.08f, 0.96f)

        // Slot 1 (#12 Coat Rack): Blackened-steel vertical stand with angled brass pegs (-2.85, 1.25, -2.35)
        val rackSpin = engine.slotAnim[1] * 28f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -2.85f, 0f, -2.35f)
        Matrix.rotateM(d.parentMatrix, 0, rackSpin, 0f, 1f, 0f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0.04f, 0f, 0.44f, 0.06f, 0.44f, 0.14f, 0.15f, 0.17f, 1f, LoftShaders.MAT_SLATE, 0.35f, 0.1f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0.98f, 0f, 0.055f, 1.88f, 0.055f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.36f, 0.85f)
        for (i in 0 until 4) {
            Matrix.setIdentityM(d.childMatrix, 0)
            Matrix.translateM(d.childMatrix, 0, 0f, 1.62f + (i % 2) * 0.14f, 0f)
            Matrix.rotateM(d.childMatrix, 0, i * 90f + 25f, 0f, 1f, 0f)
            Matrix.rotateM(d.childMatrix, 0, 48f, 0f, 0f, 1f)
            Matrix.translateM(d.childMatrix, 0, 0f, 0.18f, 0f)
            Matrix.scaleM(d.childMatrix, 0, 0.032f, 0.34f, 0.032f)
            d.drawTransformed(d.cylinder, vp, d.parentMatrix, d.childMatrix, 0.84f, 0.66f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.92f)
        }

        // Slot 2 (#13 Wool Coat): Sculpted charcoal wool overcoat hanging forward (-2.25, 1.18, -1.85)
        val coatSway = sin(t * 5f) * engine.slotPulse[2] * 12f + engine.slotAnim[2] * 8f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -2.25f, 1.62f, -1.85f)
        Matrix.rotateM(d.parentMatrix, 0, coatSway, 0f, 0f, 1f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0.10f, 0f, 0.035f, 0.22f, 0.035f, 0.84f, 0.66f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, -0.42f, 0f, 0.44f, 0.92f, 0.22f, 0.24f, 0.27f, 0.33f, 1f, LoftShaders.MAT_PLASTER, 0.84f, 0.0f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, -0.02f, 0.06f, 0.22f, 0.22f, 0.16f, 0.19f, 0.21f, 0.26f, 1f, LoftShaders.MAT_PLASTER, 0.84f, 0.0f)

        // Slot 3 (#14 Umbrella Stand): Brass cylinder & black umbrella (-1.55, 0.58, 0.95)
        val umbLift = engine.slotAnim[3] * 0.26f
        d.drawMesh(d.cylinder, vp, -1.55f, 0.30f, 0.95f, 0.30f, 0.58f, 0.30f, 0.82f, 0.64f, 0.32f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.26f, 0.90f)
        d.drawMesh(d.cylinder, vp, -1.55f, 0.62f + umbLift, 0.95f, 0.09f, 0.72f, 0.09f, 0.16f, 0.20f, 0.28f, 1f, LoftShaders.MAT_PLASTER, 0.72f, 0.05f)
        d.drawMesh(d.cylinder, vp, -1.55f, 1.02f + umbLift, 0.95f, 0.035f, 0.20f, 0.035f, 0.54f, 0.36f, 0.20f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)

        // Slot 4 (#15 Woven Rug): Architectural oatmeal & charcoal runner (-0.45, 0.02, 0.75)
        val rugLift = engine.slotPulse[4] * 0.04f
        d.drawMesh(d.box, vp, -0.45f, 0.02f + rugLift, 0.75f, 2.25f, 0.035f, 1.48f, 0.68f, 0.63f, 0.56f, 1f, LoftShaders.MAT_PLASTER, 0.90f, 0.0f)
        d.drawMesh(d.box, vp, -0.45f, 0.04f + rugLift, 0.75f, 1.92f, 0.012f, 1.18f, 0.26f, 0.28f, 0.31f, 1f, LoftShaders.MAT_PLASTER, 0.92f, 0.0f)

        // Slot 5 (#16 Brass Key Tray on Walnut Console): (0.15, 0.96, -2.55)
        d.drawMesh(d.box, vp, 0.15f, 0.80f, -2.62f, 1.42f, 0.07f, 0.56f, 0.58f, 0.42f, 0.28f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
        d.drawMesh(d.box, vp, -0.46f, 0.40f, -2.62f, 0.06f, 0.80f, 0.46f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.40f, 0.82f)
        d.drawMesh(d.box, vp, 0.76f, 0.40f, -2.62f, 0.06f, 0.80f, 0.46f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.40f, 0.82f)
        // Brass tray & sculpted brass key (la llave)
        d.drawMesh(d.cylinder, vp, 0.15f, 0.86f, -2.56f, 0.36f, 0.045f, 0.36f, 0.18f, 0.20f, 0.23f, 1f, LoftShaders.MAT_SLATE, 0.34f, 0.15f)
        val keyHop = engine.slotAnim[5] * 0.14f + engine.slotPulse[5] * 0.08f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 0.15f, 0.93f + keyHop, -2.56f)
        Matrix.rotateM(d.parentMatrix, 0, 28f + engine.slotAnim[5] * 90f, 0f, 1f, 0f)
        d.drawChild(d.torus, vp, d.parentMatrix, -0.09f, 0f, 0f, 0.11f, 0.11f, 0.06f, 0.92f, 0.74f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.20f, 0.95f)
        d.drawChild(d.box, vp, d.parentMatrix, 0.05f, 0f, 0f, 0.18f, 0.022f, 0.032f, 0.92f, 0.74f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.20f, 0.95f)
        d.drawChild(d.box, vp, d.parentMatrix, 0.11f, -0.025f, 0f, 0.04f, 0.04f, 0.028f, 0.92f, 0.74f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.20f, 0.95f)

        // Slot 6 (#17 Leather Shoes under low oak bench): (1.05, 0.32, 0.90)
        d.drawMesh(d.box, vp, 1.05f, 0.42f, 0.90f, 0.96f, 0.06f, 0.44f, 0.66f, 0.49f, 0.32f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)
        d.drawMesh(d.box, vp, 0.62f, 0.21f, 0.90f, 0.055f, 0.42f, 0.38f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.80f)
        d.drawMesh(d.box, vp, 1.48f, 0.21f, 0.90f, 0.055f, 0.42f, 0.38f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.80f)
        val shoeShift = engine.slotAnim[6] * 0.14f
        for (sx in floatArrayOf(0.92f, 1.18f)) {
            d.drawMesh(d.box, vp, sx, 0.06f, 0.94f + shoeShift, 0.13f, 0.09f, 0.30f, 0.44f, 0.24f, 0.13f, 1f, LoftShaders.MAT_OAK, 0.36f, 0.08f)
            d.drawMesh(d.box, vp, sx, 0.12f, 0.86f + shoeShift, 0.12f, 0.09f, 0.16f, 0.44f, 0.24f, 0.13f, 1f, LoftShaders.MAT_OAK, 0.36f, 0.08f)
        }

        // Slot 7 (#18 Floating Oak Stairs): (1.85, 1.28, -2.25)
        val stepGlow = 0.45f + 0.55f * engine.slotAnim[7]
        for (step in 0 until 6) {
            val stX = 1.15f + step * 0.34f
            val stY = 0.24f + step * 0.34f
            d.drawMesh(d.box, vp, stX, stY, -2.35f, 0.42f, 0.075f, 0.92f, 0.68f, 0.52f, 0.34f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
            d.drawMesh(d.box, vp, stX, stY - 0.045f, -2.35f, 0.36f, 0.016f, 0.78f, 1.0f * stepGlow, 0.80f * stepGlow, 0.46f * stepGlow, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
        }
        // Angled blackened-steel stair stringer
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 2.02f, 1.08f, -1.86f)
        Matrix.rotateM(d.parentMatrix, 0, 44f, 0f, 0f, 1f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0f, 0f, 2.65f, 0.08f, 0.05f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.36f, 0.84f)

        // Slot 8 (#19 Wall Clock): Oversized minimalist brass ring clock (2.65, 2.15, -2.92)
        val cx = 2.65f; val cy = 2.15f; val cz = -3.10f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, cx, cy, cz)
        d.drawChild(d.torus, vp, d.parentMatrix, 0f, 0f, 0f, 0.76f, 0.76f, 0.18f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        Matrix.setIdentityM(d.childMatrix, 0)
        Matrix.rotateM(d.childMatrix, 0, 90f, 1f, 0f, 0f)
        Matrix.scaleM(d.childMatrix, 0, 0.68f, 0.04f, 0.68f)
        d.drawTransformed(d.cylinder, vp, d.parentMatrix, d.childMatrix, 0.14f, 0.16f, 0.19f, 1f, LoftShaders.MAT_SLATE, 0.30f, 0.15f)
        // Live animated clock hands
        val fastSpin = engine.slotAnim[8] * t * 140f
        Matrix.setIdentityM(d.childMatrix, 0)
        Matrix.translateM(d.childMatrix, 0, 0f, 0f, 0.035f)
        Matrix.rotateM(d.childMatrix, 0, -t * 12f - fastSpin, 0f, 0f, 1f)
        Matrix.translateM(d.childMatrix, 0, 0f, 0.12f, 0f)
        Matrix.scaleM(d.childMatrix, 0, 0.022f, 0.24f, 0.015f)
        d.drawTransformed(d.box, vp, d.parentMatrix, d.childMatrix, 0.94f, 0.82f, 0.46f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.20f, 0.95f)

        // Slot 9 (#20 Mail Envelope on Side Ledge): (3.10, 0.96, -0.20)
        d.drawMesh(d.box, vp, 3.12f, 0.44f, -0.20f, 0.74f, 0.88f, 1.35f, 0.56f, 0.41f, 0.27f, 1f, LoftShaders.MAT_OAK, 0.48f, 0.02f)
        d.drawMesh(d.box, vp, 3.12f, 0.90f, -0.20f, 0.80f, 0.06f, 1.40f, 0.18f, 0.20f, 0.23f, 1f, LoftShaders.MAT_SLATE, 0.32f, 0.12f)
        val envLift = engine.slotAnim[9] * 0.10f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 3.04f, 0.96f + envLift, -0.20f)
        Matrix.rotateM(d.parentMatrix, 0, -16f + engine.slotAnim[9] * 24f, 0f, 1f, 0f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0f, 0f, 0.34f, 0.022f, 0.24f, 0.94f, 0.91f, 0.85f, 1f, LoftShaders.MAT_CERAMIC, 0.45f, 0.02f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0.018f, 0f, 0.06f, 0.012f, 0.06f, 0.78f, 0.24f, 0.18f, 1f, LoftShaders.MAT_CERAMIC, 0.28f, 0.08f)
    }

    private fun drawEntryFoyerTranslucent(vp: FloatArray, engine: KitchenGameEngine) {
        val glow = 0.65f + 0.35f * engine.duskBlend
        d.drawMesh(d.sphere, vp, 0.0f, 2.38f, -0.20f, 0.26f, 0.26f, 0.26f, 1.0f * glow, 0.86f * glow, 0.58f * glow, 0.38f, LoftShaders.MAT_GLASS, 0.08f, 0.20f)
        // Glass stair balustrade panel
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 2.02f, 1.62f, -1.86f)
        Matrix.rotateM(d.parentMatrix, 0, 44f, 0f, 0f, 1f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0f, 0f, 2.55f, 0.76f, 0.025f, 0.72f, 0.84f, 0.90f, 0.26f, LoftShaders.MAT_GLASS, 0.08f, 0.25f)
    }

    // =========================================================================
    // ROOM 3: Living Room (La Sala) — Slots 0..9 (IDs 21..30)
    // =========================================================================
    private fun drawLivingRoomOpaque(vp: FloatArray, engine: KitchenGameEngine) {
        d.drawStandardLoftShell(
            vp = vp,
            floorRgb = Triple(0.46f, 0.35f, 0.24f),
            floorMat = LoftShaders.MAT_OAK,
            wallRgb = Triple(0.20f, 0.21f, 0.24f),
            accentWoodSlatsX = 0.88f
        )

        val t = engine.elapsedSeconds

        // Slot 0 (#21 Concrete Fireplace): Monolithic dark-slate chimney & hearth (-3.50, 1.05, 0.55)
        d.drawMesh(d.box, vp, -3.58f, 0.14f, 0.55f, 0.94f, 0.28f, 1.72f, 0.14f, 0.16f, 0.18f, 1f, LoftShaders.MAT_SLATE, 0.38f, 0.10f)
        d.drawMesh(d.box, vp, -3.66f, 2.28f, 0.55f, 0.76f, 2.48f, 1.48f, 0.19f, 0.21f, 0.24f, 1f, LoftShaders.MAT_SLATE, 0.45f, 0.08f)
        d.drawMesh(d.box, vp, -3.66f, 0.68f, -0.05f, 0.76f, 0.82f, 0.28f, 0.19f, 0.21f, 0.24f, 1f, LoftShaders.MAT_SLATE, 0.45f, 0.08f)
        d.drawMesh(d.box, vp, -3.66f, 0.68f, 1.15f, 0.76f, 0.82f, 0.28f, 0.19f, 0.21f, 0.24f, 1f, LoftShaders.MAT_SLATE, 0.45f, 0.08f)
        // Stacked fireplace logs
        d.drawMesh(d.cylinder, vp, -3.55f, 0.36f, 0.55f, 0.13f, 0.62f, 0.13f, 0.32f, 0.21f, 0.13f, 1f, LoftShaders.MAT_OAK, 0.78f, 0.0f)

        // Slot 1 (#22 Framed Canvas): Modern abstract gallery painting (-2.45, 1.98, -2.95)
        val artPop = engine.slotAnim[1] * 0.08f
        d.drawMesh(d.box, vp, -2.45f, 1.98f, -3.14f + artPop, 1.56f, 1.06f, 0.07f, 0.56f, 0.40f, 0.25f, 1f, LoftShaders.MAT_OAK, 0.42f, 0.04f)
        d.drawMesh(d.box, vp, -2.45f, 1.98f, -3.10f + artPop, 1.42f, 0.92f, 0.03f, 0.86f, 0.83f, 0.78f, 1f, LoftShaders.MAT_PLASTER, 0.80f, 0.0f)
        d.drawMesh(d.box, vp, -2.72f, 2.02f, -3.08f + artPop, 0.52f, 0.64f, 0.02f, 0.18f, 0.25f, 0.34f, 1f, LoftShaders.MAT_PLASTER, 0.75f, 0.0f)
        d.drawMesh(d.sphere, vp, -2.14f, 1.95f, -3.08f + artPop, 0.42f, 0.42f, 0.04f, 0.82f, 0.46f, 0.26f, 1f, LoftShaders.MAT_CERAMIC, 0.55f, 0.0f)

        // Slot 2 (#23 Linen Sofa): Low architectural charcoal-linen sofa (-1.45, 0.58, 0.65)
        val sofaBounce = sin(engine.slotPulse[2] * 3.14159f) * 0.05f
        d.drawMesh(d.box, vp, -1.45f, 0.26f + sofaBounce, 0.65f, 2.15f, 0.26f, 0.96f, 0.24f, 0.26f, 0.30f, 1f, LoftShaders.MAT_PLASTER, 0.86f, 0.0f)
        d.drawMesh(d.box, vp, -1.45f, 0.58f + sofaBounce, 0.24f, 2.15f, 0.48f, 0.22f, 0.24f, 0.26f, 0.30f, 1f, LoftShaders.MAT_PLASTER, 0.86f, 0.0f)
        d.drawMesh(d.box, vp, -2.46f, 0.46f + sofaBounce, 0.65f, 0.18f, 0.36f, 0.96f, 0.22f, 0.24f, 0.28f, 1f, LoftShaders.MAT_PLASTER, 0.86f, 0.0f)
        d.drawMesh(d.box, vp, -0.44f, 0.46f + sofaBounce, 0.65f, 0.18f, 0.36f, 0.96f, 0.22f, 0.24f, 0.28f, 1f, LoftShaders.MAT_PLASTER, 0.86f, 0.0f)
        for (lx in floatArrayOf(-2.40f, -0.50f)) {
            d.drawMesh(d.cylinder, vp, lx, 0.08f, 0.28f, 0.045f, 0.16f, 0.045f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.36f, 0.85f)
            d.drawMesh(d.cylinder, vp, lx, 0.08f, 1.02f, 0.045f, 0.16f, 0.045f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.36f, 0.85f)
        }

        // Slot 3 (#24 Accent Cushion): Warm ochre throw cushion (-0.82, 0.68, 0.55)
        val cushHop = engine.slotAnim[3] * 0.14f + engine.slotPulse[3] * 0.10f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -0.82f, 0.56f + cushHop, 0.52f)
        Matrix.rotateM(d.parentMatrix, 0, -18f + engine.slotAnim[3] * 22f, 0f, 0f, 1f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0f, 0f, 0.42f, 0.38f, 0.16f, 0.86f, 0.56f, 0.24f, 1f, LoftShaders.MAT_PLASTER, 0.82f, 0.0f)

        // Slot 4 (#25 Linen Curtain): Floor-to-ceiling architectural drapery (-0.25, 1.75, -2.92)
        val curtSlide = engine.slotAnim[4] * 0.34f
        d.drawMesh(d.cylinder, vp, -0.25f, 3.12f, -3.02f, 1.72f, 0.035f, 0.035f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.35f, 0.85f)
        for (side in intArrayOf(-1, 1)) {
            val sway = sin(t * 2.4f + side) * (0.02f + engine.slotAnim[4] * 0.05f)
            d.drawMesh(d.box, vp, -0.25f + side * (0.42f + curtSlide) + sway, 1.60f, -3.00f, 0.46f, 3.04f, 0.09f, 0.84f, 0.80f, 0.74f, 1f, LoftShaders.MAT_PLASTER, 0.88f, 0.0f)
        }

        // Slot 5 (#26 Arc Floor Lamp): Brushed-brass cantilevered floor lamp (0.72, 1.45, -2.15)
        d.drawMesh(d.cylinder, vp, 0.72f, 0.05f, -2.15f, 0.38f, 0.10f, 0.38f, 0.14f, 0.16f, 0.19f, 1f, LoftShaders.MAT_SLATE, 0.30f, 0.12f)
        d.drawMesh(d.cylinder, vp, 0.72f, 1.15f, -2.15f, 0.042f, 2.20f, 0.042f, 0.84f, 0.66f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.92f)
        d.drawMesh(d.box, vp, 0.72f, 2.22f, -1.86f, 0.036f, 0.036f, 0.62f, 0.84f, 0.66f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.92f)
        val lampLit = 0.55f + 0.45f * engine.slotAnim[5]
        d.drawMesh(d.hemisphere, vp, 0.72f, 2.02f, -1.58f, 0.38f, 0.26f, 0.38f, 0.88f, 0.70f, 0.38f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        d.drawMesh(d.sphere, vp, 0.72f, 1.98f, -1.58f, 0.15f, 0.15f, 0.15f, 1.0f * lampLit, 0.86f * lampLit, 0.56f * lampLit, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)

        // Slot 6 (#27 Wall Television): Flush-mounted dark cinema screen + media console (1.85, 1.48, -2.95)
        d.drawMesh(d.box, vp, 1.85f, 0.38f, -2.76f, 1.92f, 0.44f, 0.56f, 0.56f, 0.41f, 0.27f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)
        d.drawMesh(d.box, vp, 1.85f, 1.52f, -3.12f, 1.72f, 0.98f, 0.06f, 0.08f, 0.09f, 0.11f, 1f, LoftShaders.MAT_STEEL, 0.22f, 0.88f)
        val tvOn = engine.slotAnim[6]
        if (tvOn > 0.05f) {
            d.drawMesh(d.box, vp, 1.85f, 1.52f, -3.08f, 1.60f, 0.88f, 0.02f, 0.22f * tvOn + 0.06f, 0.46f * tvOn + 0.08f, 0.62f * tvOn + 0.10f, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
        } else {
            d.drawMesh(d.box, vp, 1.85f, 1.52f, -3.08f, 1.60f, 0.88f, 0.02f, 0.06f, 0.07f, 0.09f, 1f, LoftShaders.MAT_STEEL, 0.10f, 0.90f)
        }

        // Slot 7 (#28 Leather Armchair): Cognac-leather sculptural armchair (1.95, 0.58, 0.85)
        val rock = sin(t * 7f) * engine.slotPulse[7] * 10f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 1.95f, 0f, 0.85f)
        Matrix.rotateM(d.parentMatrix, 0, -28f, 0f, 1f, 0f)
        Matrix.rotateM(d.parentMatrix, 0, rock, 1f, 0f, 0f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0.34f, 0f, 0.88f, 0.22f, 0.82f, 0.56f, 0.32f, 0.18f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.05f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0.68f, -0.32f, 0.88f, 0.54f, 0.18f, 0.56f, 0.32f, 0.18f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.05f)
        d.drawChild(d.box, vp, d.parentMatrix, -0.40f, 0.52f, 0f, 0.12f, 0.28f, 0.82f, 0.48f, 0.27f, 0.15f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.05f)
        d.drawChild(d.box, vp, d.parentMatrix, 0.40f, 0.52f, 0f, 0.12f, 0.28f, 0.82f, 0.48f, 0.27f, 0.15f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.05f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0.14f, 0f, 0.56f, 0.16f, 0.56f, 0.12f, 0.13f, 0.15f, 1f, LoftShaders.MAT_STEEL, 0.35f, 0.85f)

        // Slot 8 (#29 Pillar Candle on Travertine Side Plinth): (2.75, 0.82, 0.25)
        d.drawMesh(d.cylinder, vp, 2.75f, 0.30f, 0.25f, 0.44f, 0.60f, 0.44f, 0.36f, 0.34f, 0.31f, 1f, LoftShaders.MAT_SLATE, 0.42f, 0.05f)
        d.drawMesh(d.cylinder, vp, 2.75f, 0.74f, 0.25f, 0.14f, 0.28f, 0.14f, 0.94f, 0.90f, 0.82f, 1f, LoftShaders.MAT_CERAMIC, 0.45f, 0.0f)

        // Slot 9 (#30 Fiddle-Leaf Plant): Sculpted corner planter & leaves (3.20, 1.05, -1.45)
        val rustle = sin(t * 9f) * engine.slotPulse[9] * 6f
        d.drawMesh(d.cylinder, vp, 3.20f, 0.30f, -1.45f, 0.48f, 0.58f, 0.48f, 0.62f, 0.36f, 0.26f, 1f, LoftShaders.MAT_CERAMIC, 0.55f, 0.02f)
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 3.20f, 0.56f, -1.45f)
        Matrix.rotateM(d.parentMatrix, 0, rustle, 0f, 0f, 1f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0.45f, 0f, 0.06f, 0.92f, 0.06f, 0.36f, 0.25f, 0.16f, 1f, LoftShaders.MAT_OAK, 0.72f, 0.0f)
        for (i in 0 until 5) {
            val a = i * 72f * (Math.PI.toFloat() / 180f)
            d.drawChild(d.sphere, vp, d.parentMatrix, cos(a) * 0.24f, 0.78f + (i % 2) * 0.22f, sin(a) * 0.24f, 0.34f, 0.20f, 0.30f, 0.18f, 0.44f, 0.24f, 1f, LoftShaders.MAT_PLASTER, 0.65f, 0.0f)
        }
    }

    private fun drawLivingRoomTranslucent(vp: FloatArray, engine: KitchenGameEngine) {
        val t = engine.elapsedSeconds
        // Fireplace glowing flames (Slot 0)
        val fire = 0.28f + 0.72f * engine.slotAnim[0]
        for (i in 0 until 4) {
            val flick = 0.85f + 0.20f * sin(t * 22f + i * 1.6f)
            d.drawMesh(d.cone, vp, -3.52f, 0.52f + fire * 0.12f, 0.36f + i * 0.13f, 0.12f * fire, 0.38f * fire * flick, 0.12f * fire, 1.0f, 0.56f, 0.16f, 0.82f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
        }
        // Pillar candle flame (Slot 8)
        val cLit = 0.45f + 0.55f * engine.slotAnim[8]
        val cf = 0.88f + 0.16f * sin(t * 18f)
        d.drawMesh(d.cone, vp, 2.75f, 0.93f, 0.25f, 0.045f * cLit, 0.12f * cLit * cf, 0.045f * cLit, 1.0f, 0.78f, 0.28f, 0.92f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
    }

    // =========================================================================
    // ROOM 4: Dining Gallery (El Comedor) — Slots 0..9 (IDs 31..40)
    // =========================================================================
    private fun drawDiningGalleryOpaque(vp: FloatArray, engine: KitchenGameEngine) {
        d.drawStandardLoftShell(
            vp = vp,
            floorRgb = Triple(0.30f, 0.22f, 0.16f),
            floorMat = LoftShaders.MAT_OAK,
            wallRgb = Triple(0.24f, 0.23f, 0.25f),
            accentWoodSlatsX = -2.20f
        )

        // Left walnut wine credenza (holds Bottle #31 & Wine Glass #32)
        d.drawMesh(d.box, vp, -2.85f, 0.44f, -1.65f, 1.65f, 0.88f, 0.68f, 0.44f, 0.30f, 0.20f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)
        d.drawMesh(d.box, vp, -2.85f, 0.90f, -1.65f, 1.72f, 0.06f, 0.72f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_SLATE, 0.30f, 0.14f)

        // Slot 0 (#31 Vintage Bottle): (-3.25, 1.10, -1.65)
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -3.25f, 0.93f + engine.slotAnim[0] * 0.10f, -1.65f)
        Matrix.rotateM(d.parentMatrix, 0, -engine.slotAnim[0] * 32f, 0f, 0f, 1f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0.16f, 0f, 0.13f, 0.32f, 0.13f, 0.10f, 0.24f, 0.14f, 1f, LoftShaders.MAT_CERAMIC, 0.16f, 0.15f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0.38f, 0f, 0.048f, 0.16f, 0.048f, 0.10f, 0.24f, 0.14f, 1f, LoftShaders.MAT_CERAMIC, 0.16f, 0.15f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0.18f, 0.065f, 0.09f, 0.12f, 0.01f, 0.92f, 0.88f, 0.80f, 1f, LoftShaders.MAT_PLASTER, 0.70f, 0.0f)

        // Slot 1 (#32 Wine Glass base & stem): (-2.45, 1.06, -1.65)
        val copaLift = engine.slotAnim[1] * 0.12f
        d.drawMesh(d.cylinder, vp, -2.45f, 0.94f + copaLift, -1.65f, 0.12f, 0.016f, 0.12f, 0.82f, 0.88f, 0.92f, 1f, LoftShaders.MAT_STEEL, 0.12f, 0.65f)
        d.drawMesh(d.cylinder, vp, -2.45f, 1.04f + copaLift, -1.65f, 0.022f, 0.20f, 0.022f, 0.82f, 0.88f, 0.92f, 1f, LoftShaders.MAT_STEEL, 0.12f, 0.65f)

        // Grand Dining Table & Slot 2 (#33 Linen Tablecloth): spans X=-1.85..+1.85, Z=0.35
        d.drawMesh(d.box, vp, 0.0f, 0.78f, 0.35f, 3.65f, 0.07f, 1.32f, 0.56f, 0.40f, 0.26f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
        for (lx in floatArrayOf(-1.45f, 1.45f)) {
            d.drawMesh(d.box, vp, lx, 0.38f, 0.35f, 0.10f, 0.76f, 0.92f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
        }
        // Tailored linen tablecloth draped cleanly over table (ripples slightly when Slot 2 tapped)
        val clothLift = engine.slotPulse[2] * 0.04f
        d.drawMesh(d.box, vp, 0.0f, 0.825f + clothLift, 0.35f, 3.74f, 0.025f, 1.40f, 0.88f, 0.85f, 0.79f, 1f, LoftShaders.MAT_PLASTER, 0.84f, 0.0f)
        d.drawMesh(d.box, vp, -1.86f, 0.62f + clothLift, 0.35f, 0.03f, 0.42f, 1.40f, 0.84f, 0.81f, 0.75f, 1f, LoftShaders.MAT_PLASTER, 0.84f, 0.0f)
        d.drawMesh(d.box, vp, 1.86f, 0.62f + clothLift, 0.35f, 0.03f, 0.42f, 1.40f, 0.84f, 0.81f, 0.75f, 1f, LoftShaders.MAT_PLASTER, 0.84f, 0.0f)

        // Charger plate in center
        d.drawMesh(d.cylinder, vp, -0.05f, 0.848f, 0.55f, 0.48f, 0.022f, 0.48f, 0.18f, 0.20f, 0.23f, 1f, LoftShaders.MAT_SLATE, 0.28f, 0.12f)

        // Slot 3 (#34 Folded Napkin): (-1.10, 0.88, 0.48)
        val napLift = engine.slotAnim[3] * 0.10f
        d.drawMesh(d.box, vp, -1.10f, 0.86f + napLift, 0.48f, 0.24f, 0.04f, 0.34f, 0.34f, 0.44f, 0.52f, 1f, LoftShaders.MAT_PLASTER, 0.82f, 0.0f)
        d.drawMesh(d.torus, vp, -1.10f, 0.88f + napLift, 0.48f, 0.12f, 0.06f, 0.12f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)

        // Slot 4 (#35 Steel Fork): (-0.45, 0.86, 0.62)
        val forkLift = engine.slotAnim[4] * 0.12f
        d.drawMesh(d.box, vp, -0.45f, 0.86f + forkLift, 0.66f, 0.030f, 0.018f, 0.24f, 0.84f, 0.87f, 0.90f, 1f, LoftShaders.MAT_STEEL, 0.16f, 0.96f)
        for (ti in -1..1) {
            d.drawMesh(d.box, vp, -0.45f + ti * 0.024f, 0.86f + forkLift, 0.49f, 0.012f, 0.016f, 0.11f, 0.84f, 0.87f, 0.90f, 1f, LoftShaders.MAT_STEEL, 0.16f, 0.96f)
        }

        // Slot 5 (#36 Brass Spoon): (0.35, 0.86, 0.62)
        val spoonLift = engine.slotAnim[5] * 0.12f
        d.drawMesh(d.box, vp, 0.35f, 0.86f + spoonLift, 0.66f, 0.028f, 0.018f, 0.22f, 0.88f, 0.70f, 0.36f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.20f, 0.94f)
        d.drawMesh(d.sphere, vp, 0.35f, 0.86f + spoonLift, 0.50f, 0.085f, 0.024f, 0.12f, 0.88f, 0.70f, 0.36f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.20f, 0.94f)

        // Slot 6 (#37 Water Glass base): (1.10, 0.96, 0.45) — translucent body drawn in translucent pass
        d.drawMesh(d.cylinder, vp, 1.10f, 0.855f + engine.slotAnim[6] * 0.09f, 0.45f, 0.14f, 0.02f, 0.14f, 0.78f, 0.88f, 0.94f, 1f, LoftShaders.MAT_CERAMIC, 0.12f, 0.20f)

        // Slot 7 (#38 Sculptural Vase): (1.65, 1.08, -0.05)
        val vaseScale = 1f + engine.slotPulse[7] * 0.08f
        d.drawMesh(d.cylinder, vp, 1.65f, 1.06f, -0.05f, 0.24f * vaseScale, 0.44f * vaseScale, 0.24f * vaseScale, 0.90f, 0.88f, 0.83f, 1f, LoftShaders.MAT_CERAMIC, 0.24f, 0.04f)
        for (b in -1..1) {
            d.drawMesh(d.cylinder, vp, 1.65f + b * 0.05f, 1.38f, -0.05f, 0.018f, 0.36f, 0.018f, 0.34f, 0.48f, 0.28f, 1f, LoftShaders.MAT_OAK, 0.62f, 0.0f)
            d.drawMesh(d.sphere, vp, 1.65f + b * 0.08f, 1.54f, -0.05f, 0.11f, 0.11f, 0.11f, 0.88f, 0.78f, 0.62f, 1f, LoftShaders.MAT_PLASTER, 0.75f, 0.0f)
        }

        // Slot 8 (#39 Linear Chandelier): Suspended brass beam (2.15, 2.38, -1.25)
        d.drawMesh(d.cylinder, vp, 1.65f, 2.94f, -1.25f, 0.025f, 1.12f, 0.025f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.35f, 0.85f)
        d.drawMesh(d.cylinder, vp, 2.65f, 2.94f, -1.25f, 0.025f, 1.12f, 0.025f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.35f, 0.85f)
        d.drawMesh(d.box, vp, 2.15f, 2.38f, -1.25f, 1.65f, 0.055f, 0.065f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        val chLit = 0.65f + 0.35f * engine.slotAnim[8]
        for (gx in floatArrayOf(1.55f, 1.95f, 2.35f, 2.75f)) {
            d.drawMesh(d.sphere, vp, gx, 2.26f, -1.25f, 0.16f, 0.16f, 0.16f, 1.0f * chLit, 0.86f * chLit, 0.56f * chLit, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
        }

        // Slot 9 (#40 Walnut Serving Tray on Right Side Console): (3.05, 0.98, -0.15)
        d.drawMesh(d.box, vp, 3.08f, 0.44f, -0.15f, 0.82f, 0.88f, 1.48f, 0.44f, 0.30f, 0.20f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)
        val trayLift = engine.slotAnim[9] * 0.14f
        d.drawMesh(d.box, vp, 3.05f, 0.92f + trayLift, -0.15f, 0.56f, 0.036f, 0.78f, 0.64f, 0.46f, 0.28f, 1f, LoftShaders.MAT_OAK, 0.40f, 0.04f)
        d.drawMesh(d.box, vp, 3.05f, 0.96f + trayLift, -0.52f, 0.24f, 0.04f, 0.03f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        d.drawMesh(d.box, vp, 3.05f, 0.96f + trayLift, 0.22f, 0.24f, 0.04f, 0.03f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
    }

    private fun drawDiningGalleryTranslucent(vp: FloatArray, engine: KitchenGameEngine) {
        // Wine Glass bowl (#32)
        val copaLift = engine.slotAnim[1] * 0.12f
        d.drawMesh(d.cylinder, vp, -2.45f, 1.22f + copaLift, -1.65f, 0.15f, 0.18f, 0.15f, 0.78f, 0.88f, 0.94f, 0.42f, LoftShaders.MAT_GLASS, 0.08f, 0.25f)
        d.drawMesh(d.cylinder, vp, -2.45f, 1.18f + copaLift, -1.65f, 0.13f, 0.08f, 0.13f, 0.58f, 0.08f, 0.14f, 0.78f, LoftShaders.MAT_GLASS, 0.10f, 0.20f)
        // Water Glass crystal body (#37)
        val glLift = engine.slotAnim[6] * 0.09f
        d.drawMesh(d.cylinder, vp, 1.10f, 0.96f + glLift, 0.45f, 0.14f, 0.20f, 0.14f, 0.66f, 0.86f, 0.96f, 0.48f, LoftShaders.MAT_GLASS, 0.08f, 0.25f)
    }

    // =========================================================================
    // ROOM 5: Home Study (El Estudio) — Slots 0..9 (IDs 41..50)
    // =========================================================================
    private fun drawHomeStudyOpaque(vp: FloatArray, engine: KitchenGameEngine) {
        d.drawStandardLoftShell(
            vp = vp,
            floorRgb = Triple(0.42f, 0.31f, 0.21f),
            floorMat = LoftShaders.MAT_OAK,
            wallRgb = Triple(0.16f, 0.20f, 0.26f),
            accentWoodSlatsX = 0.35f
        )

        val t = engine.elapsedSeconds

        // Slot 0 (#41 Tall Bookshelf): Built-in oak bookcase (-3.35, 1.38, -1.45)
        d.drawMesh(d.box, vp, -3.52f, 1.36f, -1.45f, 0.56f, 2.72f, 1.76f, 0.46f, 0.33f, 0.22f, 1f, LoftShaders.MAT_OAK, 0.48f, 0.02f)
        for (sh in 0 until 5) {
            val sy = 0.32f + sh * 0.52f
            d.drawMesh(d.box, vp, -3.28f, sy, -1.45f, 0.42f, 0.055f, 1.66f, 0.62f, 0.46f, 0.30f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)
            // Curated rows of spines
            for (b in 0 until 5) {
                val br = if ((sh + b) % 3 == 0) 0.56f else if ((sh + b) % 3 == 1) 0.24f else 0.72f
                val bg = if ((sh + b) % 3 == 0) 0.26f else if ((sh + b) % 3 == 1) 0.36f else 0.64f
                val bb = if ((sh + b) % 3 == 0) 0.22f else if ((sh + b) % 3 == 1) 0.46f else 0.52f
                d.drawMesh(d.box, vp, -3.26f, sy + 0.20f, -2.06f + b * 0.28f, 0.30f, 0.34f, 0.08f, br, bg, bb, 1f, LoftShaders.MAT_PLASTER, 0.74f, 0.0f)
            }
        }

        // Slot 1 (#42 Hardcover Book): Featured terracotta monograph sliding out (-2.50, 1.38, -2.10)
        val bookPull = engine.slotAnim[1] * 0.26f
        d.drawMesh(d.box, vp, -2.50f, 1.24f, -2.42f, 0.72f, 0.06f, 0.44f, 0.60f, 0.44f, 0.29f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
        d.drawMesh(d.box, vp, -2.50f, 1.46f, -2.26f + bookPull, 0.26f, 0.38f, 0.10f, 0.76f, 0.32f, 0.22f, 1f, LoftShaders.MAT_CERAMIC, 0.46f, 0.04f)
        d.drawMesh(d.box, vp, -2.50f, 1.46f, -2.20f + bookPull, 0.22f, 0.32f, 0.02f, 0.88f, 0.72f, 0.38f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.90f)

        // Slot 2 (#43 Brass Globe): Pedestal & spinning world globe (-1.65, 1.24, -2.45)
        d.drawMesh(d.box, vp, -1.65f, 0.48f, -2.45f, 0.52f, 0.96f, 0.52f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_SLATE, 0.36f, 0.12f)
        d.drawMesh(d.cylinder, vp, -1.65f, 1.02f, -2.45f, 0.26f, 0.08f, 0.26f, 0.84f, 0.66f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        val globeSpin = t * (16f + engine.slotAnim[2] * 140f)
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -1.65f, 1.32f, -2.45f)
        Matrix.rotateM(d.parentMatrix, 0, 23f, 0f, 0f, 1f)
        Matrix.rotateM(d.parentMatrix, 0, globeSpin, 0f, 1f, 0f)
        d.drawChild(d.sphere, vp, d.parentMatrix, 0f, 0f, 0f, 0.42f, 0.42f, 0.42f, 0.22f, 0.42f, 0.52f, 1f, LoftShaders.MAT_CERAMIC, 0.28f, 0.14f)
        d.drawChild(d.torus, vp, d.parentMatrix, 0f, 0f, 0f, 0.48f, 0.48f, 0.12f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)

        // Slot 3 (#44 Architect's Desk): Wide smoked-walnut executive desk (spans X=-1.25..+1.95)
        d.drawMesh(d.box, vp, 0.35f, 0.76f, 0.10f, 3.25f, 0.08f, 1.18f, 0.48f, 0.34f, 0.22f, 1f, LoftShaders.MAT_OAK, 0.42f, 0.02f)
        for (lx in floatArrayOf(-1.12f, 1.82f)) {
            d.drawMesh(d.box, vp, lx, 0.38f, 0.10f, 0.08f, 0.76f, 0.96f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.36f, 0.85f)
        }

        // Slot 4 (#45 Studio Computer): Aluminum display on desk (-0.15, 1.16, -0.22)
        d.drawMesh(d.box, vp, -0.15f, 0.90f, -0.24f, 0.22f, 0.24f, 0.08f, 0.76f, 0.79f, 0.82f, 1f, LoftShaders.MAT_STEEL, 0.20f, 0.94f)
        d.drawMesh(d.box, vp, -0.15f, 1.24f, -0.22f, 0.96f, 0.58f, 0.045f, 0.12f, 0.13f, 0.15f, 1f, LoftShaders.MAT_STEEL, 0.24f, 0.90f)
        val screenGlow = 0.25f + 0.75f * engine.slotAnim[4]
        d.drawMesh(d.box, vp, -0.15f, 1.24f, -0.19f, 0.88f, 0.50f, 0.015f, 0.20f * screenGlow, 0.58f * screenGlow, 0.68f * screenGlow, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)

        // Slot 5 (#46 Mechanical Keyboard): (0.42, 0.82, 0.35)
        val kbPop = engine.slotPulse[5] * 0.04f
        d.drawMesh(d.box, vp, 0.42f, 0.82f + kbPop, 0.35f, 0.62f, 0.038f, 0.24f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_STEEL, 0.32f, 0.80f)
        d.drawMesh(d.box, vp, 0.42f, 0.845f + kbPop, 0.35f, 0.56f, 0.016f, 0.18f, 0.76f, 0.75f, 0.72f, 1f, LoftShaders.MAT_CERAMIC, 0.38f, 0.05f)

        // Slot 6 (#47 Leather Notebook): (1.15, 0.82, 0.32)
        val nbLift = engine.slotAnim[6] * 0.08f
        d.drawMesh(d.box, vp, 1.15f, 0.82f + nbLift, 0.32f, 0.42f, 0.036f, 0.32f, 0.46f, 0.28f, 0.16f, 1f, LoftShaders.MAT_OAK, 0.50f, 0.02f)
        d.drawMesh(d.box, vp, 1.15f, 0.842f + nbLift, 0.32f, 0.37f, 0.016f, 0.27f, 0.94f, 0.91f, 0.84f, 1f, LoftShaders.MAT_PLASTER, 0.75f, 0.0f)

        // Slot 7 (#48 Brass Ballpoint Pen): (1.72, 0.84, 0.22)
        val penHover = engine.slotAnim[7] * 0.14f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 1.72f, 0.83f + penHover, 0.22f)
        Matrix.rotateM(d.parentMatrix, 0, 32f, 0f, 1f, 0f)
        Matrix.rotateM(d.parentMatrix, 0, 90f - engine.slotAnim[7] * 48f, 1f, 0f, 0f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0f, 0f, 0.028f, 0.26f, 0.028f, 0.88f, 0.70f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.20f, 0.95f)

        // Slot 8 (#49 Desk Telephone on Side Pedestal): (2.45, 0.96, -1.45)
        d.drawMesh(d.box, vp, 2.45f, 0.42f, -1.45f, 0.76f, 0.84f, 0.64f, 0.46f, 0.33f, 0.22f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)
        d.drawMesh(d.box, vp, 2.45f, 0.88f, -1.45f, 0.34f, 0.09f, 0.28f, 0.14f, 0.15f, 0.18f, 1f, LoftShaders.MAT_STEEL, 0.30f, 0.80f)
        val phoneLift = engine.slotAnim[8] * 0.18f
        d.drawMesh(d.box, vp, 2.45f, 0.96f + phoneLift, -1.45f, 0.38f, 0.06f, 0.10f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.24f, 0.84f)

        // Slot 9 (#50 Wall Calendar): Crisp architectural wall grid (3.05, 1.88, -2.85)
        val calPop = engine.slotAnim[9] * 0.07f
        d.drawMesh(d.box, vp, 3.05f, 1.88f, -3.12f + calPop, 0.88f, 1.06f, 0.04f, 0.92f, 0.90f, 0.86f, 1f, LoftShaders.MAT_PLASTER, 0.75f, 0.0f)
        d.drawMesh(d.box, vp, 3.05f, 2.26f, -3.09f + calPop, 0.88f, 0.26f, 0.02f, 0.18f, 0.24f, 0.32f, 1f, LoftShaders.MAT_SLATE, 0.38f, 0.10f)
        d.drawMesh(d.box, vp, 3.05f, 2.42f, -3.08f + calPop, 0.32f, 0.05f, 0.05f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        d.drawMesh(d.box, vp, 3.16f, 1.72f, -3.09f + calPop, 0.18f, 0.16f, 0.02f, 0.86f, 0.36f, 0.24f, 1f, LoftShaders.MAT_CERAMIC, 0.40f, 0.04f)
    }

    private fun drawHomeStudyTranslucent(vp: FloatArray, engine: KitchenGameEngine) {
        val glow = 0.65f + 0.35f * engine.duskBlend
        d.drawMesh(d.sphere, vp, 0.35f, 2.38f, 0.10f, 0.24f, 0.24f, 0.24f, 1.0f * glow, 0.84f * glow, 0.52f * glow, 0.38f, LoftShaders.MAT_GLASS, 0.08f, 0.20f)
    }
}
