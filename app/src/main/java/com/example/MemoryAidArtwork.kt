package com.example

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws the contextual visual memory aid directly on top of its matching furniture
 * inside the 2D Sunlit Kitchen canvas.
 */
internal fun DrawScope.drawCanvasMemoryAid(
    locusId: Int,
    room: Rect,
    phase: Float
) {
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    when (locusId) {
        1 -> {
            // #1 Front Door (la puerta): Door swung ajar with heavy riveted brass ship's porthole
            val cx = ox + w * 0.145f
            val cy = oy + h * 0.71f
            drawBrassPorthole(
                center = Offset(cx, cy),
                radius = w * 0.044f,
                phase = phase
            )
        }

        2 -> {
            // #2 Wall Window (la ventana): Fresh vent air gusts & leaves blasting inward
            val wx = ox + w * 0.35f
            val wy = oy + h * 0.18f
            drawVentWindRibbons(
                origin = Offset(wx, wy),
                spanW = w * 0.17f,
                spanH = h * 0.12f,
                phase = phase
            )
        }

        3 -> {
            // #3 Refrigerator (el refrigerador): Icy frost crystals & vibrating hum waves
            drawFridgeIcyHum(
                topLeft = Offset(ox + w * 0.085f, oy + h * 0.19f),
                fridgeSize = Size(w * 0.145f, h * 0.295f),
                phase = phase
            )
        }

        4 -> {
            // #4 Gas Stove (la estufa): Giant stuffed pot overflowing over blazing flames
            drawStoveStuffedPotAid(
                center = Offset(ox + w * 0.58f, oy + h * 0.265f),
                scaleW = w * 0.12f,
                scaleH = h * 0.095f,
                phase = phase
            )
        }

        5 -> {
            // #5 Sink (el fregadero): Teetering dish stack, running stream, bubbles & scrub brush
            drawSinkScrubbingAid(
                center = Offset(ox + w * 0.80f, oy + h * 0.30f),
                scaleW = w * 0.13f,
                scaleH = h * 0.095f,
                phase = phase
            )
        }

        6 -> {
            // #6 Coffee Counter (la taza): Warm glowing palms cradling steaming bold mug
            drawMugWarmingPalmsAid(
                center = Offset(ox + w * 0.835f, oy + h * 0.555f),
                scaleW = w * 0.105f,
                scaleH = h * 0.085f,
                phase = phase
            )
        }

        7 -> {
            // #7 Dining Table (la mesa): Scattered mess-a golden crumbs & tilted bread slice
            drawTableMessyCrumbsAid(
                center = Offset(ox + w * 0.455f, oy + h * 0.625f),
                scaleW = w * 0.16f,
                scaleH = h * 0.08f
            )
        }

        8 -> {
            // #8 Wooden Chair (la silla): Cozy pillow + "see ya!" relaxing wave & unwind sparkles
            drawChairRelaxingAid(
                center = Offset(ox + w * 0.34f, oy + h * 0.72f),
                scaleW = w * 0.11f,
                scaleH = h * 0.11f,
                phase = phase
            )
        }

        9 -> {
            // #9 Fruit Bowl (el cuchillo): Sharp steel knife mid-flick slicing citrus with slash arc
            drawKnifeSlicingAid(
                center = Offset(ox + w * 0.545f, oy + h * 0.555f),
                scaleW = w * 0.125f,
                scaleH = h * 0.095f,
                phase = phase
            )
        }

        10 -> {
            // #10 Wall Shelf (el plato): Heavy ornate flat platter balancing high with gleaming glints
            drawShelfHeavyPlatterAid(
                center = Offset(ox + w * 0.68f, oy + h * 0.138f),
                scaleW = w * 0.15f,
                scaleH = h * 0.065f,
                phase = phase
            )
        }
    }
}

/**
 * Zoomed-in custom procedural visual memory aid illustration displayed inside the
 * Explore Bottom Sheet and Walk & Recall Memory Hint card.
 */
@Composable
fun LocusMemorySceneCard(
    locus: LocusItem,
    height: Dp = 132.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "memory_scene_anim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "memory_scene_phase"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics {
                contentDescription = "Visual memory aid for ${locus.landmark}: ${locus.memoryHook}"
            }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawZoomedMemoryVignette(locus.id, phase)
            }
        }
    }
}

