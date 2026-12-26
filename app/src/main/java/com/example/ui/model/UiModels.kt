package com.example.ui.model

enum class AppDestination(val label: String) {
    HOME("Inicio"),
    ALERTS("Alertas"),
    SHORTCUTS("Accesos"),
    STYLE("Estilo")
}

enum class IslandMorphState(val label: String) {
    IDLE("Reposo"),
    COMPACT_SPLIT("Compacta"),
    NOTIFICATION("Alerta"),
    EXPANDED("Expandida")
}

enum class LiveActivityType(val label: String) {
    NONE("Ninguna"),
    TIMER("Temporizador"),
    FOCUS("Enfoque"),
    AUDIO("Multimedia")
}

enum class DeliveryMode(val label: String, val shortLabel: String) {
    ISLAND_ONLY("Solo en la Isla", "Solo isla"),
    ALLOW_SYSTEM("Isla + Sistema", "Mixto"),
    BLOCKED("Bloqueada", "Bloqueada")
}

enum class AlertCategory(val label: String) {
    MESSAGES("Mensajes"),
    PRIORITY("Prioridad"),
    FOCUS("Enfoque"),
    SYSTEM("Sistema"),
    MEDIA("Multimedia")
}

enum class ShortcutType(val label: String, val needsPayload: Boolean, val payloadHint: String) {
    TORCH("Linterna", false, ""),
    CAMERA("Cámara", false, ""),
    TIMER("Temporizador", false, ""),
    FOCUS("Enfoque", false, ""),
    DIAL("Teléfono", true, "Ej: +34 600 000 000"),
    SMS("SMS", true, "Ej: +34 600 000 000"),
    EMAIL("Correo", true, "Ej: hola@ejemplo.com"),
    WEB("Enlace web", true, "Ej: https://developer.android.com"),
    WIFI("Ajustes Wi-Fi", false, ""),
    BLUETOOTH("Bluetooth", false, ""),
    SOUND("Sonido y No molestar", false, ""),
    NOTIFICATIONS("Ajustes notif.", false, ""),
    DISPLAY("Pantalla", false, ""),
    SETTINGS("Ajustes", false, ""),
    ALARMS("Alarmas", false, ""),
    MAPS("Mapas", true, "Ej: Madrid"),
    CALENDAR("Calendario", false, "")
}

enum class IslandThemePreset(val id: String, val label: String) {
    OBSIDIAN("obsidian", "Obsidiana"),
    TITANIUM("titanium", "Titanio"),
    SAPPHIRE("sapphire", "Zafiro"),
    AURORA("aurora", "Aurora"),
    AMBER("amber", "Ámbar"),
    EMERALD("emerald", "Esmeralda");

    companion object {
        fun fromId(id: String): IslandThemePreset = entries.firstOrNull { it.id == id } ?: SAPPHIRE
    }
}

enum class AnimationPreset(val id: String, val label: String) {
    SPRING("spring", "Muelle"),
    SMOOTH("smooth", "Suave"),
    SNAPPY("snappy", "Rápida");

    companion object {
        fun fromId(id: String): AnimationPreset = entries.firstOrNull { it.id == id } ?: SPRING
    }
}

data class IslandStylePrefs(
    val widthDp: Float = 152f,
    val heightDp: Float = 38f,
    val cornerRadiusDp: Float = 24f,
    val topOffsetDp: Float = 6f,
    val themePreset: IslandThemePreset = IslandThemePreset.SAPPHIRE,
    val animationPreset: AnimationPreset = AnimationPreset.SPRING,
    val autoCollapseSeconds: Int = 5,
    val showClockInIdle: Boolean = true,
    val showBatteryInIdle: Boolean = true,
    val ambientGlow: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val onlyInIslandGlobal: Boolean = true
)

data class BatterySnapshot(
    val percent: Int = 84,
    val isCharging: Boolean = false
)

data class LiveActivityState(
    val activeType: LiveActivityType = LiveActivityType.NONE,
    val timerTotalSeconds: Int = 300,
    val timerRemainingSeconds: Int = 300,
    val isTimerRunning: Boolean = false,
    val focusTotalSeconds: Int = 1500,
    val focusRemainingSeconds: Int = 1500,
    val isFocusRunning: Boolean = false,
    val isAudioPlaying: Boolean = false,
    val audioTitle: String = "Pulso Nocturno",
    val audioArtist: String = "Ambiente en vivo"
)
