package com.example

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

internal fun DrawScope.drawSunlitKitchenRoom(
    room: Rect,
    loci: List<LocusItem>,
    showMemoryTrail: Boolean,
    visibleMemoryAidIds: Set<Int> = emptySet(),
    aidAnimPhase: Float = 0f
) {
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top
    fun pt(nx: Float, ny: Float) = Offset(ox + nx * w, oy + ny * h)

    drawWallsAndBaseboard(room)
    drawPerspectiveTerracottaFloor(room)
    drawBacksplashTiles(room)
    drawWallWindow(room)
    drawWallShelf(room)
    drawRefrigerator(room)
    drawCounterAndGasStove(room)
    drawStoneSink(room)
    drawCoffeeCounter(room)
    drawFrontDoor(room, isOpenWithPortholeAid = 1 in visibleMemoryAidIds)
    drawDiningTableAndFruitBowl(room)
    drawWoodenChair(room)
    drawWindowSunbeams(room)

    // Contextual visual memory aids anchored directly on their furniture landmarks
    for (locus in loci) {
        if (locus.id in visibleMemoryAidIds) {
            drawCanvasMemoryAid(
                locusId = locus.id,
                room = room,
                phase = aidAnimPhase
            )
        }
    }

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
            color = Color(0x88FFF4D6),
            style = Stroke(
                width = w * 0.0055f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * 0.014f, w * 0.014f), 0f)
            )
        )
    }

    // Subtle crisp architectural room frame
    drawRoundRect(
        color = Color(0x558A5E42),
        topLeft = Offset(ox, oy),
        size = Size(w, h),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        style = Stroke(width = w * 0.004f)
    )
}

private fun DrawScope.drawWallsAndBaseboard(room: Rect) {
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top
    val floorY = oy + h * 0.42f

    // Back sunlit plaster wall
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF6E7CE),
                Color(0xFFFCEFD9),
                Color(0xFFEED5B7)
            ),
            startY = oy,
            endY = floorY
        ),
        topLeft = Offset(ox, oy),
        size = Size(w, h * 0.42f)
    )

    // Left angled architectural wall for depth behind door & fridge
    val leftWallPath = Path().apply {
        moveTo(ox, oy)
        lineTo(ox + w * 0.09f, oy)
        lineTo(ox + w * 0.09f, floorY)
        lineTo(ox, oy + h * 0.94f)
        close()
    }
    drawPath(
        path = leftWallPath,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFE3C4A4), Color(0xFFEDD4B8)),
            startX = ox,
            endX = ox + w * 0.09f
        )
    )

    // Subtle ceiling cornice strip
    drawRect(
        color = Color(0xFFE4CAA8),
        topLeft = Offset(ox, oy),
        size = Size(w, h * 0.025f)
    )

    // Warm wood baseboard trim along back wall
    drawRect(
        color = Color(0xFFBA8B63),
        topLeft = Offset(ox + w * 0.09f, floorY - h * 0.016f),
        size = Size(w * 0.91f, h * 0.016f)
    )
}

private fun DrawScope.drawPerspectiveTerracottaFloor(room: Rect) {
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top
    val floorTop = oy + h * 0.42f
    val floorBottom = oy + h
    val floorHeight = floorBottom - floorTop

    // Base warm cream terracotta gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFE8C6A4),
                Color(0xFFE1B58D),
                Color(0xFFD59B70)
            ),
            startY = floorTop,
            endY = floorBottom
        ),
        topLeft = Offset(ox, floorTop),
        size = Size(w, floorHeight)
    )

    // Perspective tile rows (non-linear spacing for authentic depth)
    val rowFractions = listOf(0f, 0.11f, 0.24f, 0.39f, 0.56f, 0.76f, 1.0f)
    val vanishX = ox + w * 0.50f
    val vanishY = oy - h * 0.18f
    val cols = 9

    for (r in 0 until rowFractions.lastIndex) {
        val y0 = floorTop + floorHeight * rowFractions[r]
        val y1 = floorTop + floorHeight * rowFractions[r + 1]
        val t0 = (y0 - vanishY) / (floorBottom - vanishY)
        val t1 = (y1 - vanishY) / (floorBottom - vanishY)

        for (c in -2..cols + 1) {
            val baseX0 = ox + (c.toFloat() / cols) * w
            val baseX1 = ox + ((c + 1).toFloat() / cols) * w
            val topX0 = vanishX + (baseX0 - vanishX) * t0
            val topX1 = vanishX + (baseX1 - vanishX) * t0
            val botX0 = vanishX + (baseX0 - vanishX) * t1
            val botX1 = vanishX + (baseX1 - vanishX) * t1

            val isTerracotta = (r + c) % 2 == 0
            val tileColor = if (isTerracotta) {
                Color(0xFFC97852).copy(alpha = 0.42f)
            } else {
                Color(0xFFF9EFE1).copy(alpha = 0.52f)
            }

            val tilePath = Path().apply {
                moveTo(topX0, y0)
                lineTo(topX1, y0)
                lineTo(botX1, y1)
                lineTo(botX0, y1)
                close()
            }
            drawPath(path = tilePath, color = tileColor)
        }
    }

    // Horizontal grout lines
    val groutColor = Color(0x457C4A2E)
    for (frac in rowFractions) {
        val y = floorTop + floorHeight * frac
        drawLine(
            color = groutColor,
            start = Offset(ox, y),
            end = Offset(ox + w, y),
            strokeWidth = w * 0.0022f
        )
    }

    // Converging perspective grout lines
    for (c in -2..cols + 2) {
        val bottomX = ox + (c.toFloat() / cols) * w
        val tTop = (floorTop - vanishY) / (floorBottom - vanishY)
        val topX = vanishX + (bottomX - vanishX) * tTop
        drawLine(
            color = groutColor,
            start = Offset(topX, floorTop),
            end = Offset(bottomX, floorBottom),
            strokeWidth = w * 0.0022f
        )
    }

    // Subtle woven runner rug near door/center
    drawRoundRect(
        color = Color(0x337A3A1E),
        topLeft = Offset(ox + w * 0.14f, oy + h * 0.74f),
        size = Size(w * 0.12f, h * 0.12f),
        cornerRadius = CornerRadius(w * 0.012f, w * 0.012f)
    )
}

