package com.example

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalLociGenderColors
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun KitchenCanvas(
    loci: List<LocusItem>,
    progressMap: Map<Int, LocusProgress>,
    engine: KitchenGameEngine,
    mode: PalaceMode,
    activeWalkLocusId: Int?,
    isWalkCompleted: Boolean,
    visibleMemoryAidIds: Set<Int>,
    showExploreVisualAids: Boolean,
    onToggleExploreVisualAids: () -> Unit,
    onFurnitureTapped: (Int) -> Unit,
    onPinTapped: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val backdropBitmap = ImageBitmap.imageResource(id = R.drawable.img_sunlit_kitchen_backdrop_1797702241592)

    // 60fps real-time simulation loop updating spring physics and particle emitters
    LaunchedEffect(engine) {
        var lastFrameNanos = 0L
        while (isActive) {
            withFrameNanos { now ->
                if (lastFrameNanos != 0L) {
                    val dt = (now - lastFrameNanos) / 1_000_000_000f
                    engine.step(dt)
                }
                lastFrameNanos = now
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF472C1A),
                        Color(0xFF6B4226)
                    )
                )
            )
    ) {
        val viewportWidthPx = with(density) { maxWidth.toPx() }
        val viewportHeightPx = with(density) { maxHeight.toPx() }

        // Compute centered kitchen stage rect preserving natural storybook proportions
        val paddingPx = with(density) { 4.dp.toPx() }
        val availW = (viewportWidthPx - paddingPx * 2f).coerceAtLeast(1f)
        val availH = (viewportHeightPx - paddingPx * 2f).coerceAtLeast(1f)
        val roomAspect = 1.02f
        val roomWidth: Float
        val roomHeight: Float
        if (availW / availH > roomAspect) {
            roomHeight = availH
            roomWidth = roomHeight * roomAspect
        } else {
            roomWidth = availW
            roomHeight = roomWidth / roomAspect
        }
        val roomRect = Rect(
            offset = Offset(
                x = (viewportWidthPx - roomWidth) / 2f,
                y = (viewportHeightPx - roomHeight) / 2f
            ),
            size = Size(roomWidth, roomHeight)
        )

        val scaleAnim = remember { Animatable(1f) }
        val offsetXAnim = remember { Animatable(0f) }
        val offsetYAnim = remember { Animatable(0f) }

        var userTransformed by remember { mutableStateOf(false) }

        fun clampOffset(x: Float, y: Float, scale: Float): Offset {
            val maxPanX = (viewportWidthPx * (scale - 1f) / 2f) + roomWidth * 0.16f * scale
            val maxPanY = (viewportHeightPx * (scale - 1f) / 2f) + roomHeight * 0.16f * scale
            return Offset(
                x = x.coerceIn(-maxPanX, maxPanX),
                y = y.coerceIn(-maxPanY, maxPanY)
            )
        }

        // Smooth camera pan & gentle zoom toward active pin in Walk & Recall mode
        LaunchedEffect(mode, activeWalkLocusId, isWalkCompleted, viewportWidthPx, viewportHeightPx) {
            if (mode == PalaceMode.WALK_RECALL && !isWalkCompleted && activeWalkLocusId != null) {
                val targetLocus = loci.find { it.id == activeWalkLocusId }
                if (targetLocus != null) {
                    val targetScale = 1.38f
                    val pinBaseX = roomRect.left + targetLocus.normalizedX * roomRect.width
                    val pinBaseY = roomRect.top + targetLocus.normalizedY * roomRect.height
                    val centerX = viewportWidthPx / 2f
                    val centerY = viewportHeightPx / 2f
                    val desiredOffset = clampOffset(
                        x = (centerX - pinBaseX) * targetScale,
                        y = (centerY - pinBaseY) * targetScale,
                        scale = targetScale
                    )
                    launch {
                        scaleAnim.animateTo(
                            targetScale,
                            animationSpec = spring(stiffness = Spring.StiffnessLow)
                        )
                    }
                    launch {
                        offsetXAnim.animateTo(
                            desiredOffset.x,
                            animationSpec = spring(stiffness = Spring.StiffnessLow)
                        )
                    }
                    launch {
                        offsetYAnim.animateTo(
                            desiredOffset.y,
                            animationSpec = spring(stiffness = Spring.StiffnessLow)
                        )
                    }
                    userTransformed = false
                }
            } else {
                launch {
                    scaleAnim.animateTo(1f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                }
                launch {
                    offsetXAnim.animateTo(0f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                }
                launch {
                    offsetYAnim.animateTo(0f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                }
                userTransformed = false
            }
        }

        val currentScale = scaleAnim.value
        val currentOffsetX = offsetXAnim.value
        val currentOffsetY = offsetYAnim.value

        val infiniteTransition = rememberInfiniteTransition(label = "pin_pulse")
        val pulseProgress by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pulse_ring"
        )
        val idleGlow by infiniteTransition.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "idle_glow"
        )

        val isSpotlightActive = mode == PalaceMode.WALK_RECALL && !isWalkCompleted && activeWalkLocusId != null
        val activeLocus = remember(loci, activeWalkLocusId) {
            loci.find { it.id == activeWalkLocusId }
        }

        // Combined pinch/pan + direct furniture tap hit-test layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(viewportWidthPx, viewportHeightPx, roomRect) {
                    detectTapGestures { tapOffset ->
                        val scale = scaleAnim.value
                        val ox = offsetXAnim.value
                        val oy = offsetYAnim.value
                        val baseX = (tapOffset.x - viewportWidthPx / 2f - ox) / scale + viewportWidthPx / 2f
                        val baseY = (tapOffset.y - viewportHeightPx / 2f - oy) / scale + viewportHeightPx / 2f
                        val nx = (baseX - roomRect.left) / roomRect.width
                        val ny = (baseY - roomRect.top) / roomRect.height
                        if (nx in 0f..1f && ny in 0f..1f) {
                            engine.hitTestFurniture(nx, ny)?.let { hitLocusId ->
                                onFurnitureTapped(hitLocusId)
                            }
                        }
                    }
                }
                .pointerInput(viewportWidthPx, viewportHeightPx) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (scaleAnim.value * zoom).coerceIn(1f, 2.5f)
                        val clamped = clampOffset(
                            x = offsetXAnim.value + pan.x,
                            y = offsetYAnim.value + pan.y,
                            scale = nextScale
                        )
                        userTransformed = nextScale > 1.03f ||
                            kotlin.math.abs(clamped.x) > 12f ||
                            kotlin.math.abs(clamped.y) > 12f
                        coroutineScope.launch {
                            scaleAnim.snapTo(nextScale)
                            offsetXAnim.snapTo(clamped.x)
                            offsetYAnim.snapTo(clamped.y)
                        }
                    }
                }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = currentScale
                        scaleY = currentScale
                        translationX = currentOffsetX
                        translationY = currentOffsetY
                    }
            ) {
                // Subscribe Canvas draw phase cleanly to 60fps simulation tick
                val tick = engine.frameTick
                if (tick >= 0L) {
                    drawSunlitKitchenRoom(
                        room = roomRect,
                        backdrop = backdropBitmap,
                        loci = loci,
                        engine = engine,
                        showMemoryTrail = mode == PalaceMode.WALK_RECALL,
                        visibleMemoryAidIds = visibleMemoryAidIds
                    )
                }
            }

            // Dimming overlay with soft warm spotlight cutout in Walk & Recall mode
            if (isSpotlightActive && activeLocus != null) {
                val pinBaseX = roomRect.left + activeLocus.normalizedX * roomRect.width
                val pinBaseY = roomRect.top + activeLocus.normalizedY * roomRect.height
                val screenPinX = (pinBaseX - viewportWidthPx / 2f) * currentScale +
                    viewportWidthPx / 2f + currentOffsetX
                val screenPinY = (pinBaseY - viewportHeightPx / 2f) * currentScale +
                    viewportHeightPx / 2f + currentOffsetY
                val spotlightRadius = min(roomWidth, roomHeight) * 0.22f * currentScale

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                ) {
                    drawRect(color = Color(0x9E19100B))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Black,
                                Color.Black.copy(alpha = 0.85f),
                                Color.Transparent
                            ),
                            center = Offset(screenPinX, screenPinY),
                            radius = spotlightRadius
                        ),
                        center = Offset(screenPinX, screenPinY),
                        radius = spotlightRadius,
                        blendMode = BlendMode.DstOut
                    )
                    val ringRadius = (26.dp.toPx() + pulseProgress * 34.dp.toPx())
                    val ringAlpha = (1f - pulseProgress) * 0.85f
                    drawCircle(
                        color = Color(0xFFFFD166).copy(alpha = ringAlpha),
                        radius = ringRadius,
                        center = Offset(screenPinX, screenPinY),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
                    )
                }
            }

            // Interactive numbered pins locked to normalized coordinates
            val pinTouchPx = with(density) { 48.dp.toPx() }
            loci.forEach { locus ->
                val pinBaseX = roomRect.left + locus.normalizedX * roomRect.width
                val pinBaseY = roomRect.top + locus.normalizedY * roomRect.height
                val screenX = (pinBaseX - viewportWidthPx / 2f) * currentScale +
                    viewportWidthPx / 2f + currentOffsetX
                val screenY = (pinBaseY - viewportHeightPx / 2f) * currentScale +
                    viewportHeightPx / 2f + currentOffsetY

                val isMastered = progressMap[locus.id]?.mastered == true
                val isActivePin = isSpotlightActive && locus.id == activeWalkLocusId
                val isDimmedPin = isSpotlightActive && !isActivePin

                LocusPinMarker(
                    locus = locus,
                    isMastered = isMastered,
                    isActiveWalkPin = isActivePin,
                    isDimmed = isDimmedPin,
                    glowScale = if (isActivePin) 1f + (1f - pulseProgress) * 0.12f else idleGlow,
                    enabled = mode == PalaceMode.EXPLORE || isActivePin,
                    onClick = { onPinTapped(locus.id) },
                    modifier = Modifier.offset {
                        IntOffset(
                            x = (screenX - pinTouchPx / 2f).roundToInt(),
                            y = (screenY - pinTouchPx / 2f).roundToInt()
                        )
                    }
                )
            }

            // Explore Mode floating Visual Aids toggle pill
            if (mode == PalaceMode.EXPLORE) {
                Surface(
                    onClick = onToggleExploreVisualAids,
                    shape = RoundedCornerShape(50),
                    color = if (showExploreVisualAids) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f)
                    } else {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                    },
                    tonalElevation = 4.dp,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("visual_aids_toggle_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = if (showExploreVisualAids) {
                                Icons.Rounded.AutoAwesome
                            } else {
                                Icons.Rounded.VisibilityOff
                            },
                            contentDescription = stringResource(
                                if (showExploreVisualAids) {
                                    R.string.visual_aids_on_cd
                                } else {
                                    R.string.visual_aids_off_cd
                                }
                            ),
                            tint = if (showExploreVisualAids) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.visual_aids_toggle),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (showExploreVisualAids) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            // Reset Zoom/Pan button when user transforms the room in Explore mode
            AnimatedVisibility(
                visible = mode == PalaceMode.EXPLORE && userTransformed,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
            ) {
                Surface(
                    onClick = {
                        userTransformed = false
                        coroutineScope.launch {
                            launch { scaleAnim.animateTo(1f, spring()) }
                            launch { offsetXAnim.animateTo(0f, spring()) }
                            launch { offsetYAnim.animateTo(0f, spring()) }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    tonalElevation = 4.dp,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("reset_view_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CenterFocusStrong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.reset_view),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LocusPinMarker(
    locus: LocusItem,
    isMastered: Boolean,
    isActiveWalkPin: Boolean,
    isDimmed: Boolean,
    glowScale: Float,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val genderColors = LocalLociGenderColors.current
    val baseAccent = when {
        isActiveWalkPin -> MaterialTheme.colorScheme.primary
        locus.gender == NounGender.MASCULINE -> genderColors.masculineAccent
        else -> genderColors.feminineAccent
    }

    val pinAlpha = if (isDimmed) 0.28f else 1f
    val visualSize = if (isActiveWalkPin) 38.dp else 30.dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .graphicsLayer { alpha = pinAlpha }
            .semantics {
                contentDescription = "Pin ${locus.id}: ${locus.landmark}"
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
        if (!isDimmed) {
            Box(
                modifier = Modifier
                    .size(visualSize + 10.dp)
                    .graphicsLayer {
                        scaleX = glowScale
                        scaleY = glowScale
                    }
                    .clip(CircleShape)
                    .background(
                        if (isActiveWalkPin) {
                            Color(0x66FFD166)
                        } else {
                            baseAccent.copy(alpha = 0.26f)
                        }
                    )
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(visualSize)
                .shadow(
                    elevation = if (isActiveWalkPin) 8.dp else 4.dp,
                    shape = CircleShape
                )
                .clip(CircleShape)
                .background(baseAccent)
                .border(
                    width = if (isActiveWalkPin) 2.5.dp else 2.dp,
                    color = if (isActiveWalkPin) Color(0xFFFFF3C4) else Color(0xFFFFFBF6),
                    shape = CircleShape
                )
        ) {
            Text(
                text = locus.id.toString(),
                color = Color.White,
                fontSize = if (isActiveWalkPin) 15.sp else 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (isMastered && !isDimmed) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-3).dp, y = 3.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(genderColors.masteredAccent)
                    .border(1.5.dp, Color.White, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}
