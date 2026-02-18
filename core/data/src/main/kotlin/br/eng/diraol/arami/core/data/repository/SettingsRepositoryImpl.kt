package br.eng.diraol.arami.core.data.repository

import br.eng.diraol.arami.core.data.local.datastore.SettingsDataStore
import br.eng.diraol.arami.core.domain.model.AppListDisplayMode
import br.eng.diraol.arami.core.domain.model.ClockStyle
import br.eng.diraol.arami.core.domain.model.GestureAction
import br.eng.diraol.arami.core.domain.model.GestureType
import br.eng.diraol.arami.core.domain.model.ThemeMode
import br.eng.diraol.arami.core.domain.model.UserSettings
import br.eng.diraol.arami.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
) : SettingsRepository {

    override fun getSettings(): Flow<UserSettings> = settingsDataStore.userSettings

    override suspend fun updateThemeMode(mode: ThemeMode) =
        settingsDataStore.updateThemeMode(mode)

    override suspend fun updateClockStyle(style: ClockStyle) =
        settingsDataStore.updateClockStyle(style)

    override suspend fun updateFontSize(size: Float) =
        settingsDataStore.updateFontSize(size)

    override suspend fun updateMonochromeEnabled(enabled: Boolean) =
        settingsDataStore.updateMonochromeEnabled(enabled)

    override suspend fun updateAppListDisplayMode(mode: AppListDisplayMode) =
        settingsDataStore.updateAppListDisplayMode(mode)

    override suspend fun updateDefaultPhonePackage(packageName: String?) =
        settingsDataStore.updateDefaultPhonePackage(packageName)

    override suspend fun updateDefaultCameraPackage(packageName: String?) =
        settingsDataStore.updateDefaultCameraPackage(packageName)

    override suspend fun updateDefaultBrowserPackage(packageName: String?) =
        settingsDataStore.updateDefaultBrowserPackage(packageName)

    override suspend fun updateGestureAction(gestureType: GestureType, action: GestureAction) =
        settingsDataStore.updateGestureAction(gestureType, action)
}
