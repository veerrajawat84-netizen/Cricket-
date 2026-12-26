package com.example.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.*
import com.example.engine.CricketPhysics
import com.example.ui.theme.*
import kotlin.math.*

/**
 * Transparent-turf photorealistic broadcast overlay canvas.
 * Calibrated 1:1 to `img_broadcast_pitch.jpg`:
 *   - Stands/grass horizon: y ≈ 0.388 * h
 *   - Striker bowling crease (z = 0m): y ≈ 0.725 * h
 *   - Striker popping crease (z = 1.22m): y ≈ 0.650 * h
 *   - Bowler bowling crease (z = 20.12m): y ≈ 0.446 * h
 *   - Floodlight towers: (0.075,0.055), (0.375,0.165), (0.625,0.165), (0.955,0.045)
 */
@Composable
fun StadiumCanvas(
    matchState: MatchState,
    stadium: Stadium,
    timeOfDay: TimeOfDay,
    graphics: GraphicsQuality,
    onPitchTap: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val batTeam = GameCatalog.teamById(matchState.activeInnings.battingTeamId)
    val bowlTeam = GameCatalog.teamById(matchState.activeInnings.bowlingTeamId)
    val p = matchState.physics
    val showTargetReticle = (!matchState.isPlayerBatting && p.phase == BallPhase.PRE_DELIVERY) ||
        matchState.config.mode == MatchMode.PRACTICE_BOWLING

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(showTargetReticle, p.phase, p.cameraAngle) {
                detectTapGestures { offset ->
                    if (!matchState.isPlayerBatting && p.phase == BallPhase.PRE_DELIVERY) {
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        when (p.cameraAngle) {
                            CameraAngle.HIGH_DRONE -> {
                                val nx = (offset.x - w * 0.5f) / (w * 0.045f)
                                val z = (10f + (h * 0.58f - offset.y) / (h * 0.025f)).coerceIn(0.8f, 11.5f)
                                onPitchTap(nx.coerceIn(-0.92f, 0.92f), z)
                            }
                            CameraAngle.BOWLER_RUNUP -> {
                                val ny = ((offset.y - h * 0.36f) / (h * 0.36f)).coerceIn(0.05f, 1.0f)
                                val z = (ny * 12.5f).coerceIn(0.8f, 11.5f)
                                val nx = -(offset.x - w / 2f) / (w * 0.14f)
                                onPitchTap(nx.coerceIn(-0.92f, 0.92f), z)
                            }
                            else -> {
                                val horizonY = h * 0.388f
                                if (offset.y > horizonY + 8f && offset.y < h * 0.88f) {
                                    val ny = ((offset.y - horizonY) / (h * 0.36f)).coerceIn(0.08f, 1.0f)
                                    val z = ((1f - ny) * 15f).coerceIn(0.8f, 11.5f)
                                    val nx = (offset.x - w / 2f) / (w * 0.16f)
                                    onPitchTap(nx.coerceIn(-0.92f, 0.92f), z)
                                }
                            }
                        }
                    }
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val isNight = timeOfDay == TimeOfDay.NIGHT
        val horizonY = when (p.cameraAngle) {
            CameraAngle.BROADCAST -> h * 0.388f
            CameraAngle.BEHIND_BATTER -> h * 0.365f
            CameraAngle.BOWLER_RUNUP -> h * 0.355f
            CameraAngle.HIGH_DRONE -> h * 0.56f
        }
        val timeSec = (System.nanoTime() * 1e-9f)

        fun project(wx: Float, wy: Float, wz: Float): Projected? {
            return when (p.cameraAngle) {
                CameraAngle.BROADCAST -> {
                    val camZ = -4.2f
                    val kY = 1.415f * h
                    val kX = 0.415f * w
                    val dz = wz - camZ
                    if (dz <= 0.35f) return null
                    val sx = w * 0.5f + (wx * kX) / dz
                    val sy = horizonY + (kY - wy * kY * 0.525f) / dz
                    val scale = (kY * 0.525f) / dz
                    Projected(sx, sy, scale)
                }
                CameraAngle.BEHIND_BATTER -> {
                    val camZ = -2.35f
                    val kY = 1.06f * h
                    val kX = 0.44f * w
                    val dz = wz - camZ
                    if (dz <= 0.35f) return null
                    val sx = w * 0.5f + (wx * kX) / dz
                    val sy = horizonY + (kY - wy * kY * 0.58f) / dz
                    val scale = (kY * 0.58f) / dz
                    Projected(sx, sy, scale)
                }
                CameraAngle.BOWLER_RUNUP -> {
                    val camZ = CricketPhysics.PITCH_LENGTH + 4.8f
                    val kY = 1.42f * h
                    val kX = 0.40f * w
                    val dz = camZ - wz
                    if (dz <= 0.35f) return null
                    val sx = w * 0.5f + (-wx * kX) / dz
                    val sy = horizonY + (kY - wy * kY * 0.54f) / dz
                    val scale = (kY * 0.54f) / dz
                    Projected(sx, sy, scale)
                }
                CameraAngle.HIGH_DRONE -> {
                    // Aerial top-angled hawk-eye overview with clear field spread
                    val scaleX = w * 0.0112f
                    val scaleZ = h * 0.0086f
                    val sx = w * 0.5f + wx * scaleX
                    val sy = horizonY - (wz - 10f) * scaleZ - wy * 10f
                    Projected(sx, sy, (scaleX * 1.45f).coerceIn(11f, 22f))
                }
            }
        }

        // 0. Alternate Camera Ground Graphics (Bowler POV & Aerial Drone get crisp pitch + boundary + 30-yard circle)
        if (p.cameraAngle == CameraAngle.HIGH_DRONE) {
            // Mowed aerial stadium turf with stripes
            val turfBg = if (isNight) Color(0xFF0B3A26) else Color(0xFF1E6E3B)
            val turfStripe = if (isNight) Color(0xFF0E472F) else Color(0xFF257D44)
            drawRect(turfBg, Offset.Zero, Size(w, h))
            val stripeW = w / 16f
            for (i in 0..16 step 2) {
                drawRect(turfStripe.copy(alpha = 0.65f), Offset(i * stripeW, 0f), Size(stripeW, h))
            }
            val cx = w * 0.5f
            val cy = horizonY
            // Boundary rope oval
            drawOval(
                color = PureWhite.copy(alpha = 0.85f),
                topLeft = Offset(cx - w * 0.42f, cy - h * 0.41f),
                size = Size(w * 0.84f, h * 0.82f),
                style = Stroke(width = 5f)
            )
            // 30-yard inner circle
            drawOval(
                color = PureWhite.copy(alpha = 0.48f),
                topLeft = Offset(cx - w * 0.21f, cy - h * 0.21f),
                size = Size(w * 0.42f, h * 0.42f),
                style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
            )
            // Pitch clay strip
            val p1 = project(-1.55f, 0f, -1.2f)
            val p2 = project(1.55f, 0f, CricketPhysics.PITCH_LENGTH + 1.2f)
            if (p1 != null && p2 != null) {
                drawRect(
                    color = Color(0xFFCBB182),
                    topLeft = Offset(minOf(p1.x, p2.x), minOf(p1.y, p2.y)),
                    size = Size(abs(p2.x - p1.x), abs(p2.y - p1.y))
                )
                drawLine(PureWhite, Offset(p1.x, project(0f, 0f, 0f)!!.y), Offset(p2.x, project(0f, 0f, 0f)!!.y), 2f)
                drawLine(PureWhite, Offset(p1.x, project(0f, 0f, CricketPhysics.PITCH_LENGTH)!!.y), Offset(p2.x, project(0f, 0f, CricketPhysics.PITCH_LENGTH)!!.y), 2f)
            }
        } else if (p.cameraAngle == CameraAngle.BOWLER_RUNUP) {
            // Subtle crisp pitch guide overlay aligned to bowler-end POV
            val bl = project(-1.52f, 0f, CricketPhysics.PITCH_LENGTH + 1.2f)
            val br = project(1.52f, 0f, CricketPhysics.PITCH_LENGTH + 1.2f)
            val fl = project(-1.52f, 0f, -1.2f)
            val fr = project(1.52f, 0f, -1.2f)
            if (bl != null && br != null && fl != null && fr != null) {
                val strip = Path().apply {
                    moveTo(bl.x, bl.y); lineTo(br.x, br.y); lineTo(fr.x, fr.y); lineTo(fl.x, fl.y); close()
                }
                drawPath(strip, Color(0xFFC8AC7B).copy(alpha = 0.85f))
                drawPath(strip, PureWhite.copy(alpha = 0.55f), style = Stroke(width = 2f))
                val c1l = project(-1.52f, 0f, 1.22f); val c1r = project(1.52f, 0f, 1.22f)
                if (c1l != null && c1r != null) drawLine(PureWhite, Offset(c1l.x, c1l.y), Offset(c1r.x, c1r.y), 2.5f)
                val c2l = project(-1.52f, 0f, CricketPhysics.PITCH_LENGTH - 1.22f); val c2r = project(1.52f, 0f, CricketPhysics.PITCH_LENGTH - 1.22f)
                if (c2l != null && c2r != null) drawLine(PureWhite, Offset(c2l.x, c2l.y), Offset(c2r.x, c2r.y), 2.5f)
            }
        }

        // 1. FLOODLIGHT LENS BLOOM & CROWD CAMERA FLASHES (Broadcast & Batter POV match photo towers)
        if (p.cameraAngle != CameraAngle.HIGH_DRONE) {
            drawFloodlightBloomAndFlashes(w, h, horizonY, isNight, graphics, timeSec, p.crowdExcitement)
        }

        // 2. HAWK-EYE PREDICTED BOUNCE ZONE (when ball is bowled) + BOUNCE IMPACT RING + TARGET RETICLE
        val lengthColor = when (p.predictedLengthLabel) {
            "YORKER" -> ArcadeCoral
            "FULL" -> ArcadeLime
            "GOOD" -> StadiumGoldBright
            "SHORT" -> ArcadeSky
            else -> Color(0xFFFF8A4C)
        }
        if (p.phase == BallPhase.BALL_BOWLED && !p.ballHitBat) {
            val hp = project(p.predictedBounceX, 0.01f, p.predictedBounceZ)
            if (hp != null) {
                val hrx = (hp.scale * 0.44f).coerceIn(10f, 52f)
                val hry = if (p.cameraAngle == CameraAngle.HIGH_DRONE) hrx * 0.85f else hrx * 0.34f
                drawOval(
                    color = lengthColor.copy(alpha = 0.24f),
                    topLeft = Offset(hp.x - hrx, hp.y - hry),
                    size = Size(hrx * 2f, hry * 2f)
                )
                drawOval(
                    color = lengthColor.copy(alpha = 0.92f),
                    topLeft = Offset(hp.x - hrx, hp.y - hry),
                    size = Size(hrx * 2f, hry * 2f),
                    style = Stroke(width = 2.6f)
                )
            }
        }

        if (p.bounceMarkAlpha > 0.02f) {
            val bp = project(p.bounceMarkX, 0.01f, p.bounceMarkZ)
            if (bp != null) {
                val rr = (bp.scale * (0.28f + (1f - p.bounceMarkAlpha) * 0.44f)).coerceIn(7f, 44f)
                val ry = if (p.cameraAngle == CameraAngle.HIGH_DRONE) rr * 0.85f else rr * 0.34f
                drawOval(
                    color = PureWhite.copy(alpha = p.bounceMarkAlpha * 0.72f),
                    topLeft = Offset(bp.x - rr, bp.y - ry),
                    size = Size(rr * 2f, ry * 2f),
                    style = Stroke(width = 2.6f)
                )
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(StadiumGoldBright.copy(alpha = p.bounceMarkAlpha * 0.42f), Color.Transparent),
                        center = Offset(bp.x, bp.y),
                        radius = rr
                    ),
                    topLeft = Offset(bp.x - rr, bp.y - ry),
                    size = Size(rr * 2f, ry * 2f)
                )
            }
        }

        if (showTargetReticle) {
            // Live curved bowling trajectory preview arc before release
            val arcPts = CricketPhysics.previewBowlingArcPoints(
                targetX = p.targetX,
                targetZ = p.targetZ,
                delivery = p.selectedDelivery,
                side = p.bowlingSide,
                curveAmount = p.curveAmount
            )
            for (i in 1 until arcPts.size) {
                val a = project(arcPts[i - 1].x, arcPts[i - 1].y, arcPts[i - 1].z)
                val b = project(arcPts[i].x, arcPts[i].y, arcPts[i].z)
                if (a != null && b != null) {
                    val alpha = (0.35f + 0.55f * (i.toFloat() / arcPts.size)).coerceIn(0.25f, 0.9f)
                    drawLine(
                        color = (if (i > 18) ArcadeSky else ArcadeLime).copy(alpha = alpha),
                        start = Offset(a.x, a.y),
                        end = Offset(b.x, b.y),
                        strokeWidth = if (i % 2 == 0) 3.8f else 2.2f,
                        cap = StrokeCap.Round
                    )
                }
            }

            val tp = project(p.targetX, 0.01f, p.targetZ)
            if (tp != null) {
                val pulse = 0.88f + 0.12f * sin(timeSec * 6f)
                val rx = (tp.scale * 0.60f * pulse).coerceIn(14f, 68f)
                val ry = if (p.cameraAngle == CameraAngle.HIGH_DRONE) rx * 0.85f else rx * 0.34f
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(lengthColor.copy(alpha = 0.48f), StadiumGold.copy(alpha = 0.12f)),
                        center = Offset(tp.x, tp.y),
                        radius = rx
                    ),
                    topLeft = Offset(tp.x - rx, tp.y - ry),
                    size = Size(rx * 2f, ry * 2f)
                )
                drawOval(
                    color = lengthColor,
                    topLeft = Offset(tp.x - rx, tp.y - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 3f)
                )
                drawOval(
                    color = CricketCrimson,
                    topLeft = Offset(tp.x - rx * 0.22f, tp.y - ry * 0.22f),
                    size = Size(rx * 0.44f, ry * 0.44f)
                )
            }
        }

        // 3. BOWLER-END STUMPS & UMPIRE
        drawPhotorealStumpsAt(CricketPhysics.PITCH_LENGTH, broken = false, zingGlow = 0f, isNight = isNight, ::project)
        val umpireProj = project(1.18f, 0f, CricketPhysics.PITCH_LENGTH + 2.4f)
        if (umpireProj != null) {
            drawUmpire(umpireProj, isNight)
        }

        // 4. FIELDERS (depth-sorted depending on camera direction)
        val sortedFielders = if (p.cameraAngle == CameraAngle.BOWLER_RUNUP) {
            p.fielders.sortedBy { it.z }
        } else {
            p.fielders.sortedByDescending { it.z }
        }
        sortedFielders.forEach { f ->
            val fp = project(f.x, 0f, f.z)
            if (fp != null && fp.x in -60f..(w + 60f) && fp.y in -40f..(h + 60f)) {
                drawPhotoGroundedAthlete(
                    p = fp,
                    jerseyColor = bowlTeam.primaryColor,
                    secondaryColor = bowlTeam.secondaryColor,
                    accentColor = bowlTeam.accentColor,
                    skinColor = Color(0xFFC68642),
                    isKeeper = f.isKeeper,
                    isDiving = f.isDiving,
                    stride = f.runCycle,
                    batProgress = null,
                    armAngle = null,
                    isNight = isNight
                )
            }
        }

        // 5. BOWLER
        val bowlerProj = project(p.bowlerX, 0f, p.bowlerZ)
        if (bowlerProj != null) {
            drawPhotoGroundedAthlete(
                p = bowlerProj,
                jerseyColor = bowlTeam.primaryColor,
                secondaryColor = bowlTeam.secondaryColor,
                accentColor = bowlTeam.accentColor,
                skinColor = Color(0xFFD29563),
                isKeeper = false,
                isDiving = false,
                stride = p.bowlerStride,
                batProgress = null,
                armAngle = if (p.phase == BallPhase.RUN_UP) p.bowlerArmAngle else 0f,
                isNight = isNight
            )
        }

        // 6. NON-STRIKER
        val nsProj = project(0.92f, 0f, p.nonStrikerZ)
        if (nsProj != null) {
            drawPhotoGroundedAthlete(
                p = nsProj,
                jerseyColor = batTeam.primaryColor,
                secondaryColor = batTeam.secondaryColor,
                accentColor = batTeam.accentColor,
                skinColor = Color(0xFFC68642),
                isKeeper = false,
                isDiving = false,
                stride = if (p.runningBetweenWickets) p.runTripProgress * 18f else 0f,
                batProgress = 0f,
                armAngle = null,
                isNight = isNight,
                hasPads = true
            )
        }

        // 7. HAWK-EYE STYLE BALL TRACKING ARC & SPEED-STREAK RIBBON
        if (p.ballTrail.size > 1) {
            for (i in 1 until p.ballTrail.size) {
                val a = project(p.ballTrail[i - 1].x, p.ballTrail[i - 1].y, p.ballTrail[i - 1].z)
                val b = project(p.ballTrail[i].x, p.ballTrail[i].y, p.ballTrail[i].z)
                if (a != null && b != null) {
                    val frac = i.toFloat() / p.ballTrail.size
                    val coreColor = when {
                        p.ballHitBat && p.lastTiming == TimingRating.PERFECT -> StadiumGoldBright
                        p.ballHitBat -> Color(0xFF69F0AE)
                        else -> Color(0xFFFFF8E1)
                    }
                    val widthBase = (b.scale * 0.056f * frac).coerceIn(2f, 12f)
                    if (graphics != GraphicsQuality.LOW) {
                        drawLine(
                            color = coreColor.copy(alpha = frac * 0.28f),
                            start = Offset(a.x, a.y),
                            end = Offset(b.x, b.y),
                            strokeWidth = widthBase * 2.2f,
                            cap = StrokeCap.Round
                        )
                    }
                    drawLine(
                        color = coreColor.copy(alpha = frac * 0.88f),
                        start = Offset(a.x, a.y),
                        end = Offset(b.x, b.y),
                        strokeWidth = widthBase,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // 8. PHOTOREALISTIC GLOSSY LEATHER CRICKET BALL + BOUNCE LIGHT + SHADOW
        val ballShadow = project(p.ballX, 0.01f, p.ballZ)
        val ballPos = project(p.ballX, p.ballY, p.ballZ)
        if (ballShadow != null) {
            val fade = (1f / (1f + p.ballY * 0.30f)).coerceIn(0.22f, 1f)
            val sr = (ballShadow.scale * 0.12f * fade).coerceIn(3f, 22f)
            drawOval(
                brush = Brush.radialGradient(
                    listOf(Color.Black.copy(alpha = 0.56f * fade), Color.Transparent),
                    center = Offset(ballShadow.x, ballShadow.y),
                    radius = sr
                ),
                topLeft = Offset(ballShadow.x - sr, ballShadow.y - sr * 0.38f),
                size = Size(sr * 2f, sr * 0.76f)
            )
        }
        if (ballPos != null) {
            val br = (ballPos.scale * 0.075f).coerceIn(4f, 17f)
            if (isNight && graphics == GraphicsQuality.HIGH) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(ballPos.x, ballPos.y),
                        radius = br * 2.3f
                    ),
                    radius = br * 2.3f,
                    center = Offset(ballPos.x, ballPos.y)
                )
            }
            // Dual-hemisphere shaded crimson leather sphere (warm floodlight top, subtle dark bottom)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFFFF8A8E),
                    0.30f to CricketCrimson,
                    0.76f to Color(0xFF780C11),
                    1.0f to Color(0xFF340305),
                    center = Offset(ballPos.x - br * 0.34f, ballPos.y - br * 0.36f),
                    radius = br * 1.48f
                ),
                radius = br,
                center = Offset(ballPos.x, ballPos.y)
            )
            val spinAngle = (timeSec * 400f) % 360f
            drawArc(
                color = PureWhite.copy(alpha = 0.94f),
                startAngle = spinAngle,
                sweepAngle = 152f,
                useCenter = false,
                topLeft = Offset(ballPos.x - br * 0.70f, ballPos.y - br * 0.70f),
                size = Size(br * 1.40f, br * 1.40f),
                style = Stroke(width = (br * 0.14f).coerceAtLeast(1.1f))
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.80f),
                radius = (br * 0.20f).coerceAtLeast(1.1f),
                center = Offset(ballPos.x - br * 0.34f, ballPos.y - br * 0.36f)
            )
        }

        // 9. STRIKER BATSMAN (grounded right on the real near popping crease!)
        val batProj = project(p.batsmanX - 0.18f, 0f, p.batsmanZ)
        if (batProj != null) {
            drawPhotoGroundedAthlete(
                p = batProj,
                jerseyColor = batTeam.primaryColor,
                secondaryColor = batTeam.secondaryColor,
                accentColor = batTeam.accentColor,
                skinColor = Color(0xFFC68642),
                isKeeper = false,
                isDiving = false,
                stride = if (p.runningBetweenWickets) p.runTripProgress * 18f else 0f,
                batProgress = p.batsmanSwingProgress,
                armAngle = null,
                isStriker = true,
                hasPads = true,
                shotType = p.batsmanShot,
                isNight = isNight
            )
        }

        // 10. STRIKER-END ZING LED STUMPS & TUMBLING DEBRIS (sitting on real painted bowling crease!)
        if (!p.stumpsBroken) {
            drawPhotorealStumpsAt(0f, broken = false, zingGlow = 0f, isNight = isNight, ::project)
        } else {
            val baseP = project(0f, 0.36f, 0f)
            if (baseP != null) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFFF5252).copy(alpha = 0.72f), StadiumGoldBright.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(baseP.x, baseP.y),
                        radius = baseP.scale * 0.90f
                    ),
                    radius = baseP.scale * 0.90f,
                    center = Offset(baseP.x, baseP.y)
                )
            }
            p.stumpDebris.forEach { d ->
                val dp = project(d.x, d.y, d.z)
                if (dp != null) {
                    withTransform({
                        rotate(degrees = d.rot * 57f, pivot = Offset(dp.x, dp.y))
                    }) {
                        val len = if (d.isBail) dp.scale * 0.22f else dp.scale * 0.78f
                        val thick = (dp.scale * 0.044f).coerceIn(2.5f, 10f)
                        drawLine(
                            color = if (d.isBail) Color(0xFFFF5252) else StumpWood,
                            start = Offset(dp.x, dp.y - len * 0.5f),
                            end = Offset(dp.x, dp.y + len * 0.5f),
                            strokeWidth = thick * 1.35f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = if (d.isBail) Color(0xFFFFF59D) else Color(0xFFF3D5A5),
                            start = Offset(dp.x, dp.y - len * 0.44f),
                            end = Offset(dp.x, dp.y + len * 0.44f),
                            strokeWidth = thick * 0.5f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        // 11. DUST & CELEBRATION PARTICLES
        if (graphics.showParticles) {
            p.particles.forEach { pt ->
                val pp = project(pt.x, pt.y, pt.z)
                if (pp != null) {
                    val alpha = (1f - pt.life / pt.maxLife).coerceIn(0f, 1f)
                    drawCircle(
                        color = pt.color.copy(alpha = alpha),
                        radius = (pt.size * (0.45f + 0.55f * alpha)).coerceIn(2f, 14f),
                        center = Offset(pp.x, pp.y)
                    )
                }
            }
        }

        // 12. SUBTLE CINEMATIC BROADCAST VIGNETTE
        if (graphics != GraphicsQuality.LOW) {
            drawRect(
                brush = Brush.radialGradient(
                    0.58f to Color.Transparent,
                    1.0f to Color.Black.copy(alpha = if (isNight) 0.36f else 0.16f),
                    center = Offset(w * 0.5f, h * 0.50f),
                    radius = maxOf(w, h) * 0.72f
                ),
                topLeft = Offset.Zero,
                size = Size(w, h)
            )
        }
    }
}

private data class Projected(val x: Float, val y: Float, val scale: Float)

private fun DrawScope.drawFloodlightBloomAndFlashes(
    w: Float,
    h: Float,
    horizonY: Float,
    isNight: Boolean,
    graphics: GraphicsQuality,
    timeSec: Float,
    excitement: Float
) {
    if (isNight && graphics.showLightCones) {
        // Coordinates matched precisely to the 4 real floodlight banks in img_broadcast_pitch.jpg
        val towers = listOf(
            Offset(w * 0.075f, h * 0.050f),
            Offset(w * 0.375f, h * 0.165f),
            Offset(w * 0.625f, h * 0.165f),
            Offset(w * 0.955f, h * 0.045f)
        )
        towers.forEachIndexed { idx, pt ->
            val pulse = 0.92f + 0.08f * sin(timeSec * 2.2f + idx)
            val rad = if (idx == 0 || idx == 3) w * 0.13f else w * 0.08f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(FloodlightGlow.copy(alpha = 0.34f * pulse), FloodlightGlow.copy(alpha = 0.06f), Color.Transparent),
                    center = pt,
                    radius = rad
                ),
                radius = rad,
                center = pt
            )
        }
    }

    // Dynamic stadium camera flashes in the packed stands on boundaries/wickets
    if (excitement > 0.30f && graphics != GraphicsQuality.LOW) {
        val flashes = (excitement * 18).toInt()
        for (i in 0 until flashes) {
            val fx = (sin(timeSec * 12f + i * 3.7f) * 0.5f + 0.5f) * w
            val fy = horizonY * (0.50f + (cos(timeSec * 8f + i * 2.1f) * 0.5f + 0.5f) * 0.44f)
            drawCircle(Color.White.copy(alpha = 0.72f * excitement), radius = 3.2f, center = Offset(fx, fy))
        }
    }
}

