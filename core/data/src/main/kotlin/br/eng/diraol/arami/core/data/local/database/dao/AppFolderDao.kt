package br.eng.diraol.arami.core.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.eng.diraol.arami.core.data.local.database.entity.AppFolderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppFolderDao {

    @Query("SELECT * FROM app_folders ORDER BY position")
    fun getAll(): Flow<List<AppFolderEntity>>

    @Query("SELECT * FROM app_folders WHERE id = :id")
    suspend fun getById(id: Long): AppFolderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(folder: AppFolderEntity): Long

    @Query("DELETE FROM app_folders WHERE id = :id")
    suspend fun deleteById(id: Long)
}
