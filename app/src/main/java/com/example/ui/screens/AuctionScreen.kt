package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.BackTopBar
import com.example.ui.components.BroadcastButton
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.TeamCrest
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun AuctionScreen(
    auction: AuctionState,
    career: CareerProfile,
    isHindi: Boolean,
    bidIncrementFor: (Float) -> Float,
    onSwitchMode: (AuctionMode) -> Unit,
    onSelectTeam: (String) -> Unit,
    onPlaceBid: () -> Unit,
    onPass: () -> Unit,
    onNextLot: () -> Unit,
    onPlayWithSquad: () -> Unit,
    onAcceptPlayerContract: () -> Unit,
    onFanCheer: () -> Unit,
    onRestartAuction: () -> Unit,
    onBack: () -> Unit
) {
    val isPlayerMode = auction.mode == AuctionMode.PLAYER_AUCTION
    val myTeam = GameCatalog.teamById(if (isPlayerMode) (auction.playerSignedTeamId ?: career.teamId) else auction.userTeamId)
    val highestTeam = auction.highestBidderTeamId?.let { GameCatalog.teamById(it) }
    val skinColor = GameCatalog.skinTones.getOrElse(career.skinToneIndex) { GameCatalog.skinTones.first() }
    val player = auction.currentPlayer
    val nextBid = if (auction.highestBidderTeamId == null) {
        auction.currentBidCr
    } else {
        auction.currentBidCr + bidIncrementFor(auction.currentBidCr)
    }
    val canBid = !isPlayerMode &&
        !auction.lotResolved &&
        !auction.finished &&
        auction.squadBought.size < 11 &&
        auction.highestBidderTeamId != auction.userTeamId &&
        nextBid <= auction.purseRemainingCr

    var showSquadTab by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArcadeNavy)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Header with Dual-Mode Toggle!
        BackTopBar(
            title = if (isHindi) "प्रीमियर T20 ऑक्शन" else "PREMIER T20 AUCTION",
            onBack = onBack,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = { onSwitchMode(AuctionMode.PLAYER_AUCTION) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isPlayerMode) ArcadeLime else ArcadeNavyElevated,
                        border = BorderStroke(2.dp, ArcadeInk),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("auc_mode_player")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                            Text(
                                if (isHindi) "मुझे खरीदें" else "GET BOUGHT",
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = if (isPlayerMode) ArcadeInk else ArcadeCream
                            )
                        }
                    }
                    Surface(
                        onClick = { onSwitchMode(AuctionMode.OWNER_AUCTION) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (!isPlayerMode) ArcadeSky else ArcadeNavyElevated,
                        border = BorderStroke(2.dp, ArcadeInk),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("auc_mode_owner")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                            Text(
                                if (isHindi) "मैं खरीदूँ" else "BUY PLAYERS",
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = if (!isPlayerMode) ArcadeInk else ArcadeCream
                            )
                        }
                    }
                }
            }
        )

        if (isPlayerMode) {
            // ==================== PLAYER CAREER AUCTION: 10 FRANCHISES BID FOR YOU! ====================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ArcadeCream,
                    border = BorderStroke(3.dp, ArcadeInk),
                    modifier = Modifier.weight(1.4f).fillMaxHeight()
                ) {
                    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Player Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PlayerAvatarBadge(
                                    team = highestTeam ?: myTeam,
                                    skinColor = skinColor,
                                    overall = career.overallRating,
                                    size = 72.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = ArcadeCoral,
                                        border = BorderStroke(1.5.dp, ArcadeInk)
                                    ) {
                                        Text(
                                            text = if (isHindi) "करियर मेगा लॉट • #${career.jerseyNumber}" else "YOUR AUCTION • #${career.jerseyNumber}",
                                            fontFamily = BarlowCondensed,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                            color = ArcadeInk,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = career.playerName.uppercase(),
                                        fontFamily = BarlowCondensed,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 30.sp,
                                        color = ArcadeInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${career.role.name.replace('_', ' ')} • ${career.bowlerStyle.name} • ${career.totalRuns}R • ${career.totalWickets}W • AGE ${career.age}",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 10.sp,
                                        color = ArcadeNavyElevated
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (auction.countdownSec <= 2 && !auction.lotResolved) ArcadeCoral else ArcadeInk,
                                    border = BorderStroke(2.dp, ArcadeLime)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Default.Gavel, contentDescription = null, tint = ArcadeLime, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = if (auction.lotResolved) "SOLD" else "${auction.countdownSec}s",
                                            fontFamily = BarlowCondensed,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 20.sp,
                                            color = PureWhite
                                        )
                                    }
                                }
                            }

                            // Live Salary Offer Box
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ArcadeNavy,
                                border = BorderStroke(2.5.dp, ArcadeInk),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = if (auction.lotResolved) "SIGNED CONTRACT" else "FRANCHISE OFFERING SALARY",
                                            fontFamily = JetBrainsMono,
                                            fontSize = 10.sp,
                                            color = MistText
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (highestTeam != null) TeamCrest(highestTeam, size = 34.dp)
                                            Text(
                                                text = highestTeam?.nameEn ?: "Teams Waiting...",
                                                fontFamily = BarlowCondensed,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 22.sp,
                                                color = ArcadeLime
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "₹${String.format(Locale.US, "%.2f", auction.currentBidCr)} Cr",
                                            fontFamily = BarlowCondensed,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 36.sp,
                                            color = ArcadeLime
                                        )
                                        Text("PER SEASON", fontFamily = JetBrainsMono, fontSize = 9.sp, color = ArcadeSky)
                                    }
                                }
                            }

                            // Action Dock
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    onClick = onFanCheer,
                                    shape = RoundedCornerShape(12.dp),
                                    color = ArcadeGold,
                                    border = BorderStroke(2.5.dp, ArcadeInk),
                                    modifier = Modifier.weight(0.9f).heightIn(min = 50.dp).testTag("auc_cheer_btn")
                                ) {
                                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Campaign, contentDescription = null, tint = ArcadeInk, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (isHindi) "चीयर!" else "CHEER", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 17.sp, color = ArcadeInk)
                                    }
                                }
                                if (!auction.lotResolved) {
                                    BroadcastButton(
                                        text = if (isHindi) "हैमर गिराओ" else "DROP HAMMER",
                                        onClick = onPass,
                                        isPrimary = true,
                                        modifier = Modifier.weight(1.3f),
                                        tag = "auc_drop_hammer_btn"
                                    )
                                } else {
                                    BroadcastButton(
                                        text = if (isHindi) "फिर से बोली" else "RE-AUCTION",
                                        onClick = onNextLot,
                                        isPrimary = false,
                                        modifier = Modifier.weight(0.9f)
                                    )
                                    BroadcastButton(
                                        text = if (isHindi) "${myTeam.code} से खेलें ►" else "PLAY FOR ${myTeam.code} ►",
                                        onClick = onAcceptPlayerContract,
                                        isPrimary = true,
                                        modifier = Modifier.weight(1.3f),
                                        tag = "auc_accept_contract_btn"
                                    )
                                }
                            }
                        }

                        // SOLD! Stamp Overlay
                        androidx.compose.animation.AnimatedVisibility(
                            visible = auction.lotResolved,
                            enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.scaleIn(),
                            exit = androidx.compose.animation.fadeOut(),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ArcadeLime,
                                border = BorderStroke(3.5.dp, ArcadeInk),
                                shadowElevation = 12.dp
                            ) {
                                Text(
                                    text = if (isHindi) auction.soldBannerHi else auction.soldBannerEn,
                                    fontFamily = BarlowCondensed,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 24.sp,
                                    color = ArcadeInk,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // Right Column: Live Franchise Paddle Raises!
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ArcadeNavyCard,
                    border = BorderStroke(2.5.dp, ArcadeInk),
                    modifier = Modifier.weight(0.85f).fillMaxHeight()
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (isHindi) "लाइव टीम बोलियाँ" else "LIVE BIDDING WAR",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = ArcadeLime
                        )
                        if (auction.playerBidLog.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Waiting for opening paddle...", style = MaterialTheme.typography.labelMedium, color = MistText)
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(auction.playerBidLog) { (teamId, amount) ->
                                    val ft = GameCatalog.teamById(teamId)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ArcadeNavyElevated)
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            TeamCrest(ft, size = 26.dp)
                                            Text(ft.code, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = ArcadeCream)
                                        }
                                        Text(
                                            "₹${String.format(Locale.US, "%.2f", amount)} Cr",
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = ArcadeLime
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // ==================== OWNER AUCTION MODE: BUY PLAYERS WITH ₹100 Cr PURSE ====================
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(GameCatalog.premierT20Teams) { t ->
                        val active = t.id == auction.userTeamId
                        Surface(
                            onClick = { if (!active) onSelectTeam(t.id) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) ArcadeLime else ArcadeNavyCard,
                            border = BorderStroke(2.dp, if (active) ArcadeInk else TurfBorder),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("auc_team_${t.code.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                TeamCrest(t, size = 24.dp)
                                Text(t.code, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 13.sp, color = if (active) ArcadeInk else ArcadeCream)
                            }
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = ArcadeInk, border = BorderStroke(2.dp, ArcadeLime)) {
                    Text(
                        "₹${String.format(Locale.US, "%.2f", auction.purseRemainingCr)}Cr • ${auction.squadBought.size}/11",
                        fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ArcadeLime,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            if (auction.finished) {
                Box(Modifier.fillMaxWidth().weight(1f).padding(16.dp), contentAlignment = Alignment.Center) {
                    Surface(shape = RoundedCornerShape(22.dp), color = ArcadeCream, border = BorderStroke(3.dp, ArcadeInk), modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                TeamCrest(myTeam, size = 44.dp)
                                Text("AUCTION COMPLETE!", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 30.sp, color = ArcadeInk)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                BroadcastButton("RESTART", onClick = onRestartAuction, isPrimary = false, tag = "auc_restart_btn")
                                BroadcastButton("PLAY MATCH ►", onClick = onPlayWithSquad, isPrimary = true, tag = "auc_play_btn")
                            }
                        }
                    }
                }
            } else if (player != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(shape = RoundedCornerShape(20.dp), color = ArcadeCream, border = BorderStroke(3.dp, ArcadeInk), modifier = Modifier.weight(1.35f).fillMaxHeight()) {
                        Box(Modifier.fillMaxSize().padding(14.dp)) {
                            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    PlayerAvatarBadge(team = highestTeam ?: myTeam, skinColor = if (player.isOverseas) Color(0xFFE8BEAC) else Color(0xFFC68642), overall = player.overallRating, size = 64.dp)
                                    Column(Modifier.weight(1f)) {
                                        Text(player.name.uppercase(), fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 26.sp, color = ArcadeInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${if (player.isOverseas) "OS" else "IND"} • ${player.role.name.replace('_', ' ')} • BASE ₹${String.format(Locale.US, "%.2f", player.basePriceCr)} Cr", fontFamily = JetBrainsMono, fontSize = 10.sp, color = ArcadeNavyElevated)
                                    }
                                    Surface(shape = RoundedCornerShape(14.dp), color = if (auction.countdownSec <= 2 && !auction.lotResolved) ArcadeCoral else ArcadeInk, border = BorderStroke(2.dp, ArcadeLime)) {
                                        Text("${auction.countdownSec}s", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 20.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                    }
                                }
                                Surface(shape = RoundedCornerShape(16.dp), color = ArcadeNavy, border = BorderStroke(2.5.dp, ArcadeInk), modifier = Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (highestTeam != null) TeamCrest(highestTeam, size = 30.dp)
                                            Text(highestTeam?.nameEn ?: "No Bids Yet", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 19.sp, color = if (auction.highestBidderTeamId == auction.userTeamId) ArcadeLime else ArcadeCream)
                                        }
                                        Text("₹${String.format(Locale.US, "%.2f", auction.currentBidCr)} Cr", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 34.sp, color = ArcadeLime)
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    BroadcastButton("PASS", onClick = onPass, isPrimary = false, modifier = Modifier.weight(0.8f), tag = "auc_pass_btn")
                                    Surface(
                                        onClick = onPlaceBid,
                                        enabled = canBid,
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (canBid) ArcadeLime else ArcadeNavyElevated.copy(alpha = 0.3f),
                                        border = BorderStroke(3.dp, ArcadeInk),
                                        modifier = Modifier.weight(1.5f).heightIn(min = 50.dp).testTag("auc_bid_btn")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                if (auction.highestBidderTeamId == auction.userTeamId) "YOU LEAD ✓" else "BID ₹${String.format(Locale.US, "%.2f", nextBid)} Cr",
                                                fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 20.sp, color = if (canBid) ArcadeInk else SlateDim
                                            )
                                        }
                                    }
                                    BroadcastButton(if (auction.lotResolved) "NEXT ►" else "SKIP", onClick = onNextLot, isPrimary = false, modifier = Modifier.weight(0.9f), tag = "auc_next_btn")
                                }
                            }
                            androidx.compose.animation.AnimatedVisibility(
                                visible = auction.lotResolved,
                                enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.scaleIn(),
                                exit = androidx.compose.animation.fadeOut(),
                                modifier = Modifier.align(Alignment.Center)
                            ) {
                                Surface(shape = RoundedCornerShape(16.dp), color = if (auction.highestBidderTeamId != null) ArcadeLime else ArcadeCoral, border = BorderStroke(3.dp, ArcadeInk)) {
                                    Text(if (isHindi) auction.soldBannerHi else auction.soldBannerEn, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 24.sp, color = ArcadeInk, modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp))
                                }
                            }
                        }
                    }

                    Surface(shape = RoundedCornerShape(18.dp), color = ArcadeNavyCard, border = BorderStroke(2.5.dp, ArcadeInk), modifier = Modifier.weight(0.85f).fillMaxHeight()) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(onClick = { showSquadTab = true }, shape = RoundedCornerShape(10.dp), color = if (showSquadTab) ArcadeLime else ArcadeNavyElevated, border = BorderStroke(1.5.dp, ArcadeInk), modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                    Box(contentAlignment = Alignment.Center) { Text("MY XI (${auction.squadBought.size})", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (showSquadTab) ArcadeInk else ArcadeCream) }
                                }
                                Surface(onClick = { showSquadTab = false }, shape = RoundedCornerShape(10.dp), color = if (!showSquadTab) ArcadeSky else ArcadeNavyElevated, border = BorderStroke(1.5.dp, ArcadeInk), modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                    Box(contentAlignment = Alignment.Center) { Text("FEED (${auction.feed.size})", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (!showSquadTab) ArcadeInk else ArcadeCream) }
                                }
                            }
                            if (showSquadTab) {
                                if (auction.squadBought.isEmpty()) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.SportsCricket, contentDescription = null, tint = SlateDim, modifier = Modifier.size(30.dp))
                                    }
                                } else {
                                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(auction.squadBought) { (ap, price) ->
                                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(ArcadeNavyElevated).padding(horizontal = 10.dp, vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(ap.name, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 14.sp, color = ArcadeCream, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                Text("₹${String.format(Locale.US, "%.2f", price)}Cr", fontFamily = JetBrainsMono, fontSize = 10.sp, color = ArcadeLime)
                                            }
                                        }
                                    }
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(auction.feed) { entry ->
                                        val wt = entry.teamId?.let { GameCatalog.teamById(it) }
                                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(ArcadeNavyElevated).padding(horizontal = 10.dp, vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(entry.playerName, style = MaterialTheme.typography.bodySmall, color = ArcadeCream, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                            Text(if (wt != null) "${wt.code} ₹${String.format(Locale.US, "%.2f", entry.priceCr)}" else "UNSOLD", fontFamily = JetBrainsMono, fontSize = 10.sp, color = if (wt != null) ArcadeSky else ArcadeCoral)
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
