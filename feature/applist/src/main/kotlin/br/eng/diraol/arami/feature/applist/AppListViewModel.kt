package br.eng.diraol.arami.feature.applist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.eng.diraol.arami.core.domain.model.AppInfo
import br.eng.diraol.arami.core.domain.model.LaunchResult
import br.eng.diraol.arami.core.domain.usecase.GetInstalledAppsUseCase
import br.eng.diraol.arami.core.domain.usecase.GetSettingsUseCase
import br.eng.diraol.arami.core.domain.usecase.HideAppUseCase
import br.eng.diraol.arami.core.domain.usecase.LaunchAppUseCase
import br.eng.diraol.arami.core.domain.usecase.SearchAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AppListEvent {
    data object AppBlocked : AppListEvent
    data class MindfulDelay(val app: AppInfo, val seconds: Int) : AppListEvent
}

@HiltViewModel
class AppListViewModel @Inject constructor(
    getInstalledApps: GetInstalledAppsUseCase,
    private val searchApps: SearchAppsUseCase,
    private val launchApp: LaunchAppUseCase,
    private val hideApp: HideAppUseCase,
    getSettings: GetSettingsUseCase,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    private val _events = MutableSharedFlow<AppListEvent>()
    val events = _events.asSharedFlow()

    val uiState = combine(
        getInstalledApps(),
        searchQuery,
        getSettings(),
    ) { apps, query, settings ->
        val filtered = searchApps(apps, query)
        AppListUiState.Success(
            apps = filtered,
            searchQuery = query,
            displayMode = settings.appListDisplayMode,
            isMonochromeEnabled = settings.isMonochromeEnabled,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppListUiState.Loading,
    )

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
    }

    fun onAppClicked(appInfo: AppInfo) {
        viewModelScope.launch {
            when (val result = launchApp(appInfo)) {
                is LaunchResult.Launched -> { /* App launched successfully */ }
                is LaunchResult.Blocked -> _events.emit(AppListEvent.AppBlocked)
                is LaunchResult.MindfulDelay -> _events.emit(
                    AppListEvent.MindfulDelay(appInfo, result.seconds),
                )
            }
        }
    }

    fun onForceLaunch(appInfo: AppInfo) {
        viewModelScope.launch {
            launchApp(appInfo, bypassBlock = true)
        }
    }

    fun onHideApp(appInfo: AppInfo) {
        viewModelScope.launch {
            hideApp(appInfo.packageName)
        }
    }
}
