package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameSpaceDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "game_space_settings"
)

data class GlobalSpaceSettings(
    val selectedPackage: String = "com.dts.freefireth",
    val activeStylePreset: String = "Cyber Cyan",
    val hapticsEnabled: Boolean = true,
    val showFpsInHud: Boolean = true,
    val showTempInHud: Boolean = true,
    val showPingInHud: Boolean = true,
    val sidebarSideRight: Boolean = false,
    val autoCleanRamOnLaunch: Boolean = true,
    val sidebarOpacityPercent: Int = 92
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_PACKAGE = stringPreferencesKey("selected_package")
        val ACTIVE_STYLE_PRESET = stringPreferencesKey("active_style_preset")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SHOW_FPS_HUD = booleanPreferencesKey("show_fps_hud")
        val SHOW_TEMP_HUD = booleanPreferencesKey("show_temp_hud")
        val SHOW_PING_HUD = booleanPreferencesKey("show_ping_hud")
        val SIDEBAR_SIDE_RIGHT = booleanPreferencesKey("sidebar_side_right")
        val AUTO_CLEAN_RAM = booleanPreferencesKey("auto_clean_ram")
        val SIDEBAR_OPACITY = intPreferencesKey("sidebar_opacity")
    }

    val settingsFlow: Flow<GlobalSpaceSettings> = context.gameSpaceDataStore.data.map { prefs ->
        GlobalSpaceSettings(
            selectedPackage = prefs[Keys.SELECTED_PACKAGE] ?: "com.dts.freefireth",
            activeStylePreset = prefs[Keys.ACTIVE_STYLE_PRESET] ?: "Cyber Cyan",
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            showFpsInHud = prefs[Keys.SHOW_FPS_HUD] ?: true,
            showTempInHud = prefs[Keys.SHOW_TEMP_HUD] ?: true,
            showPingInHud = prefs[Keys.SHOW_PING_HUD] ?: true,
            sidebarSideRight = prefs[Keys.SIDEBAR_SIDE_RIGHT] ?: false,
            autoCleanRamOnLaunch = prefs[Keys.AUTO_CLEAN_RAM] ?: true,
            sidebarOpacityPercent = prefs[Keys.SIDEBAR_OPACITY] ?: 92
        )
    }

    suspend fun setSelectedPackage(packageName: String) {
        context.gameSpaceDataStore.edit { it[Keys.SELECTED_PACKAGE] = packageName }
    }

    suspend fun updateBooleanSetting(keyName: String, value: Boolean) {
        context.gameSpaceDataStore.edit { prefs ->
            when (keyName) {
                "haptics" -> prefs[Keys.HAPTICS_ENABLED] = value
                "fps_hud" -> prefs[Keys.SHOW_FPS_HUD] = value
                "temp_hud" -> prefs[Keys.SHOW_TEMP_HUD] = value
                "ping_hud" -> prefs[Keys.SHOW_PING_HUD] = value
                "sidebar_right" -> prefs[Keys.SIDEBAR_SIDE_RIGHT] = value
                "auto_clean" -> prefs[Keys.AUTO_CLEAN_RAM] = value
            }
        }
    }

    suspend fun setSidebarOpacity(opacity: Int) {
        context.gameSpaceDataStore.edit {
            it[Keys.SIDEBAR_OPACITY] = opacity.coerceIn(45, 100)
        }
    }

    suspend fun setStylePreset(preset: String) {
        context.gameSpaceDataStore.edit { it[Keys.ACTIVE_STYLE_PRESET] = preset }
    }
}
