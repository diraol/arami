package br.eng.diraol.arami.core.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.eng.diraol.arami.core.data.local.database.entity.BlockingScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockingScheduleDao {

    @Query("SELECT * FROM blocking_schedules ORDER BY startTimeMinutes")
    fun getAll(): Flow<List<BlockingScheduleEntity>>

    @Query("SELECT * FROM blocking_schedules WHERE isEnabled = 1")
    fun getEnabled(): Flow<List<BlockingScheduleEntity>>

    @Query("SELECT * FROM blocking_schedules WHERE id = :id")
    suspend fun getById(id: Long): BlockingScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(schedule: BlockingScheduleEntity): Long

    @Delete
    suspend fun delete(schedule: BlockingScheduleEntity)

    @Query("DELETE FROM blocking_schedules WHERE id = :id")
    suspend fun deleteById(id: Long)
}
