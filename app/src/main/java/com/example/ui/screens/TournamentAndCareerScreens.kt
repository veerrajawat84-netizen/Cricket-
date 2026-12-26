package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun TournamentScreen(
    tournament: TournamentState,
    strings: AppStrings,
    isHindi: Boolean,
    defaultTeamId: String,
    onCreateTournament: (String, Int) -> Unit,
    onPlayNext: () -> Unit,
    onBack: () -> Unit
) {
    var pickTeam by remember { mutableStateOf(defaultTeamId) }
    var pickOvers by remember { mutableIntStateOf(5) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArcadeNavy)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BackTopBar(
            title = strings.tournament.uppercase(),
            onBack = onBack,
            trailing = {
                if (tournament.active) {
                    BroadcastButton(strings.resetTournament, onClick = { onCreateTournament(pickTeam, pickOvers) }, isPrimary = false, tag = "reset_cup_btn")
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!tournament.active && tournament.fixtures.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ArcadeNavyCard,
                    border = BorderStroke(2.5.dp, ArcadeInk),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ArcadeLime, modifier = Modifier.size(32.dp))
                            Text("8-Team Knockout Cup", style = MaterialTheme.typography.headlineMedium, color = ArcadeCream)
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(GameCatalog.teams) { t ->
                                val sel = t.id == pickTeam
                                Surface(
                                    onClick = { pickTeam = t.id },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (sel) ArcadeLime else ArcadeNavyElevated,
                                    border = BorderStroke(2.dp, ArcadeInk),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TeamCrest(t, size = 26.dp)
                                        Text(t.code, style = MaterialTheme.typography.labelLarge, color = if (sel) ArcadeInk else ArcadeCream)
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(2, 5, 10).forEach { ov ->
                                val sel = pickOvers == ov
                                Surface(
                                    onClick = { pickOvers = ov },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (sel) EmeraldLive else ArcadeNavyElevated,
                                    border = BorderStroke(2.dp, ArcadeInk),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                                        Text("$ov ${strings.overs}", style = MaterialTheme.typography.labelLarge, color = if (sel) ArcadeInk else ArcadeCream)
                                    }
                                }
                            }
                        }
                        BroadcastButton(strings.startTournament, onClick = { onCreateTournament(pickTeam, pickOvers) }, isPrimary = true, tag = "start_cup_btn")
                    }
                }
            } else {
                if (tournament.championId != null) {
                    val champ = GameCatalog.teamById(tournament.championId)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ArcadeLime.copy(alpha = 0.2f),
                        border = BorderStroke(2.5.dp, ArcadeLime),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ArcadeLime, modifier = Modifier.size(34.dp))
                            Spacer(Modifier.width(12.dp))
                            TeamCrest(champ, size = 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Text("${strings.champion}: ${if (isHindi) champ.nameHi else champ.nameEn}", style = MaterialTheme.typography.headlineMedium, color = ArcadeLime)
                        }
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BracketColumn(strings.quarterFinal, tournament.fixtures.filter { it.round == 0 }, tournament.playerTeamId, Modifier.weight(1f))
                    BracketColumn(strings.semiFinal, tournament.fixtures.filter { it.round == 1 }, tournament.playerTeamId, Modifier.weight(1f))
                    BracketColumn(strings.finalMatch, tournament.fixtures.filter { it.round == 2 }, tournament.playerTeamId, Modifier.weight(1f))
                }

                if (tournament.active && tournament.championId == null) {
                    BroadcastButton(
                        text = "${strings.playNow} • ${when (tournament.currentRound) { 0 -> strings.quarterFinal; 1 -> strings.semiFinal; else -> strings.finalMatch }}",
                        onClick = onPlayNext,
                        isPrimary = true,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "play_tournament_match_btn"
                    )
                }
            }
        }
    }
}