private fun DrawScope.drawBacksplashTiles(room: Rect) {
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    // Ceramic cream-and-cobalt Mediterranean backsplash behind stove & sink
    val bx = ox + w * 0.46f
    val by = oy + h * 0.21f
    val bw = w * 0.46f
    val bh = h * 0.12f

    drawRect(
        color = Color(0xFFFDF8F0),
        topLeft = Offset(bx, by),
        size = Size(bw, bh)
    )

    val tileCols = 12
    val tileRows = 3
    val tw = bw / tileCols
    val th = bh / tileRows
    for (r in 0 until tileRows) {
        for (c in 0 until tileCols) {
            if ((r + c) % 3 == 0) {
                drawRect(
                    color = Color(0x333E7BB6),
                    topLeft = Offset(bx + c * tw + tw * 0.15f, by + r * th + th * 0.15f),
                    size = Size(tw * 0.7f, th * 0.7f)
                )
            }
            drawRect(
                color = Color(0x309E7D61),
                topLeft = Offset(bx + c * tw, by + r * th),
                size = Size(tw, th),
                style = Stroke(width = w * 0.0014f)
            )
        }
    }
}

private fun DrawScope.drawWallWindow(room: Rect) {
    // Landmark #2: Wall Window at (0.35, 0.18)
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val wx = ox + w * 0.255f
    val wy = oy + h * 0.075f
    val ww = w * 0.19f
    val wh = h * 0.205f

    // Soft cast drop shadow beneath window frame
    drawRoundRect(
        color = Color(0x2E613D23),
        topLeft = Offset(wx + w * 0.010f, wy + h * 0.014f),
        size = Size(ww, wh),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
    )

    // Outer sunlit wood window frame
    drawRoundRect(
        color = Color(0xFF9C6942),
        topLeft = Offset(wx, wy),
        size = Size(ww, wh),
        cornerRadius = CornerRadius(w * 0.018f, w * 0.018f)
    )

    // Glass pane sky gradient
    val inset = w * 0.012f
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF6CC0F2),
                Color(0xFFA9DFF9),
                Color(0xFFFFF1C7)
            ),
            startY = wy + inset,
            endY = wy + wh - inset
        ),
        topLeft = Offset(wx + inset, wy + inset),
        size = Size(ww - inset * 2, wh - inset * 2),
        cornerRadius = CornerRadius(w * 0.01f, w * 0.01f)
    )

    // Distant warm terracotta rooftops & sun glow outside
    drawCircle(
        color = Color(0xFFFFE48C),
        radius = w * 0.025f,
        center = Offset(wx + ww * 0.28f, wy + wh * 0.30f)
    )
    drawCircle(
        color = Color(0xCCFFFFFF),
        radius = w * 0.019f,
        center = Offset(wx + ww * 0.68f, wy + wh * 0.34f)
    )
    drawCircle(
        color = Color(0xCCFFFFFF),
        radius = w * 0.014f,
        center = Offset(wx + ww * 0.77f, wy + wh * 0.36f)
    )

    // Distant rolling hills
    val hillPath = Path().apply {
        moveTo(wx + inset, wy + wh - inset)
        lineTo(wx + inset, wy + wh * 0.74f)
        quadraticTo(wx + ww * 0.42f, wy + wh * 0.62f, wx + ww - inset, wy + wh * 0.76f)
        lineTo(wx + ww - inset, wy + wh - inset)
        close()
    }
    drawPath(path = hillPath, color = Color(0xFF7CA46B))

    // Window cross mullions
    val mullionColor = Color(0xFFFAF1E4)
    drawLine(
        color = mullionColor,
        start = Offset(wx + ww * 0.5f, wy + inset),
        end = Offset(wx + ww * 0.5f, wy + wh - inset),
        strokeWidth = w * 0.008f
    )
    drawLine(
        color = mullionColor,
        start = Offset(wx + inset, wy + wh * 0.52f),
        end = Offset(wx + ww - inset, wy + wh * 0.52f),
        strokeWidth = w * 0.008f
    )

    // Projecting wooden sill + tiny terracotta herb pot
    drawRoundRect(
        color = Color(0xFF8C5835),
        topLeft = Offset(wx - w * 0.012f, wy + wh - h * 0.004f),
        size = Size(ww + w * 0.024f, h * 0.020f),
        cornerRadius = CornerRadius(w * 0.008f, w * 0.008f)
    )
    drawRoundRect(
        color = Color(0xFFC55128),
        topLeft = Offset(wx + ww * 0.72f, wy + wh - h * 0.036f),
        size = Size(w * 0.026f, h * 0.034f),
        cornerRadius = CornerRadius(w * 0.005f, w * 0.005f)
    )
    drawCircle(
        color = Color(0xFF4F8251),
        radius = w * 0.014f,
        center = Offset(wx + ww * 0.79f, wy + wh - h * 0.044f)
    )
}

