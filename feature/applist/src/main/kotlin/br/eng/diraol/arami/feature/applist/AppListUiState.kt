package br.eng.diraol.arami.feature.applist

import br.eng.diraol.arami.core.domain.model.AppInfo
import br.eng.diraol.arami.core.domain.model.AppListDisplayMode

sealed interface AppListUiState {
    data object Loading : AppListUiState
    data class Success(
        val apps: List<AppInfo>,
        val searchQuery: String = "",
        val displayMode: AppListDisplayMode = AppListDisplayMode.TEXT_ONLY,
        val isMonochromeEnabled: Boolean = false,
    ) : AppListUiState
}