private fun DrawScope.drawZoomedMemoryVignette(locusId: Int, phase: Float) {
    val w = size.width
    val h = size.height

    // Warm sunlit parchment vignette backdrop
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF6E4), Color(0xFFF3E2C8)),
            center = Offset(w * 0.5f, h * 0.45f),
            radius = w * 0.72f
        )
    )

    when (locusId) {
        1 -> {
            // Open wooden door with sunlit hallway behind it & a heavy brass porthole bolted through it
            val frameLeft = w * 0.24f
            val frameTop = h * 0.09f
            val frameW = w * 0.28f
            val frameH = h * 0.84f

            // Bright golden doorway opening behind swung door
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFE59E), Color(0xFFFFF5D1)),
                    startY = frameTop,
                    endY = frameTop + frameH
                ),
                topLeft = Offset(frameLeft, frameTop),
                size = Size(frameW, frameH)
            )
            // Floor light spill
            val spillPath = Path().apply {
                moveTo(frameLeft, frameTop + frameH)
                lineTo(frameLeft + frameW, frameTop + frameH)
                lineTo(frameLeft + frameW + w * 0.14f, h)
                lineTo(frameLeft - w * 0.06f, h)
                close()
            }
            drawPath(spillPath, Color(0x55FFE08A))

            // Door frame trim
            drawRect(
                color = Color(0xFF633B20),
                topLeft = Offset(frameLeft, frameTop),
                size = Size(frameW, frameH),
                style = Stroke(width = h * 0.045f)
            )

            // Oak door swung open toward the right at perspective angle
            val swingOffset = phase * w * 0.014f
            val doorPath = Path().apply {
                moveTo(frameLeft + frameW, frameTop)
                lineTo(frameLeft + frameW + w * 0.24f + swingOffset, frameTop + h * 0.08f)
                lineTo(frameLeft + frameW + w * 0.24f + swingOffset, frameTop + frameH - h * 0.05f)
                lineTo(frameLeft + frameW, frameTop + frameH)
                close()
            }
            drawPath(
                path = doorPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF9E6136), Color(0xFF7F4A25)),
                    startX = frameLeft + frameW,
                    endX = frameLeft + frameW + w * 0.26f
                )
            )
            drawPath(doorPath, Color(0xFF5A3319), style = Stroke(width = 3f))

            // Heavy riveted brass porthole centered right through the open door!
            val portCenter = Offset(frameLeft + frameW + w * 0.125f + swingOffset * 0.5f, h * 0.50f)
            drawBrassPorthole(
                center = portCenter,
                radius = h * 0.25f,
                phase = phase
            )
        }

        2 -> {
            // Open casement window + louvered vent & dynamic fresh air ribbons
            val wx = w * 0.27f
            val wy = h * 0.14f
            val ww = w * 0.28f
            val wh = h * 0.72f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF67C1F5), Color(0xFFBBE7FF), Color(0xFFFFF3CC))
                ),
                topLeft = Offset(wx, wy),
                size = Size(ww, wh),
                cornerRadius = CornerRadius(12f, 12f)
            )
            drawRoundRect(
                color = Color(0xFF8C5A34),
                topLeft = Offset(wx, wy),
                size = Size(ww, wh),
                cornerRadius = CornerRadius(12f, 12f),
                style = Stroke(width = 7f)
            )
            // Swung-open side shutters
            drawRoundRect(
                color = Color(0xFFA9744A),
                topLeft = Offset(wx - w * 0.08f, wy + h * 0.04f),
                size = Size(w * 0.07f, wh - h * 0.08f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Fresh wind gusts blasting right into the room
            drawVentWindRibbons(
                origin = Offset(wx + ww * 0.55f, h * 0.50f),
                spanW = w * 0.42f,
                spanH = h * 0.55f,
                phase = phase
            )
        }

        3 -> {
            // Mint fridge shivering with icy frost & blue acoustic hum rings
            val fx = w * 0.37f
            val fy = h * 0.14f
            val fw = w * 0.26f
            val fh = h * 0.74f
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFCDE5DC), Color(0xFF9AC2B5))),
                topLeft = Offset(fx, fy),
                size = Size(fw, fh),
                cornerRadius = CornerRadius(16f, 16f)
            )
            drawLine(
                color = Color(0xFF6D9387),
                start = Offset(fx, fy + fh * 0.36f),
                end = Offset(fx + fw, fy + fh * 0.36f),
                strokeWidth = 3f
            )
            drawFridgeIcyHum(
                topLeft = Offset(fx, fy),
                fridgeSize = Size(fw, fh),
                phase = phase
            )
        }

        4 -> {
            // Blazing gas burner + giant copper pot stuffed to overflowing
            drawRoundRect(
                color = Color(0xFF3A3532),
                topLeft = Offset(w * 0.22f, h * 0.72f),
                size = Size(w * 0.56f, h * 0.20f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawStoveStuffedPotAid(
                center = Offset(w * 0.50f, h * 0.52f),
                scaleW = w * 0.46f,
                scaleH = h * 0.62f,
                phase = phase
            )
        }

        5 -> {
            // Farmhouse stone sink overflowing with dishes, water stream & soap bubbles
            drawRoundRect(
                color = Color(0xFFE7E0D5),
                topLeft = Offset(w * 0.22f, h * 0.56f),
                size = Size(w * 0.56f, h * 0.34f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawSinkScrubbingAid(
                center = Offset(w * 0.50f, h * 0.48f),
                scaleW = w * 0.46f,
                scaleH = h * 0.64f,
                phase = phase
            )
        }

        6 -> {
            // Steaming bold coffee mug hugged by two warm glowing palms
            drawMugWarmingPalmsAid(
                center = Offset(w * 0.50f, h * 0.58f),
                scaleW = w * 0.46f,
                scaleH = h * 0.66f,
                phase = phase
            )
        }

        7 -> {
            // Honey-oak tabletop with a playful mess of crumbs & crusty toast
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFDDA873), Color(0xFFBC8049))),
                topLeft = Offset(w * 0.14f, h * 0.26f),
                size = Size(w * 0.72f, h * 0.54f),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawTableMessyCrumbsAid(
                center = Offset(w * 0.50f, h * 0.53f),
                scaleW = w * 0.56f,
                scaleH = h * 0.42f
            )
        }

        8 -> {
            // Cozy wooden chair with cushion & cheerful "see ya!" relaxing wave
            drawRoundRect(
                color = Color(0xFF945D34),
                topLeft = Offset(w * 0.30f, h * 0.24f),
                size = Size(w * 0.24f, h * 0.62f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            drawRoundRect(
                color = Color(0xFFC38654),
                topLeft = Offset(w * 0.28f, h * 0.56f),
                size = Size(w * 0.34f, h * 0.16f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawChairRelaxingAid(
                center = Offset(w * 0.54f, h * 0.48f),
                scaleW = w * 0.42f,
                scaleH = h * 0.62f,
                phase = phase
            )
        }

        9 -> {
            // Sharp steel knife mid-flick slicing a juicy orange right above the bowl
            drawKnifeSlicingAid(
                center = Offset(w * 0.50f, h * 0.52f),
                scaleW = w * 0.52f,
                scaleH = h * 0.66f,
                phase = phase
            )
        }

        10 -> {
            // Walnut shelf holding a heavy ornate flat platter with gleaming glints
            drawRoundRect(
                color = Color(0xFF8C5A34),
                topLeft = Offset(w * 0.16f, h * 0.68f),
                size = Size(w * 0.68f, h * 0.12f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawShelfHeavyPlatterAid(
                center = Offset(w * 0.50f, h * 0.48f),
                scaleW = w * 0.54f,
                scaleH = h * 0.48f,
                phase = phase
            )
        }
    }
}

internal fun DrawScope.drawBrassPorthole(
    center: Offset,
    radius: Float,
    phase: Float
) {
    // Soft shadow behind porthole ring
    drawCircle(
        color = Color(0x403D220F),
        radius = radius * 1.12f,
        center = Offset(center.x + radius * 0.08f, center.y + radius * 0.10f)
    )
    // Heavy outer brass rim
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFF2CC72), Color(0xFFC69032), Color(0xFF9C691B)),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        ),
        radius = radius,
        center = center
    )
    // Deep ocean glass porthole interior
    val glassR = radius * 0.68f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF6DD4FA), Color(0xFF2176B8), Color(0xFF103F6E)),
            center = Offset(center.x - glassR * 0.25f, center.y - glassR * 0.25f),
            radius = glassR * 1.3f
        ),
        radius = glassR,
        center = center
    )
    // Subtle wave inside porthole glass
    val waveY = center.y + glassR * 0.22f + sin(phase * PI.toFloat()) * glassR * 0.08f
    drawLine(
        color = Color(0x99E6F8FF),
        start = Offset(center.x - glassR * 0.65f, waveY),
        end = Offset(center.x + glassR * 0.65f, waveY),
        strokeWidth = radius * 0.08f,
        cap = StrokeCap.Round
    )
    // Glass diagonal shine
    drawLine(
        color = Color(0xAAFFFFFF),
        start = Offset(center.x - glassR * 0.45f, center.y - glassR * 0.15f),
        end = Offset(center.x - glassR * 0.10f, center.y - glassR * 0.50f),
        strokeWidth = radius * 0.10f,
        cap = StrokeCap.Round
    )
    // 6 heavy rivets around the brass ring
    val rivetRingR = radius * 0.84f
    for (i in 0 until 6) {
        val angle = (i * 60.0) * PI / 180.0
        val rx = center.x + (cos(angle) * rivetRingR).toFloat()
        val ry = center.y + (sin(angle) * rivetRingR).toFloat()
        drawCircle(
            color = Color(0xFF6E4712),
            radius = radius * 0.08f,
            center = Offset(rx, ry)
        )
        drawCircle(
            color = Color(0xFFFFE7A6),
            radius = radius * 0.04f,
            center = Offset(rx - radius * 0.02f, ry - radius * 0.02f)
        )
    }
}

