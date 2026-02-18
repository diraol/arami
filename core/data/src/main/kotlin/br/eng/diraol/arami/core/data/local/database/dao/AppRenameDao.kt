package br.eng.diraol.arami.core.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.eng.diraol.arami.core.data.local.database.entity.AppRenameEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppRenameDao {

    @Query("SELECT * FROM app_renames")
    fun getAll(): Flow<List<AppRenameEntity>>

    @Query("SELECT * FROM app_renames WHERE packageName = :packageName")
    suspend fun getByPackage(packageName: String): AppRenameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rename: AppRenameEntity)

    @Query("DELETE FROM app_renames WHERE packageName = :packageName")
    suspend fun delete(packageName: String)
}
