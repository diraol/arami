package br.eng.diraol.arami.core.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.eng.diraol.arami.core.data.local.database.entity.WidgetSlotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WidgetSlotDao {

    @Query("SELECT * FROM widget_slots ORDER BY position")
    fun getAll(): Flow<List<WidgetSlotEntity>>

    @Query("SELECT * FROM widget_slots WHERE id = :id")
    suspend fun getById(id: Long): WidgetSlotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(slot: WidgetSlotEntity): Long

    @Query("DELETE FROM widget_slots WHERE id = :id")
    suspend fun deleteById(id: Long)
}
