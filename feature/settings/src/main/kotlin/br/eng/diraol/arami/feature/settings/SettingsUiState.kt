package br.eng.diraol.arami.feature.settings

import br.eng.diraol.arami.core.domain.model.UserSettings

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val isLoading: Boolean = true,
)
