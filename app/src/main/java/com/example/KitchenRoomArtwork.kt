package com.example

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal fun DrawScope.drawSunlitKitchenRoom(
    room: Rect,
    backdrop: ImageBitmap?,
    loci: List<LocusItem>,
    engine: KitchenGameEngine,
    showMemoryTrail: Boolean,
    visibleMemoryAidIds: Set<Int>
) {
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top
    fun pt(nx: Float, ny: Float) = Offset(ox + nx * w, oy + ny * h)

    // Clip entire room cleanly inside rounded storybook stage corners
    val roomClip = Path().apply {
        addRoundRect(
            androidx.compose.ui.geometry.RoundRect(
                rect = room,
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
        )
    }

    clipPath(roomClip) {
        // 1. Painterly Storybook Mediterranean Kitchen Backdrop
        if (backdrop != null) {
            // Crop top 13% so rustic timber beams frame the ceiling and the painted
            // Talavera ceramic backsplash aligns directly behind the Stove and Sink.
            val srcTop = (backdrop.height * 0.13f).roundToInt()
            val srcH = (backdrop.height - srcTop).coerceAtLeast(1)
            drawImage(
                image = backdrop,
                srcOffset = IntOffset(0, srcTop),
                srcSize = IntSize(backdrop.width, srcH),
                dstOffset = IntOffset(ox.roundToInt(), oy.roundToInt()),
                dstSize = IntSize(w.roundToInt(), h.roundToInt())
            )
        } else {
            // Warm fallback sunlit gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF6E7CE), Color(0xFFE8C6A4), Color(0xFFD59B70)),
                    startY = oy,
                    endY = oy + h
                ),
                topLeft = Offset(ox, oy),
                size = Size(w, h)
            )
        }

        // 2. Animated Storybook Furniture Props driven by 60fps physics
        drawAnimatedWallWindow(room, engine, showAid = 2 in visibleMemoryAidIds)
        drawAnimatedWallShelf(room, engine, showAid = 10 in visibleMemoryAidIds)
        drawAnimatedRefrigerator(room, engine, showAid = 3 in visibleMemoryAidIds)
        drawAnimatedCounterAndStove(room, engine, showAid = 4 in visibleMemoryAidIds)
        drawAnimatedStoneSink(room, engine, showAid = 5 in visibleMemoryAidIds)
        drawAnimatedCoffeeCounter(room, engine, showAid = 6 in visibleMemoryAidIds)
        drawAnimatedFrontDoor(room, engine, showAid = 1 in visibleMemoryAidIds)
        drawAnimatedDiningTableAndBowl(
            room = room,
            engine = engine,
            showTableAid = 7 in visibleMemoryAidIds,
            showKnifeAid = 9 in visibleMemoryAidIds
        )
        drawAnimatedWoodenChair(room, engine, showAid = 8 in visibleMemoryAidIds)

        // 3. Dynamic golden afternoon sunbeam intensifying when window shutters open
        drawDynamicWindowSunbeams(room, windowOpenFactor = engine.windowAngle.coerceIn(0f, 1f))

        // 4. 60fps Particle Layer (sun dust, wind leaves, frost, sparks, bubbles, crumbs, drops)
        drawGameParticles(room, engine.particles)

        // 5. Optional dashed Memory Palace walking trail in Walk & Recall mode
        if (showMemoryTrail && loci.size > 1) {
            val trailPath = Path().apply {
                val first = pt(loci.first().normalizedX, loci.first().normalizedY)
                moveTo(first.x, first.y)
                for (i in 1 until loci.size) {
                    val p = pt(loci[i].normalizedX, loci[i].normalizedY)
                    lineTo(p.x, p.y)
                }
            }
            drawPath(
                path = trailPath,
                color = Color(0x8CFFF6DB),
                style = Stroke(
                    width = w * 0.0055f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * 0.015f, w * 0.015f), 0f)
                )
            )
        }
    }

    // Crisp storybook border framing the stage
    drawRoundRect(
        color = Color(0x66784C30),
        topLeft = Offset(ox, oy),
        size = Size(w, h),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        style = Stroke(width = w * 0.005f)
    )
}

