package br.eng.diraol.arami.core.domain.usecase

import br.eng.diraol.arami.core.domain.model.AppInfo
import br.eng.diraol.arami.core.domain.repository.AppRepository
import javax.inject.Inject

class LaunchAppUseCase @Inject constructor(
    private val appRepository: AppRepository,
) {
    operator fun invoke(appInfo: AppInfo) {
        appRepository.launchApp(appInfo)
    }
}
