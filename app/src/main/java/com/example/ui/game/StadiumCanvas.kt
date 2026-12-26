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
import androidx.compose.ui.text.rememberTextMeasurer
import com.example.data.*
import com.example.engine.CricketPhysics
import com.example.ui.theme.*
import kotlin.math.*

/**
 * Full real-time stylized 3D cricket broadcast canvas matching the video aesthetic:
 *  - Parallax twilight stadium environment (skyline, harbor crane, floodlights, packed crowd, marquee, LED boards, mowed grass, clay pitch, fireworks)
 *  - Smooth upward sky-tilt tracking when a hit ball soars high past the floodlights
 *  - Bold cel-shaded ink-outlined hero batter in 3/4 stance beside high-contrast white stumps & red bails
 *  - Crisp glowing white ball & tapered comet speed-ribbon trail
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
    val isRedBall = matchState.config.format.isRedBall
    val batJerseyPrimary = if (isRedBall) Color(0xFFF6F4EA) else batTeam.primaryColor
    val batJerseySecondary = if (isRedBall) Color(0xFFE5DFCE) else batTeam.secondaryColor
    val batJerseyAccent = if (isRedBall) Color(0xFF9E1B1E) else batTeam.accentColor
    val bowlJerseyPrimary = if (isRedBall) Color(0xFFF4F2E8) else bowlTeam.primaryColor
    val bowlJerseySecondary = if (isRedBall) Color(0xFFDDE0E6) else bowlTeam.secondaryColor
    val bowlJerseyAccent = if (isRedBall) Color(0xFF1A2B4C) else bowlTeam.accentColor
    val p = matchState.physics
    val showTargetReticle = (!matchState.isPlayerBatting && p.phase == BallPhase.PRE_DELIVERY) ||
        matchState.config.mode == MatchMode.PRACTICE_BOWLING
    val textMeasurer = rememberTextMeasurer()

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
                                val horizonY = h * 0.42f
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
        val isNight = timeOfDay == TimeOfDay.NIGHT && !isRedBall
        val timeSec = (System.nanoTime() * 1e-9f)

        // Smooth camera sky-tilt when a lofted hit climbs high into the night sky (just like the video!)
        val hitSkyBoost = if (p.ballHitBat && p.phase == BallPhase.BALL_IN_PLAY && p.cameraAngle != CameraAngle.HIGH_DRONE) {
            ((p.ballY - 1.2f) / 8.5f).coerceIn(0f, 1f) * h * 0.34f
        } else {
            0f
        }

        val baseHorizonY = when (p.cameraAngle) {
            CameraAngle.BROADCAST -> h * 0.42f
            CameraAngle.BEHIND_BATTER -> h * 0.388f
            CameraAngle.BOWLER_RUNUP -> h * 0.41f
            CameraAngle.HIGH_DRONE -> h * 0.56f
        }
        val horizonY = baseHorizonY + hitSkyBoost
        val dynamicFollowX = if (p.ballHitBat && p.phase == BallPhase.BALL_IN_PLAY) (p.ballX * 0.015f).coerceIn(-0.45f, 0.45f) else 0f
        val panPx = -(p.cameraPanX + dynamicFollowX) * (w * 0.14f)
        val isSixFlash = p.ballCrossedBoundary && p.lastShotDistanceMeters >= 58f

        fun project(wx: Float, wy: Float, wz: Float): StadiumProjected? {
            return when (p.cameraAngle) {
                CameraAngle.BROADCAST -> {
                    val camZ = -4.2f
                    val kY = 1.44f * h
                    val kX = 0.44f * w
                    val dz = wz - camZ
                    if (dz <= 0.35f) return null
                    val sx = w * 0.5f + panPx * 0.18f + (wx * kX) / dz
                    val sy = horizonY + (kY - wy * kY * 0.54f) / dz
                    val scale = (kY * 0.54f) / dz
                    StadiumProjected(sx, sy, scale)
                }
                CameraAngle.BEHIND_BATTER -> {
                    val camZ = -2.9f
                    val kY = 1.24f * h
                    val kX = 0.48f * w
                    val dz = wz - camZ
                    if (dz <= 0.35f) return null
                    // Slight left-bias framing so the striker stands crisp on the left with open pitch ahead
                    val sx = w * 0.53f + panPx * 0.18f + (wx * kX) / dz
                    val sy = horizonY + (kY - wy * kY * 0.56f) / dz
                    val scale = (kY * 0.56f) / dz
                    StadiumProjected(sx, sy, scale)
                }
                CameraAngle.BOWLER_RUNUP -> {
                    val camZ = CricketPhysics.PITCH_LENGTH + 4.8f
                    val kY = 1.44f * h
                    val kX = 0.42f * w
                    val dz = camZ - wz
                    if (dz <= 0.35f) return null
                    val sx = w * 0.5f + panPx * 0.18f + (-wx * kX) / dz
                    val sy = horizonY + (kY - wy * kY * 0.54f) / dz
                    val scale = (kY * 0.54f) / dz
                    StadiumProjected(sx, sy, scale)
                }
                CameraAngle.HIGH_DRONE -> {
                    val scaleX = w * 0.0112f
                    val scaleZ = h * 0.0086f
                    val sx = w * 0.5f + wx * scaleX
                    val sy = horizonY - (wz - 10f) * scaleZ - wy * 10f
                    StadiumProjected(sx, sy, (scaleX * 1.45f).coerceIn(11f, 22f))
                }
            }
        }

        // 0. FULL REAL-TIME STYLIZED 3D STADIUM OR AERIAL DRONE TURF
        if (p.cameraAngle == CameraAngle.HIGH_DRONE) {
            val turfBg = if (isNight) Color(0xFF144D28) else Color(0xFF28823B)
            val turfStripe = if (isNight) Color(0xFF1D6234) else Color(0xFF339647)
            drawRect(turfBg, Offset.Zero, Size(w, h))
            val stripeW = w / 16f
            for (i in 0..16 step 2) {
                drawRect(turfStripe.copy(alpha = 0.72f), Offset(i * stripeW, 0f), Size(stripeW, h))
            }
            val cx = w * 0.5f
            val cy = horizonY
            drawOval(
                color = PureWhite.copy(alpha = 0.90f),
                topLeft = Offset(cx - w * 0.42f, cy - h * 0.41f),
                size = Size(w * 0.84f, h * 0.82f),
                style = Stroke(width = 5f)
            )
            drawOval(
                color = PureWhite.copy(alpha = 0.50f),
                topLeft = Offset(cx - w * 0.21f, cy - h * 0.21f),
                size = Size(w * 0.42f, h * 0.42f),
                style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
            )
            val p1 = project(-1.55f, 0f, -1.2f)
            val p2 = project(1.55f, 0f, CricketPhysics.PITCH_LENGTH + 1.2f)
            if (p1 != null && p2 != null) {
                drawRect(
                    color = Color(0xFFD6B985),
                    topLeft = Offset(minOf(p1.x, p2.x), minOf(p1.y, p2.y)),
                    size = Size(abs(p2.x - p1.x), abs(p2.y - p1.y))
                )
                drawLine(PureWhite, Offset(p1.x, project(0f, 0f, 0f)!!.y), Offset(p2.x, project(0f, 0f, 0f)!!.y), 2f)
                drawLine(PureWhite, Offset(p1.x, project(0f, 0f, CricketPhysics.PITCH_LENGTH)!!.y), Offset(p2.x, project(0f, 0f, CricketPhysics.PITCH_LENGTH)!!.y), 2f)
            }
        } else {
            drawStylizedStadiumEnvironment(
                w = w,
                h = h,
                horizonY = horizonY,
                panOffsetPx = panPx,
                stadium = stadium,
                cameraAngle = p.cameraAngle,
                isNight = isNight,
                graphics = graphics,
                timeSec = timeSec,
                crowdExcitement = p.crowdExcitement,
                isSixFlash = isSixFlash,
                textMeasurer = textMeasurer,
                project = ::project
            )
        }

        // 1. CROWD CAMERA FLASHES ON EXCITEMENT
        if (p.crowdExcitement > 0.30f && graphics != GraphicsQuality.LOW && p.cameraAngle != CameraAngle.HIGH_DRONE) {
            val flashes = (p.crowdExcitement * 16).toInt()
            for (i in 0 until flashes) {
                val fx = (sin(timeSec * 12f + i * 3.7f) * 0.5f + 0.5f) * w
                val fy = (horizonY - h * 0.03f) - (cos(timeSec * 8f + i * 2.1f) * 0.5f + 0.5f) * (h * 0.08f)
                drawCircle(Color.White.copy(alpha = 0.80f * p.crowdExcitement), radius = 3.2f, center = Offset(fx, fy))
            }
        }

        // 2. HAWK-EYE BOUNCE ZONE, IMPACT RING & BOWLING TARGET RETICLE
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
                    color = lengthColor.copy(alpha = 0.28f),
                    topLeft = Offset(hp.x - hrx, hp.y - hry),
                    size = Size(hrx * 2f, hry * 2f)
                )
                drawOval(
                    color = lengthColor.copy(alpha = 0.95f),
                    topLeft = Offset(hp.x - hrx, hp.y - hry),
                    size = Size(hrx * 2f, hry * 2f),
                    style = Stroke(width = 2.8f)
                )
            }
        }

        if (p.bounceMarkAlpha > 0.02f) {
            val bp = project(p.bounceMarkX, 0.01f, p.bounceMarkZ)
            if (bp != null) {
                val rr = (bp.scale * (0.28f + (1f - p.bounceMarkAlpha) * 0.44f)).coerceIn(7f, 44f)
                val ry = if (p.cameraAngle == CameraAngle.HIGH_DRONE) rr * 0.85f else rr * 0.34f
                drawOval(
                    color = PureWhite.copy(alpha = p.bounceMarkAlpha * 0.78f),
                    topLeft = Offset(bp.x - rr, bp.y - ry),
                    size = Size(rr * 2f, ry * 2f),
                    style = Stroke(width = 2.8f)
                )
            }
        }

        if (showTargetReticle) {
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
                    val alpha = (0.35f + 0.58f * (i.toFloat() / arcPts.size)).coerceIn(0.25f, 0.92f)
                    drawLine(
                        color = (if (i > 18) ArcadeSky else ArcadeLime).copy(alpha = alpha),
                        start = Offset(a.x, a.y),
                        end = Offset(b.x, b.y),
                        strokeWidth = if (i % 2 == 0) 4.2f else 2.4f,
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
                    color = lengthColor.copy(alpha = 0.35f),
                    topLeft = Offset(tp.x - rx, tp.y - ry),
                    size = Size(rx * 2f, ry * 2f)
                )
                drawOval(
                    color = lengthColor,
                    topLeft = Offset(tp.x - rx, tp.y - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 3.2f)
                )
                drawOval(
                    color = ArcadeCoral,
                    topLeft = Offset(tp.x - rx * 0.22f, tp.y - ry * 0.22f),
                    size = Size(rx * 0.44f, ry * 0.44f)
                )
            }
        }

        // 3. BOWLER-END STUMPS & UMPIRE
        drawCrispStumpsAt(CricketPhysics.PITCH_LENGTH, broken = false, zingGlow = 0f, isNight = isNight, ::project)
        val umpireProj = project(1.18f, 0f, CricketPhysics.PITCH_LENGTH + 2.4f)
        if (umpireProj != null) {
            drawStylizedUmpire(umpireProj)
        }

        // 4. FIELDERS (depth-sorted)
        val sortedFielders = if (p.cameraAngle == CameraAngle.BOWLER_RUNUP) {
            p.fielders.sortedBy { it.z }
        } else {
            p.fielders.sortedByDescending { it.z }
        }
        sortedFielders.forEach { f ->
            val fp = project(f.x, 0f, f.z)
            if (fp != null && fp.x in -60f..(w + 60f) && fp.y in -40f..(h + 80f)) {
                drawStylizedAthlete(
                    p = fp,
                    jerseyColor = bowlJerseyPrimary,
                    secondaryColor = bowlJerseySecondary,
                    accentColor = bowlJerseyAccent,
                    skinColor = Color(0xFFC98B55),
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
            drawStylizedAthlete(
                p = bowlerProj,
                jerseyColor = bowlJerseyPrimary,
                secondaryColor = bowlJerseySecondary,
                accentColor = bowlJerseyAccent,
                skinColor = Color(0xFFD59B69),
                isKeeper = false,
                isDiving = false,
                stride = p.bowlerStride,
                batProgress = null,
                armAngle = if (p.phase == BallPhase.RUN_UP) p.bowlerArmAngle else 0f,
                isNight = isNight
            )
        }

        // 6. NON-STRIKER
        val nsProj = project(0.96f, 0f, p.nonStrikerZ)
        if (nsProj != null) {
            drawStylizedAthlete(
                p = nsProj,
                jerseyColor = batJerseyPrimary,
                secondaryColor = batJerseySecondary,
                accentColor = batJerseyAccent,
                skinColor = Color(0xFFC68642),
                isKeeper = false,
                isDiving = false,
                stride = if (p.runningBetweenWickets) p.runTripProgress * 18f else 0f,
                batProgress = 0f,
                armAngle = null,
                hasPads = true,
                isNight = isNight
            )
        }

        // 7. LUMINOUS WHITE / GOLD BALL COMET TRAIL (pops starkly against the twilight sky!)
        if (p.ballTrail.size > 1) {
            for (i in 1 until p.ballTrail.size) {
                val a = project(p.ballTrail[i - 1].x, p.ballTrail[i - 1].y, p.ballTrail[i - 1].z)
                val b = project(p.ballTrail[i].x, p.ballTrail[i].y, p.ballTrail[i].z)
                if (a != null && b != null) {
                    val frac = i.toFloat() / p.ballTrail.size
                    val coreColor = when {
                        isRedBall && p.ballHitBat && p.lastTiming == TimingRating.PERFECT -> Color(0xFFFFCA28)
                        isRedBall -> Color(0xFFD32F2F)
                        p.ballHitBat && p.lastTiming == TimingRating.PERFECT -> Color(0xFFFFFBE0)
                        p.ballHitBat -> ArcadeLimeBright
                        else -> Color(0xFFFFFFFF)
                    }
                    val widthBase = (b.scale * 0.088f * frac).coerceIn(2.6f, 17f)
                    if (graphics != GraphicsQuality.LOW) {
                        drawLine(
                            color = coreColor.copy(alpha = frac * 0.36f),
                            start = Offset(a.x, a.y),
                            end = Offset(b.x, b.y),
                            strokeWidth = widthBase * 2.8f,
                            cap = StrokeCap.Round
                        )
                    }
                    drawLine(
                        color = coreColor.copy(alpha = frac * 0.96f),
                        start = Offset(a.x, a.y),
                        end = Offset(b.x, b.y),
                        strokeWidth = widthBase,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // 8. GLOSSY HIGH-VISIBILITY BALL & SHADOW
        val ballShadow = project(p.ballX, 0.01f, p.ballZ)
        val ballPos = project(p.ballX, p.ballY, p.ballZ)
        if (ballShadow != null && ballShadow.y > horizonY - 20f) {
            val fade = (1f / (1f + p.ballY * 0.28f)).coerceIn(0.20f, 1f)
            val sr = (ballShadow.scale * 0.13f * fade).coerceIn(3f, 22f)
            drawOval(
                color = Color.Black.copy(alpha = 0.44f * fade),
                topLeft = Offset(ballShadow.x - sr, ballShadow.y - sr * 0.35f),
                size = Size(sr * 2f, sr * 0.70f)
            )
        }
        if (ballPos != null) {
            val br = (ballPos.scale * 0.082f).coerceIn(4.5f, 17f)
            if (isNight && graphics != GraphicsQuality.LOW) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.36f), Color.Transparent),
                        center = Offset(ballPos.x, ballPos.y),
                        radius = br * 2.6f
                    ),
                    radius = br * 2.6f,
                    center = Offset(ballPos.x, ballPos.y)
                )
            }
            // Match gleaming red cherry leather ball in TEST matches, white T20 glow ball at night
            val useRedCherry = isRedBall || !isNight
            val ballInner = if (useRedCherry) Color(0xFFFF6E73) else Color(0xFFFFFFFF)
            val ballMid = if (useRedCherry) Color(0xFFB71C1C) else Color(0xFFECEFF1)
            val ballOuter = if (useRedCherry) Color(0xFF5A070A) else Color(0xFF90A4AE)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to ballInner,
                    0.50f to ballMid,
                    1.0f to ballOuter,
                    center = Offset(ballPos.x - br * 0.30f, ballPos.y - br * 0.32f),
                    radius = br * 1.45f
                ),
                radius = br,
                center = Offset(ballPos.x, ballPos.y)
            )
            drawCircle(ArcadeInk.copy(alpha = 0.7f), radius = br, center = Offset(ballPos.x, ballPos.y), style = Stroke(width = 1.4f))
            val spinAngle = (timeSec * 420f) % 360f
            drawArc(
                color = if (useRedCherry) PureWhite.copy(alpha = 0.96f) else ArcadeCoral.copy(alpha = 0.90f),
                startAngle = spinAngle,
                sweepAngle = 155f,
                useCenter = false,
                topLeft = Offset(ballPos.x - br * 0.68f, ballPos.y - br * 0.68f),
                size = Size(br * 1.36f, br * 1.36f),
                style = Stroke(width = (br * 0.16f).coerceAtLeast(1.2f))
            )
        }

        // 9. HERO STRIKER BATSMAN (prominent 3/4 side silhouette left of stumps matching the video!)
        val strikerOffsetX = if (p.cameraAngle == CameraAngle.BEHIND_BATTER) -0.44f else -0.34f
        val batProj = project(p.batsmanX + strikerOffsetX, 0f, p.batsmanZ)
        if (batProj != null && batProj.y < h + 220f) {
            drawHeroStrikerBatter(
                p = batProj,
                jerseyColor = batJerseyPrimary,
                secondaryColor = batJerseySecondary,
                accentColor = batJerseyAccent,
                skinColor = Color(0xFFB87A45),
                stride = if (p.runningBetweenWickets) p.runTripProgress * 18f else 0f,
                batProgress = p.batsmanSwingProgress,
                shotType = p.batsmanShot,
                isNight = isNight
            )
        }

        // 10. STRIKER-END CRISP WHITE STUMPS & RED BAILS (sits cleanly beside the hero batter!)
        if (!p.stumpsBroken) {
            drawCrispStumpsAt(0f, broken = false, zingGlow = 0f, isNight = isNight, ::project)
        } else {
            val baseP = project(0f, 0.36f, 0f)
            if (baseP != null) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFFF5252).copy(alpha = 0.78f), StadiumGoldBright.copy(alpha = 0.30f), Color.Transparent),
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
                    withTransform({ rotate(degrees = d.rot * 57f, pivot = Offset(dp.x, dp.y)) }) {
                        val len = if (d.isBail) dp.scale * 0.24f else dp.scale * 0.80f
                        val thick = (dp.scale * 0.052f).coerceIn(3f, 11f)
                        drawLine(ArcadeInk, Offset(dp.x, dp.y - len * 0.5f), Offset(dp.x, dp.y + len * 0.5f), strokeWidth = thick * 1.38f, cap = StrokeCap.Round)
                        drawLine(
                            color = if (d.isBail) Color(0xFFFF3B5C) else Color(0xFFF9F7EE),
                            start = Offset(dp.x, dp.y - len * 0.48f),
                            end = Offset(dp.x, dp.y + len * 0.48f),
                            strokeWidth = thick,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        // 11. IMPACT & CELEBRATION PARTICLES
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

        // 12. SUBTLE CINEMATIC VIGNETTE
        if (graphics != GraphicsQuality.LOW) {
            drawRect(
                brush = Brush.radialGradient(
                    0.62f to Color.Transparent,
                    1.0f to Color.Black.copy(alpha = if (isNight) 0.28f else 0.12f),
                    center = Offset(w * 0.5f, h * 0.46f),
                    radius = maxOf(w, h) * 0.74f
                ),
                topLeft = Offset.Zero,
                size = Size(w, h)
            )
        }
    }
}

private fun DrawScope.drawCrispStumpsAt(
    z: Float,
    broken: Boolean,
    zingGlow: Float,
    isNight: Boolean,
    project: (Float, Float, Float) -> StadiumProjected?
) {
    if (broken) return
    val stumpXs = listOf(-0.145f, 0f, 0.145f)
    // Soft grounded contact shadow
    stumpXs.forEach { sx ->
        val b = project(sx, 0f, z)
        val sh = project(sx + if (isNight) 0.40f else 0.50f, 0f, z - 0.10f)
        if (b != null && sh != null) {
            drawLine(
                Color.Black.copy(alpha = 0.30f),
                Offset(b.x, b.y),
                Offset(sh.x, sh.y),
                strokeWidth = (b.scale * 0.045f).coerceIn(2f, 8f),
                cap = StrokeCap.Round
            )
        }
    }
    // High-contrast crisp white stumps with bold ink contour (matches video!)
    stumpXs.forEach { sx ->
        val b = project(sx, 0f, z)
        val t = project(sx, CricketPhysics.STUMP_HEIGHT, z)
        if (b != null && t != null) {
            val sw = (b.scale * 0.052f).coerceIn(3f, 11f)
            drawLine(ArcadeInk, Offset(b.x, b.y), Offset(t.x, t.y), strokeWidth = sw * 1.40f, cap = StrokeCap.Round)
            drawLine(
                color = if (zingGlow > 0f) Color(0xFFFF5252) else Color(0xFFFAF8EE),
                start = Offset(b.x, b.y),
                end = Offset(t.x, t.y),
                strokeWidth = sw,
                cap = StrokeCap.Round
            )
            // Subtle shaded right edge for 3D cylindrical volume
            drawLine(
                color = Color(0xFFBDC7D1).copy(alpha = 0.65f),
                start = Offset(b.x + sw * 0.22f, b.y),
                end = Offset(t.x + sw * 0.22f, t.y),
                strokeWidth = sw * 0.28f,
                cap = StrokeCap.Round
            )
        }
    }
    // Bright red/amber twin bails with dark outline
    val bl = project(-0.155f, CricketPhysics.STUMP_HEIGHT + 0.01f, z)
    val bm = project(0f, CricketPhysics.STUMP_HEIGHT + 0.025f, z)
    val br = project(0.155f, CricketPhysics.STUMP_HEIGHT + 0.01f, z)
    if (bl != null && bm != null && br != null) {
        val bw = (bl.scale * 0.032f).coerceIn(2.2f, 6.5f)
        drawLine(ArcadeInk, Offset(bl.x, bl.y), Offset(bm.x, bm.y), strokeWidth = bw * 1.5f, cap = StrokeCap.Round)
        drawLine(ArcadeInk, Offset(bm.x, bm.y), Offset(br.x, br.y), strokeWidth = bw * 1.5f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFF3B5C), Offset(bl.x, bl.y), Offset(bm.x, bm.y), strokeWidth = bw, cap = StrokeCap.Round)
        drawLine(Color(0xFFFF3B5C), Offset(bm.x, bm.y), Offset(br.x, br.y), strokeWidth = bw, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawHeroStrikerBatter(
    p: StadiumProjected,
    jerseyColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    skinColor: Color,
    stride: Float,
    batProgress: Float,
    shotType: ShotType,
    isNight: Boolean
) {
    val s = p.scale
    val hTotal = s * 1.84f
    val headR = (s * 0.24f).coerceIn(8f, 38f) // Expressive stylized big helmet silhouette like the video!
    val inkW = (s * 0.030f).coerceIn(1.8f, 4.5f)
    val legSwing = sin(stride) * s * 0.14f

    // Crisp dark elliptical ground shadow
    drawOval(
        brush = Brush.radialGradient(
            listOf(Color.Black.copy(alpha = 0.52f), Color.Black.copy(alpha = 0.16f), Color.Transparent),
            center = Offset(p.x + s * 0.12f, p.y),
            radius = s * 0.62f
        ),
        topLeft = Offset(p.x - s * 0.42f, p.y - s * 0.08f),
        size = Size(s * 1.05f, s * 0.24f)
    )

    // Side-3/4 crouched batting stance coordinates (matching video!)
    val backFootX = p.x - s * 0.14f + legSwing
    val frontFootX = p.x + s * 0.19f - legSwing
    val kneeX = p.x + s * 0.12f
    val kneeY = p.y - hTotal * 0.28f
    val hipX = p.x - s * 0.12f
    val hipY = p.y - hTotal * 0.46f
    val shoulderX = p.x + s * 0.08f
    val shoulderY = p.y - hTotal * 0.72f
    val headX = p.x + s * 0.14f
    val headY = p.y - hTotal * 0.88f

    // 1. Back leg (slightly darker trousers + rear shoe)
    val shoeR = (s * 0.085f).coerceIn(3f, 14f)
    val legW = (s * 0.15f).coerceIn(4f, 22f)
    drawLine(ArcadeInk, Offset(hipX - s * 0.04f, hipY), Offset(backFootX, p.y - shoeR * 0.4f), strokeWidth = legW + inkW * 2f, cap = StrokeCap.Round)
    drawLine(Color(0xFF1A2233), Offset(hipX - s * 0.04f, hipY), Offset(backFootX, p.y - shoeR * 0.4f), strokeWidth = legW, cap = StrokeCap.Round)

    // 2. Front bent leg (dynamic athletic crouch)
    drawLine(ArcadeInk, Offset(hipX + s * 0.04f, hipY), Offset(kneeX, kneeY), strokeWidth = legW + inkW * 2f, cap = StrokeCap.Round)
    drawLine(secondaryColor, Offset(hipX + s * 0.04f, hipY), Offset(kneeX, kneeY), strokeWidth = legW, cap = StrokeCap.Round)

    // 3. Crisp sculpted glossy white batting pads with dual dark straps & knee rolls
    val padW = (s * 0.185f).coerceIn(5f, 26f)
    listOf(
        Pair(Offset(backFootX - s * 0.01f, p.y - hTotal * 0.29f), Offset(backFootX, p.y - shoeR * 0.7f)),
        Pair(Offset(kneeX, kneeY), Offset(frontFootX - s * 0.02f, p.y - shoeR * 0.7f))
    ).forEach { (topPt, botPt) ->
        drawLine(ArcadeInk, topPt, botPt, strokeWidth = padW + inkW * 1.9f, cap = StrokeCap.Round)
        drawLine(Color(0xFFF5F7FA), topPt, botPt, strokeWidth = padW, cap = StrokeCap.Round)
        drawLine(Color(0xFFD5DEE8), topPt.copy(x = topPt.x + padW * 0.18f), botPt.copy(x = botPt.x + padW * 0.18f), strokeWidth = padW * 0.34f, cap = StrokeCap.Round)
        // Dark ribbed horizontal pad straps
        val midY = (topPt.y + botPt.y) * 0.5f
        val midX = (topPt.x + botPt.x) * 0.5f
        drawLine(ArcadeInk, Offset(midX - padW * 0.48f, midY), Offset(midX + padW * 0.48f, midY), strokeWidth = inkW * 1.15f)
        drawLine(ArcadeInk, Offset(topPt.x - padW * 0.48f, topPt.y + (midY - topPt.y) * 0.38f), Offset(topPt.x + padW * 0.48f, topPt.y + (midY - topPt.y) * 0.38f), strokeWidth = inkW * 1.1f)
    }

    // 4. Crisp white athletic sneakers with dark ink sole
    listOf(backFootX, frontFootX).forEach { fx ->
        drawRoundRect(
            color = ArcadeInk,
            topLeft = Offset(fx - shoeR * 1.25f, p.y - shoeR * 1.0f),
            size = Size(shoeR * 2.9f, shoeR * 1.25f),
            cornerRadius = CornerRadius(shoeR * 0.5f, shoeR * 0.5f)
        )
        drawRoundRect(
            color = Color(0xFFFFFFFF),
            topLeft = Offset(fx - shoeR * 1.1f, p.y - shoeR * 0.92f),
            size = Size(shoeR * 2.55f, shoeR * 0.88f),
            cornerRadius = CornerRadius(shoeR * 0.45f, shoeR * 0.45f)
        )
    }

    // 5. Tilted athletic jersey torso with bold ink contour & accent shoulder stripe
    val torsoPath = Path().apply {
        moveTo(hipX - s * 0.16f, hipY + s * 0.04f)
        lineTo(shoulderX - s * 0.18f, shoulderY - s * 0.03f)
        lineTo(shoulderX + s * 0.18f, shoulderY + s * 0.02f)
        lineTo(hipX + s * 0.18f, hipY + s * 0.04f)
        close()
    }
    drawPath(
        brush = Brush.linearGradient(
            listOf(secondaryColor, jerseyColor, jerseyColor.copy(alpha = 0.92f)),
            start = Offset(hipX - s * 0.18f, shoulderY),
            end = Offset(shoulderX + s * 0.18f, hipY)
        ),
        path = torsoPath
    )
    // Bright team chest chevron / collar accent
    drawLine(
        color = accentColor,
        start = Offset(hipX + s * 0.08f, hipY - s * 0.02f),
        end = Offset(shoulderX + s * 0.10f, shoulderY + s * 0.05f),
        strokeWidth = (s * 0.07f).coerceAtLeast(2.5f),
        cap = StrokeCap.Round
    )
    // Top floodlight shoulder rim sheen
    drawLine(
        color = Color.White.copy(alpha = 0.35f),
        start = Offset(shoulderX - s * 0.14f, shoulderY),
        end = Offset(shoulderX + s * 0.15f, shoulderY + s * 0.02f),
        strokeWidth = (s * 0.036f).coerceAtLeast(1.4f),
        cap = StrokeCap.Round
    )
    drawPath(torsoPath, ArcadeInk, style = Stroke(width = inkW, join = StrokeJoin.Round))

    // 6. Willow cricket bat held crisp upright pre-delivery -> sweeping dynamically on swing!
    val startAngle = when (shotType) {
        ShotType.DEFEND -> -10f
        ShotType.STRAIGHT_DRIVE -> -18f
        ShotType.COVER_DRIVE -> -28f
        ShotType.PULL -> -110f
        ShotType.SWEEP -> 115f
        ShotType.LOFT -> -22f
    }
    val sweepTotal = when (shotType) {
        ShotType.DEFEND -> 28f
        ShotType.STRAIGHT_DRIVE -> 132f
        ShotType.COVER_DRIVE -> 148f
        ShotType.PULL -> 210f
        ShotType.SWEEP -> -185f
        ShotType.LOFT -> 198f
    }
    val baseAngle = if (batProgress > 0.01f) startAngle + batProgress * sweepTotal else 168f
    val rad = Math.toRadians(baseAngle.toDouble()).toFloat()
    val gripX = shoulderX + s * 0.16f
    val gripY = shoulderY + s * 0.24f
    val batLen = s * 0.90f
    val tipX = gripX + sin(rad) * batLen
    val tipY = gripY + cos(rad) * batLen

    // Dynamic bat swing smear arc on follow-through
    if (batProgress in 0.08f..0.92f) {
        val arcR = batLen * 0.92f
        drawArc(
            color = ArcadeLimeBright.copy(alpha = (1f - batProgress) * 0.65f),
            startAngle = 90f - baseAngle,
            sweepAngle = if (sweepTotal > 0) -46f else 46f,
            useCenter = false,
            topLeft = Offset(gripX - arcR, gripY - arcR),
            size = Size(arcR * 2f, arcR * 2f),
            style = Stroke(width = (s * 0.18f).coerceIn(5f, 22f), cap = StrokeCap.Round)
        )
    }

    // Lead arm from shoulder to grip gloves
    val armW = (s * 0.115f).coerceIn(3f, 16f)
    drawLine(ArcadeInk, Offset(shoulderX + s * 0.04f, shoulderY + s * 0.08f), Offset(gripX, gripY), strokeWidth = armW + inkW * 1.8f, cap = StrokeCap.Round)
    drawLine(skinColor, Offset(shoulderX + s * 0.04f, shoulderY + s * 0.08f), Offset(gripX, gripY), strokeWidth = armW, cap = StrokeCap.Round)
    drawLine(jerseyColor, Offset(shoulderX + s * 0.04f, shoulderY + s * 0.08f), Offset((shoulderX + gripX) * 0.5f, (shoulderY + s * 0.08f + gripY) * 0.5f), strokeWidth = armW * 1.08f, cap = StrokeCap.Round)

    // Thick willow bat blade with crisp ink border + golden face highlight + dark grip
    val bladeW = (s * 0.145f).coerceIn(4f, 18f)
    drawLine(ArcadeInk, Offset(gripX, gripY), Offset(tipX, tipY), strokeWidth = bladeW + inkW * 2f, cap = StrokeCap.Round)
    drawLine(Color(0xFFC29B59), Offset(gripX, gripY), Offset(tipX, tipY), strokeWidth = bladeW, cap = StrokeCap.Round)
    drawLine(Color(0xFFF3DFAF), Offset(gripX - 1.5f, gripY), Offset(tipX - 1.5f, tipY), strokeWidth = bladeW * 0.48f, cap = StrokeCap.Round)
    drawLine(ArcadeInk, Offset(gripX, gripY), Offset(gripX + (tipX - gripX) * 0.28f, gripY + (tipY - gripY) * 0.28f), strokeWidth = (s * 0.08f).coerceIn(2.5f, 10f), cap = StrokeCap.Round)

    // White batting gloves gripping handle
    val gloveR = (s * 0.078f).coerceIn(3f, 12f)
    drawCircle(Color(0xFFFFFFFF), radius = gloveR, center = Offset(gripX, gripY))
    drawCircle(ArcadeInk, radius = gloveR, center = Offset(gripX, gripY), style = Stroke(width = inkW * 0.85f))

    // 7. Iconic bold rounded stylized cricket helmet + visor + steel face grille (matches video!)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFFFFF).copy(alpha = 0.45f), Color(0xFFB38E4C), Color(0xFF6B5329)),
            center = Offset(headX - headR * 0.25f, headY - headR * 0.35f),
            radius = headR * 1.4f
        ),
        radius = headR,
        center = Offset(headX, headY)
    )
    drawCircle(ArcadeInk, radius = headR, center = Offset(headX, headY), style = Stroke(width = inkW * 1.15f))

    // Helmet ear flap & front peak brim
    drawOval(
        color = Color(0xFF4F3D1E),
        topLeft = Offset(headX + headR * 0.45f, headY - headR * 0.16f),
        size = Size(headR * 0.86f, headR * 0.36f)
    )
    drawOval(
        color = ArcadeInk,
        topLeft = Offset(headX + headR * 0.45f, headY - headR * 0.16f),
        size = Size(headR * 0.86f, headR * 0.36f),
        style = Stroke(width = inkW * 0.8f)
    )
    // Metallic face grille bars facing right toward the bowler
    val grilleX = headX + headR * 0.56f
    val grilleY = headY + headR * 0.24f
    for (g in -1..1) {
        drawLine(
            color = Color(0xFFDFE6EC),
            start = Offset(grilleX - headR * 0.18f, grilleY + g * headR * 0.16f),
            end = Offset(grilleX + headR * 0.46f, grilleY + g * headR * 0.14f),
            strokeWidth = (inkW * 0.72f).coerceAtLeast(1.4f),
            cap = StrokeCap.Round
        )
    }
    drawLine(
        color = Color(0xFFDFE6EC),
        start = Offset(grilleX + headR * 0.28f, grilleY - headR * 0.26f),
        end = Offset(grilleX + headR * 0.18f, grilleY + headR * 0.32f),
        strokeWidth = (inkW * 0.75f).coerceAtLeast(1.5f),
        cap = StrokeCap.Round
    )
    // Bright top floodlight specular rim on helmet dome
    if (isNight) {
        drawArc(
            color = Color.White.copy(alpha = 0.65f),
            startAngle = 210f,
            sweepAngle = 92f,
            useCenter = false,
            topLeft = Offset(headX - headR * 0.82f, headY - headR * 0.82f),
            size = Size(headR * 1.64f, headR * 1.64f),
            style = Stroke(width = (s * 0.036f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawStylizedUmpire(p: StadiumProjected) {
    val s = p.scale
    val hTotal = s * 1.72f
    val inkW = (s * 0.025f).coerceIn(1f, 3f)
    drawOval(
        color = Color.Black.copy(alpha = 0.34f),
        topLeft = Offset(p.x - s * 0.32f, p.y - s * 0.08f),
        size = Size(s * 0.72f, s * 0.18f)
    )
    val hipY = p.y - hTotal * 0.42f
    val shoulderY = p.y - hTotal * 0.78f
    val headY = p.y - hTotal * 0.90f
    val lw = (s * 0.11f).coerceIn(2f, 12f)
    drawLine(Color(0xFF1A1E24), Offset(p.x - s * 0.10f, hipY), Offset(p.x - s * 0.11f, p.y), strokeWidth = lw, cap = StrokeCap.Round)
    drawLine(Color(0xFF1A1E24), Offset(p.x + s * 0.10f, hipY), Offset(p.x + s * 0.11f, p.y), strokeWidth = lw, cap = StrokeCap.Round)
    drawRoundRect(
        color = Color(0xFFF3F6F9),
        topLeft = Offset(p.x - s * 0.22f, shoulderY),
        size = Size(s * 0.44f, hipY - shoulderY + s * 0.06f),
        cornerRadius = CornerRadius(s * 0.1f, s * 0.1f)
    )
    drawRoundRect(
        color = ArcadeInk,
        topLeft = Offset(p.x - s * 0.22f, shoulderY),
        size = Size(s * 0.44f, hipY - shoulderY + s * 0.06f),
        cornerRadius = CornerRadius(s * 0.1f, s * 0.1f),
        style = Stroke(width = inkW)
    )
    val hr = (s * 0.15f).coerceIn(2.5f, 17f)
    drawCircle(Color(0xFFC68642), radius = hr, center = Offset(p.x, headY))
    drawOval(
        color = PureWhite,
        topLeft = Offset(p.x - hr * 1.68f, headY - hr * 0.72f),
        size = Size(hr * 3.36f, hr * 0.56f)
    )
    drawOval(
        color = ArcadeInk,
        topLeft = Offset(p.x - hr * 1.68f, headY - hr * 0.72f),
        size = Size(hr * 3.36f, hr * 0.56f),
        style = Stroke(width = inkW * 0.8f)
    )
}

private fun DrawScope.drawStylizedAthlete(
    p: StadiumProjected,
    jerseyColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    skinColor: Color,
    isKeeper: Boolean,
    isDiving: Boolean,
    stride: Float,
    batProgress: Float?,
    armAngle: Float?,
    hasPads: Boolean = false,
    isNight: Boolean = true
) {
    val s = p.scale
    val hTotal = if (isKeeper) s * 1.24f else s * 1.76f
    val headR = (s * 0.175f).coerceIn(3f, 22f)
    val inkW = (s * 0.026f).coerceIn(1f, 3.2f)
    val legSwing = sin(stride) * s * 0.16f
    val diveTilt = if (isDiving) 48f else 0f

    drawOval(
        color = Color.Black.copy(alpha = if (isNight) 0.38f else 0.30f),
        topLeft = Offset(p.x - s * 0.36f, p.y - s * 0.08f),
        size = Size(s * 0.82f, s * 0.20f)
    )

    withTransform({ rotate(degrees = diveTilt, pivot = Offset(p.x, p.y)) }) {
        val hipY = p.y - hTotal * 0.44f
        val shoulderY = p.y - hTotal * 0.78f
        val headY = p.y - hTotal * 0.90f
        val lFootX = p.x - s * 0.13f + legSwing
        val rFootX = p.x + s * 0.13f - legSwing

        val shoeR = (s * 0.072f).coerceIn(1.5f, 9.5f)
        drawOval(Color(0xFFECEFF1), Offset(lFootX - shoeR * 1.25f, p.y - shoeR * 0.72f), Size(shoeR * 2.5f, shoeR * 1.2f))
        drawOval(Color(0xFFECEFF1), Offset(rFootX - shoeR * 1.25f, p.y - shoeR * 0.72f), Size(shoeR * 2.5f, shoeR * 1.2f))

        val legW = (s * 0.125f).coerceIn(2.2f, 15f)
        drawLine(ArcadeInk, Offset(p.x - s * 0.115f, hipY), Offset(lFootX, p.y - shoeR * 0.3f), strokeWidth = legW + inkW * 1.3f, cap = StrokeCap.Round)
        drawLine(secondaryColor, Offset(p.x - s * 0.115f, hipY), Offset(lFootX, p.y - shoeR * 0.3f), strokeWidth = legW, cap = StrokeCap.Round)
        drawLine(ArcadeInk, Offset(p.x + s * 0.115f, hipY), Offset(rFootX, p.y - shoeR * 0.3f), strokeWidth = legW + inkW * 1.3f, cap = StrokeCap.Round)
        drawLine(jerseyColor, Offset(p.x + s * 0.115f, hipY), Offset(rFootX, p.y - shoeR * 0.3f), strokeWidth = legW, cap = StrokeCap.Round)

        if (hasPads || isKeeper) {
            val padW = (s * 0.148f).coerceIn(3f, 18f)
            val kneeY = p.y - hTotal * 0.35f
            listOf(p.x - s * 0.12f + legSwing * 0.5f, p.x + s * 0.12f - legSwing * 0.5f).forEach { px ->
                drawLine(Color(0xFFF5F7FA), Offset(px, kneeY), Offset(px, p.y - s * 0.06f), strokeWidth = padW, cap = StrokeCap.Round)
                drawLine(ArcadeInk.copy(alpha = 0.75f), Offset(px - padW * 0.44f, kneeY + s * 0.04f), Offset(px + padW * 0.44f, kneeY + s * 0.04f), strokeWidth = (s * 0.025f).coerceAtLeast(1f))
            }
        }

        val torsoW = s * 0.48f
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
            color = ArcadeInk,
            topLeft = Offset(p.x - torsoW * 0.5f, shoulderY),
            size = Size(torsoW, torsoH),
            cornerRadius = CornerRadius(s * 0.12f, s * 0.12f),
            style = Stroke(width = inkW)
        )
        drawLine(accentColor, Offset(p.x - torsoW * 0.42f, shoulderY + s * 0.08f), Offset(p.x + torsoW * 0.42f, shoulderY + s * 0.08f), strokeWidth = (s * 0.055f).coerceAtLeast(1.4f))

        if (armAngle != null) {
            val rad = Math.toRadians(armAngle.toDouble()).toFloat()
            val handX = p.x + s * 0.24f + sin(rad) * s * 0.42f
            val handY = shoulderY - cos(rad) * s * 0.42f
            drawLine(jerseyColor, Offset(p.x + s * 0.20f, shoulderY + s * 0.05f), Offset((p.x + handX) * 0.5f + s * 0.08f, (shoulderY + handY) * 0.5f), strokeWidth = (s * 0.09f).coerceIn(2f, 11f), cap = StrokeCap.Round)
            drawLine(skinColor, Offset((p.x + handX) * 0.5f + s * 0.08f, (shoulderY + handY) * 0.5f), Offset(handX, handY), strokeWidth = (s * 0.075f).coerceIn(2f, 9f), cap = StrokeCap.Round)
        } else {
            drawLine(skinColor, Offset(p.x - torsoW * 0.46f, shoulderY + s * 0.08f), Offset(p.x - torsoW * 0.55f, hipY - legSwing * 0.4f), strokeWidth = (s * 0.068f).coerceIn(1.8f, 8f), cap = StrokeCap.Round)
            drawLine(skinColor, Offset(p.x + torsoW * 0.46f, shoulderY + s * 0.08f), Offset(p.x + torsoW * 0.55f, hipY + legSwing * 0.4f), strokeWidth = (s * 0.068f).coerceIn(1.8f, 8f), cap = StrokeCap.Round)
        }

        drawCircle(skinColor, radius = headR, center = Offset(p.x, headY))
        drawCircle(ArcadeInk, radius = headR, center = Offset(p.x, headY), style = Stroke(width = inkW))
        drawArc(
            color = jerseyColor,
            startAngle = 180f, sweepAngle = 180f, useCenter = true,
            topLeft = Offset(p.x - headR * 1.04f, headY - headR * 1.08f),
            size = Size(headR * 2.08f, headR * 1.28f)
        )

        if (batProgress != null) {
            val gripX = p.x + s * 0.20f
            val gripY = shoulderY + s * 0.24f
            val batLen = s * 0.80f
            val tipX = gripX + sin(0.22f) * batLen
            val tipY = gripY + cos(0.22f) * batLen
            drawLine(ArcadeInk, Offset(gripX, gripY), Offset(tipX, tipY), strokeWidth = (s * 0.14f).coerceIn(3.5f, 15f), cap = StrokeCap.Round)
            drawLine(Color(0xFFC29B59), Offset(gripX, gripY), Offset(tipX, tipY), strokeWidth = (s * 0.11f).coerceIn(2.8f, 12f), cap = StrokeCap.Round)
        }
    }
}