private fun DrawScope.drawAnimatedFrontDoor(
    room: Rect,
    engine: KitchenGameEngine,
    showAid: Boolean
) {
    // Landmark #1: Front Door at (0.12, 0.72) — swings open/closed on spring hinge!
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    // Use real spring angle (or open slightly if Visual Aids are on and door hasn't been interacted with)
    val openAmount = engine.doorAngle.coerceIn(0f, 1.08f)

    // Door frame recess
    val framePath = Path().apply {
        moveTo(ox + w * 0.020f, oy + h * 0.520f)
        lineTo(ox + w * 0.190f, oy + h * 0.490f)
        lineTo(ox + w * 0.190f, oy + h * 0.880f)
        lineTo(ox + w * 0.020f, oy + h * 0.950f)
        close()
    }
    drawPath(path = framePath, color = Color(0xFF56321B))

    // Warm sunlit hallway visible behind the swinging door
    val openingPath = Path().apply {
        moveTo(ox + w * 0.033f, oy + h * 0.533f)
        lineTo(ox + w * 0.176f, oy + h * 0.504f)
        lineTo(ox + w * 0.176f, oy + h * 0.872f)
        lineTo(ox + w * 0.033f, oy + h * 0.935f)
        close()
    }
    drawPath(
        path = openingPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFDE82).copy(alpha = (0.25f + openAmount * 0.75f).coerceIn(0f, 1f)),
                Color(0xFFFFF5D4).copy(alpha = (0.35f + openAmount * 0.65f).coerceIn(0f, 1f))
            ),
            startY = oy + h * 0.50f,
            endY = oy + h * 0.935f
        )
    )

    // Golden sunlit floor light spill grows smoothly as the door swings open!
    if (openAmount > 0.04f) {
        val spillReach = openAmount * w * 0.14f
        val floorLightSpill = Path().apply {
            moveTo(ox + w * 0.033f, oy + h * 0.935f)
            lineTo(ox + w * 0.176f, oy + h * 0.872f)
            lineTo(ox + w * 0.195f + spillReach, oy + h * 0.918f)
            lineTo(ox + w * 0.065f + spillReach * 0.75f, oy + h * 0.985f)
            close()
        }
        drawPath(floorLightSpill, Color(0xFFFFE491).copy(alpha = (openAmount * 0.44f).coerceIn(0f, 0.5f)))
    }

    // Articulated oak door leaf hinged along the left frame edge (0.033f)
    // Smoothly swings inward into the room as openAmount goes 0f -> 1f
    val hingeTopX = ox + w * 0.033f
    val hingeTopY = oy + h * 0.533f
    val hingeBotX = ox + w * 0.033f
    val hingeBotY = oy + h * 0.935f

    val freeTopX = ox + w * (0.176f + openAmount * 0.055f)
    val freeTopY = oy + h * (0.504f + openAmount * 0.054f)
    val freeBotX = ox + w * (0.176f + openAmount * 0.055f)
    val freeBotY = oy + h * (0.872f + openAmount * 0.042f)

    // Cast door shadow on terracotta tiles
    val doorShadow = Path().apply {
        moveTo(hingeBotX, hingeBotY)
        lineTo(freeBotX, freeBotY)
        lineTo(freeBotX + w * 0.025f, freeBotY + h * 0.022f)
        lineTo(hingeBotX + w * 0.015f, hingeBotY + h * 0.018f)
        close()
    }
    drawPath(doorShadow, Color(0x36442412))

    val doorLeafPath = Path().apply {
        moveTo(hingeTopX, hingeTopY)
        lineTo(freeTopX, freeTopY)
        lineTo(freeBotX, freeBotY)
        lineTo(hingeBotX, hingeBotY)
        close()
    }
    drawPath(
        path = doorLeafPath,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFB37445), Color(0xFF8B522B), Color(0xFF72401E)),
            startX = hingeTopX,
            endX = freeTopX
        )
    )
    drawPath(doorLeafPath, Color(0xFF4F2B14), style = Stroke(width = w * 0.0045f))

    // Recessed wooden door panels (fade gently when porthole aid is prominently shown)
    val panelAlpha = if (showAid || openAmount > 0.25f) 0.45f else 0.9f
    val upperPanel = Path().apply {
        moveTo(lerp(hingeTopX, freeTopX, 0.16f), lerp(hingeTopY, freeTopY, 0.16f) + h * 0.035f)
        lineTo(lerp(hingeTopX, freeTopX, 0.84f), lerp(hingeTopY, freeTopY, 0.84f) + h * 0.035f)
        lineTo(lerp(hingeBotX, freeBotX, 0.84f), lerp(hingeTopY, hingeBotY, 0.42f))
        lineTo(lerp(hingeBotX, freeBotX, 0.16f), lerp(hingeTopY, hingeBotY, 0.45f))
        close()
    }
    drawPath(
        path = upperPanel,
        color = Color(0xFF5D3319).copy(alpha = panelAlpha),
        style = Stroke(width = w * 0.0038f)
    )

    // Brass doorknob tracking smoothly with the swinging free edge!
    val knobX = lerp(hingeTopX, freeTopX, 0.85f)
    val knobY = lerp(freeTopY, freeBotY, 0.56f)
    drawCircle(Color(0xFFF2C96B), radius = w * 0.011f, center = Offset(knobX, knobY))
    drawCircle(Color(0xFF855B1C), radius = w * 0.011f, center = Offset(knobX, knobY), style = Stroke(w * 0.0028f))

    // Heavy riveted brass ship's porthole embedded right through the oak door!
    // Appears whenever Visual Aids are active OR the user swings the door open!
    if (showAid || openAmount > 0.18f) {
        val portCenterX = lerp(hingeTopX, freeTopX, 0.52f)
        val portCenterY = lerp(
            lerp(hingeTopY, freeTopY, 0.52f),
            lerp(hingeBotY, freeBotY, 0.52f),
            0.47f
        )
        val portScale = if (showAid) (0.85f + openAmount * 0.18f) else openAmount.coerceIn(0f, 1f)
        drawBrassPorthole(
            center = Offset(portCenterX, portCenterY),
            radius = w * 0.043f * portScale,
            phase = (sin(engine.elapsedSeconds * 2.5f) + 1f) * 0.5f
        )
    }
}

