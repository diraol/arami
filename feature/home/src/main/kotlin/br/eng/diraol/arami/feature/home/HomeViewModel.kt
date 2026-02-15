package br.eng.diraol.arami.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.eng.diraol.arami.core.domain.usecase.GetSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    getSettings: GetSettingsUseCase,
) : ViewModel() {

    val uiState = getSettings().map { settings ->
        HomeUiState(
            clockStyle = settings.clockStyle,
            isMonochromeEnabled = settings.isMonochromeEnabled,
            defaultPhonePackage = settings.defaultPhonePackage,
            defaultCameraPackage = settings.defaultCameraPackage,
            defaultBrowserPackage = settings.defaultBrowserPackage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )
}
