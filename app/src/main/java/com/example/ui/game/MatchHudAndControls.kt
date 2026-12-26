package com.example.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Scoreboard
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.ScorePip
import com.example.ui.components.TeamCrest
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun ScoreboardHud(
    matchState: MatchState,
    strings: AppStrings,
    sfxEnabled: Boolean,
    isHindi: Boolean,
    onCycleCamera: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenScorecard: () -> Unit,
    onPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inn = matchState.activeInnings
    val batTeam = GameCatalog.teamById(inn.battingTeamId)
    val bowlTeam = GameCatalog.teamById(inn.bowlingTeamId)
    val isPractice = matchState.config.mode == MatchMode.PRACTICE_BATTING ||
        matchState.config.mode == MatchMode.PRACTICE_BOWLING ||
        matchState.config.mode == MatchMode.PRACTICE_FIELDING

    val striker = batTeam.squad.getOrNull(inn.strikerIndex)
    val strikerStat = striker?.let { inn.battingStats[it.id] }
    val bowler = bowlTeam.squad.getOrNull(inn.currentBowlerIndex)
    val bowlerStat = bowler?.let { inn.bowlingStats[it.id] }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Main Broadcast Score Pill
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = TurfDeep.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, TurfBorder.copy(alpha = 0.9f))
        ) {
            if (isPractice) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        when (matchState.config.mode) {
                            MatchMode.PRACTICE_BATTING -> strings.battingPractice.uppercase()
                            MatchMode.PRACTICE_BOWLING -> strings.bowlingPractice.uppercase()
                            else -> strings.fieldingPractice.uppercase()
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = StadiumGold
                    )
                    Text(
                        "${strings.score}: ${matchState.physics.practiceScore}",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )
                    Text(
                        "${strings.streak}: ${matchState.physics.practiceStreak}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldLive
                    )
                }
            } else {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TeamCrest(team = batTeam, size = 34.dp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${inn.runs}/${inn.wickets}",
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 26.sp,
                                color = StadiumGoldBright
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "(${inn.oversText}/${matchState.config.overs})",
                                fontFamily = JetBrainsMono,
                                fontSize = 12.sp,
                                color = MistText
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "${strings.crr} ${String.format(Locale.US, "%.1f", inn.runRate)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldLive
                            )
                            if (matchState.currentInningsNumber == 2 && matchState.targetRuns != null) {
                                Text(
                                    "${strings.needRuns} ${matchState.requiredRuns} (${matchState.remainingBalls}b)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StadiumGold
                                )
                            } else {
                                Text(
                                    "P'ship ${inn.partnershipRuns}(${inn.partnershipBalls})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistText
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(12.dp))
                    Box(Modifier.width(1.dp).height(34.dp).background(TurfBorder))
                    Spacer(Modifier.width(10.dp))

                    // Current Striker & Bowler compact card
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "🏏 ${strikerStat?.name?.take(12) ?: "-"} ${strikerStat?.runs ?: 0}*(${strikerStat?.balls ?: 0})",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "● ${bowlerStat?.name?.take(12) ?: "-"} ${bowlerStat?.wickets ?: 0}-${bowlerStat?.runsConceded ?: 0} (${bowlerStat?.oversText ?: "0.0"})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Center-Right: Last 6 balls pips (non-practice)
        if (!isPractice && inn.recentBalls.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = TurfDeep.copy(alpha = 0.80f),
                border = BorderStroke(1.dp, TurfBorder.copy(alpha = 0.7f)),
                modifier = Modifier.padding(horizontal = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    inn.recentBalls.forEach { ScorePip(it) }
                }
            }
        }

        // Right: Camera Angle + Utility Icon Buttons (48dp touch targets)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = onCycleCamera,
                shape = RoundedCornerShape(24.dp),
                color = TurfDeep.copy(alpha = 0.88f),
                border = BorderStroke(1.5.dp, ArcadeLime),
                modifier = Modifier.heightIn(min = 48.dp).testTag("hud_camera_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Videocam, contentDescription = "Camera Angle", tint = ArcadeLime, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (isHindi) matchState.physics.cameraAngle.labelHi else matchState.physics.cameraAngle.labelEn,
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = ArcadeLime
                    )
                }
            }
            if (!isPractice) {
                Surface(
                    onClick = onOpenScorecard,
                    shape = CircleShape,
                    color = TurfDeep.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, TurfBorder),
                    modifier = Modifier.size(48.dp).testTag("hud_scorecard_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Scoreboard, contentDescription = strings.scorecard, tint = PureWhite, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Surface(
                onClick = onToggleMute,
                shape = CircleShape,
                color = TurfDeep.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, TurfBorder),
                modifier = Modifier.size(48.dp).testTag("hud_mute_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (sfxEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = strings.sfxLabel,
                        tint = if (sfxEnabled) StadiumGold else SlateDim,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Surface(
                onClick = onPause,
                shape = CircleShape,
                color = TurfDeep.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, TurfBorder),
                modifier = Modifier.size(48.dp).testTag("hud_pause_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Pause, contentDescription = strings.pause, tint = PureWhite, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

@Composable
fun EventBannerOverlay(
    text: String,
    color: Color,
    alpha: Float,
    timingRating: TimingRating?
) {
    Column(
        modifier = Modifier.alpha(alpha),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (text.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = TurfDeep.copy(alpha = 0.90f),
                border = BorderStroke(2.dp, color)
            ) {
                Text(
                    text = text,
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Black,
                    fontSize = 36.sp,
                    color = color,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                )
            }
        }
        if (timingRating != null && timingRating != TimingRating.MISS && text.isBlank()) {
            Text(
                text = timingRating.name,
                style = MaterialTheme.typography.labelLarge,
                color = when (timingRating) {
                    TimingRating.PERFECT -> StadiumGoldBright
                    TimingRating.GOOD -> EmeraldLive
                    else -> MistText
                }
            )
        }
    }
}

@Composable
fun BattingControls(
    matchState: MatchState,
    strings: AppStrings,
    isHindi: Boolean,
    onSelectShot: (ShotType) -> Unit,
    onAimChange: (Float) -> Unit,
    onFootwork: (Footwork) -> Unit,
    onSwing: () -> Unit,
    onRun: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = matchState.physics
    val canRun = p.phase == BallPhase.BALL_IN_PLAY && p.ballHitBat && !p.ballCrossedBoundary && !p.runningBetweenWickets && !p.stumpsBroken

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        // Left: Shot Type Selector + Aim Arrows + FRONT/BACK Footwork
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { onAimChange(-16f) },
                    shape = RoundedCornerShape(10.dp),
                    color = TurfDeep.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, TurfBorder),
                    modifier = Modifier.size(48.dp).testTag("aim_left_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("◄", color = StadiumGold, fontSize = 18.sp)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = TurfDeep.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, TurfBorder)
                ) {
                    Text(
                        "${strings.aimHint}: ${p.battingAimDeg.toInt()}°",
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
                Surface(
                    onClick = { onAimChange(16f) },
                    shape = RoundedCornerShape(10.dp),
                    color = TurfDeep.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, TurfBorder),
                    modifier = Modifier.size(48.dp).testTag("aim_right_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("►", color = StadiumGold, fontSize = 18.sp)
                    }
                }

                Spacer(Modifier.width(4.dp))

                Footwork.entries.forEach { fw ->
                    val active = p.footwork == fw
                    Surface(
                        onClick = { onFootwork(fw) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) ArcadeSky else TurfDeep.copy(alpha = 0.86f),
                        border = BorderStroke(1.5.dp, if (active) PureWhite else TurfBorder),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("foot_${fw.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                            Text(
                                text = if (isHindi) fw.labelHi else fw.labelEn,
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = if (active) ArcadeInk else PureWhite
                            )
                        }
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val shots = listOf(
                    ShotType.DEFEND to strings.defend,
                    ShotType.STRAIGHT_DRIVE to strings.straight,
                    ShotType.COVER_DRIVE to strings.cover,
                    ShotType.PULL to strings.pull,
                    ShotType.SWEEP to strings.sweep,
                    ShotType.LOFT to strings.loft
                )
                items(shots) { (shot, label) ->
                    val selected = p.selectedShot == shot
                    Surface(
                        onClick = { onSelectShot(shot) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) StadiumGold else TurfDeep.copy(alpha = 0.86f),
                        border = BorderStroke(1.dp, if (selected) StadiumGoldBright else TurfBorder),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("shot_${shot.name.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) TurfDeep else PureWhite
                            )
                        }
                    }
                }
            }
        }

        // Right: Live Timing Meter + RUN & SWING Action Buttons
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedVisibility(visible = canRun, enter = fadeIn() + scaleIn(), exit = fadeOut()) {
                Surface(
                    onClick = onRun,
                    shape = CircleShape,
                    color = BroadcastBlue,
                    border = BorderStroke(2.dp, BroadcastSky),
                    modifier = Modifier.size(64.dp).testTag("run_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(strings.run, style = MaterialTheme.typography.labelLarge, color = PureWhite)
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Incoming ball timing indicator bar when ball is bowled
                if (p.phase == BallPhase.BALL_BOWLED && !p.ballHitBat) {
                    val norm = ((20f - p.ballZ) / 18.6f).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .width(108.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(TurfDeep.copy(alpha = 0.85f))
                    ) {
                        // Sweet spot highlight
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.24f)
                                .align(Alignment.CenterEnd)
                                .offset(x = (-6).dp)
                                .background(EmeraldLive.copy(alpha = 0.8f))
                        )
                        // Moving dot
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(norm)
                                .fillMaxHeight()
                                .background(if (norm > 0.72f) StadiumGoldBright else PureWhite)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }

                Surface(
                    onClick = onSwing,
                    shape = CircleShape,
                    color = StadiumGold,
                    border = BorderStroke(3.dp, StadiumGoldBright),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(84.dp).testTag("swing_button")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.SportsCricket, contentDescription = strings.swing, tint = TurfDeep, modifier = Modifier.size(26.dp))
                        Text(
                            text = strings.swing,
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = TurfDeep
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BowlingControls(
    matchState: MatchState,
    strings: AppStrings,
    onSelectDelivery: (DeliveryType) -> Unit,
    onFieldPreset: (FieldPreset) -> Unit,
    onToggleSide: () -> Unit,
    onCurveChange: (Float) -> Unit,
    onBowlRelease: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = matchState.physics
    val isPractice = matchState.config.mode == MatchMode.PRACTICE_BOWLING
    val isSpin = p.selectedDelivery == DeliveryType.SPIN
    val lengthColor = when (p.predictedLengthLabel) {
        "YORKER" -> ArcadeCoral
        "FULL" -> ArcadeLime
        "GOOD" -> StadiumGoldBright
        "SHORT" -> ArcadeSky
        else -> Color(0xFFFF8A4C)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // OVER / AROUND Wicket Angle Toggle
                Surface(
                    onClick = onToggleSide,
                    shape = RoundedCornerShape(8.dp),
                    color = ArcadeSky,
                    border = BorderStroke(1.5.dp, ArcadeInk),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("bowl_side_btn")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text(p.bowlingSide.labelEn, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 13.sp, color = ArcadeInk)
                    }
                }

                // Live Length Zone Readout Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = TurfDeep.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, lengthColor)
                ) {
                    Text(
                        p.predictedLengthLabel,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = lengthColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                    )
                }

                // Live Swing/Spin Curve Slider
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = TurfDeep.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, TurfBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(if (isSpin) "OFF" else "IN", fontFamily = JetBrainsMono, fontSize = 9.sp, color = ArcadeLime)
                        Slider(
                            value = p.curveAmount,
                            onValueChange = onCurveChange,
                            valueRange = -1f..1f,
                            modifier = Modifier.width(102.dp).height(34.dp).testTag("bowl_curve_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = ArcadeLime,
                                activeTrackColor = ArcadeSky,
                                inactiveTrackColor = TurfBorder
                            )
                        )
                        Text(if (isSpin) "LEG" else "OUT", fontFamily = JetBrainsMono, fontSize = 9.sp, color = ArcadeSky)
                    }
                }

                if (!isPractice) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(
                            FieldPreset.ATTACKING to "ATK",
                            FieldPreset.BALANCED to "BAL",
                            FieldPreset.DEFENSIVE to "DEF"
                        ).forEach { (fp, lbl) ->
                            val active = matchState.fieldPreset == fp
                            Surface(
                                onClick = { onFieldPreset(fp) },
                                shape = RoundedCornerShape(8.dp),
                                color = if (active) EmeraldLive else TurfDeep.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, if (active) PureWhite else TurfBorder),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("field_${fp.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                    Text(lbl, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (active) TurfDeep else PureWhite)
                                }
                            }
                        }
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val dels = listOf(
                    DeliveryType.FAST to strings.fast,
                    DeliveryType.MEDIUM to strings.med,
                    DeliveryType.SPIN to strings.spin,
                    DeliveryType.OUTSWING to strings.outswing,
                    DeliveryType.YORKER to strings.yorker,
                    DeliveryType.BOUNCER to strings.bouncer
                )
                items(dels) { (d, lbl) ->
                    val sel = p.selectedDelivery == d
                    Surface(
                        onClick = { onSelectDelivery(d) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) StadiumGold else TurfDeep.copy(alpha = 0.86f),
                        border = BorderStroke(1.dp, if (sel) StadiumGoldBright else TurfBorder),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("del_${d.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(lbl.uppercase(), style = MaterialTheme.typography.labelLarge, color = if (sel) TurfDeep else PureWhite)
                        }
                    }
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Bowler Stamina Bar
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("STM", fontFamily = JetBrainsMono, fontSize = 9.sp, color = MistText)
                Box(
                    Modifier.width(86.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(TurfDeep.copy(alpha = 0.85f))
                ) {
                    Box(
                        Modifier.fillMaxWidth(p.bowlerStamina.coerceIn(0f, 1f)).fillMaxHeight()
                            .background(if (p.bowlerStamina > 0.65f) EmeraldLive else if (p.bowlerStamina > 0.48f) StadiumAmber else CricketCrimson)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))

            // Accuracy oscillating meter
            if (p.bowlingMeterActive || p.phase == BallPhase.PRE_DELIVERY) {
                Box(
                    modifier = Modifier
                        .width(116.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(CricketCrimson, StadiumAmber, EmeraldLive, EmeraldLive, StadiumAmber, CricketCrimson)
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(6.dp)
                            .offset(x = (p.bowlingMeterPos * 110f).dp)
                            .background(PureWhite)
                    )
                }
                Spacer(Modifier.height(6.dp))
            }

            Surface(
                onClick = onBowlRelease,
                shape = CircleShape,
                color = if (p.bowlingMeterActive) EmeraldLive else CricketCrimson,
                border = BorderStroke(3.dp, PureWhite),
                shadowElevation = 6.dp,
                modifier = Modifier.size(84.dp).testTag("bowl_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (p.bowlingMeterActive) "STOP" else strings.bowl,
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = PureWhite
                    )
                }
            }
        }
    }
}