private fun DrawScope.drawAnimatedWallWindow(
    room: Rect,
    engine: KitchenGameEngine,
    showAid: Boolean
) {
    // Landmark #2: Wall Window at (0.35, 0.18) with swinging casement shutters & wind gusts
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val wx = ox + w * 0.255f
    val wy = oy + h * 0.075f
    val ww = w * 0.19f
    val wh = h * 0.205f
    val open = engine.windowAngle.coerceIn(0f, 1.1f)

    // Cast shadow beneath window frame
    drawRoundRect(
        color = Color(0x3652311A),
        topLeft = Offset(wx + w * 0.010f, wy + h * 0.014f),
        size = Size(ww, wh),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
    )

    // Warm sunlit oak window frame
    drawRoundRect(
        color = Color(0xFF915D37),
        topLeft = Offset(wx, wy),
        size = Size(ww, wh),
        cornerRadius = CornerRadius(w * 0.018f, w * 0.018f)
    )

    // Mediterranean sky & hills outside glass
    val inset = w * 0.012f
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF5CB9F0), Color(0xFFA2DCF8), Color(0xFFFFF0C2)),
            startY = wy + inset,
            endY = wy + wh - inset
        ),
        topLeft = Offset(wx + inset, wy + inset),
        size = Size(ww - inset * 2, wh - inset * 2),
        cornerRadius = CornerRadius(w * 0.01f, w * 0.01f)
    )

    // Drifting sunlit cloud
    val cloudDrift = sin(engine.elapsedSeconds * 0.6f) * w * 0.012f
    drawCircle(Color(0xFFFFE285), radius = w * 0.024f, center = Offset(wx + ww * 0.28f, wy + wh * 0.30f))
    drawCircle(Color(0xD6FFFFFF), radius = w * 0.018f, center = Offset(wx + ww * 0.66f + cloudDrift, wy + wh * 0.33f))
    drawCircle(Color(0xD6FFFFFF), radius = w * 0.013f, center = Offset(wx + ww * 0.75f + cloudDrift, wy + wh * 0.35f))

    // Green hills
    val hillPath = Path().apply {
        moveTo(wx + inset, wy + wh - inset)
        lineTo(wx + inset, wy + wh * 0.74f)
        quadraticTo(wx + ww * 0.42f, wy + wh * 0.61f, wx + ww - inset, wy + wh * 0.76f)
        lineTo(wx + ww - inset, wy + wh - inset)
        close()
    }
    drawPath(hillPath, Color(0xFF729E5E))

    // Articulated casement panes swinging open left & right!
    val paneHalfW = (ww - inset * 2) * 0.5f
    val swungW = paneHalfW * (1f - open * 0.72f)
    val shutterColor = Color(0xFFFAF0E1)
    // Left casement sash
    drawRect(
        color = Color(0x28FFFFFF),
        topLeft = Offset(wx + inset - open * w * 0.03f, wy + inset),
        size = Size(swungW.coerceAtLeast(w * 0.018f), wh - inset * 2)
    )
    drawRect(
        color = shutterColor,
        topLeft = Offset(wx + inset - open * w * 0.03f, wy + inset),
        size = Size(swungW.coerceAtLeast(w * 0.018f), wh - inset * 2),
        style = Stroke(width = w * 0.006f)
    )
    // Right casement sash
    val rightW = swungW.coerceAtLeast(w * 0.018f)
    drawRect(
        color = Color(0x28FFFFFF),
        topLeft = Offset(wx + ww - inset - rightW + open * w * 0.03f, wy + inset),
        size = Size(rightW, wh - inset * 2)
    )
    drawRect(
        color = shutterColor,
        topLeft = Offset(wx + ww - inset - rightW + open * w * 0.03f, wy + inset),
        size = Size(rightW, wh - inset * 2),
        style = Stroke(width = w * 0.006f)
    )

    // Wooden sill + terracotta herb pot
    drawRoundRect(
        color = Color(0xFF814E2D),
        topLeft = Offset(wx - w * 0.012f, wy + wh - h * 0.004f),
        size = Size(ww + w * 0.024f, h * 0.022f),
        cornerRadius = CornerRadius(w * 0.008f, w * 0.008f)
    )
    drawRoundRect(
        color = Color(0xFFC55128),
        topLeft = Offset(wx + ww * 0.72f, wy + wh - h * 0.036f),
        size = Size(w * 0.026f, h * 0.034f),
        cornerRadius = CornerRadius(w * 0.005f, w * 0.005f)
    )
    drawCircle(Color(0xFF4F8251), radius = w * 0.014f, center = Offset(wx + ww * 0.79f, wy + wh - h * 0.044f))

    // Dynamic fresh vent air gust ribbons when open or visual aids active!
    if (showAid || engine.windowGustEnergy > 0.05f || open > 0.25f) {
        val phase = (sin(engine.elapsedSeconds * 4.5f) + 1f) * 0.5f
        drawCanvasMemoryAid(locusId = 2, room = room, phase = phase)
    }
}

