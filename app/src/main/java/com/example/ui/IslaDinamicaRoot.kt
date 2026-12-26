package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.DynamicIslandOverlay
import com.example.ui.components.IconCatalog
import com.example.ui.components.ObsidianAmbientBackdrop
import com.example.ui.model.AlertCategory
import com.example.ui.model.AppDestination
import com.example.ui.model.IslandMorphState
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ShortcutsScreen
import com.example.ui.screens.StyleScreen
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.IslandViewModel

private data class PendingAlertPayload(
    val sourceApp: String,
    val title: String,
    val message: String,
    val category: AlertCategory
)

@Composable
fun IslaDinamicaRoot(viewModel: IslandViewModel) {
    val context = LocalContext.current
    val shortcuts by viewModel.shortcuts.collectAsStateWithLifecycle()
    val rules by viewModel.rules.collectAsStateWithLifecycle()
    val alerts by viewModel.alerts.collectAsStateWithLifecycle()
    val stylePrefs by viewModel.stylePrefs.collectAsStateWithLifecycle()
    val battery by viewModel.battery.collectAsStateWithLifecycle()
    val torchEnabled by viewModel.torchEnabled.collectAsStateWithLifecycle()
    val morphState by viewModel.morphState.collectAsStateWithLifecycle()
    val bannerAlert by viewModel.activeBannerAlert.collectAsStateWithLifecycle()
    val liveActivity by viewModel.liveActivity.collectAsStateWithLifecycle()
    val clockText by viewModel.clockText.collectAsStateWithLifecycle()

    var currentDestination by remember { mutableStateOf(AppDestination.HOME) }
    var pendingSystemAlert by remember { mutableStateOf<PendingAlertPayload?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        pendingSystemAlert?.let { pending ->
            viewModel.sendAlertThroughRules(
                sourceApp = pending.sourceApp,
                title = pending.title,
                message = pending.message,
                category = pending.category
            )
            pendingSystemAlert = null
        }
    }

    LaunchedEffect(Unit) {
        viewModel.feedback.collect { event ->
            snackbarHostState.showSnackbar(event.message)
        }
    }

    BackHandler(enabled = currentDestination != AppDestination.HOME) {
        currentDestination = AppDestination.HOME
    }

    val unreadCount = alerts.count { !it.isRead }
    val pinnedShortcuts = remember(shortcuts) { shortcuts.filter { it.isPinned } }
    val (accentA, accentB) = IconCatalog.resolvePresetColors(stylePrefs.themePreset)

    val triggerAlert: (String, String, String, AlertCategory, Boolean) -> Unit =
        { app, title, msg, cat, needsSystemPerm ->
            if (needsSystemPerm && !stylePrefs.onlyInIslandGlobal &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !viewModel.hasNotificationPermission()
            ) {
                pendingSystemAlert = PendingAlertPayload(app, title, msg, cat)
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.sendAlertThroughRules(app, title, msg, cat)
            }
        }

    ObsidianAmbientBackdrop(glowPrimary = accentA, glowSecondary = accentB) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedLayout = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!isExpandedLayout) {
                        NavigationBar(
                            containerColor = ObsidianSurface.copy(alpha = 0.94f),
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 0.dp
                        ) {
                            AppDestination.entries.forEach { dest ->
                                val selected = currentDestination == dest
                                val icon = destinationIcon(dest, selected)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentDestination = dest },
                                    modifier = Modifier.testTag("nav_${dest.name.lowercase()}"),
                                    icon = {
                                        if (dest == AppDestination.ALERTS && unreadCount > 0) {
                                            BadgedBox(
                                                badge = { Badge { Text("$unreadCount") } }
                                            ) {
                                                Icon(icon, contentDescription = dest.label)
                                            }
                                        } else {
                                            Icon(icon, contentDescription = dest.label)
                                        }
                                    },
                                    label = { Text(dest.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = accentA,
                                        selectedTextColor = TextPrimary,
                                        indicatorColor = accentA.copy(alpha = 0.16f),
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize()) {
                    if (isExpandedLayout) {
                        NavigationRail(
                            containerColor = ObsidianSurface.copy(alpha = 0.9f),
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                            Spacer(modifier = Modifier.weight(0.2f))
                            AppDestination.entries.forEach { dest ->
                                val selected = currentDestination == dest
                                val icon = destinationIcon(dest, selected)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentDestination = dest },
                                    modifier = Modifier.testTag("rail_${dest.name.lowercase()}"),
                                    icon = {
                                        if (dest == AppDestination.ALERTS && unreadCount > 0) {
                                            BadgedBox(badge = { Badge { Text("$unreadCount") } }) {
                                                Icon(icon, contentDescription = dest.label)
                                            }
                                        } else {
                                            Icon(icon, contentDescription = dest.label)
                                        }
                                    },
                                    label = { Text(dest.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = accentA,
                                        selectedTextColor = TextPrimary,
                                        indicatorColor = accentA.copy(alpha = 0.16f),
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentTopReserve = (stylePrefs.heightDp + stylePrefs.topOffsetDp + 14f).dp
                        val screenPadding = PaddingValues(
                            top = innerPadding.calculateTopPadding() + contentTopReserve,
                            bottom = innerPadding.calculateBottomPadding()
                        )

                        when (currentDestination) {
                            AppDestination.HOME -> HomeScreen(
                                morphState = morphState,
                                stylePrefs = stylePrefs,
                                battery = battery,
                                torchEnabled = torchEnabled,
                                liveActivity = liveActivity,
                                pinnedShortcuts = pinnedShortcuts,
                                alerts = alerts,
                                onSelectMorphState = viewModel::setMorphState,
                                onToggleTimer = viewModel::toggleTimer,
                                onToggleFocus = { viewModel.toggleFocusSession() },
                                onToggleAudio = viewModel::toggleAudioDemo,
                                onSendQuickTestAlert = {
                                    triggerAlert(
                                        "WhatsApp",
                                        "Mensaje nuevo",
                                        "Hola, esto se mostró solamente en tu Isla Dinámica.",
                                        AlertCategory.MESSAGES,
                                        false
                                    )
                                },
                                onToggleGlobalOnlyIsland = {
                                    viewModel.updateStyle { it.copy(onlyInIslandGlobal = !it.onlyInIslandGlobal) }
                                },
                                onLaunchShortcut = { viewModel.executeShortcut(context, it) },
                                onNavigateAlerts = { currentDestination = AppDestination.ALERTS },
                                onNavigateShortcuts = { currentDestination = AppDestination.SHORTCUTS },
                                contentPadding = screenPadding
                            )
                            AppDestination.ALERTS -> AlertsScreen(
                                onlyInIslandGlobal = stylePrefs.onlyInIslandGlobal,
                                alerts = alerts,
                                rules = rules,
                                onToggleGlobalOnlyIsland = { enabled ->
                                    viewModel.updateStyle { it.copy(onlyInIslandGlobal = enabled) }
                                },
                                onOpenAndroidNotifications = { viewModel.openAndroidNotifications(context) },
                                onOpenDndSettings = { viewModel.openDndSettings(context) },
                                onMarkAlertRead = viewModel::markAlertRead,
                                onMarkAllRead = viewModel::markAllAlertsRead,
                                onDismissAlert = viewModel::dismissAlert,
                                onClearRead = viewModel::clearReadAlerts,
                                onSendTestAlert = triggerAlert,
                                onSetRuleMode = viewModel::setRuleMode,
                                onAddRule = viewModel::addCustomRule,
                                onDeleteRule = viewModel::deleteRule,
                                contentPadding = screenPadding
                            )
                            AppDestination.SHORTCUTS -> ShortcutsScreen(
                                shortcuts = shortcuts,
                                onSaveShortcut = viewModel::saveShortcut,
                                onTogglePinned = viewModel::toggleShortcutPinned,
                                onMoveShortcut = viewModel::moveShortcut,
                                onDeleteShortcut = viewModel::deleteShortcut,
                                onLaunchShortcut = { viewModel.executeShortcut(context, it) },
                                contentPadding = screenPadding
                            )
                            AppDestination.STYLE -> StyleScreen(
                                stylePrefs = stylePrefs,
                                onUpdateStyle = viewModel::updateStyle,
                                onResetStyle = viewModel::resetStyle,
                                contentPadding = screenPadding
                            )
                        }

                        // Persistent Floating Dynamic Island right below the top safe area
                        DynamicIslandOverlay(
                            morphState = morphState,
                            stylePrefs = stylePrefs,
                            clockText = clockText,
                            battery = battery,
                            liveActivity = liveActivity,
                            unreadCount = unreadCount,
                            bannerAlert = bannerAlert ?: alerts.firstOrNull { !it.isRead } ?: alerts.firstOrNull(),
                            pinnedShortcuts = pinnedShortcuts,
                            onIslandTap = viewModel::toggleIslandTap,
                            onCollapse = viewModel::collapseIsland,
                            onToggleTimer = viewModel::toggleTimer,
                            onAddTimerMinute = viewModel::addTimerMinute,
                            onToggleFocus = { viewModel.toggleFocusSession() },
                            onToggleAudio = viewModel::toggleAudioDemo,
                            onMarkAlertRead = viewModel::markAlertRead,
                            onDismissAlert = viewModel::dismissAlert,
                            onLaunchShortcut = { shortcut ->
                                viewModel.executeShortcut(context, shortcut)
                                if (morphState == IslandMorphState.EXPANDED) {
                                    viewModel.collapseIsland()
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = innerPadding.calculateTopPadding())
                                .zIndex(10f)
                        )
                    }
                }
            }
        }
    }
}

private fun destinationIcon(dest: AppDestination, selected: Boolean) = when (dest) {
    AppDestination.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    AppDestination.ALERTS -> if (selected) Icons.Rounded.Notifications else Icons.Outlined.Notifications
    AppDestination.SHORTCUTS -> if (selected) Icons.Rounded.Bolt else Icons.Outlined.Bolt
    AppDestination.STYLE -> if (selected) Icons.Rounded.Tune else Icons.Outlined.Tune
}
