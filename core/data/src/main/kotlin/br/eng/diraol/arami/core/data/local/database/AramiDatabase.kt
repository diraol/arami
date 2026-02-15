package br.eng.diraol.arami.core.data.local.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import br.eng.diraol.arami.core.data.local.database.dao.AppBlockingConfigDao
import br.eng.diraol.arami.core.data.local.database.dao.BlockingScheduleDao
import br.eng.diraol.arami.core.data.local.database.dao.HiddenAppDao
import br.eng.diraol.arami.core.data.local.database.entity.AppBlockingConfigEntity
import br.eng.diraol.arami.core.data.local.database.entity.BlockingScheduleEntity
import br.eng.diraol.arami.core.data.local.database.entity.HiddenAppEntity

@Database(
    entities = [
        HiddenAppEntity::class,
        AppBlockingConfigEntity::class,
        BlockingScheduleEntity::class,
    ],
    version = 2,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
    ],
    exportSchema = true,
)
abstract class AramiDatabase : RoomDatabase() {
    abstract fun hiddenAppDao(): HiddenAppDao
    abstract fun appBlockingConfigDao(): AppBlockingConfigDao
    abstract fun blockingScheduleDao(): BlockingScheduleDao
}
