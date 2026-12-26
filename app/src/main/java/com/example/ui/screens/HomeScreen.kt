package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.IslandAlertEntity
import com.example.data.local.ShortcutEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.IconCatalog
import com.example.ui.model.BatterySnapshot
import com.example.ui.model.IslandMorphState
import com.example.ui.model.IslandStylePrefs
import com.example.ui.model.LiveActivityState
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SapphirePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.formatSeconds
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    morphState: IslandMorphState,
    stylePrefs: IslandStylePrefs,
    battery: BatterySnapshot,
    torchEnabled: Boolean,
    liveActivity: LiveActivityState,
    pinnedShortcuts: List<ShortcutEntity>,
    alerts: List<IslandAlertEntity>,
    onSelectMorphState: (IslandMorphState) -> Unit,
    onToggleTimer: () -> Unit,
    onToggleFocus: () -> Unit,
    onToggleAudio: () -> Unit,
    onSendQuickTestAlert: () -> Unit,
    onToggleGlobalOnlyIsland: () -> Unit,
    onLaunchShortcut: (ShortcutEntity) -> Unit,
    onNavigateAlerts: () -> Unit,
    onNavigateShortcuts: () -> Unit,
    contentPadding: PaddingValues
) {
    val unreadCount = alerts.count { !it.isRead }
    val (accentA, accentB) = IconCatalog.resolvePresetColors(stylePrefs.themePreset)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_island_backdrop_1798239423053)
    } else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary
                    )
                    Text(
                        text = if (stylePrefs.onlyInIslandGlobal) {
                            stringResource(R.string.brand_subtitle)
                        } else {
                            stringResource(R.string.brand_subtitle_system)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (stylePrefs.onlyInIslandGlobal) EmeraldPulse else TextSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (stylePrefs.onlyInIslandGlobal) {
                        EmeraldPulse.copy(alpha = 0.14f)
                    } else {
                        SapphirePrimary.copy(alpha = 0.16f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (stylePrefs.onlyInIslandGlobal) EmeraldPulse.copy(alpha = 0.35f)
                        else SapphirePrimary.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onToggleGlobalOnlyIsland() }
                        .testTag("home_privacy_toggle_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (stylePrefs.onlyInIslandGlobal) Icons.Rounded.NotificationsOff else Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = if (stylePrefs.onlyInIslandGlobal) EmeraldPulse else SapphirePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (stylePrefs.onlyInIslandGlobal) "Solo isla" else "Mixto",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (stylePrefs.onlyInIslandGlobal) EmeraldPulse else SapphirePrimary
                        )
                    }
                }
            }
        }

        // Hero Interactive Stage with Silk Glass Wallpaper
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                borderColor = accentA.copy(alpha = 0.28f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9.2f)
                ) {
                    AsyncImage(
                        model = R.drawable.img_island_backdrop_1798239423053,
                        contentDescription = stringResource(R.string.backdrop_cd),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianBlack.copy(alpha = 0.65f),
                                        ObsidianBlack.copy(alpha = 0.25f),
                                        ObsidianBlack.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.Black.copy(alpha = 0.55f),
                                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.16f))
                            ) {
                                Text(
                                    text = "ESTILO ${stylePrefs.themePreset.label.uppercase(LocalLocale.current.platformLocale)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentB,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Text(
                                text = "Toca la cápsula arriba",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Control fluido de la isla",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IslandMorphState.entries.forEach { state ->
                                    val selected = morphState == state
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (selected) accentA else Color.Black.copy(alpha = 0.58f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) accentA else Color.White.copy(alpha = 0.18f)
                                        ),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable { onSelectMorphState(state) }
                                            .testTag("morph_chip_${state.name.lowercase(Locale.ROOT)}")
                                    ) {
                                        Text(
                                            text = state.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) ObsidianBlack else TextPrimary,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Real Telemetry Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TelemetryPill(
                    modifier = Modifier.weight(1f),
                    icon = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    accent = if (battery.isCharging) EmeraldPulse else SapphirePrimary,
                    label = if (battery.isCharging) "Cargando" else "Batería",
                    value = "${battery.percent}%"
                )
                TelemetryPill(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Shield,
                    accent = accentA,
                    label = "En bóveda",
                    value = "$unreadCount",
                    onClick = onNavigateAlerts
                )
                TelemetryPill(
                    modifier = Modifier.weight(1f),
                    icon = if (torchEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    accent = AmberGlow,
                    label = "Linterna",
                    value = if (torchEnabled) "ON" else "OFF"
                )
            }
        }

        // Live Activities Actions
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Actividades en vivo",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActivityActionTile(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("live_timer_button"),
                            title = if (liveActivity.isTimerRunning) formatSeconds(liveActivity.timerRemainingSeconds) else "Temporizador",
                            subtitle = if (liveActivity.isTimerRunning) "En marcha" else "5 min en isla",
                            icon = Icons.Rounded.Timer,
                            accent = AmberGlow,
                            active = liveActivity.isTimerRunning,
                            onClick = onToggleTimer
                        )
                        ActivityActionTile(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("live_focus_button"),
                            title = if (liveActivity.isFocusRunning) formatSeconds(liveActivity.focusRemainingSeconds) else "Enfoque",
                            subtitle = if (liveActivity.isFocusRunning) "Solo isla" else "25 min limpio",
                            icon = Icons.Rounded.DoNotDisturbOn,
                            accent = EmeraldPulse,
                            active = liveActivity.isFocusRunning,
                            onClick = onToggleFocus
                        )
                        ActivityActionTile(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("live_audio_button"),
                            title = if (liveActivity.isAudioPlaying) "Sonando" else "Audio",
                            subtitle = if (liveActivity.isAudioPlaying) "Onda activa" else "Ecualizador",
                            icon = Icons.Rounded.GraphicEq,
                            accent = accentB,
                            active = liveActivity.isAudioPlaying,
                            onClick = onToggleAudio
                        )
                    }
                    Button(
                        onClick = onSendQuickTestAlert,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("home_send_test_alert_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentA,
                            contentColor = ObsidianBlack
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Probar alerta en la isla",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Pinned Quick Shortcuts Dock
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Accesos directos fijados",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    TextButton(
                        onClick = onNavigateShortcuts,
                        modifier = Modifier.testTag("home_edit_shortcuts_button")
                    ) {
                        Text("Personalizar", color = accentA)
                    }
                }

                val rows = pinnedShortcuts.take(8).chunked(4)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { shortcut ->
                                val sColor = IconCatalog.resolveColor(shortcut.colorKey)
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = ripple(color = sColor.copy(alpha = 0.35f))
                                        ) { onLaunchShortcut(shortcut) }
                                        .testTag("home_shortcut_${shortcut.id}"),
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, sColor.copy(alpha = 0.22f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(sColor.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = IconCatalog.resolveIcon(shortcut.iconName),
                                                contentDescription = shortcut.label,
                                                tint = sColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            text = shortcut.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            repeat(4 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Recent Vault Alerts Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recientes en la isla",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                FilledTonalButton(
                    onClick = onNavigateAlerts,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.testTag("home_view_all_alerts_button")
                ) {
                    Text("Ver todas ($unreadCount)")
                }
            }
        }

        items(alerts.take(3), key = { it.id }) { alert ->
            val aColor = IconCatalog.resolveColor(alert.colorKey)
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateAlerts() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(aColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = IconCatalog.resolveIcon(alert.iconName),
                            contentDescription = null,
                            tint = aColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = alert.sourceApp,
                                style = MaterialTheme.typography.labelMedium,
                                color = aColor
                            )
                            if (!alert.isRead) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(aColor)
                                )
                            }
                        }
                        Text(
                            text = alert.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = alert.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = formatTimestamp(alert.timestampMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val baseMod = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
    } else modifier

    GlassCard(
        modifier = baseMod,
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = TextPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ActivityActionTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (active) accent.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.05f))
            .border(
                width = 1.dp,
                color = if (active) accent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accent,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun formatTimestamp(timestampMs: Long): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestampMs))
}
