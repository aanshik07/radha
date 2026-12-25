package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DayProgressStat
import com.example.ui.NaamUiState
import com.example.ui.theme.LocalNaamTokens
import com.example.ui.theme.MutedRoseMissed
import com.example.ui.theme.SageCompleted

@Composable
fun StatsScreen(
    uiState: NaamUiState,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNaamTokens.current
    val stats = uiState.stats
    var selectedWeeklyDay by remember(stats.weeklyDays) {
        mutableStateOf(stats.weeklyDays.lastOrNull())
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
        ) {
            Text(
                text = "Sadhana Insights",
                style = MaterialTheme.typography.headlineLarge,
                color = tokens.textPrimary,
            )
            Text(
                text = "Every counted hour builds quiet devotion.",
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textMuted,
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 2x2 Summary KPI cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StatTile(
                    icon = Icons.Outlined.AutoAwesome,
                    label = "Total Naam Jap",
                    value = stats.totalRepetitions.toString(),
                    caption = "All recorded repetitions",
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    icon = Icons.Outlined.CheckCircle,
                    label = "Completed",
                    value = stats.totalCompletedSessions.toString(),
                    caption = "108-bead sessions",
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StatTile(
                    icon = Icons.Outlined.CalendarMonth,
                    label = "Today",
                    value = "${stats.todayCompletedSessions}",
                    caption = "${stats.todayRepetitions} japs today",
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    icon = Icons.Outlined.LocalFireDepartment,
                    label = "Daily Streak",
                    value = "${stats.dailyStreak}d",
                    caption = if (stats.dailyStreak == 1) "Consecutive day" else "Consecutive days",
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Completion vs Missed circular gauge card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = tokens.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, tokens.hairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    val ratePercent = (stats.completionRate * 100).toInt()
                    Box(
                        modifier = Modifier.size(92.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 9.dp.toPx()
                            val inset = stroke / 2f
                            drawArc(
                                color = tokens.ringTrack,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - stroke, size.height - stroke),
                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                            )
                            if (stats.completionRate > 0f) {
                                drawArc(
                                    color = SageCompleted,
                                    startAngle = -90f,
                                    sweepAngle = 360f * stats.completionRate.coerceIn(0f, 1f),
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = Size(size.width - stroke, size.height - stroke),
                                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                                )
                            }
                        }
                        Text(
                            text = "$ratePercent%",
                            style = MaterialTheme.typography.titleLarge,
                            color = tokens.textPrimary,
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hourly Consistency",
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${stats.totalCompletedSessions} completed · ${stats.missedSessions} missed",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textMuted,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            LegendDot(color = SageCompleted, label = "Completed")
                            LegendDot(color = MutedRoseMissed, label = "Missed")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weekly Progress bar chart
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = tokens.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, tokens.hairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Weekly Progress",
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary,
                        )
                        selectedWeeklyDay?.let { day ->
                            Text(
                                text = "${day.totalReps} japs · ${day.completedSessions} done",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.ringActive,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val maxReps = (stats.weeklyDays.maxOfOrNull { it.totalReps } ?: 108).coerceAtLeast(108)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        stats.weeklyDays.forEach { day ->
                            val isSelected = selectedWeeklyDay?.dateKey == day.dateKey
                            val barRatio = (day.totalReps.toFloat() / maxReps.toFloat()).coerceIn(0f, 1f)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedWeeklyDay = day }
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(86.dp),
                                ) {
                                    // Background rail
                                    drawRoundRect(
                                        color = tokens.ringTrack.copy(alpha = 0.55f),
                                        topLeft = Offset.Zero,
                                        size = size,
                                        cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx()),
                                    )
                                    if (barRatio > 0f) {
                                        val h = (size.height * barRatio).coerceAtLeast(10.dp.toPx())
                                        drawRoundRect(
                                            color = if (isSelected) tokens.buttonColor else tokens.preset.primaryPink,
                                            topLeft = Offset(0f, size.height - h),
                                            size = Size(size.width, h),
                                            cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx()),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = day.dayLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (isSelected) tokens.textPrimary else tokens.textMuted,
                                )
                            }
                        }
                    }

                    if (stats.totalRepetitions == 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tap the lotus ring on Sadhana to begin recording your hourly devotion.",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Monthly 30-day dot matrix
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = tokens.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, tokens.hairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Last 30 Days",
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary,
                        )
                        Text(
                            text = "${stats.monthlyCompletedSessions} sessions · ${stats.monthlyTotalReps} japs",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.textMuted,
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    val rows = stats.monthlyDays.chunked(6)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                week.forEach { day ->
                                    MonthlyDayDot(day = day, modifier = Modifier.weight(1f))
                                }
                                repeat(6 - week.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // History link card
            Surface(
                onClick = onOpenHistory,
                shape = RoundedCornerShape(20.dp),
                color = tokens.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, tokens.hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_history_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(tokens.ringTrack.copy(alpha = 0.65f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = "View Session History",
                                tint = tokens.ringActive,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Session History",
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.textPrimary,
                            )
                            Text(
                                text = "${uiState.allSessions.size} hourly records saved locally",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textMuted,
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = null,
                        tint = tokens.textMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNaamTokens.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = tokens.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, tokens.hairline),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tokens.ringActive,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = tokens.textPrimary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = tokens.textPrimary,
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textMuted,
            )
        }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    val tokens = LocalNaamTokens.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tokens.textMuted,
        )
    }
}

@Composable
private fun MonthlyDayDot(day: DayProgressStat, modifier: Modifier = Modifier) {
    val tokens = LocalNaamTokens.current
    val bgColor = when {
        day.completedSessions >= 4 -> tokens.buttonColor
        day.completedSessions >= 1 -> tokens.preset.primaryPink
        day.totalReps > 0 -> tokens.ringTrack
        else -> tokens.ringTrack.copy(alpha = 0.35f)
    }
    val textColor = if (day.completedSessions >= 4) tokens.surface else tokens.textPrimary

    Box(
        modifier = modifier
            .aspectRatio(1.15f)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = day.dayLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (day.completedSessions > 0) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = textColor,
        )
    }
}
