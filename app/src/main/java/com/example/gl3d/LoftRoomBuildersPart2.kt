package com.example.gl3d

import android.opengl.GLES30
import android.opengl.Matrix
import com.example.KitchenGameEngine
import kotlin.math.cos
import kotlin.math.sin

/**
 * Real-time OpenGL ES 3.0 architectural builders for Rooms 6–10:
 * Room 6: Primary Bedroom (El Dormitorio)
 * Room 7: Spa Bathroom (El Baño)
 * Room 8: Laundry Room (La Lavandería)
 * Room 9: Rooftop Terrace (La Terraza)
 * Room 10: Workshop Garage (El Garaje)
 */
class LoftRoomBuildersPart2(
    private val d: LoftDrawContext
) {
    fun drawOpaqueRoom(roomId: Int, vp: FloatArray, engine: KitchenGameEngine) {
        when (roomId) {
            6 -> drawBedroomOpaque(vp, engine)
            7 -> drawBathroomOpaque(vp, engine)
            8 -> drawLaundryOpaque(vp, engine)
            9 -> drawTerraceOpaque(vp, engine)
            10 -> drawGarageOpaque(vp, engine)
        }
    }

    fun drawTranslucentRoom(roomId: Int, vp: FloatArray, engine: KitchenGameEngine) {
        GLES30.glDepthMask(false)
        when (roomId) {
            6 -> drawBedroomTranslucent(vp, engine)
            7 -> drawBathroomTranslucent(vp, engine)
            8 -> drawLaundryTranslucent(vp, engine)
            9 -> drawTerraceTranslucent(vp, engine)
            10 -> drawGarageTranslucent(vp, engine)
        }
        GLES30.glDepthMask(true)
    }

    // =========================================================================
    // ROOM 6: Primary Bedroom (El Dormitorio) — Slots 0..9 (IDs 51..60)
    // =========================================================================
    private fun drawBedroomOpaque(vp: FloatArray, engine: KitchenGameEngine) {
        d.drawStandardLoftShell(
            vp = vp,
            floorRgb = Triple(0.48f, 0.37f, 0.26f),
            floorMat = LoftShaders.MAT_OAK,
            wallRgb = Triple(0.25f, 0.24f, 0.24f),
            accentWoodSlatsX = -1.25f
        )

        // Slot 0 (#51 Oak Wardrobe): Slatted wardrobe along left wall (-3.45, 1.28, -1.05)
        d.drawMesh(d.box, vp, -3.56f, 1.28f, -1.05f, 0.84f, 2.54f, 1.66f, 0.56f, 0.42f, 0.28f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)
        // Hinged wardrobe door swings open on tap
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -3.12f, 1.28f, -1.84f)
        Matrix.rotateM(d.parentMatrix, 0, -engine.slotAnim[0] * 62f, 0f, 1f, 0f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0f, 0.78f, 0.06f, 2.46f, 1.56f, 0.64f, 0.48f, 0.32f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0.06f, 0f, 1.44f, 0.03f, 0.72f, 0.03f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)

        // Slot 1 (#52 Linen Shirt): Crisp white shirt on brass valet stand (-2.55, 1.38, -1.95)
        d.drawMesh(d.cylinder, vp, -2.55f, 0.88f, -2.05f, 0.038f, 1.76f, 0.038f, 0.84f, 0.66f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.92f)
        d.drawMesh(d.box, vp, -2.55f, 1.68f, -2.05f, 0.52f, 0.035f, 0.035f, 0.84f, 0.66f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.92f)
        val shirtSway = sin(engine.elapsedSeconds * 5f) * engine.slotPulse[1] * 10f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -2.55f, 1.66f, -2.02f)
        Matrix.rotateM(d.parentMatrix, 0, shirtSway, 0f, 0f, 1f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, -0.34f, 0f, 0.48f, 0.68f, 0.14f, 0.92f, 0.91f, 0.88f, 1f, LoftShaders.MAT_PLASTER, 0.84f, 0.0f)

        // Slot 2 (#53 Nightstand): Low oak bedside table (-1.85, 0.48, -2.25)
        d.drawMesh(d.box, vp, -1.85f, 0.34f, -2.25f, 0.72f, 0.52f, 0.64f, 0.60f, 0.45f, 0.30f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)
        d.drawMesh(d.box, vp, -1.85f, 0.62f, -2.25f, 0.76f, 0.05f, 0.68f, 0.18f, 0.20f, 0.23f, 1f, LoftShaders.MAT_SLATE, 0.34f, 0.12f)

        // Slot 3 (#54 Alarm Clock): Minimalist brass clock on nightstand (-1.55, 0.86, -2.18)
        val buzz = sin(engine.elapsedSeconds * 44f) * engine.slotPulse[3] * 0.015f
        d.drawMesh(d.cylinder, vp, -1.62f + buzz, 0.74f, -2.18f, 0.18f, 0.18f, 0.12f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        val clkGlow = 0.40f + 0.60f * engine.slotAnim[3]
        d.drawMesh(d.box, vp, -1.62f + buzz, 0.74f, -2.11f, 0.13f, 0.09f, 0.02f, 1.0f * clkGlow, 0.76f * clkGlow, 0.38f * clkGlow, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)

        // Slot 4 (#55 Platform Bed): Architectural oak platform + upholstered headboard (center X=0.15, Z=-0.65)
        d.drawMesh(d.box, vp, 0.15f, 0.22f, -0.65f, 2.38f, 0.28f, 2.58f, 0.58f, 0.43f, 0.28f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)
        d.drawMesh(d.box, vp, 0.15f, 0.98f, -2.02f, 2.66f, 1.24f, 0.18f, 0.26f, 0.27f, 0.30f, 1f, LoftShaders.MAT_PLASTER, 0.84f, 0.0f)
        // Mattress
        d.drawMesh(d.box, vp, 0.15f, 0.48f, -0.65f, 2.18f, 0.28f, 2.34f, 0.90f, 0.89f, 0.86f, 1f, LoftShaders.MAT_PLASTER, 0.88f, 0.0f)

        // Slot 5 (#56 Linen Pillow): Plush pillow pair near headboard (-0.15, 0.88, -1.88)
        val pilHop = engine.slotAnim[5] * 0.10f
        d.drawMesh(d.box, vp, -0.35f, 0.70f + pilHop, -1.58f, 0.84f, 0.20f, 0.46f, 0.94f, 0.92f, 0.88f, 1f, LoftShaders.MAT_PLASTER, 0.86f, 0.0f)
        d.drawMesh(d.box, vp, 0.62f, 0.70f + pilHop * 0.6f, -1.58f, 0.84f, 0.20f, 0.46f, 0.92f, 0.90f, 0.86f, 1f, LoftShaders.MAT_PLASTER, 0.86f, 0.0f)

        // Slot 6 (#57 Wool Blanket): Folded warm-terracotta/slate throw across foot of bed (0.45, 0.68, 0.45)
        val blLift = engine.slotPulse[6] * 0.05f
        d.drawMesh(d.box, vp, 0.15f, 0.64f + blLift, 0.22f, 2.24f, 0.09f, 0.78f, 0.54f, 0.36f, 0.28f, 1f, LoftShaders.MAT_PLASTER, 0.88f, 0.0f)

        // Slot 7 (#58 Crisp Bedsheet): Smooth turned-down cotton top sheet (1.05, 0.68, -0.65)
        val shLift = engine.slotPulse[7] * 0.05f
        d.drawMesh(d.box, vp, 0.15f, 0.635f + shLift, -0.78f, 2.22f, 0.045f, 1.32f, 0.84f, 0.86f, 0.88f, 1f, LoftShaders.MAT_PLASTER, 0.84f, 0.0f)

        // Slot 8 (#59 Oak Dresser) & Slot 9 (#60 Sliding Drawer): (2.65, 0.62, -2.25)
        d.drawMesh(d.box, vp, 2.65f, 0.56f, -2.25f, 1.56f, 1.12f, 0.78f, 0.56f, 0.42f, 0.28f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)
        d.drawMesh(d.box, vp, 2.65f, 1.14f, -2.25f, 1.62f, 0.05f, 0.82f, 0.18f, 0.20f, 0.23f, 1f, LoftShaders.MAT_SLATE, 0.32f, 0.12f)
        // Top sliding drawer pulls cleanly forward when tapped!
        val drPull = engine.slotAnim[9] * 0.42f
        d.drawMesh(d.box, vp, 2.65f, 0.86f, -1.84f + drPull, 1.44f, 0.32f, 0.52f, 0.64f, 0.48f, 0.32f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
        d.drawMesh(d.box, vp, 2.65f, 0.86f, -1.56f + drPull, 0.48f, 0.032f, 0.035f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
    }

    private fun drawBedroomTranslucent(vp: FloatArray, engine: KitchenGameEngine) {
        val glow = 0.65f + 0.35f * engine.duskBlend
        d.drawMesh(d.box, vp, 0.15f, 1.62f, -2.08f, 2.48f, 0.04f, 0.04f, 1.0f * glow, 0.82f * glow, 0.52f * glow, 0.85f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
    }

    // =========================================================================
    // ROOM 7: Spa Bathroom (El Baño) — Slots 0..9 (IDs 61..70)
    // =========================================================================
    private fun drawBathroomOpaque(vp: FloatArray, engine: KitchenGameEngine) {
        d.drawStandardLoftShell(
            vp = vp,
            floorRgb = Triple(0.36f, 0.37f, 0.36f),
            floorMat = LoftShaders.MAT_SLATE,
            wallRgb = Triple(0.30f, 0.31f, 0.31f),
            accentWoodSlatsX = 0.42f
        )

        // Slot 0 (#61 Rain Shower): Matte-black architectural rainfall head (-3.30, 1.55, -1.65)
        d.drawMesh(d.box, vp, -3.30f, 0.05f, -1.65f, 1.32f, 0.10f, 1.42f, 0.22f, 0.24f, 0.26f, 1f, LoftShaders.MAT_SLATE, 0.36f, 0.10f)
        d.drawMesh(d.cylinder, vp, -3.30f, 2.48f, -1.65f, 0.48f, 0.045f, 0.48f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.30f, 0.88f)
        d.drawMesh(d.cylinder, vp, -3.30f, 2.86f, -1.65f, 0.04f, 0.76f, 0.04f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.30f, 0.88f)

        // Recessed stone ledge holding Soap (#62) & Shampoo (#63)
        d.drawMesh(d.box, vp, -2.10f, 0.94f, -2.72f, 1.18f, 0.06f, 0.36f, 0.20f, 0.22f, 0.24f, 1f, LoftShaders.MAT_SLATE, 0.34f, 0.10f)

        // Slot 1 (#62 Artisan Soap): (-2.42, 1.05, -2.65)
        val soapHop = engine.slotAnim[1] * 0.10f
        d.drawMesh(d.box, vp, -2.42f, 1.01f + soapHop, -2.65f, 0.22f, 0.08f, 0.15f, 0.86f, 0.88f, 0.78f, 1f, LoftShaders.MAT_CERAMIC, 0.32f, 0.04f)

        // Slot 2 (#63 Shampoo Bottle): Amber glass pump bottle (-1.78, 1.18, -2.65)
        val shamPop = engine.slotPulse[2] * 0.05f
        d.drawMesh(d.cylinder, vp, -1.78f, 1.14f - shamPop, -2.65f, 0.14f, 0.32f, 0.14f, 0.54f, 0.30f, 0.14f, 1f, LoftShaders.MAT_CERAMIC, 0.18f, 0.12f)
        d.drawMesh(d.cylinder, vp, -1.78f, 1.34f - shamPop, -2.65f, 0.04f, 0.10f, 0.04f, 0.12f, 0.13f, 0.15f, 1f, LoftShaders.MAT_STEEL, 0.32f, 0.82f)

        // Slot 3 (#64 Soaking Bathtub): Freestanding matte-stone architectural tub (-0.65, 0.52, 0.35)
        d.drawMesh(d.box, vp, -0.65f, 0.34f, 0.35f, 2.02f, 0.68f, 1.06f, 0.90f, 0.90f, 0.88f, 1f, LoftShaders.MAT_CERAMIC, 0.26f, 0.04f)
        d.drawMesh(d.box, vp, -0.65f, 0.62f, 0.35f, 1.78f, 0.18f, 0.82f, 0.76f, 0.78f, 0.80f, 1f, LoftShaders.MAT_SLATE, 0.36f, 0.08f)

        // Floating oak double vanity counter (holds Faucet #65, Toothbrush #67, Comb #68)
        d.drawMesh(d.box, vp, 1.35f, 0.68f, -2.42f, 2.45f, 0.44f, 0.78f, 0.62f, 0.46f, 0.30f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)
        d.drawMesh(d.box, vp, 1.35f, 0.92f, -2.42f, 2.52f, 0.06f, 0.82f, 0.88f, 0.88f, 0.86f, 1f, LoftShaders.MAT_CERAMIC, 0.24f, 0.05f)

        // Slot 4 (#65 Brass Faucet): Sculpted gooseneck brass spout (0.42, 1.08, -2.45)
        d.drawMesh(d.cylinder, vp, 0.42f, 1.12f, -2.62f, 0.045f, 0.38f, 0.045f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.20f, 0.94f)
        d.drawMesh(d.box, vp, 0.42f, 1.30f, -2.48f, 0.042f, 0.042f, 0.28f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.20f, 0.94f)

        // Slot 5 (#66 Waffle Towel): Warmed linen towel on brass wall rail (1.15, 1.32, -2.78)
        d.drawMesh(d.cylinder, vp, 1.15f, 1.62f, -3.02f, 0.64f, 0.032f, 0.032f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        val towSway = sin(engine.elapsedSeconds * 5f) * engine.slotPulse[5] * 8f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 1.15f, 1.60f, -2.98f)
        Matrix.rotateM(d.parentMatrix, 0, towSway, 1f, 0f, 0f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, -0.32f, 0f, 0.48f, 0.66f, 0.09f, 0.84f, 0.82f, 0.78f, 1f, LoftShaders.MAT_PLASTER, 0.88f, 0.0f)

        // Slot 6 (#67 Bamboo Toothbrush in slate cup): (1.72, 1.02, -2.35)
        d.drawMesh(d.cylinder, vp, 1.72f, 1.03f, -2.35f, 0.13f, 0.18f, 0.13f, 0.18f, 0.20f, 0.23f, 1f, LoftShaders.MAT_SLATE, 0.34f, 0.12f)
        val tbLift = engine.slotAnim[6] * 0.14f
        d.drawMesh(d.cylinder, vp, 1.72f, 1.14f + tbLift, -2.35f, 0.024f, 0.28f, 0.024f, 0.74f, 0.58f, 0.36f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
        d.drawMesh(d.box, vp, 1.74f, 1.26f + tbLift, -2.35f, 0.045f, 0.05f, 0.026f, 0.94f, 0.95f, 0.96f, 1f, LoftShaders.MAT_PLASTER, 0.72f, 0.0f)

        // Slot 7 (#68 Horn Comb): (2.28, 0.98, -2.25)
        val combLift = engine.slotAnim[7] * 0.12f
        d.drawMesh(d.box, vp, 2.28f, 0.97f + combLift, -2.25f, 0.28f, 0.025f, 0.08f, 0.40f, 0.28f, 0.18f, 1f, LoftShaders.MAT_OAK, 0.38f, 0.04f)

        // Slot 8 (#69 Modern Wall-Hung Toilet): (2.85, 0.58, -0.65)
        d.drawMesh(d.box, vp, 2.98f, 0.46f, -0.65f, 0.42f, 0.52f, 0.52f, 0.92f, 0.92f, 0.90f, 1f, LoftShaders.MAT_CERAMIC, 0.18f, 0.06f)
        d.drawMesh(d.cylinder, vp, 2.74f, 0.42f, -0.65f, 0.52f, 0.36f, 0.46f, 0.92f, 0.92f, 0.90f, 1f, LoftShaders.MAT_CERAMIC, 0.18f, 0.06f)
        val lidAngle = engine.slotAnim[8] * 78f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 2.94f, 0.62f, -0.65f)
        Matrix.rotateM(d.parentMatrix, 0, -lidAngle, 0f, 0f, 1f)
        d.drawChild(d.box, vp, d.parentMatrix, -0.22f, 0f, 0f, 0.48f, 0.035f, 0.44f, 0.94f, 0.94f, 0.92f, 1f, LoftShaders.MAT_CERAMIC, 0.18f, 0.06f)

        // Slot 9 (#70 Glass Scale): Dark digital floor scale (2.95, 0.16, 0.95)
        d.drawMesh(d.box, vp, 2.95f, 0.04f, 0.95f, 0.54f, 0.06f, 0.54f, 0.12f, 0.14f, 0.17f, 1f, LoftShaders.MAT_SLATE, 0.16f, 0.35f)
        val scLit = 0.25f + 0.75f * engine.slotAnim[9]
        d.drawMesh(d.box, vp, 2.95f, 0.075f, 0.78f, 0.22f, 0.01f, 0.08f, 0.42f * scLit, 0.88f * scLit, 0.96f * scLit, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
    }

    private fun drawBathroomTranslucent(vp: FloatArray, engine: KitchenGameEngine) {
        // Frosted glass shower partition
        d.drawMesh(d.box, vp, -2.62f, 1.38f, -1.65f, 0.035f, 2.66f, 1.38f, 0.76f, 0.86f, 0.92f, 0.26f, LoftShaders.MAT_GLASS, 0.08f, 0.25f)
        // Rain Shower water streams (Slot 0)
        val rain = engine.slotAnim[0]
        if (rain > 0.04f) {
            for (i in -1..1) {
                d.drawMesh(d.cylinder, vp, -3.30f + i * 0.12f, 1.26f, -1.65f, 0.022f * rain, 2.38f * rain, 0.022f * rain, 0.58f, 0.88f, 1.0f, 0.58f * rain, LoftShaders.MAT_EMISSIVE, 1f, 0f)
            }
        }
        // Soaking Bathtub water fill (Slot 3)
        val tubWater = 0.22f + 0.78f * engine.slotAnim[3]
        d.drawMesh(d.box, vp, -0.65f, 0.48f + tubWater * 0.14f, 0.35f, 1.74f, 0.03f, 0.78f, 0.42f, 0.80f, 0.94f, 0.54f * tubWater, LoftShaders.MAT_GLASS, 0.06f, 0.30f)
        // Brass Faucet water stream (Slot 4)
        val fFlow = engine.slotAnim[4]
        if (fFlow > 0.04f) {
            d.drawMesh(d.cylinder, vp, 0.42f, 1.12f, -2.35f, 0.032f * fFlow, 0.36f * fFlow, 0.032f * fFlow, 0.58f, 0.88f, 1.0f, 0.72f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
        }
    }

    // =========================================================================
    // ROOM 8: Laundry Room (La Lavandería) — Slots 0..9 (IDs 71..80)
    // =========================================================================
    private fun drawLaundryOpaque(vp: FloatArray, engine: KitchenGameEngine) {
        d.drawStandardLoftShell(
            vp = vp,
            floorRgb = Triple(0.24f, 0.25f, 0.27f),
            floorMat = LoftShaders.MAT_SLATE,
            wallRgb = Triple(0.26f, 0.27f, 0.29f),
            accentWoodSlatsX = null
        )

        val t = engine.elapsedSeconds

        // Slot 0 (#71 Washing Machine): Front-load graphite steel washer (-3.10, 0.62, -2.35)
        d.drawMesh(d.box, vp, -3.10f, 0.56f, -2.35f, 0.96f, 1.12f, 0.92f, 0.24f, 0.26f, 0.30f, 1f, LoftShaders.MAT_STEEL, 0.30f, 0.84f)
        d.drawMesh(d.torus, vp, -3.10f, 0.54f, -1.87f, 0.52f, 0.52f, 0.16f, 0.12f, 0.13f, 0.15f, 1f, LoftShaders.MAT_STEEL, 0.26f, 0.90f)
        // Spinning inner drum bar
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -3.10f, 0.54f, -1.90f)
        Matrix.rotateM(d.parentMatrix, 0, t * (engine.slotAnim[0] * 380f), 0f, 0f, 1f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0f, 0f, 0.32f, 0.05f, 0.03f, 0.52f, 0.78f, 0.94f, 1f, LoftShaders.MAT_CERAMIC, 0.24f, 0.10f)

        // Slot 1 (#72 Tumble Dryer): Matching brushed-steel dryer (-1.85, 0.62, -2.35)
        d.drawMesh(d.box, vp, -1.85f, 0.56f, -2.35f, 0.96f, 1.12f, 0.92f, 0.28f, 0.30f, 0.34f, 1f, LoftShaders.MAT_STEEL, 0.30f, 0.84f)
        d.drawMesh(d.torus, vp, -1.85f, 0.54f, -1.87f, 0.52f, 0.52f, 0.16f, 0.82f, 0.66f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.92f)
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -1.85f, 0.54f, -1.90f)
        Matrix.rotateM(d.parentMatrix, 0, -t * (engine.slotAnim[1] * 320f), 0f, 0f, 1f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0f, 0f, 0.32f, 0.05f, 0.03f, 0.94f, 0.78f, 0.54f, 1f, LoftShaders.MAT_PLASTER, 0.65f, 0.0f)

        // Butcher-block oak folding counter above appliances & right wall
        d.drawMesh(d.box, vp, -1.45f, 1.15f, -2.35f, 4.45f, 0.07f, 0.98f, 0.66f, 0.50f, 0.33f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)

        // Upper floating shelf + Slot 2 (#73 Detergent Jug): (-1.22, 1.98, -2.75)
        d.drawMesh(d.box, vp, -1.22f, 1.76f, -2.86f, 1.88f, 0.06f, 0.42f, 0.62f, 0.46f, 0.30f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)
        val detTilt = engine.slotAnim[2] * 28f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -1.22f, 1.98f, -2.82f)
        Matrix.rotateM(d.parentMatrix, 0, detTilt, 0f, 0f, 1f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0f, 0f, 0.26f, 0.36f, 0.18f, 0.30f, 0.66f, 0.78f, 1f, LoftShaders.MAT_CERAMIC, 0.24f, 0.06f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0.22f, 0f, 0.09f, 0.08f, 0.09f, 0.92f, 0.92f, 0.90f, 1f, LoftShaders.MAT_CERAMIC, 0.26f, 0.04f)

        // Slot 3 (#74 Woven Basket): Braided linen hamper (-0.62, 0.45, 0.92)
        val bskPop = engine.slotPulse[3] * 0.05f
        d.drawMesh(d.cylinder, vp, -0.62f, 0.34f + bskPop, 0.92f, 0.56f, 0.66f, 0.56f, 0.66f, 0.52f, 0.36f, 1f, LoftShaders.MAT_OAK, 0.64f, 0.0f)
        d.drawMesh(d.sphere, vp, -0.62f, 0.66f + bskPop, 0.92f, 0.48f, 0.18f, 0.48f, 0.88f, 0.86f, 0.82f, 1f, LoftShaders.MAT_PLASTER, 0.84f, 0.0f)

        // Slot 4 (#75 Folded Clothes): Neat stack of pressed garments on counter (0.18, 1.06, -2.25)
        for (i in 0 until 4) {
            val lift = engine.slotAnim[4] * (i * 0.03f)
            val shade = 0.86f - i * 0.12f
            d.drawMesh(d.box, vp, 0.18f, 1.24f + i * 0.075f + lift, -2.25f, 0.48f, 0.065f, 0.38f, shade, shade * 0.96f, shade * 0.92f, 1f, LoftShaders.MAT_PLASTER, 0.86f, 0.0f)
        }

        // Slot 5 (#76 Steam Iron on minimalist ironing board): (1.05, 1.02, 0.25)
        d.drawMesh(d.box, vp, 1.05f, 0.86f, 0.25f, 1.28f, 0.055f, 0.46f, 0.74f, 0.76f, 0.78f, 1f, LoftShaders.MAT_PLASTER, 0.78f, 0.0f)
        d.drawMesh(d.box, vp, 0.68f, 0.43f, 0.25f, 0.045f, 0.86f, 0.38f, 0.12f, 0.13f, 0.15f, 1f, LoftShaders.MAT_STEEL, 0.36f, 0.85f)
        d.drawMesh(d.box, vp, 1.42f, 0.43f, 0.25f, 0.045f, 0.86f, 0.38f, 0.12f, 0.13f, 0.15f, 1f, LoftShaders.MAT_STEEL, 0.36f, 0.85f)
        val ironGlide = sin(t * 4.5f) * engine.slotAnim[5] * 0.28f
        d.drawMesh(d.box, vp, 1.05f + ironGlide, 0.95f, 0.25f, 0.30f, 0.12f, 0.16f, 0.18f, 0.22f, 0.28f, 1f, LoftShaders.MAT_STEEL, 0.26f, 0.82f)
        d.drawMesh(d.box, vp, 1.05f + ironGlide, 1.04f, 0.25f, 0.22f, 0.045f, 0.05f, 0.84f, 0.66f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.92f)

        // Slot 6 (#77 Oak Broom): Leaning minimalist broom (1.72, 1.08, -2.58)
        val sweep = sin(t * 7f) * engine.slotAnim[6] * 14f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 1.72f, 0.0f, -2.58f)
        Matrix.rotateM(d.parentMatrix, 0, sweep, 0f, 0f, 1f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0.92f, 0f, 0.036f, 1.62f, 0.036f, 0.68f, 0.52f, 0.34f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0.12f, 0f, 0.38f, 0.22f, 0.10f, 0.78f, 0.66f, 0.44f, 1f, LoftShaders.MAT_PLASTER, 0.88f, 0.0f)

        // Slot 7 (#78 Steel Bucket): Galvanized pail (2.15, 0.42, 0.72)
        d.drawMesh(d.cylinder, vp, 2.15f, 0.26f, 0.72f, 0.44f, 0.48f, 0.44f, 0.58f, 0.61f, 0.65f, 1f, LoftShaders.MAT_STEEL, 0.34f, 0.86f)

        // Slot 8 (#79 Stick Vacuum): Sleek cordless stick vacuum on wall dock (2.75, 1.02, -2.10)
        val vacShift = sin(t * 6f) * engine.slotAnim[8] * 0.16f
        d.drawMesh(d.box, vp, 2.75f, 0.08f, -2.10f + vacShift, 0.34f, 0.10f, 0.24f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_STEEL, 0.32f, 0.82f)
        d.drawMesh(d.cylinder, vp, 2.75f, 0.78f, -2.14f + vacShift, 0.045f, 1.38f, 0.045f, 0.72f, 0.75f, 0.78f, 1f, LoftShaders.MAT_STEEL, 0.22f, 0.92f)
        d.drawMesh(d.cylinder, vp, 2.75f, 1.38f, -2.10f + vacShift, 0.14f, 0.28f, 0.14f, 0.24f, 0.46f, 0.56f, 1f, LoftShaders.MAT_CERAMIC, 0.24f, 0.15f)

        // Slot 9 (#80 Trash Bin): Matte-black step bin with animated lid (3.15, 0.52, -0.35)
        d.drawMesh(d.cylinder, vp, 3.15f, 0.34f, -0.35f, 0.46f, 0.68f, 0.46f, 0.12f, 0.13f, 0.15f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 3.36f, 0.68f, -0.35f)
        Matrix.rotateM(d.parentMatrix, 0, -engine.slotAnim[9] * 74f, 0f, 0f, 1f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, -0.21f, 0.02f, 0f, 0.48f, 0.045f, 0.48f, 0.16f, 0.18f, 0.20f, 1f, LoftShaders.MAT_STEEL, 0.32f, 0.86f)
    }

    private fun drawLaundryTranslucent(vp: FloatArray, engine: KitchenGameEngine) {
        // Washer & Dryer glass porthole covers
        d.drawMesh(d.sphere, vp, -3.10f, 0.54f, -1.86f, 0.38f, 0.38f, 0.08f, 0.62f, 0.82f, 0.92f, 0.34f, LoftShaders.MAT_GLASS, 0.08f, 0.25f)
        d.drawMesh(d.sphere, vp, -1.85f, 0.54f, -1.86f, 0.38f, 0.38f, 0.08f, 0.90f, 0.80f, 0.66f, 0.32f, LoftShaders.MAT_GLASS, 0.08f, 0.25f)
        // Water surface in steel bucket (#78)
        d.drawMesh(d.cylinder, vp, 2.15f, 0.44f, 0.72f, 0.40f, 0.02f, 0.40f, 0.44f, 0.82f, 0.96f, 0.62f, LoftShaders.MAT_GLASS, 0.06f, 0.28f)
    }

    // =========================================================================
    // ROOM 9: Rooftop Terrace (La Terraza) — Slots 0..9 (IDs 81..90)
    // =========================================================================
    private fun drawTerraceOpaque(vp: FloatArray, engine: KitchenGameEngine) {
        val t = engine.elapsedSeconds
        // Open-air architectural cedar plank deck + concrete parapet walls (NO ceiling beams!)
        d.drawMesh(d.box, vp, 0f, -0.08f, 0f, 8.2f, 0.16f, 6.6f, 0.50f, 0.36f, 0.24f, 1f, LoftShaders.MAT_OAK, 0.52f, 0.02f)
        d.drawMesh(d.box, vp, 0f, -0.20f, 0f, 8.32f, 0.10f, 6.72f, 0.14f, 0.15f, 0.17f, 1f, LoftShaders.MAT_SLATE, 0.45f, 0.10f)
        // Low architectural concrete parapet back & left walls (open sky above!)
        d.drawMesh(d.box, vp, 0f, 0.52f, -3.22f, 8.20f, 1.04f, 0.22f, 0.28f, 0.29f, 0.31f, 1f, LoftShaders.MAT_SLATE, 0.55f, 0.06f)
        d.drawMesh(d.box, vp, -4.02f, 0.52f, 0f, 0.22f, 1.04f, 6.60f, 0.28f, 0.29f, 0.31f, 1f, LoftShaders.MAT_SLATE, 0.55f, 0.06f)
        // Dynamic panoramic open-sky backdrop behind terrace
        val g = engine.goldenBlend; val dusk = engine.duskBlend
        val skyR = d.lerp(d.lerp(0.56f, 0.92f, g), 0.08f, dusk)
        val skyG = d.lerp(d.lerp(0.74f, 0.52f, g), 0.12f, dusk)
        val skyB = d.lerp(d.lerp(0.90f, 0.32f, g), 0.24f, dusk)
        d.drawMesh(d.box, vp, 0f, 2.35f, -3.68f, 9.60f, 3.60f, 0.06f, skyR, skyG, skyB, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)

        // Slot 0 (#81 Outdoor Grill): Matte-black steel grill (-3.20, 0.85, -1.65)
        d.drawMesh(d.box, vp, -3.20f, 0.48f, -1.65f, 1.06f, 0.84f, 0.68f, 0.12f, 0.13f, 0.15f, 1f, LoftShaders.MAT_STEEL, 0.36f, 0.85f)
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -3.20f, 0.90f, -1.96f)
        Matrix.rotateM(d.parentMatrix, 0, -engine.slotAnim[0] * 68f, 1f, 0f, 0f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0.14f, 0.32f, 1.04f, 0.28f, 0.64f, 0.16f, 0.18f, 0.20f, 1f, LoftShaders.MAT_STEEL, 0.32f, 0.88f)
        // Glowing grill embers inside
        val emb = 0.35f + 0.65f * engine.slotAnim[0]
        d.drawMesh(d.box, vp, -3.20f, 0.91f, -1.65f, 0.88f, 0.04f, 0.48f, 1.0f * emb, 0.42f * emb, 0.14f * emb, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)

        // Slot 1 (#82 Stone Planter) & Slot 2 (#83 Blooming Flower): (-2.35, 0.48, 0.92) & (-1.95, 0.98, 0.92)
        d.drawMesh(d.cylinder, vp, -2.15f, 0.32f, 0.92f, 0.64f, 0.62f, 0.64f, 0.66f, 0.38f, 0.26f, 1f, LoftShaders.MAT_CERAMIC, 0.56f, 0.02f)
        val flBloom = 1f + engine.slotAnim[2] * 0.28f
        d.drawMesh(d.cylinder, vp, -2.02f, 0.78f, 0.92f, 0.04f, 0.42f, 0.04f, 0.22f, 0.46f, 0.24f, 1f, LoftShaders.MAT_PLASTER, 0.68f, 0.0f)
        d.drawMesh(d.sphere, vp, -2.02f, 1.02f, 0.92f, 0.14f * flBloom, 0.14f * flBloom, 0.14f * flBloom, 0.96f, 0.78f, 0.24f, 1f, LoftShaders.MAT_CERAMIC, 0.42f, 0.0f)
        for (p in 0 until 6) {
            val a = p * 60f * (Math.PI.toFloat() / 180f)
            d.drawMesh(d.sphere, vp, -2.02f + cos(a) * 0.14f * flBloom, 1.02f, 0.92f + sin(a) * 0.14f * flBloom, 0.12f * flBloom, 0.06f, 0.12f * flBloom, 0.96f, 0.92f, 0.88f, 1f, LoftShaders.MAT_PLASTER, 0.66f, 0.0f)
        }

        // Slot 3 (#84 Olive Tree): Sculpted Mediterranean tree in cedar box (-1.25, 1.52, -2.15)
        d.drawMesh(d.box, vp, -1.25f, 0.32f, -2.15f, 0.78f, 0.64f, 0.78f, 0.48f, 0.34f, 0.22f, 1f, LoftShaders.MAT_OAK, 0.54f, 0.02f)
        val trSway = sin(t * 3.5f) * (1.2f + engine.slotPulse[3] * 6f)
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -1.25f, 0.62f, -2.15f)
        Matrix.rotateM(d.parentMatrix, 0, trSway, 0f, 0f, 1f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0.58f, 0f, 0.14f, 1.16f, 0.14f, 0.38f, 0.28f, 0.20f, 1f, LoftShaders.MAT_OAK, 0.76f, 0.0f)
        d.drawChild(d.sphere, vp, d.parentMatrix, 0f, 1.32f, 0f, 0.96f, 0.68f, 0.88f, 0.34f, 0.48f, 0.34f, 1f, LoftShaders.MAT_PLASTER, 0.74f, 0.0f)
        d.drawChild(d.sphere, vp, d.parentMatrix, 0.34f, 1.18f, 0.20f, 0.58f, 0.44f, 0.54f, 0.38f, 0.52f, 0.36f, 1f, LoftShaders.MAT_PLASTER, 0.74f, 0.0f)

        // Slot 4 (#85 Woven Hammock): Natural canvas hammock on twin teak posts (-0.15, 0.78, 0.55)
        d.drawMesh(d.cylinder, vp, -1.18f, 0.62f, 0.55f, 0.09f, 1.24f, 0.09f, 0.52f, 0.37f, 0.24f, 1f, LoftShaders.MAT_OAK, 0.52f, 0.02f)
        d.drawMesh(d.cylinder, vp, 0.88f, 0.62f, 0.55f, 0.09f, 1.24f, 0.09f, 0.52f, 0.37f, 0.24f, 1f, LoftShaders.MAT_OAK, 0.52f, 0.02f)
        val hamSwing = sin(t * 3.8f) * (4f + engine.slotAnim[4] * 18f)
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -0.15f, 1.05f, 0.55f)
        Matrix.rotateM(d.parentMatrix, 0, hamSwing, 1f, 0f, 0f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, -0.34f, 0f, 1.92f, 0.08f, 0.72f, 0.88f, 0.84f, 0.76f, 1f, LoftShaders.MAT_PLASTER, 0.84f, 0.0f)

        // Slot 5 (#86 Sun Parasol): Cantilevered terrace shade umbrella (0.68, 2.05, -1.95)
        d.drawMesh(d.cylinder, vp, 0.68f, 1.15f, -1.95f, 0.065f, 2.30f, 0.065f, 0.14f, 0.15f, 0.17f, 1f, LoftShaders.MAT_STEEL, 0.36f, 0.84f)
        val parScale = 0.84f + engine.slotAnim[5] * 0.26f
        d.drawMesh(d.cone, vp, 0.68f, 2.30f, -1.95f, 1.88f * parScale, 0.46f, 1.88f * parScale, 0.86f, 0.82f, 0.74f, 1f, LoftShaders.MAT_PLASTER, 0.82f, 0.0f)

        // Slot 6 (#87 Teak Bench): Architectural outdoor seating bench (1.38, 0.52, -1.55)
        d.drawMesh(d.box, vp, 1.38f, 0.44f, -1.55f, 1.48f, 0.08f, 0.54f, 0.60f, 0.44f, 0.28f, 1f, LoftShaders.MAT_OAK, 0.48f, 0.02f)
        d.drawMesh(d.box, vp, 0.74f, 0.22f, -1.55f, 0.08f, 0.44f, 0.48f, 0.12f, 0.13f, 0.15f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
        d.drawMesh(d.box, vp, 2.02f, 0.22f, -1.55f, 0.08f, 0.44f, 0.48f, 0.12f, 0.13f, 0.15f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)

        // Slot 7 (#88 Stone Fountain): Tiered dark-basalt water feature (2.25, 0.78, -1.75)
        d.drawMesh(d.cylinder, vp, 2.25f, 0.28f, -1.75f, 0.88f, 0.54f, 0.88f, 0.18f, 0.20f, 0.23f, 1f, LoftShaders.MAT_SLATE, 0.38f, 0.10f)
        d.drawMesh(d.cylinder, vp, 2.25f, 0.74f, -1.75f, 0.32f, 0.48f, 0.32f, 0.20f, 0.22f, 0.25f, 1f, LoftShaders.MAT_SLATE, 0.38f, 0.10f)

        // Slot 8 (#89 Brass Lantern): Architectural outdoor lantern on post (2.65, 1.12, 0.45)
        d.drawMesh(d.cylinder, vp, 2.65f, 0.48f, 0.45f, 0.07f, 0.96f, 0.07f, 0.12f, 0.13f, 0.15f, 1f, LoftShaders.MAT_STEEL, 0.36f, 0.85f)
        d.drawMesh(d.box, vp, 2.65f, 1.12f, 0.45f, 0.28f, 0.36f, 0.28f, 0.84f, 0.66f, 0.32f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.26f, 0.90f)
        val lanGlow = 0.55f + 0.45f * engine.slotAnim[8]
        d.drawMesh(d.sphere, vp, 2.65f, 1.12f, 0.45f, 0.16f, 0.20f, 0.16f, 1.0f * lanGlow, 0.82f * lanGlow, 0.44f * lanGlow, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)

        // Slot 9 (#90 City Bicycle): Minimalist matte-black commuter bike (3.15, 0.72, -0.55)
        val wheelSpin = t * engine.slotAnim[9] * 220f
        for (wz in floatArrayOf(-1.05f, -0.05f)) {
            Matrix.setIdentityM(d.parentMatrix, 0)
            Matrix.translateM(d.parentMatrix, 0, 3.15f, 0.36f, wz)
            Matrix.rotateM(d.parentMatrix, 0, 90f, 0f, 1f, 0f)
            Matrix.rotateM(d.parentMatrix, 0, wheelSpin, 0f, 0f, 1f)
            d.drawChild(d.torus, vp, d.parentMatrix, 0f, 0f, 0f, 0.68f, 0.68f, 0.14f, 0.12f, 0.13f, 0.15f, 1f, LoftShaders.MAT_STEEL, 0.48f, 0.60f)
            d.drawChild(d.box, vp, d.parentMatrix, 0f, 0f, 0f, 0.62f, 0.025f, 0.025f, 0.78f, 0.80f, 0.84f, 1f, LoftShaders.MAT_STEEL, 0.24f, 0.92f)
        }
        // Bike frame & saddle
        d.drawMesh(d.box, vp, 3.15f, 0.66f, -0.55f, 0.045f, 0.05f, 0.98f, 0.20f, 0.22f, 0.26f, 1f, LoftShaders.MAT_STEEL, 0.30f, 0.86f)
        d.drawMesh(d.box, vp, 3.15f, 0.86f, -0.14f, 0.42f, 0.04f, 0.045f, 0.14f, 0.15f, 0.18f, 1f, LoftShaders.MAT_STEEL, 0.32f, 0.86f)
        d.drawMesh(d.box, vp, 3.15f, 0.82f, -0.78f, 0.14f, 0.06f, 0.24f, 0.48f, 0.28f, 0.16f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.04f)
    }

    private fun drawTerraceTranslucent(vp: FloatArray, engine: KitchenGameEngine) {
        // Cascading water on Stone Fountain (Slot 7)
        val flow = 0.35f + 0.65f * engine.slotAnim[7]
        d.drawMesh(d.cylinder, vp, 2.25f, 0.76f, -1.75f, 0.38f * flow, 0.56f * flow, 0.38f * flow, 0.50f, 0.84f, 0.98f, 0.54f * flow, LoftShaders.MAT_GLASS, 0.06f, 0.28f)
        d.drawMesh(d.cylinder, vp, 2.25f, 0.52f, -1.75f, 0.82f, 0.03f, 0.82f, 0.42f, 0.78f, 0.94f, 0.58f, LoftShaders.MAT_GLASS, 0.06f, 0.28f)
    }

    // =========================================================================
    // ROOM 10: Workshop Garage (El Garaje) — Slots 0..9 (IDs 91..100)
    // =========================================================================
    private fun drawGarageOpaque(vp: FloatArray, engine: KitchenGameEngine) {
        d.drawStandardLoftShell(
            vp = vp,
            floorRgb = Triple(0.18f, 0.20f, 0.22f),
            floorMat = LoftShaders.MAT_SLATE,
            wallRgb = Triple(0.22f, 0.23f, 0.25f),
            accentWoodSlatsX = null
        )

        val t = engine.elapsedSeconds

        // Slot 0 (#91 Parked Car): Modern matte-slate coupe (-2.55, 0.72, 0.15)
        d.drawMesh(d.box, vp, -2.55f, 0.48f, 0.15f, 1.62f, 0.48f, 2.75f, 0.24f, 0.28f, 0.34f, 1f, LoftShaders.MAT_STEEL, 0.22f, 0.84f)
        d.drawMesh(d.box, vp, -2.55f, 0.88f, -0.05f, 1.38f, 0.42f, 1.42f, 0.20f, 0.24f, 0.30f, 1f, LoftShaders.MAT_STEEL, 0.20f, 0.86f)
        // LED Headlights illuminate brightly when tapped!
        val hl = 0.40f + 0.60f * engine.slotAnim[0]
        d.drawMesh(d.box, vp, -3.08f, 0.52f, 1.54f, 0.34f, 0.10f, 0.04f, 1.0f * hl, 0.96f * hl, 0.86f * hl, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
        d.drawMesh(d.box, vp, -2.02f, 0.52f, 1.54f, 0.34f, 0.10f, 0.04f, 1.0f * hl, 0.96f * hl, 0.86f * hl, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
        // 4 wheels on car
        for (wx in floatArrayOf(-3.36f, -1.74f)) {
            for (wz in floatArrayOf(-0.68f, 0.96f)) {
                Matrix.setIdentityM(d.parentMatrix, 0)
                Matrix.translateM(d.parentMatrix, 0, wx, 0.28f, wz)
                Matrix.rotateM(d.parentMatrix, 0, 90f, 0f, 0f, 1f)
                d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0f, 0f, 0.54f, 0.18f, 0.54f, 0.09f, 0.10f, 0.11f, 1f, LoftShaders.MAT_PLASTER, 0.72f, 0.05f)
            }
        }

        // Slot 1 (#92 Spare Wheel): Alloy rim & tire standing in foreground (-1.78, 0.48, 1.15)
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -1.52f, 0.36f, 1.48f)
        Matrix.rotateM(d.parentMatrix, 0, 26f, 0f, 1f, 0f)
        Matrix.rotateM(d.parentMatrix, 0, t * engine.slotAnim[1] * 240f, 0f, 0f, 1f)
        d.drawChild(d.torus, vp, d.parentMatrix, 0f, 0f, 0f, 0.64f, 0.64f, 0.42f, 0.10f, 0.11f, 0.12f, 1f, LoftShaders.MAT_PLASTER, 0.76f, 0.05f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0f, 0f, 0.46f, 0.06f, 0.08f, 0.76f, 0.79f, 0.83f, 1f, LoftShaders.MAT_STEEL, 0.22f, 0.94f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0f, 0f, 0.06f, 0.46f, 0.08f, 0.76f, 0.79f, 0.83f, 1f, LoftShaders.MAT_STEEL, 0.22f, 0.94f)

        // Solid-oak workshop workbench along back wall (holds Hammer #95 & Screwdriver #96)
        d.drawMesh(d.box, vp, 0.75f, 0.84f, -2.18f, 3.65f, 0.09f, 0.88f, 0.62f, 0.46f, 0.30f, 1f, LoftShaders.MAT_OAK, 0.48f, 0.02f)
        for (lx in floatArrayOf(-0.95f, 2.45f)) {
            d.drawMesh(d.box, vp, lx, 0.42f, -2.18f, 0.09f, 0.84f, 0.76f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.84f)
        }

        // Slot 2 (#93 Cycling Helmet): Matte aerodynamic shell on left workbench shelf (-0.95, 1.42, -2.65)
        val helmLift = engine.slotAnim[2] * 0.12f
        d.drawMesh(d.box, vp, -0.95f, 1.28f, -2.85f, 0.62f, 0.05f, 0.42f, 0.14f, 0.15f, 0.18f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
        d.drawMesh(d.hemisphere, vp, -0.95f, 1.32f + helmLift, -2.80f, 0.36f, 0.28f, 0.42f, 0.82f, 0.42f, 0.24f, 1f, LoftShaders.MAT_CERAMIC, 0.24f, 0.10f)

        // Slot 3 (#94 Tool Rack): Steel pegboard with organized wrenches (-0.05, 1.88, -2.92)
        d.drawMesh(d.box, vp, -0.05f, 1.88f, -3.12f, 1.48f, 0.96f, 0.05f, 0.15f, 0.17f, 0.20f, 1f, LoftShaders.MAT_STEEL, 0.44f, 0.78f)
        for (i in 0 until 5) {
            val wobble = sin(t * 9f + i) * engine.slotPulse[3] * 8f
            Matrix.setIdentityM(d.parentMatrix, 0)
            Matrix.translateM(d.parentMatrix, 0, -0.55f + i * 0.25f, 2.12f, -3.07f)
            Matrix.rotateM(d.parentMatrix, 0, wobble, 0f, 0f, 1f)
            d.drawChild(d.box, vp, d.parentMatrix, 0f, -0.22f, 0f, 0.055f, 0.44f, 0.025f, 0.80f, 0.83f, 0.87f, 1f, LoftShaders.MAT_STEEL, 0.18f, 0.95f)
        }

        // Slot 4 (#95 Oak Hammer): Forged steel claw hammer on workbench (0.42, 0.98, -2.05)
        val hamSwing = sin(engine.slotPulse[4] * 3.14159f) * 48f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 0.42f, 0.94f, -2.05f)
        Matrix.rotateM(d.parentMatrix, 0, hamSwing, 0f, 0f, 1f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0.18f, 0f, 0.042f, 0.36f, 0.042f, 0.68f, 0.50f, 0.30f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0.36f, 0f, 0.24f, 0.08f, 0.08f, 0.20f, 0.22f, 0.26f, 1f, LoftShaders.MAT_STEEL, 0.26f, 0.92f)

        // Slot 5 (#96 Screwdriver): Precision driver on workbench (1.05, 0.96, -2.02)
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 1.05f, 0.93f + engine.slotAnim[5] * 0.10f, -2.02f)
        Matrix.rotateM(d.parentMatrix, 0, t * engine.slotAnim[5] * 320f, 0f, 0f, 1f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0f, 0f, 0.10f, 0.06f, 0.06f, 0.18f, 0.82f, 0.32f, 0.22f, 1f, LoftShaders.MAT_CERAMIC, 0.26f, 0.06f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0f, -0.08f, 0.022f, 0.022f, 0.24f, 0.84f, 0.87f, 0.91f, 1f, LoftShaders.MAT_STEEL, 0.16f, 0.96f)

        // Slot 6 (#97 Hand Saw): Serrated steel hand saw mounted above bench (1.75, 1.68, -2.85)
        val sawMove = sin(t * 14f) * engine.slotAnim[6] * 0.12f
        d.drawMesh(d.box, vp, 1.75f + sawMove, 1.68f, -3.06f, 0.72f, 0.16f, 0.022f, 0.80f, 0.83f, 0.87f, 1f, LoftShaders.MAT_STEEL, 0.20f, 0.95f)
        d.drawMesh(d.box, vp, 2.16f + sawMove, 1.68f, -3.04f, 0.16f, 0.22f, 0.055f, 0.56f, 0.38f, 0.22f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)

        // Slot 7 (#98 Steel Toolbox): Hinged workshop chest in foreground (2.05, 0.65, 0.65)
        d.drawMesh(d.box, vp, 2.05f, 0.28f, 0.65f, 0.82f, 0.42f, 0.46f, 0.66f, 0.22f, 0.20f, 1f, LoftShaders.MAT_STEEL, 0.28f, 0.78f)
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 2.05f, 0.49f, 0.42f)
        Matrix.rotateM(d.parentMatrix, 0, -engine.slotAnim[7] * 72f, 1f, 0f, 0f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0.06f, 0.23f, 0.84f, 0.12f, 0.48f, 0.72f, 0.24f, 0.22f, 1f, LoftShaders.MAT_STEEL, 0.26f, 0.80f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0.16f, 0.23f, 0.28f, 0.04f, 0.04f, 0.84f, 0.86f, 0.90f, 1f, LoftShaders.MAT_STEEL, 0.22f, 0.92f)

        // Slot 8 (#99 Coiled Rope): Braided hemp rope hung on wall hook (2.72, 1.55, -2.45)
        val ropeSwing = sin(t * 5f) * engine.slotPulse[8] * 12f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, 2.72f, 1.72f, -3.02f)
        Matrix.rotateM(d.parentMatrix, 0, ropeSwing, 0f, 0f, 1f)
        d.drawChild(d.torus, vp, d.parentMatrix, 0f, -0.22f, 0f, 0.56f, 0.56f, 0.24f, 0.76f, 0.64f, 0.44f, 1f, LoftShaders.MAT_PLASTER, 0.88f, 0.0f)
        d.drawChild(d.torus, vp, d.parentMatrix, 0f, -0.22f, 0.05f, 0.46f, 0.46f, 0.22f, 0.72f, 0.60f, 0.40f, 1f, LoftShaders.MAT_PLASTER, 0.88f, 0.0f)

        // Slot 9 (#100 Paint Can): Brushed steel paint tin with lifting lid (3.12, 0.52, 0.15)
        d.drawMesh(d.cylinder, vp, 3.12f, 0.24f, 0.15f, 0.40f, 0.48f, 0.40f, 0.76f, 0.79f, 0.82f, 1f, LoftShaders.MAT_STEEL, 0.22f, 0.92f)
        d.drawMesh(d.cylinder, vp, 3.12f, 0.48f, 0.15f, 0.36f, 0.02f, 0.36f, 0.22f, 0.54f, 0.62f, 1f, LoftShaders.MAT_CERAMIC, 0.16f, 0.10f)
        val lidLift = engine.slotAnim[9] * 0.20f
        d.drawMesh(d.cylinder, vp, 3.12f, 0.50f + lidLift, 0.15f, 0.42f, 0.03f, 0.42f, 0.82f, 0.85f, 0.88f, 1f, LoftShaders.MAT_STEEL, 0.20f, 0.94f)
    }

    private fun drawGarageTranslucent(vp: FloatArray, engine: KitchenGameEngine) {
        // Car windshield tinted glass
        d.drawMesh(d.box, vp, -2.55f, 0.88f, 0.66f, 1.28f, 0.34f, 0.04f, 0.18f, 0.26f, 0.34f, 0.64f, LoftShaders.MAT_GLASS, 0.08f, 0.30f)
        // Overhead workshop industrial tube light
        val glow = 0.75f + 0.25f * engine.duskBlend
        d.drawMesh(d.box, vp, 0.45f, 3.15f, -0.65f, 2.85f, 0.06f, 0.16f, 0.96f * glow, 0.96f * glow, 0.92f * glow, 0.88f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
    }
}