private fun DrawScope.drawPhotorealStumpsAt(
    z: Float,
    broken: Boolean,
    zingGlow: Float,
    isNight: Boolean,
    project: (Float, Float, Float) -> Projected?
) {
    if (broken) return
    val stumpXs = listOf(-0.145f, 0f, 0.145f)
    // Soft grounded shadow onto the real clay photo
    stumpXs.forEach { sx ->
        val b = project(sx, 0f, z)
        val sh = project(sx + if (isNight) 0.46f else 0.55f, 0f, z - 0.12f)
        if (b != null && sh != null) {
            drawLine(
                Color.Black.copy(alpha = 0.34f),
                Offset(b.x, b.y),
                Offset(sh.x, sh.y),
                strokeWidth = (b.scale * 0.04f).coerceIn(2f, 7f),
                cap = StrokeCap.Round
            )
        }
    }
    // Shaded 3D wooden stumps with warm floodlight specular rim
    stumpXs.forEach { sx ->
        val b = project(sx, 0f, z)
        val t = project(sx, CricketPhysics.STUMP_HEIGHT, z)
        if (b != null && t != null) {
            val sw = (b.scale * 0.042f).coerceIn(2.6f, 9f)
            drawLine(StumpWoodDark, Offset(b.x, b.y), Offset(t.x, t.y), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(
                if (zingGlow > 0f) Color(0xFFFF5252) else Color(0xFFF6DFB8),
                Offset(b.x - sw * 0.18f, b.y),
                Offset(t.x - sw * 0.18f, t.y),
                strokeWidth = sw * 0.42f,
                cap = StrokeCap.Round
            )
        }
    }
    // Double bails
    val bl = project(-0.15f, CricketPhysics.STUMP_HEIGHT, z)
    val bm = project(0f, CricketPhysics.STUMP_HEIGHT + 0.015f, z)
    val br = project(0.15f, CricketPhysics.STUMP_HEIGHT, z)
    if (bl != null && bm != null && br != null) {
        val bw = (bl.scale * 0.026f).coerceIn(2f, 5f)
        drawLine(Color(0xFFBC6C25), Offset(bl.x, bl.y), Offset(bm.x, bm.y), strokeWidth = bw * 1.15f, cap = StrokeCap.Round)
        drawLine(StadiumGoldBright, Offset(bl.x, bl.y - 1f), Offset(bm.x, bm.y - 1f), strokeWidth = bw * 0.55f, cap = StrokeCap.Round)
        drawLine(Color(0xFFBC6C25), Offset(bm.x, bm.y), Offset(br.x, br.y), strokeWidth = bw * 1.15f, cap = StrokeCap.Round)
        drawLine(StadiumGoldBright, Offset(bm.x, bm.y - 1f), Offset(br.x, br.y - 1f), strokeWidth = bw * 0.55f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawUmpire(p: Projected, isNight: Boolean) {
    val s = p.scale
    val hTotal = s * 1.72f
    drawOval(
        brush = Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent), Offset(p.x + s * 0.12f, p.y), s * 0.46f),
        topLeft = Offset(p.x - s * 0.34f, p.y - s * 0.09f),
        size = Size(s * 0.90f, s * 0.22f)
    )
    val hipY = p.y - hTotal * 0.42f
    val shoulderY = p.y - hTotal * 0.78f
    val headY = p.y - hTotal * 0.90f
    val lw = (s * 0.11f).coerceIn(2f, 12f)
    drawLine(Color(0xFF1A1E24), Offset(p.x - s * 0.10f, hipY), Offset(p.x - s * 0.11f, p.y), strokeWidth = lw, cap = StrokeCap.Round)
    drawLine(Color(0xFF1A1E24), Offset(p.x + s * 0.10f, hipY), Offset(p.x + s * 0.11f, p.y), strokeWidth = lw, cap = StrokeCap.Round)
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFFCFD8DC), PureWhite, Color(0xFFB0BEC5))),
        topLeft = Offset(p.x - s * 0.22f, shoulderY),
        size = Size(s * 0.44f, hipY - shoulderY + s * 0.06f),
        cornerRadius = CornerRadius(s * 0.1f, s * 0.1f)
    )
    val hr = (s * 0.15f).coerceIn(2.5f, 17f)
    drawCircle(Color(0xFFC68642), radius = hr, center = Offset(p.x, headY))
    drawOval(
        color = if (isNight) Color(0xFFDCE4E8) else PureWhite,
        topLeft = Offset(p.x - hr * 1.68f, headY - hr * 0.72f),
        size = Size(hr * 3.36f, hr * 0.56f)
    )
}

