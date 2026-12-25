package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ClockHourHelper
import com.example.data.UserPreferences
import com.example.system.LockTaskHelper
import com.example.ui.NaamJapperViewModel
import com.example.ui.NaamUiState
import com.example.ui.theme.LocalNaamTokens
import com.example.ui.theme.SageCompleted
import com.example.ui.theme.SageCompletedSoft
import com.example.ui.theme.WarmAmberPending
import com.example.ui.theme.WarmAmberPendingSoft

private val ScheduleStartChoices = listOf(0, 4, 5, 6, 7, 8, 9)

@Composable
fun SettingsScreen(
    uiState: NaamUiState,
    viewModel: NaamJapperViewModel,
    onOpenAllowedApps: () -> Unit,
    onOpenEnforcementGuide: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNaamTokens.current
    val context = LocalContext.current
    val prefs = uiState.preferences
    val status = uiState.enforcementStatus
    val whatsAppAllowed = prefs.allowedPackages.contains(UserPreferences.WHATSAPP_PACKAGE)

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineLarge,
                    color = tokens.textPrimary,
                )
                Text(
                    text = "Balance hourly discipline with peace & safety.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.textMuted,
                )
            }

            // Hourly schedule card
            SectionCard(title = "Hourly Sadhana Schedule") {
                PreferenceSwitchRow(
                    title = "Enable Hourly Naam Jap",
                    subtitle = if (uiState.isSessionPending) {
                        "Complete active session before pausing"
                    } else {
                        "Aligned to exact clock hours"
                    },
                    checked = prefs.hourlyEnabled,
                    onCheckedChange = viewModel::setHourlyEnabled,
                    modifier = Modifier.testTag("toggle_hourly_sadhana"),
                )
                HorizontalDivider(color = tokens.hairline)
                Text(
                    text = "Daily Starting Hour",
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.textPrimary,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ScheduleStartChoices) { hour ->
                        val label = if (hour == 0) "All 24h" else ClockHourHelper.formatHourLabel(hour)
                        FilterChip(
                            selected = prefs.startHour == hour,
                            onClick = { viewModel.setStartHour(hour) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = tokens.ringTrack,
                                selectedLabelColor = tokens.textPrimary,
                            ),
                        )
                    }
                }
            }

            // Enforcement status card
            Surface(
                onClick = onOpenEnforcementGuide,
                shape = RoundedCornerShape(24.dp),
                color = if (status.isDeviceOwner) SageCompletedSoft else WarmAmberPendingSoft,
                border = BorderStroke(
                    1.dp,
                    if (status.isDeviceOwner) SageCompleted.copy(alpha = 0.4f) else WarmAmberPending.copy(alpha = 0.4f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_enforcement_guide_button"),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(tokens.surface.copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = "Enforcement status",
                                tint = if (status.isDeviceOwner) SageCompleted else WarmAmberPending,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Column {
                            Text(
                                text = status.activeTierLabel,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = tokens.textPrimary,
                            )
                            Text(
                                text = if (status.isDeviceOwner) {
                                    "Lock Task Mode ready · Safe allowlist active"
                                } else {
                                    "Tap for Device Owner & permission setup guide"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textMuted,
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = null,
                        tint = tokens.textPrimary,
                    )
                }
            }

            // Navigation shortcuts card
            SectionCard(title = "Focus & Allowlist") {
                SettingsRow(
                    icon = Icons.Outlined.Apps,
                    title = "Allowed Applications",
                    subtitle = buildString {
                        append(if (whatsAppAllowed) "WhatsApp allowed" else "WhatsApp not allowed")
                        append(" · ${prefs.allowedPackages.size} selected")
                    },
                    onClick = onOpenAllowedApps,
                    modifier = Modifier.testTag("open_allowed_apps_button"),
                )
                HorizontalDivider(color = tokens.hairline)
                SettingsRow(
                    icon = Icons.Outlined.Palette,
                    title = "Theme & Wallpaper",
                    subtitle = "${tokens.preset.name} theme active",
                    onClick = onOpenThemes,
                )
                HorizontalDivider(color = tokens.hairline)
                SettingsRow(
                    icon = Icons.Outlined.History,
                    title = "Session History",
                    subtitle = "${uiState.allSessions.size} saved hourly records",
                    onClick = onOpenHistory,
                )
            }

            // Sound & Vibration
            SectionCard(title = "Feedback") {
                PreferenceSwitchRow(
                    title = "Sound Effects",
                    subtitle = "Gentle harmonic bell on count & completion",
                    checked = prefs.soundEnabled,
                    onCheckedChange = viewModel::setSoundEnabled,
                )
                PreferenceSwitchRow(
                    title = "Vibration",
                    subtitle = "Tactile haptic tick on every Jap",
                    checked = prefs.hapticsEnabled,
                    onCheckedChange = viewModel::setHapticsEnabled,
                )
                PreferenceSwitchRow(
                    title = "Strict Focus Lock (Device Owner)",
                    subtitle = "Automatically lock non-allowlisted apps when pending",
                    checked = prefs.strictFocusEnabled,
                    onCheckedChange = viewModel::setStrictFocusEnabled,
                )
            }

            // Emergency, Accessibility & Privacy
            SectionCard(title = "Safety & Privacy") {
                SettingsRow(
                    icon = Icons.Outlined.Call,
                    title = "Emergency & Incoming Calls",
                    subtitle = "Always unobstructed. Tap to test phone dialer.",
                    onClick = { LockTaskHelper.openEmergencyDialer(context) },
                )
                HorizontalDivider(color = tokens.hairline)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PrivacyTip,
                        contentDescription = "Offline privacy notice",
                        tint = tokens.ringActive,
                        modifier = Modifier.size(20.dp).padding(top = 2.dp),
                    )
                    Text(
                        text = "100% Offline & Private. Your Naam Jap counts, session history, themes, and allowlist stay strictly on this device with zero internet tracking or cloud accounts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNaamTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tokens.ringTrack.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tokens.ringActive,
                    modifier = Modifier.size(19.dp),
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary,
                )
                Text(
                    text = subtitle,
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