private fun DrawScope.drawVentWindRibbons(
    origin: Offset,
    spanW: Float,
    spanH: Float,
    phase: Float
) {
    val drift = (phase - 0.5f) * spanW * 0.08f
    val ribbonColors = listOf(Color(0xD949B8F0), Color(0xCCFFFFFF), Color(0xCC2C95D6))
    for (i in 0..2) {
        val yOff = (i - 1) * spanH * 0.30f
        val startX = origin.x - spanW * 0.18f + drift
        val startY = origin.y + yOff
        val path = Path().apply {
            moveTo(startX, startY)
            cubicTo(
                startX + spanW * 0.35f, startY - spanH * 0.22f,
                startX + spanW * 0.62f, startY + spanH * 0.24f,
                startX + spanW * 0.92f, startY - spanH * 0.06f
            )
        }
        drawPath(
            path = path,
            color = ribbonColors[i],
            style = Stroke(width = (spanH * 0.075f).coerceAtLeast(3f), cap = StrokeCap.Round)
        )
        // Little spiral curl at tip of middle wind gust
        if (i == 1) {
            drawCircle(
                color = Color(0xCC58C4F5),
                radius = spanH * 0.08f,
                center = Offset(startX + spanW * 0.92f, startY - spanH * 0.12f),
                style = Stroke(width = (spanH * 0.055f).coerceAtLeast(2.5f))
            )
        }
    }
    // Two fluttering fresh green leaves carried by the breeze
    drawOval(
        color = Color(0xFF56A858),
        topLeft = Offset(origin.x + spanW * 0.42f + drift, origin.y - spanH * 0.28f),
        size = Size(spanW * 0.11f, spanH * 0.11f)
    )
    drawOval(
        color = Color(0xFF72BF62),
        topLeft = Offset(origin.x + spanW * 0.64f - drift, origin.y + spanH * 0.12f),
        size = Size(spanW * 0.09f, spanH * 0.09f)
    )
}

