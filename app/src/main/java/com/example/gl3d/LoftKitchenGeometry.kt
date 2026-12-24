package com.example.gl3d

import android.opengl.GLES30
import android.opengl.Matrix
import com.example.KitchenGameEngine
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared OpenGL ES 3.0 primitive mesh pool and uniform submission context used by all 10 room
 * architectural builders (`LoftKitchenGeometry`, `LoftRoomBuilders`, `LoftRoomBuildersPart2`).
 */
class LoftDrawContext(
    val box: GpuMesh,
    val cylinder: GpuMesh,
    val cone: GpuMesh,
    val sphere: GpuMesh,
    val hemisphere: GpuMesh,
    val torus: GpuMesh
) {
    val model = FloatArray(16)
    val mvp = FloatArray(16)
    val invModel = FloatArray(16)
    val normalMat3 = FloatArray(9)
    val parentMatrix = FloatArray(16)
    val childMatrix = FloatArray(16)
    private val idMat = FloatArray(16).also { Matrix.setIdentityM(it, 0) }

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

    fun drawMesh(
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

    fun drawChild(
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

    fun drawTransformed(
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

    fun submitDraw(
        mesh: GpuMesh,
        vp: FloatArray,
        worldModel: FloatArray,
        r: Float, g: Float, b: Float, a: Float,
        material: Int, roughness: Float, metallic: Float
    ) {
        Matrix.multiplyMM(mvp, 0, vp, 0, worldModel, 0)
        if (Matrix.invertM(invModel, 0, worldModel, 0)) {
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

    /**
     * Reusable architectural loft room shell (floor slab, plinth, back wall, left wall,
     * baseboard reveal, steel ceiling beams, and optional twin warm pendants).
     */
    fun drawStandardLoftShell(
        vp: FloatArray,
        floorRgb: Triple<Float, Float, Float>,
        floorMat: Int,
        wallRgb: Triple<Float, Float, Float>,
        accentWoodSlatsX: Float? = null,
        includeCeilingBeams: Boolean = true
    ) {
        // Floor slab + dark plinth
        drawMesh(box, vp, 0f, -0.08f, 0f, 8.2f, 0.16f, 6.6f, floorRgb.first, floorRgb.second, floorRgb.third, 1f, floorMat, 0.38f, 0.06f)
        drawMesh(box, vp, 0f, -0.20f, 0f, 8.32f, 0.10f, 6.72f, 0.08f, 0.09f, 0.11f, 1f, LoftShaders.MAT_STEEL, 0.55f, 0.6f)

        // Back wall & left wall
        drawMesh(box, vp, 0f, 1.80f, -3.26f, 8.20f, 3.60f, 0.16f, wallRgb.first, wallRgb.second, wallRgb.third, 1f, LoftShaders.MAT_PLASTER, 0.80f, 0.0f)
        drawMesh(box, vp, -4.06f, 1.80f, 0f, 0.16f, 3.60f, 6.60f, wallRgb.first * 0.94f, wallRgb.second * 0.94f, wallRgb.third * 0.94f, 1f, LoftShaders.MAT_PLASTER, 0.82f, 0.0f)

        // Blackened steel architectural baseboard
        drawMesh(box, vp, 0f, 0.04f, -3.16f, 8.0f, 0.08f, 0.04f, 0.09f, 0.10f, 0.12f, 1f, LoftShaders.MAT_STEEL, 0.48f, 0.7f)
        drawMesh(box, vp, -3.96f, 0.04f, 0f, 0.04f, 0.08f, 6.45f, 0.09f, 0.10f, 0.12f, 1f, LoftShaders.MAT_STEEL, 0.48f, 0.7f)

        // Optional vertical oak architectural accent slats on back wall
        if (accentWoodSlatsX != null) {
            for (i in 0 until 7) {
                drawMesh(box, vp, accentWoodSlatsX + i * 0.095f, 1.82f, -3.15f, 0.048f, 3.20f, 0.045f, 0.56f, 0.41f, 0.27f, 1f, LoftShaders.MAT_OAK, 0.48f, 0.0f)
            }
        }

        // Exposed blackened-steel loft ceiling I-beams
        if (includeCeilingBeams) {
            for (bz in floatArrayOf(-2.65f, -0.45f, 1.75f)) {
                drawMesh(box, vp, 0f, 3.52f, bz, 8.10f, 0.14f, 0.12f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.75f)
            }
            drawMesh(box, vp, -3.92f, 3.52f, 0f, 0.14f, 0.14f, 6.45f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.75f)
        }
    }

    fun identityMatrix(): FloatArray = idMat
    fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
}

/**
 * Draws Room 1: The Modern Architectural Loft Kitchen (La Cocina) in real-time 3D OpenGL ES 3.0.
 */
class LoftKitchenGeometry(
    private val d: LoftDrawContext
) {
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
        drawLoftWindowGlass(vp, engine)
        drawFrontDoorPortholeGlass(vp, engine)
        drawOvenAndPendantGlass(vp, engine)
        drawSinkWaterAndStoveFlames(vp, engine)
        GLES30.glDepthMask(true)
    }

    private fun drawLoftArchitecture(vp: FloatArray, engine: KitchenGameEngine) {
        // Honed dark-slate floor slab
        d.drawMesh(d.box, vp, 0f, -0.08f, 0f, 8.2f, 0.16f, 6.6f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_SLATE, 0.36f, 0.08f)
        d.drawMesh(d.box, vp, 0f, -0.20f, 0f, 8.32f, 0.10f, 6.72f, 0.08f, 0.09f, 0.11f, 1f, LoftShaders.MAT_STEEL, 0.55f, 0.6f)

        // Back wall — Warm charcoal plaster framing the tall loft window opening
        d.drawMesh(d.box, vp, -3.12f, 1.80f, -3.26f, 1.88f, 3.60f, 0.16f, 0.21f, 0.23f, 0.26f, 1f, LoftShaders.MAT_PLASTER, 0.80f, 0.0f)
        d.drawMesh(d.box, vp, 1.92f, 1.80f, -3.26f, 4.30f, 3.60f, 0.16f, 0.22f, 0.24f, 0.27f, 1f, LoftShaders.MAT_PLASTER, 0.80f, 0.0f)
        d.drawMesh(d.box, vp, -1.25f, 0.38f, -3.26f, 2.10f, 0.76f, 0.16f, 0.21f, 0.23f, 0.26f, 1f, LoftShaders.MAT_PLASTER, 0.80f, 0.0f)
        d.drawMesh(d.box, vp, -1.25f, 3.38f, -3.26f, 2.10f, 0.44f, 0.16f, 0.21f, 0.23f, 0.26f, 1f, LoftShaders.MAT_PLASTER, 0.80f, 0.0f)

        // Honed-slate backsplash behind stove & sink
        d.drawMesh(d.box, vp, 1.78f, 1.38f, -3.15f, 3.55f, 0.92f, 0.05f, 0.14f, 0.16f, 0.19f, 1f, LoftShaders.MAT_SLATE, 0.34f, 0.12f)

        // Quarter-sawn oak vertical accent slats
        for (i in 0 until 7) {
            val sx = -0.14f + i * 0.085f
            d.drawMesh(d.box, vp, sx, 2.38f, -3.15f, 0.045f, 2.10f, 0.045f, 0.62f, 0.46f, 0.30f, 1f, LoftShaders.MAT_OAK, 0.50f, 0.0f)
        }

        // Left wall — split around recessed Front Door opening
        d.drawMesh(d.box, vp, -4.06f, 1.80f, -1.35f, 0.16f, 3.60f, 3.82f, 0.20f, 0.22f, 0.25f, 1f, LoftShaders.MAT_PLASTER, 0.82f, 0.0f)
        d.drawMesh(d.box, vp, -4.06f, 1.80f, 2.48f, 0.16f, 3.60f, 1.50f, 0.20f, 0.22f, 0.25f, 1f, LoftShaders.MAT_PLASTER, 0.82f, 0.0f)
        d.drawMesh(d.box, vp, -4.06f, 3.01f, 1.15f, 0.16f, 1.18f, 1.24f, 0.20f, 0.22f, 0.25f, 1f, LoftShaders.MAT_PLASTER, 0.82f, 0.0f)

        // Baseboard & exposed blackened-steel ceiling beams
        d.drawMesh(d.box, vp, 0f, 0.04f, -3.16f, 8.0f, 0.08f, 0.04f, 0.09f, 0.10f, 0.12f, 1f, LoftShaders.MAT_STEEL, 0.48f, 0.7f)
        d.drawMesh(d.box, vp, -3.96f, 0.04f, -1.35f, 0.04f, 0.08f, 3.80f, 0.09f, 0.10f, 0.12f, 1f, LoftShaders.MAT_STEEL, 0.48f, 0.7f)
        for (bz in floatArrayOf(-2.65f, -0.45f, 1.75f)) {
            d.drawMesh(d.box, vp, 0f, 3.52f, bz, 8.10f, 0.14f, 0.12f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.75f)
        }
        d.drawMesh(d.box, vp, -3.92f, 3.52f, 0f, 0.14f, 0.14f, 6.45f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.75f)

        // Twin architectural pendant down-rods over the white-oak dining table
        for (px in floatArrayOf(-0.55f, 0.25f)) {
            d.drawMesh(d.cylinder, vp, px, 2.86f, 0.66f, 0.022f, 1.28f, 0.022f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.35f, 0.85f)
            d.drawMesh(d.cylinder, vp, px, 2.22f, 0.66f, 0.085f, 0.08f, 0.085f, 0.78f, 0.60f, 0.32f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.25f, 0.90f)
        }

        // Exterior sky backdrop behind the tall loft window
        val g = engine.goldenBlend
        val dusk = engine.duskBlend
        val skyR = d.lerp(d.lerp(0.68f, 0.95f, g), 0.10f, dusk)
        val skyG = d.lerp(d.lerp(0.80f, 0.56f, g), 0.15f, dusk)
        val skyB = d.lerp(d.lerp(0.92f, 0.34f, g), 0.29f, dusk)
        d.drawMesh(d.box, vp, -1.25f, 1.98f, -3.55f, 2.45f, 2.60f, 0.06f, skyR, skyG, skyB, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
    }

    // #1 Front Door (la puerta)
    private fun drawFrontDoorOpaque(vp: FloatArray, engine: KitchenGameEngine) {
        val portalGlow = 0.35f + 0.65f * engine.doorAngle.coerceIn(0f, 1f)
        d.drawMesh(
            d.box, vp, -4.16f, 1.21f, 1.15f, 0.06f, 2.38f, 1.16f,
            0.96f * portalGlow, 0.78f * portalGlow, 0.50f * portalGlow, 1f,
            LoftShaders.MAT_EMISSIVE, 1f, 0f
        )

        d.drawMesh(d.box, vp, -3.96f, 2.44f, 1.15f, 0.20f, 0.09f, 1.32f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.78f)
        d.drawMesh(d.box, vp, -3.96f, 1.21f, 0.52f, 0.20f, 2.42f, 0.08f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.78f)
        d.drawMesh(d.box, vp, -3.96f, 1.21f, 1.78f, 0.20f, 2.42f, 0.08f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.78f)

        val swingDeg = -engine.doorAngle * 74f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -3.93f, 0f, 0.56f)
        Matrix.rotateM(d.parentMatrix, 0, swingDeg, 0f, 1f, 0f)

        d.drawChild(d.box, vp, d.parentMatrix, 0f, 1.20f, 0.59f, 0.085f, 2.36f, 1.16f, 0.34f, 0.24f, 0.16f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.04f)
        d.drawChild(d.box, vp, d.parentMatrix, 0.046f, 0.45f, 0.59f, 0.02f, 0.12f, 1.00f, 0.25f, 0.17f, 0.12f, 1f, LoftShaders.MAT_OAK, 0.52f, 0.02f)

        // Brushed-brass ship's porthole
        Matrix.setIdentityM(d.childMatrix, 0)
        Matrix.translateM(d.childMatrix, 0, 0.048f, 1.48f, 0.59f)
        Matrix.rotateM(d.childMatrix, 0, 90f, 0f, 1f, 0f)
        Matrix.scaleM(d.childMatrix, 0, 0.44f, 0.44f, 0.44f)
        d.drawTransformed(d.torus, vp, d.parentMatrix, d.childMatrix, 0.84f, 0.65f, 0.30f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.92f)

        for (rIdx in 0 until 8) {
            val a = (rIdx * 45.0 * Math.PI / 180.0).toFloat()
            val rz = 0.59f + cos(a) * 0.22f
            val ry = 1.48f + sin(a) * 0.22f
            d.drawChild(d.sphere, vp, d.parentMatrix, 0.072f, ry, rz, 0.032f, 0.032f, 0.032f, 0.92f, 0.74f, 0.38f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.20f, 0.95f)
        }

        d.drawChild(d.cylinder, vp, d.parentMatrix, 0.07f, 1.06f, 1.03f, 0.06f, 0.04f, 0.06f, 0.85f, 0.66f, 0.32f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        d.drawChild(d.box, vp, d.parentMatrix, 0.105f, 1.06f, 0.96f, 0.024f, 0.028f, 0.16f, 0.88f, 0.70f, 0.36f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
    }

    private fun drawFrontDoorPortholeGlass(vp: FloatArray, engine: KitchenGameEngine) {
        val swingDeg = -engine.doorAngle * 74f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -3.93f, 0f, 0.56f)
        Matrix.rotateM(d.parentMatrix, 0, swingDeg, 0f, 1f, 0f)

        Matrix.setIdentityM(d.childMatrix, 0)
        Matrix.translateM(d.childMatrix, 0, 0.048f, 1.48f, 0.59f)
        Matrix.rotateM(d.childMatrix, 0, 90f, 0f, 0f, 1f)
        Matrix.scaleM(d.childMatrix, 0, 0.38f, 0.03f, 0.38f)
        d.drawTransformed(d.cylinder, vp, d.parentMatrix, d.childMatrix, 0.68f, 0.82f, 0.88f, 0.52f, LoftShaders.MAT_GLASS, 0.10f, 0.20f)
    }

    // #4 Tall Steel-Mullioned Loft Window (la ventana)
    private fun drawLoftWindowFrame(vp: FloatArray, engine: KitchenGameEngine) {
        d.drawMesh(d.box, vp, -1.25f, 0.76f, -3.14f, 2.20f, 0.07f, 0.26f, 0.15f, 0.17f, 0.20f, 1f, LoftShaders.MAT_SLATE, 0.32f, 0.15f)
        d.drawMesh(d.box, vp, -1.25f, 3.16f, -3.18f, 2.14f, 0.07f, 0.18f, 0.09f, 0.10f, 0.12f, 1f, LoftShaders.MAT_STEEL, 0.40f, 0.80f)
        d.drawMesh(d.box, vp, -2.28f, 1.96f, -3.18f, 0.08f, 2.40f, 0.18f, 0.09f, 0.10f, 0.12f, 1f, LoftShaders.MAT_STEEL, 0.40f, 0.80f)
        d.drawMesh(d.box, vp, -0.22f, 1.96f, -3.18f, 0.08f, 2.40f, 0.18f, 0.09f, 0.10f, 0.12f, 1f, LoftShaders.MAT_STEEL, 0.40f, 0.80f)

        val openDeg = engine.windowAngle * 56f
        for (side in intArrayOf(-1, 1)) {
            val hingeX = if (side < 0) -2.23f else -0.27f
            val dir = if (side < 0) 1f else -1f
            Matrix.setIdentityM(d.parentMatrix, 0)
            Matrix.translateM(d.parentMatrix, 0, hingeX, 1.96f, -3.14f)
            Matrix.rotateM(d.parentMatrix, 0, openDeg * side, 0f, 1f, 0f)

            d.drawChild(d.box, vp, d.parentMatrix, dir * 0.49f, 1.15f, 0f, 0.98f, 0.055f, 0.055f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
            d.drawChild(d.box, vp, d.parentMatrix, dir * 0.49f, -1.15f, 0f, 0.98f, 0.055f, 0.055f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
            d.drawChild(d.box, vp, d.parentMatrix, dir * 0.49f, 0.38f, 0f, 0.96f, 0.036f, 0.045f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
            d.drawChild(d.box, vp, d.parentMatrix, dir * 0.49f, -0.38f, 0f, 0.96f, 0.036f, 0.045f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
            d.drawChild(d.box, vp, d.parentMatrix, dir * 0.96f, 0f, 0f, 0.05f, 2.30f, 0.055f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
            d.drawChild(d.box, vp, d.parentMatrix, dir * 0.02f, 0f, 0f, 0.04f, 2.30f, 0.055f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
        }
    }

    /**
     * Clean architectural window casement glass panes only — no floating flat light plane!
     */
    private fun drawLoftWindowGlass(vp: FloatArray, engine: KitchenGameEngine) {
        val openDeg = engine.windowAngle * 56f
        for (side in intArrayOf(-1, 1)) {
            val hingeX = if (side < 0) -2.23f else -0.27f
            val dir = if (side < 0) 1f else -1f
            Matrix.setIdentityM(d.parentMatrix, 0)
            Matrix.translateM(d.parentMatrix, 0, hingeX, 1.96f, -3.14f)
            Matrix.rotateM(d.parentMatrix, 0, openDeg * side, 0f, 1f, 0f)
            d.drawChild(d.box, vp, d.parentMatrix, dir * 0.49f, 0f, 0f, 0.92f, 2.24f, 0.014f, 0.72f, 0.83f, 0.90f, 0.22f, LoftShaders.MAT_GLASS, 0.08f, 0.25f)
        }
    }

    // #2 Architectural Brushed-Steel Refrigerator (el refrigerador)
    private fun drawRefrigerator(vp: FloatArray, engine: KitchenGameEngine) {
        val shiver = sin(engine.elapsedSeconds * 42f) * engine.fridgeShakeTimer * 0.012f
        val fx = -3.10f + shiver
        val fz = -2.56f

        d.drawMesh(d.box, vp, fx, 1.18f, fz, 1.06f, 2.36f, 0.92f, 0.20f, 0.22f, 0.25f, 1f, LoftShaders.MAT_STEEL, 0.34f, 0.84f)

        if (engine.fridgeCrack > 0.02f) {
            d.drawMesh(d.box, vp, fx, 1.48f, fz + 0.45f, 0.90f, 1.38f, 0.04f, 0.72f, 0.90f, 1.0f, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
            d.drawMesh(d.box, vp, fx, 1.32f, fz + 0.46f, 0.84f, 0.025f, 0.08f, 0.92f, 0.97f, 1.0f, 1f, LoftShaders.MAT_CERAMIC, 0.15f, 0.1f)
            d.drawMesh(d.cylinder, vp, fx - 0.16f, 1.50f, fz + 0.46f, 0.11f, 0.30f, 0.11f, 0.96f, 0.96f, 0.94f, 1f, LoftShaders.MAT_CERAMIC, 0.20f, 0.05f)
        }

        d.drawMesh(d.box, vp, fx, 0.38f, fz + 0.49f, 1.04f, 0.72f, 0.07f, 0.28f, 0.31f, 0.35f, 1f, LoftShaders.MAT_STEEL, 0.26f, 0.88f)
        d.drawMesh(d.box, vp, fx, 0.64f, fz + 0.56f, 0.62f, 0.028f, 0.032f, 0.80f, 0.66f, 0.40f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)

        val openDeg = -engine.fridgeCrack * 52f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, fx - 0.52f, 1.56f, fz + 0.46f)
        Matrix.rotateM(d.parentMatrix, 0, openDeg, 0f, 1f, 0f)

        d.drawChild(d.box, vp, d.parentMatrix, 0.52f, 0f, 0.035f, 1.04f, 1.56f, 0.07f, 0.30f, 0.33f, 0.37f, 1f, LoftShaders.MAT_STEEL, 0.26f, 0.88f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0.93f, -0.08f, 0.10f, 0.030f, 0.78f, 0.030f, 0.82f, 0.66f, 0.36f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
    }

    // #7 Gas Stove & Chimney Hood (la estufa)
    private fun drawCounterAndStove(vp: FloatArray, engine: KitchenGameEngine) {
        val sx = 0.65f
        val sz = -2.56f

        d.drawMesh(d.box, vp, sx, 0.44f, sz, 1.24f, 0.88f, 0.96f, 0.14f, 0.15f, 0.18f, 1f, LoftShaders.MAT_STEEL, 0.42f, 0.72f)
        d.drawMesh(d.box, vp, sx, 0.82f, sz + 0.50f, 1.20f, 0.12f, 0.05f, 0.24f, 0.26f, 0.29f, 1f, LoftShaders.MAT_STEEL, 0.28f, 0.88f)
        for (k in -1..2) {
            d.drawMesh(d.cylinder, vp, sx - 0.18f + k * 0.22f, 0.82f, sz + 0.54f, 0.055f, 0.045f, 0.055f, 0.82f, 0.64f, 0.32f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        }
        d.drawMesh(d.box, vp, sx, 0.67f, sz + 0.55f, 0.88f, 0.03f, 0.035f, 0.74f, 0.76f, 0.79f, 1f, LoftShaders.MAT_STEEL, 0.22f, 0.92f)

        d.drawMesh(d.box, vp, sx, 0.90f, sz, 1.18f, 0.04f, 0.92f, 0.11f, 0.12f, 0.14f, 1f, LoftShaders.MAT_SLATE, 0.36f, 0.20f)
        d.drawMesh(d.cylinder, vp, sx, 0.93f, sz + 0.04f, 0.38f, 0.03f, 0.38f, 0.09f, 0.10f, 0.11f, 1f, LoftShaders.MAT_STEEL, 0.65f, 0.70f)

        val simmerY = if (engine.stoveLit) sin(engine.elapsedSeconds * 22f) * 0.008f else 0f
        val potY = 1.09f - engine.potBounceY * 0.55f + simmerY
        d.drawMesh(d.cylinder, vp, sx, potY, sz + 0.04f, 0.44f, 0.30f, 0.44f, 0.84f, 0.44f, 0.25f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.26f, 0.92f)
        d.drawMesh(d.cylinder, vp, sx, potY + 0.165f + simmerY * 1.4f, sz + 0.04f, 0.46f, 0.035f, 0.46f, 0.88f, 0.48f, 0.28f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        d.drawMesh(d.sphere, vp, sx, potY + 0.21f + simmerY * 1.4f, sz + 0.04f, 0.07f, 0.055f, 0.07f, 0.90f, 0.72f, 0.36f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.20f, 0.95f)
        d.drawMesh(d.box, vp, sx - 0.25f, potY + 0.05f, sz + 0.04f, 0.08f, 0.028f, 0.10f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.92f)
        d.drawMesh(d.box, vp, sx + 0.25f, potY + 0.05f, sz + 0.04f, 0.08f, 0.028f, 0.10f, 0.86f, 0.68f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.24f, 0.92f)

        d.drawMesh(d.box, vp, sx, 2.20f, sz - 0.06f, 1.26f, 0.14f, 0.82f, 0.13f, 0.14f, 0.17f, 1f, LoftShaders.MAT_STEEL, 0.36f, 0.82f)
        d.drawMesh(d.box, vp, sx, 2.86f, sz - 0.22f, 0.48f, 1.24f, 0.48f, 0.15f, 0.16f, 0.19f, 1f, LoftShaders.MAT_STEEL, 0.36f, 0.82f)
        val led = 0.65f + 0.35f * engine.duskBlend
        d.drawMesh(d.box, vp, sx, 2.12f, sz - 0.04f, 0.92f, 0.02f, 0.10f, 1.0f * led, 0.84f * led, 0.58f * led, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
    }

    // #9 Undermount Stone Sink (el fregadero)
    private fun drawStoneSinkOpaque(vp: FloatArray, engine: KitchenGameEngine) {
        val kx = 2.42f
        val kz = -2.56f

        d.drawMesh(d.box, vp, kx, 0.43f, kz, 2.28f, 0.86f, 0.94f, 0.64f, 0.48f, 0.32f, 1f, LoftShaders.MAT_OAK, 0.48f, 0.02f)
        d.drawMesh(d.box, vp, kx, 0.66f, kz + 0.475f, 2.22f, 0.025f, 0.02f, 0.12f, 0.10f, 0.09f, 1f, LoftShaders.MAT_STEEL, 0.60f, 0.5f)
        d.drawMesh(d.box, vp, kx, 0.36f, kz + 0.475f, 2.22f, 0.025f, 0.02f, 0.12f, 0.10f, 0.09f, 1f, LoftShaders.MAT_STEEL, 0.60f, 0.5f)

        d.drawMesh(d.box, vp, 1.62f, 0.89f, kz, 0.72f, 0.07f, 1.00f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_SLATE, 0.32f, 0.12f)
        d.drawMesh(d.box, vp, 3.22f, 0.89f, kz, 0.72f, 0.07f, 1.00f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_SLATE, 0.32f, 0.12f)
        d.drawMesh(d.box, vp, kx, 0.89f, kz - 0.36f, 0.92f, 0.07f, 0.28f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_SLATE, 0.32f, 0.12f)
        d.drawMesh(d.box, vp, kx, 0.89f, kz + 0.38f, 0.92f, 0.07f, 0.24f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_SLATE, 0.32f, 0.12f)
        d.drawMesh(d.box, vp, kx, 0.78f, kz, 0.88f, 0.04f, 0.58f, 0.11f, 0.13f, 0.15f, 1f, LoftShaders.MAT_SLATE, 0.45f, 0.10f)

        d.drawMesh(d.cylinder, vp, kx, 1.14f, kz - 0.34f, 0.045f, 0.46f, 0.045f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.32f, 0.85f)
        d.drawMesh(d.box, vp, kx, 1.36f, kz - 0.20f, 0.042f, 0.042f, 0.30f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.32f, 0.85f)
        d.drawMesh(d.cylinder, vp, kx, 1.29f, kz - 0.06f, 0.040f, 0.15f, 0.040f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.32f, 0.85f)

        val scrubOffset = if (engine.sinkFlow > 0.05f) sin(engine.sinkScrubPhase) * 0.025f else 0f
        for (p in 0 until 3) {
            d.drawMesh(d.cylinder, vp, kx - 0.26f + scrubOffset, 0.84f + p * 0.032f, kz + 0.04f, 0.28f, 0.022f, 0.28f, 0.90f, 0.89f, 0.86f, 1f, LoftShaders.MAT_CERAMIC, 0.18f, 0.05f)
        }
    }

    // #10 Espresso Peninsula & Stoneware Mug (la taza)
    private fun drawCoffeeCounter(vp: FloatArray, engine: KitchenGameEngine) {
        val cx = 3.10f
        val cz = -0.35f

        d.drawMesh(d.box, vp, cx, 0.43f, -0.75f, 0.92f, 0.86f, 2.70f, 0.60f, 0.45f, 0.30f, 1f, LoftShaders.MAT_OAK, 0.48f, 0.02f)
        d.drawMesh(d.box, vp, cx, 0.89f, -0.75f, 0.98f, 0.07f, 2.76f, 0.16f, 0.18f, 0.21f, 1f, LoftShaders.MAT_SLATE, 0.32f, 0.12f)

        d.drawMesh(d.box, vp, cx + 0.14f, 1.15f, cz - 0.38f, 0.40f, 0.46f, 0.44f, 0.14f, 0.15f, 0.18f, 1f, LoftShaders.MAT_STEEL, 0.30f, 0.86f)
        d.drawMesh(d.box, vp, cx - 0.06f, 1.24f, cz - 0.38f, 0.08f, 0.08f, 0.28f, 0.82f, 0.64f, 0.32f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        d.drawMesh(d.cylinder, vp, cx - 0.08f, 1.12f, cz - 0.38f, 0.10f, 0.06f, 0.10f, 0.85f, 0.68f, 0.36f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)

        d.drawMesh(d.cylinder, vp, cx - 0.06f, 0.94f, cz + 0.08f, 0.26f, 0.022f, 0.26f, 0.86f, 0.84f, 0.80f, 1f, LoftShaders.MAT_CERAMIC, 0.22f, 0.05f)
        d.drawMesh(d.cylinder, vp, cx - 0.06f, 1.03f, cz + 0.08f, 0.17f, 0.16f, 0.17f, 0.88f, 0.48f, 0.34f, 1f, LoftShaders.MAT_CERAMIC, 0.20f, 0.06f)
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, cx - 0.06f, 1.03f, cz + 0.17f)
        Matrix.rotateM(d.parentMatrix, 0, 90f, 0f, 1f, 0f)
        Matrix.scaleM(d.parentMatrix, 0, 0.08f, 0.08f, 0.08f)
        d.drawTransformed(d.torus, vp, d.parentMatrix, d.identityMatrix(), 0.88f, 0.48f, 0.34f, 1f, LoftShaders.MAT_CERAMIC, 0.20f, 0.06f)

        val glow = engine.coffeeGlow
        d.drawMesh(
            d.cylinder, vp, cx - 0.06f, 1.105f, cz + 0.08f, 0.145f, 0.014f, 0.145f,
            d.lerp(0.24f, 0.72f, glow), d.lerp(0.14f, 0.42f, glow), d.lerp(0.08f, 0.18f, glow), 1f,
            if (glow > 0.3f) LoftShaders.MAT_EMISSIVE else LoftShaders.MAT_CERAMIC, 0.16f, 0.05f
        )
    }

    // #8 Floating White-Oak Wall Shelf & Artisanal Platters (el plato)
    private fun drawWallShelfAndPlatters(vp: FloatArray, engine: KitchenGameEngine) {
        val sx = 2.35f
        val sy = 2.12f
        val sz = -2.92f

        d.drawMesh(d.box, vp, sx, sy, sz, 1.72f, 0.08f, 0.36f, 0.68f, 0.52f, 0.34f, 1f, LoftShaders.MAT_OAK, 0.46f, 0.02f)

        val led = 0.62f + 0.38f * engine.duskBlend
        d.drawMesh(d.box, vp, sx, sy - 0.048f, sz - 0.06f, 1.54f, 0.018f, 0.05f, 1.0f * led, 0.82f * led, 0.52f * led, 1f, LoftShaders.MAT_EMISSIVE, 1f, 0f)

        for (i in 0 until 3) {
            d.drawMesh(d.cylinder, vp, sx - 0.50f, sy + 0.06f + i * 0.032f, sz + 0.02f, 0.34f, 0.022f, 0.34f, 0.90f, 0.89f, 0.86f, 1f, LoftShaders.MAT_CERAMIC, 0.18f, 0.05f)
        }

        val liftY = kotlin.math.abs(engine.platterAngle) * 0.045f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, sx + 0.05f, sy + 0.30f + liftY, sz - 0.02f)
        Matrix.rotateM(d.parentMatrix, 0, -14f, 1f, 0f, 0f)
        Matrix.rotateM(d.parentMatrix, 0, engine.platterAngle * 22f, 0f, 1f, 0f)
        Matrix.setIdentityM(d.childMatrix, 0)
        Matrix.rotateM(d.childMatrix, 0, 90f, 1f, 0f, 0f)
        Matrix.scaleM(d.childMatrix, 0, 0.52f, 0.036f, 0.52f)
        d.drawTransformed(d.cylinder, vp, d.parentMatrix, d.childMatrix, 0.93f, 0.92f, 0.89f, 1f, LoftShaders.MAT_CERAMIC, 0.14f, 0.10f)
        Matrix.setIdentityM(d.childMatrix, 0)
        Matrix.translateM(d.childMatrix, 0, 0f, 0f, 0.015f)
        Matrix.scaleM(d.childMatrix, 0, 0.44f, 0.44f, 0.25f)
        d.drawTransformed(d.torus, vp, d.parentMatrix, d.childMatrix, 0.18f, 0.38f, 0.66f, 1f, LoftShaders.MAT_CERAMIC, 0.14f, 0.12f)

        d.drawMesh(d.cylinder, vp, sx + 0.58f, sy + 0.18f, sz + 0.02f, 0.16f, 0.28f, 0.16f, 0.18f, 0.20f, 0.23f, 1f, LoftShaders.MAT_SLATE, 0.38f, 0.10f)
    }

    // #5 Architectural White-Oak Dining Table (la mesa)
    private fun drawDiningTableAndBread(vp: FloatArray, engine: KitchenGameEngine) {
        val tx = -0.15f
        val tz = 0.68f

        d.drawMesh(d.box, vp, tx, 0.78f, tz, 2.18f, 0.075f, 1.16f, 0.72f, 0.55f, 0.36f, 1f, LoftShaders.MAT_OAK, 0.42f, 0.02f)

        for (lx in floatArrayOf(tx - 0.82f, tx + 0.82f)) {
            d.drawMesh(d.box, vp, lx, 0.38f, tz - 0.38f, 0.07f, 0.76f, 0.07f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
            d.drawMesh(d.box, vp, lx, 0.38f, tz + 0.38f, 0.07f, 0.76f, 0.07f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
            d.drawMesh(d.box, vp, lx, 0.16f, tz, 0.055f, 0.055f, 0.80f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)
        }
        d.drawMesh(d.box, vp, tx, 0.16f, tz, 1.66f, 0.05f, 0.05f, 0.10f, 0.11f, 0.13f, 1f, LoftShaders.MAT_STEEL, 0.38f, 0.82f)

        d.drawMesh(d.box, vp, tx - 0.25f, 0.835f, tz + 0.04f, 0.54f, 0.032f, 0.36f, 0.38f, 0.26f, 0.17f, 1f, LoftShaders.MAT_OAK, 0.50f, 0.0f)
        val hop = -engine.toastHopY * 0.65f
        d.drawMesh(d.sphere, vp, tx - 0.32f, 0.90f + hop * 0.5f, tz + 0.04f, 0.30f, 0.14f, 0.22f, 0.72f, 0.50f, 0.26f, 1f, LoftShaders.MAT_PLASTER, 0.86f, 0.0f)
        d.drawMesh(d.box, vp, tx - 0.12f, 0.89f + hop, tz + 0.06f, 0.045f, 0.10f, 0.18f, 0.84f, 0.68f, 0.42f, 1f, LoftShaders.MAT_PLASTER, 0.85f, 0.0f)
    }

    // #3 Mid-Century Oak & Charcoal-Leather Chair (la silla)
    private fun drawWoodenChair(vp: FloatArray, engine: KitchenGameEngine) {
        val slideOffset = kotlin.math.abs(engine.chairRockAngle) * 0.14f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, -1.58f - slideOffset, 0f, 1.08f)
        Matrix.rotateM(d.parentMatrix, 0, 22f, 0f, 1f, 0f)
        Matrix.rotateM(d.parentMatrix, 0, engine.chairRockAngle * 14f, 0f, 0f, 1f)

        val legOffsets = arrayOf(-0.21f to -0.21f, 0.21f to -0.21f, -0.21f to 0.21f, 0.21f to 0.21f)
        for ((lx, lz) in legOffsets) {
            d.drawChild(d.cylinder, vp, d.parentMatrix, lx, 0.23f, lz, 0.045f, 0.46f, 0.045f, 0.70f, 0.53f, 0.35f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
        }
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0.47f, 0f, 0.52f, 0.045f, 0.50f, 0.68f, 0.51f, 0.33f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0.51f, 0.01f, 0.46f, 0.052f, 0.44f, 0.18f, 0.20f, 0.23f, 1f, LoftShaders.MAT_PLASTER, 0.58f, 0.05f)

        d.drawChild(d.cylinder, vp, d.parentMatrix, -0.21f, 0.72f, -0.21f, 0.042f, 0.50f, 0.042f, 0.70f, 0.53f, 0.35f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
        d.drawChild(d.cylinder, vp, d.parentMatrix, 0.21f, 0.72f, -0.21f, 0.042f, 0.50f, 0.042f, 0.70f, 0.53f, 0.35f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.02f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0.90f, -0.21f, 0.52f, 0.16f, 0.045f, 0.72f, 0.55f, 0.36f, 1f, LoftShaders.MAT_OAK, 0.42f, 0.02f)
    }

    // #6 Matte Ceramic Fruit Bowl & Forged-Steel Chef's Knife (el cuchillo)
    private fun drawFruitBowlAndKnife(vp: FloatArray, engine: KitchenGameEngine) {
        val bx = 0.62f
        val by = 0.82f
        val bz = 0.48f

        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, bx - 0.14f, by + 0.13f, bz - 0.08f)
        Matrix.rotateM(d.parentMatrix, 0, 180f, 1f, 0f, 0f)
        Matrix.scaleM(d.parentMatrix, 0, 0.34f, 0.24f, 0.34f)
        d.drawTransformed(d.hemisphere, vp, d.parentMatrix, d.identityMatrix(), 0.22f, 0.24f, 0.27f, 1f, LoftShaders.MAT_SLATE, 0.36f, 0.10f)

        d.drawMesh(d.sphere, vp, bx - 0.19f, by + 0.13f, bz - 0.10f, 0.11f, 0.11f, 0.11f, 0.92f, 0.48f, 0.14f, 1f, LoftShaders.MAT_CERAMIC, 0.45f, 0.0f)
        d.drawMesh(d.sphere, vp, bx - 0.09f, by + 0.12f, bz - 0.04f, 0.105f, 0.105f, 0.105f, 0.88f, 0.44f, 0.12f, 1f, LoftShaders.MAT_CERAMIC, 0.45f, 0.0f)
        d.drawMesh(d.sphere, vp, bx - 0.14f, by + 0.18f, bz - 0.11f, 0.10f, 0.10f, 0.10f, 0.86f, 0.66f, 0.16f, 1f, LoftShaders.MAT_CERAMIC, 0.42f, 0.0f)

        d.drawMesh(d.box, vp, bx + 0.14f, by + 0.02f, bz + 0.10f, 0.34f, 0.036f, 0.28f, 0.36f, 0.24f, 0.16f, 1f, LoftShaders.MAT_OAK, 0.48f, 0.0f)

        val splitGap = engine.orangeSplit * 0.075f
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, bx + 0.12f - splitGap, by + 0.085f, bz + 0.10f)
        Matrix.rotateM(d.parentMatrix, 0, 90f + engine.orangeSplit * 18f, 0f, 0f, 1f)
        Matrix.scaleM(d.parentMatrix, 0, 0.105f, 0.105f, 0.105f)
        d.drawTransformed(d.hemisphere, vp, d.parentMatrix, d.identityMatrix(), 0.95f, 0.50f, 0.12f, 1f, LoftShaders.MAT_CERAMIC, 0.42f, 0.0f)

        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, bx + 0.12f + splitGap, by + 0.085f, bz + 0.10f)
        Matrix.rotateM(d.parentMatrix, 0, -90f - engine.orangeSplit * 18f, 0f, 0f, 1f)
        Matrix.scaleM(d.parentMatrix, 0, 0.105f, 0.105f, 0.105f)
        d.drawTransformed(d.hemisphere, vp, d.parentMatrix, d.identityMatrix(), 0.95f, 0.50f, 0.12f, 1f, LoftShaders.MAT_CERAMIC, 0.42f, 0.0f)

        val slashArc = sin(engine.knifeSlashTimer * Math.PI.toFloat())
        Matrix.setIdentityM(d.parentMatrix, 0)
        Matrix.translateM(d.parentMatrix, 0, bx + 0.14f, by + 0.075f + slashArc * 0.12f, bz + 0.17f)
        Matrix.rotateM(d.parentMatrix, 0, -18f + slashArc * 34f, 0f, 1f, 0f)
        Matrix.rotateM(d.parentMatrix, 0, -slashArc * 38f, 1f, 0f, 0f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0.02f, -0.09f, 0.010f, 0.055f, 0.24f, 0.84f, 0.87f, 0.91f, 1f, LoftShaders.MAT_STEEL, 0.14f, 0.96f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0.02f, 0.035f, 0.022f, 0.034f, 0.024f, 0.84f, 0.66f, 0.34f, 1f, LoftShaders.MAT_BRASS_COPPER, 0.22f, 0.94f)
        d.drawChild(d.box, vp, d.parentMatrix, 0f, 0.02f, 0.115f, 0.026f, 0.034f, 0.14f, 0.24f, 0.16f, 0.11f, 1f, LoftShaders.MAT_OAK, 0.44f, 0.04f)
    }

    private fun drawOvenAndPendantGlass(vp: FloatArray, engine: KitchenGameEngine) {
        d.drawMesh(d.box, vp, 0.65f, 0.43f, -2.07f, 0.88f, 0.42f, 0.02f, 0.14f, 0.16f, 0.20f, 0.72f, LoftShaders.MAT_GLASS, 0.10f, 0.28f)

        val glow = 0.65f + 0.35f * engine.duskBlend
        for (px in floatArrayOf(-0.55f, 0.25f)) {
            d.drawMesh(d.sphere, vp, px, 2.09f, 0.66f, 0.09f, 0.09f, 0.09f, 1.0f * glow, 0.86f * glow, 0.56f * glow, 0.95f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
            d.drawMesh(d.sphere, vp, px, 2.08f, 0.66f, 0.24f, 0.24f, 0.24f, 0.94f, 0.82f, 0.64f, 0.34f, LoftShaders.MAT_GLASS, 0.08f, 0.20f)
        }
    }

    private fun drawSinkWaterAndStoveFlames(vp: FloatArray, engine: KitchenGameEngine) {
        if (engine.stoveFlame > 0.03f) {
            val f = engine.stoveFlame
            for (i in 0 until 8) {
                val a = (i * 45.0 * Math.PI / 180.0).toFloat()
                val flick = 0.86f + 0.18f * sin(engine.elapsedSeconds * 28f + i * 1.4f)
                val fx = 0.65f + cos(a) * 0.17f
                val fz = -2.52f + sin(a) * 0.17f
                d.drawMesh(d.cone, vp, fx, 0.945f + f * 0.025f, fz, 0.055f * f, 0.09f * f * flick, 0.055f * f, 0.28f, 0.66f, 1.0f, 0.88f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
                d.drawMesh(d.cone, vp, fx, 0.965f + f * 0.03f, fz, 0.032f * f, 0.055f * f * flick, 0.032f * f, 1.0f, 0.72f, 0.28f, 0.78f, LoftShaders.MAT_EMISSIVE, 1f, 0f)
            }
        }

        if (engine.sinkFlow > 0.03f) {
            val fl = engine.sinkFlow
            val pulse = 1f + 0.08f * sin(engine.elapsedSeconds * 20f)
            d.drawMesh(
                d.cylinder, vp, 2.42f, 1.04f, -2.62f,
                0.036f * fl * pulse, 0.44f * fl, 0.036f * fl * pulse,
                0.56f, 0.86f, 1.0f, 0.74f,
                LoftShaders.MAT_EMISSIVE, 1f, 0f
            )
            d.drawMesh(
                d.box, vp, 2.42f, 0.81f + fl * 0.03f, -2.56f,
                0.84f, 0.02f, 0.54f,
                0.42f, 0.76f, 0.92f, 0.56f * fl,
                LoftShaders.MAT_GLASS, 0.06f, 0.30f
            )
        }
    }
}
