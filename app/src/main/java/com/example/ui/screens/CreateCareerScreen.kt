package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.BackTopBar
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.TeamCrest
import com.example.ui.theme.*

@Composable
fun CreateCareerScreen(
    isHindi: Boolean,
    onCreateCareer: (
        name: String,
        jersey: Int,
        battingHand: String,
        role: PlayerRole,
        bowlerStyle: BowlerStyle,
        skinIndex: Int,
        homeTeamId: String,
        myPlayerOnly: Boolean,
        homeState: String
    ) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("Rookie Star") }
    var jersey by remember { mutableIntStateOf(18) }
    var battingHand by remember { mutableStateOf("RIGHT") }
    var role by remember { mutableStateOf(PlayerRole.ALL_ROUNDER) }
    var bowlerStyle by remember { mutableStateOf(BowlerStyle.FAST) }
    var skinIndex by remember { mutableIntStateOf(1) }
    var homeTeamId by remember { mutableStateOf(GameCatalog.domesticTeams.first().id) }
    var homeState by remember { mutableStateOf(GameCatalog.indianStates.first()) }
    var myPlayerOnly by remember { mutableStateOf(true) }

    val selectedTeam = GameCatalog.teamById(homeTeamId)
    val skinColor = GameCatalog.skinTones.getOrElse(skinIndex) { GameCatalog.skinTones.first() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArcadeNavy)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BackTopBar(
            title = if (isHindi) "अपना करियर बनाएं" else "CREATE OWN CAREER",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Career Preview Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ArcadeCream,
                border = BorderStroke(3.dp, ArcadeInk),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PlayerAvatarBadge(selectedTeam, skinColor, overall = 54, size = 64.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${name.ifBlank { "ROOKIE" }.uppercase()} #$jersey",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 24.sp,
                            color = ArcadeInk
                        )
                        Text(
                            text = "AGE 13 • ${homeState.uppercase()} • $battingHand-HAND ${role.name.replace('_', ' ')}",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = ArcadeNavyElevated
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(shape = RoundedCornerShape(6.dp), color = ArcadeLime, border = BorderStroke(1.5.dp, ArcadeInk)) {
                                Text(
                                    if (myPlayerOnly) "ONLY MY PLAYER" else "FULL TEAM",
                                    fontFamily = BarlowCondensed,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = ArcadeInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(6.dp), color = ArcadeCoral, border = BorderStroke(1.5.dp, ArcadeInk)) {
                                Text(
                                    "10 STAGES TO INTL",
                                    fontFamily = BarlowCondensed,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Road To International Preview Strip
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CareerTier.entries) { t ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (t.order == 0) ArcadeLime else ArcadeNavyCard,
                        border = BorderStroke(1.5.dp, if (t.order == 0) ArcadeInk else ArcadeBorder)
                    ) {
                        Text(
                            text = "${t.order + 1}. ${if (isHindi) t.titleHi else t.titleEn}",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (t.order == 0) ArcadeInk else MistText,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Player Name + Jersey #
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ArcadeNavyCard,
                border = BorderStroke(2.dp, ArcadeBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (isHindi) "खिलाड़ी का नाम और जर्सी" else "PLAYER IDENTITY",
                        fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = ArcadeLime
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(20) },
                        label = { Text(if (isHindi) "आपका नाम" else "Your Player Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("create_career_name_input")
                    )

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("JERSEY #", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 15.sp, color = PureWhite)
                        Surface(
                            onClick = { jersey = (jersey - 1).coerceAtLeast(1) },
                            shape = RoundedCornerShape(8.dp), color = ArcadeNavyElevated, border = BorderStroke(1.5.dp, ArcadeInk),
                            modifier = Modifier.size(48.dp)
                        ) { Box(contentAlignment = Alignment.Center) { Text("-", fontSize = 20.sp, color = ArcadeLime) } }
                        Text("#$jersey", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 22.sp, color = ArcadeGold)
                        Surface(
                            onClick = { jersey = (jersey + 1).coerceAtMost(99) },
                            shape = RoundedCornerShape(8.dp), color = ArcadeNavyElevated, border = BorderStroke(1.5.dp, ArcadeInk),
                            modifier = Modifier.size(48.dp)
                        ) { Box(contentAlignment = Alignment.Center) { Text("+", fontSize = 20.sp, color = ArcadeLime) } }

                        Spacer(Modifier.weight(1f))

                        listOf("RIGHT", "LEFT").forEach { hand ->
                            val active = battingHand == hand
                            Surface(
                                onClick = { battingHand = hand },
                                shape = RoundedCornerShape(8.dp),
                                color = if (active) ArcadeSky else ArcadeNavyElevated,
                                border = BorderStroke(2.dp, if (active) ArcadeInk else ArcadeBorder),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text("$hand-BAT", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 13.sp, color = if (active) ArcadeInk else PureWhite)
                                }
                            }
                        }
                    }
                }
            }

            // Role, Bowling Style & Skin Tone
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ArcadeNavyCard,
                border = BorderStroke(2.dp, ArcadeBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (isHindi) "रोल और स्टाइल" else "ROLE & STYLE", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = ArcadeLime)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PlayerRole.entries) { r ->
                            val sel = role == r
                            Surface(
                                onClick = { role = r },
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) ArcadeLime else ArcadeNavyElevated,
                                border = BorderStroke(2.dp, if (sel) ArcadeInk else ArcadeBorder),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text(r.name.replace('_', ' '), fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (sel) ArcadeInk else PureWhite)
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        BowlerStyle.entries.forEach { bs ->
                            val sel = bowlerStyle == bs
                            Surface(
                                onClick = { bowlerStyle = bs },
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) EmeraldLive else ArcadeNavyElevated,
                                border = BorderStroke(2.dp, if (sel) ArcadeInk else ArcadeBorder),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text(bs.name, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (sel) ArcadeInk else PureWhite)
                                }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        GameCatalog.skinTones.forEachIndexed { idx, col ->
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .border(if (skinIndex == idx) 3.dp else 1.dp, if (skinIndex == idx) ArcadeLime else ArcadeInk, CircleShape)
                                    .clickable { skinIndex = idx }
                            )
                        }
                    }
                }
            }

            // Home Club / State Picker & Gameplay Focus Toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ArcadeNavyCard,
                border = BorderStroke(2.dp, ArcadeBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (isHindi) "अपना क्लब / राज्य चुनें" else "STARTING CLUB / STATE", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = ArcadeLime)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(GameCatalog.domesticTeams) { t ->
                            val sel = t.id == homeTeamId
                            Surface(
                                onClick = { homeTeamId = t.id },
                                shape = RoundedCornerShape(10.dp),
                                color = if (sel) ArcadeSky else ArcadeNavyElevated,
                                border = BorderStroke(2.dp, if (sel) ArcadeInk else ArcadeBorder),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TeamCrest(t, size = 26.dp)
                                    Text(t.nameEn, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (sel) ArcadeInk else PureWhite)
                                }
                            }
                        }
                    }

                    Text(if (isHindi) "आपका राज्य चुनें (HOME STATE)" else "HOME STATE", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = ArcadeLime)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(GameCatalog.indianStates) { st ->
                            val sel = st == homeState
                            Surface(
                                onClick = { homeState = st },
                                shape = RoundedCornerShape(10.dp),
                                color = if (sel) ArcadeGold else ArcadeNavyElevated,
                                border = BorderStroke(2.dp, if (sel) ArcadeInk else ArcadeBorder),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("state_${st.lowercase().replace(' ', '_')}")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text(st.uppercase(), fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (sel) ArcadeInk else PureWhite)
                                }
                            }
                        }
                    }

                    Text(if (isHindi) "खेलने का तरीका (LOCKED)" else "MATCH CONTROL MODE (LOCKED)", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = ArcadeLime)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ArcadeLime,
                        border = BorderStroke(2.5.dp, ArcadeInk),
                        modifier = Modifier.fillMaxWidth().testTag("mode_my_player_locked")
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = ArcadeInk, modifier = Modifier.size(24.dp))
                            Column {
                                Text("ONLY MY PLAYER • NO TEAMMATE CONTROL", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 17.sp, color = ArcadeInk)
                                Text(
                                    if (isHindi) "आप सिर्फ अपने बनाए खिलाड़ी से खेलेंगे — बाकी टीम ऑटो खेलेगी।"
                                    else "Control strictly your own player. Teammates & opponents auto-play.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArcadeNavy
                                )
                            }
                        }
                    }
                }
            }

            // Launch Button
            Surface(
                onClick = {
                    onCreateCareer(
                        name.trim().ifBlank { "Rookie Star" },
                        jersey,
                        battingHand,
                        role,
                        bowlerStyle,
                        skinIndex,
                        homeTeamId,
                        myPlayerOnly,
                        homeState
                    )
                },
                shape = RoundedCornerShape(14.dp),
                color = ArcadeLime,
                border = BorderStroke(3.dp, ArcadeInk),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(bottom = 8.dp)
                    .testTag("start_own_career_btn")
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isHindi) "मेरा करियर शुरू करें (CLUB)" else "START MY CAREER (CLUB • AGE 13)",
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 22.sp,
                        color = ArcadeInk
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = ArcadeInk)
                }
            }
        }
    }
}