private fun DrawScope.drawFridgeIcyHum(
    topLeft: Offset,
    fridgeSize: Size,
    phase: Float
) {
    val w = fridgeSize.width
    val h = fridgeSize.height

    // Hanging glistening icicles along the top rim
    val icicleColor = Color(0xD9D4F5FF)
    for (i in 0..4) {
        val ix = topLeft.x + w * (0.14f + i * 0.18f)
        val ih = h * (if (i % 2 == 0) 0.11f else 0.075f)
        val icicle = Path().apply {
            moveTo(ix - w * 0.05f, topLeft.y)
            lineTo(ix + w * 0.05f, topLeft.y)
            lineTo(ix, topLeft.y + ih)
            close()
        }
        drawPath(icicle, icicleColor)
    }

    // Crisp 6-pointed frost snowflake badge
    val snowCenter = Offset(topLeft.x + w * 0.46f, topLeft.y + h * 0.22f)
    val snowR = w * 0.14f
    for (i in 0 until 3) {
        val rad = (i * 60.0) * PI / 180.0
        val dx = (cos(rad) * snowR).toFloat()
        val dy = (sin(rad) * snowR).toFloat()
        drawLine(
            color = Color(0xFF1F7AC4),
            start = Offset(snowCenter.x - dx, snowCenter.y - dy),
            end = Offset(snowCenter.x + dx, snowCenter.y + dy),
            strokeWidth = (w * 0.025f).coerceAtLeast(2f),
            cap = StrokeCap.Round
        )
    }

    // Pulsing hum vibration arcs on left & right of fridge
    val vibOffset = phase * w * 0.06f
    val arcColor = Color(0xCC2C88D9)
    for (side in listOf(-1f, 1f)) {
        for (ring in 1..2) {
            val dist = w * (0.10f * ring) + vibOffset
            val arcX = if (side < 0) topLeft.x - dist else topLeft.x + w + dist
            val arcTop = topLeft.y + h * (0.34f - ring * 0.04f)
            val arcH = h * (0.32f + ring * 0.08f)
            drawArc(
                color = arcColor.copy(alpha = if (ring == 1) 0.85f else 0.5f),
                startAngle = if (side < 0) 135f else -45f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(arcX - w * 0.12f, arcTop),
                size = Size(w * 0.24f, arcH),
                style = Stroke(width = (w * 0.03f).coerceAtLeast(2.5f), cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawStoveStuffedPotAid(
    center: Offset,
    scaleW: Float,
    scaleH: Float,
    phase: Float
) {
    // Roaring golden-orange flames beneath pot
    val flameLift = phase * scaleH * 0.08f
    val flameColors = listOf(Color(0xFFFF6B1A), Color(0xFFFFB72B))
    for (i in -2..2) {
        val fx = center.x + i * scaleW * 0.13f
        val baseY = center.y + scaleH * 0.34f
        val flamePath = Path().apply {
            moveTo(fx - scaleW * 0.08f, baseY)
            quadraticTo(
                fx,
                baseY - scaleH * (0.30f + (if (i % 2 == 0) 0.10f else 0.02f)) - flameLift,
                fx + scaleW * 0.08f,
                baseY
            )
            close()
        }
        drawPath(flamePath, flameColors[(i + 2) % 2])
    }

    // Giant stuffed copper pot
    val potW = scaleW * 0.68f
    val potH = scaleH * 0.50f
    val potLeft = center.x - potW / 2f
    val potTop = center.y - potH * 0.25f
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFB35326), Color(0xFFED9661), Color(0xFF9C421C))
        ),
        topLeft = Offset(potLeft, potTop),
        size = Size(potW, potH),
        cornerRadius = CornerRadius(scaleW * 0.12f, scaleW * 0.12f)
    )

    // Overflowing veggies/ingredients "stuffed" in the top!
    drawCircle(
        color = Color(0xFF5FA64B),
        radius = scaleW * 0.11f,
        center = Offset(center.x - scaleW * 0.14f, potTop - scaleH * 0.03f)
    )
    drawCircle(
        color = Color(0xFFE04B36),
        radius = scaleW * 0.10f,
        center = Offset(center.x + scaleW * 0.12f, potTop - scaleH * 0.04f)
    )
    drawCircle(
        color = Color(0xFFF2B63D),
        radius = scaleW * 0.09f,
        center = Offset(center.x, potTop - scaleH * 0.09f)
    )

    // Tilted bouncing lid resting on top of the stuffed mound
    rotate(degrees = -12f + phase * 6f, pivot = Offset(center.x, potTop - scaleH * 0.14f)) {
        drawOval(
            color = Color(0xFFE58C57),
            topLeft = Offset(potLeft + potW * 0.05f, potTop - scaleH * 0.24f),
            size = Size(potW * 0.90f, scaleH * 0.15f)
        )
    }
}

private fun DrawScope.drawSinkScrubbingAid(
    center: Offset,
    scaleW: Float,
    scaleH: Float,
    phase: Float
) {
    // Cascading water stream from above
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF58BDF0), Color(0xCC9EE0FF))),
        topLeft = Offset(center.x + scaleW * 0.10f, center.y - scaleH * 0.42f),
        size = Size(scaleW * 0.08f, scaleH * 0.65f),
        cornerRadius = CornerRadius(8f, 8f)
    )

    // Teetering stack of dishes being scrubbed
    for (i in 0..3) {
        val py = center.y + scaleH * 0.22f - i * scaleH * 0.12f
        val tiltX = (if (i % 2 == 0) -1f else 1f) * scaleW * 0.04f
        drawOval(
            color = Color(0xFFFFFCF7),
            topLeft = Offset(center.x - scaleW * 0.30f + tiltX, py - scaleH * 0.06f),
            size = Size(scaleW * 0.44f, scaleH * 0.12f)
        )
        drawOval(
            color = Color(0xFF2B6CB0),
            topLeft = Offset(center.x - scaleW * 0.30f + tiltX, py - scaleH * 0.06f),
            size = Size(scaleW * 0.44f, scaleH * 0.12f),
            style = Stroke(width = 2f)
        )
    }

    // Yellow scrubbing brush moving back and forth
    val scrubX = center.x + (phase - 0.5f) * scaleW * 0.18f
    drawRoundRect(
        color = Color(0xFFEBA82D),
        topLeft = Offset(scrubX - scaleW * 0.14f, center.y - scaleH * 0.22f),
        size = Size(scaleW * 0.26f, scaleH * 0.13f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    // Floating iridescent soap bubbles
    val bubbleDrift = phase * scaleH * 0.12f
    val bubbles = listOf(
        Triple(-0.22f, -0.34f, 0.075f),
        Triple(0.02f, -0.44f, 0.06f),
        Triple(0.28f, -0.26f, 0.08f),
        Triple(-0.34f, -0.14f, 0.055f)
    )
    bubbles.forEach { (bx, by, br) ->
        val bCenter = Offset(center.x + bx * scaleW, center.y + by * scaleH - bubbleDrift)
        drawCircle(color = Color(0x99D9F4FF), radius = scaleW * br, center = bCenter)
        drawCircle(
            color = Color(0xCCFFFFFF),
            radius = scaleW * br,
            center = bCenter,
            style = Stroke(width = 1.8f)
        )
    }
}

private fun DrawScope.drawMugWarmingPalmsAid(
    center: Offset,
    scaleW: Float,
    scaleH: Float,
    phase: Float
) {
    // Radiant warm golden aura behind mug
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x88FFBE55), Color(0x00FFBE55)),
            center = center,
            radius = scaleW * (0.58f + phase * 0.08f)
        ),
        radius = scaleW * (0.58f + phase * 0.08f),
        center = center
    )

    // Stylized warm cupping palms hugging both sides of the mug
    val palmColor = Color(0xFFE8A474)
    val palmStroke = Color(0xFFA8643A)
    drawOval(
        color = palmColor,
        topLeft = Offset(center.x - scaleW * 0.40f, center.y - scaleH * 0.16f),
        size = Size(scaleW * 0.22f, scaleH * 0.42f)
    )
    drawOval(
        color = palmStroke,
        topLeft = Offset(center.x - scaleW * 0.40f, center.y - scaleH * 0.16f),
        size = Size(scaleW * 0.22f, scaleH * 0.42f),
        style = Stroke(width = 2f)
    )
    drawOval(
        color = palmColor,
        topLeft = Offset(center.x + scaleW * 0.18f, center.y - scaleH * 0.16f),
        size = Size(scaleW * 0.22f, scaleH * 0.42f)
    )
    drawOval(
        color = palmStroke,
        topLeft = Offset(center.x + scaleW * 0.18f, center.y - scaleH * 0.16f),
        size = Size(scaleW * 0.22f, scaleH * 0.42f),
        style = Stroke(width = 2f)
    )

    // Bold terracotta mug centered between warm palms
    drawRoundRect(
        color = Color(0xFFD64B31),
        topLeft = Offset(center.x - scaleW * 0.22f, center.y - scaleH * 0.22f),
        size = Size(scaleW * 0.44f, scaleH * 0.48f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawOval(
        color = Color(0xFF472410),
        topLeft = Offset(center.x - scaleW * 0.19f, center.y - scaleH * 0.25f),
        size = Size(scaleW * 0.38f, scaleH * 0.12f)
    )

    // Rising bold aroma steam ribbons
    val sway = (phase - 0.5f) * scaleW * 0.08f
    for (s in listOf(-0.10f, 0.0f, 0.10f)) {
        val sx = center.x + s * scaleW
        val steam = Path().apply {
            moveTo(sx, center.y - scaleH * 0.28f)
            quadraticTo(
                sx + sway,
                center.y - scaleH * 0.46f,
                sx - sway * 0.6f,
                center.y - scaleH * 0.62f
            )
        }
        drawPath(
            steam,
            color = Color(0xCCFFFFFF),
            style = Stroke(width = (scaleW * 0.035f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawTableMessyCrumbsAid(
    center: Offset,
    scaleW: Float,
    scaleH: Float
) {
    // Tilted slice of crusty toast leaving a playful "mess-a" crumbs
    rotate(degrees = -14f, pivot = Offset(center.x - scaleW * 0.16f, center.y - scaleH * 0.05f)) {
        drawRoundRect(
            color = Color(0xFFAD682C),
            topLeft = Offset(center.x - scaleW * 0.32f, center.y - scaleH * 0.28f),
            size = Size(scaleW * 0.30f, scaleH * 0.46f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(
            color = Color(0xFFF5D89F),
            topLeft = Offset(center.x - scaleW * 0.29f, center.y - scaleH * 0.22f),
            size = Size(scaleW * 0.24f, scaleH * 0.34f),
            cornerRadius = CornerRadius(7f, 7f)
        )
    }

    // Scattered golden toast crumbs across the table
    val crumbs = listOf(
        Triple(0.05f, -0.14f, 0.042f),
        Triple(0.16f, 0.04f, 0.052f),
        Triple(0.24f, -0.18f, 0.034f),
        Triple(0.32f, 0.14f, 0.046f),
        Triple(0.08f, 0.20f, 0.038f),
        Triple(-0.04f, 0.26f, 0.032f),
        Triple(0.22f, 0.26f, 0.030f),
        Triple(0.36f, -0.04f, 0.036f)
    )
    crumbs.forEach { (cx, cy, cr) ->
        drawCircle(
            color = Color(0xFFE09F42),
            radius = scaleW * cr,
            center = Offset(center.x + cx * scaleW, center.y + cy * scaleH)
        )
        drawCircle(
            color = Color(0xFF9E5D1D),
            radius = scaleW * cr * 0.45f,
            center = Offset(center.x + cx * scaleW + 1.5f, center.y + cy * scaleH + 1.5f)
        )
    }
}

private fun DrawScope.drawChairRelaxingAid(
    center: Offset,
    scaleW: Float,
    scaleH: Float,
    phase: Float
) {
    // Plush warm coral relaxing cushion on the chair
    drawRoundRect(
        color = Color(0xFFE86F54),
        topLeft = Offset(center.x - scaleW * 0.32f, center.y - scaleH * 0.04f),
        size = Size(scaleW * 0.44f, scaleH * 0.34f),
        cornerRadius = CornerRadius(scaleW * 0.12f, scaleW * 0.12f)
    )
    drawCircle(
        color = Color(0xFFFFD9A0),
        radius = scaleW * 0.045f,
        center = Offset(center.x - scaleW * 0.10f, center.y + scaleH * 0.13f)
    )

    // Cheerful waving "see ya!" hand silhouette + wave lines
    val waveAngle = -14f + phase * 28f
    val handPivot = Offset(center.x + scaleW * 0.22f, center.y - scaleH * 0.05f)
    rotate(degrees = waveAngle, pivot = handPivot) {
        drawOval(
            color = Color(0xFFF2BA88),
            topLeft = Offset(handPivot.x - scaleW * 0.11f, handPivot.y - scaleH * 0.22f),
            size = Size(scaleW * 0.22f, scaleH * 0.26f)
        )
        for (f in -1..1) {
            drawLine(
                color = Color(0xFFF2BA88),
                start = Offset(handPivot.x + f * scaleW * 0.055f, handPivot.y - scaleH * 0.16f),
                end = Offset(handPivot.x + f * scaleW * 0.075f, handPivot.y - scaleH * 0.34f),
                strokeWidth = (scaleW * 0.055f).coerceAtLeast(3f),
                cap = StrokeCap.Round
            )
        }
    }
    // Wave motion arcs
    drawArc(
        color = Color(0xCCE59A2B),
        startAngle = -60f,
        sweepAngle = 55f,
        useCenter = false,
        topLeft = Offset(handPivot.x - scaleW * 0.06f, handPivot.y - scaleH * 0.42f),
        size = Size(scaleW * 0.36f, scaleH * 0.36f),
        style = Stroke(width = 2.5f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawKnifeSlicingAid(
    center: Offset,
    scaleW: Float,
    scaleH: Float,
    phase: Float
) {
    // Two juicy freshly-sliced orange halves flying apart!
    val split = scaleW * (0.04f + phase * 0.05f)
    drawArc(
        color = Color(0xFFFF8C24),
        startAngle = 115f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(center.x - scaleW * 0.32f - split, center.y - scaleH * 0.12f),
        size = Size(scaleW * 0.28f, scaleH * 0.36f)
    )
    drawArc(
        color = Color(0xFFFFB954),
        startAngle = -65f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(center.x + scaleW * 0.02f + split, center.y - scaleH * 0.02f),
        size = Size(scaleW * 0.28f, scaleH * 0.36f)
    )

    // Crisp silver flick motion arc
    drawArc(
        color = Color(0xDDFFFFFF),
        startAngle = -140f,
        sweepAngle = 115f,
        useCenter = false,
        topLeft = Offset(center.x - scaleW * 0.34f, center.y - scaleH * 0.42f),
        size = Size(scaleW * 0.68f, scaleH * 0.72f),
        style = Stroke(width = (scaleW * 0.038f).coerceAtLeast(2.5f), cap = StrokeCap.Round)
    )

    // Sharp steel knife caught mid-flick
    rotate(degrees = -28f + phase * 14f, pivot = center) {
        // Dark walnut handle
        drawRoundRect(
            color = Color(0xFF422A1B),
            topLeft = Offset(center.x - scaleW * 0.38f, center.y - scaleH * 0.06f),
            size = Size(scaleW * 0.24f, scaleH * 0.11f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Gleaming steel blade
        val blade = Path().apply {
            moveTo(center.x - scaleW * 0.14f, center.y - scaleH * 0.06f)
            lineTo(center.x + scaleW * 0.38f, center.y - scaleH * 0.02f)
            quadraticTo(
                center.x + scaleW * 0.22f,
                center.y + scaleH * 0.14f,
                center.x - scaleW * 0.14f,
                center.y + scaleH * 0.07f
            )
            close()
        }
        drawPath(
            blade,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFC5D8E8), Color(0xFF8AA4BA)),
                start = Offset(center.x - scaleW * 0.14f, center.y - scaleH * 0.06f),
                end = Offset(center.x + scaleW * 0.38f, center.y + scaleH * 0.10f)
            )
        )
    }

    // Tiny bright citrus juice droplets
    drawCircle(Color(0xFFFFB238), radius = scaleW * 0.03f, center = Offset(center.x - scaleW * 0.24f, center.y - scaleH * 0.28f))
    drawCircle(Color(0xFFFF8C24), radius = scaleW * 0.025f, center = Offset(center.x + scaleW * 0.28f, center.y - scaleH * 0.20f))
}

private fun DrawScope.drawShelfHeavyPlatterAid(
    center: Offset,
    scaleW: Float,
    scaleH: Float,
    phase: Float
) {
    // Oversized ornate heavy flat platter resting high on shelf
    val plW = scaleW * 0.88f
    val plH = scaleH * 0.38f
    val yBob = sin(phase * PI.toFloat()) * scaleH * 0.04f

    // Heavy shadow below platter
    drawOval(
        color = Color(0x384B2E1A),
        topLeft = Offset(center.x - plW * 0.48f, center.y + scaleH * 0.12f),
        size = Size(plW * 0.96f, plH * 0.65f)
    )
    // Platter body
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFDF8), Color(0xFFE1EAF2))),
        topLeft = Offset(center.x - plW / 2f, center.y - plH / 2f + yBob),
        size = Size(plW, plH)
    )
    // Bold Mediterranean cobalt rim
    drawOval(
        color = Color(0xFF1E63B5),
        topLeft = Offset(center.x - plW / 2f, center.y - plH / 2f + yBob),
        size = Size(plW, plH),
        style = Stroke(width = (scaleH * 0.08f).coerceAtLeast(3f))
    )
    // Inner decorative ring
    drawOval(
        color = Color(0xFF5A97D8),
        topLeft = Offset(center.x - plW * 0.34f, center.y - plH * 0.28f + yBob),
        size = Size(plW * 0.68f, plH * 0.56f),
        style = Stroke(width = 2f)
    )
    // Gleaming star sparkle on the heavy platter rim
    val sx = center.x + plW * 0.30f
    val sy = center.y - plH * 0.28f + yBob
    val sr = scaleW * (0.06f + phase * 0.03f)
    drawLine(Color(0xFFFFD166), Offset(sx - sr, sy), Offset(sx + sr, sy), strokeWidth = 2.5f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFFD166), Offset(sx, sy - sr), Offset(sx, sy + sr), strokeWidth = 2.5f, cap = StrokeCap.Round)
}
