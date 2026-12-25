package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.naamDataStore: DataStore<Preferences> by preferencesDataStore(name = "naamjapper_prefs")

enum class CounterAppearance(val id: String, val label: String) {
    LOTUS_RING("lotus_ring", "Lotus Ring"),
    BEAD_MALA("bead_mala", "108 Mala"),
    MINIMAL_ARC("minimal_arc", "Minimal Arc");

    companion object {
        fun fromId(id: String): CounterAppearance = entries.firstOrNull { it.id == id } ?: LOTUS_RING
    }
}

data class UserPreferences(
    val hourlyEnabled: Boolean = true,
    val startHour: Int = 0, // 0 = All 24 Hours
    val themeId: String = "rose_garden",
    val customWallpaperUri: String? = null,
    val customBgColorHex: Long? = null,
    val customRingColorHex: Long? = null,
    val customButtonColorHex: Long? = null,
    val fontStyleId: String = "serif_elegant",
    val counterStyleId: String = CounterAppearance.LOTUS_RING.id,
    val mantraText: String = "Radhe Radhe",
    val subtitleText: String = "Sri Vrindavan Dham · Hourly Sadhana",
    val flowerAnimationEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val allowedPackages: Set<String> = DEFAULT_ALLOWED_PACKAGES,
    val strictFocusEnabled: Boolean = true,
) {
    companion object {
        const val WHATSAPP_PACKAGE = "com.whatsapp"
        const val WHATSAPP_BUSINESS_PACKAGE = "com.whatsapp.w4b"
        val DEFAULT_ALLOWED_PACKAGES: Set<String> = setOf(
            WHATSAPP_PACKAGE,
            WHATSAPP_BUSINESS_PACKAGE,
        )
    }
}

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val HOURLY_ENABLED = booleanPreferencesKey("hourly_enabled")
        val START_HOUR = intPreferencesKey("start_hour")
        val THEME_ID = stringPreferencesKey("theme_id")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val CUSTOM_BG_HEX = longPreferencesKey("custom_bg_hex")
        val CUSTOM_RING_HEX = longPreferencesKey("custom_ring_hex")
        val CUSTOM_BUTTON_HEX = longPreferencesKey("custom_button_hex")
        val FONT_STYLE_ID = stringPreferencesKey("font_style_id")
        val COUNTER_STYLE_ID = stringPreferencesKey("counter_style_id")
        val MANTRA_TEXT = stringPreferencesKey("mantra_text")
        val SUBTITLE_TEXT = stringPreferencesKey("subtitle_text")
        val FLOWER_ANIM = booleanPreferencesKey("flower_animation_enabled")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val ALLOWED_PACKAGES = stringSetPreferencesKey("allowed_packages")
        val STRICT_FOCUS = booleanPreferencesKey("strict_focus_enabled")
    }

    val preferencesFlow: Flow<UserPreferences> = context.naamDataStore.data.map { prefs ->
        UserPreferences(
            hourlyEnabled = prefs[Keys.HOURLY_ENABLED] ?: true,
            startHour = prefs[Keys.START_HOUR] ?: 0,
            themeId = prefs[Keys.THEME_ID] ?: "rose_garden",
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            customBgColorHex = prefs[Keys.CUSTOM_BG_HEX],
            customRingColorHex = prefs[Keys.CUSTOM_RING_HEX],
            customButtonColorHex = prefs[Keys.CUSTOM_BUTTON_HEX],
            fontStyleId = prefs[Keys.FONT_STYLE_ID] ?: "serif_elegant",
            counterStyleId = prefs[Keys.COUNTER_STYLE_ID] ?: CounterAppearance.LOTUS_RING.id,
            mantraText = prefs[Keys.MANTRA_TEXT] ?: "Radhe Radhe",
            subtitleText = prefs[Keys.SUBTITLE_TEXT] ?: "Sri Vrindavan Dham · Hourly Sadhana",
            flowerAnimationEnabled = prefs[Keys.FLOWER_ANIM] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            soundEnabled = prefs[Keys.SOUND] ?: true,
            allowedPackages = prefs[Keys.ALLOWED_PACKAGES] ?: UserPreferences.DEFAULT_ALLOWED_PACKAGES,
            strictFocusEnabled = prefs[Keys.STRICT_FOCUS] ?: true,
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun setHourlyEnabled(enabled: Boolean) {
        context.naamDataStore.edit { it[Keys.HOURLY_ENABLED] = enabled }
    }

    suspend fun setStartHour(hour: Int) {
        context.naamDataStore.edit { it[Keys.START_HOUR] = hour.coerceIn(0, 23) }
    }

    suspend fun setThemeId(themeId: String) {
        context.naamDataStore.edit {
            it[Keys.THEME_ID] = themeId
            it.remove(Keys.CUSTOM_BG_HEX)
            it.remove(Keys.CUSTOM_RING_HEX)
            it.remove(Keys.CUSTOM_BUTTON_HEX)
        }
    }

    suspend fun setCustomWallpaperUri(uri: String?) {
        context.naamDataStore.edit {
            if (uri.isNullOrBlank()) it.remove(Keys.CUSTOM_WALLPAPER_URI)
            else it[Keys.CUSTOM_WALLPAPER_URI] = uri
        }
    }

    suspend fun setCustomBgColor(hex: Long?) {
        context.naamDataStore.edit {
            if (hex == null) it.remove(Keys.CUSTOM_BG_HEX) else it[Keys.CUSTOM_BG_HEX] = hex
        }
    }

    suspend fun setCustomRingColor(hex: Long?) {
        context.naamDataStore.edit {
            if (hex == null) it.remove(Keys.CUSTOM_RING_HEX) else it[Keys.CUSTOM_RING_HEX] = hex
        }
    }

    suspend fun setCustomButtonColor(hex: Long?) {
        context.naamDataStore.edit {
            if (hex == null) it.remove(Keys.CUSTOM_BUTTON_HEX) else it[Keys.CUSTOM_BUTTON_HEX] = hex
        }
    }

    suspend fun setFontStyleId(id: String) {
        context.naamDataStore.edit { it[Keys.FONT_STYLE_ID] = id }
    }

    suspend fun setCounterStyleId(id: String) {
        context.naamDataStore.edit { it[Keys.COUNTER_STYLE_ID] = id }
    }

    suspend fun setMantraText(text: String) {
        val cleaned = text.trim().ifEmpty { "Radhe Radhe" }.take(32)
        context.naamDataStore.edit { it[Keys.MANTRA_TEXT] = cleaned }
    }

    suspend fun setSubtitleText(text: String) {
        val cleaned = text.trim().ifEmpty { "Hourly Sadhana" }.take(56)
        context.naamDataStore.edit { it[Keys.SUBTITLE_TEXT] = cleaned }
    }

    suspend fun setFlowerAnimationEnabled(enabled: Boolean) {
        context.naamDataStore.edit { it[Keys.FLOWER_ANIM] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.naamDataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.naamDataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun setStrictFocusEnabled(enabled: Boolean) {
        context.naamDataStore.edit { it[Keys.STRICT_FOCUS] = enabled }
    }

    suspend fun setPackageAllowed(packageName: String, allowed: Boolean) {
        context.naamDataStore.edit { prefs ->
            val current = (prefs[Keys.ALLOWED_PACKAGES] ?: UserPreferences.DEFAULT_ALLOWED_PACKAGES).toMutableSet()
            if (allowed) current.add(packageName) else current.remove(packageName)
            prefs[Keys.ALLOWED_PACKAGES] = current
        }
    }
}
