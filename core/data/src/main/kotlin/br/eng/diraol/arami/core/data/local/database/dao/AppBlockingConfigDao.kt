package br.eng.diraol.arami.core.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.eng.diraol.arami.core.data.local.database.entity.AppBlockingConfigEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppBlockingConfigDao {

    @Query("SELECT * FROM app_blocking_config")
    fun getAll(): Flow<List<AppBlockingConfigEntity>>

    @Query("SELECT * FROM app_blocking_config WHERE packageName = :packageName")
    fun getByPackage(packageName: String): Flow<AppBlockingConfigEntity?>

    @Query("SELECT * FROM app_blocking_config WHERE packageName = :packageName")
    suspend fun getByPackageSync(packageName: String): AppBlockingConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(config: AppBlockingConfigEntity)

    @Query("DELETE FROM app_blocking_config WHERE packageName = :packageName")
    suspend fun delete(packageName: String)
}
