package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.BallEvent
import com.example.data.CareerProfile
import com.example.data.GameCatalog
import com.example.data.Team
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

/**
 * Tactile neo-brutalist card with bold dark ink border and hard bottom offset shadow.
 */
@Composable
fun ArcadeCard(
    modifier: Modifier = Modifier,
    containerColor: Color = ArcadeNavyCard,
    shadowColor: Color = ArcadeInk,
    borderColor: Color = ArcadeInk,
    cornerRadius: Dp = 16.dp,
    shadowOffset: Dp = 4.dp,
    borderWidth: Dp = 2.5.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier) {
        // Hard bottom-right drop shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset * 0.45f, y = shadowOffset)
                .clip(shape)
                .background(shadowColor)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .background(containerColor)
                .border(borderWidth, borderColor, shape)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            content = content
        )
    }
}

@Composable
fun BroadcastButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isPrimary: Boolean = true,
    enabled: Boolean = true,
    tag: String = "btn_${text.lowercase().replace(" ", "_")}"
) {
    val bg = when {
        !enabled -> ArcadeNavyElevated.copy(alpha = 0.55f)
        isPrimary -> ArcadeLime
        else -> ArcadeCream
    }
    val fg = ArcadeInk
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .heightIn(min = 50.dp)
            .testTag(tag)
    ) {
        // Chunky hard ink shadow underneath
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 0.dp, y = 4.dp)
                .clip(shape)
                .background(if (enabled) ArcadeInk else Color.Transparent)
        )
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            color = bg,
            contentColor = fg,
            border = BorderStroke(2.5.dp, ArcadeInk),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = fg)
                    Spacer(Modifier.width(7.dp))
                }
                Text(
                    text = text,
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    letterSpacing = 0.8.sp,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Illustrated bold-outlined cricket player portrait avatar with OVR badge!
 */
@Composable
fun PlayerAvatarBadge(
    team: Team,
    skinColor: Color,
    overall: Int,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size)) {
        // Avatar circle frame
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(ArcadeCream)
                .border(2.5.dp, ArcadeInk, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                // Background sky glow
                drawCircle(team.accentColor.copy(alpha = 0.25f), radius = w * 0.48f, center = Offset(w * 0.5f, h * 0.5f))
                // Jersey shoulders
                drawOval(
                    color = team.primaryColor,
                    topLeft = Offset(w * 0.14f, h * 0.68f),
                    size = Size(w * 0.72f, h * 0.52f)
                )
                drawOval(
                    color = ArcadeInk,
                    topLeft = Offset(w * 0.14f, h * 0.68f),
                    size = Size(w * 0.72f, h * 0.52f),
                    style = Stroke(width = w * 0.045f)
                )
                // Neck & Head
                drawRoundRect(skinColor, Offset(w * 0.42f, h * 0.58f), Size(w * 0.16f, h * 0.16f), CornerRadius(6f, 6f))
                drawCircle(skinColor, radius = w * 0.24f, center = Offset(w * 0.5f, h * 0.46f))
                drawCircle(ArcadeInk, radius = w * 0.24f, center = Offset(w * 0.5f, h * 0.46f), style = Stroke(width = w * 0.042f))
                // Hair / Cap
                drawArc(
                    color = team.primaryColor,
                    startAngle = 180f, sweepAngle = 180f, useCenter = true,
                    topLeft = Offset(w * 0.24f, h * 0.18f),
                    size = Size(w * 0.52f, h * 0.36f)
                )
                drawArc(
                    color = ArcadeInk,
                    startAngle = 180f, sweepAngle = 180f, useCenter = true,
                    topLeft = Offset(w * 0.24f, h * 0.18f),
                    size = Size(w * 0.52f, h * 0.36f),
                    style = Stroke(width = w * 0.042f)
                )
                // Eyes & confident grin
                drawCircle(ArcadeInk, radius = w * 0.032f, center = Offset(w * 0.42f, h * 0.46f))
                drawCircle(ArcadeInk, radius = w * 0.032f, center = Offset(w * 0.58f, h * 0.46f))
                drawArc(
                    color = ArcadeInk,
                    startAngle = 15f, sweepAngle = 150f, useCenter = false,
                    topLeft = Offset(w * 0.40f, h * 0.49f),
                    size = Size(w * 0.20f, h * 0.12f),
                    style = Stroke(width = w * 0.035f, cap = StrokeCap.Round)
                )
            }
        }
        // OVR pill badge pinned bottom-right
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 4.dp, y = 2.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(ArcadeLime)
                .border(2.dp, ArcadeInk, RoundedCornerShape(8.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                text = overall.toString(),
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.Black,
                fontSize = 11.sp,
                color = ArcadeInk
            )
        }
    }
}

