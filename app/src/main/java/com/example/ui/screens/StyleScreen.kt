package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.IconCatalog
import com.example.ui.model.AnimationPreset
import com.example.ui.model.IslandStylePrefs
import com.example.ui.model.IslandThemePreset
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun StyleScreen(
    stylePrefs: IslandStylePrefs,
    onUpdateStyle: ((IslandStylePrefs) -> IslandStylePrefs) -> Unit,
    onResetStyle: () -> Unit,
    contentPadding: PaddingValues
) {
    val (accentA, accentB) = IconCatalog.resolvePresetColors(stylePrefs.themePreset)
    val pillFill = IconCatalog.resolvePillFill(stylePrefs.themePreset)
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
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Estilo de la Isla",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Ajusta la forma, acabado y movimiento en tiempo real.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        // Live preview card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                borderColor = accentA.copy(alpha = 0.35f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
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
                            .background(ObsidianBlack.copy(alpha = 0.45f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = stylePrefs.topOffsetDp.dp.coerceAtMost(40.dp)),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .width(stylePrefs.widthDp.dp.coerceIn(112.dp, 260.dp))
                                .height(stylePrefs.heightDp.dp.coerceIn(28.dp, 58.dp))
                                .clip(RoundedCornerShape(stylePrefs.cornerRadiusDp.dp))
                                .background(pillFill)
                                .border(
                                    width = 1.25.dp,
                                    brush = Brush.linearGradient(
                                        listOf(
                                            accentA.copy(alpha = if (stylePrefs.ambientGlow) 0.9f else 0.25f),
                                            Color.White.copy(alpha = 0.2f),
                                            accentB.copy(alpha = if (stylePrefs.ambientGlow) 0.8f else 0.2f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(stylePrefs.cornerRadiusDp.dp)
                                )
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF28375A))
                                )
                                Text(
                                    text = if (stylePrefs.showClockInIdle) "14:55" else "•••",
                                    color = TextPrimary,
                                    fontFamily = JetBrainsMono,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                    Text(
                        text = "Vista previa ${stylePrefs.widthDp.roundToInt()}×${stylePrefs.heightDp.roundToInt()} dp",
                        color = Color.White.copy(alpha = 0.85f),
                        fontFamily = JetBrainsMono,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    )
                }
            }
        }

        // Theme Presets
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Acabados premium",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    val rows = IslandThemePreset.entries.chunked(3)
                    rows.forEach { rowPresets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowPresets.forEach { preset ->
                                val selected = stylePrefs.themePreset == preset
                                val (pA, pB) = IconCatalog.resolvePresetColors(preset)
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onUpdateStyle { it.copy(themePreset = preset) } }
                                        .testTag("style_preset_${preset.id}"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) pA.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.04f),
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) pA else Color.White.copy(alpha = 0.10f)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(Brush.linearGradient(listOf(pA, pB))),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = ObsidianBlack,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Geometry Sliders
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Geometría y posición",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    GeometrySliderRow(
                        label = "Anchura base",
                        valueText = "${stylePrefs.widthDp.roundToInt()} dp",
                        value = stylePrefs.widthDp,
                        range = 116f..240f,
                        accent = accentA,
                        onChange = { v -> onUpdateStyle { it.copy(widthDp = v) } }
                    )
                    GeometrySliderRow(
                        label = "Altura de cápsula",
                        valueText = "${stylePrefs.heightDp.roundToInt()} dp",
                        value = stylePrefs.heightDp,
                        range = 30f..54f,
                        accent = accentA,
                        onChange = { v -> onUpdateStyle { it.copy(heightDp = v) } }
                    )
                    GeometrySliderRow(
                        label = "Radio de esquina",
                        valueText = "${stylePrefs.cornerRadiusDp.roundToInt()} dp",
                        value = stylePrefs.cornerRadiusDp,
                        range = 12f..32f,
                        accent = accentA,
                        onChange = { v -> onUpdateStyle { it.copy(cornerRadiusDp = v) } }
                    )
                    GeometrySliderRow(
                        label = "Ajuste vertical",
                        valueText = "${stylePrefs.topOffsetDp.roundToInt()} dp",
                        value = stylePrefs.topOffsetDp,
                        range = 0f..36f,
                        accent = accentA,
                        onChange = { v -> onUpdateStyle { it.copy(topOffsetDp = v) } }
                    )
                }
            }
        }

        // Animation & Auto-collapse
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Movimiento y comportamiento",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimationPreset.entries.forEach { anim ->
                            val selected = stylePrefs.animationPreset == anim
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onUpdateStyle { it.copy(animationPreset = anim) } },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) accentA.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) accentA else Color.White.copy(alpha = 0.1f)
                                )
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = anim.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) accentA else TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Auto-contraer alertas",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    val options = listOf(3 to "3s", 5 to "5s", 8 to "8s", 0 to "Manual")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        options.forEach { (sec, text) ->
                            val selected = stylePrefs.autoCollapseSeconds == sec
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onUpdateStyle { it.copy(autoCollapseSeconds = sec) } },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) accentB.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.04f),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) accentB else Color.White.copy(alpha = 0.08f)
                                )
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 11.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = text,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) accentB else TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    ToggleRow(
                        label = "Mostrar reloj en reposo",
                        checked = stylePrefs.showClockInIdle,
                        onCheckedChange = { v -> onUpdateStyle { it.copy(showClockInIdle = v) } }
                    )
                    ToggleRow(
                        label = "Mostrar batería en reposo",
                        checked = stylePrefs.showBatteryInIdle,
                        onCheckedChange = { v -> onUpdateStyle { it.copy(showBatteryInIdle = v) } }
                    )
                    ToggleRow(
                        label = "Borde luminoso ambiental",
                        checked = stylePrefs.ambientGlow,
                        onCheckedChange = { v -> onUpdateStyle { it.copy(ambientGlow = v) } }
                    )
                    ToggleRow(
                        label = "Vibración háptica al tocar",
                        checked = stylePrefs.hapticsEnabled,
                        onCheckedChange = { v -> onUpdateStyle { it.copy(hapticsEnabled = v) } }
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onResetStyle,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_style_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text(stringResource(R.string.reset_style))
            }
        }
    }
}

@Composable
private fun GeometrySliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(
                valueText,
                fontFamily = JetBrainsMono,
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent
            )
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