private fun DrawScope.drawWallShelf(room: Rect) {
    // Landmark #10: Wall Shelf at (0.68, 0.14)
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val sx = ox + w * 0.54f
    val sy = oy + h * 0.165f
    val sw = w * 0.28f
    val sh = h * 0.018f

    // Wall shadow beneath shelf
    drawRoundRect(
        color = Color(0x285A3821),
        topLeft = Offset(sx + w * 0.008f, sy + sh),
        size = Size(sw, h * 0.022f),
        cornerRadius = CornerRadius(w * 0.006f, w * 0.006f)
    )

    // Iron support brackets
    val bracketColor = Color(0xFF473A33)
    drawRect(
        color = bracketColor,
        topLeft = Offset(sx + sw * 0.12f, sy + sh),
        size = Size(w * 0.009f, h * 0.030f)
    )
    drawRect(
        color = bracketColor,
        topLeft = Offset(sx + sw * 0.84f, sy + sh),
        size = Size(w * 0.009f, h * 0.030f)
    )

    // Walnut shelf plank
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFA77149), Color(0xFF7B4E2D)),
            startY = sy,
            endY = sy + sh
        ),
        topLeft = Offset(sx, sy),
        size = Size(sw, sh),
        cornerRadius = CornerRadius(w * 0.006f, w * 0.006f)
    )

    // Stacked ceramic plates centered around (0.68, 0.14)
    val plateX = ox + w * 0.68f
    for (i in 0..3) {
        val py = sy - h * 0.010f - i * h * 0.011f
        drawOval(
            color = if (i % 2 == 0) Color(0xFFFFFBF4) else Color(0xFFE7EFF7),
            topLeft = Offset(plateX - w * 0.038f, py - h * 0.008f),
            size = Size(w * 0.076f, h * 0.016f)
        )
        drawOval(
            color = Color(0xFF3E7BB6).copy(alpha = 0.55f),
            topLeft = Offset(plateX - w * 0.038f, py - h * 0.008f),
            size = Size(w * 0.076f, h * 0.016f),
            style = Stroke(width = w * 0.002f)
        )
    }

    // Upright decorative plate behind stack
    drawCircle(
        color = Color(0xFFFFFCF7),
        radius = w * 0.028f,
        center = Offset(ox + w * 0.595f, sy - h * 0.028f)
    )
    drawCircle(
        color = Color(0xFF2E6DA8),
        radius = w * 0.020f,
        center = Offset(ox + w * 0.595f, sy - h * 0.028f),
        style = Stroke(width = w * 0.003f)
    )

    // Little terracotta pitcher on right side of shelf
    drawRoundRect(
        color = Color(0xFFC9603B),
        topLeft = Offset(ox + w * 0.755f, sy - h * 0.052f),
        size = Size(w * 0.034f, h * 0.052f),
        cornerRadius = CornerRadius(w * 0.012f, w * 0.012f)
    )
}

