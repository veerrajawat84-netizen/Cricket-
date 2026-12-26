package com.example.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.engine.MatchViewModel
import com.example.ui.components.BroadcastButton
import com.example.ui.components.StadiumBackdropImage
import com.example.ui.components.TeamCrest
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun MatchScreen(
    viewModel: MatchViewModel,
    strings: AppStrings,
    settings: GameSettings
) {
    val matchState by viewModel.matchState.collectAsState()
    val stadium = GameCatalog.stadiumById(matchState.config.stadiumId)
    val isHindi = settings.language == AppLanguage.HINDI
    val isFieldingPractice = matchState.config.mode == MatchMode.PRACTICE_FIELDING
    val p = matchState.physics

    // Dynamic broadcast camera rig transform synced with live ball/impact physics
    val shakeAmp = p.cameraShake * 9f
    val camScale = (1.03f * p.cameraZoom).coerceIn(1.0f, 1.14f)
    val camTransX = -p.cameraPanX * 36f + if (shakeAmp > 0.2f) kotlin.math.sin(System.nanoTime() * 0.00008f).toFloat() * shakeAmp else 0f
    val camTransY = if (shakeAmp > 0.2f) kotlin.math.cos(System.nanoTime() * 0.00007f).toFloat() * shakeAmp else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TurfDeep)
    ) {
        // 0. FULL-SCREEN LIVE PARALLAX STYLIZED 3D STADIUM
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = camScale
                    scaleY = camScale
                    translationX = camTransX
                    translationY = camTransY
                }
        ) {
            StadiumCanvas(
                matchState = matchState,
                stadium = stadium,
                timeOfDay = matchState.config.timeOfDay,
                graphics = settings.graphics,
                onPitchTap = { x, z -> viewModel.setBowlingTarget(x, z) },
                modifier = Modifier.fillMaxSize()
            )
        }

        // 2. Broadcast HUD & Controls (Safe Area aware)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            ScoreboardHud(
                matchState = matchState,
                strings = strings,
                sfxEnabled = settings.sfxEnabled,
                isHindi = isHindi,
                onCycleCamera = { viewModel.cycleCameraAngle() },
                onToggleMute = { viewModel.updateSettings { it.copy(sfxEnabled = !it.sfxEnabled) } },
                onOpenScorecard = { viewModel.toggleScorecard(true) },
                onPause = { viewModel.togglePause() }
            )

            // Center Event Banner, Live Speed Gun + Shot Distance + Timing Delta & Interactive Catch Prompt
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (p.phase == BallPhase.BALL_BOWLED || p.phase == BallPhase.BALL_IN_PLAY || p.lastShotDistanceMeters > 0f) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 12.dp, top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = TurfDeep.copy(alpha = 0.84f),
                            border = BorderStroke(1.dp, StadiumGold.copy(alpha = 0.72f))
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1f KPH • %s", p.deliverySpeedKph, p.predictedLengthLabel),
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = StadiumGoldBright,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        if (p.lastTiming != null && p.lastTimingDeltaMs != 0 && p.phase == BallPhase.BALL_IN_PLAY) {
                            val sign = if (p.lastTimingDeltaMs > 0) "+" else ""
                            val tColor = when (p.lastTiming) {
                                TimingRating.PERFECT -> ArcadeLime
                                TimingRating.GOOD -> EmeraldLive
                                else -> ArcadeCoral
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = TurfDeep.copy(alpha = 0.84f),
                                border = BorderStroke(1.dp, tColor.copy(alpha = 0.85f))
                            ) {
                                Text(
                                    text = "$sign${p.lastTimingDeltaMs}ms ${p.lastTiming.name}",
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = tColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (p.lastShotDistanceMeters > 10f) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = TurfDeep.copy(alpha = 0.84f),
                                border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.82f))
                            ) {
                                Text(
                                    text = "${p.lastShotDistanceMeters.toInt()}m",
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = EmeraldLive,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                val lastEvent = matchState.activeInnings.allEvents.lastOrNull()
                val shotLabel = if (p.ballHitBat || p.bannerTextEn.isNotBlank()) {
                    p.batsmanShot.name.replace("_", " ")
                } else ""
                EventBannerOverlay(
                    text = if (isHindi) p.bannerTextHi else p.bannerTextEn,
                    color = p.bannerColor,
                    alpha = p.bannerAlpha,
                    distanceMeters = p.lastShotDistanceMeters,
                    shotLabel = shotLabel,
                    timingRating = p.lastTiming
                )

                // Compact live commentary strip matching the video's bottom ribbon
                if (p.bannerAlpha > 0.25f && lastEvent != null && p.bannerTextEn.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ArcadeNavy.copy(alpha = 0.90f),
                        border = BorderStroke(1.5.dp, ArcadeBorder),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.0f KM/H • %s", p.deliverySpeedKph, p.predictedLengthLabel),
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = ArcadeLime
                            )
                            val commText = if (isHindi) lastEvent.commentaryHi else lastEvent.commentaryEn
                            if (commText.isNotBlank()) {
                                Text(
                                    text = commText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }

                if (matchState.physics.catchPromptActive) {
                    Surface(
                        onClick = { viewModel.triggerCatchTap() },
                        shape = CircleShape,
                        color = ArcadeLime,
                        border = BorderStroke(4.dp, ArcadeInk),
                        shadowElevation = 12.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 18.dp)
                            .size(104.dp)
                            .testTag("catch_tap_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = strings.catchTap,
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 24.sp,
                                color = ArcadeInk
                            )
                        }
                    }
                }
            }

            // Bottom Gameplay Controls (only when innings live & user controls active player)
            if ((matchState.phase == MatchPhase.INNINGS_1 || matchState.phase == MatchPhase.INNINGS_2) && !isFieldingPractice) {
                if (matchState.config.mode == MatchMode.MY_PLAYER_CAREER && !matchState.isUserControllingActivePlayer) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ArcadeNavy.copy(alpha = 0.94f),
                            border = BorderStroke(2.5.dp, ArcadeSky),
                            shadowElevation = 6.dp
                        ) {
                            Text(
                                text = if (matchState.isPlayerBatting) {
                                    if (isHindi) "पार्टनर बैटिंग • ऑटो सिम..." else "PARTNER BATTING • AUTO SIM..."
                                } else {
                                    if (isHindi) "टीममेट बॉलिंग • ऑटो सिम..." else "TEAMMATE BOWLING • AUTO SIM..."
                                },
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 19.sp,
                                color = ArcadeSky,
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                            )
                        }
                    }
                } else if (matchState.isPlayerBatting) {
                    BattingControls(
                        matchState = matchState,
                        strings = strings,
                        isHindi = isHindi,
                        onSelectShot = { viewModel.selectShot(it) },
                        onDirectionalShot = { shot, aim -> viewModel.triggerDirectionalShot(shot, aim) },
                        onFootwork = { viewModel.setFootwork(it) },
                        onRun = { viewModel.triggerRunCall() }
                    )
                } else {
                    BowlingControls(
                        matchState = matchState,
                        strings = strings,
                        onSelectDelivery = { viewModel.selectDelivery(it) },
                        onFieldPreset = { viewModel.setFieldPreset(it) },
                        onToggleSide = { viewModel.toggleBowlingSide() },
                        onCurveChange = { viewModel.setCurveAmount(it) },
                        onBowlRelease = { viewModel.triggerBowlRelease() }
                    )
                }
            } else if (isFieldingPractice) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = TurfDeep.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, TurfBorder)
                    ) {
                        Text(
                            text = if (isHindi) "जब कैच बटन दिखे तब तुरंत टैप करें!" else "Wait for the ball, then tap CATCH quickly!",
                            style = MaterialTheme.typography.titleMedium,
                            color = StadiumGoldBright,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // 3. COIN TOSS OVERLAY
        AnimatedVisibility(
            visible = matchState.phase == MatchPhase.TOSS_CALL ||
                matchState.phase == MatchPhase.TOSS_FLIPPING ||
                matchState.phase == MatchPhase.TOSS_DECISION,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            TossOverlay(
                matchState = matchState,
                strings = strings,
                onCallToss = { viewModel.callToss(it) },
                onChooseDecision = { viewModel.chooseTossDecision(it) }
            )
        }

        // 4. INNINGS BREAK OVERLAY
        AnimatedVisibility(
            visible = matchState.phase == MatchPhase.INNINGS_BREAK,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            InningsBreakOverlay(
                matchState = matchState,
                strings = strings,
                onStartChase = { viewModel.startSecondInnings() }
            )
        }

        // 5. PAUSE OVERLAY (Matches video's crisp bold red/lime/cream PAUSED card!)
        if (matchState.isPaused) {
            val inn = matchState.activeInnings
            val batTeam = GameCatalog.teamById(inn.battingTeamId)
            PauseOverlay(
                strings = strings,
                scoreLine = "${batTeam.code} ${inn.runs}/${inn.wickets} • ${inn.oversText} OV",
                soundEnabled = settings.sfxEnabled,
                onToggleSound = { viewModel.updateSettings { it.copy(sfxEnabled = !it.sfxEnabled) } },
                onResume = { viewModel.togglePause() },
                onScorecard = {
                    viewModel.togglePause()
                    viewModel.toggleScorecard(true)
                },
                onRestart = { viewModel.startMatch(matchState.config) },
                onExit = { viewModel.goHome() }
            )
        }

        // 6. SCORECARD MODAL OVERLAY
        if (matchState.showScorecardOverlay) {
            ScorecardOverlay(
                innings = matchState.activeInnings,
                strings = strings,
                onClose = { viewModel.toggleScorecard(false) }
            )
        }
    }
}

