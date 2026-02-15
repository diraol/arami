package br.eng.diraol.arami.core.domain.usecase

import br.eng.diraol.arami.core.domain.repository.AppRepository
import javax.inject.Inject

class HideAppUseCase @Inject constructor(
    private val appRepository: AppRepository,
) {
    suspend operator fun invoke(packageName: String) {
        appRepository.hideApp(packageName)
    }
}
