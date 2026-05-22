package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppUsageInfo
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekContainer
import com.example.ui.theme.SleekLightContainer
import com.example.ui.theme.SleekPrimary

@Composable
fun UsageSummaryChart(
    totalTimeMs: Long,
    apps: List<AppUsageInfo>,
    modifier: Modifier = Modifier
) {
    val totalTimeMin = (totalTimeMs / 1000L / 60L).toInt()
    val totalTimeHrs = totalTimeMin / 60
    val remainingTimeMin = totalTimeMin % 60

    val topApps = apps.filter { it.durationMs > 0 }.take(4)

    // Chart accent progress animation
    var animTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        animTriggered = true
    }

    val animatedHeightFactor by animateFloatAsState(
        targetValue = if (animTriggered) 1.0f else 0.1f,
        animationSpec = tween(1200)
    )

    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(
            containerColor = SleekContainer
        ),
        border = BorderStroke(1.dp, SleekBorder.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            // Header Top Block: Title/Value and Comparison Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "TODAY'S USAGE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "${totalTimeHrs}h ",
                            style = MaterialTheme.typography.headlineLarge,
                            color = SleekPrimary,
                            fontWeight = FontWeight.Light,
                            fontSize = 36.sp
                        )
                        Text(
                            text = "${remainingTimeMin}m",
                            style = MaterialTheme.typography.headlineLarge,
                            color = SleekPrimary,
                            fontWeight = FontWeight.Light,
                            fontSize = 24.sp
                        )
                    }
                }

                // Styled pill badge from Sleek HTML Design
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SleekPrimary)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "-12% vs yesterday",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 7-Bar Chart Graphic modeled exactly on Design Theme
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Heights representing Mon, Tue, Wed, Thu, Fri (Today), Sat, Sun
                    val barSpecs = listOf(
                        0.50f, // M
                        0.75f, // T
                        0.66f, // W
                        0.33f, // T
                        1.00f, // F (Today Highlighted)
                        0.25f, // S
                        0.40f  // S
                    )

                    barSpecs.forEachIndexed { index, weight ->
                        val isToday = index == 4 // 5th column highlighted
                        val barColor = if (isToday) SleekPrimary else SleekLightContainer
                        val finalHeight = weight * animatedHeightFactor

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(96.dp * finalHeight)
                                .padding(horizontal = 6.dp)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                .background(barColor)
                        )
                    }
                }
            }

            // Weekday Labels
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val labels = listOf("M", "T", "W", "T", "F", "S", "S")
                labels.forEachIndexed { index, label ->
                    val isToday = index == 4
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (isToday) SleekPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }

            // Share Distribution Breakdown
            if (totalTimeMs > 0 && topApps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "DISTRIBUTION SHARE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    ) {
                        val colors = listOf(
                            SleekPrimary,
                            Color(0xFFFBBC04), // Amber/Yellow instagram style
                            Color(0xFF4285F4), // Blue slack style
                            Color(0xFFB3261E)  // Red danger style
                        )
                        topApps.forEachIndexed { index, app ->
                            val proportion = app.durationMs.toFloat() / totalTimeMs.toFloat()
                            val color = colors[index % colors.size]
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(proportion)
                                    .height(10.dp)
                                    .background(color)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Labels for distribution
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        val colors = listOf(
                            SleekPrimary,
                            Color(0xFFFBBC04),
                            Color(0xFF4285F4),
                            Color(0xFFB3261E)
                        )
                        topApps.mapIndexed { index, app ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(colors[index % colors.size])
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = app.appName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