@Composable
private fun TossOverlay(
    matchState: MatchState,
    strings: AppStrings,
    onCallToss: (Boolean) -> Unit,
    onChooseDecision: (TossChoice) -> Unit
) {
    val pTeam = GameCatalog.teamById(matchState.config.playerTeamId)
    val oTeam = GameCatalog.teamById(matchState.config.opponentTeamId)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TurfDeep.copy(alpha = 0.84f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = TurfMid,
            border = BorderStroke(1.5.dp, StadiumGold),
            modifier = Modifier.widthIn(max = 520.dp).padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(strings.coinToss, style = MaterialTheme.typography.displayMedium, color = StadiumGoldBright)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    TeamCrest(pTeam, size = 54.dp)
                    Text("VS", style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                    TeamCrest(oTeam, size = 54.dp)
                }

                // Animated Spinning Coin
                val spin = matchState.toss.flipProgress * 1080f
                Surface(
                    shape = CircleShape,
                    color = StadiumGold,
                    border = BorderStroke(4.dp, StadiumGoldBright),
                    modifier = Modifier
                        .size(74.dp)
                        .graphicsLayer { rotationY = spin }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when (matchState.phase) {
                                MatchPhase.TOSS_CALL -> "?"
                                MatchPhase.TOSS_FLIPPING -> "✦"
                                else -> if (matchState.toss.resultIsHeads) "H" else "T"
                            },
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontSize = 32.sp,
                            color = TurfDeep
                        )
                    }
                }

                when (matchState.phase) {
                    MatchPhase.TOSS_CALL -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            BroadcastButton(strings.callHeads, onClick = { onCallToss(true) }, isPrimary = true, tag = "toss_heads_btn")
                            BroadcastButton(strings.callTails, onClick = { onCallToss(false) }, isPrimary = false, tag = "toss_tails_btn")
                        }
                    }
                    MatchPhase.TOSS_FLIPPING -> {
                        Text(strings.tossing, style = MaterialTheme.typography.titleMedium, color = MistText)
                    }
                    MatchPhase.TOSS_DECISION -> {
                        if (matchState.toss.userWon) {
                            Text(strings.youWonToss, style = MaterialTheme.typography.headlineMedium, color = EmeraldLive)
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                BroadcastButton(strings.chooseBat, onClick = { onChooseDecision(TossChoice.BAT) }, isPrimary = true, tag = "toss_bat_btn")
                                BroadcastButton(strings.chooseBowl, onClick = { onChooseDecision(TossChoice.BOWL) }, isPrimary = false, tag = "toss_bowl_btn")
                            }
                        } else {
                            Text(
                                "${strings.oppWonToss} • ${if (matchState.toss.winnerChoseBat) strings.chooseBat else strings.chooseBowl}",
                                style = MaterialTheme.typography.titleMedium,
                                color = StadiumGoldBright
                            )
                        }
                    }
                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun InningsBreakOverlay(
    matchState: MatchState,
    strings: AppStrings,
    onStartChase: () -> Unit
) {
    val i1 = matchState.innings1
    val batTeam = GameCatalog.teamById(i1.battingTeamId)
    val topBats = i1.battingStats.values.sortedByDescending { it.runs }.take(3)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TurfDeep.copy(alpha = 0.88f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = TurfMid,
            border = BorderStroke(1.5.dp, StadiumGold),
            modifier = Modifier.widthIn(max = 520.dp).padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(strings.inningsBreak, style = MaterialTheme.typography.displayMedium, color = StadiumGold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    TeamCrest(batTeam, size = 48.dp)
                    Text("${i1.runs}/${i1.wickets} (${i1.oversText})", style = MaterialTheme.typography.displayMedium, color = PureWhite)
                }
                Text(
                    "${strings.target}: ${i1.runs + 1} (${matchState.config.overs} ${strings.overs})",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EmeraldLive
                )
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    topBats.forEach { b ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(b.name, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                            Text("${b.runs} (${b.balls})", style = MaterialTheme.typography.labelMedium, color = StadiumGoldBright)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                BroadcastButton(strings.startChase, onClick = onStartChase, isPrimary = true, tag = "start_chase_btn")
            }
        }
    }
}