private fun DrawScope.drawPhotoGroundedAthlete(
    p: Projected,
    jerseyColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    skinColor: Color,
    isKeeper: Boolean,
    isDiving: Boolean,
    stride: Float,
    batProgress: Float?,
    armAngle: Float?,
    isStriker: Boolean = false,
    hasPads: Boolean = false,
    shotType: ShotType = ShotType.STRAIGHT_DRIVE,
    isNight: Boolean = true
) {
    val s = p.scale
    val hTotal = if (isKeeper) s * 1.18f else s * 1.76f
    val headR = (s * 0.155f).coerceIn(2.8f, 20f)
    val legSwing = sin(stride) * s * 0.16f
    val diveTilt = if (isDiving) 48f else 0f

    // Realistic soft multi-layer AO + directional stadium shadow anchored onto the real turf/clay photo
    val shDx = if (isNight) s * 0.34f else s * 0.50f
    drawOval(
        brush = Brush.radialGradient(
            listOf(Color.Black.copy(alpha = 0.50f), Color.Black.copy(alpha = 0.18f), Color.Transparent),
            center = Offset(p.x + shDx * 0.25f, p.y),
            radius = s * 0.56f
        ),
        topLeft = Offset(p.x - s * 0.38f, p.y - s * 0.09f),
        size = Size(s * 0.96f, s * 0.24f)
    )

    withTransform({
        rotate(degrees = diveTilt, pivot = Offset(p.x, p.y))
    }) {
        val hipY = p.y - hTotal * 0.44f
        val shoulderY = p.y - hTotal * 0.78f
        val headY = p.y - hTotal * 0.90f

        val lFootX = p.x - s * 0.13f + legSwing
        val rFootX = p.x + s * 0.13f - legSwing

        // White spikes / shoes
        val shoeR = (s * 0.072f).coerceIn(1.5f, 9.5f)
        drawOval(Color(0xFFECEFF1), Offset(lFootX - shoeR * 1.25f, p.y - shoeR * 0.72f), Size(shoeR * 2.5f, shoeR * 1.2f))
        drawOval(Color(0xFFECEFF1), Offset(rFootX - shoeR * 1.25f, p.y - shoeR * 0.72f), Size(shoeR * 2.5f, shoeR * 1.2f))

        // Articulated trousers with rim highlight
        val legW = (s * 0.12f).coerceIn(2.2f, 15f)
        drawLine(secondaryColor, Offset(p.x - s * 0.115f, hipY), Offset(lFootX, p.y - shoeR * 0.3f), strokeWidth = legW, cap = StrokeCap.Round)
        drawLine(jerseyColor, Offset(p.x + s * 0.115f, hipY), Offset(rFootX, p.y - shoeR * 0.3f), strokeWidth = legW, cap = StrokeCap.Round)

        // Sculpted white batting/keeping pads with ribbed straps
        if (hasPads || isKeeper) {
            val padW = (s * 0.148f).coerceIn(3f, 18f)
            val kneeY = p.y - hTotal * 0.35f
            listOf(p.x - s * 0.12f + legSwing * 0.5f, p.x + s * 0.12f - legSwing * 0.5f).forEach { px ->
                drawLine(Color(0xFFECEFF1), Offset(px, kneeY), Offset(px, p.y - s * 0.06f), strokeWidth = padW, cap = StrokeCap.Round)
                drawLine(Color(0xFFCFD8DC), Offset(px + padW * 0.18f, kneeY), Offset(px + padW * 0.18f, p.y - s * 0.06f), strokeWidth = padW * 0.30f, cap = StrokeCap.Round)
                drawLine(accentColor.copy(alpha = 0.85f), Offset(px - padW * 0.44f, kneeY + s * 0.04f), Offset(px + padW * 0.44f, kneeY + s * 0.04f), strokeWidth = (s * 0.028f).coerceAtLeast(1.1f))
                drawLine(Color(0xFFB0BEC5), Offset(px - padW * 0.46f, kneeY + (p.y - kneeY) * 0.38f), Offset(px + padW * 0.46f, kneeY + (p.y - kneeY) * 0.38f), strokeWidth = (s * 0.024f).coerceAtLeast(1f))
            }
        }

        // Athletic jersey torso with bold ink contour & stadium rim lighting
        val torsoW = s * 0.46f
        val torsoH = hipY - shoulderY + s * 0.06f
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(secondaryColor, jerseyColor, jerseyColor, secondaryColor),
                startX = p.x - torsoW * 0.5f,
                endX = p.x + torsoW * 0.5f
            ),
            topLeft = Offset(p.x - torsoW * 0.5f, shoulderY),
            size = Size(torsoW, torsoH),
            cornerRadius = CornerRadius(s * 0.12f, s * 0.12f)
        )
        drawRoundRect(
            color = ArcadeInk.copy(alpha = 0.85f),
            topLeft = Offset(p.x - torsoW * 0.5f, shoulderY),
            size = Size(torsoW, torsoH),
            cornerRadius = CornerRadius(s * 0.12f, s * 0.12f),
            style = Stroke(width = (s * 0.028f).coerceIn(1.2f, 3.6f))
        )
        // Top floodlight shoulder rim sheen
        drawLine(Color.White.copy(alpha = 0.28f), Offset(p.x - torsoW * 0.42f, shoulderY + s * 0.02f), Offset(p.x + torsoW * 0.42f, shoulderY + s * 0.02f), strokeWidth = (s * 0.03f).coerceAtLeast(1f))
        drawLine(accentColor, Offset(p.x - torsoW * 0.44f, shoulderY + s * 0.075f), Offset(p.x + torsoW * 0.44f, shoulderY + s * 0.075f), strokeWidth = (s * 0.058f).coerceAtLeast(1.4f))
        drawLine(accentColor.copy(alpha = 0.72f), Offset(p.x - torsoW * 0.36f, hipY - s * 0.06f), Offset(p.x + torsoW * 0.36f, shoulderY + s * 0.22f), strokeWidth = (s * 0.038f).coerceAtLeast(1.1f))

        // Arms
        if (armAngle != null) {
            val rad = Math.toRadians(armAngle.toDouble()).toFloat()
            val handX = p.x + s * 0.24f + sin(rad) * s * 0.38f
            val handY = shoulderY - cos(rad) * s * 0.38f
            drawLine(jerseyColor, Offset(p.x + s * 0.20f, shoulderY + s * 0.05f), Offset((p.x + handX) * 0.5f + s * 0.09f, (shoulderY + handY) * 0.5f), strokeWidth = (s * 0.088f).coerceIn(2f, 10.5f), cap = StrokeCap.Round)
            drawLine(skinColor, Offset((p.x + handX) * 0.5f + s * 0.09f, (shoulderY + handY) * 0.5f), Offset(handX, handY), strokeWidth = (s * 0.072f).coerceIn(2f, 8.5f), cap = StrokeCap.Round)
        } else if (!isStriker) {
            drawLine(skinColor, Offset(p.x - torsoW * 0.46f, shoulderY + s * 0.08f), Offset(p.x - torsoW * 0.55f, hipY - legSwing * 0.4f), strokeWidth = (s * 0.066f).coerceIn(1.8f, 8f), cap = StrokeCap.Round)
            drawLine(skinColor, Offset(p.x + torsoW * 0.46f, shoulderY + s * 0.08f), Offset(p.x + torsoW * 0.55f, hipY + legSwing * 0.4f), strokeWidth = (s * 0.066f).coerceIn(1.8f, 8f), cap = StrokeCap.Round)
        }

        // Helmet / Head with bold ink contour & floodlight highlight
        if (isStriker) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.34f), jerseyColor, secondaryColor),
                    center = Offset(p.x - headR * 0.3f, headY - headR * 0.38f),
                    radius = headR * 1.42f
                ),
                radius = headR * 1.06f,
                center = Offset(p.x, headY)
            )
            drawCircle(
                color = ArcadeInk,
                radius = headR * 1.06f,
                center = Offset(p.x, headY),
                style = Stroke(width = (s * 0.028f).coerceIn(1.2f, 3.6f))
            )
            drawArc(
                color = Color(0xFFCFD8DC),
                startAngle = 195f, sweepAngle = 150f, useCenter = false,
                topLeft = Offset(p.x - headR * 1.06f, headY - headR * 0.72f),
                size = Size(headR * 2.12f, headR * 1.4f),
                style = Stroke(width = (s * 0.025f).coerceAtLeast(1.3f))
            )
            drawArc(
                color = ArcadeInk,
                startAngle = 210f, sweepAngle = 120f, useCenter = false,
                topLeft = Offset(p.x - headR, headY - headR * 0.9f),
                size = Size(headR * 2f, headR * 1.2f),
                style = Stroke(width = (s * 0.032f).coerceAtLeast(1.5f))
            )
        } else {
            drawCircle(skinColor, radius = headR, center = Offset(p.x, headY))
            drawCircle(ArcadeInk.copy(alpha = 0.8f), radius = headR, center = Offset(p.x, headY), style = Stroke(width = (s * 0.024f).coerceIn(1f, 3f)))
            drawArc(
                color = jerseyColor,
                startAngle = 180f, sweepAngle = 180f, useCenter = true,
                topLeft = Offset(p.x - headR * 1.04f, headY - headR * 1.08f),
                size = Size(headR * 2.08f, headR * 1.28f)
            )
        }

        // Willow cricket bat with crisp ink contour, gloves & dynamic swing ribbon
        if (batProgress != null) {
            val startAngle = when (shotType) {
                ShotType.DEFEND -> -14f
                ShotType.STRAIGHT_DRIVE -> -58f
                ShotType.COVER_DRIVE -> -78f
                ShotType.PULL -> 118f
                ShotType.SWEEP -> 88f
                ShotType.LOFT -> -96f
            }
            val sweepTotal = when (shotType) {
                ShotType.DEFEND -> 26f
                ShotType.STRAIGHT_DRIVE -> 130f
                ShotType.COVER_DRIVE -> 140f
                ShotType.PULL -> -196f
                ShotType.SWEEP -> -175f
                ShotType.LOFT -> 192f
            }
            val baseAngle = if (isStriker) startAngle + batProgress * sweepTotal else 12f
            val rad = Math.toRadians(baseAngle.toDouble()).toFloat()
            val gripX = p.x + s * 0.20f
            val gripY = shoulderY + s * 0.25f
            val batLen = s * 0.86f
            val tipX = gripX + sin(rad) * batLen
            val tipY = gripY + cos(rad) * batLen

            if (isStriker && batProgress in 0.08f..0.92f) {
                val arcR = batLen * 0.90f
                drawArc(
                    color = ArcadeLimeBright.copy(alpha = (1f - batProgress) * 0.55f),
                    startAngle = 90f - baseAngle,
                    sweepAngle = if (sweepTotal > 0) -40f else 40f,
                    useCenter = false,
                    topLeft = Offset(gripX - arcR, gripY - arcR),
                    size = Size(arcR * 2f, arcR * 2f),
                    style = Stroke(width = (s * 0.14f).coerceIn(4f, 18f), cap = StrokeCap.Round)
                )
            }

            drawCircle(PureWhite, radius = (s * 0.064f).coerceAtLeast(2.2f), center = Offset(gripX, gripY))
            drawCircle(ArcadeInk, radius = (s * 0.064f).coerceAtLeast(2.2f), center = Offset(gripX, gripY), style = Stroke(width = (s * 0.02f).coerceAtLeast(1f)))

            val bladeW = (s * 0.132f).coerceIn(3.5f, 16f)
            drawLine(ArcadeInk, Offset(gripX, gripY), Offset(tipX, tipY), strokeWidth = bladeW * 1.24f, cap = StrokeCap.Round)
            drawLine(Color(0xFFC29B59), Offset(gripX, gripY), Offset(tipX, tipY), strokeWidth = bladeW, cap = StrokeCap.Round)
            drawLine(Color(0xFFF3DCA9), Offset(gripX - 1.5f, gripY), Offset(tipX - 1.5f, tipY), strokeWidth = bladeW * 0.46f, cap = StrokeCap.Round)
            drawLine(Color(0xFF1F2933), Offset(tipX - sin(rad) * bladeW * 0.5f, tipY - cos(rad) * bladeW * 0.5f), Offset(tipX, tipY), strokeWidth = bladeW * 0.95f, cap = StrokeCap.Round)
            drawLine(Color(0xFF181818), Offset(gripX, gripY), Offset(gripX + (tipX - gripX) * 0.28f, gripY + (tipY - gripY) * 0.28f), strokeWidth = (s * 0.062f).coerceIn(1.8f, 8f), cap = StrokeCap.Round)
        }
    }
}
