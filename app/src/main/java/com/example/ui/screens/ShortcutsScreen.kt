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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ShortcutEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.IconCatalog
import com.example.ui.model.ShortcutType
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SapphirePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ShortcutsScreen(
    shortcuts: List<ShortcutEntity>,
    onSaveShortcut: (ShortcutEntity?, String, ShortcutType, String, String, String, Boolean) -> Unit,
    onTogglePinned: (ShortcutEntity) -> Unit,
    onMoveShortcut: (ShortcutEntity, Boolean) -> Unit,
    onDeleteShortcut: (ShortcutEntity) -> Unit,
    onLaunchShortcut: (ShortcutEntity) -> Unit,
    contentPadding: PaddingValues
) {
    var editingShortcut by remember { mutableStateOf<ShortcutEntity?>(null) }
    var showEditorSheet by remember { mutableStateOf(false) }

    val pinned = remember(shortcuts) { shortcuts.filter { it.isPinned }.take(8) }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Accesos directos",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Los primeros 4 fijados aparecen en la isla expandida.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = {
                        editingShortcut = null
                        showEditorSheet = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_shortcut_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SapphirePrimary,
                        contentColor = ObsidianBlack
                    )
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Añadir")
                }
            }
        }

        // Live preview of the 4 pinned dock slots inside the Island
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = SapphirePrimary.copy(alpha = 0.25f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Vista en la Isla (${pinned.size}/8 fijados)",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Orden superior",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pinned.take(4).forEach { sc ->
                            val c = IconCatalog.resolveColor(sc.colorKey)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(c.copy(alpha = 0.12f))
                                    .clickable { onLaunchShortcut(sc) }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = IconCatalog.resolveIcon(sc.iconName),
                                    contentDescription = sc.label,
                                    tint = c,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = sc.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (pinned.isEmpty()) {
                            Text(
                                text = "Fija al menos un acceso para mostrarlo dentro de la isla.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        itemsIndexed(shortcuts, key = { _, item -> item.id }) { index, shortcut ->
            val sColor = IconCatalog.resolveColor(shortcut.colorKey)
            val typeLabel = runCatching { ShortcutType.valueOf(shortcut.typeName).label }
                .getOrDefault(shortcut.typeName)
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(sColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = IconCatalog.resolveIcon(shortcut.iconName),
                                contentDescription = shortcut.label,
                                tint = sColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = shortcut.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (shortcut.isPinned) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = EmeraldPulse.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "Isla",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldPulse,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = if (shortcut.payload.isNotBlank()) "$typeLabel • ${shortcut.payload}" else typeLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onLaunchShortcut(shortcut) },
                            modifier = Modifier.testTag("launch_shortcut_${shortcut.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Ejecutar ${shortcut.label}",
                                tint = sColor
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onMoveShortcut(shortcut, true) },
                                enabled = index > 0
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = "Subir",
                                    tint = if (index > 0) TextSecondary else TextMuted.copy(alpha = 0.35f)
                                )
                            }
                            IconButton(
                                onClick = { onMoveShortcut(shortcut, false) },
                                enabled = index < shortcuts.lastIndex
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = "Bajar",
                                    tint = if (index < shortcuts.lastIndex) TextSecondary else TextMuted.copy(alpha = 0.35f)
                                )
                            }
                            IconButton(onClick = { onTogglePinned(shortcut) }) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = if (shortcut.isPinned) "Desfijar de la isla" else "Fijar en la isla",
                                    tint = if (shortcut.isPinned) EmeraldPulse else TextMuted
                                )
                            }
                        }

                        Row {
                            IconButton(onClick = {
                                editingShortcut = shortcut
                                showEditorSheet = true
                            }) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Editar ${shortcut.label}",
                                    tint = TextSecondary
                                )
                            }
                            IconButton(onClick = { onDeleteShortcut(shortcut) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Eliminar ${shortcut.label}",
                                    tint = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditorSheet) {
        ShortcutEditorSheet(
            existing = editingShortcut,
            onDismiss = { showEditorSheet = false },
            onSave = { existing, label, type, icon, color, payload, pinnedFlag ->
                showEditorSheet = false
                onSaveShortcut(existing, label, type, icon, color, payload, pinnedFlag)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShortcutEditorSheet(
    existing: ShortcutEntity?,
    onDismiss: () -> Unit,
    onSave: (ShortcutEntity?, String, ShortcutType, String, String, String, Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var type by remember {
        mutableStateOf(
            existing?.let { runCatching { ShortcutType.valueOf(it.typeName) }.getOrNull() }
                ?: ShortcutType.WEB
        )
    }
    var label by remember { mutableStateOf(existing?.label ?: "") }
    var payload by remember { mutableStateOf(existing?.payload ?: "") }
    var iconName by remember { mutableStateOf(existing?.iconName ?: "web") }
    var colorKey by remember { mutableStateOf(existing?.colorKey ?: "sapphire") }
    var isPinned by remember { mutableStateOf(existing?.isPinned ?: true) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) "Nuevo acceso directo" else "Editar acceso directo",
                style = MaterialTheme.typography.titleLarge
            )
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Etiqueta en la isla") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shortcut_label_input")
            )

            Text("Tipo de acción", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShortcutType.entries.forEach { st ->
                    val selected = type == st
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) SapphirePrimary else Color.White.copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, if (selected) SapphirePrimary else Color.White.copy(alpha = 0.1f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                type = st
                                if (label.isBlank()) label = st.label
                            }
                    ) {
                        Text(
                            text = st.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) ObsidianBlack else TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            if (type.needsPayload) {
                OutlinedTextField(
                    value = payload,
                    onValueChange = { payload = it },
                    label = { Text(type.payloadHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text("Icono", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconCatalog.shortcutIcons.forEach { (key, desc) ->
                    val selected = iconName == key
                    val col = IconCatalog.resolveColor(colorKey)
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { iconName = key },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) col.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.05f),
                        border = BorderStroke(1.dp, if (selected) col else Color.White.copy(alpha = 0.1f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = IconCatalog.resolveIcon(key),
                                contentDescription = desc,
                                tint = if (selected) col else TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Text("Color de acento", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconCatalog.accentColors.forEach { (key, desc) ->
                    val col = IconCatalog.resolveColor(key)
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { colorKey = key },
                        shape = CircleShape,
                        color = col.copy(alpha = 0.22f),
                        border = BorderStroke(if (colorKey == key) 2.5.dp else 1.dp, col)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (colorKey == key) {
                                Icon(Icons.Rounded.Check, contentDescription = desc, tint = col)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Fijar dentro de la isla", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = isPinned, onCheckedChange = { isPinned = it })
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
                    onClick = { onSave(existing, label.ifBlank { type.label }, type, iconName, colorKey, payload, isPinned) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_shortcut_button")
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
