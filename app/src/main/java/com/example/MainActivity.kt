package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.system.NotificationHelper
import com.example.ui.AppTab
import com.example.ui.NaamJapperViewModel
import com.example.ui.SubScreen
import com.example.ui.components.DevotionalBackground
import com.example.ui.screens.AllowedAppsScreen
import com.example.ui.screens.EnforcementGuideScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SadhanaScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.ThemesScreen
import com.example.ui.theme.LocalNaamTokens
import com.example.ui.theme.NaamJapperTheme

class MainActivity : ComponentActivity() {

    private val viewModel: NaamJapperViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannel(this)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
            val subScreen by viewModel.subScreen.collectAsStateWithLifecycle()

            val notifLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
            ) {
                viewModel.refreshSystemState()
            }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !uiState.enforcementStatus.hasNotifications
                ) {
                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            val prefs = uiState.preferences
            NaamJapperTheme(
                themeId = prefs.themeId,
                fontStyleId = prefs.fontStyleId,
                customBgHex = prefs.customBgColorHex,
                customRingHex = prefs.customRingColorHex,
                customButtonHex = prefs.customButtonColorHex,
            ) {
                NaamJapperRoot(
                    uiState = uiState,
                    currentTab = currentTab,
                    subScreen = subScreen,
                    viewModel = viewModel,
                    onTapCount = { viewModel.onJapTap(this@MainActivity) },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.ensureSessionAndSchedule()
        viewModel.syncLockTaskState(this)
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

private val Destinations = listOf(
    NavDestination(AppTab.SADHANA, R.string.nav_sadhana, Icons.Filled.Spa, Icons.Outlined.Spa, "nav_sadhana"),
    NavDestination(AppTab.STATS, R.string.nav_stats, Icons.Filled.BarChart, Icons.Outlined.BarChart, "nav_stats"),
    NavDestination(AppTab.THEMES, R.string.nav_themes, Icons.Filled.Palette, Icons.Outlined.Palette, "nav_themes"),
    NavDestination(AppTab.SETTINGS, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings"),
)

@Composable
private fun NaamJapperRoot(
    uiState: com.example.ui.NaamUiState,
    currentTab: AppTab,
    subScreen: SubScreen,
    viewModel: NaamJapperViewModel,
    onTapCount: () -> Unit,
) {
    val tokens = LocalNaamTokens.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    DevotionalBackground(customWallpaperUri = uiState.preferences.customWallpaperUri) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail && subScreen == SubScreen.NONE) {
                        NavigationBar(
                            containerColor = tokens.surface.copy(alpha = 0.94f),
                            tonalElevation = 0.dp,
                        ) {
                            Destinations.forEach { dest ->
                                val selected = currentTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = tokens.textPrimary,
                                        selectedTextColor = tokens.textPrimary,
                                        unselectedIconColor = tokens.textMuted,
                                        unselectedTextColor = tokens.textMuted,
                                        indicatorColor = tokens.ringTrack.copy(alpha = 0.85f),
                                    ),
                                    modifier = Modifier.testTag(dest.tag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail && subScreen == SubScreen.NONE) {
                        NavigationRail(
                            containerColor = tokens.surface.copy(alpha = 0.9f),
                            modifier = Modifier.windowInsetsPadding(WindowInsets(0.dp)),
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            Destinations.forEach { dest ->
                                val selected = currentTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = tokens.textPrimary,
                                        selectedTextColor = tokens.textPrimary,
                                        unselectedIconColor = tokens.textMuted,
                                        unselectedTextColor = tokens.textMuted,
                                        indicatorColor = tokens.ringTrack.copy(alpha = 0.85f),
                                    ),
                                    modifier = Modifier.testTag(dest.tag),
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        Crossfade(
                            targetState = subScreen to currentTab,
                            label = "screen_crossfade",
                        ) { (activeSub, activeTab) ->
                            when (activeSub) {
                                SubScreen.HISTORY -> HistoryScreen(
                                    uiState = uiState,
                                    onBack = { viewModel.closeSubScreen() },
                                )
                                SubScreen.ALLOWED_APPS -> AllowedAppsScreen(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    onBack = { viewModel.closeSubScreen() },
                                )
                                SubScreen.ENFORCEMENT_GUIDE -> EnforcementGuideScreen(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    onBack = { viewModel.closeSubScreen() },
                                )
                                SubScreen.NONE -> when (activeTab) {
                                    AppTab.SADHANA -> SadhanaScreen(
                                        uiState = uiState,
                                        onTapCount = onTapCount,
                                        onUndo = { viewModel.onUndoTap() },
                                        onOpenThemes = { viewModel.selectTab(AppTab.THEMES) },
                                        onOpenStats = { viewModel.selectTab(AppTab.STATS) },
                                        onOpenEnforcementGuide = { viewModel.openSubScreen(SubScreen.ENFORCEMENT_GUIDE) },
                                        onShowMessage = { viewModel.showMessage(it) },
                                    )
                                    AppTab.STATS -> StatsScreen(
                                        uiState = uiState,
                                        onOpenHistory = { viewModel.openSubScreen(SubScreen.HISTORY) },
                                    )
                                    AppTab.THEMES -> ThemesScreen(
                                        uiState = uiState,
                                        viewModel = viewModel,
                                    )
                                    AppTab.SETTINGS -> SettingsScreen(
                                        uiState = uiState,
                                        viewModel = viewModel,
                                        onOpenAllowedApps = { viewModel.openSubScreen(SubScreen.ALLOWED_APPS) },
                                        onOpenEnforcementGuide = { viewModel.openSubScreen(SubScreen.ENFORCEMENT_GUIDE) },
                                        onOpenThemes = { viewModel.selectTab(AppTab.THEMES) },
                                        onOpenHistory = { viewModel.openSubScreen(SubScreen.HISTORY) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
