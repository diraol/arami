package br.eng.diraol.arami.core.domain.usecase

import br.eng.diraol.arami.core.domain.model.UserSettings
import br.eng.diraol.arami.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<UserSettings> = settingsRepository.getSettings()
}
