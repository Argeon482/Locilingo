package com.example.gl3d

import android.os.Handler
import android.os.Looper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.KitchenGameEngine
import com.example.LocusItem
import com.example.LocusProgress
import com.example.NounGender
import com.example.PalaceMode
import com.example.R
import com.example.RoomAtmosphere
import com.example.SrsScheduler
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.LocalLociGenderColors
import com.example.ui.theme.ObsidianPin
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Full-bleed interactive OpenGL ES 3.0 3D Modern Architectural Loft viewport with smooth
 * orbital drag/pinch controls, 3D ray-cast fixture picking, and live 3D-projected SM-2 pins.
 */
@Composable
fun Loft3DViewport(
    roomId: Int,
    loci: List<LocusItem>,
    progressMap: Map<Int, LocusProgress>,
    engine: KitchenGameEngine,
    atmosphere: RoomAtmosphere,
    mode: PalaceMode,
    selectedExploreLocusId: Int?,
    activeWalkLocusId: Int?,
    isWalkCompleted: Boolean,
    findItSpotlightLocusId: Int?,
    showExplorePins: Boolean,
    onFurnitureTapped: (Int) -> Unit,
    onPinTapped: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    var projectedPins by remember { mutableStateOf<List<ProjectedPin>>(emptyList()) }
    // Plain thread-safe holder for GL-thread diffing (never mutate Compose state off the main thread!)
    val lastPublishedPinsRef = remember { java.util.concurrent.atomic.AtomicReference<List<ProjectedPin>>(emptyList()) }
    var userCameraModified by remember { mutableStateOf(false) }

    val renderer = remember(engine) {
        LoftSceneRenderer(
            engine = engine,
            onProjectedPinsUpdated = { nextPins ->
                val prev = lastPublishedPinsRef.get()
                val changed = nextPins.size != prev.size ||
                    nextPins.indices.any { idx ->
                        val a = nextPins[idx]
                        val b = prev[idx]
                        a.locusId != b.locusId ||
                            abs(a.screenX - b.screenX) > 0.75f ||
                            abs(a.screenY - b.screenY) > 0.75f
                    }
                if (changed) {
                    lastPublishedPinsRef.set(nextPins)
                    mainHandler.post { projectedPins = nextPins }
                }
            }
        )
    }

    // Determine active 3D camera focus pose and architectural spotlight target
    val cameraFocusLocusId = when (mode) {
        PalaceMode.EXPLORE -> selectedExploreLocusId
        PalaceMode.WALK_RECALL -> if (!isWalkCompleted) activeWalkLocusId else null
        PalaceMode.FIND_IT -> null
    }
    val spotlightLocusId = when {
        mode == PalaceMode.WALK_RECALL && !isWalkCompleted -> activeWalkLocusId
        mode == PalaceMode.FIND_IT -> findItSpotlightLocusId
        else -> null
    }
    val isSpotlightFraming = mode == PalaceMode.FIND_IT && findItSpotlightLocusId != null
    val dimAroundSpotlight = spotlightLocusId != null

    LaunchedEffect(roomId, atmosphere, cameraFocusLocusId, spotlightLocusId, isSpotlightFraming, dimAroundSpotlight) {
        renderer.updateSceneTarget(
            roomId = roomId,
            atmosphere = atmosphere,
            focusLocusId = cameraFocusLocusId,
            spotlightId = spotlightLocusId,
            isSpotlightFraming = isSpotlightFraming,
            dimAroundSpotlight = dimAroundSpotlight
        )
        userCameraModified = false
    }

    var glTextureViewRef by remember { mutableStateOf<LoftGLTextureView?>(null) }

    DisposableEffect(lifecycleOwner, glTextureViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glTextureViewRef?.onHostResume()
                Lifecycle.Event.ON_PAUSE -> glTextureViewRef?.onHostPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "loft_pin_pulse")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "loft_pulse_ring"
    )
    val dueBreath by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "loft_due_breath"
    )

    val lociById = remember(loci) { loci.associateBy { it.id } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Real-time OpenGL ES 3.0 3D Loft Kitchen TextureView (zero SurfaceSyncGroup stalls)
        AndroidView(
            factory = { context ->
                LoftGLTextureView(context, renderer).also {
                    glTextureViewRef = it
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Transparent 3D Orbit, Pinch-Zoom, and Ray-Cast Tap gesture layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(renderer) {
                    detectTapGestures { tapOffset ->
                        renderer.pickLandmarkAt(tapOffset.x, tapOffset.y)?.let { hitLocusId ->
                            onFurnitureTapped(hitLocusId)
                        }
                    }
                }
                .pointerInput(renderer) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        if (abs(pan.x) > 0.2f || abs(pan.y) > 0.2f) {
                            renderer.applyUserOrbit(
                                deltaYawDeg = -pan.x * 0.22f,
                                deltaPitchDeg = pan.y * 0.16f
                            )
                        }
                        if (abs(zoom - 1f) > 0.002f) {
                            renderer.applyUserZoom(zoom)
                        }
                        userCameraModified = renderer.isUserCameraModified()
                    }
                }
        )

        // Live 3D-Projected Waypoint Pins with hairline SM-2 strength arcs
        val shouldRenderPins = when (mode) {
            PalaceMode.FIND_IT -> false
            PalaceMode.EXPLORE -> showExplorePins && selectedExploreLocusId == null
            PalaceMode.WALK_RECALL -> !isWalkCompleted
        }

        val pinTouchPx = with(density) { 48.dp.toPx() }

        if (shouldRenderPins) {
            val nowMs = System.currentTimeMillis()
            val sortedPins = remember(projectedPins) { projectedPins.sortedByDescending { it.depth } }

            sortedPins.forEach { proj ->
                if (!proj.isVisible) return@forEach
                val locus = lociById[proj.locusId] ?: return@forEach
                val progress = progressMap[locus.id]
                val strength = SrsScheduler.memoryStrength(progress, nowMs)
                val isOverdue = SrsScheduler.isOverdueLearned(progress, nowMs)
                val isActivePin = mode == PalaceMode.WALK_RECALL && !isWalkCompleted && locus.id == activeWalkLocusId
                val isDimmedPin = mode == PalaceMode.WALK_RECALL && !isWalkCompleted && !isActivePin

                Loft3DWaypointPin(
                    locus = locus,
                    memoryStrength = strength,
                    isOverdueLearned = isOverdue,
                    dueBreathAlpha = dueBreath,
                    pulseProgress = pulseProgress,
                    isActiveWalkPin = isActivePin,
                    isDimmed = isDimmedPin,
                    enabled = mode == PalaceMode.EXPLORE || isActivePin,
                    onClick = { onPinTapped(locus.id) },
                    modifier = Modifier.offset {
                        IntOffset(
                            x = (proj.screenX - pinTouchPx / 2f).roundToInt(),
                            y = (proj.screenY - pinTouchPx / 2f).roundToInt()
                        )
                    }
                )
            }
        }

        // Clickable pulsing brass beacon ring in Find It mode when Spotlight Hint is active
        if (mode == PalaceMode.FIND_IT && findItSpotlightLocusId != null) {
            val spotlightProj = projectedPins.find { it.locusId == findItSpotlightLocusId && it.isVisible }
            if (spotlightProj != null) {
                val beaconSizePx = with(density) { 64.dp.toPx() }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (spotlightProj.screenX - beaconSizePx / 2f).roundToInt(),
                                y = (spotlightProj.screenY - beaconSizePx / 2f).roundToInt()
                            )
                        }
                        .size(64.dp)
                        .clip(CircleShape)
                        .semantics {
                            contentDescription = "Spotlighted fixture"
                        }
                        .testTag("find_it_spotlight_target")
                        .clickable { onFurnitureTapped(findItSpotlightLocusId) }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val expandingRadius = size.minDimension * (0.24f + pulseProgress * 0.25f)
                        drawCircle(
                            color = Color(0xFFE5B558).copy(alpha = (1f - pulseProgress) * 0.85f),
                            radius = expandingRadius,
                            style = Stroke(width = 2.4.dp.toPx())
                        )
                        drawCircle(
                            color = Color(0xFFF6D98B).copy(alpha = 0.85f),
                            radius = size.minDimension * 0.24f,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            color = Color(0xFFE5B558).copy(alpha = 0.22f),
                            radius = size.minDimension * 0.22f
                        )
                    }
                }
            }
        }

        // Subtle Frosted-Slate Reset Camera Pill when user orbits or zooms away
        AnimatedVisibility(
            visible = userCameraModified && selectedExploreLocusId == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 14.dp)
        ) {
            Surface(
                onClick = {
                    renderer.resetUserCamera()
                    userCameraModified = false
                },
                shape = RoundedCornerShape(50),
                color = ObsidianPin.copy(alpha = 0.84f),
                border = BorderStroke(1.dp, GlassBorderLight),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("reset_view_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CenterFocusStrong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.reset_view),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun Loft3DWaypointPin(
    locus: LocusItem,
    memoryStrength: Float,
    isOverdueLearned: Boolean,
    dueBreathAlpha: Float,
    pulseProgress: Float,
    isActiveWalkPin: Boolean,
    isDimmed: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val genderColors = LocalLociGenderColors.current
    val genderAccent = if (locus.gender == NounGender.MASCULINE) {
        genderColors.masculineAccent
    } else {
        genderColors.feminineAccent
    }
    val strengthColor = when {
        isOverdueLearned -> genderColors.streakAccent
        memoryStrength >= 0.72f -> genderColors.masteredAccent
        memoryStrength > 0f -> Color(0xFFE0B052)
        else -> Color(0x45FFFFFF)
    }

    val pinAlpha = if (isDimmed) 0.22f else 1f
    val discSize = if (isActiveWalkPin) 34.dp else 28.dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .graphicsLayer { alpha = pinAlpha }
            .semantics {
                contentDescription = "Pin ${locus.roomOrder}: ${locus.landmark}"
            }
            .testTag("locus_pin_${locus.id}")
            .then(
                if (enabled) {
                    Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
    ) {
        Canvas(modifier = Modifier.size(discSize + 14.dp)) {
            val strokePx = 2.2.dp.toPx()
            val arcInset = strokePx / 2f + 3.dp.toPx()
            val arcSize = Size(size.width - arcInset * 2f, size.height - arcInset * 2f)

            // Active Walk pulsing architectural brass beacon ring
            if (isActiveWalkPin) {
                val r = size.minDimension * (0.36f + pulseProgress * 0.24f)
                drawCircle(
                    color = Color(0xFFE0B052).copy(alpha = (1f - pulseProgress) * 0.75f),
                    radius = r,
                    style = Stroke(width = 1.6.dp.toPx())
                )
            } else if (isOverdueLearned && !isDimmed) {
                drawCircle(
                    color = Color(0xFFE0B052).copy(alpha = dueBreathAlpha * 0.45f),
                    radius = size.minDimension * 0.48f,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            // Hairline track
            drawArc(
                color = Color(0x36FFFFFF),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(arcInset, arcInset),
                size = arcSize,
                style = Stroke(width = strokePx)
            )

            // SM-2 Memory Strength sweep arc
            if (memoryStrength > 0.02f) {
                drawArc(
                    color = strengthColor,
                    startAngle = -90f,
                    sweepAngle = 360f * memoryStrength.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = Offset(arcInset, arcInset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        // Smoked-slate enamel disc with architectural gender rim
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(discSize)
                .shadow(elevation = if (isActiveWalkPin) 10.dp else 5.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(if (isActiveWalkPin) genderAccent else ObsidianPin.copy(alpha = 0.88f))
                .border(
                    width = if (isActiveWalkPin) 2.dp else 1.5.dp,
                    color = if (isActiveWalkPin) Color(0xFFF6E6C6) else genderAccent,
                    shape = CircleShape
                )
        ) {
            Text(
                text = locus.roomOrder.toString(),
                color = Color(0xFFF5F2EC),
                fontSize = if (isActiveWalkPin) 14.sp else 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
