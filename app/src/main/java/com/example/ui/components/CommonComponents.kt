package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun TopAppBar(
    userName: String,
    marketOpen: Boolean,
    unreadNotifCount: Int,
    onNotifClick: () -> Unit,
    onProfileClick: () -> Unit,
    onAdminTriggerClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    var tapCount by remember { mutableStateOf(0) }

    Surface(
        color = DarkBackground,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Menu + Logo Tap Target
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMenuClick) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = GoldPrimary
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // App Logo Title with tap count for admin trigger
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            tapCount++
                            if (tapCount >= 5) {
                                tapCount = 0
                                onAdminTriggerClick()
                            }
                        }
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(GoldPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("B", color = TextDark, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "BullionPro",
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (marketOpen) UpGreen else DownRed)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (marketOpen) "Market Open" else "Market Closed",
                                color = if (marketOpen) UpGreen else DownRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Right: Notifications + User Profile Initials
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNotifClick, modifier = Modifier.testTag("notif_icon_btn")) {
                    BadgedBox(
                        badge = {
                            if (unreadNotifCount > 0) {
                                Badge(
                                    containerColor = DownRed,
                                    contentColor = TextWhite
                                ) {
                                    Text(unreadNotifCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = TextWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(DarkSurfaceVariant)
                        .border(1.dp, BorderGold, CircleShape)
                        .clickable { onProfileClick() }
                        .testTag("profile_avatar_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.take(1).uppercase().ifBlank { "U" },
                        color = GoldPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionButton(
    title: String,
    icon: ImageVector,
    iconTint: Color = GoldPrimary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(DarkSurfaceVariant)
                .border(1.dp, BorderSilver, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            color = TextWhite,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun StatusBadge(status: String) {
    val (bgColor, textColor, borderColor) = when (status.lowercase()) {
        "pending" -> Triple(Color(0x22FF9800), PendingOrange, PendingOrange)
        "dealer confirmed", "confirmed" -> Triple(Color(0x2229B6F6), ConfirmedBlue, ConfirmedBlue)
        "payment pending" -> Triple(Color(0x22FFD700), GoldPrimary, GoldPrimary)
        "ready for pickup", "out for delivery" -> Triple(Color(0x2200E676), UpGreen, UpGreen)
        "completed" -> Triple(Color(0x2200E676), UpGreen, UpGreen)
        "cancelled", "rejected" -> Triple(Color(0x22FF5252), DownRed, DownRed)
        else -> Triple(DarkSurfaceVariant, TextMuted, BorderSilver)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = status,
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun BullionChart(
    dataPoints: List<Float>,
    lineColor: Color = GoldPrimary,
    modifier: Modifier = Modifier
) {
    if (dataPoints.isEmpty()) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .background(DarkSurfaceVariant, RoundedCornerShape(12.dp))
            .border(1.dp, BorderGold, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val max = dataPoints.maxOrNull() ?: 1f
            val min = dataPoints.minOrNull() ?: 0f
            val range = if (max - min == 0f) 1f else max - min

            val path = Path()
            val stepX = width / (dataPoints.size - 1).coerceAtLeast(1)

            dataPoints.forEachIndexed { index, value ->
                val x = index * stepX
                val y = height - ((value - min) / range * height)
                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }

            // Line stroke
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx())
            )

            // Fill gradient under path
            val fillPath = Path().apply {
                addPath(path)
                lineTo(width, height)
                lineTo(0f, height)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.3f), Color.Transparent)
                )
            )
        }
    }
}