private fun DrawScope.drawAnimatedWallShelf(
    room: Rect,
    engine: KitchenGameEngine,
    showAid: Boolean
) {
    // Landmark #10: Wall Shelf at (0.68, 0.14) with weighty wobbling heavy platter
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val sx = ox + w * 0.54f
    val sy = oy + h * 0.168f
    val sw = w * 0.28f
    val sh = h * 0.020f

    // Wall shadow beneath shelf
    drawRoundRect(
        color = Color(0x364A2C18),
        topLeft = Offset(sx + w * 0.008f, sy + sh),
        size = Size(sw, h * 0.024f),
        cornerRadius = CornerRadius(w * 0.006f, w * 0.006f)
    )

    // Wrought iron brackets
    val bracketColor = Color(0xFF3E312A)
    drawRect(bracketColor, Offset(sx + sw * 0.12f, sy + sh), Size(w * 0.010f, h * 0.032f))
    drawRect(bracketColor, Offset(sx + sw * 0.84f, sy + sh), Size(w * 0.010f, h * 0.032f))

    // Walnut shelf plank
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFB37B4E), Color(0xFF7B4C2A))),
        topLeft = Offset(sx, sy),
        size = Size(sw, sh),
        cornerRadius = CornerRadius(w * 0.006f, w * 0.006f)
    )

    // Upright decorative plate & terracotta pitcher
    drawCircle(Color(0xFFFFFCF7), radius = w * 0.028f, center = Offset(ox + w * 0.595f, sy - h * 0.028f))
    drawCircle(Color(0xFF2866A3), radius = w * 0.020f, center = Offset(ox + w * 0.595f, sy - h * 0.028f), style = Stroke(w * 0.003f))
    drawRoundRect(
        color = Color(0xFFC9603B),
        topLeft = Offset(ox + w * 0.758f, sy - h * 0.052f),
        size = Size(w * 0.034f, h * 0.052f),
        cornerRadius = CornerRadius(w * 0.012f, w * 0.012f)
    )

    // Animated stacked heavy flat platter (el plato) that physically wobbles on tap!
    val platterCenter = Offset(ox + w * 0.68f, sy - h * 0.018f)
    rotate(degrees = engine.platterAngle * 11f, pivot = platterCenter) {
        if (showAid || abs(engine.platterAngle) > 0.04f || engine.platterGlintTimer > 0.05f) {
            drawCanvasMemoryAid(
                locusId = 10,
                room = room,
                phase = (sin(engine.elapsedSeconds * 4f) + 1f) * 0.5f
            )
        } else {
            for (i in 0..3) {
                val py = sy - h * 0.010f - i * h * 0.011f
                drawOval(
                    color = if (i % 2 == 0) Color(0xFFFFFBF4) else Color(0xFFE5EEF7),
                    topLeft = Offset(platterCenter.x - w * 0.038f, py - h * 0.008f),
                    size = Size(w * 0.076f, h * 0.016f)
                )
                drawOval(
                    color = Color(0xFF2E6DA8).copy(alpha = 0.65f),
                    topLeft = Offset(platterCenter.x - w * 0.038f, py - h * 0.008f),
                    size = Size(w * 0.076f, h * 0.016f),
                    style = Stroke(width = w * 0.0022f)
                )
            }
        }
    }
}

private fun DrawScope.drawAnimatedRefrigerator(
    room: Rect,
    engine: KitchenGameEngine,
    showAid: Boolean
) {
    // Landmark #3: Refrigerator at (0.16, 0.34) — shivers & cracks ajar with frosty light!
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val shakeX = sin(engine.elapsedSeconds * 46f) * engine.fridgeShakeTimer * w * 0.0075f
    val rx = ox + w * 0.085f + shakeX
    val ry = oy + h * 0.21f
    val rw = w * 0.148f
    val rh = h * 0.355f // grounded cleanly on the painted terracotta floor!

    // Cast floor shadow
    drawOval(
        color = Color(0x404B2C17),
        topLeft = Offset(rx - w * 0.010f, ry + rh - h * 0.020f),
        size = Size(rw + w * 0.036f, h * 0.044f)
    )

    // Cool icy interior glow peeking out when door cracks ajar
    val crack = engine.fridgeCrack.coerceIn(0f, 1f)
    if (crack > 0.03f) {
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF7FD5FA), Color(0xFFE0F9FF))),
            topLeft = Offset(rx + rw * 0.78f, ry + h * 0.012f),
            size = Size(w * 0.032f * crack + w * 0.01f, rh - h * 0.024f),
            cornerRadius = CornerRadius(w * 0.012f, w * 0.012f)
        )
    }

    // Side 3D body depth
    drawRoundRect(
        color = Color(0xFF759F93),
        topLeft = Offset(rx + w * 0.015f, ry + h * 0.006f),
        size = Size(rw, rh),
        cornerRadius = CornerRadius(w * 0.024f, w * 0.024f)
    )

    // Retro mint-steel door (shifts subtly left as it cracks open)
    val doorShiftX = -crack * w * 0.012f
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFD2EBE2), Color(0xFFA9CFC3), Color(0xFF8EB8AA)),
            startX = rx + doorShiftX,
            endX = rx + doorShiftX + rw
        ),
        topLeft = Offset(rx + doorShiftX, ry),
        size = Size(rw, rh),
        cornerRadius = CornerRadius(w * 0.024f, w * 0.024f)
    )
    drawRoundRect(
        color = Color(0xFF5C8276),
        topLeft = Offset(rx + doorShiftX, ry),
        size = Size(rw, rh),
        cornerRadius = CornerRadius(w * 0.024f, w * 0.024f),
        style = Stroke(width = w * 0.003f)
    )

    // Left sheen highlight
    drawLine(
        color = Color(0x80FFFFFF),
        start = Offset(rx + doorShiftX + w * 0.018f, ry + h * 0.025f),
        end = Offset(rx + doorShiftX + w * 0.018f, ry + rh - h * 0.025f),
        strokeWidth = w * 0.009f,
        cap = StrokeCap.Round
    )

    // Freezer split seam
    val splitY = ry + rh * 0.34f
    drawLine(
        color = Color(0xFF668C80),
        start = Offset(rx + doorShiftX + w * 0.006f, splitY),
        end = Offset(rx + doorShiftX + rw - w * 0.006f, splitY),
        strokeWidth = w * 0.004f
    )

    // Brushed steel handles
    drawRoundRect(
        color = Color(0xFFF3F8F6),
        topLeft = Offset(rx + doorShiftX + rw * 0.76f, ry + rh * 0.12f),
        size = Size(w * 0.012f, h * 0.056f),
        cornerRadius = CornerRadius(w * 0.006f, w * 0.006f)
    )
    drawRoundRect(
        color = Color(0xFFF3F8F6),
        topLeft = Offset(rx + doorShiftX + rw * 0.76f, splitY + h * 0.028f),
        size = Size(w * 0.012f, h * 0.088f),
        cornerRadius = CornerRadius(w * 0.006f, w * 0.006f)
    )

    // Warm yellow sticky note magnet
    drawRect(
        color = Color(0xFFFFE184),
        topLeft = Offset(rx + doorShiftX + rw * 0.24f, splitY + h * 0.045f),
        size = Size(w * 0.032f, h * 0.030f)
    )
    drawCircle(Color(0xFFC55128), radius = w * 0.005f, center = Offset(rx + doorShiftX + rw * 0.35f, splitY + h * 0.048f))

    // Icy frost & acoustic hum rings when vibrating/open or Visual Aids active
    if (showAid || crack > 0.15f || engine.fridgeShakeTimer > 0.05f) {
        drawCanvasMemoryAid(
            locusId = 3,
            room = room,
            phase = (sin(engine.elapsedSeconds * 5.5f) + 1f) * 0.5f
        )
    }
}

