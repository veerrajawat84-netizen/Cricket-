package com.example.ui.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.data.CameraAngle
import com.example.data.GraphicsQuality
import com.example.data.Stadium
import com.example.data.TimeOfDay
import com.example.engine.CricketPhysics
import com.example.ui.theme.ArcadeCoral
import com.example.ui.theme.ArcadeInk
import com.example.ui.theme.ArcadeLime
import com.example.ui.theme.BarlowCondensed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StadiumGoldBright
import kotlin.math.*

/**
 * Real-time parallax stylized 3D cricket stadium matching the crisp twilight broadcast aesthetic:
 *  - Deep indigo twilight sky + city skyline + harbor crane silhouette
 *  - Towering steel lattice floodlight pylons with intense volumetric glow & lens bloom
 *  - Multi-tiered packed colorful crowd stands + bold cream stadium marquee fascia
 *  - Vibrant LED perimeter boundary boards that flash on SIXes + golden flame fountains
 *  - Perspective-projected mowed emerald turf stripes + warm sandy clay pitch + creases
 *  - Animated twilight fireworks bursts above the stands
 */
internal fun DrawScope.drawStylizedStadiumEnvironment(
    w: Float,
    h: Float,
    horizonY: Float,
    panOffsetPx: Float,
    stadium: Stadium,
    cameraAngle: CameraAngle,
    isNight: Boolean,
    graphics: GraphicsQuality,
    timeSec: Float,
    crowdExcitement: Float,
    isSixFlash: Boolean,
    textMeasurer: TextMeasurer,
    project: (Float, Float, Float) -> StadiumProjected?
) {
    val bgParallax = panOffsetPx * 0.28f
    val midParallax = panOffsetPx * 0.52f

    // 1. SKY DOME GRADIENT (rich twilight royal-indigo with warm amber dusk band like the video)
    val skyColors = if (isNight) {
        listOf(
            Color(0xFF060E22),
            Color(0xFF10224C),
            Color(0xFF1D3568),
            Color(0xFF473759)
        )
    } else {
        listOf(
            Color(0xFF1858A8),
            Color(0xFF3E8EDA),
            Color(0xFF83C2F0),
            Color(0xFFEAF2F7)
        )
    }
    drawRect(
        brush = Brush.verticalGradient(
            colors = skyColors,
            startY = 0f,
            endY = horizonY + 18f
        ),
        topLeft = Offset.Zero,
        size = Size(w, maxOf(horizonY + 24f, 0f))
    )

    // Warm sunset-twilight horizon glow right above the packed stands
    if (isNight) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0xFFFF7A3D).copy(alpha = 0.28f)),
                startY = (horizonY - h * 0.25f).coerceAtLeast(0f),
                endY = horizonY
            ),
            topLeft = Offset(0f, (horizonY - h * 0.25f).coerceAtLeast(0f)),
            size = Size(w, h * 0.25f)
        )
    }

    // 2. CITY SKYLINE & HARBOR CRANE SILHOUETTE (parallax layer)
    val skylineBaseY = horizonY - h * 0.088f
    val buildingColor = if (isNight) Color(0xFF151C2D) else Color(0xFF4A6687)
    val windowColor = if (isNight) Color(0xFFFFD166) else Color(0xFFD8EAF6)

    // Distant towers
    val towers = listOf(
        // (centerXFrac, widthFrac, heightFrac, hasCrane)
        Triple(-0.08f, 0.14f, 0.22f),
        Triple(0.06f, 0.11f, 0.18f),
        Triple(0.19f, 0.15f, 0.13f),
        Triple(0.35f, 0.12f, 0.16f),
        Triple(0.50f, 0.19f, 0.14f),
        Triple(0.67f, 0.13f, 0.20f),
        Triple(0.84f, 0.16f, 0.25f),
        Triple(0.99f, 0.15f, 0.17f),
        Triple(1.13f, 0.14f, 0.21f)
    )
    towers.forEachIndexed { idx, (cxF, wF, hF) ->
        val bw = w * wF
        val bh = h * hF
        val bx = w * cxF - bw * 0.5f + bgParallax
        val by = skylineBaseY - bh
        if (by < horizonY + 30f && bx + bw > -40f && bx < w + 40f) {
            drawRect(buildingColor, Offset(bx, by), Size(bw, bh + h * 0.06f))
            // Lit yellow window dots (crisp stylized grid)
            val cols = (bw / 16f).toInt().coerceIn(2, 6)
            val rows = (bh / 18f).toInt().coerceIn(2, 7)
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val lit = ((idx * 17 + r * 7 + c * 13) % 5) < (if (isNight) 2 else 1)
                    if (lit) {
                        drawRect(
                            color = windowColor.copy(alpha = if (isNight) 0.72f else 0.35f),
                            topLeft = Offset(bx + 7f + c * (bw - 14f) / cols, by + 10f + r * (bh - 16f) / rows),
                            size = Size(5f, 7f)
                        )
                    }
                }
            }
        }
    }

    // Iconic red-brown port crane silhouette on right sky (like the video)
    val craneX = w * 0.80f + bgParallax
    val craneBaseY = skylineBaseY + h * 0.02f
    val craneTopY = skylineBaseY - h * 0.24f
    val craneCol = if (isNight) Color(0xFF4F2429) else Color(0xFF6B3E3E)
    if (craneX in -80f..(w + 80f) && craneTopY < horizonY + 20f) {
        drawLine(craneCol, Offset(craneX - 18f, craneBaseY), Offset(craneX - 6f, craneTopY), strokeWidth = 4.5f)
        drawLine(craneCol, Offset(craneX + 18f, craneBaseY), Offset(craneX + 6f, craneTopY), strokeWidth = 4.5f)
        drawLine(craneCol, Offset(craneX - 38f, craneTopY + 12f), Offset(craneX + 42f, craneTopY - 2f), strokeWidth = 4.5f)
        drawLine(craneCol, Offset(craneX, craneTopY - 18f), Offset(craneX - 32f, craneTopY + 12f), strokeWidth = 2.2f)
        drawLine(craneCol, Offset(craneX, craneTopY - 18f), Offset(craneX + 38f, craneTopY - 1f), strokeWidth = 2.2f)
        // Red aviation beacon light
        if (isNight) {
            val blink = (sin(timeSec * 4.5f) * 0.5f + 0.5f)
            drawCircle(ArcadeCoral.copy(alpha = 0.45f + 0.55f * blink), radius = 4f, center = Offset(craneX, craneTopY - 18f))
        }
    }

    // 3. MASSIVE STEEL FLOODLIGHT PYLONS (behind stands, glowing down on the stadium)
    val lightTowers = listOf(w * 0.16f + bgParallax * 1.15f, w * 0.88f + bgParallax * 1.15f)
    lightTowers.forEachIndexed { tIdx, lx ->
        val baseY = skylineBaseY + h * 0.04f
        val topY = horizonY - h * 0.295f
        if (topY < horizonY && lx in -100f..(w + 100f)) {
            val towerColor = if (isNight) Color(0xFF28344B) else Color(0xFF7D90A6)
            // Twin lattice struts
            drawLine(towerColor, Offset(lx - 13f, baseY), Offset(lx - 5f, topY + 26f), strokeWidth = 3.5f)
            drawLine(towerColor, Offset(lx + 13f, baseY), Offset(lx + 5f, topY + 26f), strokeWidth = 3.5f)
            for (step in 1..6) {
                val frac = step / 7f
                val sy = topY + 26f + (baseY - (topY + 26f)) * frac
                val hw = 5f + 8f * frac
                drawLine(towerColor, Offset(lx - hw, sy), Offset(lx + hw, sy), strokeWidth = 1.8f)
            }
            // Lamp bank panel
            val bankW = 54f
            val bankH = 28f
            val bankX = lx - bankW * 0.5f
            val bankY = topY
            drawRoundRect(
                color = if (isNight) Color(0xFF1A2438) else Color(0xFF56687E),
                topLeft = Offset(bankX - 3f, bankY - 3f),
                size = Size(bankW + 6f, bankH + 6f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Glowing bulb matrix
            for (row in 0..2) {
                for (col in 0..4) {
                    val bx = bankX + 5f + col * ((bankW - 10f) / 4f)
                    val by = bankY + 5f + row * ((bankH - 10f) / 2f)
                    drawCircle(
                        color = if (isNight) Color(0xFFFFFCEB) else Color(0xFFE9F4FF),
                        radius = 3.1f,
                        center = Offset(bx, by)
                    )
                }
            }
            // Volumetric floodlight bloom & subtle soft beam cone
            if (isNight && graphics != GraphicsQuality.LOW) {
                val pulse = 0.94f + 0.06f * sin(timeSec * 2.4f + tIdx * 1.9f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xFFFFFFFF).copy(alpha = 0.72f * pulse),
                            Color(0xFFFFF4C2).copy(alpha = 0.30f * pulse),
                            Color(0xFF9AC5FF).copy(alpha = 0.12f * pulse),
                            Color.Transparent
                        ),
                        center = Offset(lx, bankY + bankH * 0.5f),
                        radius = w * 0.29f
                    ),
                    radius = w * 0.29f,
                    center = Offset(lx, bankY + bankH * 0.5f)
                )
                if (graphics.showLightCones) {
                    val beamPath = Path().apply {
                        moveTo(lx - 24f, bankY + bankH)
                        lineTo(lx + 24f, bankY + bankH)
                        lineTo(if (tIdx == 0) w * 0.62f else w * 0.98f, horizonY + h * 0.40f)
                        lineTo(if (tIdx == 0) w * 0.01f else w * 0.40f, horizonY + h * 0.40f)
                        close()
                    }
                    drawPath(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFFBE6).copy(alpha = 0.16f), Color.Transparent),
                            startY = bankY + bankH,
                            endY = horizonY + h * 0.40f
                        ),
                        path = beamPath
                    )
                }
            }
        }
    }

    // 4. ANIMATED NIGHT-SKY FIREWORKS ON BIG HITS / SIXES
    if (crowdExcitement > 0.52f && graphics.showParticles) {
        val burstCenters = listOf(
            Offset(w * 0.24f + bgParallax, horizonY - h * 0.18f),
            Offset(w * 0.74f + bgParallax, horizonY - h * 0.20f),
            Offset(w * 0.52f + bgParallax, horizonY - h * 0.24f)
        )
        val palette = listOf(ArcadeLime, ArcadeCoral, StadiumGoldBright, Color(0xFF4FC3F7), Color(0xFFFF80AB))
        burstCenters.forEachIndexed { bIdx, center ->
            if (center.y < horizonY - 8f && center.y > -40f) {
                val cycle = (timeSec * 1.45f + bIdx * 0.37f) % 1f
                val maxR = w * 0.13f * cycle + 16f
                val alpha = (1f - cycle).coerceIn(0f, 1f) * ((crowdExcitement - 0.42f) * 1.7f).coerceIn(0f, 1f)
                val rays = 14
                for (r in 0 until rays) {
                    val ang = (r.toFloat() / rays) * (2f * PI.toFloat()) + bIdx * 0.4f
                    val col = palette[(r + bIdx) % palette.size].copy(alpha = alpha)
                    val sx = center.x + cos(ang) * maxR * 0.35f
                    val sy = center.y + sin(ang) * maxR * 0.35f
                    val ex = center.x + cos(ang) * maxR
                    val ey = center.y + sin(ang) * maxR + cycle * cycle * 22f
                    drawLine(col, Offset(sx, sy), Offset(ex, ey), strokeWidth = 2.6f, cap = StrokeCap.Round)
                    drawCircle(col, radius = 2.8f, center = Offset(ex, ey))
                }
            }
        }
    }

    // 5. MULTI-TIER PACKED STADIUM GRANDSTANDS & MARQUEE FASCIA
    val standTopY = horizonY - h * 0.118f
    val boardTopY = horizonY - h * 0.032f
    val standH = boardTopY - standTopY

    // Main grandstands dark backing
    drawRect(
        color = if (isNight) Color(0xFF10192E) else Color(0xFF283A52),
        topLeft = Offset(-20f, standTopY),
        size = Size(w + 40f, standH + 8f)
    )

    // Stadium side roof canopies & crisp fascia
    val upperFasciaY = standTopY - h * 0.022f
    drawRect(
        color = Color(0xFF182642),
        topLeft = Offset(-20f, upperFasciaY),
        size = Size(w + 40f, h * 0.026f)
    )
    // Cream-colored center marquee sign (matches video's iconic "MUMBAI PARK" banner!)
    val marqueeW = w * 0.46f
    val marqueeH = h * 0.036f
    val marqueeX = w * 0.5f - marqueeW * 0.5f + midParallax * 0.5f
    val marqueeY = upperFasciaY - marqueeH * 0.52f
    drawRoundRect(
        color = ArcadeInk,
        topLeft = Offset(marqueeX - 2f, marqueeY - 2f),
        size = Size(marqueeW + 4f, marqueeH + 4f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFFF6F0D8),
        topLeft = Offset(marqueeX, marqueeY),
        size = Size(marqueeW, marqueeH),
        cornerRadius = CornerRadius(3f, 3f)
    )
    val marqueeText = stadium.nameEn.uppercase()
    val marqueeLayout = textMeasurer.measure(
        text = marqueeText,
        style = TextStyle(
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.Black,
            fontSize = 15.sp,
            color = ArcadeInk,
            letterSpacing = 1.2.sp
        )
    )
    drawText(
        textLayoutResult = marqueeLayout,
        topLeft = Offset(
            marqueeX + (marqueeW - marqueeLayout.size.width) * 0.5f,
            marqueeY + (marqueeH - marqueeLayout.size.height) * 0.5f
        )
    )

    // Stylized colorful packed crowd rows with excitement bounce
    val crowdColors = listOf(
        Color(0xFFFFCA28), Color(0xFFFF7043), Color(0xFFF5F7FA),
        Color(0xFF42A5F5), Color(0xFF26A69A), Color(0xFFEF5350),
        Color(0xFFDCF24A), Color(0xFFAB47BC), Color(0xFFFFB74D)
    )
    val crowdRows = if (graphics == GraphicsQuality.LOW) 4 else 6
    val rowH = standH / crowdRows
    val cols = (w / 10f).toInt().coerceIn(28, 80)
    val dotW = w / cols
    for (r in 0 until crowdRows) {
        val ry = standTopY + r * rowH
        // Subtle aisle dark strip
        drawRect(Color(0xFF0B1120).copy(alpha = 0.5f), Offset(0f, ry), Size(w, 2f))
        for (c in 0 until cols) {
            val seed = (r * 31 + c * 17)
            // Sightscreen dark zone in center of lower rows
            val xPos = c * dotW + ((midParallax % dotW) + dotW) % dotW
            val inSightscreen = r >= crowdRows - 2 && abs(xPos - (w * 0.5f + midParallax * 0.5f)) < w * 0.14f
            if (inSightscreen) continue
            val bounce = if (crowdExcitement > 0.45f) {
                abs(sin(timeSec * 12f + seed * 0.4f)) * 4.2f * crowdExcitement
            } else {
                0f
            }
            val color = crowdColors[(seed and 0x7FFF) % crowdColors.size]
            drawRoundRect(
                color = color.copy(alpha = if (isNight) 0.90f else 0.95f),
                topLeft = Offset(xPos + 1f, ry + 2.5f - bounce),
                size = Size(dotW - 2.6f, (rowH - 3.5f).coerceAtLeast(3.5f)),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
        // Subtle white stand handrail every 3 rows
        if (r == 2) {
            drawLine(PureWhite.copy(alpha = 0.55f), Offset(0f, ry), Offset(w, ry), strokeWidth = 1.6f)
        }
    }

    // White sightscreen behind bowler's stumps (high contrast for tracking red/white ball!)
    val sightW = w * 0.24f
    val sightH = standH * 0.52f
    val sightX = w * 0.5f - sightW * 0.5f + midParallax * 0.5f
    val sightY = boardTopY - sightH
    drawRect(
        color = Color(0xFFECEFF1).copy(alpha = if (isNight) 0.22f else 0.90f),
        topLeft = Offset(sightX, sightY),
        size = Size(sightW, sightH)
    )
    drawRect(
        color = Color(0xFF1A2332),
        topLeft = Offset(sightX, sightY),
        size = Size(sightW, sightH),
        style = Stroke(width = 2.5f)
    )

    // 6. VIBRANT LED PERIMETER AD BOARDS
    val boardH = h * 0.036f
    val segCount = 8
    val segW = w / segCount
    val ledPalette = if (isSixFlash) {
        listOf(Color(0xFFFF1E8E), Color(0xFFDCF24A), Color(0xFFFF1E8E), Color(0xFFFFCA28))
    } else {
        listOf(Color(0xFFFFCA28), Color(0xFF0E1B2C), Color(0xFFFF6D00), Color(0xFF1B5E20), Color(0xFF00BCD4), Color(0xFFD32F2F))
    }
    for (s in -1..segCount) {
        val sx = s * segW + ((midParallax % segW))
        val col = ledPalette[((s + segCount * 4) % ledPalette.size)]
        drawRect(col, Offset(sx, boardTopY), Size(segW - 2f, boardH))
        drawRect(ArcadeInk, Offset(sx, boardTopY), Size(segW - 2f, boardH), style = Stroke(width = 1.6f))
        // Crisp glowing ticker stripe inside board
        val textCol = if (col == Color(0xFF0E1B2C) || col == Color(0xFF1B5E20) || col == Color(0xFFD32F2F)) ArcadeLime else ArcadeInk
        if (isSixFlash) {
            val lbl = textMeasurer.measure(
                "SIX!",
                TextStyle(fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 13.sp, color = textCol)
            )
            drawText(lbl, topLeft = Offset(sx + (segW - lbl.size.width) * 0.5f, boardTopY + (boardH - lbl.size.height) * 0.5f))
        } else {
            drawRect(textCol.copy(alpha = 0.72f), Offset(sx + 8f, boardTopY + boardH * 0.40f), Size((segW - 18f).coerceAtLeast(8f), boardH * 0.22f))
        }
    }

    // Animated golden spark fountains popping along the boundary boards on boundaries/sixes
    if (crowdExcitement > 0.55f && graphics.showParticles) {
        val fountainXs = listOf(0.14f, 0.34f, 0.66f, 0.86f)
        fountainXs.forEachIndexed { idx, xf ->
            val fx = w * xf + midParallax * 0.4f
            val baseFy = boardTopY + boardH * 0.85f
            for (p in 0..5) {
                val ph = (timeSec * 3.8f + idx * 0.23f + p * 0.16f) % 1f
                val spread = sin(p * 2.1f + idx) * 14f * ph
                val fy = baseFy - ph * h * 0.11f
                drawCircle(
                    color = (if (p % 2 == 0) ArcadeLime else StadiumGoldBright).copy(alpha = (1f - ph)),
                    radius = (4.5f * (1f - ph * 0.5f)).coerceAtLeast(1.8f),
                    center = Offset(fx + spread, fy)
                )
            }
        }
    }

    // 7. VIVID MOWED EMERALD OUTFIELD TURF (perspective horizontal mowing bands)
    val turfTopY = boardTopY + boardH
    val turfH = (h - turfTopY + 12f).coerceAtLeast(0f)
    val grassDark = if (isNight) Color(0xFF1F7434) else Color(0xFF28843B)
    val grassLight = if (isNight) Color(0xFF339644) else Color(0xFF43AB4F)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(grassDark, grassLight, if (isNight) Color(0xFF267D38) else Color(0xFF339342)),
            startY = turfTopY,
            endY = h
        ),
        topLeft = Offset(0f, turfTopY),
        size = Size(w, turfH)
    )
    // Perspective-foreshortened mowed stripes getting wider toward foreground
    val numStripes = 12
    var curY = turfTopY
    for (i in 0 until numStripes) {
        val t0 = i.toFloat() / numStripes
        val t1 = (i + 1).toFloat() / numStripes
        val y0 = turfTopY + (t0 * t0 * 0.72f + t0 * 0.28f) * turfH
        val y1 = turfTopY + (t1 * t1 * 0.72f + t1 * 0.28f) * turfH
        if (i % 2 == 0) {
            drawRect(
                color = grassLight.copy(alpha = 0.45f),
                topLeft = Offset(0f, y0),
                size = Size(w, (y1 - y0).coerceAtLeast(1f))
            )
        }
        curY = y1
    }

    // Soft bright white boundary rope strip near top of turf
    drawLine(
        color = PureWhite.copy(alpha = 0.78f),
        start = Offset(0f, turfTopY + 3f),
        end = Offset(w, turfTopY + 3f),
        strokeWidth = 3.5f
    )

    // Subtle 30-yard oval inner circle dashed line
    if (cameraAngle != CameraAngle.HIGH_DRONE) {
        val ovalW = w * 1.15f
        val ovalH = turfH * 0.56f
        drawOval(
            color = PureWhite.copy(alpha = 0.28f),
            topLeft = Offset(w * 0.5f - ovalW * 0.5f + midParallax * 0.25f, turfTopY + turfH * 0.14f),
            size = Size(ovalW, ovalH),
            style = Stroke(width = 2.4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f)))
        )
    }

    // 8. WARM SANDY CLAY PITCH STRIP & CRISP WHITE CREASES (projected accurately in 3D!)
    val pNearZ = -2.2f
    val pFarZ = CricketPhysics.PITCH_LENGTH + 2.2f
    val halfPitchW = 1.54f
    val bl = project(-halfPitchW, 0f, pFarZ)
    val br = project(halfPitchW, 0f, pFarZ)
    val fl = project(-halfPitchW, 0f, pNearZ)
    val fr = project(halfPitchW, 0f, pNearZ)
    if (bl != null && br != null && fl != null && fr != null) {
        val pitchPath = Path().apply {
            moveTo(bl.x, bl.y)
            lineTo(br.x, br.y)
            lineTo(fr.x, fr.y)
            lineTo(fl.x, fl.y)
            close()
        }
        drawPath(
            brush = Brush.verticalGradient(
                colors = if (isNight) {
                    listOf(Color(0xFFB7996B), Color(0xFFD5B988), Color(0xFFE0C799))
                } else {
                    listOf(Color(0xFFC4A573), Color(0xFFDFC493), Color(0xFFEAD4A8))
                },
                startY = minOf(bl.y, fl.y),
                endY = maxOf(bl.y, fl.y)
            ),
            path = pitchPath
        )
        // Subtle darker wear patches around both bowling creases / good length spot
        val wearCenter = project(0f, 0f, 5.2f)
        if (wearCenter != null) {
            val wr = (wearCenter.scale * 0.90f).coerceIn(10f, 95f)
            drawOval(
                color = Color(0xFF8E7247).copy(alpha = 0.22f),
                topLeft = Offset(wearCenter.x - wr * 0.65f, wearCenter.y - wr * 0.24f),
                size = Size(wr * 1.3f, wr * 0.48f)
            )
        }
        val farWear = project(0f, 0f, CricketPhysics.PITCH_LENGTH - 2.4f)
        if (farWear != null) {
            val wr = (farWear.scale * 0.75f).coerceIn(6f, 60f)
            drawOval(
                color = Color(0xFF8E7247).copy(alpha = 0.18f),
                topLeft = Offset(farWear.x - wr * 0.65f, farWear.y - wr * 0.22f),
                size = Size(wr * 1.3f, wr * 0.44f)
            )
        }
        // Subtle grassy edge border along sides of clay strip
        drawLine(Color(0xFF6B8E4E).copy(alpha = 0.5f), Offset(bl.x, bl.y), Offset(fl.x, fl.y), strokeWidth = 3f)
        drawLine(Color(0xFF6B8E4E).copy(alpha = 0.5f), Offset(br.x, br.y), Offset(fr.x, fr.y), strokeWidth = 3f)

        // Crisp white crease lines (striker bowling, popping, return; bowler bowling, popping, return)
        fun drawCreaseLine(x0: Float, z0: Float, x1: Float, z1: Float, width: Float) {
            val a = project(x0, 0f, z0)
            val b = project(x1, 0f, z1)
            if (a != null && b != null) {
                drawLine(Color(0xFFFDFBF4), Offset(a.x, a.y), Offset(b.x, b.y), strokeWidth = width, cap = StrokeCap.Square)
            }
        }
        // Striker end
        drawCreaseLine(-1.32f, 0f, 1.32f, 0f, 3.6f)
        drawCreaseLine(-1.82f, 1.22f, 1.82f, 1.22f, 4.2f)
        drawCreaseLine(-1.32f, -1.22f, -1.32f, 1.22f, 3.4f)
        drawCreaseLine(1.32f, -1.22f, 1.32f, 1.22f, 3.4f)
        // Bowler end
        val bp = CricketPhysics.PITCH_LENGTH
        drawCreaseLine(-1.32f, bp, 1.32f, bp, 2.2f)
        drawCreaseLine(-1.82f, bp - 1.22f, 1.82f, bp - 1.22f, 2.6f)
        drawCreaseLine(-1.32f, bp - 1.22f, -1.32f, bp + 1.22f, 2.0f)
        drawCreaseLine(1.32f, bp - 1.22f, 1.32f, bp + 1.22f, 2.0f)
    }

    // Subtle dark atmospheric depth strip at bottom edge behind buttons
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f)),
            startY = h * 0.80f,
            endY = h
        ),
        topLeft = Offset(0f, h * 0.80f),
        size = Size(w, h * 0.20f)
    )
}

internal data class StadiumProjected(val x: Float, val y: Float, val scale: Float)
