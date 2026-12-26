package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.model.IslandThemePreset
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.ObsidianPill
import com.example.ui.theme.SapphirePrimary
import com.example.ui.theme.TitaniumSilver
import com.example.ui.theme.VioletMist

object IconCatalog {
    val shortcutIcons: List<Pair<String, String>> = listOf(
        "flashlight" to "Linterna",
        "camera" to "Cámara",
        "timer" to "Temporizador",
        "focus" to "Enfoque",
        "phone" to "Teléfono",
        "sms" to "SMS",
        "mail" to "Correo",
        "web" to "Web",
        "wifi" to "Wi-Fi",
        "bluetooth" to "Bluetooth",
        "sound" to "Sonido",
        "bell" to "Alerta",
        "brightness" to "Pantalla",
        "settings" to "Ajustes",
        "alarm" to "Alarma",
        "map" to "Mapas",
        "calendar" to "Calendario",
        "music" to "Música",
        "spark" to "Acción"
    )

    val accentColors: List<Pair<String, String>> = listOf(
        "sapphire" to "Zafiro",
        "cyan" to "Cian",
        "emerald" to "Esmeralda",
        "amber" to "Ámbar",
        "coral" to "Coral",
        "violet" to "Violeta",
        "titanium" to "Titanio"
    )

    fun resolveIcon(name: String): ImageVector = when (name) {
        "flashlight" -> Icons.Rounded.FlashlightOn
        "camera" -> Icons.Rounded.CameraAlt
        "timer" -> Icons.Rounded.Timer
        "focus" -> Icons.Rounded.DoNotDisturbOn
        "phone" -> Icons.Rounded.Call
        "message" -> Icons.Rounded.ChatBubble
        "sms" -> Icons.Rounded.Sms
        "mail" -> Icons.Rounded.Mail
        "web" -> Icons.Rounded.Language
        "wifi" -> Icons.Rounded.Wifi
        "bluetooth" -> Icons.Rounded.Bluetooth
        "sound" -> Icons.Rounded.VolumeUp
        "bell" -> Icons.Rounded.NotificationsActive
        "bell_off" -> Icons.Rounded.NotificationsOff
        "brightness" -> Icons.Rounded.Brightness6
        "settings" -> Icons.Rounded.Settings
        "alarm" -> Icons.Rounded.Alarm
        "map" -> Icons.Rounded.Map
        "calendar" -> Icons.Rounded.CalendarMonth
        "music" -> Icons.Rounded.MusicNote
        "shield" -> Icons.Rounded.Shield
        else -> Icons.Rounded.AutoAwesome
    }

    fun resolveColor(key: String): Color = when (key) {
        "sapphire" -> SapphirePrimary
        "cyan" -> AuroraCyan
        "emerald" -> EmeraldPulse
        "amber" -> AmberGlow
        "coral" -> CoralAlert
        "violet" -> VioletMist
        "titanium" -> TitaniumSilver
        else -> SapphirePrimary
    }

    fun resolvePresetColors(preset: IslandThemePreset): Pair<Color, Color> = when (preset) {
        IslandThemePreset.OBSIDIAN -> Color(0xFF474E5E) to Color(0xFF1F232C)
        IslandThemePreset.TITANIUM -> Color(0xFFD5DCE8) to Color(0xFF6B7487)
        IslandThemePreset.SAPPHIRE -> SapphirePrimary to AuroraCyan
        IslandThemePreset.AURORA -> AuroraCyan to VioletMist
        IslandThemePreset.AMBER -> AmberGlow to CoralAlert
        IslandThemePreset.EMERALD -> EmeraldPulse to AuroraCyan
    }

    fun resolvePillFill(preset: IslandThemePreset): Color = when (preset) {
        IslandThemePreset.OBSIDIAN -> ObsidianPill
        IslandThemePreset.TITANIUM -> Color(0xFF0B0C10)
        IslandThemePreset.SAPPHIRE -> Color(0xFF04060D)
        IslandThemePreset.AURORA -> Color(0xFF06050D)
        IslandThemePreset.AMBER -> Color(0xFF0A0603)
        IslandThemePreset.EMERALD -> Color(0xFF030A08)
    }
}