private fun DrawScope.drawRefrigerator(room: Rect) {
    // Landmark #3: Refrigerator at (0.16, 0.34)
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val rx = ox + w * 0.085f
    val ry = oy + h * 0.19f
    val rw = w * 0.145f
    val rh = h * 0.295f

    // Floor cast shadow
    drawOval(
        color = Color(0x3657351E),
        topLeft = Offset(rx - w * 0.01f, ry + rh - h * 0.018f),
        size = Size(rw + w * 0.035f, h * 0.042f)
    )

    // Side 3D bevel of fridge
    drawRoundRect(
        color = Color(0xFF7CA69A),
        topLeft = Offset(rx + w * 0.014f, ry + h * 0.006f),
        size = Size(rw, rh),
        cornerRadius = CornerRadius(w * 0.024f, w * 0.024f)
    )

    // Main retro mint-steel body
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFCDE5DC), Color(0xFFA9CFC3), Color(0xFF96BEB1)),
            startX = rx,
            endX = rx + rw
        ),
        topLeft = Offset(rx, ry),
        size = Size(rw, rh),
        cornerRadius = CornerRadius(w * 0.024f, w * 0.024f)
    )

    // Highlight sheen on left edge
    drawLine(
        color = Color(0x70FFFFFF),
        start = Offset(rx + w * 0.018f, ry + h * 0.025f),
        end = Offset(rx + w * 0.018f, ry + rh - h * 0.025f),
        strokeWidth = w * 0.009f,
        cap = StrokeCap.Round
    )

    // Freezer split seam
    val splitY = ry + rh * 0.35f
    drawLine(
        color = Color(0xFF6C9286),
        start = Offset(rx + w * 0.006f, splitY),
        end = Offset(rx + rw - w * 0.006f, splitY),
        strokeWidth = w * 0.004f
    )

    // Brushed steel handles
    val handleColor = Color(0xFFEFF4F2)
    drawRoundRect(
        color = handleColor,
        topLeft = Offset(rx + rw * 0.76f, ry + rh * 0.12f),
        size = Size(w * 0.012f, h * 0.052f),
        cornerRadius = CornerRadius(w * 0.006f, w * 0.006f)
    )
    drawRoundRect(
        color = handleColor,
        topLeft = Offset(rx + rw * 0.76f, splitY + h * 0.025f),
        size = Size(w * 0.012f, h * 0.080f),
        cornerRadius = CornerRadius(w * 0.006f, w * 0.006f)
    )

    // Cute warm sticky note magnet on door
    drawRect(
        color = Color(0xFFFFE184),
        topLeft = Offset(rx + rw * 0.24f, splitY + h * 0.045f),
        size = Size(w * 0.032f, h * 0.030f)
    )
    drawCircle(
        color = Color(0xFFC55128),
        radius = w * 0.005f,
        center = Offset(rx + rw * 0.35f, splitY + h * 0.048f)
    )
}

