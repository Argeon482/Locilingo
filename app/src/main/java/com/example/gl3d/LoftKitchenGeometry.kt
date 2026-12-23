package com.example.gl3d

import android.opengl.GLES30
import android.opengl.Matrix
import com.example.KitchenGameEngine
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws the entire Modern Architectural Loft Kitchen in real-time 3D OpenGL ES 3.0:
 * honed dark slate floors & counters, quarter-sawn white oak millwork, blackened steel mullions,
 * brushed brass & hammered copper accents, warm glass pendants, and all 10 articulated fixtures.
 */
class LoftKitchenGeometry(
    private val box: GpuMesh,
    private val cylinder: GpuMesh,
    private val cone: GpuMesh,
    private val sphere: GpuMesh,
    private val hemisphere: GpuMesh,
    private val torus: GpuMesh
) {
    private val model = FloatArray(16)
    private val mvp = FloatArray(16)
    private val invModel = FloatArray(16)
    private val normalMat3 = FloatArray(9)
    private val parentMatrix = FloatArray(16)
    private val childMatrix = FloatArray(16)

    // Uniform handles bound before drawing
    private var uMvp = -1
    private var uModel = -1
    private var uNormalMatrix = -1
    private var uColor = -1
    private var uMat = -1
    private var uRough = -1
    private var uMetal = -1

    fun bindUniforms(program: Int) {
        uMvp = GLES30.glGetUniformLocation(program, "uMVP")
        uModel = GLES30.glGetUniformLocation(program, "uModel")
        uNormalMatrix = GLES30.glGetUniformLocation(program, "uNormalMatrix")
        uColor = GLES30.glGetUniformLocation(program, "uBaseColor")
        uMat = GLES30.glGetUniformLocation(program, "uMaterialType")
        uRough = GLES30.glGetUniformLocation(program, "uRoughness")
        uMetal = GLES30.glGetUniformLocation(program, "uMetallic")
    }

    fun drawOpaqueScene(vp: FloatArray, engine: KitchenGameEngine) {
        drawLoftArchitecture(vp, engine)
        drawFrontDoorOpaque(vp, engine)
        drawLoftWindowFrame(vp, engine)
        drawRefrigerator(vp, engine)
        drawCounterAndStove(vp, engine)
        drawStoneSinkOpaque(vp, engine)
        drawCoffeeCounter(vp, engine)
        drawWallShelfAndPlatters(vp, engine)
        drawDiningTableAndBread(vp, engine)
        drawWoodenChair(vp, engine)
        drawFruitBowlAndKnife(vp, engine)
    }

    fun drawTranslucentScene(vp: FloatArray, engine: KitchenGameEngine) {
        GLES30.glDepthMask(false)
        drawLoftWindowGlassAndShafts(vp, engine)
        drawFrontDoorPortholeGlass(vp, engine)
        drawOvenAndPendantGlass(vp, engine)
        drawSinkWaterAndStoveFlames(vp, engine)
        GLES30.glDepthMask(true)
    }

    private fun drawLoftArchitecture(vp: FloatArray, engine: KitchenGameEngine) {
        // Honed dark-slate floor slab
        drawMesh(box, vp, 0f, -0.08f, 0f, 8.2f, 0.16f, 6.6f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_SLATE, 0.36f, 0.08f)

        // Subtle architectural plinth trim under room edge
        drawMesh(box, vp, 0f, -0.20f, 0f, 8.32f, 0.10f, 6.72f, 0.08f, 0.09f, 0.11f, 1f, LoftShaders.MAT_STEEL, 0.55f, 0.6f)

        // Back wall — Architectural warm charcoal plaster (left & right of the tall loft window opening)
        drawMesh(box, vp, -3.12f, 1.80f, -3.26f, 1.88f, 3.60f, 0.16f, 0.21f, 0.23f, 0.26f, 1f, LoftShaders.MAT_PLASTER, 0.80f, 0.0f)
        drawMesh(box, vp, 1.92f, 1.80f, -3.26f, 4.30f, 3.60f, 0.16f, 0.22f, 0.24f, 0.27f, 1f, LoftShaders.MAT_PLASTER, 0.80f, 0.0f)
        // Below & above tall loft window opening
        drawMesh(box, vp, -1.25f, 0.38f, -3.26f, 2.10f, 0.76f, 0.16f, 0.21f, 0.23f, 0.26f, 1f, LoftShaders.MAT_PLASTER, 0.80f, 0.0f)
        drawMesh(box, vp, -1.25f, 3.38f, -3.26f, 2.10f, 0.44f, 0.16f, 0.21f, 0.23f, 0.26f, 1f, LoftShaders.MAT_PLASTER, 0.80f, 0.0f)

        // Architectural honed-slate backsplash panel behind stove & sink
        drawMesh(box, vp, 1.78f, 1.38f, -3.15f, 3.55f, 0.92f, 0.05f, 0.14f, 0.16f, 0.19f, 1f, LoftShaders.MAT_SLATE, 0.34f, 0.12f)

        // Warm vertical quarter-sawn oak architectural accent slats (beside window & stove)
        for (i in 0 until 7) {
            val sx = -0.14f + i * 0.085f
            drawMesh(box, vp, sx, 2.38f, -3.15f, 0.045f, 2.10f, 0.045f, 0.62f, 0.46f, 0.30f, 1f, LoftShaders.MAT_OAK, 0.50f, 0.0f)
        }

        // Left wall — split around recessed Front Door opening (Z: 0.55..1.75, Y: 0..2.42)
        drawMesh(box, vp, -4.06f, 1.80f, -1.35f, 0.16f, 3.60f, 3.82f, 0.20f, 0.22f, 0.25f, 1f, LoftShaders.MAT_PLASTER, 0.82f, 0.0f)
        drawMesh(box, vp, -4.06f, 1.80f, 2.48f, 0.16f, 3.60f, 1.50f, 0.20f, 0.22f, 0.25f, 1f, LoftShaders.MAT_PLASTER, 0.82f, 0.0f)
        drawMesh(box, vp, -4.06f, 3.01f, 1.15f, 0.16f, 1.18f, 1.24f, 0.20f, 0.22f, 0.25f, 1f, LoftShaders.MAT_PLASTER, 0.82f, 0.0f)

        // Sleek blackened-steel architectural baseboard reveal
        drawMesh(box, vp, 0f, 0.04f, -3.16f, 8.0f, 0.08f, 0.04f, 0.09f, 0.10f, 0.12f, 1f, LoftShaders.MAT_STEEL, 0.48f, 0.7f)
        drawMesh(box, vp, -3.96f, 0.04f, -1.35f, 0.04f, 0.08f, 3.80f, 0.09f, 0.10f, 0.12f, 1f, LoftShaders.MAT_STEEL, 0.48f, 0.7f)

        // Exposed blackened-steel loft ceiling I-beams
        for (bz in floatArrayOf(-2.65f, -0.45f, 1.75f)) {
            drawMesh(box, vp, 0f, 3.52f, bz, 8.10f, 0.14f, 0.12f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.75f)
        }
        drawMesh(box, vp, -3.92f, 3.52f, 0f, 0.14f, 0.14f, 6.45f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.75f)

        // Twin architectural pendant light down-rods over the white-oak dining table
        for (px in floatArrayOf(-0.55f, 0.25f)) {
            drawMesh(cylinder, vp, px, 2.86f, 0.66f, 0.022f, 1.28f, 0.022f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.35f, 0.85f)
            drawMesh(cylinder, vp, px, 2.22f, 0.66f, 0.085f, 0.08f, 0.085f, 0.78f, 0.60f, 0.32f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.25f, 0.90f)
        }

        // Dynamic exterior sky backdrop behind the tall loft window (transitions Morning / Golden / Evening)
        val g = engine.goldenBlend
        val d = engine.duskBlend
        val skyR = lerp(lerp(0.68f, 0.95f, g), 0.10f, d)
        val skyG = lerp(lerp(0.80f, 0.56f, g), 0.15f, d)
        val skyB = lerp(lerp(0.92f, 0.34f, g), 0.29f, d)
        drawMesh(box, vp, -1.25f, 1.98f, -3.55f, 2.45f, 2.60f, 0.06f, skyR, skyG, skyB, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
    }

    // #1 Front Door (la puerta) — Heavy dark-oak loft door with 3D brushed-brass ship's porthole
    private fun drawFrontDoorOpaque(vp: FloatArray, engine: KitchenGameEngine) {
        // Warm glowing foyer portal revealed behind door when it swings open
        val portalGlow = 0.35f + 0.65f * engine.doorAngle.coerceIn(0f, 1f)
        drawMesh(
            box, vp, -4.16f, 1.21f, 1.15f, 0.06f, 2.38f, 1.16f,
            0.96f * portalGlow, 0.78f * portalGlow, 0.50f * portalGlow, 1f,
            LoftShaders.MAT_EMISSIVE, 1f, 0f
        )

        // Blackened-steel architectural doorframe
        drawMesh(box, vp, -3.96f, 2.44f, 1.15f, 0.20f, 0.09f, 1.32f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.78f)
        drawMesh(box, vp, -3.96f, 1.21f, 0.52f, 0.20f, 2.42f, 0.08f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.78f)
        drawMesh(box, vp, -3.96f, 1.21f, 1.78f, 0.20f, 2.42f, 0.08f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.78f)

        // Hinged 3D Door Leaf pivoting into the loft around Z = 0.56f
        val swingDeg = -engine.doorAngle * 74f
        Matrix.setIdentityM(parentMatrix, 0)
        Matrix.translateM(parentMatrix, 0, -3.93f, 0f, 0.56f)
        Matrix.rotateM(parentMatrix, 0, swingDeg, 0f, 1f, 0f)

        // Main smoked-oak door slab
        drawChild(box, vp, parentMatrix, 0f, 1.20f, 0.59f, 0.085f, 2.36f, 1.16f, 0.34f, 0.24f, 0.16f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.04f)
        // Architectural horizontal walnut trim rails
        drawChild(box, vp, parentMatrix, 0.046f, 0.45f, 0.59f, 0.02f, 0.12f, 1.00f, 0.25f, 0.17f, 0.12f, 1f, LoftShaders.MAT_OAK, 0.52f, 0.02f)

        // Recessed 3D Brushed-Brass Ship's Porthole ("port hole" mnemonic!)
        Matrix.setIdentityM(childMatrix, 0)
        Matrix.translateM(childMatrix, 0, 0.048f, 1.48f, 0.59f)
        Matrix.rotateM(childMatrix, 0, 90f, 0f, 1f, 0f)
        Matrix.scaleM(childMatrix, 0, 0.44f, 0.44f, 0.44f)
        drawTransformed(torus, vp, parentMatrix, childMatrix, 0.84f, 0.65f, 0.30f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.92f)

        // Inner dark bezel ring & 8 brass porthole rivets
        for (rIdx in 0 until 8) {
            val a = (rIdx * 45.0 * Math.PI / 180.0).toFloat()
            val rz = 0.59f + cos(a) * 0.22f
            val ry = 1.48f + sin(a) * 0.22f
            drawChild(sphere, vp, parentMatrix, 0.072f, ry, rz, 0.032f, 0.032f, 0.032f, 0.92f, 0.74f, 0.38f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.20f, 0.95f)
        }

        // Brushed-brass architectural lever handle
        drawChild(cylinder, vp, parentMatrix, 0.07f, 1.06f, 1.03f, 0.06f, 0.04f, 0.06f, 0.85f, 0.66f, 0.32f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        drawChild(box, vp, parentMatrix, 0.105f, 1.06f, 0.96f, 0.024f, 0.028f, 0.16f, 0.88f, 0.70f, 0.36f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
    }

    private fun drawFrontDoorPortholeGlass(vp: FloatArray, engine: KitchenGameEngine) {
        val swingDeg = -engine.doorAngle * 74f
        Matrix.setIdentityM(parentMatrix, 0)
        Matrix.translateM(parentMatrix, 0, -3.93f, 0f, 0.56f)
        Matrix.rotateM(parentMatrix, 0, swingDeg, 0f, 1f, 0f)

        Matrix.setIdentityM(childMatrix, 0)
        Matrix.translateM(childMatrix, 0, 0.048f, 1.48f, 0.59f)
        Matrix.rotateM(childMatrix, 0, 90f, 0f, 0f, 1f)
        Matrix.scaleM(childMatrix, 0, 0.38f, 0.03f, 0.38f)
        drawTransformed(cylinder, vp, parentMatrix, childMatrix, 0.68f, 0.82f, 0.88f, 0.52f, LoftShaders.MAT_GLASS, 0.10f, 0.20f)
    }

    // #2 Tall Steel-Mullioned Loft Window (la ventana)
    private fun drawLoftWindowFrame(vp: FloatArray, engine: KitchenGameEngine) {
        // Outer blackened-steel surround + honed slate window sill
        drawMesh(box, vp, -1.25f, 0.76f, -3.14f, 2.20f, 0.07f, 0.26f, 0.15f, 0.17f, 0.20f, 1f, LoftShaders.MAT_SLATE, 0.32f, 0.15f)
        drawMesh(box, vp, -1.25f, 3.16f, -3.18f, 2.14f, 0.07f, 0.18f, 0.09f, 0.10f, 0.12f, 1f, LoftShaders.MAT_STEEL, 0.40f, 0.80f)
        drawMesh(box, vp, -2.28f, 1.96f, -3.18f, 0.08f, 2.40f, 0.18f, 0.09f, 0.10f, 0.12f, 1f, LoftShaders.MAT_STEEL, 0.40f, 0.80f)
        drawMesh(box, vp, -0.22f, 1.96f, -3.18f, 0.08f, 2.40f, 0.18f, 0.09f, 0.10f, 0.12f, 1f, LoftShaders.MAT_STEEL, 0.40f, 0.80f)

        // Left & Right 3D Hinged Casement Sashes (swing open cleanly into the loft!)
        val openDeg = engine.windowAngle * 56f
        for (side in intArrayOf(-1, 1)) {
            val hingeX = if (side < 0) -2.23f else -0.27f
            val dir = if (side < 0) 1f else -1f
            Matrix.setIdentityM(parentMatrix, 0)
            Matrix.translateM(parentMatrix, 0, hingeX, 1.96f, -3.14f)
            Matrix.rotateM(parentMatrix, 0, openDeg * side, 0f, 1f, 0f)

            // Vertical & horizontal blackened-steel mullions
            drawChild(box, vp, parentMatrix, dir * 0.49f, 1.15f, 0f, 0.98f, 0.055f, 0.055f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
            drawChild(box, vp, parentMatrix, dir * 0.49f, -1.15f, 0f, 0.98f, 0.055f, 0.055f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
            drawChild(box, vp, parentMatrix, dir * 0.49f, 0.38f, 0f, 0.96f, 0.036f, 0.045f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
            drawChild(box, vp, parentMatrix, dir * 0.49f, -0.38f, 0f, 0.96f, 0.036f, 0.045f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
            drawChild(box, vp, parentMatrix, dir * 0.96f, 0f, 0f, 0.05f, 2.30f, 0.055f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
            drawChild(box, vp, parentMatrix, dir * 0.02f, 0f, 0f, 0.04f, 2.30f, 0.055f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
        }
    }

    private fun drawLoftWindowGlassAndShafts(vp: FloatArray, engine: KitchenGameEngine) {
        val openDeg = engine.windowAngle * 56f
        for (side in intArrayOf(-1, 1)) {
            val hingeX = if (side < 0) -2.23f else -0.27f
            val dir = if (side < 0) 1f else -1f
            Matrix.setIdentityM(parentMatrix, 0)
            Matrix.translateM(parentMatrix, 0, hingeX, 1.96f, -3.14f)
            Matrix.rotateM(parentMatrix, 0, openDeg * side, 0f, 1f, 0f)
            drawChild(box, vp, parentMatrix, dir * 0.49f, 0f, 0f, 0.92f, 2.24f, 0.014f, 0.72f, 0.83f, 0.90f, 0.24f, LoftShaders.MAT_GLASS, 0.08f, 0.25f)
        }

        // Translucent volumetric sunlit loft window shaft (fades smoothly at Evening Glow)
        val sunAlpha = (1f - engine.duskBlend * 0.88f) * (0.09f + engine.windowAngle * 0.06f)
        if (sunAlpha > 0.01f) {
            val g = engine.goldenBlend
            val sr = lerp(1.0f, 1.0f, g)
            val sg = lerp(0.95f, 0.74f, g)
            val sb = lerp(0.84f, 0.44f, g)
            Matrix.setIdentityM(parentMatrix, 0)
            Matrix.translateM(parentMatrix, 0, -0.85f, 1.25f, -1.65f)
            Matrix.rotateM(parentMatrix, 0, -24f, 1f, 0f, 0f)
            Matrix.rotateM(parentMatrix, 0, 14f, 0f, 0f, 1f)
            drawChild(box, vp, parentMatrix, 0f, 0f, 0f, 1.85f, 0.04f, 3.10f, sr, sg, sb, sunAlpha, LoftShaders.MAT_EMISSIVE, 1f, 0f)
        }
    }

    // #3 Architectural Brushed-Steel Refrigerator (el refrigerador)
    private fun drawRefrigerator(vp: FloatArray, engine: KitchenGameEngine) {
        val shiver = sin(engine.elapsedSeconds * 42f) * engine.fridgeShakeTimer * 0.012f
        val fx = -3.10f + shiver
        val fz = -2.56f

        // Matte charcoal-steel body housing
        drawMesh(box, vp, fx, 1.18f, fz, 1.06f, 2.36f, 0.92f, 0.20f, 0.22f, 0.25f, 1f, LoftShaders.MAT_STEEL, 0.34f, 0.84f)

        // Glowing icy-blue interior cavity revealed when door cracks open
        if (engine.fridgeCrack > 0.02f) {
            drawMesh(box, vp, fx, 1.48f, fz + 0.45f, 0.90f, 1.38f, 0.04f, 0.72f, 0.90f, 1.0f, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
            // Interior glass shelf & milk carafe silhouette
            drawMesh(box, vp, fx, 1.32f, fz + 0.46f, 0.84f, 0.025f, 0.08f, 0.92f, 0.97f, 1.0f, 1f, LoftShaders.MAT_CERAMIC, 0.15f, 0.1f)
            drawMesh(cylinder, vp, fx - 0.16f, 1.50f, fz + 0.46f, 0.11f, 0.30f, 0.11f, 0.96f, 0.96f, 0.94f, 1f, LoftShaders.MAT_CERAMIC, 0.20f, 0.05f)
        }

        // Bottom freezer drawer
        drawMesh(box, vp, fx, 0.38f, fz + 0.49f, 1.04f, 0.72f, 0.07f, 0.28f, 0.31f, 0.35f, 1f, LoftShaders.MAT_STEEL, 0.26f, 0.88f)
        drawMesh(box, vp, fx, 0.64f, fz + 0.56f, 0.62f, 0.028f, 0.032f, 0.80f, 0.66f, 0.40f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)

        // Upper hinged fridge door swinging open around its left vertical edge
        val openDeg = -engine.fridgeCrack * 52f
        Matrix.setIdentityM(parentMatrix, 0)
        Matrix.translateM(parentMatrix, 0, fx - 0.52f, 1.56f, fz + 0.46f)
        Matrix.rotateM(parentMatrix, 0, openDeg, 0f, 1f, 0f)

        drawChild(box, vp, parentMatrix, 0.52f, 0f, 0.035f, 1.04f, 1.56f, 0.07f, 0.30f, 0.33f, 0.37f, 1f, LoftShaders.MAT_STEEL, 0.26f, 0.88f)
        // Tall vertical brushed-brass architectural handle
        drawChild(cylinder, vp, parentMatrix, 0.93f, -0.08f, 0.10f, 0.030f, 0.78f, 0.030f, 0.82f, 0.66f, 0.36f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
    }

    // #4 Gas Stove & Chimney Hood (la estufa)
    private fun drawCounterAndStove(vp: FloatArray, engine: KitchenGameEngine) {
        val sx = 0.65f
        val sz = -2.56f

        // Honed black-slate range cabinet
        drawMesh(box, vp, sx, 0.44f, sz, 1.24f, 0.88f, 0.96f, 0.14f, 0.15f, 0.18f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.72f)
        // Stainless range control bezel + 4 rotary brass knobs
        drawMesh(box, vp, sx, 0.82f, sz + 0.50f, 1.20f, 0.12f, 0.05f, 0.24f, 0.26f, 0.29f, 1f, LoftShaders.MAT_STEEL, 0.28f, 0.88f)
        for (k in -1..2) {
            drawMesh(cylinder, vp, sx - 0.18f + k * 0.22f, 0.82f, sz + 0.54f, 0.055f, 0.045f, 0.055f, 0.82f, 0.64f, 0.32f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        }
        // Oven door handle
        drawMesh(box, vp, sx, 0.67f, sz + 0.55f, 0.88f, 0.03f, 0.035f, 0.74f, 0.76f, 0.79f, 1f, LoftShaders.MAT_STEEL, 0.22f, 0.92f)

        // Cast-iron grates on honed stovetop
        drawMesh(box, vp, sx, 0.90f, sz, 1.18f, 0.04f, 0.92f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_SLATE, 0.36f, 0.20f)
        drawMesh(cylinder, vp, sx, 0.93f, sz + 0.04f, 0.38f, 0.03f, 0.38f, 0.09f, 0.10f, 0.11f, 1f, LoftShaders.MAT_STEEL, 0.65f, 0.70f)

        // Hammered-Copper Stockpot ("stuff a giant pot onto the blazing burner!")
        val simmerY = if (engine.stoveLit) sin(engine.elapsedSeconds * 22f) * 0.008f else 0f
        val potY = 1.09f - engine.potBounceY * 0.55f + simmerY
        drawMesh(cylinder, vp, sx, potY, sz + 0.04f, 0.44f, 0.30f, 0.44f, 0.84f, 0.44f, 0.25f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.26f, 0.92f)
        // Hammered copper lid + brass finial knob
        drawMesh(cylinder, vp, sx, potY + 0.165f + simmerY * 1.4f, sz + 0.04f, 0.46f, 0.035f, 0.46f, 0.88f, 0.48f, 0.28f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        drawMesh(sphere, vp, sx, potY + 0.21f + simmerY * 1.4f, sz + 0.04f, 0.07f, 0.055f, 0.07f, 0.90f, 0.72f, 0.36f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.20f, 0.95f)
        // Side brass loop handles
        drawMesh(box, vp, sx - 0.25f, potY + 0.05f, sz + 0.04f, 0.08f, 0.028f, 0.10f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.92f)
        drawMesh(box, vp, sx + 0.25f, potY + 0.05f, sz + 0.04f, 0.08f, 0.028f, 0.10f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.92f)

        // Architectural blackened-steel range chimney hood above stove
        drawMesh(box, vp, sx, 2.20f, sz - 0.06f, 1.26f, 0.14f, 0.82f, 0.13f, 0.14f, 0.17f, 1f, LoftShaders.MAT_STEEL, 0.36f, 0.82f)
        drawMesh(box, vp, sx, 2.86f, sz - 0.22f, 0.48f, 1.24f, 0.48f, 0.15f, 0.16f, 0.19f, 1f, LoftShaders.MAT_STEEL, 0.36f, 0.82f)
        // Subtle warm under-hood architectural LED light strip
        val led = 0.65f + 0.35f * engine.duskBlend
        drawMesh(box, vp, sx, 2.12f, sz - 0.04f, 0.92f, 0.02f, 0.10f, 1.0f * led, 0.84f * led, 0.58f * led, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
    }

    // #5 Undermount Stone Sink (el fregadero)
    private fun drawStoneSinkOpaque(vp: FloatArray, engine: KitchenGameEngine) {
        val kx = 2.42f
        val kz = -2.56f

        // Warm white-oak architectural base cabinetry run
        drawMesh(box, vp, kx, 0.43f, kz, 2.28f, 0.86f, 0.94f, 0.64f, 0.48f, 0.32f, 1f, LoftShaders.MAT_OAK, 0.48f, 0.02f)
        // Dark horizontal finger-pull drawer reveals
        drawMesh(box, vp, kx, 0.66f, kz + 0.475f, 2.22f, 0.025f, 0.02f, 0.12f, 0.10f, 0.09f, 1f, LoftShaders.MAT_STEEL, 0.60f, 0.5f)
        drawMesh(box, vp, kx, 0.36f, kz + 0.475f, 2.22f, 0.025f, 0.02f, 0.12f, 0.10f, 0.09f, 1f, LoftShaders.MAT_STEEL, 0.60f, 0.5f)

        // Honed dark-slate countertop surrounding recessed stone sink basin
        drawMesh(box, vp, 1.62f, 0.89f, kz, 0.72f, 0.07f, 1.00f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_SLATE, 0.32f, 0.12f)
        drawMesh(box, vp, 3.22f, 0.89f, kz, 0.72f, 0.07f, 1.00f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_SLATE, 0.32f, 0.12f)
        drawMesh(box, vp, kx, 0.89f, kz - 0.36f, 0.92f, 0.07f, 0.28f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_SLATE, 0.32f, 0.12f)
        drawMesh(box, vp, kx, 0.89f, kz + 0.38f, 0.92f, 0.07f, 0.24f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_SLATE, 0.32f, 0.12f)
        // Deep stone basin interior floor
        drawMesh(box, vp, kx, 0.78f, kz, 0.88f, 0.04f, 0.58f, 0.11f, 0.13f, 0.15f, 1f, LoftShaders.MAT_SLATE, 0.45f, 0.10f)

        // Matte-black architectural gooseneck faucet
        drawMesh(cylinder, vp, kx, 1.14f, kz - 0.34f, 0.045f, 0.46f, 0.045f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.32f, 0.85f)
        drawMesh(box, vp, kx, 1.36f, kz - 0.20f, 0.042f, 0.042f, 0.30f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.32f, 0.85f)
        drawMesh(cylinder, vp, kx, 1.29f, kz - 0.06f, 0.040f, 0.15f, 0.040f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.32f, 0.85f)

        // Stacked ceramic plates beside sink (with gentle scrub lift when water runs)
        val scrubOffset = if (engine.sinkFlow > 0.05f) sin(engine.sinkScrubPhase) * 0.025f else 0f
        for (p in 0 until 3) {
            drawMesh(cylinder, vp, kx - 0.26f + scrubOffset, 0.84f + p * 0.032f, kz + 0.04f, 0.28f, 0.022f, 0.28f, 0.90f, 0.89f, 0.86f, 1f, LoftShaders.MAT_CERAMIC, 0.18f, 0.05f)
        }
    }

    // #6 Espresso Peninsula & Stoneware Mug (la taza)
    private fun drawCoffeeCounter(vp: FloatArray, engine: KitchenGameEngine) {
        val cx = 3.10f
        val cz = -0.35f

        // Right-side L-peninsula white-oak base + honed slate countertop
        drawMesh(box, vp, cx, 0.43f, -0.75f, 0.92f, 0.86f, 2.70f, 0.60f, 0.45f, 0.30f, 1f, LoftShaders.MAT_OAK, 0.48f, 0.02f)
        drawMesh(box, vp, cx, 0.89f, -0.75f, 0.98f, 0.07f, 2.76f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_SLATE, 0.32f, 0.12f)

        // Matte-black & brushed-brass architectural espresso machine
        drawMesh(box, vp, cx + 0.14f, 1.15f, cz - 0.38f, 0.40f, 0.46f, 0.44f, 0.14f, 0.15f, 0.18f, 1f, LoftShaders.MAT_STEEL, 0.30f, 0.86f)
        drawMesh(box, vp, cx - 0.06f, 1.24f, cz - 0.38f, 0.08f, 0.08f, 0.28f, 0.82f, 0.64f, 0.32f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        drawMesh(cylinder, vp, cx - 0.08f, 1.12f, cz - 0.38f, 0.10f, 0.06f, 0.10f, 0.85f, 0.68f, 0.36f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)

        // Ceramic stoneware espresso mug + saucer (la taza!)
        drawMesh(cylinder, vp, cx - 0.06f, 0.94f, cz + 0.08f, 0.26f, 0.022f, 0.26f, 0.86f, 0.84f, 0.80f, 1f, LoftShaders.MAT_CERAMIC, 0.22f, 0.05f)
        drawMesh(cylinder, vp, cx - 0.06f, 1.03f, cz + 0.08f, 0.17f, 0.16f, 0.17f, 0.88f, 0.48f, 0.34f, 1f, LoftShaders.MAT_CERAMIC, 0.20f, 0.06f)
        // Mug handle
        Matrix.setIdentityM(parentMatrix, 0)
        Matrix.translateM(parentMatrix, 0, cx - 0.06f, 1.03f, cz + 0.17f)
        Matrix.rotateM(parentMatrix, 0, 90f, 0f, 1f, 0f)
        Matrix.scaleM(parentMatrix, 0, 0.08f, 0.08f, 0.08f)
        drawTransformed(torus, vp, parentMatrix, identityMatrix(), 0.88f, 0.48f, 0.34f, 1f, LoftShaders.MAT_CERAMIC, 0.20f, 0.06f)

        // Rich dark espresso liquid top (warms & glows slightly when coffee is freshly poured)
        val glow = engine.coffeeGlow
        drawMesh(
            cylinder, vp, cx - 0.06f, 1.105f, cz + 0.08f, 0.145f, 0.014f, 0.145f,
            lerp(0.24f, 0.72f, glow), lerp(0.14f, 0.42f, glow), lerp(0.08f, 0.18f, glow), 1f,
            if (glow > 0.3f) LoftShaders.MAT_EMISSIVE else LoftShaders.MAT_CERAMIC, 0.16f, 0.05f
        )
    }

    // #10 Floating White-Oak Wall Shelf & Artisanal Platters (el plato)
    private fun drawWallShelfAndPlatters(vp: FloatArray, engine: KitchenGameEngine) {
        val sx = 2.35f
        val sy = 2.12f
        val sz = -2.92f

        // Thick floating quarter-sawn white-oak shelf
        drawMesh(box, vp, sx, sy, sz, 1.72f, 0.08f, 0.36f, 0.68f, 0.52f, 0.34f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)

        // Warm 2700K architectural under-shelf LED light bar
        val led = 0.62f + 0.38f * engine.duskBlend
        drawMesh(box, vp, sx, sy - 0.048f, sz - 0.06f, 1.54f, 0.018f, 0.05f, 1.0f * led, 0.82f * led, 0.52f * led, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)

        // Left stack of 3 matte-stoneware plates
        for (i in 0 until 3) {
            drawMesh(cylinder, vp, sx - 0.50f, sy + 0.06f + i * 0.032f, sz + 0.02f, 0.34f, 0.022f, 0.34f, 0.90f, 0.89f, 0.86f, 1f, LoftShaders.MAT_CERAMIC, 0.18f, 0.05f)
        }

        // Hero Leaning Artisanal Platter (el plato!) — tilts & catches light on tap
        val liftY = kotlin.math.abs(engine.platterAngle) * 0.045f
        Matrix.setIdentityM(parentMatrix, 0)
        Matrix.translateM(parentMatrix, 0, sx + 0.05f, sy + 0.30f + liftY, sz - 0.02f)
        Matrix.rotateM(parentMatrix, 0, -14f, 1f, 0f, 0f)
        Matrix.rotateM(parentMatrix, 0, engine.platterAngle * 22f, 0f, 1f, 0f)
        // Main glazed porcelain platter disc
        Matrix.setIdentityM(childMatrix, 0)
        Matrix.rotateM(childMatrix, 0, 90f, 1f, 0f, 0f)
        Matrix.scaleM(childMatrix, 0, 0.52f, 0.036f, 0.52f)
        drawTransformed(cylinder, vp, parentMatrix, childMatrix, 0.93f, 0.92f, 0.89f, 1f, LoftShaders.MAT_CERAMIC, 0.14f, 0.10f)
        // Cobalt-blue & brushed-brass artisanal rim torus
        Matrix.setIdentityM(childMatrix, 0)
        Matrix.translateM(childMatrix, 0, 0f, 0f, 0.015f)
        Matrix.scaleM(childMatrix, 0, 0.44f, 0.44f, 0.25f)
        drawTransformed(torus, vp, parentMatrix, childMatrix, 0.18f, 0.38f, 0.66f, 1f, LoftShaders.MAT_CERAMIC, 0.14f, 0.12f)

        // Small minimalist dark-slate vase on right end of shelf
        drawMesh(cylinder, vp, sx + 0.58f, sy + 0.18f, sz + 0.02f, 0.16f, 0.28f, 0.16f, 0.18f, 0.20f, 0.23f, 1f, LoftShaders.MAT_SLATE, 0.38f, 0.10f)
    }

    // #7 Architectural White-Oak Dining Table (la mesa)
    private fun drawDiningTableAndBread(vp: FloatArray, engine: KitchenGameEngine) {
        val tx = -0.15f
        val tz = 0.68f

        // Thick quarter-sawn white-oak slab tabletop
        drawMesh(box, vp, tx, 0.78f, tz, 2.18f, 0.075f, 1.16f, 0.72f, 0.55f, 0.36f, 1f, LoftShaders.MAT_OAK, 0.42f, 0.02f)

        // Architectural blackened-steel trestle legs
        for (lx in floatArrayOf(tx - 0.82f, tx + 0.82f)) {
            drawMesh(box, vp, lx, 0.38f, tz - 0.38f, 0.07f, 0.76f, 0.07f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
            drawMesh(box, vp, lx, 0.38f, tz + 0.38f, 0.07f, 0.76f, 0.07f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
            drawMesh(box, vp, lx, 0.16f, tz, 0.055f, 0.055f, 0.80f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
        }
        // Central steel stretcher bar
        drawMesh(box, vp, tx, 0.16f, tz, 1.66f, 0.05f, 0.05f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)

        // Artisan walnut breadboard & crusty sourdough loaf ("mess of crumbs" on la mesa!)
        drawMesh(box, vp, tx - 0.25f, 0.835f, tz + 0.04f, 0.54f, 0.032f, 0.36f, 0.38f, 0.26f, 0.17f, 1f, LoftShaders.MAT_OAK, 0.50f, 0.0f)
        val hop = -engine.toastHopY * 0.65f
        drawMesh(sphere, vp, tx - 0.32f, 0.90f + hop * 0.5f, tz + 0.04f, 0.30f, 0.14f, 0.22f, 0.72f, 0.50f, 0.26f, 1f, LoftShaders.MAT_PLASTER, 0.86f, 0.0f)
        drawMesh(box, vp, tx - 0.12f, 0.89f + hop, tz + 0.06f, 0.045f, 0.10f, 0.18f, 0.84f, 0.68f, 0.42f, 1f, LoftShaders.MAT_PLASTER, 0.85f, 0.0f)
    }

    // #8 Mid-Century Oak & Charcoal-Leather Chair (la silla)
    private fun drawWoodenChair(vp: FloatArray, engine: KitchenGameEngine) {
        val slideOffset = kotlin.math.abs(engine.chairRockAngle) * 0.14f
        Matrix.setIdentityM(parentMatrix, 0)
        Matrix.translateM(parentMatrix, 0, -1.58f - slideOffset, 0f, 1.08f)
        Matrix.rotateM(parentMatrix, 0, 22f, 0f, 1f, 0f)
        Matrix.rotateM(parentMatrix, 0, engine.chairRockAngle * 14f, 0f, 0f, 1f)

        // 4 tapered white-oak legs
        val legOffsets = arrayOf(
            -0.21f to -0.21f, 0.21f to -0.21f,
            -0.21f to 0.21f, 0.21f to 0.21f
        )
        for ((lx, lz) in legOffsets) {
            drawChild(cylinder, vp, parentMatrix, lx, 0.23f, lz, 0.045f, 0.46f, 0.045f, 0.70f, 0.53f, 0.35f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
        }
        // Oak seat frame + charcoal-leather upholstered seat cushion
        drawChild(box, vp, parentMatrix, 0f, 0.47f, 0f, 0.52f, 0.045f, 0.50f, 0.68f, 0.51f, 0.33f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
        drawChild(box, vp, parentMatrix, 0f, 0.51f, 0.01f, 0.46f, 0.052f, 0.44f, 0.18f, 0.20f, 0.23f, 1f, LoftShaders.MAT_PLASTER, 0.58f, 0.05f)

        // Backrest stiles + sculptural curved oak backrest rail
        drawChild(cylinder, vp, parentMatrix, -0.21f, 0.72f, -0.21f, 0.042f, 0.50f, 0.042f, 0.70f, 0.53f, 0.35f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
        drawChild(cylinder, vp, parentMatrix, 0.21f, 0.72f, -0.21f, 0.042f, 0.50f, 0.042f, 0.70f, 0.53f, 0.35f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
        drawChild(box, vp, parentMatrix, 0f, 0.90f, -0.21f, 0.52f, 0.16f, 0.045f, 0.72f, 0.55f, 0.36f, 1f, LoftShaders.MAT_OAK, 0.42f, 0.02f)
    }

    // #9 Matte Ceramic Fruit Bowl & Forged-Steel Chef's Knife (el cuchillo)
    private fun drawFruitBowlAndKnife(vp: FloatArray, engine: KitchenGameEngine) {
        val bx = 0.62f
        val by = 0.82f
        val bz = 0.48f

        // Matte stoneware fruit bowl (inverted hemisphere)
        Matrix.setIdentityM(parentMatrix, 0)
        Matrix.translateM(parentMatrix, 0, bx - 0.14f, by + 0.13f, bz - 0.08f)
        Matrix.rotateM(parentMatrix, 0, 180f, 1f, 0f, 0f)
        Matrix.scaleM(parentMatrix, 0, 0.34f, 0.24f, 0.34f)
        drawTransformed(hemisphere, vp, parentMatrix, identityMatrix(), 0.22f, 0.24f, 0.27f, 1f, LoftShaders.MAT_SLATE, 0.36f, 0.10f)

        // Fresh 3D oranges inside the bowl
        drawMesh(sphere, vp, bx - 0.19f, by + 0.13f, bz - 0.10f, 0.11f, 0.11f, 0.11f, 0.92f, 0.48f, 0.14f, 1f, LoftShaders.MAT_CERAMIC, 0.45f, 0.0f)
        drawMesh(sphere, vp, bx - 0.09f, by + 0.12f, bz - 0.04f, 0.105f, 0.105f, 0.105f, 0.88f, 0.44f, 0.12f, 1f, LoftShaders.MAT_CERAMIC, 0.45f, 0.0f)
        drawMesh(sphere, vp, bx - 0.14f, by + 0.18f, bz - 0.11f, 0.10f, 0.10f, 0.10f, 0.86f, 0.66f, 0.16f, 1f, LoftShaders.MAT_CERAMIC, 0.42f, 0.0f)

        // End-grain walnut cutting block
        drawMesh(box, vp, bx + 0.14f, by + 0.02f, bz + 0.10f, 0.34f, 0.036f, 0.28f, 0.36f, 0.24f, 0.16f, 1f, LoftShaders.MAT_OAK, 0.48f, 0.0f)

        // Splitting 3D Orange Halves (separate smoothly when knife slashes!)
        val splitGap = engine.orangeSplit * 0.075f
        Matrix.setIdentityM(parentMatrix, 0)
        Matrix.translateM(parentMatrix, 0, bx + 0.12f - splitGap, by + 0.085f, bz + 0.10f)
        Matrix.rotateM(parentMatrix, 0, 90f, 0f, 0f, 1f)
        Matrix.rotateM(parentMatrix, 0, engine.orangeSplit * 18f, 0f, 0f, 1f)
        Matrix.scaleM(parentMatrix, 0, 0.105f, 0.105f, 0.105f)
        drawTransformed(hemisphere, vp, parentMatrix, identityMatrix(), 0.95f, 0.50f, 0.12f, 1f, LoftShaders.MAT_CERAMIC, 0.42f, 0.0f)

        Matrix.setIdentityM(parentMatrix, 0)
        Matrix.translateM(parentMatrix, 0, bx + 0.12f + splitGap, by + 0.085f, bz + 0.10f)
        Matrix.rotateM(parentMatrix, 0, -90f, 0f, 0f, 1f)
        Matrix.rotateM(parentMatrix, 0, -engine.orangeSplit * 18f, 0f, 0f, 1f)
        Matrix.scaleM(parentMatrix, 0, 0.105f, 0.105f, 0.105f)
        drawTransformed(hemisphere, vp, parentMatrix, identityMatrix(), 0.95f, 0.50f, 0.12f, 1f, LoftShaders.MAT_CERAMIC, 0.42f, 0.0f)

        // Articulated Forged-Steel Chef's Knife (arcs cleanly downward on slash!)
        val slashArc = sin(engine.knifeSlashTimer * Math.PI.toFloat())
        Matrix.setIdentityM(parentMatrix, 0)
        Matrix.translateM(parentMatrix, 0, bx + 0.14f, by + 0.075f + slashArc * 0.12f, bz + 0.17f)
        Matrix.rotateM(parentMatrix, 0, -18f + slashArc * 34f, 0f, 1f, 0f)
        Matrix.rotateM(parentMatrix, 0, -slashArc * 38f, 1f, 0f, 0f)
        // Forged steel blade
        drawChild(box, vp, parentMatrix, 0f, 0.02f, -0.09f, 0.010f, 0.055f, 0.24f, 0.84f, 0.87f, 0.91f, 1f, LoftShaders.MAT_STEEL, 0.14f, 0.96f)
        // Brass bolster + smoked-oak handle
        drawChild(box, vp, parentMatrix, 0f, 0.02f, 0.035f, 0.022f, 0.034f, 0.024f, 0.84f, 0.66f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        drawChild(box, vp, parentMatrix, 0f, 0.02f, 0.115f, 0.026f, 0.034f, 0.14f, 0.24f, 0.16f, 0.11f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.04f)
    }

    private fun drawOvenAndPendantGlass(vp: FloatArray, engine: KitchenGameEngine) {
        // Warm frosted-glass oven door on range
        drawMesh(box, vp, 0.65f, 0.43f, -2.07f, 0.88f, 0.42f, 0.02f, 0.14f, 0.16f, 0.20f, 0.72f, LoftShaders.MAT_GLASS, 0.10f, 0.28f)

        // Twin warm glass architectural globe pendants hanging above the white-oak dining table
        val glow = 0.65f + 0.35f * engine.duskBlend
        for (px in floatArrayOf(-0.55f, 0.25f)) {
            // Glowing filament core
            drawMesh(sphere, vp, px, 2.09f, 0.66f, 0.09f, 0.09f, 0.09f, 1.0f * glow, 0.86f * glow, 0.56f * glow, 0.95f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
            // Warm smoked-glass outer orb
            drawMesh(sphere, vp, px, 2.08f, 0.66f, 0.24f, 0.24f, 0.24f, 0.94f, 0.82f, 0.64f, 0.34f, LoftShaders.MAT_GLASS, 0.08f, 0.20f)
        }
    }

    private fun drawSinkWaterAndStoveFlames(vp: FloatArray, engine: KitchenGameEngine) {
        // Animated 3D Gas Burner Flame Ring under the copper stockpot
        if (engine.stoveFlame > 0.03f) {
            val f = engine.stoveFlame
            for (i in 0 until 8) {
                val a = (i * 45.0 * Math.PI / 180.0).toFloat()
                val flick = 0.86f + 0.18f * sin(engine.elapsedSeconds * 28f + i * 1.4f)
                val fx = 0.65f + cos(a) * 0.17f
                val fz = -2.52f + sin(a) * 0.17f
                // Blue gas flame core
                drawMesh(cone, vp, fx, 0.945f + f * 0.025f, fz, 0.055f * f, 0.09f * f * flick, 0.055f * f, 0.28f, 0.66f, 1.0f, 0.88f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
                // Warm amber tip
                drawMesh(cone, vp, fx, 0.965f + f * 0.03f, fz, 0.032f * f, 0.055f * f * flick, 0.032f * f, 1.0f, 0.72f, 0.28f, 0.78f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
            }
        }

        // Animated Translucent 3D Running Water Stream & Basin Surface in Stone Sink
        if (engine.sinkFlow > 0.03f) {
            val fl = engine.sinkFlow
            val pulse = 1f + 0.08f * sin(engine.elapsedSeconds * 20f)
            drawMesh(
                cylinder, vp, 2.42f, 1.04f, -2.62f,
                0.036f * fl * pulse, 0.44f * fl, 0.036f * fl * pulse,
                0.56f, 0.86f, 1.0f, 0.74f,
                LoftShaders.MAT_EMISSIVE, 1f, 0f
            )
            // Rippling translucent water pool filling stone basin
            drawMesh(
                box, vp, 2.42f, 0.81f + fl * 0.03f, -2.56f,
                0.84f, 0.02f, 0.54f,
                0.42f, 0.76f, 0.92f, 0.56f * fl,
                LoftShaders.MAT_GLASS, 0.06f, 0.30f
            )
        }
    }

    private fun drawMesh(
        mesh: GpuMesh,
        vp: FloatArray,
        tx: Float, ty: Float, tz: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float, a: Float,
        material: Int, roughness: Float, metallic: Float
    ) {
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, tx, ty, tz)
        Matrix.scaleM(model, 0, sx, sy, sz)
        submitDraw(mesh, vp, model, r, g, b, a, material, roughness, metallic)
    }

    private fun drawChild(
        mesh: GpuMesh,
        vp: FloatArray,
        parent: FloatArray,
        tx: Float, ty: Float, tz: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float, a: Float,
        material: Int, roughness: Float, metallic: Float
    ) {
        Matrix.setIdentityM(childMatrix, 0)
        Matrix.translateM(childMatrix, 0, tx, ty, tz)
        Matrix.scaleM(childMatrix, 0, sx, sy, sz)
        drawTransformed(mesh, vp, parent, childMatrix, r, g, b, a, material, roughness, metallic)
    }

    private fun drawTransformed(
        mesh: GpuMesh,
        vp: FloatArray,
        parent: FloatArray,
        local: FloatArray,
        r: Float, g: Float, b: Float, a: Float,
        material: Int, roughness: Float, metallic: Float
    ) {
        Matrix.multiplyMM(model, 0, parent, 0, local, 0)
        submitDraw(mesh, vp, model, r, g, b, a, material, roughness, metallic)
    }

    private fun submitDraw(
        mesh: GpuMesh,
        vp: FloatArray,
        worldModel: FloatArray,
        r: Float, g: Float, b: Float, a: Float,
        material: Int, roughness: Float, metallic: Float
    ) {
        Matrix.multiplyMM(mvp, 0, vp, 0, worldModel, 0)
        // Extract exact transpose(inverse(mat3(worldModel))) once per mesh draw call
        if (Matrix.invertM(invModel, 0, worldModel, 0)) {
            // invModel is column-major; transpose maps (row, col) -> (col, row)
            normalMat3[0] = invModel[0]; normalMat3[1] = invModel[4]; normalMat3[2] = invModel[8]
            normalMat3[3] = invModel[1]; normalMat3[4] = invModel[5]; normalMat3[5] = invModel[9]
            normalMat3[6] = invModel[2]; normalMat3[7] = invModel[6]; normalMat3[8] = invModel[10]
        } else {
            normalMat3[0] = 1f; normalMat3[1] = 0f; normalMat3[2] = 0f
            normalMat3[3] = 0f; normalMat3[4] = 1f; normalMat3[5] = 0f
            normalMat3[6] = 0f; normalMat3[7] = 0f; normalMat3[8] = 1f
        }
        GLES30.glUniformMatrix4fv(uMvp, 1, false, mvp, 0)
        GLES30.glUniformMatrix4fv(uModel, 1, false, worldModel, 0)
        GLES30.glUniformMatrix3fv(uNormalMatrix, 1, false, normalMat3, 0)
        GLES30.glUniform4f(uColor, r, g, b, a)
        GLES30.glUniform1i(uMat, material)
        GLES30.glUniform1f(uRough, roughness)
        GLES30.glUniform1f(uMetal, metallic)
        mesh.draw()
    }

    private val idMat = FloatArray(16).also { Matrix.setIdentityM(it, 0) }
    private fun identityMatrix(): FloatArray = idMat
    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
}
