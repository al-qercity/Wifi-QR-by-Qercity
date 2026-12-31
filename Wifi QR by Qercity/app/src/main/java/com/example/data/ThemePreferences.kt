package com.example.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.DefaultAccentColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "wifi_qr_theme_prefs",
)

/**
 * Persists only the user's chosen accent color ARGB value.
 * Wi-Fi network names and passwords are never persisted here or anywhere else.
 */
class ThemePreferences(private val context: Context) {

    private val accentColorKey = intPreferencesKey("accent_color_argb")

    val accentColorFlow: Flow<Color> = context.themeDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            prefs[accentColorKey]?.let { Color(it) } ?: DefaultAccentColor
        }

    suspend fun setAccentColor(color: Color) {
        val opaqueColor = color.copy(alpha = 1f)
        context.themeDataStore.edit { prefs ->
            prefs[accentColorKey] = opaqueColor.toArgb()
        }
    }

    suspend fun resetToDefault() {
        context.themeDataStore.edit { prefs ->
            prefs.remove(accentColorKey)
        }
    }
}
