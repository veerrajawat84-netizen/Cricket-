package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CareerProfile
import com.example.data.GameCatalog
import com.example.ui.components.BroadcastButton
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.TeamCrest
import com.example.ui.theme.*
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated Grand Farewell Ceremony Modal with golden stadium spotlights,
 * falling multi-color confetti party art, custom Vector Trophy, and full
 * player career legacy stats card.
 */
@Composable
fun FarewellCeremonyDialog(
    career: CareerProfile,
    isHindi: Boolean,
    onFanCheer: () -> Unit,
    onStartNewLegend: () -> Unit,
    onDismiss: () -> Unit
) {
    val myTeam = GameCatalog.teamById(career.contractTeamId ?: career.teamId)
    val skinColor = GameCatalog.skinTones.getOrElse(career.skinToneIndex) { GameCatalog.skinTones.first() }
    val inf = rememberInfiniteTransition(label = "farewell_party")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "confetti_t"
    )
    val glowPulse by inf.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow_p"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArcadeInk.copy(alpha = 0.94f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        // Animated Party Backdrop: Golden Stadium Spotlights + Confetti Fireworks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft golden spotlight cones from top stadium roof
            listOf(w * 0.22f, w * 0.50f, w * 0.78f).forEachIndexed { idx, topX ->
                val sway = sin((phase * 6.28f + idx * 1.4f)).toFloat() * w * 0.06f
                val beam = Path().apply {
                    moveTo(topX - 24f, 0f)
                    lineTo(topX + 24f, 0f)
                    lineTo(topX + sway + w * 0.16f, h)
                    lineTo(topX + sway - w * 0.16f, h)
                    close()
                }
                drawPath(
                    beam,
                    brush = Brush.verticalGradient(
                        listOf(
                            ArcadeGold.copy(alpha = 0.20f * glowPulse),
                            ArcadeLime.copy(alpha = 0.06f),
                            Color.Transparent
                        )
                    )
                )
            }

            // Falling festive confetti streamers
            val palette = listOf(ArcadeLime, ArcadeGold, ArcadeCoral, ArcadeSky, PureWhite)
            for (i in 0 until 46) {
                val seedX = ((i * 73) % 100) / 100f
                val speed = 0.55f + (i % 5) * 0.18f
                val y = ((phase * speed + (i * 0.17f)) % 1.0f) * (h + 40f) - 20f
                val x = seedX * w + sin(phase * 12.56f + i).toFloat() * 18f
                val c = palette[i % palette.size]
                val sz = if (i % 2 == 0) 9f else 6f
                drawRoundRect(
                    color = c.copy(alpha = 0.85f),
                    topLeft = Offset(x, y),
                    size = Size(sz * 1.4f, sz * 0.75f),
                    cornerRadius = CornerRadius(2f, 2f)
                )
            }

            // Two subtle golden starburst fireworks near the upper corners
            listOf(Offset(w * 0.12f, h * 0.24f), Offset(w * 0.88f, h * 0.24f)).forEachIndexed { k, center ->
                val burstR = (42f + ((phase + k * 0.5f) % 1f) * 68f)
                val alpha = (1f - ((phase + k * 0.5f) % 1f)).coerceIn(0f, 0.8f)
                for (ray in 0 until 12) {
                    val ang = ray * (Math.PI * 2.0 / 12.0)
                    val end = Offset(
                        center.x + cos(ang).toFloat() * burstR,
                        center.y + sin(ang).toFloat() * burstR
                    )
                    drawLine(
                        color = (if (ray % 2 == 0) ArcadeGold else ArcadeLime).copy(alpha = alpha),
                        start = center,
                        end = end,
                        strokeWidth = 3f
                    )
                }
            }
        }

        // Farewell Ceremony Plaque Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ArcadeCream,
            border = BorderStroke(4.dp, ArcadeGold),
            shadowElevation = 18.dp,
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.90f)
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header ribbon
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ArcadeNavy,
                    border = BorderStroke(2.dp, ArcadeGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ArcadeGold, modifier = Modifier.size(20.dp))
                        Text(
                            text = if (isHindi) "ग्रैंड फेयरवेल • हॉल ऑफ़ फेम" else "GRAND FAREWELL • HALL OF FAME",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = ArcadeGold
                        )
                    }
                }

                // Hero Player Tribute Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PlayerAvatarBadge(team = myTeam, skinColor = skinColor, overall = career.overallRating, size = 72.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "THANK YOU, ${career.playerName.uppercase()}!",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontSize = 28.sp,
                            color = ArcadeInk
                        )
                        Text(
                            text = "#${career.jerseyNumber} • ${career.role.name.replace('_', ' ')} • ${career.bowlerStyle.name} • AGE ${career.age} • ${career.seasonNumber} SEASONS",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = ArcadeNavyElevated
                        )
                        Text(
                            text = if (isHindi) {
                                "उच्चतम स्तर: ${career.currentTier.titleHi} • टीम: ${myTeam.nameHi}"
                            } else {
                                "Peak Tier: ${career.currentTier.titleEn} • Club: ${myTeam.nameEn}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = ArcadeCoral
                        )
                    }
                    TeamCrest(myTeam, size = 48.dp)
                }

                // Full Detailed Legacy Stats Grid
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ArcadeNavy,
                    border = BorderStroke(2.5.dp, ArcadeInk),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FarewellStatBox("MATCHES", "${career.matchesPlayed}", ArcadeCream, Modifier.weight(1f))
                            FarewellStatBox("WINS", "${career.matchesWon}", EmeraldLive, Modifier.weight(1f))
                            FarewellStatBox("RUNS", "${career.totalRuns}", ArcadeLime, Modifier.weight(1f))
                            FarewellStatBox("HIGH SCORE", "${career.highestScore}", ArcadeGold, Modifier.weight(1f))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FarewellStatBox("WICKETS", "${career.totalWickets}", ArcadeSky, Modifier.weight(1f))
                            FarewellStatBox("4s / 6s", "${career.totalFours}/${career.totalSixes}", ArcadeCream, Modifier.weight(1f))
                            FarewellStatBox("MAX SIX", "${career.longestSixMeters}m", ArcadeCoral, Modifier.weight(1f))
                            FarewellStatBox(
                                "EARNINGS",
                                "₹${String.format(Locale.US, "%.2f", career.totalSalaryEarnedCr)}Cr",
                                ArcadeLime,
                                Modifier.weight(1f)
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FarewellStatBox("CUPS WON", "${career.tournamentsWon}", ArcadeGold, Modifier.weight(1f))
                            FarewellStatBox("BADGES", "${career.unlockedAchievements.size}/5", ArcadeSky, Modifier.weight(1f))
                            FarewellStatBox("OVR RATING", "${career.overallRating}", ArcadeLime, Modifier.weight(1f))
                            FarewellStatBox("LAST BID", "₹${String.format(Locale.US, "%.2f", career.contractSalaryCr)}Cr", ArcadeCoral, Modifier.weight(1f))
                        }
                    }
                }

                // Guard of Honour quote
                Text(
                    text = if (isHindi) {
                        "\"हज़ारों दर्शक खड़े होकर आपके शानदार करियर के लिए तालियाँ बजा रहे हैं।\""
                    } else {
                        "\"A standing ovation from the entire stadium for an unforgettable cricket journey.\""
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ArcadeNavyElevated
                )

                // Party Actions (>= 48dp touch targets)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = onFanCheer,
                        shape = RoundedCornerShape(14.dp),
                        color = ArcadeGold,
                        border = BorderStroke(2.5.dp, ArcadeInk),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("farewell_cheer_btn")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Default.Campaign, contentDescription = null, tint = ArcadeInk, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (isHindi) "फैंस चीयर!" else "FAN CHEER",
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                color = ArcadeInk
                            )
                        }
                    }
                    BroadcastButton(
                        text = if (isHindi) "नया करियर (0)" else "NEW LEGEND (0)",
                        onClick = onStartNewLegend,
                        isPrimary = true,
                        modifier = Modifier.weight(1.2f),
                        tag = "farewell_new_legend_btn"
                    )
                    BroadcastButton(
                        text = if (isHindi) "बंद करें" else "CLOSE",
                        onClick = onDismiss,
                        isPrimary = false,
                        modifier = Modifier.weight(0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FarewellStatBox(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ArcadeNavyCard)
            .padding(vertical = 7.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 20.sp, color = valueColor)
        Text(label, fontFamily = JetBrainsMono, fontSize = 8.sp, color = MistText)
    }
}
