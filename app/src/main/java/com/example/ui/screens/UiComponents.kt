package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun CosmicGradientBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF070514),
                        Color(0xFF0F0A2A),
                        Color(0xFF1E0E3D),
                        Color(0xFF0A061B)
                    )
                )
            ),
        content = content
    )
}

@Composable
fun VipBadge(level: Int, modifier: Modifier = Modifier) {
    if (level <= 0) return
    val (badgeText, badgeColor, shadowColor) = when (level) {
        1 -> Triple("BRONZE VIP", Color(0xFFCD7F32), Color(0xFF8C5A2B))
        2 -> Triple("SILVER VIP", Color(0xFFC0C0C0), Color(0xFF7F7F7F))
        3 -> Triple("GOLD VIP", Color(0xFFD4AF37), Color(0xFFB8860B))
        else -> Triple("PLATINUM VIP", Color(0xFFE5E4E2), Color(0xFF00E5FF))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(badgeColor, badgeColor.copy(alpha = 0.7f))
                )
            )
            .border(1.dp, shadowColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = badgeText,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun CoinWidget(amount: Int, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
        modifier = modifier
            .clickable(onClick = onClick)
            .border(1.dp, AccentGold.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(AccentGold),
                contentAlignment = Alignment.Center
            ) {
                Text("C", color = CosmicDarkBg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = amount.toString(),
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun DiamondWidget(amount: Int, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
        modifier = modifier
            .clickable(onClick = onClick)
            .border(1.dp, NeonBlue.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(NeonBlue),
                contentAlignment = Alignment.Center
            ) {
                Text("D", color = CosmicDarkBg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = amount.toString(),
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun LevelBadge(level: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(PrimaryNeon)
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Text(
            text = "Lv.$level",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
        )
    }
}

@Composable
fun SimpleLoadingAnimation(modifier: Modifier = Modifier, size: Dp = 48.dp) {
    val transition = rememberInfiniteTransition(label = "loading")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Canvas(modifier = modifier.size(size)) {
        drawArc(
            color = PrimaryNeon,
            startAngle = rotation,
            sweepAngle = 270f,
            useCenter = false,
            style = Stroke(width = 4.dp.toPx())
        )
        drawArc(
            color = AccentGold,
            startAngle = rotation + 180f,
            sweepAngle = 45f,
            useCenter = false,
            style = Stroke(width = 4.dp.toPx())
        )
    }
}

@Composable
fun AvatarImage(
    avatarId: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
    frameType: String = "none" // "none", "vip", "agency", "event", "achievement"
) {
    val frameBorderBrush = when (frameType) {
        "vip" -> Brush.sweepGradient(listOf(Color(0xFFFFD700), Color(0xFFFFA500), Color(0xFFFFD700)))
        "agency" -> Brush.sweepGradient(listOf(Color(0xFF00E5FF), Color(0xFF0072FF), Color(0xFF00E5FF)))
        "event" -> Brush.sweepGradient(listOf(Color(0xFFFF007F), Color(0xFFFF7700), Color(0xFFFF007F)))
        "achievement" -> Brush.sweepGradient(listOf(Color(0xFF39FF14), Color(0xFF00FF87), Color(0xFF39FF14)))
        else -> null
    }

    val gradientColor = when {
        avatarId.contains("female") -> Brush.sweepGradient(listOf(AccentPink, PrimaryNeon, AccentPink))
        else -> Brush.sweepGradient(listOf(NeonBlue, PrimaryDark, NeonBlue))
    }

    Box(
        modifier = modifier.size(size + if (frameType != "none") 8.dp else 0.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(frameBorderBrush ?: gradientColor)
                .padding(if (frameType != "none") 3.dp else 2.dp)
                .clip(CircleShape)
                .background(CosmicDarkSurface),
            contentAlignment = Alignment.Center
        ) {
            val initial = if (avatarId.contains("female")) "👩" else "👨"
            val label = when (avatarId) {
                "avatar_female_1" -> "🌸"
                "avatar_female_2" -> "🍭"
                "avatar_female_3" -> "✨"
                "avatar_female_4" -> "🦋"
                "avatar_female_5" -> "💖"
                "avatar_male_1" -> "👑"
                "avatar_male_2" -> "🚀"
                "avatar_male_3" -> "🎸"
                "avatar_male_4" -> "🔥"
                "avatar_male_5" -> "⚡"
                else -> initial
            }
            Text(
                text = label,
                fontSize = (size.value * 0.45f).sp,
                textAlign = TextAlign.Center
            )
        }

        if (frameType != "none") {
            val frameBadge = when (frameType) {
                "vip" -> "👑"
                "agency" -> "🛡️"
                "event" -> "🌸"
                "achievement" -> "🏆"
                else -> ""
            }
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(CosmicDarkSurface),
                contentAlignment = Alignment.Center
            ) {
                Text(frameBadge, fontSize = 9.sp)
            }
        }
    }
}

@Composable
fun SeatWidget(
    seatIndex: Int,
    occupantUid: String?,
    occupantName: String?,
    occupantPhoto: String?,
    isMuted: Boolean,
    isLocked: Boolean = false,
    occupantLevel: Int = 1,
    occupantVipLevel: Int = 0,
    isSpeaking: Boolean = false,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(80.dp)
            .padding(4.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(64.dp)
        ) {
            if (occupantUid != null && isSpeaking && !isMuted) {
                // Glow aura ring
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(PrimaryNeon.copy(alpha = 0.4f))
                )
            }

            if (isLocked) {
                // Locked Seat representation
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CosmicDarkCard.copy(alpha = 0.8f))
                        .border(1.dp, AccentPink.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = AccentPink,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else if (occupantUid != null) {
                AvatarImage(avatarId = occupantPhoto ?: "avatar_male_1", size = 48.dp)
                
                // Mic status overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (isMuted) AccentPink else NeonBlue)
                        .border(1.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                }

                // Level Badge overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .background(AccentGold, RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        "Lv.$occupantLevel",
                        color = CosmicDarkBg,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // VIP Badge overlay if present
                if (occupantVipLevel > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .background(PrimaryNeon, RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            "VIP",
                            color = Color.White,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // Empty Seat placeholder
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CosmicDarkCard)
                        .border(1.dp, TextGray.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${seatIndex + 1}",
                        color = TextGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = if (isLocked) "Locked" else (occupantName ?: "Empty Seat"),
            color = if (isLocked) AccentPink else if (occupantUid != null) Color.White else TextGray,
            fontSize = 11.sp,
            maxLines = 1,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