private fun DrawScope.drawAnimatedCounterAndStove(
    room: Rect,
    engine: KitchenGameEngine,
    showAid: Boolean
) {
    // Counter cabinet run + Landmark #4: Gas Stove at (0.58, 0.28)
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val cabY = oy + h * 0.355f
    val cabH = h * 0.215f // rests squarely on terracotta floor horizon (~0.57)!

    // Floor shadow beneath back counter run
    drawRect(
        color = Color(0x36472814),
        topLeft = Offset(ox + w * 0.245f, cabY + cabH - h * 0.006f),
        size = Size(w * 0.69f, h * 0.024f)
    )

    // Left painted cream wooden cabinetry
    drawRect(Color(0xFFEAD7BF), Offset(ox + w * 0.25f, cabY), Size(w * 0.235f, cabH))
    drawRect(Color(0xFFAE7649), Offset(ox + w * 0.245f, cabY - h * 0.018f), Size(w * 0.245f, h * 0.024f))
    drawRoundRect(
        color = Color(0xFFC9B093),
        topLeft = Offset(ox + w * 0.27f, cabY + h * 0.025f),
        size = Size(w * 0.092f, cabH - h * 0.045f),
        cornerRadius = CornerRadius(w * 0.008f, w * 0.008f),
        style = Stroke(w * 0.0035f)
    )
    drawRoundRect(
        color = Color(0xFFC9B093),
        topLeft = Offset(ox + w * 0.378f, cabY + h * 0.025f),
        size = Size(w * 0.092f, cabH - h * 0.045f),
        cornerRadius = CornerRadius(w * 0.008f, w * 0.008f),
        style = Stroke(w * 0.0035f)
    )

    // Gas Stove body centered at x = 0.58
    val sx = ox + w * 0.485f
    val sy = oy + h * 0.335f
    val sw = w * 0.19f
    val sh = h * 0.235f

    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF4C4541), Color(0xFF2C2725))),
        topLeft = Offset(sx, sy),
        size = Size(sw, sh),
        cornerRadius = CornerRadius(w * 0.010f, w * 0.010f)
    )
    drawRect(Color(0xFF6F6862), Offset(sx, sy), Size(sw, h * 0.026f))

    // Brass control knobs
    for (k in 0..3) {
        drawCircle(
            color = if (engine.stoveLit && k == 1) Color(0xFFFF8C3B) else Color(0xFFDDA869),
            radius = w * 0.0085f,
            center = Offset(sx + sw * (0.18f + k * 0.21f), sy + h * 0.048f)
        )
    }

    // Oven glass door & warm interior glow when lit
    drawRoundRect(
        color = if (engine.stoveLit) Color(0xFF422312) else Color(0xFF1C1918),
        topLeft = Offset(sx + sw * 0.12f, sy + h * 0.080f),
        size = Size(sw * 0.76f, h * 0.105f),
        cornerRadius = CornerRadius(w * 0.008f, w * 0.008f)
    )
    drawLine(
        color = Color(0xFFE8D0AD),
        start = Offset(sx + sw * 0.16f, sy + h * 0.070f),
        end = Offset(sx + sw * 0.84f, sy + h * 0.070f),
        strokeWidth = w * 0.006f,
        cap = StrokeCap.Round
    )

    // Animated blue gas ring + bouncing copper pot!
    val burnerCenter = Offset(ox + w * 0.58f, sy - h * 0.002f)
    val flameScale = 0.75f + engine.stoveFlame * 0.45f + sin(engine.elapsedSeconds * 16f) * 0.08f * engine.stoveFlame
    drawOval(
        color = if (engine.stoveLit) Color(0xFF3CB4FF) else Color(0x883CB4FF),
        topLeft = Offset(burnerCenter.x - w * 0.036f * flameScale, burnerCenter.y - h * 0.008f),
        size = Size(w * 0.072f * flameScale, h * 0.016f)
    )

    val bouncePx = engine.potBounceY * h
    if (showAid || engine.stoveFlame > 0.25f) {
        // Blazing stuffed pot aid animated with live bounce & flickering flames
        val aidPhase = (sin(engine.elapsedSeconds * 11f) + 1f) * 0.5f
        val shiftedRoom = room.translate(0f, bouncePx + h * 0.035f)
        drawCanvasMemoryAid(locusId = 4, room = shiftedRoom, phase = aidPhase)
    } else {
        val potW = w * 0.078f
        val potH = h * 0.052f
        val potX = burnerCenter.x - potW / 2f
        val potY = sy - potH - h * 0.003f + bouncePx
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFB55A2E), Color(0xFFE8915E), Color(0xFF9C451F))),
            topLeft = Offset(potX, potY),
            size = Size(potW, potH),
            cornerRadius = CornerRadius(w * 0.012f, w * 0.012f)
        )
        drawOval(
            color = Color(0xFFED9F6E),
            topLeft = Offset(potX - w * 0.004f, potY - h * 0.008f),
            size = Size(potW + w * 0.008f, h * 0.016f)
        )
        drawCircle(Color(0xFFE6BE78), radius = w * 0.0075f, center = Offset(burnerCenter.x, potY - h * 0.010f))
    }
}