@Composable
private fun PauseOverlay(
    strings: AppStrings,
    scoreLine: String,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onResume: () -> Unit,
    onScorecard: () -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(ArcadeInk.copy(alpha = 0.78f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ArcadeNavy,
            border = BorderStroke(3.dp, ArcadeInk),
            shadowElevation = 16.dp,
            modifier = Modifier.widthIn(min = 290.dp, max = 380.dp).padding(16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Iconic Red PAUSED header band matching video
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ArcadeCoral)
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.pause.uppercase(),
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontSize = 36.sp,
                        letterSpacing = 1.5.sp,
                        color = PureWhite
                    )
                    Text(
                        text = scoreLine,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = PureWhite.copy(alpha = 0.90f)
                    )
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Bold Electric-Lime RESUME button
                    Surface(
                        onClick = onResume,
                        shape = RoundedCornerShape(10.dp),
                        color = ArcadeLime,
                        border = BorderStroke(2.5.dp, ArcadeInk),
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("pause_resume_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "► ${strings.resume.uppercase()}",
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp,
                                color = ArcadeInk
                            )
                        }
                    }

                    // Crisp Cream Secondary Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = onScorecard,
                            shape = RoundedCornerShape(8.dp),
                            color = PureWhite,
                            border = BorderStroke(2.dp, ArcadeInk),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("pause_scorecard_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(strings.scorecard.uppercase(), fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 15.sp, color = ArcadeInk)
                            }
                        }
                        Surface(
                            onClick = onRestart,
                            shape = RoundedCornerShape(8.dp),
                            color = PureWhite,
                            border = BorderStroke(2.dp, ArcadeInk),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("pause_restart_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(strings.restart.uppercase(), fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 15.sp, color = ArcadeInk)
                            }
                        }
                    }

                    Surface(
                        onClick = onExit,
                        shape = RoundedCornerShape(8.dp),
                        color = ArcadeNavyElevated,
                        border = BorderStroke(2.dp, ArcadeBorder),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pause_exit_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(strings.exitMenu.uppercase(), fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = PureWhite)
                        }
                    }

                    // Sound Toggle Row matching video footer
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.sfxLabel.uppercase(),
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MistText
                        )
                        Switch(
                            checked = soundEnabled,
                            onCheckedChange = { onToggleSound() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ArcadeInk,
                                checkedTrackColor = ArcadeLime,
                                uncheckedThumbColor = PureWhite,
                                uncheckedTrackColor = ArcadeBorder
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScorecardOverlay(
    innings: InningsState,
    strings: AppStrings,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(TurfDeep.copy(alpha = 0.92f)).windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = TurfMid,
            border = BorderStroke(1.dp, StadiumGold),
            modifier = Modifier.fillMaxWidth(0.92f).fillMaxHeight(0.86f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        "${strings.scorecard.uppercase()} • ${innings.runs}/${innings.wickets} (${innings.oversText})",
                        style = MaterialTheme.typography.headlineMedium,
                        color = StadiumGoldBright
                    )
                    BroadcastButton("✕", onClick = onClose, isPrimary = false, tag = "close_scorecard_btn")
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    item {
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.batting.uppercase(), style = MaterialTheme.typography.labelLarge, color = EmeraldLive, modifier = Modifier.weight(2f))
                            Text("R (B)", style = MaterialTheme.typography.labelMedium, color = MistText, modifier = Modifier.weight(1f))
                            Text("4s/6s", style = MaterialTheme.typography.labelMedium, color = MistText, modifier = Modifier.weight(1f))
                            Text("SR", style = MaterialTheme.typography.labelMedium, color = MistText, modifier = Modifier.weight(0.8f))
                        }
                    }
                    items(innings.battingStats.values.filter { it.balls > 0 || it.isOut }) { b ->
                        Row(
                            Modifier.fillMaxWidth().background(TurfSurface.copy(alpha = 0.6f), RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(2f)) {
                                Text(b.name, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                                Text(b.dismissalText, style = MaterialTheme.typography.labelSmall, color = SlateDim)
                            }
                            Text("${b.runs} (${b.balls})", style = MaterialTheme.typography.labelMedium, color = StadiumGoldBright, modifier = Modifier.weight(1f))
                            Text("${b.fours}/${b.sixes}", style = MaterialTheme.typography.labelMedium, color = PureWhite, modifier = Modifier.weight(1f))
                            Text(String.format(Locale.US, "%.0f", b.strikeRate), style = MaterialTheme.typography.labelMedium, color = MistText, modifier = Modifier.weight(0.8f))
                        }
                    }
                    item {
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Text(strings.bowling.uppercase(), style = MaterialTheme.typography.labelLarge, color = BroadcastSky, modifier = Modifier.weight(2f))
                            Text("O", style = MaterialTheme.typography.labelMedium, color = MistText, modifier = Modifier.weight(0.8f))
                            Text("R", style = MaterialTheme.typography.labelMedium, color = MistText, modifier = Modifier.weight(0.8f))
                            Text("W", style = MaterialTheme.typography.labelMedium, color = MistText, modifier = Modifier.weight(0.8f))
                            Text("EC", style = MaterialTheme.typography.labelMedium, color = MistText, modifier = Modifier.weight(0.8f))
                        }
                    }
                    items(innings.bowlingStats.values.filter { it.legalBalls > 0 || it.runsConceded > 0 }) { bw ->
                        Row(
                            Modifier.fillMaxWidth().background(TurfSurface.copy(alpha = 0.6f), RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(bw.name, style = MaterialTheme.typography.bodyMedium, color = PureWhite, modifier = Modifier.weight(2f))
                            Text(bw.oversText, style = MaterialTheme.typography.labelMedium, color = PureWhite, modifier = Modifier.weight(0.8f))
                            Text("${bw.runsConceded}", style = MaterialTheme.typography.labelMedium, color = PureWhite, modifier = Modifier.weight(0.8f))
                            Text("${bw.wickets}", style = MaterialTheme.typography.labelMedium, color = StadiumGoldBright, modifier = Modifier.weight(0.8f))
                            Text(String.format(Locale.US, "%.1f", bw.economy), style = MaterialTheme.typography.labelMedium, color = MistText, modifier = Modifier.weight(0.8f))
                        }
                    }
                    item {
                        Spacer(Modifier.height(6.dp))
                        Text("${strings.extras}: ${innings.totalExtras} (Wd ${innings.wides}, Nb ${innings.noBalls})", style = MaterialTheme.typography.labelSmall, color = MistText)
                    }
                }
            }
        }
    }
}
