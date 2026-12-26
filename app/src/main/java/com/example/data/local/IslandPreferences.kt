package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.model.AnimationPreset
import com.example.ui.model.IslandStylePrefs
import com.example.ui.model.IslandThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.islandDataStore by preferencesDataStore(name = "isla_preferences")

class IslandPreferences(private val context: Context) {
    private object Keys {
        val WIDTH_DP = floatPreferencesKey("width_dp")
        val HEIGHT_DP = floatPreferencesKey("height_dp")
        val CORNER_RADIUS_DP = floatPreferencesKey("corner_radius_dp")
        val TOP_OFFSET_DP = floatPreferencesKey("top_offset_dp")
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val ANIMATION_PRESET = stringPreferencesKey("animation_preset")
        val AUTO_COLLAPSE_SECONDS = intPreferencesKey("auto_collapse_seconds")
        val SHOW_CLOCK = booleanPreferencesKey("show_clock")
        val SHOW_BATTERY = booleanPreferencesKey("show_battery")
        val AMBIENT_GLOW = booleanPreferencesKey("ambient_glow")
        val HAPTICS = booleanPreferencesKey("haptics")
        val ONLY_IN_ISLAND_GLOBAL = booleanPreferencesKey("only_in_island_global")
    }

    val stylePrefsFlow: Flow<IslandStylePrefs> = context.islandDataStore.data.map { prefs ->
        IslandStylePrefs(
            widthDp = prefs[Keys.WIDTH_DP] ?: 152f,
            heightDp = prefs[Keys.HEIGHT_DP] ?: 38f,
            cornerRadiusDp = prefs[Keys.CORNER_RADIUS_DP] ?: 24f,
            topOffsetDp = prefs[Keys.TOP_OFFSET_DP] ?: 6f,
            themePreset = IslandThemePreset.fromId(prefs[Keys.THEME_PRESET] ?: "sapphire"),
            animationPreset = AnimationPreset.fromId(prefs[Keys.ANIMATION_PRESET] ?: "spring"),
            autoCollapseSeconds = prefs[Keys.AUTO_COLLAPSE_SECONDS] ?: 5,
            showClockInIdle = prefs[Keys.SHOW_CLOCK] ?: true,
            showBatteryInIdle = prefs[Keys.SHOW_BATTERY] ?: true,
            ambientGlow = prefs[Keys.AMBIENT_GLOW] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            onlyInIslandGlobal = prefs[Keys.ONLY_IN_ISLAND_GLOBAL] ?: true
        )
    }

    suspend fun updateStyle(transform: (IslandStylePrefs) -> IslandStylePrefs) {
        context.islandDataStore.edit { prefs ->
            val current = IslandStylePrefs(
                widthDp = prefs[Keys.WIDTH_DP] ?: 152f,
                heightDp = prefs[Keys.HEIGHT_DP] ?: 38f,
                cornerRadiusDp = prefs[Keys.CORNER_RADIUS_DP] ?: 24f,
                topOffsetDp = prefs[Keys.TOP_OFFSET_DP] ?: 6f,
                themePreset = IslandThemePreset.fromId(prefs[Keys.THEME_PRESET] ?: "sapphire"),
                animationPreset = AnimationPreset.fromId(prefs[Keys.ANIMATION_PRESET] ?: "spring"),
                autoCollapseSeconds = prefs[Keys.AUTO_COLLAPSE_SECONDS] ?: 5,
                showClockInIdle = prefs[Keys.SHOW_CLOCK] ?: true,
                showBatteryInIdle = prefs[Keys.SHOW_BATTERY] ?: true,
                ambientGlow = prefs[Keys.AMBIENT_GLOW] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
                onlyInIslandGlobal = prefs[Keys.ONLY_IN_ISLAND_GLOBAL] ?: true
            )
            val updated = transform(current)
            prefs[Keys.WIDTH_DP] = updated.widthDp
            prefs[Keys.HEIGHT_DP] = updated.heightDp
            prefs[Keys.CORNER_RADIUS_DP] = updated.cornerRadiusDp
            prefs[Keys.TOP_OFFSET_DP] = updated.topOffsetDp
            prefs[Keys.THEME_PRESET] = updated.themePreset.id
            prefs[Keys.ANIMATION_PRESET] = updated.animationPreset.id
            prefs[Keys.AUTO_COLLAPSE_SECONDS] = updated.autoCollapseSeconds
            prefs[Keys.SHOW_CLOCK] = updated.showClockInIdle
            prefs[Keys.SHOW_BATTERY] = updated.showBatteryInIdle
            prefs[Keys.AMBIENT_GLOW] = updated.ambientGlow
            prefs[Keys.HAPTICS] = updated.hapticsEnabled
            prefs[Keys.ONLY_IN_ISLAND_GLOBAL] = updated.onlyInIslandGlobal
        }
    }

    suspend fun resetStyle() {
        updateStyle { current ->
            IslandStylePrefs(onlyInIslandGlobal = current.onlyInIslandGlobal)
        }
    }
}
