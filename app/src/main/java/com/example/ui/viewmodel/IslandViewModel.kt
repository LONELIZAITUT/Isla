package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.IslandAlertEntity
import com.example.data.local.NotificationRuleEntity
import com.example.data.local.ShortcutEntity
import com.example.data.repository.IslandRepository
import com.example.system.DeviceController
import com.example.ui.model.AlertCategory
import com.example.ui.model.BatterySnapshot
import com.example.ui.model.DeliveryMode
import com.example.ui.model.IslandMorphState
import com.example.ui.model.IslandStylePrefs
import com.example.ui.model.LiveActivityState
import com.example.ui.model.LiveActivityType
import com.example.ui.model.ShortcutType
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class UiFeedback(val message: String, val isError: Boolean = false)

class IslandViewModel(
    private val repository: IslandRepository,
    private val deviceController: DeviceController
) : ViewModel() {

    val shortcuts: StateFlow<List<ShortcutEntity>> = repository.shortcuts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rules: StateFlow<List<NotificationRuleEntity>> = repository.rules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alerts: StateFlow<List<IslandAlertEntity>> = repository.alerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stylePrefs: StateFlow<IslandStylePrefs> = repository.stylePrefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), IslandStylePrefs())

    val battery: StateFlow<BatterySnapshot> = deviceController.battery
    val torchEnabled: StateFlow<Boolean> = deviceController.torchEnabled

    private val _morphState = MutableStateFlow(IslandMorphState.IDLE)
    val morphState: StateFlow<IslandMorphState> = _morphState.asStateFlow()

    private val _activeBannerAlert = MutableStateFlow<IslandAlertEntity?>(null)
    val activeBannerAlert: StateFlow<IslandAlertEntity?> = _activeBannerAlert.asStateFlow()

    private val _liveActivity = MutableStateFlow(LiveActivityState())
    val liveActivity: StateFlow<LiveActivityState> = _liveActivity.asStateFlow()

    private val _clockText = MutableStateFlow(currentTimeText())
    val clockText: StateFlow<String> = _clockText.asStateFlow()

    private val _feedback = Channel<UiFeedback>(Channel.BUFFERED)
    val feedback = _feedback.receiveAsFlow()

    private var autoCollapseJob: Job? = null
    private var timerJob: Job? = null
    private var focusJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        startClockLoop()
    }

    private fun startClockLoop() {
        viewModelScope.launch {
            while (true) {
                _clockText.value = currentTimeText()
                delay(15_000L)
            }
        }
    }

    private fun currentTimeText(): String {
        val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
        return formatter.format(Date())
    }

    fun setMorphState(state: IslandMorphState) {
        autoCollapseJob?.cancel()
        if (state == IslandMorphState.NOTIFICATION && _activeBannerAlert.value == null) {
            val latest = alerts.value.firstOrNull { !it.isRead } ?: alerts.value.firstOrNull()
            _activeBannerAlert.value = latest
        }
        _morphState.value = state
    }

    fun toggleIslandTap() {
        autoCollapseJob?.cancel()
        _morphState.update { current ->
            when (current) {
                IslandMorphState.IDLE -> IslandMorphState.EXPANDED
                IslandMorphState.COMPACT_SPLIT -> IslandMorphState.EXPANDED
                IslandMorphState.NOTIFICATION -> IslandMorphState.EXPANDED
                IslandMorphState.EXPANDED -> {
                    if (_liveActivity.value.activeType != LiveActivityType.NONE) {
                        IslandMorphState.COMPACT_SPLIT
                    } else {
                        IslandMorphState.IDLE
                    }
                }
            }
        }
    }

    fun collapseIsland() {
        autoCollapseJob?.cancel()
        _morphState.value = if (_liveActivity.value.activeType != LiveActivityType.NONE) {
            IslandMorphState.COMPACT_SPLIT
        } else {
            IslandMorphState.IDLE
        }
    }

    fun hasNotificationPermission(): Boolean = deviceController.hasNotificationPermission()

    fun sendAlertThroughRules(
        sourceApp: String,
        title: String,
        message: String,
        category: AlertCategory,
        iconName: String = "bell",
        colorKey: String = "sapphire"
    ) {
        viewModelScope.launch {
            val globalOnlyIsland = stylePrefs.value.onlyInIslandGlobal
            val matchedRule = repository.findRuleByApp(sourceApp)
            val ruleMode = matchedRule?.deliveryModeName?.let {
                runCatching { DeliveryMode.valueOf(it) }.getOrNull()
            } ?: DeliveryMode.ISLAND_ONLY

            val effectiveMode = when {
                ruleMode == DeliveryMode.BLOCKED -> DeliveryMode.BLOCKED
                globalOnlyIsland -> DeliveryMode.ISLAND_ONLY
                else -> ruleMode
            }

            if (effectiveMode == DeliveryMode.BLOCKED) {
                emitFeedback("Alerta bloqueada por la regla de $sourceApp")
                return@launch
            }

            val resolvedIcon = matchedRule?.iconName ?: iconName
            val resolvedColor = matchedRule?.colorKey ?: colorKey

            val entity = IslandAlertEntity(
                sourceApp = sourceApp.ifBlank { "Sistema" },
                title = title.ifBlank { "Nueva alerta" },
                message = message.ifBlank { "Recibida dentro de tu Isla Dinámica." },
                categoryName = category.name,
                iconName = resolvedIcon,
                colorKey = resolvedColor,
                deliveredModeName = effectiveMode.name,
                isRead = false,
                timestampMs = System.currentTimeMillis()
            )
            val id = repository.insertAlert(entity).toInt()
            val stored = entity.copy(id = id)

            if (effectiveMode == DeliveryMode.ALLOW_SYSTEM) {
                val posted = deviceController.postSystemNotification(id, stored.title, stored.message, stored.sourceApp)
                if (posted) {
                    emitFeedback("Enviada a la isla y al sistema")
                } else {
                    emitFeedback("Mostrada solo en la isla (permiso de notificaciones desactivado)")
                }
            } else {
                emitFeedback("Mostrada solo en la isla")
            }

            popNotificationInIsland(stored)
        }
    }

    private fun popNotificationInIsland(alert: IslandAlertEntity) {
        _activeBannerAlert.value = alert
        _morphState.value = IslandMorphState.NOTIFICATION
        autoCollapseJob?.cancel()
        val seconds = stylePrefs.value.autoCollapseSeconds
        if (seconds > 0) {
            autoCollapseJob = viewModelScope.launch {
                delay(seconds * 1000L)
                if (_morphState.value == IslandMorphState.NOTIFICATION) {
                    collapseIsland()
                }
            }
        }
    }

    fun markAlertRead(id: Int) {
        viewModelScope.launch {
            repository.markAlertRead(id)
            if (_activeBannerAlert.value?.id == id) {
                _activeBannerAlert.update { it?.copy(isRead = true) }
            }
        }
    }

    fun markAllAlertsRead() {
        viewModelScope.launch {
            repository.markAllAlertsRead()
            emitFeedback("Todas las alertas marcadas como leídas")
        }
    }

    fun dismissAlert(id: Int) {
        viewModelScope.launch {
            repository.deleteAlertById(id)
            if (_activeBannerAlert.value?.id == id) {
                _activeBannerAlert.value = null
                if (_morphState.value == IslandMorphState.NOTIFICATION) {
                    collapseIsland()
                }
            }
        }
    }

    fun clearReadAlerts() {
        viewModelScope.launch {
            repository.deleteReadAlerts()
            emitFeedback("Alertas leídas eliminadas")
        }
    }

    // --- Rules ---
    fun setRuleMode(rule: NotificationRuleEntity, mode: DeliveryMode) {
        viewModelScope.launch {
            repository.saveRule(rule.copy(deliveryModeName = mode.name))
            emitFeedback("${rule.appName}: ${mode.label}")
        }
    }

    fun toggleRulePriority(rule: NotificationRuleEntity) {
        viewModelScope.launch {
            repository.saveRule(rule.copy(isPriority = !rule.isPriority))
        }
    }

    fun addCustomRule(
        appName: String,
        category: AlertCategory,
        mode: DeliveryMode,
        iconName: String,
        colorKey: String
    ) {
        if (appName.isBlank()) {
            emitFeedback("Escribe un nombre de app o categoría", isError = true)
            return
        }
        viewModelScope.launch {
            repository.saveRule(
                NotificationRuleEntity(
                    appName = appName.trim(),
                    categoryName = category.name,
                    iconName = iconName,
                    colorKey = colorKey,
                    deliveryModeName = mode.name,
                    isPriority = category == AlertCategory.PRIORITY,
                    isCustom = true
                )
            )
            emitFeedback("Regla guardada para ${appName.trim()}")
        }
    }

    fun deleteRule(rule: NotificationRuleEntity) {
        viewModelScope.launch {
            repository.deleteRule(rule)
            emitFeedback("Regla eliminada")
        }
    }

    // --- Shortcuts ---
    fun saveShortcut(
        existing: ShortcutEntity?,
        label: String,
        type: ShortcutType,
        iconName: String,
        colorKey: String,
        payload: String,
        isPinned: Boolean
    ) {
        if (label.isBlank()) {
            emitFeedback("Asigna un nombre al acceso directo", isError = true)
            return
        }
        viewModelScope.launch {
            val nextOrder = existing?.sortOrder ?: ((shortcuts.value.maxOfOrNull { it.sortOrder } ?: -1) + 1)
            repository.saveShortcut(
                ShortcutEntity(
                    id = existing?.id ?: 0,
                    label = label.trim(),
                    typeName = type.name,
                    iconName = iconName,
                    colorKey = colorKey,
                    payload = payload.trim(),
                    isPinned = isPinned,
                    sortOrder = nextOrder
                )
            )
            emitFeedback(if (existing == null) "Acceso creado" else "Acceso actualizado")
        }
    }

    fun toggleShortcutPinned(shortcut: ShortcutEntity) {
        viewModelScope.launch {
            val pinnedCount = shortcuts.value.count { it.isPinned }
            if (!shortcut.isPinned && pinnedCount >= 8) {
                emitFeedback("Máximo 8 accesos anclados en la isla", isError = true)
                return@launch
            }
            repository.saveShortcut(shortcut.copy(isPinned = !shortcut.isPinned))
        }
    }

    fun moveShortcut(shortcut: ShortcutEntity, moveUp: Boolean) {
        viewModelScope.launch {
            val current = shortcuts.value.sortedWith(compareBy({ it.sortOrder }, { it.id })).toMutableList()
            val index = current.indexOfFirst { it.id == shortcut.id }
            if (index == -1) return@launch
            val target = if (moveUp) index - 1 else index + 1
            if (target !in current.indices) return@launch
            val item = current.removeAt(index)
            current.add(target, item)
            val reindexed = current.mapIndexed { idx, s -> s.copy(sortOrder = idx) }
            repository.updateShortcuts(reindexed)
        }
    }

    fun deleteShortcut(shortcut: ShortcutEntity) {
        viewModelScope.launch {
            repository.deleteShortcut(shortcut)
            emitFeedback("Acceso eliminado")
        }
    }

    fun executeShortcut(context: Context, shortcut: ShortcutEntity) {
        val type = runCatching { ShortcutType.valueOf(shortcut.typeName) }.getOrDefault(ShortcutType.SETTINGS)
        when (type) {
            ShortcutType.TORCH -> {
                val res = deviceController.toggleTorch()
                res.onSuccess { on ->
                    emitFeedback(if (on) "Linterna encendida" else "Linterna apagada")
                }.onFailure {
                    emitFeedback("Flash no disponible en este dispositivo", isError = true)
                }
            }
            ShortcutType.TIMER -> {
                toggleTimer()
                if (_morphState.value == IslandMorphState.IDLE) {
                    _morphState.value = IslandMorphState.COMPACT_SPLIT
                }
            }
            ShortcutType.FOCUS -> {
                toggleFocusSession()
                if (_morphState.value == IslandMorphState.IDLE) {
                    _morphState.value = IslandMorphState.COMPACT_SPLIT
                }
            }
            else -> {
                val ok = deviceController.launchSystemShortcut(context, shortcut)
                if (!ok) {
                    emitFeedback("No se pudo abrir ${shortcut.label}", isError = true)
                }
            }
        }
    }

    // --- Live Activities ---
    fun toggleTimer() {
        val current = _liveActivity.value
        if (current.isTimerRunning) {
            timerJob?.cancel()
            _liveActivity.update { it.copy(isTimerRunning = false) }
            emitFeedback("Temporizador en pausa")
        } else {
            val startSecs = if (current.timerRemainingSeconds <= 0) current.timerTotalSeconds else current.timerRemainingSeconds
            _liveActivity.update {
                it.copy(
                    activeType = LiveActivityType.TIMER,
                    timerRemainingSeconds = startSecs,
                    isTimerRunning = true
                )
            }
            if (_morphState.value == IslandMorphState.IDLE) {
                _morphState.value = IslandMorphState.COMPACT_SPLIT
            }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (_liveActivity.value.isTimerRunning && _liveActivity.value.timerRemainingSeconds > 0) {
                    delay(1000L)
                    _liveActivity.update { state ->
                        val next = (state.timerRemainingSeconds - 1).coerceAtLeast(0)
                        state.copy(timerRemainingSeconds = next)
                    }
                }
                if (_liveActivity.value.timerRemainingSeconds == 0 && _liveActivity.value.isTimerRunning) {
                    _liveActivity.update { it.copy(isTimerRunning = false) }
                    sendAlertThroughRules(
                        sourceApp = "Sistema",
                        title = "Temporizador finalizado",
                        message = "Tu cuenta regresiva en la Isla Dinámica ha terminado.",
                        category = AlertCategory.PRIORITY,
                        iconName = "timer",
                        colorKey = "amber"
                    )
                }
            }
        }
    }

    fun addTimerMinute() {
        _liveActivity.update {
            it.copy(
                activeType = LiveActivityType.TIMER,
                timerTotalSeconds = (it.timerTotalSeconds + 60).coerceAtMost(3600),
                timerRemainingSeconds = (it.timerRemainingSeconds + 60).coerceAtMost(3600)
            )
        }
    }

    fun resetTimer(seconds: Int = 300) {
        timerJob?.cancel()
        _liveActivity.update {
            it.copy(
                timerTotalSeconds = seconds,
                timerRemainingSeconds = seconds,
                isTimerRunning = false,
                activeType = if (it.activeType == LiveActivityType.TIMER) LiveActivityType.NONE else it.activeType
            )
        }
    }

    fun toggleFocusSession(minutes: Int = 25) {
        val current = _liveActivity.value
        if (current.isFocusRunning) {
            focusJob?.cancel()
            _liveActivity.update {
                it.copy(
                    isFocusRunning = false,
                    activeType = if (it.activeType == LiveActivityType.FOCUS) LiveActivityType.NONE else it.activeType
                )
            }
            emitFeedback("Sesión de enfoque detenida")
        } else {
            val total = if (current.focusRemainingSeconds in 1..minutes * 60) current.focusRemainingSeconds else minutes * 60
            _liveActivity.update {
                it.copy(
                    activeType = LiveActivityType.FOCUS,
                    focusTotalSeconds = minutes * 60,
                    focusRemainingSeconds = total,
                    isFocusRunning = true
                )
            }
            updateStyle { it.copy(onlyInIslandGlobal = true) }
            if (_morphState.value == IslandMorphState.IDLE) {
                _morphState.value = IslandMorphState.COMPACT_SPLIT
            }
            focusJob?.cancel()
            focusJob = viewModelScope.launch {
                while (_liveActivity.value.isFocusRunning && _liveActivity.value.focusRemainingSeconds > 0) {
                    delay(1000L)
                    _liveActivity.update { st ->
                        st.copy(focusRemainingSeconds = (st.focusRemainingSeconds - 1).coerceAtLeast(0))
                    }
                }
                if (_liveActivity.value.focusRemainingSeconds == 0 && _liveActivity.value.isFocusRunning) {
                    _liveActivity.update { it.copy(isFocusRunning = false, activeType = LiveActivityType.NONE) }
                    sendAlertThroughRules(
                        sourceApp = "Enfoque",
                        title = "Sesión completada",
                        message = "Completaste tu bloque de concentración sin interrupciones.",
                        category = AlertCategory.FOCUS,
                        iconName = "focus",
                        colorKey = "emerald"
                    )
                }
            }
            emitFeedback("Enfoque activo: alertas solo en la isla")
        }
    }

    fun toggleAudioDemo() {
        val nextPlaying = !_liveActivity.value.isAudioPlaying
        _liveActivity.update {
            it.copy(
                isAudioPlaying = nextPlaying,
                activeType = if (nextPlaying) LiveActivityType.AUDIO
                else if (it.activeType == LiveActivityType.AUDIO) LiveActivityType.NONE else it.activeType
            )
        }
        if (nextPlaying && _morphState.value == IslandMorphState.IDLE) {
            _morphState.value = IslandMorphState.COMPACT_SPLIT
        }
    }

    fun openAndroidNotifications(context: Context) {
        deviceController.openAndroidNotificationSettings(context)
    }

    fun openDndSettings(context: Context) {
        deviceController.openDoNotDisturbSettings(context)
    }

    // --- Style Preferences ---
    fun updateStyle(transform: (IslandStylePrefs) -> IslandStylePrefs) {
        viewModelScope.launch {
            repository.updateStyle(transform)
        }
    }

    fun resetStyle() {
        viewModelScope.launch {
            repository.resetStyle()
            emitFeedback("Estilo restablecido")
        }
    }

    private fun emitFeedback(message: String, isError: Boolean = false) {
        _feedback.trySend(UiFeedback(message, isError))
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        focusJob?.cancel()
        autoCollapseJob?.cancel()
    }

    companion object {
        fun factory(
            repository: IslandRepository,
            deviceController: DeviceController
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return IslandViewModel(repository, deviceController) as T
            }
        }
    }
}

fun formatSeconds(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
}
