package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shortcuts")
data class ShortcutEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String,
    val typeName: String,
    val iconName: String,
    val colorKey: String,
    val payload: String = "",
    val isPinned: Boolean = true,
    val sortOrder: Int = 0
)

@Entity(tableName = "notification_rules")
data class NotificationRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val appName: String,
    val categoryName: String,
    val iconName: String,
    val colorKey: String,
    val deliveryModeName: String,
    val isPriority: Boolean = false,
    val isCustom: Boolean = false
)

@Entity(tableName = "island_alerts")
data class IslandAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sourceApp: String,
    val title: String,
    val message: String,
    val categoryName: String,
    val iconName: String,
    val colorKey: String,
    val deliveredModeName: String,
    val isRead: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)