@Composable
fun CareerRecapPosterDialog(
    career: CareerProfile,
    onDismiss: () -> Unit
) {
    val team = GameCatalog.teamById(career.teamId)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArcadeInk.copy(alpha = 0.86f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ArcadeNavy,
            border = BorderStroke(3.dp, ArcadeLime),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .padding(16.dp)
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "CAREER RECAP CARD",
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = ArcadeSky
                    )
                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = ArcadeNavyElevated,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = ArcadeCream, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                // Poster inner bordered card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ArcadeNavyCard)
                        .border(2.5.dp, ArcadeInk, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "SEASON ${career.seasonNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ArcadeLime
                            )
                            Text(
                                career.playerName.uppercase(),
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Black,
                                fontSize = 28.sp,
                                color = ArcadeLime
                            )
                            Text(
                                team.nameEn.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = ArcadeCream
                            )
                        }
                        TeamCrest(team, size = 48.dp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RecapStatBox("MATCHES", "${career.matchesPlayed}", Modifier.weight(1f))
                        RecapStatBox("RUNS", "${career.totalRuns}", Modifier.weight(1f))
                        RecapStatBox("WKTS", "${career.totalWickets}", Modifier.weight(1f))
                        RecapStatBox("SIXES", "${career.totalSixes}", Modifier.weight(1f))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ArcadeInk)
                                .padding(10.dp)
                        ) {
                            Text("BEST SCORE", style = MaterialTheme.typography.labelSmall, color = ArcadeLime)
                            Text("${career.highestScore} RUNS", fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 20.sp, color = ArcadeCream)
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ArcadeInk)
                                .padding(10.dp)
                        ) {
                            Text("LONGEST SIX", style = MaterialTheme.typography.labelSmall, color = ArcadeLime)
                            Text(
                                if (career.longestSixMeters > 0) "${career.longestSixMeters} M" else "--",
                                fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 20.sp, color = ArcadeCream
                            )
                        }
                    }
                }

                BroadcastButton(
                    text = "DONE",
                    icon = Icons.Default.Share,
                    onClick = onDismiss,
                    isPrimary = true,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "recap_done_btn"
                )
            }
        }
    }
}

@Composable
private fun RecapStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ArcadeInk)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontFamily = BarlowCondensed, fontWeight = FontWeight.Black, fontSize = 22.sp, color = ArcadeCream)
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MistText)
    }
}

@Composable
fun TeamCrest(
    team: Team,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val shield = Path().apply {
                moveTo(w * 0.5f, h * 0.04f)
                lineTo(w * 0.92f, h * 0.2f)
                lineTo(w * 0.86f, h * 0.68f)
                quadraticTo(w * 0.5f, h * 0.98f, w * 0.5f, h * 0.98f)
                quadraticTo(w * 0.5f, h * 0.98f, w * 0.14f, h * 0.68f)
                lineTo(w * 0.08f, h * 0.2f)
                close()
            }
            drawPath(shield, brush = Brush.verticalGradient(listOf(team.primaryColor, team.secondaryColor)))
            val stripe = Path().apply {
                moveTo(w * 0.12f, h * 0.52f)
                lineTo(w * 0.88f, h * 0.28f)
                lineTo(w * 0.86f, h * 0.42f)
                lineTo(w * 0.15f, h * 0.66f)
                close()
            }
            drawPath(stripe, color = team.accentColor.copy(alpha = 0.92f))
            drawPath(shield, color = ArcadeInk, style = Stroke(width = w * 0.07f))
        }
        Text(
            text = team.code,
            color = ArcadeCream,
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.Black,
            fontSize = (size.value * 0.28f).sp
        )
    }
}

