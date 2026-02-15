package br.eng.diraol.arami.core.domain.repository

import br.eng.diraol.arami.core.domain.model.PrivateSpaceState
import kotlinx.coroutines.flow.Flow

interface PrivateSpaceRepository {
    fun getPrivateSpaceState(): Flow<PrivateSpaceState>
    suspend fun toggleLock()
}
