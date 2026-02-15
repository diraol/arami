package br.eng.diraol.arami.core.domain.usecase

import br.eng.diraol.arami.core.domain.model.PrivateSpaceState
import br.eng.diraol.arami.core.domain.repository.PrivateSpaceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPrivateSpaceStateUseCase @Inject constructor(
    private val privateSpaceRepository: PrivateSpaceRepository,
) {
    operator fun invoke(): Flow<PrivateSpaceState> =
        privateSpaceRepository.getPrivateSpaceState()
}
