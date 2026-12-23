package com.example.gl3d

import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.KitchenGameEngine
import com.example.RoomAtmosphere
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.abs
import kotlin.math.sin

/**
 * Real-time 60fps OpenGL ES 3.0 Renderer for LociLingo's Modern Architectural Loft Kitchen.
 * Handles smooth spring-damped orbital camera navigation, intimate per-landmark Close-Up camera
 * choreography, 3D ray-cast fixture picking, dynamic time-of-day multi-light shading, and live
 * 3D-to-2D screen projection for Compose SM-2 waypoint pins.
 */
class LoftSceneRenderer(
    private val engine: KitchenGameEngine,
    private val onProjectedPinsUpdated: (List<ProjectedPin>) -> Unit
) : GLSurfaceView.Renderer {

    private var program = 0
    private var geometry: LoftKitchenGeometry? = null
    private val particles3D = Loft3DParticles()

    // Cached global shader uniform locations
    private var uTime = -1
    private var uCameraPos = -1
    private var uSunDir = -1
    private var uSunColor = -1
    private var uSkyAmbient = -1
    private var uGroundAmbient = -1
    private var uFogColor = -1
    private var uWarmLightStrength = -1
    private var uPointPos0 = -1
    private var uPointColor0 = -1
    private var uPointPos1 = -1
    private var uPointColor1 = -1
    private var uPointPos2 = -1
    private var uPointColor2 = -1
    private var uDimFactor = -1
    private var uFocusPos = -1
    private var uFocusRadius = -1

    // Matrices & Viewport (synchronized for thread-safe touch ray-casting)
    private val matrixLock = Any()
    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val invVpMatrix = FloatArray(16)
    private var viewportWidth = 1
    private var viewportHeight = 1

    // Smoothly interpolated Orbital Camera state
    private var targetPose: CameraPose = LoftSceneLayout.heroOverviewPose
    private var curTargetX = targetPose.target.x
    private var curTargetY = targetPose.target.y
    private var curTargetZ = targetPose.target.z
    private var curYaw = targetPose.yawDeg
    private var curPitch = targetPose.pitchDeg
    private var curDist = targetPose.distance

    // User manual orbit / zoom offsets (reset smoothly when focusing a landmark or hitting Reset)
    @Volatile
    var userYawOffset = 0f
        private set
    @Volatile
    var userPitchOffset = 0f
        private set
    @Volatile
    var userZoomScale = 1f
        private set

    // Spotlight & Dimming targets (for Recall / Find It Spotlight Hint)
    @Volatile
    private var spotlightLocusId: Int? = null
    @Volatile
    private var dimSceneTarget: Boolean = false
    private var curDimFactor = 0f
    private var curFocusX = 0f
    private var curFocusY = 1f
    private var curFocusZ = 0f

    private var lastFrameNanos = 0L

    fun updateSceneTarget(
        atmosphere: RoomAtmosphere,
        focusLocusId: Int?,
        spotlightId: Int?,
        dimAroundSpotlight: Boolean
    ) {
        engine.targetAtmosphere = atmosphere
        spotlightLocusId = spotlightId
        dimSceneTarget = dimAroundSpotlight && spotlightId != null

        val nextPose = focusLocusId?.let { LoftSceneLayout.get(it)?.closeUpPose }
            ?: LoftSceneLayout.heroOverviewPose
        if (nextPose != targetPose) {
            targetPose = nextPose
            // Reset user manual orbit/zoom smoothly when gliding to a new focus pose
            userYawOffset = 0f
            userPitchOffset = 0f
            userZoomScale = 1f
        }
    }

    fun applyUserOrbit(deltaYawDeg: Float, deltaPitchDeg: Float) {
        userYawOffset = (userYawOffset + deltaYawDeg).coerceIn(-62f, 52f)
        userPitchOffset = (userPitchOffset + deltaPitchDeg).coerceIn(-14f, 26f)
    }

    fun applyUserZoom(zoomFactor: Float) {
        userZoomScale = (userZoomScale / zoomFactor).coerceIn(0.48f, 1.38f)
    }

    fun resetUserCamera() {
        userYawOffset = 0f
        userPitchOffset = 0f
        userZoomScale = 1f
    }

    fun isUserCameraModified(): Boolean {
        return abs(userYawOffset) > 3f || abs(userPitchOffset) > 3f || abs(userZoomScale - 1f) > 0.05f
    }

    /**
     * Thread-safe 3D ray-cast against all 10 architectural landmark AABBs.
     */
    fun pickLandmarkAt(screenX: Float, screenY: Float): Int? {
        val invCopy = FloatArray(16)
        val w: Int
        val h: Int
        synchronized(matrixLock) {
            System.arraycopy(invVpMatrix, 0, invCopy, 0, 16)
            w = viewportWidth
            h = viewportHeight
        }
        val (origin, dir) = LoftSceneLayout.screenPointToRay(screenX, screenY, w, h, invCopy) ?: return null

        var bestId: Int? = null
        var bestDist = Float.MAX_VALUE
        for (lm in LoftSceneLayout.landmarks) {
            val hitT = lm.hitBox.intersectRay(origin, dir)
            if (hitT != null && hitT < bestDist) {
                // Foreground smaller props (like Knife #9 on Table #7) have slight priority bias
                val bias = if (lm.locusId == 9) -0.35f else 0f
                if (hitT + bias < bestDist) {
                    bestDist = hitT + bias
                    bestId = lm.locusId
                }
            }
        }
        return bestId
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        GLES30.glClearColor(0.06f, 0.07f, 0.09f, 1f)

        program = LoftShaders.compileProgram(
            LoftShaders.ARCHITECTURAL_VERTEX_SHADER,
            LoftShaders.ARCHITECTURAL_FRAGMENT_SHADER
        )

        uTime = GLES30.glGetUniformLocation(program, "uTime")
        uCameraPos = GLES30.glGetUniformLocation(program, "uCameraPos")
        uSunDir = GLES30.glGetUniformLocation(program, "uSunDir")
        uSunColor = GLES30.glGetUniformLocation(program, "uSunColor")
        uSkyAmbient = GLES30.glGetUniformLocation(program, "uSkyAmbient")
        uGroundAmbient = GLES30.glGetUniformLocation(program, "uGroundAmbient")
        uFogColor = GLES30.glGetUniformLocation(program, "uFogColor")
        uWarmLightStrength = GLES30.glGetUniformLocation(program, "uWarmLightStrength")
        uPointPos0 = GLES30.glGetUniformLocation(program, "uPointPos0")
        uPointColor0 = GLES30.glGetUniformLocation(program, "uPointColor0")
        uPointPos1 = GLES30.glGetUniformLocation(program, "uPointPos1")
        uPointColor1 = GLES30.glGetUniformLocation(program, "uPointColor1")
        uPointPos2 = GLES30.glGetUniformLocation(program, "uPointPos2")
        uPointColor2 = GLES30.glGetUniformLocation(program, "uPointColor2")
        uDimFactor = GLES30.glGetUniformLocation(program, "uDimFactor")
        uFocusPos = GLES30.glGetUniformLocation(program, "uFocusPos")
        uFocusRadius = GLES30.glGetUniformLocation(program, "uFocusRadius")

        val geom = LoftKitchenGeometry(
            box = LoftMeshBuilder.createUnitBox(),
            cylinder = LoftMeshBuilder.createCylinder(18),
            cone = LoftMeshBuilder.createCone(14),
            sphere = LoftMeshBuilder.createSphere(10, 16, halfOnly = false),
            hemisphere = LoftMeshBuilder.createSphere(10, 16, halfOnly = true),
            torus = LoftMeshBuilder.createTorus(0.50f, 0.11f, 22, 10)
        )
        geom.bindUniforms(program)
        geometry = geom
        particles3D.initGl()
        lastFrameNanos = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        GLES30.glViewport(0, 0, w, h)
        val aspect = w.toFloat() / h.toFloat()
        val fov = if (aspect < 0.72f) 48f else 42f
        synchronized(matrixLock) {
            viewportWidth = w
            viewportHeight = h
            Matrix.perspectiveM(projectionMatrix, 0, fov, aspect, 0.15f, 45f)
        }
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val rawDt = if (lastFrameNanos == 0L) 0.016f else (now - lastFrameNanos) / 1_000_000_000f
        lastFrameNanos = now
        val dt = rawDt.coerceIn(0.001f, 0.05f)

        // Advance 60fps spring-damper physics & 3D particles
        engine.step(dt)
        particles3D.step(dt, engine)

        // Smooth camera interpolation toward target pose + user orbit/zoom
        val camLerp = (dt * 6.2f).coerceAtMost(1f)
        val desiredYaw = (targetPose.yawDeg + userYawOffset).coerceIn(-55f, 78f)
        val desiredPitch = (targetPose.pitchDeg + userPitchOffset).coerceIn(6f, 52f)
        val desiredDist = (targetPose.distance * userZoomScale).coerceIn(1.55f, 10.5f)

        curTargetX += (targetPose.target.x - curTargetX) * camLerp
        curTargetY += (targetPose.target.y - curTargetY) * camLerp
        curTargetZ += (targetPose.target.z - curTargetZ) * camLerp
        curYaw += (desiredYaw - curYaw) * camLerp
        curPitch += (desiredPitch - curPitch) * camLerp
        curDist += (desiredDist - curDist) * camLerp

        // Subtle wrong-guess horizontal camera nudge for Find It mode
        val shakeYaw = sin(engine.wrongShakeTimer * 32f) * engine.wrongShakeTimer * 2.2f
        val effectivePose = CameraPose(
            target = Vec3(curTargetX, curTargetY, curTargetZ),
            yawDeg = curYaw + shakeYaw,
            pitchDeg = curPitch,
            distance = curDist
        )
        val eye = effectivePose.eyePosition()

        // Smooth spotlight dim & focus point tracking
        val dimGoal = if (dimSceneTarget) 1f else 0f
        curDimFactor += (dimGoal - curDimFactor) * (dt * 6f).coerceAtMost(1f)
        spotlightLocusId?.let { LoftSceneLayout.get(it)?.spotlightPos }?.let { sp ->
            curFocusX += (sp.x - curFocusX) * camLerp
            curFocusY += (sp.y - curFocusY) * camLerp
            curFocusZ += (sp.z - curFocusZ) * camLerp
        }

        // Dynamic Morning / Golden Hour / Evening Glow clear & atmosphere colors
        val g = engine.goldenBlend
        val d = engine.duskBlend
        val bgR = lerp(lerp(0.07f, 0.09f, g), 0.04f, d)
        val bgG = lerp(lerp(0.08f, 0.07f, g), 0.05f, d)
        val bgB = lerp(lerp(0.10f, 0.06f, g), 0.08f, d)
        GLES30.glClearColor(bgR, bgG, bgB, 1f)
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        val localVp = FloatArray(16)
        val w: Int
        val h: Int
        synchronized(matrixLock) {
            Matrix.setLookAtM(
                viewMatrix, 0,
                eye.x, eye.y, eye.z,
                effectivePose.target.x, effectivePose.target.y, effectivePose.target.z,
                0f, 1f, 0f
            )
            Matrix.multiplyMM(vpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)
            Matrix.invertM(invVpMatrix, 0, vpMatrix, 0)
            System.arraycopy(vpMatrix, 0, localVp, 0, 16)
            w = viewportWidth
            h = viewportHeight
        }

        val geom = geometry ?: return
        if (program == 0) return

        GLES30.glUseProgram(program)
        bindLightingUniforms(eye, bgR, bgG, bgB)

        // Draw opaque architectural loft & 10 articulated 3D fixtures
        geom.drawOpaqueScene(localVp, engine)

        // Draw translucent glass, window sunlight shafts, 3D gas flames, and running sink water
        geom.drawTranslucentScene(localVp, engine)

        // Draw 3D point-sprite particles (steam, frost, embers, bubbles, crumbs, golden dust)
        particles3D.draw(localVp, h)

        // Project all 10 3D landmark anchor positions to screen coordinates for Compose SM-2 pins
        val projected = ArrayList<ProjectedPin>(10)
        for (lm in LoftSceneLayout.landmarks) {
            val proj = LoftSceneLayout.projectPoint(lm.pinAnchor, localVp, w, h)
            if (proj != null) {
                projected.add(
                    ProjectedPin(
                        locusId = lm.locusId,
                        screenX = proj.first,
                        screenY = proj.second,
                        isVisible = proj.first in -40f..(w + 40f) && proj.second in -40f..(h + 40f),
                        depth = proj.third
                    )
                )
            }
        }
        onProjectedPinsUpdated(projected)
    }

    private fun bindLightingUniforms(eye: Vec3, fogR: Float, fogG: Float, fogB: Float) {
        val g = engine.goldenBlend
        val d = engine.duskBlend

        // Directional key sunlight shifts from high crisp Morning -> low raking Golden Hour -> cool moonlight Dusk
        val sunDirX = lerp(lerp(-0.45f, -0.78f, g), -0.35f, d)
        val sunDirY = lerp(lerp(0.76f, 0.34f, g), 0.65f, d)
        val sunDirZ = lerp(lerp(0.42f, 0.52f, g), 0.58f, d)

        val sunR = lerp(lerp(1.18f, 1.38f, g), 0.24f, d)
        val sunG = lerp(lerp(1.15f, 0.84f, g), 0.32f, d)
        val sunB = lerp(lerp(1.06f, 0.46f, g), 0.55f, d)

        val skyR = lerp(lerp(0.42f, 0.48f, g), 0.14f, d)
        val skyG = lerp(lerp(0.48f, 0.36f, g), 0.18f, d)
        val skyB = lerp(lerp(0.58f, 0.28f, g), 0.30f, d)

        val gndR = lerp(lerp(0.20f, 0.24f, g), 0.08f, d)
        val gndG = lerp(lerp(0.18f, 0.17f, g), 0.07f, d)
        val gndB = lerp(lerp(0.16f, 0.12f, g), 0.08f, d)

        // Interior warm pendant & under-cabinet architectural lights intensify dramatically at Evening Glow
        val warmStrength = lerp(lerp(0.68f, 0.92f, g), 1.72f, d)
        val candleFlicker = 1f + sin(engine.elapsedSeconds * 7.5f) * 0.03f * d

        GLES30.glUniform1f(uTime, engine.elapsedSeconds)
        GLES30.glUniform3f(uCameraPos, eye.x, eye.y, eye.z)
        GLES30.glUniform3f(uSunDir, sunDirX, sunDirY, sunDirZ)
        GLES30.glUniform3f(uSunColor, sunR, sunG, sunB)
        GLES30.glUniform3f(uSkyAmbient, skyR, skyG, skyB)
        GLES30.glUniform3f(uGroundAmbient, gndR, gndG, gndB)
        GLES30.glUniform3f(uFogColor, fogR, fogG, fogB)
        GLES30.glUniform1f(uWarmLightStrength, warmStrength * candleFlicker)

        // Point Light 0: Overhead warm glass pendants above the oak dining table
        GLES30.glUniform3f(uPointPos0, -0.15f, 2.02f, 0.66f)
        GLES30.glUniform3f(uPointColor0, 1.35f, 0.98f, 0.56f)

        // Point Light 1: Under-shelf / Under-hood architectural warm task light over back counter
        GLES30.glUniform3f(uPointPos1, 1.48f, 1.98f, -2.55f)
        GLES30.glUniform3f(uPointColor1, 1.25f, 0.92f, 0.54f)

        // Point Light 2: Dynamic interactive light (brightens active stove flame, fridge glow, or spotlight)
        val focusIntensity = when {
            curDimFactor > 0.05f -> 1.35f * curDimFactor
            engine.stoveLit -> 1.15f
            engine.doorOpen -> 0.85f
            else -> 0.45f
        }
        val p2Pos = when {
            curDimFactor > 0.05f -> Vec3(curFocusX, curFocusY + 0.55f, curFocusZ + 0.45f)
            engine.stoveLit -> Vec3(0.65f, 1.15f, -2.42f)
            engine.doorOpen -> Vec3(-3.45f, 1.35f, 1.15f)
            else -> Vec3(2.95f, 1.45f, -0.35f)
        }
        val p2Col = when {
            engine.stoveLit && curDimFactor <= 0.05f -> Vec3(1.1f, 0.65f, 0.25f)
            else -> Vec3(1.05f, 0.85f, 0.58f)
        }
        GLES30.glUniform3f(uPointPos2, p2Pos.x, p2Pos.y, p2Pos.z)
        GLES30.glUniform3f(uPointColor2, p2Col.x * focusIntensity, p2Col.y * focusIntensity, p2Col.z * focusIntensity)

        GLES30.glUniform1f(uDimFactor, curDimFactor)
        GLES30.glUniform3f(uFocusPos, curFocusX, curFocusY, curFocusZ)
        GLES30.glUniform1f(uFocusRadius, 1.38f)
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
}