private fun DrawScope.drawCounterAndGasStove(room: Rect) {
    // Back counter run + Landmark #4: Gas Stove at (0.58, 0.28)
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    // Left counter cabinet between fridge and stove
    val cabY = oy + h * 0.305f
    val cabH = h * 0.155f
    drawRect(
        color = Color(0xFFEADBC8),
        topLeft = Offset(ox + w * 0.25f, cabY),
        size = Size(w * 0.23f, cabH)
    )
    drawRect(
        color = Color(0xFFB37E52),
        topLeft = Offset(ox + w * 0.245f, cabY - h * 0.016f),
        size = Size(w * 0.24f, h * 0.022f)
    )
    // Cabinet doors
    drawRoundRect(
        color = Color(0xFFD6C2A8),
        topLeft = Offset(ox + w * 0.27f, cabY + h * 0.02f),
        size = Size(w * 0.09f, cabH - h * 0.035f),
        cornerRadius = CornerRadius(w * 0.006f, w * 0.006f),
        style = Stroke(width = w * 0.003f)
    )
    drawRoundRect(
        color = Color(0xFFD6C2A8),
        topLeft = Offset(ox + w * 0.375f, cabY + h * 0.02f),
        size = Size(w * 0.09f, cabH - h * 0.035f),
        cornerRadius = CornerRadius(w * 0.006f, w * 0.006f),
        style = Stroke(width = w * 0.003f)
    )

    // Gas Stove body centered at x = 0.58
    val sx = ox + w * 0.485f
    val sy = oy + h * 0.285f
    val sw = w * 0.19f
    val sh = h * 0.175f

    // Cast floor shadow under stove & cabinets
    drawRect(
        color = Color(0x2A54341D),
        topLeft = Offset(ox + w * 0.25f, cabY + cabH),
        size = Size(w * 0.67f, h * 0.020f)
    )

    // Stove body
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF47423F), Color(0xFF2F2B29)),
            startY = sy,
            endY = sy + sh
        ),
        topLeft = Offset(sx, sy),
        size = Size(sw, sh),
        cornerRadius = CornerRadius(w * 0.01f, w * 0.01f)
    )

    // Brushed steel cooktop plate
    drawRect(
        color = Color(0xFF6B6560),
        topLeft = Offset(sx, sy),
        size = Size(sw, h * 0.026f)
    )

    // Oven control knobs
    for (k in 0..3) {
        drawCircle(
            color = Color(0xFFD9A66B),
            radius = w * 0.008f,
            center = Offset(sx + sw * (0.18f + k * 0.21f), sy + h * 0.044f)
        )
    }

    // Oven window & handle
    drawRoundRect(
        color = Color(0xFF1D1A19),
        topLeft = Offset(sx + sw * 0.12f, sy + h * 0.070f),
        size = Size(sw * 0.76f, h * 0.075f),
        cornerRadius = CornerRadius(w * 0.008f, w * 0.008f)
    )
    drawLine(
        color = Color(0xFFE5CFAF),
        start = Offset(sx + sw * 0.16f, sy + h * 0.062f),
        end = Offset(sx + sw * 0.84f, sy + h * 0.062f),
        strokeWidth = w * 0.006f,
        cap = StrokeCap.Round
    )

    // Glowing blue gas burner flame
    val burnerCenter = Offset(ox + w * 0.58f, sy - h * 0.002f)
    drawOval(
        color = Color(0xFF39A7FF),
        topLeft = Offset(burnerCenter.x - w * 0.036f, burnerCenter.y - h * 0.008f),
        size = Size(w * 0.072f, h * 0.016f)
    )

    // Gleaming copper cooking pot on stove right around (0.58, 0.28)
    val potW = w * 0.074f
    val potH = h * 0.048f
    val potX = burnerCenter.x - potW / 2f
    val potY = sy - potH - h * 0.002f
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFB55A2E), Color(0xFFE38B59), Color(0xFFA04821)),
            startX = potX,
            endX = potX + potW
        ),
        topLeft = Offset(potX, potY),
        size = Size(potW, potH),
        cornerRadius = CornerRadius(w * 0.012f, w * 0.012f)
    )
    // Copper lid + brass knob
    drawOval(
        color = Color(0xFFEA9C6B),
        topLeft = Offset(potX - w * 0.004f, potY - h * 0.008f),
        size = Size(potW + w * 0.008f, h * 0.016f)
    )
    drawCircle(
        color = Color(0xFFE6BE78),
        radius = w * 0.007f,
        center = Offset(burnerCenter.x, potY - h * 0.010f)
    )

    // Subtle rising steam curls
    val steamColor = Color(0x70FFFFFF)
    drawLine(
        color = steamColor,
        start = Offset(burnerCenter.x - w * 0.012f, potY - h * 0.018f),
        end = Offset(burnerCenter.x - w * 0.018f, potY - h * 0.044f),
        strokeWidth = w * 0.004f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = steamColor,
        start = Offset(burnerCenter.x + w * 0.012f, potY - h * 0.020f),
        end = Offset(burnerCenter.x + w * 0.018f, potY - h * 0.048f),
        strokeWidth = w * 0.004f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawStoneSink(room: Rect) {
    // Landmark #5: Stone Sink at (0.80, 0.34)
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val cx = ox + w * 0.68f
    val cy = oy + h * 0.305f
    val cw = w * 0.25f
    val ch = h * 0.155f

    // Lower cabinet base
    drawRect(
        color = Color(0xFFEADBC8),
        topLeft = Offset(cx, cy),
        size = Size(cw, ch)
    )
    // Warm stone counter surface
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFDCD3C8), Color(0xFFC2B7AA)),
            startY = cy - h * 0.018f,
            endY = cy + h * 0.012f
        ),
        topLeft = Offset(cx - w * 0.005f, cy - h * 0.018f),
        size = Size(cw + w * 0.01f, h * 0.030f)
    )

    // Farmhouse carved limestone apron sink centered around (0.80, 0.34)
    val sinkX = ox + w * 0.73f
    val sinkY = oy + h * 0.295f
    val sinkW = w * 0.145f
    val sinkH = h * 0.080f

    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFF3EFE8), Color(0xFFDAD3C8)),
            startY = sinkY,
            endY = sinkY + sinkH
        ),
        topLeft = Offset(sinkX, sinkY),
        size = Size(sinkW, sinkH),
        cornerRadius = CornerRadius(w * 0.012f, w * 0.012f)
    )
    // Basin water sheen
    drawOval(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFF8CC5DF), Color(0xFFB3DEF0), Color(0xFF7CB6D4)),
            startX = sinkX + w * 0.014f,
            endX = sinkX + sinkW - w * 0.014f
        ),
        topLeft = Offset(sinkX + w * 0.014f, sinkY + h * 0.008f),
        size = Size(sinkW - w * 0.028f, h * 0.026f)
    )

    // Arched brass gooseneck faucet
    val faucetBase = Offset(ox + w * 0.80f, sinkY + h * 0.006f)
    val faucetPath = Path().apply {
        moveTo(faucetBase.x, faucetBase.y)
        lineTo(faucetBase.x, faucetBase.y - h * 0.042f)
        quadraticTo(
            faucetBase.x + w * 0.022f,
            faucetBase.y - h * 0.068f,
            faucetBase.x + w * 0.036f,
            faucetBase.y - h * 0.028f
        )
    }
    drawPath(
        path = faucetPath,
        color = Color(0xFFC59348),
        style = Stroke(width = w * 0.008f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawCoffeeCounter(room: Rect) {
    // Landmark #6: Coffee Counter & Mug at (0.84, 0.56)
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val px = ox + w * 0.75f
    val py = oy + h * 0.485f
    val pw = w * 0.22f
    val ph = h * 0.195f

    // Cast shadow on floor
    drawRoundRect(
        color = Color(0x3058361E),
        topLeft = Offset(px - w * 0.016f, py + h * 0.02f),
        size = Size(pw, ph + h * 0.01f),
        cornerRadius = CornerRadius(w * 0.014f, w * 0.014f)
    )

    // Cabinet side
    drawRoundRect(
        color = Color(0xFFE6D4BE),
        topLeft = Offset(px, py + h * 0.035f),
        size = Size(pw, ph - h * 0.035f),
        cornerRadius = CornerRadius(w * 0.012f, w * 0.012f)
    )

    // Butcher-block warm walnut countertop
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFC9915F), Color(0xFF9E6B40)),
            startY = py,
            endY = py + h * 0.095f
        ),
        topLeft = Offset(px - w * 0.008f, py),
        size = Size(pw + w * 0.008f, h * 0.095f),
        cornerRadius = CornerRadius(w * 0.014f, w * 0.014f)
    )

    // Compact espresso machine behind mug
    drawRoundRect(
        color = Color(0xFF3E3835),
        topLeft = Offset(ox + w * 0.875f, py - h * 0.035f),
        size = Size(w * 0.068f, h * 0.072f),
        cornerRadius = CornerRadius(w * 0.012f, w * 0.012f)
    )
    drawRect(
        color = Color(0xFFD6CEC6),
        topLeft = Offset(ox + w * 0.888f, py - h * 0.012f),
        size = Size(w * 0.042f, h * 0.036f)
    )

    // Ceramic coffee mug (la taza) centered around (0.84, 0.56)
    val mugCenter = Offset(ox + w * 0.835f, oy + h * 0.555f)
    // Saucer
    drawOval(
        color = Color(0xFFFFFAF2),
        topLeft = Offset(mugCenter.x - w * 0.032f, mugCenter.y + h * 0.006f),
        size = Size(w * 0.064f, h * 0.022f)
    )
    // Mug body
    drawRoundRect(
        color = Color(0xFFD95838),
        topLeft = Offset(mugCenter.x - w * 0.020f, mugCenter.y - h * 0.022f),
        size = Size(w * 0.040f, h * 0.036f),
        cornerRadius = CornerRadius(w * 0.008f, w * 0.008f)
    )
    // Rich dark coffee surface
    drawOval(
        color = Color(0xFF472512),
        topLeft = Offset(mugCenter.x - w * 0.017f, mugCenter.y - h * 0.024f),
        size = Size(w * 0.034f, h * 0.010f)
    )
    // Mug handle
    drawCircle(
        color = Color(0xFFD95838),
        radius = w * 0.010f,
        center = Offset(mugCenter.x + w * 0.022f, mugCenter.y - h * 0.005f),
        style = Stroke(width = w * 0.0045f)
    )
}

