package br.eng.diraol.arami.core.domain.repository

import br.eng.diraol.arami.core.domain.model.AppListDisplayMode
import br.eng.diraol.arami.core.domain.model.ClockStyle
import br.eng.diraol.arami.core.domain.model.GestureAction
import br.eng.diraol.arami.core.domain.model.GestureType
import br.eng.diraol.arami.core.domain.model.ThemeMode
import br.eng.diraol.arami.core.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getSettings(): Flow<UserSettings>
    suspend fun updateThemeMode(mode: ThemeMode)
    suspend fun updateClockStyle(style: ClockStyle)
    suspend fun updateFontSize(size: Float)
    suspend fun updateMonochromeEnabled(enabled: Boolean)
    suspend fun updateAppListDisplayMode(mode: AppListDisplayMode)
    suspend fun updateDefaultPhonePackage(packageName: String?)
    suspend fun updateDefaultCameraPackage(packageName: String?)
    suspend fun updateDefaultBrowserPackage(packageName: String?)
    suspend fun updateGestureAction(gestureType: GestureType, action: GestureAction)
}
