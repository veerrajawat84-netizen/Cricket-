package com.example.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Scoreboard
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.ScorePip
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
    val eyeInLevel = ((strikerStat?.balls ?: 0).coerceIn(0, 12) / 3).coerceIn(0, 4)
    val eyeInLabel = when {
        (strikerStat?.balls ?: 0) >= 9 -> "SET"
        (strikerStat?.balls ?: 0) >= 4 -> "SETTLING"
        else -> "NEW"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Crisp Bold Broadcast Ticker matching video aesthetic
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ArcadeNavy.copy(alpha = 0.94f),
            border = BorderStroke(2.dp, ArcadeInk),
            shadowElevation = 6.dp,
            modifier = Modifier.weight(1f, fill = false)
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
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = ArcadeLime
                    )
                    Text(
                        "${strings.score}: ${matchState.physics.practiceScore}",
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        color = PureWhite
                    )
                    Text(
                        "${strings.streak}: ${matchState.physics.practiceStreak}",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = EmeraldLive
                    )
                }
            } else {
                Column(modifier = Modifier.widthIn(min = 216.dp, max = 332.dp)) {
                    // Top score header bar (Coral Team Pill + Score + OV + RR)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0A1426))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(ArcadeCoral)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${batTeam.code} ${inn.runs}/${inn.wickets}",
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                color = PureWhite
                            )
                        }
                        Text(
                            text = "OV ${inn.oversText}",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = PureWhite
                        )
                        Text(
                            text = "RR ${String.format(Locale.US, "%.1f", inn.runRate)}",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MistText
                        )
                    }

                    // Striker & Target row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "● ${strikerStat?.name?.uppercase()?.take(13) ?: "-"} ${strikerStat?.runs ?: 0} (${strikerStat?.balls ?: 0})",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = ArcadeLime,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (matchState.currentInningsNumber == 2 && matchState.targetRuns != null) {
                            Text(
                                text = "NEED ${matchState.requiredRuns}",
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = StadiumGoldBright
                            )
                        }
                    }

                    // Bowler & Recent ball pips row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 6.dp, bottom = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "● ${bowlerStat?.name?.uppercase()?.take(11) ?: "-"} ${bowlerStat?.wickets ?: 0}-${bowlerStat?.runsConceded ?: 0}",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = EmeraldLive,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (inn.recentBalls.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                inn.recentBalls.takeLast(6).forEach { ScorePip(it) }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.width(6.dp))

        // Right Cluster: Utility Buttons + EYE IN Meter + Bold Square Pause Button
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onCycleCamera,
                    shape = RoundedCornerShape(8.dp),
                    color = ArcadeNavy.copy(alpha = 0.90f),
                    border = BorderStroke(1.5.dp, ArcadeLime),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("hud_camera_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = "Camera Angle", tint = ArcadeLime, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (isHindi) matchState.physics.cameraAngle.labelHi else matchState.physics.cameraAngle.labelEn,
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = ArcadeLime
                        )
                    }
                }
                if (!isPractice) {
                    Surface(
                        onClick = onOpenScorecard,
                        shape = RoundedCornerShape(8.dp),
                        color = ArcadeNavy.copy(alpha = 0.90f),
                        border = BorderStroke(1.5.dp, ArcadeBorder),
                        modifier = Modifier.size(48.dp).testTag("hud_scorecard_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Scoreboard, contentDescription = strings.scorecard, tint = PureWhite, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Surface(
                    onClick = onToggleMute,
                    shape = RoundedCornerShape(8.dp),
                    color = ArcadeNavy.copy(alpha = 0.90f),
                    border = BorderStroke(1.5.dp, ArcadeBorder),
                    modifier = Modifier.size(48.dp).testTag("hud_mute_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (sfxEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = strings.sfxLabel,
                            tint = if (sfxEnabled) ArcadeLime else SlateDim,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                // Iconic square navy Pause button from video
                Surface(
                    onClick = onPause,
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1A2A4A),
                    border = BorderStroke(2.dp, ArcadeInk),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(48.dp).testTag("hud_pause_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Pause, contentDescription = strings.pause, tint = PureWhite, modifier = Modifier.size(24.dp))
                    }
                }
            }

            // EYE IN segmented confidence meter badge (matches video top-right!)
            if (!isPractice && matchState.isPlayerBatting) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ArcadeNavy.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, ArcadeBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "EYE IN",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            color = PureWhite,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = eyeInLabel,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            color = if (eyeInLevel >= 3) ArcadeLime else StadiumGoldBright
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            for (i in 0..3) {
                                Box(
                                    modifier = Modifier
                                        .width(9.dp)
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(1.dp))
                                        .background(
                                            when {
                                                i < eyeInLevel && eyeInLevel >= 3 -> ArcadeLime
                                                i < eyeInLevel -> StadiumAmber
                                                else -> Color(0xFF283A56)
                                            }
                                        )
                                )
                            }
                        }
                    }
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
    distanceMeters: Float,
    shotLabel: String,
    timingRating: TimingRating?
) {
    Column(
        modifier = Modifier.alpha(alpha),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (text.isNotBlank()) {
            val isSix = text.contains("6") || text.contains("SIX", ignoreCase = true) || text.contains("छक्का")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSix) ArcadeLime else ArcadeNavy.copy(alpha = 0.94f),
                    border = BorderStroke(3.dp, ArcadeInk),
                    shadowElevation = 10.dp,
                    modifier = Modifier.graphicsLayer { rotationZ = -3f }
                ) {
                    Text(
                        text = text,
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = if (isSix) 48.sp else 38.sp,
                        color = if (isSix) ArcadeInk else color,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 2.dp)
                    )
                }
                if (distanceMeters >= 15f) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PureWhite,
                        border = BorderStroke(3.dp, ArcadeInk),
                        shadowElevation = 8.dp,
                        modifier = Modifier.graphicsLayer { rotationZ = -3f }
                    ) {
                        Text(
                            text = "${distanceMeters.toInt()}m",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 30.sp,
                            color = ArcadeInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            if (shotLabel.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = ArcadeInk.copy(alpha = 0.92f)
                ) {
                    Text(
                        text = shotLabel.uppercase(),
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 14.sp,
                        color = PureWhite,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
            }
        } else if (timingRating != null && timingRating != TimingRating.MISS) {
            Text(
                text = "◆ ${timingRating.name}!",
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 24.sp,
                color = when (timingRating) {
                    TimingRating.PERFECT -> ArcadeLime
                    TimingRating.GOOD -> EmeraldLive
                    else -> StadiumGoldBright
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
    onDirectionalShot: (ShotType, Float) -> Unit,
    onFootwork: (Footwork) -> Unit,
    onRun: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = matchState.physics
    val isLoft = p.selectedShot == ShotType.LOFT
    val canRun = p.phase == BallPhase.BALL_IN_PLAY && p.ballHitBat && !p.ballCrossedBoundary && !p.runningBetweenWickets && !p.stumpsBroken

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Timing Feedback Badge + EARLY ─|─ LATE Meter Bar (exact video style!)
        if (p.lastTiming != null && p.phase == BallPhase.BALL_IN_PLAY) {
            val tColor = when (p.lastTiming) {
                TimingRating.PERFECT -> ArcadeLime
                TimingRating.GOOD -> EmeraldLive
                else -> ArcadeCoral
            }
            val deltaNorm = ((p.lastTimingDeltaMs / 180f) + 0.5f).coerceIn(0.06f, 0.94f)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ArcadeInk.copy(alpha = 0.94f),
                    border = BorderStroke(2.dp, tColor),
                    modifier = Modifier.graphicsLayer { rotationZ = -2f }
                ) {
                    Text(
                        text = "◆ ${p.lastTiming.name}!",
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 18.sp,
                        color = tColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(ArcadeNavy.copy(alpha = 0.92f))
                            .border(1.dp, ArcadeBorder, RoundedCornerShape(5.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.28f)
                                .align(Alignment.Center)
                                .background(EmeraldLive.copy(alpha = 0.72f))
                        )
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val markerX = maxWidth * deltaNorm
                            Box(
                                modifier = Modifier
                                    .offset(x = (markerX - 3.dp).coerceAtLeast(0.dp))
                                    .width(6.dp)
                                    .fillMaxHeight()
                                    .background(PureWhite)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("EARLY", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = MistText)
                        Text("LATE", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = MistText)
                    }
                }
            }
        } else if (p.phase == BallPhase.BALL_BOWLED && !p.ballHitBat) {
            // Live incoming ball timing bar right above controls
            val norm = ((20f - p.ballZ) / 18.6f).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .height(11.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ArcadeNavy.copy(alpha = 0.92f))
                    .border(1.5.dp, ArcadeInk, RoundedCornerShape(6.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.24f)
                        .align(Alignment.CenterEnd)
                        .offset(x = (-6).dp)
                        .background(EmeraldLive.copy(alpha = 0.85f))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(norm)
                        .fillMaxHeight()
                        .background(if (norm > 0.72f) ArcadeLime else PureWhite)
                )
            }
        }

        // Top Control Row: FRONT/BACK + ● LOFT Toggle + RUN Prompt
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Footwork.entries.forEach { fw ->
                val active = p.footwork == fw
                Surface(
                    onClick = { onFootwork(fw) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) ArcadeSky else ArcadeNavy.copy(alpha = 0.88f),
                    border = BorderStroke(2.dp, if (active) ArcadeInk else ArcadeBorder),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("foot_${fw.name.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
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

            // Iconic centered ● LOFT toggle button from video
            Surface(
                onClick = { onSelectShot(if (isLoft) ShotType.STRAIGHT_DRIVE else ShotType.LOFT) },
                shape = RoundedCornerShape(10.dp),
                color = if (isLoft) ArcadeLime else PureWhite,
                border = BorderStroke(2.5.dp, ArcadeInk),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .widthIn(min = 126.dp)
                    .testTag("shot_loft")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(ArcadeInk)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = strings.loft.uppercase(),
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 18.sp,
                        color = ArcadeInk,
                        letterSpacing = 0.6.sp
                    )
                }
            }

            AnimatedVisibility(visible = canRun, enter = fadeIn() + scaleIn(), exit = fadeOut()) {
                Surface(
                    onClick = onRun,
                    shape = RoundedCornerShape(10.dp),
                    color = BroadcastBlue,
                    border = BorderStroke(2.5.dp, PureWhite),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("run_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(strings.run, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = PureWhite)
                    }
                }
            }
        }

        // Bottom Iconic 3-Button Arcade Control Strip: [ ◄ LEG ] [ ↓ BLOCK ] [ OFF ► ]
        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ◄ LEG
            Surface(
                onClick = { onDirectionalShot(if (isLoft) ShotType.LOFT else ShotType.PULL, 46f) },
                shape = RoundedCornerShape(12.dp),
                color = if (isLoft) ArcadeLime else Color(0xFFF6F7EE),
                border = BorderStroke(3.dp, ArcadeInk),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .weight(1.1f)
                    .height(58.dp)
                    .testTag("shot_leg_btn")
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Leg side shot", tint = ArcadeInk, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isHindi) "लेग" else "LEG",
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 24.sp,
                        color = ArcadeInk
                    )
                }
            }

            // ↓ BLOCK
            Surface(
                onClick = { onDirectionalShot(ShotType.DEFEND, 0f) },
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFDCE7EC),
                border = BorderStroke(3.dp, ArcadeInk),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp)
                    .testTag("shot_defend")
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ArrowDownward, contentDescription = "Block shot", tint = ArcadeInk, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isHindi) "ब्लॉक" else "BLOCK",
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 22.sp,
                        color = ArcadeInk
                    )
                }
            }

            // OFF ►
            Surface(
                onClick = { onDirectionalShot(if (isLoft) ShotType.LOFT else ShotType.COVER_DRIVE, -42f) },
                shape = RoundedCornerShape(12.dp),
                color = if (isLoft) ArcadeLime else Color(0xFFF6F7EE),
                border = BorderStroke(3.dp, ArcadeInk),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .weight(1.1f)
                    .height(58.dp)
                    .testTag("shot_off_btn")
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "ऑफ" else "OFF",
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 24.sp,
                        color = ArcadeInk
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = "Off side shot", tint = ArcadeInk, modifier = Modifier.size(20.dp))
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
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onToggleSide,
                    shape = RoundedCornerShape(8.dp),
                    color = ArcadeSky,
                    border = BorderStroke(2.dp, ArcadeInk),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("bowl_side_btn")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text(p.bowlingSide.labelEn, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 14.sp, color = ArcadeInk)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ArcadeNavy.copy(alpha = 0.92f),
                    border = BorderStroke(2.dp, lengthColor)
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

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ArcadeNavy.copy(alpha = 0.90f),
                    border = BorderStroke(1.5.dp, ArcadeBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(if (isSpin) "OFF" else "IN", fontFamily = JetBrainsMono, fontSize = 9.sp, color = ArcadeLime)
                        Slider(
                            value = p.curveAmount,
                            onValueChange = onCurveChange,
                            valueRange = -1f..1f,
                            modifier = Modifier.width(88.dp).height(34.dp).testTag("bowl_curve_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = ArcadeLime,
                                activeTrackColor = ArcadeSky,
                                inactiveTrackColor = ArcadeBorder
                            )
                        )
                        Text(if (isSpin) "LEG" else "OUT", fontFamily = JetBrainsMono, fontSize = 9.sp, color = ArcadeSky)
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
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) ArcadeLime else ArcadeNavy.copy(alpha = 0.90f),
                        border = BorderStroke(2.dp, if (sel) ArcadeInk else ArcadeBorder),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("del_${d.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                lbl.uppercase(),
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = if (sel) ArcadeInk else PureWhite
                            )
                        }
                    }
                }
                if (!isPractice) {
                    items(listOf(FieldPreset.ATTACKING to "ATK", FieldPreset.BALANCED to "BAL", FieldPreset.DEFENSIVE to "DEF")) { (fp, lbl) ->
                        val active = matchState.fieldPreset == fp
                        Surface(
                            onClick = { onFieldPreset(fp) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) EmeraldLive else ArcadeNavy.copy(alpha = 0.88f),
                            border = BorderStroke(2.dp, if (active) ArcadeInk else ArcadeBorder),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("field_${fp.name.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                Text(lbl, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 13.sp, color = if (active) ArcadeInk else PureWhite)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("STM", fontFamily = JetBrainsMono, fontSize = 9.sp, color = MistText)
                Box(
                    Modifier.width(82.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(ArcadeNavy.copy(alpha = 0.88f))
                ) {
                    Box(
                        Modifier.fillMaxWidth(p.bowlerStamina.coerceIn(0f, 1f)).fillMaxHeight()
                            .background(if (p.bowlerStamina > 0.65f) EmeraldLive else if (p.bowlerStamina > 0.48f) StadiumAmber else ArcadeCoral)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))

            if (p.bowlingMeterActive || p.phase == BallPhase.PRE_DELIVERY) {
                Box(
                    modifier = Modifier
                        .width(106.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(ArcadeCoral, StadiumAmber, EmeraldLive, EmeraldLive, StadiumAmber, ArcadeCoral)
                            )
                        )
                        .border(1.5.dp, ArcadeInk, RoundedCornerShape(7.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(6.dp)
                            .offset(x = (p.bowlingMeterPos * 100f).dp)
                            .background(PureWhite)
                    )
                }
                Spacer(Modifier.height(6.dp))
            }

            Surface(
                onClick = onBowlRelease,
                shape = RoundedCornerShape(14.dp),
                color = if (p.bowlingMeterActive) ArcadeLime else ArcadeCoral,
                border = BorderStroke(3.dp, ArcadeInk),
                shadowElevation = 6.dp,
                modifier = Modifier.size(width = 88.dp, height = 62.dp).testTag("bowl_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (p.bowlingMeterActive) "STOP" else strings.bowl,
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 22.sp,
                        color = if (p.bowlingMeterActive) ArcadeInk else PureWhite
                    )
                }
            }
        }
    }
}