private fun DrawScope.drawFrontDoor(
    room: Rect,
    isOpenWithPortholeAid: Boolean = false
) {
    // Landmark #1: Front Door at (0.12, 0.72)
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    // Door frame
    val framePath = Path().apply {
        moveTo(ox + w * 0.022f, oy + h * 0.528f)
        lineTo(ox + w * 0.188f, oy + h * 0.496f)
        lineTo(ox + w * 0.188f, oy + h * 0.880f)
        lineTo(ox + w * 0.022f, oy + h * 0.948f)
        close()
    }
    drawPath(path = framePath, color = Color(0xFF5D3A22))

    if (isOpenWithPortholeAid) {
        // Warm sunlit doorway opening behind the swung-open door
        val openingPath = Path().apply {
            moveTo(ox + w * 0.035f, oy + h * 0.54f)
            lineTo(ox + w * 0.175f, oy + h * 0.51f)
            lineTo(ox + w * 0.175f, oy + h * 0.875f)
            lineTo(ox + w * 0.035f, oy + h * 0.935f)
            close()
        }
        drawPath(
            path = openingPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFE59E), Color(0xFFFFF4CC)),
                startY = oy + h * 0.51f,
                endY = oy + h * 0.935f
            )
        )
        // Golden light spilling onto the kitchen tiles from the open doorway
        val floorLightSpill = Path().apply {
            moveTo(ox + w * 0.035f, oy + h * 0.935f)
            lineTo(ox + w * 0.175f, oy + h * 0.875f)
            lineTo(ox + w * 0.28f, oy + h * 0.91f)
            lineTo(ox + w * 0.14f, oy + h * 0.98f)
            close()
        }
        drawPath(floorLightSpill, Color(0x4DFFE28A))

        // Oak door swung inward into the room (porthole aid draws centered on this open leaf)
        val openDoorPath = Path().apply {
            moveTo(ox + w * 0.085f, oy + h * 0.528f)
            lineTo(ox + w * 0.215f, oy + h * 0.555f)
            lineTo(ox + w * 0.215f, oy + h * 0.895f)
            lineTo(ox + w * 0.085f, oy + h * 0.915f)
            close()
        }
        drawPath(
            path = openDoorPath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFA76A3F), Color(0xFF7B4724)),
                startX = ox + w * 0.085f,
                endX = ox + w * 0.215f
            )
        )
        drawPath(
            path = openDoorPath,
            color = Color(0xFF5D351A),
            style = Stroke(width = w * 0.004f)
        )
        // Brass doorknob near outer edge of the swung-open door
        drawCircle(
            color = Color(0xFFE6BA63),
            radius = w * 0.009f,
            center = Offset(ox + w * 0.198f, oy + h * 0.735f)
        )
    } else {
        // Closed oak wooden entrance door
        val doorPath = Path().apply {
            moveTo(ox + w * 0.035f, oy + h * 0.54f)
            lineTo(ox + w * 0.175f, oy + h * 0.51f)
            lineTo(ox + w * 0.175f, oy + h * 0.875f)
            lineTo(ox + w * 0.035f, oy + h * 0.935f)
            close()
        }
        drawPath(
            path = doorPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFA76A3F), Color(0xFF834E2A)),
                startY = oy + h * 0.51f,
                endY = oy + h * 0.935f
            )
        )

        val upperPanel = Path().apply {
            moveTo(ox + w * 0.056f, oy + h * 0.575f)
            lineTo(ox + w * 0.152f, oy + h * 0.555f)
            lineTo(ox + w * 0.152f, oy + h * 0.685f)
            lineTo(ox + w * 0.056f, oy + h * 0.715f)
            close()
        }
        val lowerPanel = Path().apply {
            moveTo(ox + w * 0.056f, oy + h * 0.745f)
            lineTo(ox + w * 0.152f, oy + h * 0.720f)
            lineTo(ox + w * 0.152f, oy + h * 0.845f)
            lineTo(ox + w * 0.056f, oy + h * 0.885f)
            close()
        }
        drawPath(path = upperPanel, color = Color(0xFF6B3D1F), style = Stroke(width = w * 0.004f))
        drawPath(path = lowerPanel, color = Color(0xFF6B3D1F), style = Stroke(width = w * 0.004f))

        // Brass doorknob
        drawCircle(
            color = Color(0xFFE6BA63),
            radius = w * 0.011f,
            center = Offset(ox + w * 0.148f, oy + h * 0.715f)
        )
        drawCircle(
            color = Color(0xFF8C6223),
            radius = w * 0.011f,
            center = Offset(ox + w * 0.148f, oy + h * 0.715f),
            style = Stroke(width = w * 0.0025f)
        )
    }
}

