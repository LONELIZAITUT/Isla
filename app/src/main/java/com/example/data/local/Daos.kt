package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ShortcutDao {
    @Query("SELECT * FROM shortcuts ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<ShortcutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ShortcutEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ShortcutEntity>)

    @Update
    suspend fun update(item: ShortcutEntity)

    @Update
    suspend fun updateAll(items: List<ShortcutEntity>)

    @Delete
    suspend fun delete(item: ShortcutEntity)

    @Query("SELECT COUNT(*) FROM shortcuts")
    suspend fun count(): Int
}

@Dao
interface NotificationRuleDao {
    @Query("SELECT * FROM notification_rules ORDER BY isPriority DESC, appName ASC")
    fun observeAll(): Flow<List<NotificationRuleEntity>>

    @Query("SELECT * FROM notification_rules WHERE LOWER(appName) = LOWER(:appName) LIMIT 1")
    suspend fun findByName(appName: String): NotificationRuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rule: NotificationRuleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<NotificationRuleEntity>)

    @Update
    suspend fun update(rule: NotificationRuleEntity)

    @Delete
    suspend fun delete(rule: NotificationRuleEntity)

    @Query("SELECT COUNT(*) FROM notification_rules")
    suspend fun count(): Int
}

@Dao
interface IslandAlertDao {
    @Query("SELECT * FROM island_alerts ORDER BY timestampMs DESC")
    fun observeAll(): Flow<List<IslandAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(alert: IslandAlertEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(alerts: List<IslandAlertEntity>)

    @Query("UPDATE island_alerts SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Int)

    @Query("UPDATE island_alerts SET isRead = 1")
    suspend fun markAllRead()

    @Query("DELETE FROM island_alerts WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM island_alerts WHERE isRead = 1")
    suspend fun deleteRead()

    @Query("SELECT COUNT(*) FROM island_alerts")
    suspend fun count(): Int
}
