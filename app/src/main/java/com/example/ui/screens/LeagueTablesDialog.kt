package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.TeamCrest
import com.example.ui.theme.*
import java.util.Locale

private data class StandingRow(
    val team: Team,
    val played: Int,
    val won: Int,
    val lost: Int,
    val points: Int,
    val nrr: Float
)

private data class LeaderRow(
    val name: String,
    val teamCode: String,
    val stat: Int,
    val matches: Int,
    val isMe: Boolean
)

/**
 * Tabbed Career Stats Hub Modal:
 *  - POINTS TABLE (live standings for current tier teams)
 *  - MOST RUNS (Orange Cap leaderboard with your player dynamically ranked!)
 *  - MOST WKTS (Purple Cap leaderboard with your player dynamically ranked!)
 *  - NEWS (Breaking headlines, Form status & India Selection Chance %)
 */
@Composable
fun LeagueTablesDialog(
    career: CareerProfile,
    isHindi: Boolean,
    initialTab: Int = 0,
    onDismiss: () -> Unit
) {
    var tab by remember { mutableIntStateOf(initialTab) }
    val tierTeams = remember(career.activeTier) { GameCatalog.teamsForTier(career.activeTier) }

    val standings = remember(career.activeTier, career.teamId, career.matchesPlayed, career.matchesWon) {
        tierTeams.mapIndexed { idx, team ->
            if (team.id == career.teamId) {
                val mp = career.matchesPlayed.coerceAtLeast(1)
                val w = career.matchesWon.coerceAtMost(mp)
                val l = (mp - w).coerceAtLeast(0)
                val nrr = ((w - l) * 0.42f + (career.battingAverage - 26f) * 0.015f).coerceIn(-2.5f, 3.2f)
                StandingRow(team, mp, w, l, w * 2, nrr)
            } else {
                val baseM = career.matchesPlayed.coerceAtLeast(3)
                val w = ((baseM * (0.35f + ((idx * 17) % 45) / 100f)).toInt()).coerceIn(0, baseM)
                val l = baseM - w
                val nrr = ((w - l) * 0.35f - 0.1f + ((idx % 3) * 0.12f)).coerceIn(-2.2f, 2.8f)
                StandingRow(team, baseM, w, l, w * 2, nrr)
            }
        }.sortedWith(compareByDescending<StandingRow> { it.points }.thenByDescending { it.nrr })
    }

    val topRuns = remember(career.activeTier, career.totalRuns, career.playerName, career.teamId) {
        val myCode = GameCatalog.teamById(career.teamId).code
        val baseRunners = tierTeams.flatMapIndexed { tIdx, t ->
            t.squad.take(2).mapIndexed { pIdx, pl ->
                val base = (career.activeTier.requiredRuns.coerceAtLeast(50) + 45 + (tIdx * 19 + pIdx * 31) % 160)
                LeaderRow(pl.name, t.code, base, maxOf(3, career.matchesPlayed), isMe = false)
            }
        }.filterNot { it.teamCode == myCode && it.name == career.playerName }.take(9)
        (baseRunners + LeaderRow(career.playerName, myCode, career.totalRuns, career.matchesPlayed, isMe = true))
            .sortedByDescending { it.stat }
    }

    val topWickets = remember(career.activeTier, career.totalWickets, career.playerName, career.teamId) {
        val myCode = GameCatalog.teamById(career.teamId).code
        val baseBowlers = tierTeams.flatMapIndexed { tIdx, t ->
            t.squad.drop(7).take(2).mapIndexed { pIdx, pl ->
                val base = (career.activeTier.requiredWickets + 4 + (tIdx * 3 + pIdx * 5) % 11)
                LeaderRow(pl.name, t.code, base, maxOf(3, career.matchesPlayed), isMe = false)
            }
        }.take(9)
        (baseBowlers + LeaderRow(career.playerName, myCode, career.totalWickets, career.matchesPlayed, isMe = true))
            .sortedByDescending { it.stat }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArcadeInk.copy(alpha = 0.88f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ArcadeNavy,
            border = BorderStroke(3.dp, ArcadeLime),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
                .clickable(enabled = false) {}
                .testTag("league_tables_dialog")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${career.activeTier.titleEn.uppercase()} • STATS & NEWS",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 24.sp,
                            color = ArcadeLime
                        )
                        Text(
                            text = "FORM: ${career.formStatus.symbol} ${career.formStatus.labelEn} • INDIA CHANCE: ${career.indiaSelectionChancePct}%",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = StadiumGoldBright
                        )
                    }
                    Surface(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        color = ArcadeCoral,
                        border = BorderStroke(2.dp, ArcadeInk),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = PureWhite)
                        }
                    }
                }

                // Tab bar
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to "POINTS", 1 to "MOST RUNS", 2 to "MOST WKTS", 3 to "NEWS").forEach { (idx, lbl) ->
                        val active = tab == idx
                        Surface(
                            onClick = { tab = idx },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) ArcadeLime else ArcadeNavyCard,
                            border = BorderStroke(1.5.dp, if (active) ArcadeInk else ArcadeBorder),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("tables_tab_$idx")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    lbl,
                                    fontFamily = BarlowCondensed,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = if (active) ArcadeInk else PureWhite,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                when (tab) {
                    0 -> {
                        // Points Table Header
                        Row(
                            Modifier.fillMaxWidth().background(ArcadeInk, RoundedCornerShape(6.dp)).padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("TEAM", fontFamily = JetBrainsMono, fontSize = 10.sp, color = MistText, modifier = Modifier.weight(2f))
                            Text("M", fontFamily = JetBrainsMono, fontSize = 10.sp, color = MistText, modifier = Modifier.width(30.dp))
                            Text("W", fontFamily = JetBrainsMono, fontSize = 10.sp, color = EmeraldLive, modifier = Modifier.width(30.dp))
                            Text("L", fontFamily = JetBrainsMono, fontSize = 10.sp, color = ArcadeCoral, modifier = Modifier.width(30.dp))
                            Text("PTS", fontFamily = JetBrainsMono, fontSize = 10.sp, color = ArcadeLime, modifier = Modifier.width(36.dp))
                            Text("NRR", fontFamily = JetBrainsMono, fontSize = 10.sp, color = ArcadeSky, modifier = Modifier.width(48.dp))
                        }
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(1f)) {
                            itemsIndexed(standings) { idx, row ->
                                val isMine = row.team.id == career.teamId
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isMine) ArcadeLime.copy(alpha = 0.22f) else ArcadeNavyCard,
                                    border = BorderStroke(1.5.dp, if (isMine) ArcadeLime else ArcadeInk)
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(Modifier.weight(2f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("${idx + 1}.", fontFamily = JetBrainsMono, fontSize = 11.sp, color = if (idx < 4) ArcadeLime else MistText)
                                            TeamCrest(row.team, size = 24.dp)
                                            Text(
                                                row.team.nameEn,
                                                fontFamily = BarlowCondensed,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 15.sp,
                                                color = if (isMine) ArcadeLime else PureWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text("${row.played}", fontFamily = JetBrainsMono, fontSize = 11.sp, color = PureWhite, modifier = Modifier.width(30.dp))
                                        Text("${row.won}", fontFamily = JetBrainsMono, fontSize = 11.sp, color = EmeraldLive, modifier = Modifier.width(30.dp))
                                        Text("${row.lost}", fontFamily = JetBrainsMono, fontSize = 11.sp, color = ArcadeCoral, modifier = Modifier.width(30.dp))
                                        Text("${row.points}", fontFamily = JetBrainsMono, fontWeight = FontWeight.Black, fontSize = 12.sp, color = ArcadeLime, modifier = Modifier.width(36.dp))
                                        Text(
                                            String.format(Locale.US, "%+.2f", row.nrr),
                                            fontFamily = JetBrainsMono,
                                            fontSize = 10.sp,
                                            color = ArcadeSky,
                                            modifier = Modifier.width(48.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1, 2 -> {
                        val list = if (tab == 1) topRuns else topWickets
                        val badgeColor = if (tab == 1) Color(0xFFFF8F00) else Color(0xFF9C27B0)
                        val capLabel = if (tab == 1) "ORANGE CAP • MOST RUNS" else "PURPLE CAP • MOST WICKETS"
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = badgeColor.copy(alpha = 0.25f),
                            border = BorderStroke(1.5.dp, badgeColor)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = badgeColor, modifier = Modifier.size(20.dp))
                                Text(capLabel, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = PureWhite)
                            }
                        }
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(1f)) {
                            itemsIndexed(list) { idx, row ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (row.isMe) ArcadeLime.copy(alpha = 0.24f) else ArcadeNavyCard,
                                    border = BorderStroke(1.5.dp, if (row.isMe) ArcadeLime else ArcadeInk)
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("#${idx + 1}", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (idx == 0) badgeColor else MistText)
                                            Column {
                                                Text(
                                                    if (row.isMe) "${row.name} (YOU)" else row.name,
                                                    fontFamily = BarlowCondensed,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 16.sp,
                                                    color = if (row.isMe) ArcadeLime else PureWhite
                                                )
                                                Text("${row.teamCode} • ${row.matches}M", fontFamily = JetBrainsMono, fontSize = 9.sp, color = MistText)
                                            }
                                        }
                                        Text(
                                            text = if (tab == 1) "${row.stat} R" else "${row.stat} W",
                                            fontFamily = BarlowCondensed,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 20.sp,
                                            color = if (idx == 0) badgeColor else StadiumGoldBright
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Breaking News + India Selection Chance + All-Format Breakdown
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ArcadeNavyCard,
                            border = BorderStroke(2.dp, StadiumGoldBright),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        if (isHindi) "इंडिया और टूर्नामेंट सिलेक्शन चांस" else "INDIA & TOURNAMENT SELECTION CHANCE",
                                        fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = StadiumGoldBright
                                    )
                                    Text("${career.indiaSelectionChancePct}%", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 24.sp, color = ArcadeLime)
                                }
                                Box(Modifier.fillMaxWidth().height(9.dp).background(ArcadeInk, RoundedCornerShape(5.dp))) {
                                    Box(Modifier.fillMaxWidth(career.indiaSelectionChancePct / 100f).fillMaxHeight().background(ArcadeLime, RoundedCornerShape(5.dp)))
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("TEST: ${career.testRuns}R / ${career.testWickets}W", fontFamily = JetBrainsMono, fontSize = 10.sp, color = ArcadeCoral)
                                    Text("ODI: ${career.odiRuns}R / ${career.odiWickets}W", fontFamily = JetBrainsMono, fontSize = 10.sp, color = ArcadeSky)
                                    Text("T20: ${career.t20Runs}R / ${career.t20Wickets}W", fontFamily = JetBrainsMono, fontSize = 10.sp, color = ArcadeLime)
                                }
                                Text(
                                    "TOTAL ALL FORMATS: ${career.totalAllFormatRuns} RUNS • ${career.totalAllFormatWickets} WKTS • STATE: ${career.homeState.uppercase()}",
                                    fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = PureWhite
                                )
                            }
                        }

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                            val feed = if (career.newsFeed.isEmpty()) {
                                listOf("Play matches to make headlines and boost your India selection chance!")
                            } else career.newsFeed
                            itemsIndexed(feed) { idx, headline ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (idx == 0) ArcadeCoral.copy(alpha = 0.22f) else ArcadeNavyCard,
                                    border = BorderStroke(1.5.dp, if (idx == 0) ArcadeCoral else ArcadeBorder)
                                ) {
                                    Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Default.Newspaper, contentDescription = null, tint = if (idx == 0) ArcadeCoral else ArcadeSky, modifier = Modifier.size(20.dp))
                                        Text(headline, style = MaterialTheme.typography.bodySmall, color = PureWhite, fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Normal)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
