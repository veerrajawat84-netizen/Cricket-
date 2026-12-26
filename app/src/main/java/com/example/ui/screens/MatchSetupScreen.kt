package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun MatchSetupScreen(
    config: MatchConfig,
    strings: AppStrings,
    isHindi: Boolean,
    onConfigChange: ((MatchConfig) -> MatchConfig) -> Unit,
    onStartMatch: () -> Unit,
    onBack: () -> Unit
) {
    val pTeam = GameCatalog.teamById(config.playerTeamId)
    val oTeam = GameCatalog.teamById(config.opponentTeamId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TurfDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BackTopBar(title = strings.quickMatch.uppercase(), onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Team Matchup Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = TurfMid,
                border = BorderStroke(1.dp, TurfBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.yourTeam, style = MaterialTheme.typography.labelSmall, color = EmeraldLive)
                            Spacer(Modifier.height(4.dp))
                            TeamCrest(pTeam, size = 50.dp)
                            Text(if (isHindi) pTeam.nameHi else pTeam.nameEn, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                            Text("OVR ${pTeam.overallRating}", style = MaterialTheme.typography.labelSmall, color = StadiumGoldBright)
                        }
                        Surface(
                            onClick = {
                                onConfigChange {
                                    it.copy(playerTeamId = it.opponentTeamId, opponentTeamId = it.playerTeamId)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = TurfSurface,
                            border = BorderStroke(1.dp, StadiumGold.copy(alpha = 0.6f)),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("swap_teams_btn")
                        ) {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = strings.swap, tint = StadiumGold)
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.opponent, style = MaterialTheme.typography.labelSmall, color = CricketCrimson)
                            Spacer(Modifier.height(4.dp))
                            TeamCrest(oTeam, size = 50.dp)
                            Text(if (isHindi) oTeam.nameHi else oTeam.nameEn, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                            Text("OVR ${oTeam.overallRating}", style = MaterialTheme.typography.labelSmall, color = StadiumGoldBright)
                        }
                    }

                    // Player team chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(GameCatalog.teams) { team ->
                            val sel = team.id == config.playerTeamId
                            Surface(
                                onClick = {
                                    onConfigChange {
                                        val nextOpp = if (it.opponentTeamId == team.id) {
                                            GameCatalog.teams.first { t -> t.id != team.id }.id
                                        } else it.opponentTeamId
                                        it.copy(playerTeamId = team.id, opponentTeamId = nextOpp)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (sel) StadiumGold else TurfSurface,
                                border = BorderStroke(1.dp, if (sel) StadiumGoldBright else TurfBorder),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    TeamCrest(team, size = 24.dp)
                                    Text(team.code, style = MaterialTheme.typography.labelLarge, color = if (sel) TurfDeep else PureWhite)
                                }
                            }
                        }
                    }
                }
            }

            // Stadium Selector with generated artwork
            Text(strings.stadium.uppercase(), style = MaterialTheme.typography.titleLarge, color = StadiumGold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(GameCatalog.stadiums) { st ->
                    val sel = st.id == config.stadiumId
                    Surface(
                        onClick = { onConfigChange { it.copy(stadiumId = st.id) } },
                        shape = RoundedCornerShape(14.dp),
                        color = TurfMid,
                        border = BorderStroke(if (sel) 2.5.dp else 1.dp, if (sel) StadiumGold else TurfBorder),
                        modifier = Modifier.width(220.dp).testTag("stadium_${st.id}")
                    ) {
                        Column {
                            StadiumBackdropImage(
                                drawableRes = st.drawableRes,
                                contentDescription = st.nameEn,
                                modifier = Modifier.fillMaxWidth().height(84.dp).clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                            )
                            Column(Modifier.padding(10.dp)) {
                                Text(if (isHindi) st.nameHi else st.nameEn, style = MaterialTheme.typography.titleMedium, color = PureWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${if (isHindi) st.cityHi else st.cityEn} • ${st.boundaryRadius.toInt()}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistText
                                )
                            }
                        }
                    }
                }
            }

            // Overs, Lighting & Difficulty Row
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = TurfMid,
                    border = BorderStroke(1.dp, TurfBorder),
                    modifier = Modifier.weight(1.3f)
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.overs.uppercase(), style = MaterialTheme.typography.labelLarge, color = StadiumGold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(1, 2, 5, 10, 20).forEach { ov ->
                                val sel = config.overs == ov
                                Surface(
                                    onClick = { onConfigChange { it.copy(overs = ov) } },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (sel) StadiumGold else TurfSurface,
                                    modifier = Modifier.heightIn(min = 48.dp).weight(1f).testTag("overs_$ov")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("$ov", style = MaterialTheme.typography.labelLarge, color = if (sel) TurfDeep else PureWhite)
                                    }
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = TurfMid,
                    border = BorderStroke(1.dp, TurfBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.lightingLabel.uppercase(), style = MaterialTheme.typography.labelLarge, color = StadiumGold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(TimeOfDay.DAY to strings.day, TimeOfDay.NIGHT to strings.night).forEach { (tod, lbl) ->
                                val sel = config.timeOfDay == tod
                                Surface(
                                    onClick = { onConfigChange { it.copy(timeOfDay = tod) } },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (sel) EmeraldLive else TurfSurface,
                                    modifier = Modifier.heightIn(min = 48.dp).weight(1f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(lbl, style = MaterialTheme.typography.labelLarge, color = if (sel) TurfDeep else PureWhite)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Start Match Button
            BroadcastButton(
                text = strings.startMatch,
                onClick = onStartMatch,
                isPrimary = true,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                tag = "setup_start_match_btn"
            )
        }
    }
}

@Composable
fun TeamDirectoryScreen(
    selectedTeamId: String,
    strings: AppStrings,
    isHindi: Boolean,
    onSelectTeam: (String) -> Unit,
    onBack: () -> Unit
) {
    val selected = GameCatalog.teamById(selectedTeamId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TurfDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BackTopBar(title = strings.teams.uppercase(), onBack = onBack)

        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left: Teams List
            LazyColumn(
                modifier = Modifier.weight(0.9f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(GameCatalog.teams) { team ->
                    val sel = team.id == selectedTeamId
                    Surface(
                        onClick = { onSelectTeam(team.id) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (sel) TurfElevated else TurfMid,
                        border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) StadiumGold else TurfBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TeamCrest(team, size = 36.dp)
                            Column(Modifier.weight(1f)) {
                                Text(if (isHindi) team.nameHi else team.nameEn, style = MaterialTheme.typography.titleMedium, color = PureWhite, maxLines = 1)
                                Text(team.code, style = MaterialTheme.typography.labelSmall, color = MistText)
                            }
                            Text("${team.overallRating}", style = MaterialTheme.typography.titleLarge, color = StadiumGoldBright, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            // Right: Selected Squad
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = TurfMid,
                border = BorderStroke(1.dp, TurfBorder),
                modifier = Modifier.weight(1.3f).fillMaxHeight()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TeamCrest(selected, size = 44.dp)
                        Column {
                            Text(if (isHindi) selected.nameHi else selected.nameEn, style = MaterialTheme.typography.headlineMedium, color = StadiumGoldBright)
                            Text("11-Player Squad • OVR ${selected.overallRating}", style = MaterialTheme.typography.labelSmall, color = MistText)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(selected.squad) { p ->
                            Row(
                                Modifier.fillMaxWidth().background(TurfSurface, RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("#${p.jerseyNumber}", style = MaterialTheme.typography.labelMedium, color = StadiumGold, modifier = Modifier.width(34.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(p.name, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                                    Text("${p.role.name.replace('_', ' ')} • ${p.bowlerStyle.name}", style = MaterialTheme.typography.labelSmall, color = SlateDim)
                                }
                                Text("BAT ${p.batRating}  BWL ${p.bowlRating}", style = MaterialTheme.typography.labelSmall, color = MistText)
                            }
                        }
                    }
                }
            }
        }
    }
}
