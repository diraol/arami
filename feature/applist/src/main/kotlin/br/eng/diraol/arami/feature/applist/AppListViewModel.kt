package br.eng.diraol.arami.feature.applist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.eng.diraol.arami.core.domain.model.AppInfo
import br.eng.diraol.arami.core.domain.usecase.GetInstalledAppsUseCase
import br.eng.diraol.arami.core.domain.usecase.GetSettingsUseCase
import br.eng.diraol.arami.core.domain.usecase.HideAppUseCase
import br.eng.diraol.arami.core.domain.usecase.LaunchAppUseCase
import br.eng.diraol.arami.core.domain.usecase.SearchAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppListViewModel @Inject constructor(
    getInstalledApps: GetInstalledAppsUseCase,
    private val searchApps: SearchAppsUseCase,
    private val launchApp: LaunchAppUseCase,
    private val hideApp: HideAppUseCase,
    getSettings: GetSettingsUseCase,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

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
        launchApp(appInfo)
    }

    fun onHideApp(appInfo: AppInfo) {
        viewModelScope.launch {
            hideApp(appInfo.packageName)
        }
    }
}