private fun DrawScope.drawAnimatedStoneSink(
    room: Rect,
    engine: KitchenGameEngine,
    showAid: Boolean
) {
    // Landmark #5: Stone Sink at (0.80, 0.34)
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val cx = ox + w * 0.68f
    val cy = oy + h * 0.355f
    val cw = w * 0.25f
    val ch = h * 0.215f

    // Lower wooden cabinet
    drawRect(Color(0xFFEAD7BF), Offset(cx, cy), Size(cw, ch))
    // Warm carved stone counter slab
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFE0D7CB), Color(0xFFC2B7A8))),
        topLeft = Offset(cx - w * 0.005f, cy - h * 0.020f),
        size = Size(cw + w * 0.010f, h * 0.032f)
    )

    // Farmhouse limestone apron sink
    val sinkX = ox + w * 0.73f
    val sinkY = oy + h * 0.342f
    val sinkW = w * 0.148f
    val sinkH = h * 0.095f
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFF6F1E9), Color(0xFFDAD2C5))),
        topLeft = Offset(sinkX, sinkY),
        size = Size(sinkW, sinkH),
        cornerRadius = CornerRadius(w * 0.012f, w * 0.012f)
    )

    // Shimmering basin water
    val waterWave = sin(engine.elapsedSeconds * 7f) * w * 0.003f * engine.sinkFlow
    drawOval(
        brush = Brush.horizontalGradient(listOf(Color(0xFF7BC0DF), Color(0xFFB5E3F5), Color(0xFF6AB2D4))),
        topLeft = Offset(sinkX + w * 0.014f + waterWave, sinkY + h * 0.008f),
        size = Size(sinkW - w * 0.028f, h * 0.028f)
    )

    // Arched brass gooseneck faucet
    val faucetBase = Offset(ox + w * 0.80f, sinkY + h * 0.006f)
    val faucetPath = Path().apply {
        moveTo(faucetBase.x, faucetBase.y)
        lineTo(faucetBase.x, faucetBase.y - h * 0.048f)
        quadraticTo(
            faucetBase.x + w * 0.022f,
            faucetBase.y - h * 0.074f,
            faucetBase.x + w * 0.036f,
            faucetBase.y - h * 0.030f
        )
    }
    drawPath(faucetPath, Color(0xFFC99648), style = Stroke(w * 0.0085f, cap = StrokeCap.Round))

    // Running water stream + scrubbing dishes aid
    if (showAid || engine.sinkFlow > 0.15f) {
        val scrubAnim = (sin(engine.sinkScrubPhase + engine.elapsedSeconds * 3f) + 1f) * 0.5f
        val shiftedRoom = room.translate(0f, h * 0.038f)
        drawCanvasMemoryAid(locusId = 5, room = shiftedRoom, phase = scrubAnim)
    }
}

private fun DrawScope.drawAnimatedCoffeeCounter(
    room: Rect,
    engine: KitchenGameEngine,
    showAid: Boolean
) {
    // Landmark #6: Coffee Counter & Mug at (0.84, 0.56)
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val px = ox + w * 0.75f
    val py = oy + h * 0.495f
    val pw = w * 0.22f
    val ph = h * 0.205f

    // Cast floor shadow
    drawRoundRect(
        color = Color(0x3C4B2B15),
        topLeft = Offset(px - w * 0.018f, py + h * 0.022f),
        size = Size(pw, ph + h * 0.012f),
        cornerRadius = CornerRadius(w * 0.014f, w * 0.014f)
    )
    drawRoundRect(
        color = Color(0xFFE7D3BB),
        topLeft = Offset(px, py + h * 0.038f),
        size = Size(pw, ph - h * 0.038f),
        cornerRadius = CornerRadius(w * 0.012f, w * 0.012f)
    )
    // Butcher-block walnut counter surface
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFCC935F), Color(0xFF9C673B))),
        topLeft = Offset(px - w * 0.008f, py),
        size = Size(pw + w * 0.008f, h * 0.098f),
        cornerRadius = CornerRadius(w * 0.014f, w * 0.014f)
    )

    // Espresso maker
    drawRoundRect(
        color = Color(0xFF3E3835),
        topLeft = Offset(ox + w * 0.875f, py - h * 0.035f),
        size = Size(w * 0.068f, h * 0.072f),
        cornerRadius = CornerRadius(w * 0.012f, w * 0.012f)
    )
    drawRect(Color(0xFFD6CEC6), Offset(ox + w * 0.888f, py - h * 0.012f), Size(w * 0.042f, h * 0.036f))

    // Espresso pour trickle pulse
    if (engine.coffeePourPulse > 0.1f) {
        drawLine(
            color = Color(0xFF4D240E).copy(alpha = engine.coffeePourPulse),
            start = Offset(ox + w * 0.908f, py - h * 0.008f),
            end = Offset(ox + w * 0.908f, py + h * 0.022f),
            strokeWidth = w * 0.006f,
            cap = StrokeCap.Round
        )
    }

    if (showAid || engine.coffeeGlow > 0.2f || engine.coffeePourPulse > 0.1f) {
        drawCanvasMemoryAid(
            locusId = 6,
            room = room,
            phase = (sin(engine.elapsedSeconds * 3.5f) + 1f) * 0.5f
        )
    } else {
        val mugCenter = Offset(ox + w * 0.835f, oy + h * 0.56f)
        drawOval(Color(0xFFFFFAF2), Offset(mugCenter.x - w * 0.032f, mugCenter.y + h * 0.006f), Size(w * 0.064f, h * 0.022f))
        drawRoundRect(
            color = Color(0xFFD95838),
            topLeft = Offset(mugCenter.x - w * 0.020f, mugCenter.y - h * 0.022f),
            size = Size(w * 0.040f, h * 0.036f),
            cornerRadius = CornerRadius(w * 0.008f, w * 0.008f)
        )
        drawOval(Color(0xFF472512), Offset(mugCenter.x - w * 0.017f, mugCenter.y - h * 0.024f), Size(w * 0.034f, h * 0.010f))
        drawCircle(Color(0xFFD95838), w * 0.010f, Offset(mugCenter.x + w * 0.022f, mugCenter.y - h * 0.005f), style = Stroke(w * 0.0045f))
    }
}

