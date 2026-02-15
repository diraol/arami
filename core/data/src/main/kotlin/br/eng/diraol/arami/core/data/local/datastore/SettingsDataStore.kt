package br.eng.diraol.arami.core.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import br.eng.diraol.arami.core.domain.model.AppListDisplayMode
import br.eng.diraol.arami.core.domain.model.ClockStyle
import br.eng.diraol.arami.core.domain.model.ThemeMode
import br.eng.diraol.arami.core.domain.model.UserSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "arami_settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val FONT_SIZE = floatPreferencesKey("font_size")
        val MONOCHROME_ENABLED = booleanPreferencesKey("monochrome_enabled")
        val APP_LIST_DISPLAY_MODE = stringPreferencesKey("app_list_display_mode")
        val DEFAULT_PHONE_PACKAGE = stringPreferencesKey("default_phone_package")
        val DEFAULT_CAMERA_PACKAGE = stringPreferencesKey("default_camera_package")
        val DEFAULT_BROWSER_PACKAGE = stringPreferencesKey("default_browser_package")
    }

    val userSettings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            clockStyle = prefs[Keys.CLOCK_STYLE]?.let { runCatching { ClockStyle.valueOf(it) }.getOrNull() }
                ?: ClockStyle.DIGITAL_LARGE,
            fontSize = prefs[Keys.FONT_SIZE] ?: 16f,
            isMonochromeEnabled = prefs[Keys.MONOCHROME_ENABLED] ?: false,
            appListDisplayMode = prefs[Keys.APP_LIST_DISPLAY_MODE]?.let {
                runCatching { AppListDisplayMode.valueOf(it) }.getOrNull()
            } ?: AppListDisplayMode.TEXT_ONLY,
            defaultPhonePackage = prefs[Keys.DEFAULT_PHONE_PACKAGE],
            defaultCameraPackage = prefs[Keys.DEFAULT_CAMERA_PACKAGE],
            defaultBrowserPackage = prefs[Keys.DEFAULT_BROWSER_PACKAGE],
        )
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateClockStyle(style: ClockStyle) {
        context.dataStore.edit { it[Keys.CLOCK_STYLE] = style.name }
    }

    suspend fun updateFontSize(size: Float) {
        context.dataStore.edit { it[Keys.FONT_SIZE] = size }
    }

    suspend fun updateMonochromeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MONOCHROME_ENABLED] = enabled }
    }

    suspend fun updateAppListDisplayMode(mode: AppListDisplayMode) {
        context.dataStore.edit { it[Keys.APP_LIST_DISPLAY_MODE] = mode.name }
    }

    suspend fun updateDefaultPhonePackage(packageName: String?) {
        context.dataStore.edit {
            if (packageName != null) it[Keys.DEFAULT_PHONE_PACKAGE] = packageName
            else it.remove(Keys.DEFAULT_PHONE_PACKAGE)
        }
    }

    suspend fun updateDefaultCameraPackage(packageName: String?) {
        context.dataStore.edit {
            if (packageName != null) it[Keys.DEFAULT_CAMERA_PACKAGE] = packageName
            else it.remove(Keys.DEFAULT_CAMERA_PACKAGE)
        }
    }

    suspend fun updateDefaultBrowserPackage(packageName: String?) {
        context.dataStore.edit {
            if (packageName != null) it[Keys.DEFAULT_BROWSER_PACKAGE] = packageName
            else it.remove(Keys.DEFAULT_BROWSER_PACKAGE)
        }
    }
}
