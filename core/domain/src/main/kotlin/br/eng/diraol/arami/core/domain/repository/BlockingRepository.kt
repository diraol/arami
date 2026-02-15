package br.eng.diraol.arami.core.domain.repository

import br.eng.diraol.arami.core.domain.model.AppBlockingConfig
import br.eng.diraol.arami.core.domain.model.BlockingSchedule
import kotlinx.coroutines.flow.Flow

interface BlockingRepository {
    fun getAppBlockingConfig(packageName: String): Flow<AppBlockingConfig?>
    fun getAllBlockingConfigs(): Flow<List<AppBlockingConfig>>
    suspend fun updateBlockingConfig(config: AppBlockingConfig)
    suspend fun removeBlockingConfig(packageName: String)

    fun getSchedules(): Flow<List<BlockingSchedule>>
    suspend fun upsertSchedule(schedule: BlockingSchedule): Long
    suspend fun deleteSchedule(id: Long)

    suspend fun isAppCurrentlyBlocked(packageName: String): Boolean
}
