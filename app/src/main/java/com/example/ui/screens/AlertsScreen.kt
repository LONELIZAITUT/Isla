package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.IslandAlertEntity
import com.example.data.local.NotificationRuleEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.IconCatalog
import com.example.ui.model.AlertCategory
import com.example.ui.model.DeliveryMode
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SapphirePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    onlyInIslandGlobal: Boolean,
    alerts: List<IslandAlertEntity>,
    rules: List<NotificationRuleEntity>,
    onToggleGlobalOnlyIsland: (Boolean) -> Unit,
    onOpenAndroidNotifications: () -> Unit,
    onOpenDndSettings: () -> Unit,
    onMarkAlertRead: (Int) -> Unit,
    onMarkAllRead: () -> Unit,
    onDismissAlert: (Int) -> Unit,
    onClearRead: () -> Unit,
    onSendTestAlert: (String, String, String, AlertCategory, Boolean) -> Unit,
    onSetRuleMode: (NotificationRuleEntity, DeliveryMode) -> Unit,
    onAddRule: (String, AlertCategory, DeliveryMode, String, String) -> Unit,
    onDeleteRule: (NotificationRuleEntity) -> Unit,
    contentPadding: PaddingValues
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Bandeja, 1 = Reglas por App
    var categoryFilter by remember { mutableStateOf<AlertCategory?>(null) }
    var showTestSheet by remember { mutableStateOf(false) }
    var showAddRuleSheet by remember { mutableStateOf(false) }

    val filteredAlerts = remember(alerts, categoryFilter) {
        if (categoryFilter == null) alerts
        else alerts.filter { it.categoryName == categoryFilter?.name }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Alertas y privacidad",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Controla qué se queda solo en la isla y silencia interrupciones.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        // Master "Solo en la Isla" switch
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (onlyInIslandGlobal) EmeraldPulse.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (onlyInIslandGlobal) EmeraldPulse.copy(alpha = 0.16f)
                                else SapphirePrimary.copy(alpha = 0.16f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (onlyInIslandGlobal) Icons.Rounded.NotificationsOff else Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = if (onlyInIslandGlobal) EmeraldPulse else SapphirePrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.only_in_island_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.only_in_island_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = onlyInIslandGlobal,
                        onCheckedChange = onToggleGlobalOnlyIsland,
                        modifier = Modifier.testTag("alerts_global_only_island_switch")
                    )
                }
            }
        }

        // Compliant Google Play info banner + quick links to Android settings
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.92f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = SapphirePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.compliance_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = stringResource(R.string.compliance_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenAndroidNotifications,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_android_notif_settings_button")
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(stringResource(R.string.open_android_notifications), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onOpenDndSettings,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_dnd_settings_button")
                        ) {
                            Icon(Icons.Rounded.DoNotDisturbOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(stringResource(R.string.open_dnd_settings), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Segmented tabs: Bandeja vs Reglas por App
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("alerts_tab_inbox")
                ) {
                    Text("Bandeja (${alerts.count { !it.isRead }})")
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("alerts_tab_rules")
                ) {
                    Text("Reglas (${rules.size})")
                }
            }
        }

        if (selectedTab == 0) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showTestSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_test_alert_sheet_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SapphirePrimary,
                            contentColor = ObsidianBlack
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(stringResource(R.string.send_test_alert))
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterPill(
                        label = "Todas",
                        selected = categoryFilter == null,
                        onClick = { categoryFilter = null }
                    )
                    AlertCategory.entries.forEach { cat ->
                        FilterPill(
                            label = cat.label,
                            selected = categoryFilter == cat,
                            onClick = { categoryFilter = cat }
                        )
                    }
                }
            }

            if (alerts.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onMarkAllRead) {
                            Text("Marcar todas leídas")
                        }
                        TextButton(onClick = onClearRead) {
                            Text(stringResource(R.string.action_clear_read), color = TextSecondary)
                        }
                    }
                }
            }

            if (filteredAlerts.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = EmeraldPulse,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Bóveda vacía",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "No hay alertas pendientes en esta categoría. Envía una prueba para ver cómo aparece en la isla.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredAlerts, key = { it.id }) { alert ->
                    val color = IconCatalog.resolveColor(alert.colorKey)
                    val mode = runCatching { DeliveryMode.valueOf(alert.deliveredModeName) }
                        .getOrDefault(DeliveryMode.ISLAND_ONLY)
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(color.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = IconCatalog.resolveIcon(alert.iconName),
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = alert.sourceApp,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = color
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.White.copy(alpha = 0.08f)
                                    ) {
                                        Text(
                                            text = mode.shortLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                                        )
                                    }
                                    Text(
                                        text = formatTimestamp(alert.timestampMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                Text(
                                    text = alert.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (alert.isRead) TextSecondary else TextPrimary
                                )
                                Text(
                                    text = alert.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (!alert.isRead) {
                                    IconButton(onClick = { onMarkAlertRead(alert.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = stringResource(R.string.action_mark_read),
                                            tint = EmeraldPulse,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                IconButton(onClick = { onDismissAlert(alert.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.action_dismiss),
                                        tint = TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                FilledTonalButton(
                    onClick = { showAddRuleSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_rule_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(stringResource(R.string.new_rule))
                }
            }

            items(rules, key = { it.id }) { rule ->
                val color = IconCatalog.resolveColor(rule.colorKey)
                val currentMode = runCatching { DeliveryMode.valueOf(rule.deliveryModeName) }
                    .getOrDefault(DeliveryMode.ISLAND_ONLY)
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(color.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = IconCatalog.resolveIcon(rule.iconName),
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rule.appName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                val catLabel = runCatching { AlertCategory.valueOf(rule.categoryName).label }
                                    .getOrDefault(AlertCategory.SYSTEM.label)
                                Text(
                                    text = catLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            if (rule.isCustom) {
                                IconButton(onClick = { onDeleteRule(rule) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.action_delete),
                                        tint = TextMuted
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DeliveryMode.entries.forEach { mode ->
                                val selected = currentMode == mode
                                val modeColor = when (mode) {
                                    DeliveryMode.ISLAND_ONLY -> EmeraldPulse
                                    DeliveryMode.ALLOW_SYSTEM -> SapphirePrimary
                                    DeliveryMode.BLOCKED -> CoralAlert
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSetRuleMode(rule, mode) }
                                        .testTag("rule_${rule.id}_${mode.name.lowercase()}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) modeColor.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.04f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) modeColor.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f)
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = mode.shortLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (selected) modeColor else TextSecondary,
                                            maxLines = 1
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

    if (showTestSheet) {
        TestAlertSheet(
            rules = rules,
            onDismiss = { showTestSheet = false },
            onSend = { app, title, msg, cat, needsSystemPerm ->
                showTestSheet = false
                onSendTestAlert(app, title, msg, cat, needsSystemPerm)
            }
        )
    }

    if (showAddRuleSheet) {
        AddRuleSheet(
            onDismiss = { showAddRuleSheet = false },
            onSave = { name, cat, mode, icon, color ->
                showAddRuleSheet = false
                onAddRule(name, cat, mode, icon, color)
            }
        )
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) SapphirePrimary else Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, if (selected) SapphirePrimary else Color.White.copy(alpha = 0.10f)),
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) ObsidianBlack else TextPrimary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TestAlertSheet(
    rules: List<NotificationRuleEntity>,
    onDismiss: () -> Unit,
    onSend: (String, String, String, AlertCategory, Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var sourceApp by remember { mutableStateOf(rules.firstOrNull()?.appName ?: "WhatsApp") }
    var title by remember { mutableStateOf("Nuevo mensaje privado") }
    var message by remember { mutableStateOf("Esta alerta respeta tus reglas de Solo en la Isla.") }
    var category by remember { mutableStateOf(AlertCategory.MESSAGES) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Enviar alerta de prueba", style = MaterialTheme.typography.titleLarge)
            Text(
                "Simula una notificación entrante para comprobar cómo actúa la regla elegida.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rules.forEach { rule ->
                    FilterPill(
                        label = rule.appName,
                        selected = sourceApp == rule.appName,
                        onClick = {
                            sourceApp = rule.appName
                            runCatching { AlertCategory.valueOf(rule.categoryName) }.getOrNull()?.let {
                                category = it
                            }
                        }
                    )
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Mensaje") },
                modifier = Modifier.fillMaxWidth()
            )
            val matchedMode = rules.firstOrNull { it.appName.equals(sourceApp, ignoreCase = true) }
                ?.deliveryModeName?.let { runCatching { DeliveryMode.valueOf(it) }.getOrNull() }
                ?: DeliveryMode.ISLAND_ONLY
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        onSend(
                            sourceApp,
                            title,
                            message,
                            category,
                            matchedMode == DeliveryMode.ALLOW_SYSTEM
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("confirm_send_test_alert_button")
                ) {
                    Text("Enviar")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddRuleSheet(
    onDismiss: () -> Unit,
    onSave: (String, AlertCategory, DeliveryMode, String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(AlertCategory.MESSAGES) }
    var mode by remember { mutableStateOf(DeliveryMode.ISLAND_ONLY) }
    var colorKey by remember { mutableStateOf("sapphire") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Nueva regla de notificación", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre de la app o fuente") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Categoría", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AlertCategory.entries.forEach { cat ->
                    FilterPill(label = cat.label, selected = category == cat, onClick = { category = cat })
                }
            }
            Text("Modo de entrega", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DeliveryMode.entries.forEach { item ->
                    FilterPill(label = item.shortLabel, selected = mode == item, onClick = { mode = item })
                }
            }
            Text("Color", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconCatalog.accentColors.forEach { (key, _) ->
                    val col = IconCatalog.resolveColor(key)
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { colorKey = key },
                        shape = CircleShape,
                        color = col.copy(alpha = 0.25f),
                        border = BorderStroke(if (colorKey == key) 2.5.dp else 1.dp, col)
                    ) {
                        if (colorKey == key) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = col)
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = { onSave(name, category, mode, "bell", colorKey) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
