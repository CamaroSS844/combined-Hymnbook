package com.methodist_ndebele_hymnal.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class AppFontFamily(val displayName: String) {
    SOURCE_SANS("Source Sans"),
    INTER("Inter"),
    ROBOTO_CONDENSED("Roboto Condensed"),
    PLAYFAIR_DISPLAY("Playfair Display"),
    SERIF("Serif"),
    SANS_SERIF("Sans-Serif")
}

data class ReaderPreferences(
    val fontSizeSp: Int = 18,
    val fontFamily: AppFontFamily = AppFontFamily.SOURCE_SANS,
    val lineSpacingMultiplier: Float = 1.35f,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val activeCollectionId: String = "ndebele",
    val keepScreenOn: Boolean = true
)

class PreferencesRepository(private val context: Context) {
    private object PreferencesKeys {
        val FONT_SIZE = intPreferencesKey("font_size")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val LINE_SPACING = floatPreferencesKey("line_spacing")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACTIVE_COLLECTION = stringPreferencesKey("active_collection")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    }

    val readerPreferences: Flow<ReaderPreferences> = context.dataStore.data.map { preferences ->
        val fontSize = preferences[PreferencesKeys.FONT_SIZE] ?: 18
        val fontFamilyName = preferences[PreferencesKeys.FONT_FAMILY] ?: AppFontFamily.SOURCE_SANS.name
        val lineSpacing = preferences[PreferencesKeys.LINE_SPACING] ?: 1.35f
        val themeModeName = preferences[PreferencesKeys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val activeCollection = preferences[PreferencesKeys.ACTIVE_COLLECTION] ?: "ndebele"
        val keepScreenOn = preferences[PreferencesKeys.KEEP_SCREEN_ON] ?: true

        val fontFamily = try {
            AppFontFamily.valueOf(fontFamilyName)
        } catch (_: Exception) {
            AppFontFamily.SOURCE_SANS
        }

        val themeMode = try {
            ThemeMode.valueOf(themeModeName)
        } catch (_: Exception) {
            ThemeMode.SYSTEM
        }

        ReaderPreferences(
            fontSizeSp = fontSize.coerceIn(15, 28),
            fontFamily = fontFamily,
            lineSpacingMultiplier = lineSpacing,
            themeMode = themeMode,
            activeCollectionId = activeCollection,
            keepScreenOn = keepScreenOn
        )
    }

    val activeCollectionId: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.ACTIVE_COLLECTION] ?: "ndebele"
    }

    suspend fun setActiveCollectionId(collectionId: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ACTIVE_COLLECTION] = collectionId
        }
    }

    suspend fun setFontSize(size: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FONT_SIZE] = size.coerceIn(15, 28)
        }
    }

    suspend fun setFontFamily(fontFamily: AppFontFamily) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FONT_FAMILY] = fontFamily.name
        }
    }

    suspend fun setLineSpacing(multiplier: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LINE_SPACING] = multiplier
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = mode.name
        }
    }

    suspend fun setKeepScreenOn(keepScreenOn: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEEP_SCREEN_ON] = keepScreenOn
        }
    }
}
