package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClockHourHelper
import com.example.data.CounterAppearance
import com.example.data.UserPreferences
import com.example.system.InstalledAppsHelper
import com.example.system.LockTaskHelper
import com.example.ui.NaamUiState
import com.example.ui.components.FloatingPetalOverlay
import com.example.ui.components.JapCounterRing
import com.example.ui.components.MiniLotusGlyph
import com.example.ui.theme.LocalNaamTokens
import com.example.ui.theme.SageCompleted
import com.example.ui.theme.SageCompletedSoft
import com.example.ui.theme.WarmAmberPending
import com.example.ui.theme.WarmAmberPendingSoft
import com.example.ui.theme.WhatsAppSoftContainer
import com.example.ui.theme.WhatsAppSoftGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SadhanaScreen(
    uiState: NaamUiState,
    onTapCount: () -> Unit,
    onUndo: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenEnforcementGuide: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNaamTokens.current
    val context = LocalContext.current
    val prefs = uiState.preferences

    val timeText = remember(uiState.currentTimeMillis / 1000L) {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(uiState.currentTimeMillis))
    }

    val nextSessionMillis = remember(uiState.currentHourKey, prefs.startHour) {
        ClockHourHelper.nextScheduledHourMillis(uiState.currentTimeMillis, prefs.startHour)
    }
    val nextSessionLabel = remember(nextSessionMillis) {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(nextSessionMillis))
    }
    val minutesUntilNext = ((nextSessionMillis - uiState.currentTimeMillis) / 60_000L).coerceAtLeast(0L) + 1L

    val completedTimeLabel = uiState.currentSession?.completedTimeMillis?.let {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(it))
    }

    val counterStyle = CounterAppearance.fromId(prefs.counterStyleId)
    val whatsAppAllowed = prefs.allowedPackages.contains(UserPreferences.WHATSAPP_PACKAGE)
    val percent = (uiState.count * 100) / uiState.targetCount.coerceAtLeast(1)

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: Wordmark + Live time + Status indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(tokens.surface.copy(alpha = 0.92f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        MiniLotusGlyph(
                            color = tokens.ringActive,
                            modifier = Modifier.size(width = 22.dp, height = 14.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "NAAMJAPPER",
                            style = MaterialTheme.typography.labelLarge.copy(
                                letterSpacing = 2.4.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = tokens.textPrimary,
                        )
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.textMuted,
                            modifier = Modifier.testTag("current_time_text"),
                        )
                    }
                }

                // Hourly Sadhana status pill
                Surface(
                    onClick = onOpenEnforcementGuide,
                    shape = RoundedCornerShape(50),
                    color = when {
                        uiState.isSessionCompleted -> SageCompletedSoft
                        uiState.isSessionPending -> WarmAmberPendingSoft
                        else -> tokens.surface.copy(alpha = 0.9f)
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = when {
                            uiState.isSessionCompleted -> SageCompleted.copy(alpha = 0.4f)
                            uiState.isSessionPending -> WarmAmberPending.copy(alpha = 0.45f)
                            else -> tokens.hairline
                        },
                    ),
                    modifier = Modifier.testTag("sadhana_status_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = when {
                                uiState.isSessionCompleted -> Icons.Outlined.CheckCircle
                                uiState.enforcementStatus.isLockTaskActive -> Icons.Outlined.Lock
                                else -> Icons.Rounded.Spa
                            },
                            contentDescription = "Hourly Sadhana status",
                            tint = when {
                                uiState.isSessionCompleted -> SageCompleted
                                uiState.isSessionPending -> WarmAmberPending
                                else -> tokens.textMuted
                            },
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = when {
                                uiState.isSessionCompleted -> "Complete"
                                uiState.isSessionPending && uiState.enforcementStatus.isLockTaskActive -> "Focus Lock"
                                uiState.isSessionPending -> "Hourly Sadhana"
                                else -> "Rest Hour"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = tokens.textPrimary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Subtle safety & WhatsApp allowlist row while a session is pending
            AnimatedVisibility(visible = uiState.isSessionPending) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (whatsAppAllowed) {
                        Surface(
                            onClick = {
                                val launched = LockTaskHelper.launchAllowedApp(
                                    context,
                                    UserPreferences.WHATSAPP_PACKAGE,
                                )
                                if (!launched && !InstalledAppsHelper.isPackageInstalled(
                                        context,
                                        UserPreferences.WHATSAPP_PACKAGE,
                                    )
                                ) {
                                    onShowMessage("WhatsApp is allowlisted & stays accessible when installed.")
                                }
                            },
                            shape = RoundedCornerShape(50),
                            color = WhatsAppSoftContainer.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, WhatsAppSoftGreen.copy(alpha = 0.25f)),
                            modifier = Modifier.testTag("quick_whatsapp_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Chat,
                                    contentDescription = "Open allowed WhatsApp",
                                    tint = WhatsAppSoftGreen,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = "WhatsApp",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = WhatsAppSoftGreen,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Surface(
                        onClick = { LockTaskHelper.openEmergencyDialer(context) },
                        shape = RoundedCornerShape(50),
                        color = tokens.surface.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, tokens.hairline),
                        modifier = Modifier.testTag("quick_emergency_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Call,
                                contentDescription = "Open Emergency Dialer",
                                tint = tokens.textPrimary,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "Calls / SOS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = tokens.textPrimary,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Center devotional heading
            Text(
                text = prefs.mantraText,
                style = MaterialTheme.typography.displayMedium,
                color = tokens.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("mantra_heading"),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = prefs.subtitleText,
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textMuted,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Signature large circular progress ring
            JapCounterRing(
                count = uiState.count,
                targetCount = uiState.targetCount,
                counterStyle = counterStyle,
                isCompleted = uiState.isSessionCompleted,
                tapPulse = uiState.tapPulse,
                flowerAnimationEnabled = prefs.flowerAnimationEnabled,
                onTap = onTapCount,
                ringSize = 264.dp,
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Action area: switches serenely between chanting controls and completion blessing
            AnimatedContent(
                targetState = uiState.isSessionCompleted,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "session_controls_state",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp),
            ) { completed ->
                if (!completed) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Button(
                            onClick = onTapCount,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.buttonColor,
                                contentColor = tokens.surface,
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 2.dp,
                                pressedElevation = 0.dp,
                            ),
                            contentPadding = PaddingValues(vertical = 15.dp, horizontal = 28.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("count_jap_button"),
                        ) {
                            MiniLotusGlyph(
                                color = tokens.surface,
                                modifier = Modifier.size(width = 20.dp, height = 12.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Count One Jap",
                                style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 0.5.sp),
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = onUndo,
                                enabled = uiState.count > 0,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(
                                    1.dp,
                                    if (uiState.count > 0) tokens.ringActive.copy(alpha = 0.55f) else tokens.hairline,
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("undo_jap_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Undo,
                                    contentDescription = "Undo last repetition",
                                    tint = if (uiState.count > 0) tokens.textPrimary else tokens.textMuted.copy(alpha = 0.5f),
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Undo",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (uiState.count > 0) tokens.textPrimary else tokens.textMuted.copy(alpha = 0.5f),
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${uiState.targetCount - uiState.count} remaining",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = tokens.textPrimary,
                                )
                                Text(
                                    text = "$percent% of hourly Mala",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.textMuted,
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = tokens.surface.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, tokens.goldAccent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("completion_card"),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Radhe Radhe · Complete",
                                style = MaterialTheme.typography.headlineMedium,
                                color = tokens.textPrimary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (completedTimeLabel != null) {
                                    "108 repetitions offered at $completedTimeLabel.\nNormal phone access is restored."
                                } else {
                                    "108 repetitions completed in peace.\nNormal phone access is restored."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textMuted,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OutlinedButton(
                                    onClick = onUndo,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, tokens.hairline),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Text("Adjust", color = tokens.textMuted)
                                }
                                Button(
                                    onClick = onOpenStats,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = tokens.buttonColor,
                                        contentColor = tokens.surface,
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("view_progress_button"),
                                ) {
                                    Text("View Sadhana")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Bottom strip: Next session time + Theme settings shortcut
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = tokens.surface.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, tokens.hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(tokens.ringTrack.copy(alpha = 0.65f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = "Next hourly session",
                                tint = tokens.ringActive,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Next Session · $nextSessionLabel",
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.textPrimary,
                            )
                            Text(
                                text = if (prefs.hourlyEnabled) {
                                    "Begins on the hour (in ${minutesUntilNext}m)"
                                } else {
                                    "Hourly reminders paused"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textMuted,
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenThemes,
                        shape = RoundedCornerShape(50),
                        color = tokens.ringTrack.copy(alpha = 0.55f),
                        modifier = Modifier.testTag("theme_shortcut_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = "Theme settings shortcut",
                                tint = tokens.textPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Theme",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.textPrimary,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }

        // Gentle celebratory flower petal shower upon hitting 108/108
        if (prefs.flowerAnimationEnabled) {
            FloatingPetalOverlay(trigger = uiState.justCompletedPulse)
        }
    }
}
