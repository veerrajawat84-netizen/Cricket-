package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.TeamCrest
import com.example.ui.theme.*

@Composable
fun WorldTourDialog(
    career: CareerProfile,
    isHindi: Boolean,
    onPlayStop: (WorldTourStop) -> Unit,
    onDismiss: () -> Unit
) {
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
            border = BorderStroke(3.dp, ArcadeSky),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.84f)
                .clickable(enabled = false) {}
                .testTag("world_tour_dialog")
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.FlightTakeoff, contentDescription = null, tint = ArcadeSky, modifier = Modifier.size(26.dp))
                        Column {
                            Text(
                                if (isHindi) "वर्ल्ड टूर • इंडिया टीम" else "INDIA WORLD TOUR",
                                fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, fontSize = 24.sp, color = ArcadeSky
                            )
                            Text(
                                "Play overseas TEST (Red Ball), ODI & T20 tours! (${career.worldTourCompletedIds.size}/${GameCatalog.worldTourStops.size} Won)",
                                fontFamily = JetBrainsMono, fontSize = 9.sp, color = MistText
                            )
                        }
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

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    items(GameCatalog.worldTourStops) { stop ->
                        val opp = GameCatalog.teamById(stop.opponentTeamId)
                        val done = stop.id in career.worldTourCompletedIds
                        val isTest = stop.format == MatchFormat.TEST
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ArcadeNavyCard,
                            border = BorderStroke(2.dp, if (done) EmeraldLive else if (isTest) ArcadeCoral else ArcadeSky)
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                    TeamCrest(opp, size = 40.dp)
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                "IND vs ${if (isHindi) stop.countryHi else stop.countryEn.uppercase()}",
                                                fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 19.sp, color = PureWhite
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(5.dp),
                                                color = if (isTest) ArcadeCoral else ArcadeLime
                                            ) {
                                                Text(
                                                    "${stop.format.shortLabel} • ${stop.format.ballLabel}",
                                                    fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 8.sp,
                                                    color = if (isTest) PureWhite else ArcadeInk,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            "${stop.venueEn} • Reward +${stop.rewardCoins}◉",
                                            fontFamily = JetBrainsMono, fontSize = 10.sp, color = StadiumGoldBright
                                        )
                                    }
                                }
                                if (done) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Won", tint = EmeraldLive, modifier = Modifier.size(30.dp))
                                } else {
                                    Surface(
                                        onClick = { onPlayStop(stop) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = ArcadeLime,
                                        border = BorderStroke(2.dp, ArcadeInk),
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("wt_play_${stop.id}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                            Text("PLAY ►", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = ArcadeInk)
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
}
