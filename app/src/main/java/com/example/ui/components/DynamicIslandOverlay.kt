package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.IslandAlertEntity
import com.example.data.local.ShortcutEntity
import com.example.ui.model.AnimationPreset
import com.example.ui.model.BatterySnapshot
import com.example.ui.model.IslandMorphState
import com.example.ui.model.IslandStylePrefs
import com.example.ui.model.LiveActivityState
import com.example.ui.model.LiveActivityType
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.formatSeconds
import kotlin.math.sin

@Composable
fun DynamicIslandOverlay(
    morphState: IslandMorphState,
    stylePrefs: IslandStylePrefs,
    clockText: String,
    battery: BatterySnapshot,
    liveActivity: LiveActivityState,
    unreadCount: Int,
    bannerAlert: IslandAlertEntity?,
    pinnedShortcuts: List<ShortcutEntity>,
    onIslandTap: () -> Unit,
    onCollapse: () -> Unit,
    onToggleTimer: () -> Unit,
    onAddTimerMinute: () -> Unit,
    onToggleFocus: () -> Unit,
    onToggleAudio: () -> Unit,
    onMarkAlertRead: (Int) -> Unit,
    onDismissAlert: (Int) -> Unit,
    onLaunchShortcut: (ShortcutEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val (accentA, accentB) = IconCatalog.resolvePresetColors(stylePrefs.themePreset)
    val pillFill = IconCatalog.resolvePillFill(stylePrefs.themePreset)

    val springSpecDp = when (stylePrefs.animationPreset) {
        AnimationPreset.SPRING -> spring<androidx.compose.ui.unit.Dp>(
            dampingRatio = 0.68f,
            stiffness = 360f
        )
        AnimationPreset.SMOOTH -> tween(durationMillis = 300)
        AnimationPreset.SNAPPY -> spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 650f
        )
    }

    val targetWidth = when (morphState) {
        IslandMorphState.IDLE -> stylePrefs.widthDp.dp
        IslandMorphState.COMPACT_SPLIT -> (stylePrefs.widthDp + 86f).coerceIn(210f, 310f).dp
        IslandMorphState.NOTIFICATION -> 348.dp
        IslandMorphState.EXPANDED -> 364.dp
    }

    val targetHeight = when (morphState) {
        IslandMorphState.IDLE -> stylePrefs.heightDp.dp
        IslandMorphState.COMPACT_SPLIT -> (stylePrefs.heightDp + 4f).coerceIn(38f, 52f).dp
        IslandMorphState.NOTIFICATION -> 96.dp
        IslandMorphState.EXPANDED -> 276.dp
    }

    val targetRadius = when (morphState) {
        IslandMorphState.IDLE, IslandMorphState.COMPACT_SPLIT -> stylePrefs.cornerRadiusDp.dp
        IslandMorphState.NOTIFICATION -> 30.dp
        IslandMorphState.EXPANDED -> 38.dp
    }

    val animatedWidth by animateDpAsState(targetWidth, animationSpec = springSpecDp, label = "island_w")
    val animatedHeight by animateDpAsState(targetHeight, animationSpec = springSpecDp, label = "island_h")
    val animatedRadius by animateDpAsState(targetRadius, animationSpec = springSpecDp, label = "island_r")

    val infiniteTransition = rememberInfiniteTransition(label = "island_glow")
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glow_phase"
    )
    val glowAlpha = if (stylePrefs.ambientGlow) {
        val base = when (morphState) {
            IslandMorphState.IDLE -> 0.42f
            IslandMorphState.COMPACT_SPLIT -> 0.65f
            IslandMorphState.NOTIFICATION -> 0.90f
            IslandMorphState.EXPANDED -> 0.78f
        }
        base + (sin(pulsePhase) * 0.14f)
    } else 0.16f

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            accentA.copy(alpha = glowAlpha.coerceIn(0f, 1f)),
            Color.White.copy(alpha = if (stylePrefs.ambientGlow) 0.22f else 0.12f),
            accentB.copy(alpha = (glowAlpha * 0.85f).coerceIn(0f, 1f))
        )
    )

    val cdText = stringResource(R.string.island_cd)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = stylePrefs.topOffsetDp.dp, start = 12.dp, end = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .width(animatedWidth)
                .height(animatedHeight)
                .shadow(
                    elevation = if (morphState == IslandMorphState.EXPANDED) 24.dp else 14.dp,
                    shape = RoundedCornerShape(animatedRadius),
                    ambientColor = accentA.copy(alpha = if (stylePrefs.ambientGlow) 0.45f else 0.1f),
                    spotColor = accentB.copy(alpha = if (stylePrefs.ambientGlow) 0.40f else 0.1f)
                )
                .clip(RoundedCornerShape(animatedRadius))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            pillFill.copy(alpha = 0.98f),
                            pillFill.copy(alpha = 0.94f)
                        )
                    )
                )
                .border(
                    width = if (morphState == IslandMorphState.IDLE) 1.dp else 1.25.dp,
                    brush = borderBrush,
                    shape = RoundedCornerShape(animatedRadius)
                )
                .semantics { contentDescription = cdText }
                .testTag("dynamic_island_capsule")
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = accentA.copy(alpha = 0.25f))
                ) {
                    if (stylePrefs.hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onIslandTap()
                }
        ) {
            AnimatedContent(
                targetState = morphState,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(140))
                },
                label = "island_content"
            ) { state ->
                when (state) {
                    IslandMorphState.IDLE -> IdleIslandContent(
                        clockText = clockText,
                        battery = battery,
                        unreadCount = unreadCount,
                        stylePrefs = stylePrefs,
                        accentA = accentA
                    )
                    IslandMorphState.COMPACT_SPLIT -> CompactIslandContent(
                        liveActivity = liveActivity,
                        battery = battery,
                        unreadCount = unreadCount,
                        accentA = accentA,
                        accentB = accentB,
                        pulsePhase = pulsePhase
                    )
                    IslandMorphState.NOTIFICATION -> NotificationIslandContent(
                        alert = bannerAlert,
                        accentA = accentA,
                        onMarkRead = { id -> onMarkAlertRead(id) },
                        onDismiss = { id -> onDismissAlert(id) }
                    )
                    IslandMorphState.EXPANDED -> ExpandedIslandContent(
                        clockText = clockText,
                        battery = battery,
                        liveActivity = liveActivity,
                        bannerAlert = bannerAlert,
                        unreadCount = unreadCount,
                        onlyInIsland = stylePrefs.onlyInIslandGlobal,
                        pinnedShortcuts = pinnedShortcuts,
                        accentA = accentA,
                        accentB = accentB,
                        pulsePhase = pulsePhase,
                        onCollapse = onCollapse,
                        onToggleTimer = onToggleTimer,
                        onAddTimerMinute = onAddTimerMinute,
                        onToggleFocus = onToggleFocus,
                        onToggleAudio = onToggleAudio,
                        onMarkAlertRead = onMarkAlertRead,
                        onLaunchShortcut = onLaunchShortcut
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraLensDot(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF28375A),
                        Color(0xFF0A0D16),
                        Color(0xFF020204)
                    ),
                    center = Offset(3f, 3f),
                    radius = 16f
                )
            )
            .border(0.75.dp, Color.White.copy(alpha = 0.14f), CircleShape)
    )
}

