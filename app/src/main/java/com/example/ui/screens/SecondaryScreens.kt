package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ClockHourHelper
import com.example.data.JapSessionEntity
import com.example.data.SessionStatus
import com.example.system.LockTaskHelper
import com.example.ui.NaamJapperViewModel
import com.example.ui.NaamUiState
import com.example.ui.theme.LocalNaamTokens
import com.example.ui.theme.MutedRoseMissed
import com.example.ui.theme.MutedRoseMissedSoft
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
private fun SubScreenHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
) {
    val tokens = LocalNaamTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("subscreen_back_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Navigate back",
                tint = tokens.textPrimary,
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = tokens.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textMuted,
            )
        }
    }
}

@Composable
fun HistoryScreen(
    uiState: NaamUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val tokens = LocalNaamTokens.current
    val grouped = remember(uiState.allSessions) {
        uiState.allSessions.groupBy { it.dateKey }
    }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "Session History",
            subtitle = "Hourly records stored locally on device",
            onBack = onBack,
        )

        if (uiState.allSessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Your hourly Naam Jap sessions will appear here peacefully as you chant.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = tokens.textMuted,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                grouped.forEach { (dateKey, sessions) ->
                    item(key = "header_$dateKey") {
                        Text(
                            text = dateKey,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = tokens.textMuted,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                        )
                    }
                    items(sessions, key = { it.sessionKey }) { session ->
                        SessionHistoryCard(session)
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionHistoryCard(session: JapSessionEntity) {
    val tokens = LocalNaamTokens.current
    val (bg, fg, label, icon) = when (session.status) {
        SessionStatus.COMPLETED -> Quad(SageCompletedSoft, SageCompleted, "Completed", Icons.Outlined.CheckCircle)
        SessionStatus.MISSED -> Quad(MutedRoseMissedSoft, MutedRoseMissed, "Missed", Icons.Outlined.WarningAmber)
        else -> Quad(WarmAmberPendingSoft, WarmAmberPending, "Pending", Icons.Outlined.HourglassTop)
    }
    val completedTime = session.completedTimeMillis?.let {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(it))
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = tokens.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, tokens.hairline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ClockHourHelper.formatHourWindow(session.hourOfDay),
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary,
                )
                Text(
                    text = if (completedTime != null) {
                        "${session.mantraText} · Finished $completedTime"
                    } else {
                        "${session.mantraText} · ${session.count} / ${session.targetCount}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textMuted,
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = bg,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = fg,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "${session.count}/${session.targetCount}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = fg,
                    )
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

@Composable
fun AllowedAppsScreen(
    uiState: NaamUiState,
    viewModel: NaamJapperViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val tokens = LocalNaamTokens.current
    var query by remember { mutableStateOf("") }
    val allowed = uiState.preferences.allowedPackages

    val filtered = remember(uiState.installedApps, query) {
        if (query.isBlank()) uiState.installedApps
        else uiState.installedApps.filter {
            it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "Allowed Applications",
            subtitle = "Emergency dialer & incoming calls are always allowed",
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search installed apps") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = tokens.textMuted,
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.ringActive,
                    unfocusedBorderColor = tokens.hairline,
                    focusedContainerColor = tokens.surface,
                    unfocusedContainerColor = tokens.surface,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(filtered, key = { it.packageName }) { app ->
                val isAllowed = allowed.contains(app.packageName)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (app.isWhatsApp) WhatsAppSoftContainer.copy(alpha = 0.85f) else tokens.surface.copy(alpha = 0.94f),
                    border = BorderStroke(
                        1.dp,
                        if (app.isWhatsApp) WhatsAppSoftGreen.copy(alpha = 0.35f) else tokens.hairline,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = if (app.isWhatsApp) "${app.label} (Pinned)" else app.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.textPrimary,
                            )
                            Text(
                                text = app.packageName,
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textMuted,
                            )
                        }
                        Switch(
                            checked = isAllowed,
                            onCheckedChange = { checked ->
                                viewModel.setPackageAllowed(app.packageName, checked)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = tokens.surface,
                                checkedTrackColor = if (app.isWhatsApp) WhatsAppSoftGreen else tokens.buttonColor,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EnforcementGuideScreen(
    uiState: NaamUiState,
    viewModel: NaamJapperViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val tokens = LocalNaamTokens.current
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val status = uiState.enforcementStatus
    val adbCommand = remember(context) { LockTaskHelper.dpmCommandForProvisioning(context) }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "Focus & Lock Setup",
            subtitle = "Transparent, Android-supported enforcement tiers",
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                SectionCard(title = "Current System Status") {
                    StatusCheckRow("Notifications", status.hasNotifications) {
                        LockTaskHelper.openNotificationSettings(context)
                    }
                    StatusCheckRow("Exact Hourly Alarms", status.canScheduleExactAlarms) {
                        LockTaskHelper.openExactAlarmSettings(context)
                    }
                    StatusCheckRow("Battery Unrestricted", status.ignoringBatteryOptimizations) {
                        LockTaskHelper.openBatteryOptimizationSettings(context)
                    }
                    StatusCheckRow("Usage Access", status.hasUsageAccess) {
                        LockTaskHelper.openUsageAccessSettings(context)
                    }
                    StatusCheckRow("Device Owner (Lock Task)", status.isDeviceOwner) {
                        viewModel.refreshSystemState()
                    }
                }

                SectionCard(title = "Important Android Honesty Note") {
                    Text(
                        text = "A standard Android APK cannot silently block all other apps after a reboot. Full app-blocking requires Android's official Device Owner Lock Task Mode, which you provision once via ADB on a fresh/account-free device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textMuted,
                    )
                    Text(
                        text = "Without Device Owner, NaamJapper runs in Gentle Reminder Mode with exact clock-hour notifications, boot persistence, and persistent local progress.",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textMuted,
                    )
                }

                SectionCard(title = "Device Owner Provisioning Command") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = tokens.background,
                        border = BorderStroke(1.dp, tokens.hairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = adbCommand,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = tokens.textPrimary,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                clipboard.setText(AnnotatedString(adbCommand))
                                viewModel.showMessage("ADB command copied")
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.buttonColor,
                                contentColor = tokens.surface,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Command")
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.refreshSystemState()
                                viewModel.showMessage("System status refreshed")
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, tokens.hairline),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("Recheck")
                        }
                    }
                }

                SectionCard(title = "Safety Guarantee") {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(SageCompletedSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = SageCompleted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = "Incoming phone calls, emergency dialing, system status info, and your allowlisted WhatsApp package are explicitly permitted in the Lock Task allowlist so safety and urgent communication are never blocked.",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textMuted,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StatusCheckRow(
    label: String,
    enabled: Boolean,
    onAction: () -> Unit,
) {
    val tokens = LocalNaamTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = tokens.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Surface(
            onClick = onAction,
            shape = RoundedCornerShape(50),
            color = if (enabled) SageCompletedSoft else WarmAmberPendingSoft,
        ) {
            Text(
                text = if (enabled) "Active" else "Configure",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (enabled) SageCompleted else WarmAmberPending,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            )
        }
    }
}
