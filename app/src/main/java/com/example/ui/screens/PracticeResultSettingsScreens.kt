package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun PracticeScreen(
    strings: AppStrings,
    onLaunchPractice: (MatchMode) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TurfDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BackTopBar(title = strings.practiceMode.uppercase(), onBack = onBack)

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PracticeCard(
                title = strings.battingPractice,
                desc = strings.battingPracticeDesc,
                accent = StadiumGold,
                btnText = strings.playNow,
                onClick = { onLaunchPractice(MatchMode.PRACTICE_BATTING) },
                modifier = Modifier.weight(1f),
                tag = "practice_batting_btn"
            )
            PracticeCard(
                title = strings.bowlingPractice,
                desc = strings.bowlingPracticeDesc,
                accent = EmeraldLive,
                btnText = strings.playNow,
                onClick = { onLaunchPractice(MatchMode.PRACTICE_BOWLING) },
                modifier = Modifier.weight(1f),
                tag = "practice_bowling_btn"
            )
            PracticeCard(
                title = strings.fieldingPractice,
                desc = strings.fieldingPracticeDesc,
                accent = BroadcastSky,
                btnText = strings.playNow,
                onClick = { onLaunchPractice(MatchMode.PRACTICE_FIELDING) },
                modifier = Modifier.weight(1f),
                tag = "practice_fielding_btn"
            )
        }
    }
}

@Composable
private fun PracticeCard(
    title: String,
    desc: String,
    accent: Color,
    btnText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = TurfMid,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxHeight(0.85f)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.SportsCricket, contentDescription = title, tint = accent, modifier = Modifier.size(44.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title.uppercase(), style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                Spacer(Modifier.height(6.dp))
                Text(desc, style = MaterialTheme.typography.bodyMedium, color = MistText)
            }
            BroadcastButton(btnText, onClick = onClick, isPrimary = true, modifier = Modifier.fillMaxWidth(), tag = tag)
        }
    }
}

@Composable
fun MatchResultScreen(
    matchState: MatchState,
    strings: AppStrings,
    isHindi: Boolean,
    onRematch: () -> Unit,
    onTournamentNext: (() -> Unit)?,
    onNextCareerMatch: (() -> Unit)? = null,
    nextMatchLabel: String = "NEXT MATCH ►",
    onMainMenu: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0=Highlights, 1=Inn1, 2=Inn2
    val i1 = matchState.innings1
    val i2 = matchState.innings2
    val t1 = GameCatalog.teamById(i1.battingTeamId)
    val t2 = i2?.let { GameCatalog.teamById(it.battingTeamId) } ?: GameCatalog.teamById(i1.bowlingTeamId)
    val keyHighlights = (i1.allEvents + (i2?.allEvents ?: emptyList())).filter { it.isWicket || it.runsOffBat >= 4 }.takeLast(12)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TurfDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Trophy Header Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = TurfMid,
            border = BorderStroke(1.5.dp, StadiumGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = StadiumGold, modifier = Modifier.size(38.dp))
                    Column {
                        Text(if (isHindi) matchState.resultSummaryHi else matchState.resultSummaryEn, style = MaterialTheme.typography.headlineMedium, color = StadiumGoldBright)
                        Text("${strings.playerOfMatch}: ${matchState.playerOfMatchName} • ${matchState.playerOfMatchStat}", style = MaterialTheme.typography.labelSmall, color = EmeraldLive)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        TeamCrest(t1, size = 32.dp)
                        Text("${i1.runs}/${i1.wickets}", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                    }
                    if (i2 != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            TeamCrest(t2, size = 32.dp)
                            Text("${i2.runs}/${i2.wickets}", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                        }
                    }
                }
            }
        }

        // Tabs: Highlights / Wagon Wheel & Summary
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0 to strings.highlights, 1 to "${t1.code} ${strings.scorecard}", 2 to "${t2.code} ${strings.scorecard}").forEach { (idx, lbl) ->
                val sel = tab == idx
                Surface(
                    onClick = { tab = idx },
                    shape = RoundedCornerShape(10.dp),
                    color = if (sel) StadiumGold else TurfSurface,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text(lbl, style = MaterialTheme.typography.labelLarge, color = if (sel) TurfDeep else PureWhite)
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            when (tab) {
                0 -> {
                    Surface(shape = RoundedCornerShape(14.dp), color = TurfMid, border = BorderStroke(1.dp, TurfBorder), modifier = Modifier.weight(1.3f).fillMaxHeight()) {
                        LazyColumn(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (keyHighlights.isEmpty()) {
                                item { Text("Low-scoring thriller!", style = MaterialTheme.typography.bodyMedium, color = MistText) }
                            }
                            items(keyHighlights) { ev ->
                                Row(
                                    Modifier.fillMaxWidth().background(TurfSurface, RoundedCornerShape(8.dp)).padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ScorePip(ev)
                                    Column(Modifier.weight(1f)) {
                                        Text("${ev.over}.${ev.ballInOver} • ${ev.batterName}", style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                                        Text(if (isHindi) ev.commentaryHi else ev.commentaryEn, style = MaterialTheme.typography.labelSmall, color = MistText)
                                    }
                                }
                            }
                        }
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = TurfMid, border = BorderStroke(1.dp, TurfBorder), modifier = Modifier.weight(0.9f).fillMaxHeight()) {
                        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("WAGON WHEEL", style = MaterialTheme.typography.labelLarge, color = StadiumGold)
                            Spacer(Modifier.height(6.dp))
                            WagonWheelChart(
                                events = i1.allEvents + (i2?.allEvents ?: emptyList()),
                                modifier = Modifier.size(135.dp)
                            )
                        }
                    }
                }
                1 -> ResultInningsCard(i1, Modifier.fillMaxSize())
                2 -> if (i2 != null) ResultInningsCard(i2, Modifier.fillMaxSize())
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BroadcastButton(strings.mainMenu, onClick = onMainMenu, isPrimary = false, modifier = Modifier.weight(1f), tag = "result_menu_btn")
            if (onNextCareerMatch != null) {
                BroadcastButton(nextMatchLabel, onClick = onNextCareerMatch, isPrimary = true, modifier = Modifier.weight(1.3f), tag = "result_next_career_btn")
            } else if (onTournamentNext != null) {
                BroadcastButton(strings.nextRound, onClick = onTournamentNext, isPrimary = true, modifier = Modifier.weight(1f), tag = "result_next_round_btn")
            } else {
                BroadcastButton(strings.rematch, onClick = onRematch, isPrimary = true, modifier = Modifier.weight(1f), tag = "result_rematch_btn")
            }
        }
    }
}

