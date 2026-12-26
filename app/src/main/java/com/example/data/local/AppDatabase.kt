package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ui.model.AlertCategory
import com.example.ui.model.DeliveryMode
import com.example.ui.model.ShortcutType

@Database(
    entities = [
        ShortcutEntity::class,
        NotificationRuleEntity::class,
        IslandAlertEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun shortcutDao(): ShortcutDao
    abstract fun notificationRuleDao(): NotificationRuleDao
    abstract fun islandAlertDao(): IslandAlertDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "isla_dinamica.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object DefaultSeedData {
    fun defaultShortcuts(): List<ShortcutEntity> = listOf(
        ShortcutEntity(
            label = "Linterna",
            typeName = ShortcutType.TORCH.name,
            iconName = "flashlight",
            colorKey = "amber",
            isPinned = true,
            sortOrder = 0
        ),
        ShortcutEntity(
            label = "Cámara",
            typeName = ShortcutType.CAMERA.name,
            iconName = "camera",
            colorKey = "sapphire",
            isPinned = true,
            sortOrder = 1
        ),
        ShortcutEntity(
            label = "Temporizador",
            typeName = ShortcutType.TIMER.name,
            iconName = "timer",
            colorKey = "cyan",
            isPinned = true,
            sortOrder = 2
        ),
        ShortcutEntity(
            label = "Enfoque",
            typeName = ShortcutType.FOCUS.name,
            iconName = "focus",
            colorKey = "emerald",
            isPinned = true,
            sortOrder = 3
        ),
        ShortcutEntity(
            label = "Teléfono",
            typeName = ShortcutType.DIAL.name,
            iconName = "phone",
            colorKey = "emerald",
            payload = "",
            isPinned = true,
            sortOrder = 4
        ),
        ShortcutEntity(
            label = "Wi-Fi",
            typeName = ShortcutType.WIFI.name,
            iconName = "wifi",
            colorKey = "sapphire",
            isPinned = true,
            sortOrder = 5
        ),
        ShortcutEntity(
            label = "Bluetooth",
            typeName = ShortcutType.BLUETOOTH.name,
            iconName = "bluetooth",
            colorKey = "violet",
            isPinned = true,
            sortOrder = 6
        ),
        ShortcutEntity(
            label = "Alarmas",
            typeName = ShortcutType.ALARMS.name,
            iconName = "alarm",
            colorKey = "amber",
            isPinned = true,
            sortOrder = 7
        ),
        ShortcutEntity(
            label = "Mensajes",
            typeName = ShortcutType.SMS.name,
            iconName = "message",
            colorKey = "cyan",
            isPinned = false,
            sortOrder = 8
        ),
        ShortcutEntity(
            label = "Ajustes",
            typeName = ShortcutType.SETTINGS.name,
            iconName = "settings",
            colorKey = "titanium",
            isPinned = false,
            sortOrder = 9
        )
    )

    fun defaultRules(): List<NotificationRuleEntity> = listOf(
        NotificationRuleEntity(
            appName = "WhatsApp",
            categoryName = AlertCategory.MESSAGES.name,
            iconName = "message",
            colorKey = "emerald",
            deliveryModeName = DeliveryMode.ISLAND_ONLY.name,
            isPriority = true
        ),
        NotificationRuleEntity(
            appName = "Mensajes",
            categoryName = AlertCategory.MESSAGES.name,
            iconName = "sms",
            colorKey = "cyan",
            deliveryModeName = DeliveryMode.ISLAND_ONLY.name,
            isPriority = true
        ),
        NotificationRuleEntity(
            appName = "Correo",
            categoryName = AlertCategory.PRIORITY.name,
            iconName = "mail",
            colorKey = "sapphire",
            deliveryModeName = DeliveryMode.ISLAND_ONLY.name
        ),
        NotificationRuleEntity(
            appName = "Instagram",
            categoryName = AlertCategory.MESSAGES.name,
            iconName = "bell",
            colorKey = "coral",
            deliveryModeName = DeliveryMode.BLOCKED.name
        ),
        NotificationRuleEntity(
            appName = "Calendario",
            categoryName = AlertCategory.PRIORITY.name,
            iconName = "calendar",
            colorKey = "amber",
            deliveryModeName = DeliveryMode.ALLOW_SYSTEM.name,
            isPriority = true
        ),
        NotificationRuleEntity(
            appName = "Enfoque",
            categoryName = AlertCategory.FOCUS.name,
            iconName = "focus",
            colorKey = "violet",
            deliveryModeName = DeliveryMode.ISLAND_ONLY.name
        ),
        NotificationRuleEntity(
            appName = "Música",
            categoryName = AlertCategory.MEDIA.name,
            iconName = "music",
            colorKey = "violet",
            deliveryModeName = DeliveryMode.ISLAND_ONLY.name
        ),
        NotificationRuleEntity(
            appName = "Sistema",
            categoryName = AlertCategory.SYSTEM.name,
            iconName = "shield",
            colorKey = "titanium",
            deliveryModeName = DeliveryMode.ISLAND_ONLY.name
        )
    )

    fun defaultAlerts(): List<IslandAlertEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            IslandAlertEntity(
                sourceApp = "Sistema",
                title = "Isla Dinámica lista",
                message = "Toca la cápsula superior para expandir tus alertas privadas y accesos rápidos.",
                categoryName = AlertCategory.SYSTEM.name,
                iconName = "shield",
                colorKey = "sapphire",
                deliveredModeName = DeliveryMode.ISLAND_ONLY.name,
                isRead = false,
                timestampMs = now - 60_000L
            ),
            IslandAlertEntity(
                sourceApp = "Enfoque",
                title = "Modo Solo en la Isla activo",
                message = "Las alertas de prueba se guardan aquí sin interrumpir la barra del sistema.",
                categoryName = AlertCategory.FOCUS.name,
                iconName = "focus",
                colorKey = "emerald",
                deliveredModeName = DeliveryMode.ISLAND_ONLY.name,
                isRead = false,
                timestampMs = now - 5 * 60_000L
            ),
            IslandAlertEntity(
                sourceApp = "Calendario",
                title = "Recordatorio de prueba",
                message = "Revisa tus accesos directos favoritos y el ajuste vertical de la cápsula.",
                categoryName = AlertCategory.PRIORITY.name,
                iconName = "calendar",
                colorKey = "amber",
                deliveredModeName = DeliveryMode.ALLOW_SYSTEM.name,
                isRead = true,
                timestampMs = now - 25 * 60_000L
            )
        )
    }
}