@Composable
private fun EqualizerBars(
    colorA: Color,
    colorB: Color,
    phase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = 22.dp, height = 16.dp)) {
        val barCount = 4
        val barWidth = 3.dp.toPx()
        val gap = (size.width - barCount * barWidth) / (barCount - 1)
        for (i in 0 until barCount) {
            val wave = (sin(phase * 2.2f + i * 1.15f) + 1f) * 0.5f
            val h = size.height * (0.28f + wave * 0.72f)
            val x = i * (barWidth + gap)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(colorA, colorB)),
                topLeft = Offset(x, (size.height - h) / 2f),
                size = androidx.compose.ui.geometry.Size(barWidth, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
private fun IdleIslandContent(
    clockText: String,
    battery: BatterySnapshot,
    unreadCount: Int,
    stylePrefs: IslandStylePrefs,
    accentA: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CameraLensDot()
            if (stylePrefs.showClockInIdle) {
                Text(
                    text = clockText,
                    color = TextPrimary,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentA)
                )
            } else if (stylePrefs.onlyInIslandGlobal) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(EmeraldPulse)
                )
            }
            if (stylePrefs.showBatteryInIdle) {
                Text(
                    text = "${battery.percent}%",
                    color = if (battery.isCharging) EmeraldPulse else TextSecondary,
                    fontFamily = JetBrainsMono,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun CompactIslandContent(
    liveActivity: LiveActivityState,
    battery: BatterySnapshot,
    unreadCount: Int,
    accentA: Color,
    accentB: Color,
    pulsePhase: Float
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (liveActivity.activeType) {
                LiveActivityType.TIMER -> {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = AmberGlow,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = formatSeconds(liveActivity.timerRemainingSeconds),
                        color = AmberGlow,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
                LiveActivityType.FOCUS -> {
                    Icon(
                        imageVector = Icons.Rounded.DoNotDisturbOn,
                        contentDescription = null,
                        tint = EmeraldPulse,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = formatSeconds(liveActivity.focusRemainingSeconds),
                        color = EmeraldPulse,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
                LiveActivityType.AUDIO -> {
                    EqualizerBars(colorA = accentA, colorB = accentB, phase = pulsePhase)
                    Text(
                        text = liveActivity.audioTitle,
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 110.dp)
                    )
                }
                LiveActivityType.NONE -> {
                    CameraLensDot()
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = EmeraldPulse,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Solo isla",
                        color = TextPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (unreadCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = accentA.copy(alpha = 0.24f)
                ) {
                    Text(
                        text = "$unreadCount",
                        color = accentA,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Icon(
                imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                contentDescription = null,
                tint = if (battery.isCharging) EmeraldPulse else TextSecondary,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun NotificationIslandContent(
    alert: IslandAlertEntity?,
    accentA: Color,
    onMarkRead: (Int) -> Unit,
    onDismiss: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val color = alert?.let { IconCatalog.resolveColor(it.colorKey) } ?: accentA
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.18f))
                .border(1.dp, color.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = IconCatalog.resolveIcon(alert?.iconName ?: "bell"),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = alert?.sourceApp ?: "Isla Dinámica",
                    color = color,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Rounded.NotificationsOff,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = alert?.title ?: "Sin alertas nuevas",
                color = TextPrimary,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = alert?.message ?: "Tu bóveda está al día.",
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (alert != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(
                    onClick = { onMarkRead(alert.id) },
                    modifier = Modifier.testTag("island_mark_read_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.action_mark_read),
                        tint = EmeraldPulse,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = { onDismiss(alert.id) },
                    modifier = Modifier.testTag("island_dismiss_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_dismiss),
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpandedIslandContent(
    clockText: String,
    battery: BatterySnapshot,
    liveActivity: LiveActivityState,
    bannerAlert: IslandAlertEntity?,
    unreadCount: Int,
    onlyInIsland: Boolean,
    pinnedShortcuts: List<ShortcutEntity>,
    accentA: Color,
    accentB: Color,
    pulsePhase: Float,
    onCollapse: () -> Unit,
    onToggleTimer: () -> Unit,
    onAddTimerMinute: () -> Unit,
    onToggleFocus: () -> Unit,
    onToggleAudio: () -> Unit,
    onMarkAlertRead: (Int) -> Unit,
    onLaunchShortcut: (ShortcutEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top header inside expanded island
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CameraLensDot()
                Text(
                    text = clockText,
                    color = TextPrimary,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (onlyInIsland) EmeraldPulse.copy(alpha = 0.16f) else accentA.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (onlyInIsland) "Solo isla" else "Mixto",
                        color = if (onlyInIsland) EmeraldPulse else accentA,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${battery.percent}%",
                    color = if (battery.isCharging) EmeraldPulse else TextSecondary,
                    fontFamily = JetBrainsMono,
                    fontSize = 12.sp
                )
                Icon(
                    imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = null,
                    tint = if (battery.isCharging) EmeraldPulse else TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                IconButton(
                    onClick = onCollapse,
                    modifier = Modifier.testTag("island_collapse_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "Contraer isla",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Live activity strip
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = Color.White.copy(alpha = 0.06f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                when (liveActivity.activeType) {
                    LiveActivityType.TIMER -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = AmberGlow, modifier = Modifier.size(20.dp))
                            Column {
                                Text("Temporizador", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                Text(
                                    formatSeconds(liveActivity.timerRemainingSeconds),
                                    color = AmberGlow,
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = AmberGlow.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable { onAddTimerMinute() }
                            ) {
                                Text(
                                    "+1m",
                                    color = AmberGlow,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            IconButton(onClick = onToggleTimer) {
                                Icon(
                                    if (liveActivity.isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Pausar o reanudar temporizador",
                                    tint = AmberGlow
                                )
                            }
                        }
                    }
                    LiveActivityType.FOCUS -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.DoNotDisturbOn, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(20.dp))
                            Column {
                                Text("Enfoque privado", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                Text(
                                    formatSeconds(liveActivity.focusRemainingSeconds),
                                    color = EmeraldPulse,
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                        IconButton(onClick = onToggleFocus) {
                            Icon(Icons.Rounded.Close, contentDescription = "Detener enfoque", tint = EmeraldPulse)
                        }
                    }
                    LiveActivityType.AUDIO -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            EqualizerBars(colorA = accentA, colorB = accentB, phase = pulsePhase)
                            Column {
                                Text(liveActivity.audioTitle, color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                                Text(liveActivity.audioArtist, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        IconButton(onClick = onToggleAudio) {
                            Icon(Icons.Rounded.Pause, contentDescription = "Pausar audio", tint = accentA)
                        }
                    }
                    LiveActivityType.NONE -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(
                                Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = accentA,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = if (unreadCount > 0) "$unreadCount alerta(s) en bóveda" else "Bóveda tranquila",
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = bannerAlert?.title ?: "Toca un acceso directo o inicia un temporizador",
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 200.dp)
                                )
                            }
                        }
                        if (bannerAlert != null && !bannerAlert.isRead) {
                            IconButton(onClick = { onMarkAlertRead(bannerAlert.id) }) {
                                Icon(Icons.Rounded.Check, contentDescription = "Marcar leída", tint = EmeraldPulse)
                            }
                        }
                    }
                }
            }
        }

        // Pinned Quick Shortcuts Dock inside the Island
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "ACCESOS RÁPIDOS",
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.sp
            )
            val displayList = pinnedShortcuts.take(4)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                displayList.forEach { shortcut ->
                    val sColor = IconCatalog.resolveColor(shortcut.colorKey)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(0.75.dp, sColor.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = sColor.copy(alpha = 0.35f))
                            ) { onLaunchShortcut(shortcut) }
                            .padding(vertical = 9.dp, horizontal = 4.dp)
                            .testTag("island_shortcut_${shortcut.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = IconCatalog.resolveIcon(shortcut.iconName),
                            contentDescription = shortcut.label,
                            tint = sColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = shortcut.label,
                            color = TextPrimary,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
    }
}
