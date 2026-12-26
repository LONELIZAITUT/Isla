package com.example.system

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.example.MainActivity
import com.example.R
import com.example.data.local.ShortcutEntity
import com.example.ui.model.BatterySnapshot
import com.example.ui.model.ShortcutType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DeviceController(private val appContext: Context) {

    private val cameraManager = appContext.getSystemService(CameraManager::class.java)
    private val notificationManager = appContext.getSystemService(NotificationManager::class.java)

    private val _battery = MutableStateFlow(readInitialBattery())
    val battery: StateFlow<BatterySnapshot> = _battery.asStateFlow()

    private val _torchEnabled = MutableStateFlow(false)
    val torchEnabled: StateFlow<Boolean> = _torchEnabled.asStateFlow()

    private var torchCameraId: String? = null
    private var batteryReceiverRegistered = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent != null) {
                _battery.value = parseBattery(intent)
            }
        }
    }

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchCameraId) {
                _torchEnabled.value = enabled
            }
        }
    }

    init {
        ensureNotificationChannel()
        findTorchCamera()
        registerBatteryObserver()
        registerTorchCallback()
    }

    private fun readInitialBattery(): BatterySnapshot {
        val intent = appContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        return if (intent != null) parseBattery(intent) else BatterySnapshot(percent = 100, isCharging = false)
    }

    private fun parseBattery(intent: Intent): BatterySnapshot {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val pct = if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else 85
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return BatterySnapshot(percent = pct, isCharging = charging)
    }

    private fun registerBatteryObserver() {
        if (batteryReceiverRegistered) return
        runCatching {
            ContextCompat.registerReceiver(
                appContext,
                batteryReceiver,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            batteryReceiverRegistered = true
        }
    }

    private fun findTorchCamera() {
        runCatching {
            val manager = cameraManager ?: return
            torchCameraId = manager.cameraIdList.firstOrNull { id ->
                val chars = manager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            }
        }
    }

    private fun registerTorchCallback() {
        runCatching {
            cameraManager?.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        }
    }

    fun toggleTorch(): Result<Boolean> {
        val manager = cameraManager ?: return Result.failure(IllegalStateException("Sin cámara disponible"))
        val camId = torchCameraId ?: return Result.failure(IllegalStateException("Este dispositivo no tiene flash"))
        return runCatching {
            val next = !_torchEnabled.value
            manager.setTorchMode(camId, next)
            _torchEnabled.value = next
            next
        }
    }

    fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                appContext.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = appContext.getString(R.string.notification_channel_desc)
            }
            notificationManager?.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(appContext).areNotificationsEnabled()
        }
    }

    fun postSystemNotification(notificationId: Int, title: String, message: String, sourceApp: String): Boolean {
        if (!hasNotificationPermission()) return false
        return runCatching {
            val launchIntent = Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                appContext,
                notificationId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("$sourceApp • $title")
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    appContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return false
            }
            try {
                NotificationManagerCompat.from(appContext).notify(notificationId, notification)
                true
            } catch (_: SecurityException) {
                false
            }
        }.getOrDefault(false)
    }

    fun openAndroidNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
        startIntentSafe(context, intent, fallback = Intent(Settings.ACTION_SETTINGS))
    }

    fun openDoNotDisturbSettings(context: Context) {
        val primary = Intent("android.settings.ZEN_MODE_SETTINGS")
        val secondary = Intent(Settings.ACTION_SOUND_SETTINGS)
        startIntentSafe(context, primary, fallback = secondary)
    }

    fun launchSystemShortcut(context: Context, shortcut: ShortcutEntity): Boolean {
        val type = runCatching { ShortcutType.valueOf(shortcut.typeName) }.getOrDefault(ShortcutType.SETTINGS)
        val payload = shortcut.payload.trim()
        val intent = when (type) {
            ShortcutType.CAMERA -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
            ShortcutType.DIAL -> Intent(Intent.ACTION_DIAL).apply {
                if (payload.isNotEmpty()) data = "tel:$payload".toUri()
            }
            ShortcutType.SMS -> Intent(Intent.ACTION_SENDTO).apply {
                data = (if (payload.isNotEmpty()) "smsto:$payload" else "smsto:").toUri()
            }
            ShortcutType.EMAIL -> Intent(Intent.ACTION_SENDTO).apply {
                data = (if (payload.isNotEmpty()) "mailto:$payload" else "mailto:").toUri()
            }
            ShortcutType.WEB -> {
                val url = when {
                    payload.startsWith("http://") || payload.startsWith("https://") -> payload
                    payload.isNotEmpty() -> "https://$payload"
                    else -> "https://developer.android.com"
                }
                Intent(Intent.ACTION_VIEW, url.toUri())
            }
            ShortcutType.WIFI -> Intent(Settings.ACTION_WIFI_SETTINGS)
            ShortcutType.BLUETOOTH -> Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
            ShortcutType.SOUND -> Intent(Settings.ACTION_SOUND_SETTINGS)
            ShortcutType.NOTIFICATIONS -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
            } else {
                Intent(Settings.ACTION_SETTINGS)
            }
            ShortcutType.DISPLAY -> Intent(Settings.ACTION_DISPLAY_SETTINGS)
            ShortcutType.SETTINGS -> Intent(Settings.ACTION_SETTINGS)
            ShortcutType.ALARMS -> Intent(AlarmClock.ACTION_SHOW_ALARMS)
            ShortcutType.MAPS -> {
                val query = if (payload.isNotEmpty()) Uri.encode(payload) else "Madrid"
                Intent(Intent.ACTION_VIEW, "geo:0,0?q=$query".toUri())
            }
            ShortcutType.CALENDAR -> Intent(Intent.ACTION_INSERT).apply {
                data = CalendarContract.Events.CONTENT_URI
            }
            ShortcutType.TORCH, ShortcutType.TIMER, ShortcutType.FOCUS -> return false
        }
        return startIntentSafe(context, intent, fallback = Intent(Settings.ACTION_SETTINGS))
    }

    private fun startIntentSafe(context: Context, primary: Intent, fallback: Intent? = null): Boolean {
        val candidates = listOfNotNull(primary, fallback)
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val launched = runCatching {
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (launched) return true
        }
        return false
    }

    companion object {
        const val CHANNEL_ID = "isla_dinamica_alerts"
    }
}
