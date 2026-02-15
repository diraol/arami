package br.eng.diraol.arami.feature.privatespace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.eng.diraol.arami.core.domain.model.AppInfo
import br.eng.diraol.arami.core.domain.model.PrivateSpaceState
import br.eng.diraol.arami.core.domain.usecase.GetPrivateSpaceStateUseCase
import br.eng.diraol.arami.core.domain.usecase.LaunchAppUseCase
import br.eng.diraol.arami.core.domain.usecase.TogglePrivateSpaceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PrivateSpaceViewModel @Inject constructor(
    getPrivateSpaceState: GetPrivateSpaceStateUseCase,
    private val togglePrivateSpace: TogglePrivateSpaceUseCase,
    private val launchApp: LaunchAppUseCase,
) : ViewModel() {

    val state = getPrivateSpaceState().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PrivateSpaceState.Unavailable,
    )

    fun onToggleLock() {
        viewModelScope.launch { togglePrivateSpace() }
    }

    fun onAppClicked(app: AppInfo) {
        viewModelScope.launch { launchApp(app, bypassBlock = true) }
    }
}
