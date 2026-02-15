package br.eng.diraol.arami.core.domain.usecase

import br.eng.diraol.arami.core.domain.repository.PrivateSpaceRepository
import javax.inject.Inject

class TogglePrivateSpaceUseCase @Inject constructor(
    private val privateSpaceRepository: PrivateSpaceRepository,
) {
    suspend operator fun invoke() {
        privateSpaceRepository.toggleLock()
    }
}