private fun DrawScope.drawAnimatedDiningTableAndBowl(
    room: Rect,
    engine: KitchenGameEngine,
    showTableAid: Boolean,
    showKnifeAid: Boolean
) {
    // Landmark #7: Dining Table (0.48, 0.62) + Landmark #9: Fruit Bowl & Knife (0.54, 0.56)
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val tx = ox + w * 0.34f
    val ty = oy + h * 0.540f
    val tw = w * 0.31f
    val th = h * 0.155f

    // Grounded warm floor shadow
    drawOval(
        color = Color(0x424B2913),
        topLeft = Offset(tx + w * 0.010f, ty + th + h * 0.032f),
        size = Size(tw - w * 0.01f, h * 0.078f)
    )

    // Tapered wooden legs
    val legColor = Color(0xFF744322)
    val legW = w * 0.018f
    drawRoundRect(legColor, Offset(tx + w * 0.025f, ty + th - h * 0.01f), Size(legW, h * 0.118f), CornerRadius(w * 0.005f, w * 0.005f))
    drawRoundRect(legColor, Offset(tx + tw - w * 0.043f, ty + th - h * 0.01f), Size(legW, h * 0.118f), CornerRadius(w * 0.005f, w * 0.005f))

    // Tabletop bevel + honey oak surface
    drawRoundRect(Color(0xFF88522D), Offset(tx, ty + h * 0.014f), Size(tw, th), CornerRadius(w * 0.022f, w * 0.022f))
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFE0AB74), Color(0xFFC58A55), Color(0xFFB37641)),
            start = Offset(tx, ty),
            end = Offset(tx + tw, ty + th)
        ),
        topLeft = Offset(tx, ty),
        size = Size(tw, th),
        cornerRadius = CornerRadius(w * 0.022f, w * 0.022f)
    )

    // Woven terracotta runner
    drawRect(Color(0x55C55128), Offset(tx + tw * 0.34f, ty), Size(tw * 0.32f, th))

    // Table crumbs visual aid (hops playfully when tapped!)
    if (showTableAid || engine.tableCrumbPulse > 0.05f || abs(engine.toastHopY) > 0.002f) {
        val shiftedRoom = room.translate(0f, engine.toastHopY * h)
        drawCanvasMemoryAid(locusId = 7, room = shiftedRoom, phase = 0f)
    }

    // Fruit bowl + animated koo-chee-yo slicing steel knife!
    val bx = ox + w * 0.545f
    val by = oy + h * 0.568f

    drawOval(Color(0x38593218), Offset(bx - w * 0.044f, by + h * 0.012f), Size(w * 0.088f, h * 0.024f))
    drawCircle(Color(0xFFEA842B), w * 0.017f, Offset(bx - w * 0.015f, by - h * 0.010f))
    drawCircle(Color(0xFFD6453A), w * 0.016f, Offset(bx + w * 0.012f, by - h * 0.012f))
    drawCircle(Color(0xFF77B349), w * 0.014f, Offset(bx + w * 0.001f, by - h * 0.022f))
    drawArc(Color(0xFF285F9C), 0f, 180f, true, Offset(bx - w * 0.040f, by - h * 0.022f), Size(w * 0.080f, h * 0.048f))
    drawOval(Color(0xFFFDF8EE), Offset(bx - w * 0.040f, by - h * 0.008f), Size(w * 0.080f, h * 0.014f), style = Stroke(w * 0.003f))

    if (showKnifeAid || engine.knifeSlashTimer > 0.02f || engine.orangeSplit > 0.02f) {
        val slashPhase = if (engine.knifeSlashTimer > 0f) {
            1f - engine.knifeSlashTimer
        } else {
            (sin(engine.elapsedSeconds * 3.5f) + 1f) * 0.5f
        }
        drawCanvasMemoryAid(locusId = 9, room = room, phase = slashPhase)
    } else {
        drawLine(Color(0xFF473022), Offset(bx - w * 0.056f, by + h * 0.022f), Offset(bx - w * 0.022f, by + h * 0.032f), w * 0.008f, StrokeCap.Round)
        drawLine(Color(0xFFE3ECF2), Offset(bx - w * 0.022f, by + h * 0.032f), Offset(bx + w * 0.026f, by + h * 0.044f), w * 0.006f, StrokeCap.Round)
    }
}