@Composable
fun ScorePip(event: BallEvent, modifier: Modifier = Modifier) {
    val bg = when {
        event.isWicket -> ArcadeCoral
        event.runsOffBat == 6 -> ArcadeLime
        event.runsOffBat == 4 -> EmeraldLive
        event.isWide || event.isNoBall -> ArcadeGold
        event.runsOffBat == 0 -> ArcadeNavyElevated
        else -> BroadcastBlue
    }
    val fg = if (event.runsOffBat == 6 || event.runsOffBat == 4 || event.isWide || event.isNoBall) ArcadeInk else ArcadeCream
    Box(
        modifier = modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.5.dp, ArcadeInk, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = event.label,
            color = fg,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Black)
        )
    }
}

@Composable
fun StadiumBackdropImage(
    drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    alpha: Float = 1f
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        alpha = alpha,
        modifier = modifier
    )
}

@Composable
fun RatingBar(
    label: String,
    value: Int,
    color: Color = ArcadeLime,
    modifier: Modifier = Modifier
) {
    val anim by animateFloatAsState(targetValue = (value / 100f).coerceIn(0f, 1f), label = "rating")
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MistText)
            Text(value.toString(), style = MaterialTheme.typography.labelMedium, color = ArcadeCream)
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(ArcadeInk)
                .border(1.dp, ArcadeBorder, RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(anim)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun WagonWheelChart(
    events: List<BallEvent>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = minOf(cx, cy) * 0.88f

        drawCircle(
            brush = Brush.radialGradient(listOf(OutfieldLightNight, OutfieldDarkNight)),
            radius = r,
            center = Offset(cx, cy)
        )
        drawCircle(color = ArcadeCream.copy(alpha = 0.65f), radius = r, center = Offset(cx, cy), style = Stroke(2.5f))
        drawCircle(color = ArcadeCream.copy(alpha = 0.30f), radius = r * 0.5f, center = Offset(cx, cy), style = Stroke(1.5f))

        drawRect(
            color = PitchClayDay,
            topLeft = Offset(cx - r * 0.05f, cy - r * 0.14f),
            size = Size(r * 0.10f, r * 0.28f)
        )

        events.filter { it.runsOffBat > 0 }.forEach { ev ->
            val rad = Math.toRadians((ev.shotAngleDeg - 90f).toDouble()).toFloat()
            val normDist = (ev.distanceMeters / 74f).coerceIn(0.22f, 1.0f) * r
            val color = when (ev.runsOffBat) {
                6 -> ArcadeLime
                4 -> EmeraldLive
                else -> ArcadeSky
            }
            val end = Offset(cx + cos(rad) * normDist, cy + sin(rad) * normDist)
            drawLine(color = color, start = Offset(cx, cy), end = end, strokeWidth = if (ev.runsOffBat >= 4) 4f else 2f, cap = StrokeCap.Round)
            drawCircle(color = color, radius = if (ev.runsOffBat >= 4) 5f else 3f, center = end)
        }
    }
}

@Composable
fun BackTopBar(
    title: String,
    onBack: () -> Unit,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = ArcadeCream,
            border = BorderStroke(2.5.dp, ArcadeInk),
            modifier = Modifier
                .size(48.dp)
                .testTag("back_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("‹", color = ArcadeInk, fontSize = 26.sp, fontWeight = FontWeight.Black)
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.Black,
            fontSize = 28.sp,
            color = ArcadeLime,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailing != null) {
            Row(verticalAlignment = Alignment.CenterVertically, content = trailing)
        }
    }
}
