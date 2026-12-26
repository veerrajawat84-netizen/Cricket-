package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun ContractsSponsorsDialog(
    career: CareerProfile,
    isHindi: Boolean,
    onSignSponsor: (String) -> Unit,
    onBuyGear: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0=Contracts, 1=Sponsors, 2=Gear
    val currentTier = career.currentTier
    val activeSponsorBonusPerMatch = GameCatalog.sponsorCatalog
        .filter { it.id in career.signedSponsorIds }
        .sumOf { it.perMatchBonusCoins }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArcadeInk.copy(alpha = 0.88f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ArcadeNavy,
            border = BorderStroke(3.dp, ArcadeLime),
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.86f)
                .clickable(enabled = false) {}
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            if (isHindi) "कॉन्ट्रैक्ट और स्पॉन्सर्स" else "CONTRACTS, SPONSORS & GEAR",
                            fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 24.sp, color = ArcadeLime
                        )
                        Text(
                            "COINS: ${career.coins} ◉ • TOTAL SALARY: ₹${String.format(Locale.US, "%.2f", career.totalSalaryEarnedCr)}Cr",
                            fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = EmeraldLive
                        )
                    }
                    Surface(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(8.dp),
                        color = ArcadeCoral,
                        border = BorderStroke(2.dp, ArcadeInk),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text("CLOSE", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 14.sp, color = PureWhite)
                        }
                    }
                }

                // Tabs
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("CONTRACTS", "SPONSORS", "GEAR & COACH").forEachIndexed { idx, label ->
                        val active = tab == idx
                        Surface(
                            onClick = { tab = idx },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) ArcadeLime else ArcadeNavyCard,
                            border = BorderStroke(2.dp, if (active) ArcadeInk else ArcadeBorder),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("deals_tab_$idx")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(label, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (active) ArcadeInk else PureWhite)
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (tab) {
                        0 -> {
                            // Active Contract Hero Card
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ArcadeCream,
                                border = BorderStroke(2.5.dp, ArcadeInk),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("ACTIVE PLAYING CONTRACT", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = ArcadeCoral)
                                    Text(career.activeContractTitle.uppercase(), fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 24.sp, color = ArcadeInk)
                                    Text(
                                        "Tier: ${currentTier.titleEn} • Salary: ₹${String.format(Locale.US, "%.2f", career.contractSalaryCr)}Cr/yr",
                                        style = MaterialTheme.typography.bodyMedium, color = ArcadeNavyElevated
                                    )
                                    Text(
                                        "Match Fee: +${currentTier.matchRewardCoins}◉ • Sponsor Bonus: +${activeSponsorBonusPerMatch}◉/match",
                                        fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = EmeraldLive
                                    )
                                }
                            }

                            Text("CAREER CONTRACT LADDER", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = ArcadeSky)
                            CareerTier.entries.forEach { t ->
                                val unlocked = t.order <= currentTier.order
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (t == currentTier) ArcadeLime.copy(alpha = 0.22f) else ArcadeNavyCard,
                                    border = BorderStroke(1.5.dp, if (t == currentTier) ArcadeLime else if (unlocked) EmeraldLive else ArcadeBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(
                                                if (unlocked) Icons.Default.Verified else Icons.Default.Lock,
                                                contentDescription = null,
                                                tint = if (unlocked) ArcadeLime else SlateDim,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column {
                                                Text("${t.titleEn} • ${t.contractTitle}", fontFamily = BarlowCondensed, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (unlocked) PureWhite else SlateDim)
                                                Text("Need ${t.requiredRuns}R • ${t.requiredMatches}M • Age ${t.minAge}+", fontFamily = JetBrainsMono, fontSize = 9.sp, color = MistText)
                                            }
                                        }
                                        Text(
                                            "₹${String.format(Locale.US, "%.2f", t.annualSalaryCr)}Cr",
                                            fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = if (unlocked) ArcadeLime else SlateDim
                                        )
                                    }
                                }
                            }
                        }

                        1 -> {
                            GameCatalog.sponsorCatalog.forEach { sp ->
                                val signed = sp.id in career.signedSponsorIds
                                val unlocked = currentTier.order >= sp.requiredTierOrder && career.totalRuns >= sp.requiredRuns
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (signed) EmeraldLive.copy(alpha = 0.16f) else ArcadeNavyCard,
                                    border = BorderStroke(2.dp, if (signed) EmeraldLive else if (unlocked) ArcadeLime else ArcadeBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Default.Paid, contentDescription = null, tint = if (signed) EmeraldLive else ArcadeGold, modifier = Modifier.size(26.dp))
                                            Column {
                                                Text(sp.brandName, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 19.sp, color = PureWhite)
                                                Text(
                                                    "${if (isHindi) sp.categoryHi else sp.categoryEn} • +${sp.signingBonusCoins}◉ Sign • +${sp.perMatchBonusCoins}◉/match",
                                                    fontFamily = JetBrainsMono, fontSize = 10.sp, color = MistText
                                                )
                                                if (!unlocked) {
                                                    val reqTier = CareerTier.entries.getOrNull(sp.requiredTierOrder)?.titleEn ?: ""
                                                    Text("Unlock at $reqTier (${sp.requiredRuns}R)", fontFamily = JetBrainsMono, fontSize = 9.sp, color = ArcadeCoral)
                                                }
                                            }
                                        }
                                        if (signed) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = "Signed", tint = EmeraldLive, modifier = Modifier.size(28.dp))
                                        } else {
                                            Surface(
                                                onClick = { if (unlocked) onSignSponsor(sp.id) },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (unlocked) ArcadeLime else ArcadeNavyElevated,
                                                border = BorderStroke(2.dp, ArcadeInk),
                                                modifier = Modifier.heightIn(min = 48.dp).testTag("sign_${sp.id}")
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                                    Text(if (unlocked) "SIGN" else "LOCKED", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 15.sp, color = if (unlocked) ArcadeInk else SlateDim)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            GameCatalog.gearCatalog.forEach { g ->
                                val owned = g.id in career.ownedGearIds
                                val canBuy = !owned && career.coins >= g.costCoins
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (owned) ArcadeSky.copy(alpha = 0.16f) else ArcadeNavyCard,
                                    border = BorderStroke(2.dp, if (owned) ArcadeSky else if (canBuy) ArcadeLime else ArcadeBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = if (owned) ArcadeSky else ArcadeGold, modifier = Modifier.size(24.dp))
                                            Column {
                                                Text(if (isHindi) g.nameHi else g.nameEn, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 18.sp, color = PureWhite)
                                                val boosts = buildList {
                                                    if (g.powerBoost > 0) add("+${g.powerBoost} PWR")
                                                    if (g.timingBoost > 0) add("+${g.timingBoost} TIM")
                                                    if (g.speedBoost > 0) add("+${g.speedBoost} SPD")
                                                    if (g.accuracyBoost > 0) add("+${g.accuracyBoost} ACC")
                                                }.joinToString(" • ")
                                                Text("${g.categoryEn} • $boosts", fontFamily = JetBrainsMono, fontSize = 10.sp, color = ArcadeLime)
                                            }
                                        }
                                        if (owned) {
                                            Text("OWNED", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 14.sp, color = ArcadeSky)
                                        } else {
                                            Surface(
                                                onClick = { if (canBuy) onBuyGear(g.id) },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (canBuy) ArcadeLime else ArcadeNavyElevated,
                                                border = BorderStroke(2.dp, ArcadeInk),
                                                modifier = Modifier.heightIn(min = 48.dp).testTag("buy_${g.id}")
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                                    Text("${g.costCoins} ◉", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 15.sp, color = if (canBuy) ArcadeInk else SlateDim)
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
    }
}