private fun DrawScope.drawAnimatedWoodenChair(
    room: Rect,
    engine: KitchenGameEngine,
    showAid: Boolean
) {
    // Landmark #8: Wooden Chair at (0.34, 0.74) — rocks back-and-forth on spring physics!
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val cx = ox + w * 0.285f
    val cy = oy + h * 0.688f
    val cw = w * 0.115f
    val ch = h * 0.148f
    val pivot = Offset(cx + cw * 0.5f, cy + ch)

    // Floor shadow
    drawOval(
        color = Color(0x3A4F2D17),
        topLeft = Offset(cx - w * 0.006f, cy + ch - h * 0.018f),
        size = Size(cw + w * 0.018f, h * 0.036f)
    )

    rotate(degrees = engine.chairRockAngle * 10f, pivot = pivot) {
        val woodDark = Color(0xFF7B4926)
        val woodLight = Color(0xFFBC7D4B)
        val legW = w * 0.012f

        drawRoundRect(woodDark, Offset(cx + w * 0.010f, cy + h * 0.058f), Size(legW, h * 0.085f), CornerRadius(w * 0.004f, w * 0.004f))
        drawRoundRect(woodDark, Offset(cx + cw - w * 0.022f, cy + h * 0.058f), Size(legW, h * 0.085f), CornerRadius(w * 0.004f, w * 0.004f))

        drawRoundRect(woodLight, Offset(cx, cy + h * 0.044f), Size(cw, h * 0.028f), CornerRadius(w * 0.010f, w * 0.010f))
        drawRoundRect(Color(0xFFECD3B3), Offset(cx + w * 0.012f, cy + h * 0.040f), Size(cw - w * 0.024f, h * 0.018f), CornerRadius(w * 0.008f, w * 0.008f))

        drawRoundRect(woodDark, Offset(cx + w * 0.006f, cy - h * 0.015f), Size(w * 0.013f, h * 0.072f), CornerRadius(w * 0.005f, w * 0.005f))
        drawRoundRect(woodDark, Offset(cx + cw - w * 0.026f, cy - h * 0.010f), Size(w * 0.013f, h * 0.064f), CornerRadius(w * 0.005f, w * 0.005f))
        drawRoundRect(woodLight, Offset(cx + w * 0.004f, cy - h * 0.015f), Size(cw - w * 0.016f, h * 0.020f), CornerRadius(w * 0.008f, w * 0.008f))
        drawRoundRect(woodLight, Offset(cx + w * 0.008f, cy + h * 0.014f), Size(cw - w * 0.024f, h * 0.014f), CornerRadius(w * 0.006f, w * 0.006f))

        if (showAid || engine.chairWaveTimer > 0.05f || abs(engine.chairRockAngle) > 0.04f) {
            drawCanvasMemoryAid(
                locusId = 8,
                room = room,
                phase = (sin(engine.elapsedSeconds * 6f) + 1f) * 0.5f
            )
        }
    }
}

private fun DrawScope.drawDynamicWindowSunbeams(room: Rect, windowOpenFactor: Float) {
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val alphaBoost = 1f + windowOpenFactor * 0.45f
    val beamPath = Path().apply {
        moveTo(ox + w * 0.27f, oy + h * 0.27f)
        lineTo(ox + w * 0.44f, oy + h * 0.27f)
        lineTo(ox + w * 0.74f, oy + h * 0.84f)
        lineTo(ox + w * 0.37f, oy + h * 0.84f)
        close()
    }
    drawPath(
        path = beamPath,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFF3C4).copy(alpha = (0.24f * alphaBoost).coerceAtMost(0.45f)),
                Color(0xFFFFE49E).copy(alpha = (0.11f * alphaBoost).coerceAtMost(0.24f)),
                Color.Transparent
            ),
            start = Offset(ox + w * 0.34f, oy + h * 0.24f),
            end = Offset(ox + w * 0.56f, oy + h * 0.82f)
        )
    )
}

private fun DrawScope.drawGameParticles(room: Rect, particles: List<GameParticle>) {
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    for (i in particles.indices) {
        val p = particles[i]
        val px = ox + p.x * w
        val py = oy + p.y * h
        val pr = p.radius * w
        val alpha = p.alpha
        if (alpha <= 0.02f) continue

        when (p.kind) {
            ParticleKind.SOAP_BUBBLE -> {
                drawCircle(p.color.copy(alpha = alpha * 0.65f), pr, Offset(px, py))
                drawCircle(Color.White.copy(alpha = alpha * 0.9f), pr, Offset(px, py), style = Stroke(1.5f))
                drawCircle(Color.White.copy(alpha = alpha), pr * 0.25f, Offset(px - pr * 0.32f, py - pr * 0.32f))
            }

            ParticleKind.WIND_LEAF -> {
                rotate(p.rotation, Offset(px, py)) {
                    drawOval(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(px - pr * 1.4f, py - pr * 0.7f),
                        size = Size(pr * 2.8f, pr * 1.4f)
                    )
                }
            }

            ParticleKind.GOLD_GLINT, ParticleKind.RELAX_STAR, ParticleKind.DOOR_SPARKLE -> {
                val c = p.color.copy(alpha = alpha)
                drawLine(c, Offset(px - pr * 1.4f, py), Offset(px + pr * 1.4f, py), strokeWidth = 2.2f, cap = StrokeCap.Round)
                drawLine(c, Offset(px, py - pr * 1.4f), Offset(px, py + pr * 1.4f), strokeWidth = 2.2f, cap = StrokeCap.Round)
            }

            ParticleKind.FROST_FLAKE -> {
                val c = p.color.copy(alpha = alpha)
                for (arm in 0..2) {
                    val rad = (p.rotation + arm * 60f) * PI.toFloat() / 180f
                    val dx = cos(rad) * pr * 1.3f
                    val dy = sin(rad) * pr * 1.3f
                    drawLine(c, Offset(px - dx, py - dy), Offset(px + dx, py + dy), strokeWidth = 2f, cap = StrokeCap.Round)
                }
            }

            else -> {
                drawCircle(p.color.copy(alpha = alpha), pr, Offset(px, py))
            }
        }
    }
}

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