@Composable
private fun BracketColumn(
    title: String,
    fixtures: List<TournamentFixture>,
    playerTeamId: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title.uppercase(), style = MaterialTheme.typography.labelLarge, color = ArcadeLime)
        if (fixtures.isEmpty()) {
            Surface(shape = RoundedCornerShape(10.dp), color = ArcadeNavyElevated.copy(alpha = 0.5f), border = BorderStroke(2.dp, ArcadeInk), modifier = Modifier.fillMaxWidth().height(54.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text("TBD", style = MaterialTheme.typography.labelSmall, color = SlateDim)
                }
            }
        } else {
            fixtures.forEach { f ->
                val a = GameCatalog.teamById(f.teamAId)
                val b = GameCatalog.teamById(f.teamBId)
                val hasPlayer = f.teamAId == playerTeamId || f.teamBId == playerTeamId
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ArcadeNavyCard,
                    border = BorderStroke(2.dp, if (hasPlayer) ArcadeLime else ArcadeInk),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(a.code, style = MaterialTheme.typography.labelLarge, color = if (f.winnerId == a.id) EmeraldLive else ArcadeCream)
                            Text("vs", style = MaterialTheme.typography.labelSmall, color = SlateDim)
                            Text(b.code, style = MaterialTheme.typography.labelLarge, color = if (f.winnerId == b.id) EmeraldLive else ArcadeCream)
                        }
                        if (f.scoreLine.isNotEmpty()) {
                            Text(f.scoreLine, style = MaterialTheme.typography.labelSmall, color = MistText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Rich Neo-Brutalist Career Hub inspired by tactile arcade cricket management screens:
 * - Match Day Fixture Card with both team crests, VS badge, SIM & PLAY buttons
 * - Press Conference Interactive Dilemma Card
 * - Season Goal Progress Bar + Training Nets shortcut
 * - Chunky Career Grid (Skills, Tournament, Teams, Records, Recap Poster, Difficulty)
 * - Player Profile Card with illustrated avatar, Form strip & inline skill upgrades
 */
@Composable
fun CareerScreen(
    career: CareerProfile,
    strings: AppStrings,
    isHindi: Boolean,
    matchConfig: MatchConfig,
    onUpdateCareer: ((CareerProfile) -> CareerProfile) -> Unit,
    onUpgradeSkill: (String) -> Unit,
    onPlayFixture: () -> Unit,
    onSimFixture: () -> MatchRecord,
    onAnswerPress: (Boolean) -> Unit,
    onSelectTier: (CareerTier) -> Unit = {},
    onSelectCareerTeam: (String) -> Unit = {},
    onResetCareerToZero: () -> Unit = {},
    onOpenCreateCareer: () -> Unit = {},
    onToggleMyPlayerOnly: () -> Unit = {},
    onSignSponsor: (String) -> Unit = {},
    onBuyGear: (String) -> Unit = {},
    onOpenAuction: () -> Unit = {},
    onFanCheer: () -> Unit = {},
    onRetire: () -> Unit = {},
    onSelectFormat: (MatchFormat) -> Unit = {},
    onRespondCaptainOffer: (Boolean) -> Unit = {},
    onDismissInterview: () -> Unit = {},
    onStartWorldTour: (WorldTourStop) -> Unit = {},
    onOpenPractice: () -> Unit,
    onOpenTournament: () -> Unit,
    onOpenTeams: () -> Unit,
    onOpenRecords: () -> Unit,
    onBack: () -> Unit
) {
    val activeTier = career.activeTier
    val tierTeams = GameCatalog.teamsForTier(activeTier)
    val myTeam = tierTeams.firstOrNull { it.id == career.teamId } ?: tierTeams.first()
    val oppTeam = tierTeams.firstOrNull { it.id == matchConfig.opponentTeamId && it.id != myTeam.id }
        ?: tierTeams.firstOrNull { it.id != myTeam.id }
        ?: tierTeams.first()
    val skinColor = GameCatalog.skinTones.getOrElse(career.skinToneIndex) { GameCatalog.skinTones.first() }

    var showRecap by remember { mutableStateOf(false) }
    var showPress by remember { mutableStateOf(false) }
    var showSkillsModal by remember { mutableStateOf(false) }
    var showDealsModal by remember { mutableStateOf(false) }
    var showTablesDialog by remember { mutableStateOf(false) }
    var tablesInitialTab by remember { mutableIntStateOf(0) }
    var showWorldTourDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showFarewell by remember { mutableStateOf(false) }
    var lastSimToast by remember { mutableStateOf<String?>(null) }

    val nextTier = CareerTier.entries.firstOrNull { it.order == career.currentTier.order + 1 }
    val goalRuns = nextTier?.requiredRuns ?: 520
    val goalProgress = (career.totalRuns.toFloat() / goalRuns.coerceAtLeast(1)).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize().background(ArcadeNavy)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BackTopBar(
                title = "CAREER HUB",
                onBack = onBack,
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ArcadeLime,
                            border = BorderStroke(2.dp, ArcadeInk),
                            modifier = Modifier.heightIn(min = 42.dp).testTag("my_player_locked_badge")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = ArcadeInk, modifier = Modifier.size(14.dp))
                                Text(
                                    "MY PLAYER",
                                    fontFamily = BarlowCondensed,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = ArcadeInk
                                )
                            }
                        }
                        Surface(
                            onClick = onOpenCreateCareer,
                            shape = RoundedCornerShape(10.dp),
                            color = ArcadeSky,
                            border = BorderStroke(2.dp, ArcadeInk),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("hub_create_career_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text("NEW", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 12.sp, color = ArcadeInk)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ArcadeInk,
                            border = BorderStroke(2.dp, ArcadeLime)
                        ) {
                            Text(
                                "S${career.seasonNumber} • ${career.coins} ◉",
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = ArcadeLime,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Sim result notification strip
                if (lastSimToast != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ArcadeLime,
                        border = BorderStroke(2.dp, ArcadeInk),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            lastSimToast!!,
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = ArcadeInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // 0. ZERO -> INDIA CAREER PATHWAY STEPPER (8 Tiers including Domestic & 10-Team Premier T20 League)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(CareerTier.entries) { tier ->
                        val unlocked = tier.order <= career.currentTier.order
                        val selected = tier == activeTier
                        Surface(
                            onClick = { if (unlocked) onSelectTier(tier) },
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                selected -> ArcadeLime
                                unlocked -> ArcadeNavyCard
                                else -> ArcadeNavyElevated.copy(alpha = 0.55f)
                            },
                            border = BorderStroke(if (selected) 2.5.dp else 1.5.dp, if (selected) ArcadeInk else if (unlocked) ArcadeSky else ArcadeInk),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("tier_${tier.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = if (selected) ArcadeInk else if (unlocked) ArcadeLime else SlateDim,
                                    modifier = Modifier.size(16.dp)
                                )
                                Column {
                                    Text(
                                        text = if (isHindi) tier.titleHi else tier.titleEn,
                                        fontFamily = BarlowCondensed,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp,
                                        color = if (selected) ArcadeInk else if (unlocked) ArcadeCream else SlateDim,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (unlocked) tier.formatEn else "AVG ${tier.requiredAvg.toInt()} • ${tier.requiredRating} OVR",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 9.sp,
                                        color = if (selected) ArcadeNavy else MistText
                                    )
                                }
                            }
                        }
                    }
                }

                // Active League Team Picker Strip (4 State teams or 10 Premier T20 Franchises or National XIs)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(tierTeams) { t ->
                        val isMine = t.id == myTeam.id
                        Surface(
                            onClick = { onSelectCareerTeam(t.id) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isMine) ArcadeSky else ArcadeNavyCard,
                            border = BorderStroke(2.dp, if (isMine) ArcadeInk else TurfBorder),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TeamCrest(t, size = 24.dp)
                                Text(
                                    t.code,
                                    fontFamily = BarlowCondensed,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = if (isMine) ArcadeInk else ArcadeCream
                                )
                            }
                        }
                    }
                }

                // 1. MATCH DAY FIXTURE CARD (Top Hero)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ArcadeCream,
                    border = BorderStroke(3.dp, ArcadeInk),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TeamCrest(myTeam, size = 44.dp)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ArcadeSky,
                                    border = BorderStroke(2.dp, ArcadeInk)
                                ) {
                                    Text("VS", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 15.sp, color = ArcadeInk, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                }
                                TeamCrest(oppTeam, size = 44.dp)
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("${myTeam.code} v ${oppTeam.code}", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 20.sp, color = ArcadeInk)
                                        Surface(
                                            shape = RoundedCornerShape(5.dp),
                                            color = if (career.seriesRound >= 3) ArcadeCoral else ArcadeNavy,
                                            border = BorderStroke(1.dp, ArcadeInk)
                                        ) {
                                            Text(
                                                career.seriesStageLabel,
                                                fontFamily = JetBrainsMono,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 8.sp,
                                                color = if (career.seriesRound >= 3) PureWhite else ArcadeLime,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        "${if (isHindi) activeTier.titleHi else activeTier.titleEn} • ${career.selectedFormat.defaultOvers} OV • ${career.selectedFormat.ballLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (career.selectedFormat.isRedBall) ArcadeCoral else ArcadeNavyElevated
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BroadcastButton(
                                    text = "SIM",
                                    onClick = {
                                        val prevTier = career.currentTier
                                        val rec = onSimFixture()
                                        val statusNote = if (nextTier != null && career.currentTier == prevTier) {
                                            " • Keep performing for selection!"
                                        } else ""
                                        lastSimToast = "SIM: ${rec.playerTeamCode} ${rec.playerScore} vs ${rec.opponentTeamCode} ${rec.opponentScore} • ${if (rec.won) "WIN +${activeTier.matchRewardCoins}◉" else "LOSS +${activeTier.matchRewardCoins / 2}◉"}$statusNote"
                                    },
                                    isPrimary = false,
                                    modifier = Modifier.width(88.dp),
                                    tag = "career_sim_btn"
                                )
                                BroadcastButton(
                                    text = "PLAY ►",
                                    onClick = onPlayFixture,
                                    isPrimary = true,
                                    modifier = Modifier.width(116.dp),
                                    tag = "career_play_fixture_btn"
                                )
                            }
                        }

                        // Format Selector Strip: T20 / ODI / TEST (Red Ball)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (isHindi) "फॉर्मेट:" else "FORMAT:",
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = ArcadeNavy
                            )
                            MatchFormat.entries.forEach { fmt ->
                                val active = career.selectedFormat == fmt
                                val bg = when {
                                    active && fmt.isRedBall -> ArcadeCoral
                                    active -> ArcadeLime
                                    else -> ArcadeNavy.copy(alpha = 0.12f)
                                }
                                Surface(
                                    onClick = { onSelectFormat(fmt) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = bg,
                                    border = BorderStroke(if (active) 2.dp else 1.dp, ArcadeInk),
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("format_${fmt.name.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            if (fmt.isRedBall) "TEST • RED BALL" else fmt.shortLabel,
                                            fontFamily = BarlowCondensed,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 14.sp,
                                            color = if (active && fmt.isRedBall) PureWhite else ArcadeInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. PRESS CONFERENCE BANNER + PROMOTION GOAL ROW
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Press Dilemma / Post-Match Interview
                    Surface(
                        onClick = { showPress = true },
                        shape = RoundedCornerShape(14.dp),
                        color = if (career.pendingInterview) ArcadeCoral.copy(alpha = 0.25f) else ArcadeNavyCard,
                        border = BorderStroke(if (career.pendingInterview) 3.dp else 2.5.dp, if (career.pendingInterview) ArcadeCoral else ArcadeGold),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("career_press_btn")
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                Icons.Default.Mic,
                                contentDescription = null,
                                tint = if (career.pendingInterview) ArcadeCoral else ArcadeGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (career.pendingInterview) "MEDIA INTERVIEW LIVE!" else "THE PRESS ARE WAITING",
                                    fontFamily = BarlowCondensed,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = if (career.pendingInterview) ArcadeLime else ArcadeGold
                                )
                                Text(
                                    if (career.pendingInterview) "Great knock! Tap to speak to press" else "Answer for +XP & Coins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistText
                                )
                            }
                            Text("›", color = ArcadeLime, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    // Next Tier Performance-Based Selection Card (NO time-based auto promotion!)
                    val selStatus = nextTier?.let { career.checkSelectionEligibility(it) }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ArcadeNavyCard,
                        border = BorderStroke(2.5.dp, if (selStatus?.isEligible == true) EmeraldLive else ArcadeInk),
                        modifier = Modifier.weight(1.25f)
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (nextTier != null) "SELECTION: ${nextTier.titleEn.uppercase()}" else "NATIONAL XI MAX TIER",
                                    fontFamily = BarlowCondensed,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = ArcadeSky,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    if (nextTier == null) "LEGEND" else "AVG ${String.format(java.util.Locale.US, "%.1f", career.battingAverage)}",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 9.sp,
                                    color = if (selStatus?.avgOk != false) ArcadeLime else ArcadeGold
                                )
                            }
                            if (nextTier != null && selStatus != null) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                    SelectionReqChip("R ${career.totalRuns}/${selStatus.requiredRuns}", selStatus.runsOk)
                                    SelectionReqChip("AVG ${String.format(java.util.Locale.US, "%.0f", selStatus.requiredAvg)}+", selStatus.avgOk)
                                    SelectionReqChip("OVR ${selStatus.requiredRating}+", selStatus.ratingOk)
                                    if (selStatus.requiredWickets > 0) {
                                        SelectionReqChip("W ${career.totalWickets}/${selStatus.requiredWickets}", selStatus.wktsOk)
                                    }
                                    if (selStatus.requiredForm > 0f) {
                                        SelectionReqChip("FRM ${selStatus.requiredForm.toInt()}+", selStatus.formOk)
                                    }
                                }
                            }
                            Box(
                                Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)).background(ArcadeInk)
                            ) {
                                Box(Modifier.fillMaxWidth(goalProgress).fillMaxHeight().background(if (selStatus?.isEligible == true) EmeraldLive else ArcadeLime))
                            }
                        }
                    }
                }

                // 3. YOUR CAREER TACTILE GRID (Clean 2x3 layout — Auction STRICTLY IPL-only!)
                val isIplWindow = career.activeTier.isIplStage
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CareerTile(
                            title = "DEALS",
                            subtitle = "${career.signedSponsorIds.size} Sponsors",
                            icon = Icons.Default.Paid,
                            badge = "₹",
                            accent = EmeraldLive,
                            onClick = { showDealsModal = true },
                            modifier = Modifier.weight(1f),
                            tag = "hub_deals_btn"
                        )
                        CareerTile(
                            title = "SKILLS",
                            subtitle = "${career.xpPoints} pts",
                            icon = Icons.Default.TrendingUp,
                            badge = if (career.xpPoints > 0) "${career.xpPoints}" else null,
                            accent = ArcadeLime,
                            onClick = { showSkillsModal = true },
                            modifier = Modifier.weight(1f),
                            tag = "hub_skills_btn"
                        )
                        CareerTile(
                            title = "AUCTION",
                            subtitle = if (isIplWindow) "IPL Live" else "IPL Only",
                            icon = if (isIplWindow) Icons.Default.Gavel else Icons.Default.Lock,
                            badge = if (isIplWindow) "LIVE" else null,
                            accent = if (isIplWindow) ArcadeLime else SlateDim,
                            onClick = {
                                if (isIplWindow) {
                                    onOpenAuction()
                                } else {
                                    lastSimToast = if (isHindi) {
                                        "ऑक्शन सिर्फ IPL के समय (U-19 IPL / IPL T20) खुलता है!"
                                    } else {
                                        "Auction opens ONLY during IPL stages (U-19 IPL / IPL T20)!"
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            tag = "hub_auction_btn"
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CareerTile(
                            title = "TABLES",
                            subtitle = "Runs/Wkts/Pts",
                            icon = Icons.Default.Leaderboard,
                            badge = null,
                            accent = ArcadeLime,
                            onClick = {
                                tablesInitialTab = 0
                                showTablesDialog = true
                            },
                            modifier = Modifier.weight(1f),
                            tag = "hub_tables_btn"
                        )
                        CareerTile(
                            title = "TOUR",
                            subtitle = "India World Tour",
                            icon = Icons.Default.FlightTakeoff,
                            badge = if (career.worldTourCompletedIds.size < GameCatalog.worldTourStops.size) "NEW" else null,
                            accent = ArcadeSky,
                            onClick = { showWorldTourDialog = true },
                            modifier = Modifier.weight(1f),
                            tag = "hub_world_tour_btn"
                        )
                        CareerTile(
                            title = "NEWS",
                            subtitle = "IND ${career.indiaSelectionChancePct}%",
                            icon = Icons.Default.Newspaper,
                            badge = if (career.newsFeed.isNotEmpty()) "${career.indiaSelectionChancePct}%" else null,
                            accent = ArcadeCoral,
                            onClick = {
                                tablesInitialTab = 3
                                showTablesDialog = true
                            },
                            modifier = Modifier.weight(1f),
                            tag = "hub_news_btn"
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CareerTile(
                            title = "NETS",
                            subtitle = "Train",
                            icon = Icons.Default.FitnessCenter,
                            badge = null,
                            accent = ArcadeSky,
                            onClick = onOpenPractice,
                            modifier = Modifier.weight(1f),
                            tag = "hub_nets_btn"
                        )
                        CareerTile(
                            title = "CUP",
                            subtitle = "8-Team",
                            icon = Icons.Default.EmojiEvents,
                            badge = null,
                            accent = ArcadeGold,
                            onClick = onOpenTournament,
                            modifier = Modifier.weight(1f),
                            tag = "hub_cup_btn"
                        )
                        CareerTile(
                            title = "RECAP",
                            subtitle = "Poster",
                            icon = Icons.Default.Badge,
                            badge = null,
                            accent = ArcadeCoral,
                            onClick = { showRecap = true },
                            modifier = Modifier.weight(1f),
                            tag = "hub_recap_btn"
                        )
                    }
                }

                // 4. PLAYER PROFILE + FORM STRIP CARD
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ArcadeCream,
                    border = BorderStroke(3.dp, ArcadeInk),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1.1f)) {
                            PlayerAvatarBadge(myTeam, skinColor, career.overallRating, size = 56.dp)
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        "${career.playerName.uppercase()} #${career.jerseyNumber}",
                                        fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 22.sp, color = ArcadeInk
                                    )
                                    if (career.leadershipRole.badge.isNotEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(5.dp),
                                            color = if (career.leadershipRole == LeadershipRole.CAPTAIN) ArcadeGold else ArcadeSky,
                                            border = BorderStroke(1.5.dp, ArcadeInk)
                                        ) {
                                            Text(
                                                career.leadershipRole.badge,
                                                fontFamily = BarlowCondensed,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 12.sp,
                                                color = ArcadeInk,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    val fStatus = career.formStatus
                                    val fColor = when (fStatus) {
                                        FormStatus.PRIME -> EmeraldLive
                                        FormStatus.HOT -> ArcadeGold
                                        FormStatus.STEADY -> ArcadeSky
                                        FormStatus.COLD -> Color(0xFFFF8F00)
                                        FormStatus.DOWN -> ArcadeCoral
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(5.dp),
                                        color = fColor,
                                        border = BorderStroke(1.dp, ArcadeInk)
                                    ) {
                                        Text(
                                            "${fStatus.symbol} ${if (isHindi) fStatus.labelHi else fStatus.labelEn}",
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 8.sp,
                                            color = ArcadeInk,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    "${career.homeState.uppercase()} • AGE ${career.age} • ${career.role.name.replace('_', ' ')} • IND CHANCE ${career.indiaSelectionChancePct}%",
                                    style = MaterialTheme.typography.labelSmall, color = ArcadeNavyElevated
                                )
                                Text(
                                    "TEST ${career.testRuns}R • ODI ${career.odiRuns}R • T20 ${career.t20Runs}R • ALL ${career.totalAllFormatRuns}R / ${career.totalAllFormatWickets}W",
                                    fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = ArcadeNavy
                                )
                                if (career.contractSalaryCr > 0f) {
                                    Text(
                                        "CONTRACT: ₹${String.format(java.util.Locale.US, "%.2f", career.contractSalaryCr)}Cr/S • EARNED: ₹${String.format(java.util.Locale.US, "%.2f", career.totalSalaryEarnedCr)}Cr",
                                        fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = EmeraldLive
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                                    Text("FORM:", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 12.sp, color = ArcadeCoral)
                                    val form = if (career.formScores.isEmpty()) listOf(0) else career.formScores
                                    form.forEach { sc ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (sc >= 30) ArcadeLime else ArcadeNavy)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("$sc", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = if (sc >= 30) ArcadeInk else ArcadeCream)
                                        }
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                onClick = onFanCheer,
                                shape = RoundedCornerShape(10.dp),
                                color = ArcadeGold,
                                border = BorderStroke(2.dp, ArcadeInk),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("career_cheer_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                    Icon(Icons.Default.Campaign, contentDescription = "Fan Cheer", tint = ArcadeInk, modifier = Modifier.size(20.dp))
                                }
                            }
                            Surface(
                                onClick = {
                                    onRetire()
                                    showFarewell = true
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = ArcadeCoral,
                                border = BorderStroke(2.dp, ArcadeInk),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("career_retire_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                    Text("RETIRE", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 14.sp, color = ArcadeCream)
                                }
                            }
                            Surface(onClick = onOpenTeams, shape = RoundedCornerShape(10.dp), color = ArcadeNavy, border = BorderStroke(2.dp, ArcadeInk), modifier = Modifier.heightIn(min = 48.dp)) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                    Text("TEAMS", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 14.sp, color = ArcadeCream)
                                }
                            }
                            Surface(onClick = onOpenRecords, shape = RoundedCornerShape(10.dp), color = ArcadeNavy, border = BorderStroke(2.dp, ArcadeInk), modifier = Modifier.heightIn(min = 48.dp)) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                    Text("RECORDS", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 14.sp, color = ArcadeLime)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recap Poster Modal
        if (showRecap) {
            CareerRecapPosterDialog(career = career, onDismiss = { showRecap = false })
        }

        // Contracts, Sponsors & Gear Modal
        if (showDealsModal) {
            ContractsSponsorsDialog(
                career = career,
                isHindi = isHindi,
                onSignSponsor = { id ->
                    onSignSponsor(id)
                    val deal = GameCatalog.sponsorCatalog.firstOrNull { it.id == id }
                    if (deal != null) lastSimToast = "SIGNED: ${deal.brandName} (+${deal.signingBonusCoins}◉ bonus!)"
                },
                onBuyGear = { id ->
                    onBuyGear(id)
                    val gear = GameCatalog.gearCatalog.firstOrNull { it.id == id }
                    if (gear != null) lastSimToast = "EQUIPPED: ${gear.nameEn} (Stats boosted!)"
                },
                onDismiss = { showDealsModal = false }
            )
        }

        // Press Question Modal
        if (showPress) {
            PressDilemmaDialog(
                playerName = career.playerName,
                onBold = {
                    onAnswerPress(true)
                    onDismissInterview()
                    showPress = false
                    lastSimToast = "PRESS: Bold statement! +2 Skill Pts & +40 Coins"
                },
                onCalm = {
                    onAnswerPress(false)
                    onDismissInterview()
                    showPress = false
                    lastSimToast = "PRESS: Team-first response! +1 Skill Pt & +60 Coins"
                },
                onDismiss = {
                    onDismissInterview()
                    showPress = false
                }
            )
        }

        // Skills Upgrade & Appearance Modal
        if (showSkillsModal) {
            SkillsAndAppearanceDialog(
                career = career,
                strings = strings,
                onUpdateCareer = onUpdateCareer,
                onUpgradeSkill = onUpgradeSkill,
                onRequestReset = {
                    showSkillsModal = false
                    showResetConfirm = true
                },
                onDismiss = { showSkillsModal = false }
            )
        }

        // Safe Reset Career to Zero Confirmation
        if (showResetConfirm) {
            Box(
                modifier = Modifier.fillMaxSize().background(ArcadeInk.copy(alpha = 0.88f)).clickable { showResetConfirm = false },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ArcadeNavyCard,
                    border = BorderStroke(3.dp, ArcadeCoral),
                    modifier = Modifier.widthIn(max = 420.dp).padding(16.dp).clickable(enabled = false) {}
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            if (isHindi) "करियर 0 से शुरू करें?" else "START CAREER FROM 0?",
                            fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 24.sp, color = ArcadeCoral
                        )
                        Text(
                            if (isHindi) "आप क्लब क्रिकेट (Age 13) से 0 रन और 0 मैच के साथ फिर शुरू करेंगे।"
                            else "Resets your runs, matches, and tier back to Club Cricket (Age 13, 0 stats).",
                            style = MaterialTheme.typography.bodyMedium, color = ArcadeCream
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BroadcastButton("CANCEL", onClick = { showResetConfirm = false }, isPrimary = false, modifier = Modifier.weight(1f))
                            BroadcastButton(
                                text = "RESET TO 0",
                                onClick = {
                                    onResetCareerToZero()
                                    showResetConfirm = false
                                    lastSimToast = "Career reset to 0! Starting at Club Cricket (Age 13)."
                                },
                                isPrimary = true,
                                modifier = Modifier.weight(1f),
                                tag = "confirm_reset_career_btn"
                            )
                        }
                    }
                }
            }
        }
        // Grand Farewell Ceremony Party Modal
        if (showFarewell) {
            FarewellCeremonyDialog(
                career = career,
                isHindi = isHindi,
                onFanCheer = onFanCheer,
                onStartNewLegend = {
                    onResetCareerToZero()
                    showFarewell = false
                    lastSimToast = "New Legend started at Age 13 (Club Cricket)!"
                },
                onDismiss = { showFarewell = false }
            )
        }

        // Points Table / Most Runs / Most Wickets / News Modal
        if (showTablesDialog) {
            LeagueTablesDialog(
                career = career,
                isHindi = isHindi,
                initialTab = tablesInitialTab,
                onDismiss = { showTablesDialog = false }
            )
        }

        // India World Tour Modal
        if (showWorldTourDialog) {
            WorldTourDialog(
                career = career,
                isHindi = isHindi,
                onPlayStop = { stop ->
                    showWorldTourDialog = false
                    onStartWorldTour(stop)
                },
                onDismiss = { showWorldTourDialog = false }
            )
        }

        // Coach Captain / Vice-Captain Offer Modal
        val pendingRole = career.captainOfferPending
        if (pendingRole != null) {
            Box(
                modifier = Modifier.fillMaxSize().background(ArcadeInk.copy(alpha = 0.88f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ArcadeNavyCard,
                    border = BorderStroke(3.dp, ArcadeGold),
                    modifier = Modifier.widthIn(max = 440.dp).padding(16.dp).testTag("captain_offer_dialog")
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ArcadeGold, modifier = Modifier.size(32.dp))
                            Text(
                                text = "COACH OFFER: ${pendingRole.titleEn}!",
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 24.sp,
                                color = ArcadeGold
                            )
                        }
                        Text(
                            text = if (isHindi) {
                                "कोच ने आपके शानदार प्रदर्शन से खुश होकर आपको ${pendingRole.titleEn} (${pendingRole.badge}) का ऑफर दिया है! क्या आप स्वीकार करते हैं?"
                            } else {
                                "Impressed by your brilliant form, the coach is offering you ${pendingRole.titleEn} (${pendingRole.badge})! Captains earn +10% match bonus & boost India selection chances."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArcadeCream
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BroadcastButton(
                                text = "DECLINE",
                                onClick = {
                                    onRespondCaptainOffer(false)
                                    lastSimToast = "Offer declined. Focusing on personal form."
                                },
                                isPrimary = false,
                                modifier = Modifier.weight(1f),
                                tag = "decline_captain_btn"
                            )
                            BroadcastButton(
                                text = "ACCEPT ${pendingRole.badge}",
                                onClick = {
                                    onRespondCaptainOffer(true)
                                    lastSimToast = "CONGRATS! You are now ${pendingRole.titleEn} (${pendingRole.badge})!"
                                },
                                isPrimary = true,
                                modifier = Modifier.weight(1f),
                                tag = "accept_captain_btn"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectionReqChip(label: String, met: Boolean) {
    Surface(
        shape = RoundedCornerShape(5.dp),
        color = if (met) EmeraldLive.copy(alpha = 0.22f) else ArcadeInk.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, if (met) EmeraldLive else ArcadeBorder)
    ) {
        Text(
            text = if (met) "✓ $label" else label,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            color = if (met) EmeraldLive else MistText,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            maxLines = 1
        )
    }
}

@Composable
private fun CareerTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badge: String?,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    Box(modifier = modifier.height(82.dp)) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(14.dp),
            color = ArcadeNavyCard,
            border = BorderStroke(2.5.dp, ArcadeInk),
            modifier = Modifier.fillMaxSize().testTag(tag)
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
                Column {
                    Text(title, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = ArcadeCream, maxLines = 1)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MistText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        if (badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (badge == "NEW") ArcadeLime else ArcadeCoral)
                    .border(1.5.dp, ArcadeInk, RoundedCornerShape(6.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(badge, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 10.sp, color = ArcadeInk)
            }
        }
    }
}

@Composable
private fun PressDilemmaDialog(
    playerName: String,
    onBold: () -> Unit,
    onCalm: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(ArcadeInk.copy(alpha = 0.85f)).clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ArcadeNavyCard,
            border = BorderStroke(3.dp, ArcadeGold),
            modifier = Modifier.widthIn(max = 460.dp).padding(16.dp).clickable(enabled = false) {}
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("POST-MATCH PRESS", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 24.sp, color = ArcadeGold)
                Text(
                    "\"$playerName, fans are expecting fireworks next match. What's your game plan?\"",
                    style = MaterialTheme.typography.bodyLarge,
                    color = ArcadeCream
                )
                BroadcastButton("GO ALL-OUT ATTACK (+2 PTS)", onClick = onBold, isPrimary = true, modifier = Modifier.fillMaxWidth())
                BroadcastButton("PLAY SMART FOR THE TEAM (+60 ◉)", onClick = onCalm, isPrimary = false, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SkillsAndAppearanceDialog(
    career: CareerProfile,
    strings: AppStrings,
    onUpdateCareer: ((CareerProfile) -> CareerProfile) -> Unit,
    onUpgradeSkill: (String) -> Unit,
    onRequestReset: () -> Unit,
    onDismiss: () -> Unit
) {
    var nameDraft by remember(career.playerName) { mutableStateOf(career.playerName) }
    Box(
        modifier = Modifier.fillMaxSize().background(ArcadeInk.copy(alpha = 0.88f)).clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ArcadeNavyCard,
            border = BorderStroke(3.dp, ArcadeLime),
            modifier = Modifier.widthIn(max = 520.dp).padding(16.dp).clickable(enabled = false) {}
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${strings.skills.uppercase()} • ${career.xpPoints} PTS", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 24.sp, color = ArcadeLime)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = onRequestReset,
                            shape = RoundedCornerShape(10.dp),
                            color = ArcadeCoral.copy(alpha = 0.2f),
                            border = BorderStroke(2.dp, ArcadeCoral),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("reset_career_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                Text("RESET 0", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 13.sp, color = ArcadeCoral)
                            }
                        }
                        BroadcastButton("DONE", onClick = onDismiss, isPrimary = false, modifier = Modifier.width(86.dp))
                    }
                }
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = {
                        nameDraft = it.take(20)
                        onUpdateCareer { c -> c.copy(playerName = nameDraft) }
                    },
                    label = { Text(strings.playerName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                // Jersey # Stepper & Role Selector
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = { onUpdateCareer { it.copy(jerseyNumber = (it.jerseyNumber - 1).coerceAtLeast(1)) } },
                        shape = RoundedCornerShape(8.dp), color = ArcadeNavyElevated, border = BorderStroke(1.5.dp, ArcadeInk),
                        modifier = Modifier.size(48.dp)
                    ) { Box(contentAlignment = Alignment.Center) { Text("-", fontSize = 20.sp, color = ArcadeLime) } }
                    Text("#${career.jerseyNumber}", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 20.sp, color = ArcadeGold)
                    Surface(
                        onClick = { onUpdateCareer { it.copy(jerseyNumber = (it.jerseyNumber + 1).coerceAtMost(99)) } },
                        shape = RoundedCornerShape(8.dp), color = ArcadeNavyElevated, border = BorderStroke(1.5.dp, ArcadeInk),
                        modifier = Modifier.size(48.dp)
                    ) { Box(contentAlignment = Alignment.Center) { Text("+", fontSize = 20.sp, color = ArcadeLime) } }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                        items(PlayerRole.entries) { role ->
                            val sel = career.role == role
                            Surface(
                                onClick = { onUpdateCareer { it.copy(role = role) } },
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) ArcadeLime else ArcadeNavyElevated,
                                border = BorderStroke(1.5.dp, ArcadeInk),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                    Text(role.name.take(3), fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 13.sp, color = if (sel) ArcadeInk else ArcadeCream)
                                }
                            }
                        }
                        items(BowlerStyle.entries) { style ->
                            val sel = career.bowlerStyle == style
                            Surface(
                                onClick = { onUpdateCareer { it.copy(bowlerStyle = style) } },
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) ArcadeSky else ArcadeNavyElevated,
                                border = BorderStroke(1.5.dp, ArcadeInk),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                    Text(style.name, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (sel) ArcadeInk else ArcadeCream)
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GameCatalog.skinTones.forEachIndexed { idx, tone ->
                        Surface(
                            onClick = { onUpdateCareer { it.copy(skinToneIndex = idx) } },
                            shape = CircleShape,
                            color = tone,
                            border = BorderStroke(if (career.skinToneIndex == idx) 3.dp else 1.5.dp, if (career.skinToneIndex == idx) ArcadeLime else ArcadeInk),
                            modifier = Modifier.size(48.dp)
                        ) {}
                    }
                }
                SkillUpgradeRow(strings.power, career.skillPower, career.xpPoints > 0, strings.upgrade) { onUpgradeSkill("power") }
                SkillUpgradeRow(strings.timing, career.skillTiming, career.xpPoints > 0, strings.upgrade) { onUpgradeSkill("timing") }
                SkillUpgradeRow(strings.speed, career.skillSpeed, career.xpPoints > 0, strings.upgrade) { onUpgradeSkill("speed") }
                SkillUpgradeRow(strings.accuracy, career.skillAccuracy, career.xpPoints > 0, strings.upgrade) { onUpgradeSkill("accuracy") }
            }
        }
    }
}

@Composable
private fun SkillUpgradeRow(
    label: String,
    value: Int,
    canUpgrade: Boolean,
    upgradeText: String,
    onUpgrade: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        RatingBar(label = label, value = value, modifier = Modifier.weight(1f))
        Surface(
            onClick = onUpgrade,
            enabled = canUpgrade && value < 99,
            shape = RoundedCornerShape(10.dp),
            color = if (canUpgrade && value < 99) ArcadeLime else ArcadeNavyElevated,
            border = BorderStroke(2.dp, ArcadeInk),
            modifier = Modifier.heightIn(min = 48.dp).testTag("upgrade_${label.lowercase()}")
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                Text(upgradeText, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 15.sp, color = if (canUpgrade && value < 99) ArcadeInk else SlateDim)
            }
        }
    }
}
