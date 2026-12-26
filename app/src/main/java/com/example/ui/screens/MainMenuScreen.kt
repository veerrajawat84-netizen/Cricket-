package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.ui.components.ArcadeCard
import com.example.ui.components.BroadcastButton
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.StadiumBackdropImage
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MainMenuScreen(
    strings: AppStrings,
    settings: GameSettings,
    career: CareerProfile,
    onQuickMatch: () -> Unit,
    onTournament: () -> Unit,
    onCareer: () -> Unit,
    onCreateCareer: () -> Unit = {},
    onPractice: () -> Unit,
    onTeams: () -> Unit,
    onProfile: () -> Unit,
    onSettings: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val myTeam = GameCatalog.teamById(career.teamId)
    val skinColor = GameCatalog.skinTones.getOrElse(career.skinToneIndex) { GameCatalog.skinTones.first() }
    val infinite = rememberInfiniteTransition(label = "hero_idle")
    val bounce by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "batsman_bob"
    )
    val batSweep by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bat_swing"
    )

    Box(modifier = Modifier.fillMaxSize().background(ArcadeNavy)) {
        // Vibrant sunlit stadium backdrop behind the live animated batsman!
        StadiumBackdropImage(
            drawableRes = R.drawable.img_broadcast_pitch,
            contentDescription = "Stadium hero",
            modifier = Modifier.fillMaxSize()
        )
        // Bright subtle daytime sky tint + dark lower readability vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ArcadeNavy.copy(alpha = 0.35f),
                        0.45f to Color.Transparent,
                        1.0f to ArcadeNavy.copy(alpha = 0.88f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Icon Utility Bar (bold neo-brutalist chips)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TopIconPill(Icons.Default.BarChart, strings.profile, onProfile, "menu_profile_btn")
                    TopIconPill(Icons.Default.EmojiEvents, strings.tournament, onTournament, "menu_tournament_btn")
                    TopIconPill(Icons.Default.Groups, strings.teams, onTeams, "menu_teams_btn")
                    TopIconPill(Icons.Default.FitnessCenter, strings.practiceMode, onPractice, "menu_practice_btn")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Coins pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ArcadeInk,
                        border = BorderStroke(2.dp, ArcadeLime),
                        modifier = Modifier.heightIn(min = 42.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = ArcadeGold, modifier = Modifier.size(16.dp))
                            Text("${career.coins}", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 16.sp, color = ArcadeCream)
                        }
                    }

                    // Instant EN/HI toggle
                    Surface(
                        onClick = onToggleLanguage,
                        shape = RoundedCornerShape(12.dp),
                        color = ArcadeCream,
                        border = BorderStroke(2.dp, ArcadeInk),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("menu_lang_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(
                                if (settings.language == AppLanguage.ENGLISH) "EN/हिं" else "हिं/EN",
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = ArcadeInk
                            )
                        }
                    }

                    TopIconPill(Icons.Default.Settings, strings.settings, onSettings, "menu_settings_btn")
                }
            }

            // Center Stage: Left Title + Animated Batsman Standing in Front of Stands!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Chunky Arcade Logo + Player Career Banner + Buttons
                Column(
                    modifier = Modifier.weight(1.25f),
                    verticalArrangement = Arrangement.Center
                ) {
                    // Bold outlined electric-lime logo!
                    Box {
                        Text(
                            text = "REAL",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontSize = 54.sp,
                            lineHeight = 46.sp,
                            color = ArcadeInk,
                            modifier = Modifier.offset(x = 3.dp, y = 4.dp)
                        )
                        Text(
                            text = "REAL",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontSize = 54.sp,
                            lineHeight = 46.sp,
                            color = ArcadeLime
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ArcadeCoral,
                        border = BorderStroke(2.5.dp, ArcadeInk),
                        modifier = Modifier.offset(y = (-6).dp)
                    ) {
                        Text(
                            text = "CRICKET 3D",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp,
                            letterSpacing = 1.5.sp,
                            color = ArcadeCream,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Tactile Career Continue Card (just like the video!)
                    ArcadeCard(
                        containerColor = ArcadeCream,
                        borderColor = ArcadeInk,
                        shadowColor = ArcadeInk,
                        modifier = Modifier.fillMaxWidth().height(92.dp),
                        onClick = onCareer
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PlayerAvatarBadge(
                                        team = myTeam,
                                        skinColor = skinColor,
                                        overall = career.overallRating,
                                        size = 44.dp
                                    )
                                    Column {
                                        Text(
                                            career.playerName.uppercase(),
                                            fontFamily = BarlowCondensed,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 20.sp,
                                            color = ArcadeInk
                                        )
                                        Text(
                                            "S${career.seasonNumber} • ${myTeam.code} • ${career.matchesWon}W/${career.matchesPlayed}M",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArcadeNavyElevated
                                        )
                                    }
                                }
                                if (career.xpPoints > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ArcadeNavy,
                                        border = BorderStroke(1.5.dp, ArcadeInk)
                                    ) {
                                        Text(
                                            "▲ ${career.xpPoints} PTS",
                                            fontFamily = BarlowCondensed,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                            color = ArcadeLime,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Big Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BroadcastButton(
                            text = "CONTINUE ►",
                            onClick = onCareer,
                            isPrimary = true,
                            modifier = Modifier.weight(1.2f),
                            tag = "menu_career_btn"
                        )
                        BroadcastButton(
                            text = strings.playNow,
                            icon = Icons.Default.SportsCricket,
                            onClick = onQuickMatch,
                            isPrimary = false,
                            modifier = Modifier.weight(1f),
                            tag = "menu_play_btn"
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Surface(
                        onClick = onCreateCareer,
                        shape = RoundedCornerShape(10.dp),
                        color = ArcadeNavyCard.copy(alpha = 0.94f),
                        border = BorderStroke(2.dp, ArcadeLime),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("menu_create_career_btn")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, tint = ArcadeLime, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (settings.language == AppLanguage.HINDI) "अपना करियर बनाएं (CLUB → INTL)" else "CREATE OWN CAREER (CLUB → INTL)",
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = ArcadeLime,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                // Right: Live Animated Bold-Outlined Batsman Standing in the Nets/Pitch!
                Box(
                    modifier = Modifier
                        .weight(0.75f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(bottom = 8.dp)) {
                        val cx = size.width * 0.5f
                        val footY = size.height * 0.90f
                        val s = minOf(size.width, size.height) * 0.42f
                        val bob = bounce * s * 0.06f

                        // Ground shadow on turf
                        drawOval(
                            Color.Black.copy(alpha = 0.40f),
                            Offset(cx - s * 0.65f, footY - s * 0.14f),
                            Size(s * 1.3f, s * 0.28f)
                        )

                        // Bouncing red cricket ball at his feet
                        val ballY = footY - s * 0.16f - kotlin.math.abs(sin(bounce * Math.PI).toFloat()) * s * 0.34f
                        drawCircle(ArcadeCoral, radius = s * 0.11f, center = Offset(cx + s * 0.04f, ballY))
                        drawCircle(ArcadeInk, radius = s * 0.11f, center = Offset(cx + s * 0.04f, ballY), style = Stroke(width = 4f))

                        val hipY = footY - s * 0.72f + bob
                        val shoulderY = footY - s * 1.32f + bob
                        val headY = footY - s * 1.56f + bob

                        // Legs + Bold White Batting Pads with Thick Ink Outline
                        listOf(-s * 0.22f, s * 0.22f).forEach { dx ->
                            val lx = cx + dx
                            drawRoundRect(
                                ArcadeCream,
                                Offset(lx - s * 0.13f, footY - s * 0.62f + bob * 0.4f),
                                Size(s * 0.26f, s * 0.60f),
                                CornerRadius(14f, 14f)
                            )
                            drawRoundRect(
                                ArcadeInk,
                                Offset(lx - s * 0.13f, footY - s * 0.62f + bob * 0.4f),
                                Size(s * 0.26f, s * 0.60f),
                                CornerRadius(14f, 14f),
                                style = Stroke(width = 5f)
                            )
                            // Knee roll strap
                            drawLine(myTeam.accentColor, Offset(lx - s * 0.11f, footY - s * 0.42f + bob * 0.4f), Offset(lx + s * 0.11f, footY - s * 0.42f + bob * 0.4f), strokeWidth = 6f)
                        }

                        // Torso jersey with bold comic outline
                        drawRoundRect(
                            myTeam.primaryColor,
                            Offset(cx - s * 0.34f, shoulderY),
                            Size(s * 0.68f, hipY - shoulderY + s * 0.08f),
                            CornerRadius(22f, 22f)
                        )
                        drawRoundRect(
                            ArcadeInk,
                            Offset(cx - s * 0.34f, shoulderY),
                            Size(s * 0.68f, hipY - shoulderY + s * 0.08f),
                            CornerRadius(22f, 22f),
                            style = Stroke(width = 6f)
                        )
                        // Accent shoulder stripe
                        drawLine(myTeam.accentColor, Offset(cx - s * 0.30f, shoulderY + s * 0.18f), Offset(cx + s * 0.30f, shoulderY + s * 0.18f), strokeWidth = 10f)

                        // Helmet + Face Grille
                        drawCircle(myTeam.primaryColor, radius = s * 0.28f, center = Offset(cx, headY))
                        drawCircle(ArcadeInk, radius = s * 0.28f, center = Offset(cx, headY), style = Stroke(width = 6f))
                        drawCircle(skinColor, radius = s * 0.17f, center = Offset(cx, headY + s * 0.06f))
                        drawArc(
                            ArcadeCream,
                            startAngle = 200f, sweepAngle = 140f, useCenter = false,
                            topLeft = Offset(cx - s * 0.25f, headY - s * 0.08f),
                            size = Size(s * 0.50f, s * 0.34f),
                            style = Stroke(width = 5f)
                        )
                        drawLine(ArcadeInk, Offset(cx - s * 0.18f, headY + s * 0.12f), Offset(cx + s * 0.18f, headY + s * 0.12f), strokeWidth = 4f)

                        // Animated Willow Bat swinging smoothly
                        val batRad = batSweep
                        val gripX = cx + s * 0.22f
                        val gripY = shoulderY + s * 0.42f
                        val batLen = s * 1.15f
                        val tipX = gripX + sin(batRad) * batLen
                        val tipY = gripY + cos(batRad) * batLen
                        drawLine(ArcadeInk, Offset(gripX, gripY), Offset(tipX, tipY), strokeWidth = s * 0.24f, cap = StrokeCap.Round)
                        drawLine(Color(0xFFE7C482), Offset(gripX, gripY), Offset(tipX, tipY), strokeWidth = s * 0.16f, cap = StrokeCap.Round)
                        drawLine(Color(0xFF1A202C), Offset(gripX, gripY), Offset(gripX + (tipX - gripX) * 0.28f, gripY + (tipY - gripY) * 0.28f), strokeWidth = s * 0.11f, cap = StrokeCap.Round)
                        // White batting glove
                        drawCircle(ArcadeCream, radius = s * 0.10f, center = Offset(gripX, gripY))
                        drawCircle(ArcadeInk, radius = s * 0.10f, center = Offset(gripX, gripY), style = Stroke(width = 4f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TopIconPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = ArcadeNavy.copy(alpha = 0.90f),
        border = BorderStroke(2.dp, ArcadeInk),
        modifier = Modifier
            .size(48.dp)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label, tint = ArcadeCream, modifier = Modifier.size(22.dp))
        }
    }
}