@Composable
private fun ResultInningsCard(innings: InningsState, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(14.dp), color = TurfMid, border = BorderStroke(1.dp, TurfBorder), modifier = modifier) {
        LazyColumn(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(innings.battingStats.values.filter { it.balls > 0 || it.isOut }) { b ->
                Row(Modifier.fillMaxWidth().background(TurfSurface, RoundedCornerShape(6.dp)).padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(b.name, style = MaterialTheme.typography.bodyMedium, color = PureWhite, modifier = Modifier.weight(1.8f))
                    Text("${b.runs} (${b.balls})", style = MaterialTheme.typography.labelMedium, color = StadiumGoldBright, modifier = Modifier.weight(1f))
                    Text("4s:${b.fours} 6s:${b.sixes}", style = MaterialTheme.typography.labelSmall, color = MistText, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    career: CareerProfile,
    history: List<MatchRecord>,
    strings: AppStrings,
    isHindi: Boolean,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TurfDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BackTopBar(title = strings.profile.uppercase(), onBack = onBack)

        Row(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            // Career Summary
            Surface(shape = RoundedCornerShape(16.dp), color = TurfMid, border = BorderStroke(1.dp, StadiumGold.copy(alpha = 0.6f)), modifier = Modifier.weight(0.95f).fillMaxHeight()) {
                Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(career.playerName, style = MaterialTheme.typography.headlineLarge, color = StadiumGoldBright)
                        if (career.leadershipRole.badge.isNotEmpty()) {
                            Surface(shape = RoundedCornerShape(6.dp), color = StadiumGold) {
                                Text(
                                    career.leadershipRole.badge,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TurfDeep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        "${career.homeState.uppercase()} • FORM: ${career.formStatus.symbol} ${if (isHindi) career.formStatus.labelHi else career.formStatus.labelEn} • IND CHANCE: ${career.indiaSelectionChancePct}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldLive
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatMini("MATCHES", "${career.matchesPlayed}")
                        StatMini("WON", "${career.matchesWon}")
                        StatMini("CUPS", "${career.tournamentsWon}")
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatMini("ALL RUNS", "${career.totalAllFormatRuns}")
                        StatMini("ALL WKTS", "${career.totalAllFormatWickets}")
                        StatMini("SIXES", "${career.totalSixes}")
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = TurfSurface, border = BorderStroke(1.dp, TurfBorder), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("ALL-FORMAT RECORD", style = MaterialTheme.typography.labelLarge, color = StadiumGold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                StatMini("TEST", "${career.testRuns}R / ${career.testWickets}W")
                                StatMini("ODI", "${career.odiRuns}R / ${career.odiWickets}W")
                                StatMini("T20", "${career.t20Runs}R / ${career.t20Wickets}W")
                            }
                        }
                    }
                    RatingBar("HIGH SCORE", career.highestScore.coerceAtMost(100), EmeraldLive)
                }
            }

            // Recent Match History
            Surface(shape = RoundedCornerShape(16.dp), color = TurfMid, border = BorderStroke(1.dp, TurfBorder), modifier = Modifier.weight(1.25f).fillMaxHeight()) {
                Column(Modifier.padding(14.dp)) {
                    Text(strings.matchHistory.uppercase(), style = MaterialTheme.typography.titleLarge, color = StadiumGold)
                    Spacer(Modifier.height(8.dp))
                    if (history.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(strings.noMatchesYet, style = MaterialTheme.typography.bodyMedium, color = MistText)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(history) { rec ->
                                Row(
                                    Modifier.fillMaxWidth().background(TurfSurface, RoundedCornerShape(10.dp)).padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text("${rec.playerTeamCode} ${rec.playerScore} vs ${rec.opponentTeamCode} ${rec.opponentScore}", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                                        Text(if (isHindi) rec.summaryHi else rec.summaryEn, style = MaterialTheme.typography.labelSmall, color = MistText)
                                    }
                                    Text(
                                        text = if (rec.tied) "TIE" else if (rec.won) "WIN" else "LOSS",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (rec.tied) StadiumGold else if (rec.won) EmeraldLive else CricketCrimson
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = PureWhite, fontWeight = FontWeight.Black)
        Text(label, style = MaterialTheme.typography.labelSmall, color = SlateDim)
    }
}

@Composable
fun SettingsScreen(
    settings: GameSettings,
    strings: AppStrings,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TurfDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BackTopBar(title = strings.settings.uppercase(), onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingChipRow(
                label = strings.languageLabel,
                options = AppLanguage.entries.map { it to it.label },
                selected = settings.language,
                onSelect = { lang -> onUpdateSettings { it.copy(language = lang) } }
            )
            SettingChipRow(
                label = strings.difficultyLabel,
                options = listOf(Difficulty.EASY to strings.easy, Difficulty.MEDIUM to strings.medium, Difficulty.HARD to strings.hard),
                selected = settings.difficulty,
                onSelect = { d -> onUpdateSettings { it.copy(difficulty = d) } }
            )
            SettingChipRow(
                label = strings.graphicsLabel,
                options = listOf(GraphicsQuality.LOW to strings.low, GraphicsQuality.MEDIUM to strings.medium, GraphicsQuality.HIGH to strings.high),
                selected = settings.graphics,
                onSelect = { g -> onUpdateSettings { it.copy(graphics = g) } }
            )
            SettingChipRow(
                label = strings.lightingLabel,
                options = listOf(TimeOfDay.DAY to strings.day, TimeOfDay.NIGHT to strings.night),
                selected = settings.timeOfDay,
                onSelect = { t -> onUpdateSettings { it.copy(timeOfDay = t) } }
            )

            // Custom Difficulty Sliders
            Surface(shape = RoundedCornerShape(14.dp), color = TurfMid, border = BorderStroke(1.5.dp, StadiumGold.copy(alpha = 0.6f)), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("CUSTOM DIFFICULTY", style = MaterialTheme.typography.titleMedium, color = StadiumGoldBright)
                    SettingSliderRow(
                        label = "Bowler Speed",
                        value = settings.customBowlerSpeed,
                        range = 0.75f..1.30f,
                        valueText = "${(settings.customBowlerSpeed * 100).toInt()}%",
                        onValueChange = { v -> onUpdateSettings { it.copy(customBowlerSpeed = v) } },
                        tag = "slider_bowler_speed"
                    )
                    SettingSliderRow(
                        label = "Timing Window",
                        value = settings.customTimingWindow,
                        range = 0.70f..1.35f,
                        valueText = "${(settings.customTimingWindow * 100).toInt()}%",
                        onValueChange = { v -> onUpdateSettings { it.copy(customTimingWindow = v) } },
                        tag = "slider_timing_window"
                    )
                    SettingSliderRow(
                        label = "AI Aggression",
                        value = settings.customAiAggression,
                        range = 0.70f..1.35f,
                        valueText = "${(settings.customAiAggression * 100).toInt()}%",
                        onValueChange = { v -> onUpdateSettings { it.copy(customAiAggression = v) } },
                        tag = "slider_ai_aggression"
                    )
                }
            }

            SettingSwitchRow(strings.adaptiveAiLabel, settings.adaptiveAi) { v -> onUpdateSettings { it.copy(adaptiveAi = v) } }
            SettingSwitchRow(strings.sfxLabel, settings.sfxEnabled) { v -> onUpdateSettings { it.copy(sfxEnabled = v) } }
            SettingSwitchRow(strings.commentaryLabel, settings.commentaryEnabled) { v -> onUpdateSettings { it.copy(commentaryEnabled = v) } }
        }
    }
}

@Composable
private fun <T> SettingChipRow(
    label: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Surface(shape = RoundedCornerShape(14.dp), color = TurfMid, border = BorderStroke(1.dp, TurfBorder), modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = PureWhite, modifier = Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                options.forEach { (value, text) ->
                    val sel = value == selected
                    Surface(
                        onClick = { onSelect(value) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) StadiumGold else TurfSurface,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(text, style = MaterialTheme.typography.labelLarge, color = if (sel) TurfDeep else PureWhite)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(shape = RoundedCornerShape(14.dp), color = TurfMid, border = BorderStroke(1.dp, TurfBorder), modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = PureWhite)
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun SettingSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueText: String,
    onValueChange: (Float) -> Unit,
    tag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = StadiumGoldBright)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = StadiumGoldBright,
                activeTrackColor = StadiumGold
            ),
            modifier = Modifier.fillMaxWidth().testTag(tag)
        )
    }
}
