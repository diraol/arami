package br.eng.diraol.arami.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.eng.diraol.arami.core.domain.model.AppListDisplayMode
import br.eng.diraol.arami.core.domain.model.ClockStyle
import br.eng.diraol.arami.core.domain.model.GestureAction
import br.eng.diraol.arami.core.domain.model.GestureType
import br.eng.diraol.arami.core.domain.model.ThemeMode
import br.eng.diraol.arami.core.domain.repository.SettingsRepository
import br.eng.diraol.arami.core.domain.usecase.GetSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    getSettings: GetSettingsUseCase,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState = getSettings().map { settings ->
        SettingsUiState(settings = settings, isLoading = false)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.updateThemeMode(mode) }
    }

    fun updateClockStyle(style: ClockStyle) {
        viewModelScope.launch { settingsRepository.updateClockStyle(style) }
    }

    fun updateMonochromeEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateMonochromeEnabled(enabled) }
    }

    fun updateDisplayMode(mode: AppListDisplayMode) {
        viewModelScope.launch { settingsRepository.updateAppListDisplayMode(mode) }
    }

    fun updateFontSize(size: Float) {
        viewModelScope.launch { settingsRepository.updateFontSize(size) }
    }

    fun updateGestureAction(gestureType: GestureType, action: GestureAction) {
        viewModelScope.launch { settingsRepository.updateGestureAction(gestureType, action) }
    }
}
