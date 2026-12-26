package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.DefaultSeedData
import com.example.data.local.IslandAlertEntity
import com.example.data.local.IslandPreferences
import com.example.data.local.NotificationRuleEntity
import com.example.data.local.ShortcutEntity
import com.example.ui.model.IslandStylePrefs
import kotlinx.coroutines.flow.Flow

class IslandRepository(
    database: AppDatabase,
    private val preferences: IslandPreferences
) {
    private val shortcutDao = database.shortcutDao()
    private val ruleDao = database.notificationRuleDao()
    private val alertDao = database.islandAlertDao()

    val shortcuts: Flow<List<ShortcutEntity>> = shortcutDao.observeAll()
    val rules: Flow<List<NotificationRuleEntity>> = ruleDao.observeAll()
    val alerts: Flow<List<IslandAlertEntity>> = alertDao.observeAll()
    val stylePrefs: Flow<IslandStylePrefs> = preferences.stylePrefsFlow

    suspend fun ensureSeeded() {
        if (shortcutDao.count() == 0) {
            shortcutDao.insertAll(DefaultSeedData.defaultShortcuts())
        }
        if (ruleDao.count() == 0) {
            ruleDao.insertAll(DefaultSeedData.defaultRules())
        }
        if (alertDao.count() == 0) {
            alertDao.insertAll(DefaultSeedData.defaultAlerts())
        }
    }

    suspend fun saveShortcut(shortcut: ShortcutEntity) {
        if (shortcut.id == 0) shortcutDao.insert(shortcut) else shortcutDao.update(shortcut)
    }

    suspend fun updateShortcuts(shortcuts: List<ShortcutEntity>) {
        shortcutDao.updateAll(shortcuts)
    }

    suspend fun deleteShortcut(shortcut: ShortcutEntity) {
        shortcutDao.delete(shortcut)
    }

    suspend fun saveRule(rule: NotificationRuleEntity) {
        if (rule.id == 0) ruleDao.insert(rule) else ruleDao.update(rule)
    }

    suspend fun findRuleByApp(appName: String): NotificationRuleEntity? =
        ruleDao.findByName(appName)

    suspend fun deleteRule(rule: NotificationRuleEntity) {
        ruleDao.delete(rule)
    }

    suspend fun insertAlert(alert: IslandAlertEntity): Long = alertDao.insert(alert)

    suspend fun markAlertRead(id: Int) = alertDao.markRead(id)

    suspend fun markAllAlertsRead() = alertDao.markAllRead()

    suspend fun deleteAlertById(id: Int) = alertDao.deleteById(id)

    suspend fun deleteReadAlerts() = alertDao.deleteRead()

    suspend fun updateStyle(transform: (IslandStylePrefs) -> IslandStylePrefs) {
        preferences.updateStyle(transform)
    }

    suspend fun resetStyle() = preferences.resetStyle()
}