private fun DrawScope.drawDiningTableAndFruitBowl(room: Rect) {
    // Landmark #7: Dining Table at (0.48, 0.62)
    // Landmark #9: Fruit Bowl & Knife at (0.54, 0.56)
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val tx = ox + w * 0.34f
    val ty = oy + h * 0.535f
    val tw = w * 0.31f
    val th = h * 0.155f

    // Warm oval cast shadow underneath dining table
    drawOval(
        color = Color(0x3857331A),
        topLeft = Offset(tx + w * 0.012f, ty + th + h * 0.032f),
        size = Size(tw - w * 0.01f, h * 0.075f)
    )

    // Tapered wooden table legs
    val legColor = Color(0xFF7B4A27)
    val legW = w * 0.018f
    drawRoundRect(
        color = legColor,
        topLeft = Offset(tx + w * 0.025f, ty + th - h * 0.01f),
        size = Size(legW, h * 0.115f),
        cornerRadius = CornerRadius(w * 0.005f, w * 0.005f)
    )
    drawRoundRect(
        color = legColor,
        topLeft = Offset(tx + tw - w * 0.043f, ty + th - h * 0.01f),
        size = Size(legW, h * 0.115f),
        cornerRadius = CornerRadius(w * 0.005f, w * 0.005f)
    )

    // Tabletop thickness bevel
    drawRoundRect(
        color = Color(0xFF8C5630),
        topLeft = Offset(tx, ty + h * 0.014f),
        size = Size(tw, th),
        cornerRadius = CornerRadius(w * 0.022f, w * 0.022f)
    )

    // Honey oak tabletop surface
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFDAA46F), Color(0xFFC58A55), Color(0xFFB57A45)),
            start = Offset(tx, ty),
            end = Offset(tx + tw, ty + th)
        ),
        topLeft = Offset(tx, ty),
        size = Size(tw, th),
        cornerRadius = CornerRadius(w * 0.022f, w * 0.022f)
    )

    // Woven terracotta runner across center of table
    drawRect(
        color = Color(0x55C55128),
        topLeft = Offset(tx + tw * 0.34f, ty),
        size = Size(tw * 0.32f, th)
    )

    // Subtle wood grain lines
    drawLine(
        color = Color(0x30704120),
        start = Offset(tx + w * 0.02f, ty + th * 0.30f),
        end = Offset(tx + tw - w * 0.02f, ty + th * 0.30f),
        strokeWidth = w * 0.002f
    )
    drawLine(
        color = Color(0x30704120),
        start = Offset(tx + w * 0.03f, ty + th * 0.72f),
        end = Offset(tx + tw - w * 0.03f, ty + th * 0.72f),
        strokeWidth = w * 0.002f
    )

    // Fruit Bowl & Knife (el cuchillo) centered around (0.54, 0.56)
    val bx = ox + w * 0.545f
    val by = oy + h * 0.565f

    // Bowl shadow
    drawOval(
        color = Color(0x35593218),
        topLeft = Offset(bx - w * 0.044f, by + h * 0.012f),
        size = Size(w * 0.088f, h * 0.024f)
    )
    // Fruits nestled in bowl
    drawCircle(
        color = Color(0xFFEA842B),
        radius = w * 0.017f,
        center = Offset(bx - w * 0.015f, by - h * 0.010f)
    )
    drawCircle(
        color = Color(0xFFD6453A),
        radius = w * 0.016f,
        center = Offset(bx + w * 0.012f, by - h * 0.012f)
    )
    drawCircle(
        color = Color(0xFF77B349),
        radius = w * 0.014f,
        center = Offset(bx + w * 0.001f, by - h * 0.022f)
    )
    // Ceramic bowl body
    drawArc(
        color = Color(0xFF285F9C),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(bx - w * 0.040f, by - h * 0.022f),
        size = Size(w * 0.080f, h * 0.048f)
    )
    drawOval(
        color = Color(0xFFFDF8EE),
        topLeft = Offset(bx - w * 0.040f, by - h * 0.008f),
        size = Size(w * 0.080f, h * 0.014f),
        style = Stroke(width = w * 0.003f)
    )

    // Sharp steel paring knife resting next to fruit bowl
    val knifeStart = Offset(bx - w * 0.056f, by + h * 0.022f)
    val knifeMid = Offset(bx - w * 0.022f, by + h * 0.032f)
    val knifeTip = Offset(bx + w * 0.026f, by + h * 0.044f)
    drawLine(
        color = Color(0xFF473022),
        start = knifeStart,
        end = knifeMid,
        strokeWidth = w * 0.008f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFFE3ECF2),
        start = knifeMid,
        end = knifeTip,
        strokeWidth = w * 0.006f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawWoodenChair(room: Rect) {
    // Landmark #8: Wooden Chair at (0.34, 0.74)
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    val cx = ox + w * 0.285f
    val cy = oy + h * 0.685f
    val cw = w * 0.115f
    val ch = h * 0.145f

    // Floor shadow
    drawOval(
        color = Color(0x345A361E),
        topLeft = Offset(cx - w * 0.006f, cy + ch - h * 0.018f),
        size = Size(cw + w * 0.016f, h * 0.036f)
    )

    // Backrest posts & curved rail
    val woodDark = Color(0xFF7D4C29)
    val woodLight = Color(0xFFB87948)

    // Four legs
    val legW = w * 0.012f
    drawRoundRect(
        color = woodDark,
        topLeft = Offset(cx + w * 0.010f, cy + h * 0.058f),
        size = Size(legW, h * 0.082f),
        cornerRadius = CornerRadius(w * 0.004f, w * 0.004f)
    )
    drawRoundRect(
        color = woodDark,
        topLeft = Offset(cx + cw - w * 0.022f, cy + h * 0.058f),
        size = Size(legW, h * 0.082f),
        cornerRadius = CornerRadius(w * 0.004f, w * 0.004f)
    )

    // Seat cushion
    drawRoundRect(
        color = woodLight,
        topLeft = Offset(cx, cy + h * 0.044f),
        size = Size(cw, h * 0.028f),
        cornerRadius = CornerRadius(w * 0.010f, w * 0.010f)
    )
    drawRoundRect(
        color = Color(0xFFE9CFAF),
        topLeft = Offset(cx + w * 0.012f, cy + h * 0.040f),
        size = Size(cw - w * 0.024f, h * 0.018f),
        cornerRadius = CornerRadius(w * 0.008f, w * 0.008f)
    )

    // Backrest uprights & slats on left side of chair
    drawRoundRect(
        color = woodDark,
        topLeft = Offset(cx + w * 0.006f, cy - h * 0.015f),
        size = Size(w * 0.013f, h * 0.072f),
        cornerRadius = CornerRadius(w * 0.005f, w * 0.005f)
    )
    drawRoundRect(
        color = woodDark,
        topLeft = Offset(cx + cw - w * 0.026f, cy - h * 0.010f),
        size = Size(w * 0.013f, h * 0.064f),
        cornerRadius = CornerRadius(w * 0.005f, w * 0.005f)
    )
    drawRoundRect(
        color = woodLight,
        topLeft = Offset(cx + w * 0.004f, cy - h * 0.015f),
        size = Size(cw - w * 0.016f, h * 0.020f),
        cornerRadius = CornerRadius(w * 0.008f, w * 0.008f)
    )
    drawRoundRect(
        color = woodLight,
        topLeft = Offset(cx + w * 0.008f, cy + h * 0.014f),
        size = Size(cw - w * 0.024f, h * 0.014f),
        cornerRadius = CornerRadius(w * 0.006f, w * 0.006f)
    )
}

private fun DrawScope.drawWindowSunbeams(room: Rect) {
    val w = room.width
    val h = room.height
    val ox = room.left
    val oy = room.top

    // Warm diagonal shaft of golden afternoon sunlight streaming from the window
    val beamPath = Path().apply {
        moveTo(ox + w * 0.27f, oy + h * 0.27f)
        lineTo(ox + w * 0.44f, oy + h * 0.27f)
        lineTo(ox + w * 0.72f, oy + h * 0.80f)
        lineTo(ox + w * 0.39f, oy + h * 0.80f)
        close()
    }
    drawPath(
        path = beamPath,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0x42FFF3C4),
                Color(0x1EFFE49E),
                Color(0x00FFE49E)
            ),
            start = Offset(ox + w * 0.34f, oy + h * 0.24f),
            end = Offset(ox + w * 0.56f, oy + h * 0.78f)
        )
    )
}
