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
 * Real-time 60fps OpenGL ES 3.0 Renderer for all 10 rooms of LociLingo's Modern Architectural
 * Loft House. Handles responsive portrait & tablet overview framing, Spotlight Hint auto-framing
 * (never getting stuck off-screen on corner fixtures like la taza), intimate close-ups,
 * 3D ray-cast fixture picking, and live 3D-to-2D waypoint pin projection.
 */
class LoftSceneRenderer(
    private val engine: KitchenGameEngine,
    private val onProjectedPinsUpdated: (List<ProjectedPin>) -> Unit
) : GLSurfaceView.Renderer {

    private var program = 0
    private var drawContext: LoftDrawContext? = null
    private var kitchenGeometry: LoftKitchenGeometry? = null
    private var roomBuildersPart1: LoftRoomBuilders? = null
    private var roomBuildersPart2: LoftRoomBuildersPart2? = null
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
    @Volatile
    private var viewportAspect = 1f

    // Active room & camera target tracking
    @Volatile
    private var currentRoomId: Int = 1
    @Volatile
    private var isOverviewMode: Boolean = true
    private var lastCameraGoalKey: String = ""

    private var targetPose: CameraPose = LoftSceneLayout.heroOverviewPose
    private var curTargetX = targetPose.target.x
    private var curTargetY = targetPose.target.y
    private var curTargetZ = targetPose.target.z
    private var curYaw = targetPose.yawDeg
    private var curPitch = targetPose.pitchDeg
    private var curDist = targetPose.distance

    // User manual orbit / zoom offsets
    @Volatile
    var userYawOffset = 0f
        private set
    @Volatile
    var userPitchOffset = 0f
        private set
    @Volatile
    var userZoomScale = 1f
        private set

    // Spotlight & Dimming targets (Recall / Find It Spotlight Hint)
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
        roomId: Int,
        atmosphere: RoomAtmosphere,
        focusLocusId: Int?,
        spotlightId: Int?,
        isSpotlightFraming: Boolean,
        dimAroundSpotlight: Boolean
    ) {
        currentRoomId = roomId
        engine.activeRoomId = roomId
        engine.targetAtmosphere = atmosphere
        spotlightLocusId = spotlightId
        dimSceneTarget = dimAroundSpotlight && spotlightId != null

        val goalKey = "$roomId|${focusLocusId ?: -1}|${if (isSpotlightFraming) (spotlightId ?: -1) else -1}"
        if (goalKey != lastCameraGoalKey) {
            lastCameraGoalKey = goalKey
            val nextPose = when {
                focusLocusId != null -> LoftSceneLayout.get(focusLocusId)?.closeUpPose ?: LoftSceneLayout.heroOverviewPose
                isSpotlightFraming && spotlightId != null -> LoftSceneLayout.spotlightFramingPose(roomId, spotlightId)
                else -> LoftSceneLayout.heroOverviewPose
            }
            isOverviewMode = (focusLocusId == null && !(isSpotlightFraming && spotlightId != null))
            targetPose = nextPose
            // Reset user manual orbit/zoom only when the camera goal changes so users can freely orbit afterward
            userYawOffset = 0f
            userPitchOffset = 0f
            userZoomScale = 1f
        }
    }

    fun applyUserOrbit(deltaYawDeg: Float, deltaPitchDeg: Float) {
        userYawOffset = (userYawOffset + deltaYawDeg).coerceIn(-68f, 68f)
        userPitchOffset = (userPitchOffset + deltaPitchDeg).coerceIn(-14f, 28f)
    }

    fun applyUserZoom(zoomFactor: Float) {
        userZoomScale = (userZoomScale / zoomFactor).coerceIn(0.48f, 1.45f)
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
     * Thread-safe 3D ray-cast against the current room's 10 architectural landmark AABBs.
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

        val landmarks = LoftSceneLayout.landmarksForRoom(currentRoomId)
        var bestId: Int? = null
        var bestDist = Float.MAX_VALUE
        for (lm in landmarks) {
            val hitT = lm.hitBox.intersectRay(origin, dir)
            if (hitT != null) {
                val biased = hitT + lm.pickBias
                if (biased < bestDist) {
                    bestDist = biased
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

        val ctx = LoftDrawContext(
            box = LoftMeshBuilder.createUnitBox(),
            cylinder = LoftMeshBuilder.createCylinder(18),
            cone = LoftMeshBuilder.createCone(14),
            sphere = LoftMeshBuilder.createSphere(10, 16, halfOnly = false),
            hemisphere = LoftMeshBuilder.createSphere(10, 16, halfOnly = true),
            torus = LoftMeshBuilder.createTorus(0.50f, 0.11f, 22, 10)
        )
        ctx.bindUniforms(program)
        drawContext = ctx
        kitchenGeometry = LoftKitchenGeometry(ctx)
        roomBuildersPart1 = LoftRoomBuilders(ctx)
        roomBuildersPart2 = LoftRoomBuildersPart2(ctx)

        particles3D.initGl()
        lastFrameNanos = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        GLES30.glViewport(0, 0, w, h)
        val aspect = w.toFloat() / h.toFloat()
        viewportAspect = aspect
        // Generous portrait FOV so far-left (#1) through far-right (#10) fit comfortably on phones
        val fov = when {
            aspect < 0.65f -> 53f
            aspect < 0.80f -> 48f
            else -> 42f
        }
        synchronized(matrixLock) {
            viewportWidth = w
            viewportHeight = h
            Matrix.perspectiveM(projectionMatrix, 0, fov, aspect, 0.15f, 48f)
        }
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val rawDt = if (lastFrameNanos == 0L) 0.016f else (now - lastFrameNanos) / 1_000_000_000f
        lastFrameNanos = now
        val dt = rawDt.coerceIn(0.001f, 0.05f)

        engine.step(dt)
        particles3D.step(dt, engine)

        // Automatically pull back slightly in overview mode on tall portrait phones so all 10 fixtures remain visible
        val portraitOverviewScale = if (isOverviewMode && viewportAspect < 0.72f) {
            1f + (0.72f - viewportAspect) * 1.05f
        } else {
            1f
        }

        val camLerp = (dt * 6.2f).coerceAtMost(1f)
        val desiredYaw = (targetPose.yawDeg + userYawOffset).coerceIn(-68f, 78f)
        val desiredPitch = (targetPose.pitchDeg + userPitchOffset).coerceIn(6f, 52f)
        val desiredDist = (targetPose.distance * portraitOverviewScale * userZoomScale).coerceIn(1.55f, 12.2f)

        curTargetX += (targetPose.target.x - curTargetX) * camLerp
        curTargetY += (targetPose.target.y - curTargetY) * camLerp
        curTargetZ += (targetPose.target.z - curTargetZ) * camLerp
        curYaw += (desiredYaw - curYaw) * camLerp
        curPitch += (desiredPitch - curPitch) * camLerp
        curDist += (desiredDist - curDist) * camLerp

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

        val g = engine.goldenBlend
        val dusk = engine.duskBlend
        val isOutdoor = currentRoomId == 9
        val bgR = if (isOutdoor) lerp(lerp(0.18f, 0.28f, g), 0.04f, dusk) else lerp(lerp(0.07f, 0.09f, g), 0.04f, dusk)
        val bgG = if (isOutdoor) lerp(lerp(0.24f, 0.18f, g), 0.05f, dusk) else lerp(lerp(0.08f, 0.07f, g), 0.05f, dusk)
        val bgB = if (isOutdoor) lerp(lerp(0.32f, 0.14f, g), 0.10f, dusk) else lerp(lerp(0.10f, 0.06f, g), 0.08f, dusk)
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

        val kGeom = kitchenGeometry ?: return
        val rPart1 = roomBuildersPart1 ?: return
        val rPart2 = roomBuildersPart2 ?: return
        if (program == 0) return

        GLES30.glUseProgram(program)
        bindLightingUniforms(eye, bgR, bgG, bgB)

        val roomId = currentRoomId
        when (roomId) {
            1 -> {
                kGeom.drawOpaqueScene(localVp, engine)
                kGeom.drawTranslucentScene(localVp, engine)
            }
            in 2..5 -> {
                rPart1.drawOpaqueRoom(roomId, localVp, engine)
                rPart1.drawTranslucentRoom(roomId, localVp, engine)
            }
            else -> {
                rPart2.drawOpaqueRoom(roomId, localVp, engine)
                rPart2.drawTranslucentRoom(roomId, localVp, engine)
            }
        }

        particles3D.draw(localVp, h)

        val landmarks = LoftSceneLayout.landmarksForRoom(roomId)
        val projected = ArrayList<ProjectedPin>(landmarks.size)
        for (lm in landmarks) {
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

        val sunDirX = lerp(lerp(-0.45f, -0.78f, g), -0.35f, d)
        val sunDirY = lerp(lerp(0.76f, 0.34f, g), 0.65f, d)
        val sunDirZ = lerp(lerp(0.42f, 0.52f, g), 0.58f, d)

        val sunBoost = if (currentRoomId == 9) 1.25f else 1.0f
        val sunR = lerp(lerp(1.18f, 1.38f, g), 0.24f, d) * sunBoost
        val sunG = lerp(lerp(1.15f, 0.84f, g), 0.32f, d) * sunBoost
        val sunB = lerp(lerp(1.06f, 0.46f, g), 0.55f, d) * sunBoost

        val skyR = lerp(lerp(0.42f, 0.48f, g), 0.14f, d)
        val skyG = lerp(lerp(0.48f, 0.36f, g), 0.18f, d)
        val skyB = lerp(lerp(0.58f, 0.28f, g), 0.30f, d)

        val gndR = lerp(lerp(0.20f, 0.24f, g), 0.08f, d)
        val gndG = lerp(lerp(0.18f, 0.17f, g), 0.07f, d)
        val gndB = lerp(lerp(0.16f, 0.12f, g), 0.08f, d)

        val warmStrength = lerp(lerp(0.72f, 0.94f, g), 1.72f, d)
        val candleFlicker = 1f + sin(engine.elapsedSeconds * 7.5f) * 0.03f * d

        GLES30.glUniform1f(uTime, engine.elapsedSeconds)
        GLES30.glUniform3f(uCameraPos, eye.x, eye.y, eye.z)
        GLES30.glUniform3f(uSunDir, sunDirX, sunDirY, sunDirZ)
        GLES30.glUniform3f(uSunColor, sunR, sunG, sunB)
        GLES30.glUniform3f(uSkyAmbient, skyR, skyG, skyB)
        GLES30.glUniform3f(uGroundAmbient, gndR, gndG, gndB)
        GLES30.glUniform3f(uFogColor, fogR, fogG, fogB)
        GLES30.glUniform1f(uWarmLightStrength, warmStrength * candleFlicker)

        // Point Light 0: Overhead warm center pendant
        GLES30.glUniform3f(uPointPos0, -0.15f, 2.25f, 0.45f)
        GLES30.glUniform3f(uPointColor0, 1.35f, 0.98f, 0.56f)

        // Point Light 1: Back architectural wash light
        GLES30.glUniform3f(uPointPos1, 1.48f, 2.05f, -2.45f)
        GLES30.glUniform3f(uPointColor1, 1.25f, 0.92f, 0.54f)

        // Point Light 2: Dynamic interactive light or Spotlight highlight
        val focusIntensity = when {
            curDimFactor > 0.05f -> 1.45f * curDimFactor
            currentRoomId == 1 && engine.stoveLit -> 1.15f
            currentRoomId == 1 && engine.doorOpen -> 0.85f
            currentRoomId == 3 && engine.slotAnim[0] > 0.2f -> 1.25f
            else -> 0.55f
        }
        val p2Pos = when {
            curDimFactor > 0.05f -> Vec3(curFocusX, curFocusY + 0.65f, curFocusZ + 0.55f)
            currentRoomId == 1 && engine.stoveLit -> Vec3(0.65f, 1.15f, -2.42f)
            currentRoomId == 1 && engine.doorOpen -> Vec3(-3.45f, 1.35f, 1.15f)
            currentRoomId == 3 -> Vec3(-3.20f, 0.95f, 0.55f)
            else -> Vec3(2.85f, 1.55f, -0.35f)
        }
        val p2Col = when {
            (currentRoomId == 1 && engine.stoveLit || currentRoomId == 3) && curDimFactor <= 0.05f ->
                Vec3(1.1f, 0.65f, 0.25f)
            else -> Vec3(1.08f, 0.88f, 0.60f)
        }
        GLES30.glUniform3f(uPointPos2, p2Pos.x, p2Pos.y, p2Pos.z)
        GLES30.glUniform3f(uPointColor2, p2Col.x * focusIntensity, p2Col.y * focusIntensity, p2Col.z * focusIntensity)

        GLES30.glUniform1f(uDimFactor, curDimFactor)
        GLES30.glUniform3f(uFocusPos, curFocusX, curFocusY, curFocusZ)
        GLES30.glUniform1f(uFocusRadius, 1.55f)
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
}
