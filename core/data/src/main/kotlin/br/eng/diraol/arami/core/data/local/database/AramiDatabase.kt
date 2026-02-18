package br.eng.diraol.arami.core.data.local.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import br.eng.diraol.arami.core.data.local.database.dao.AppBlockingConfigDao
import br.eng.diraol.arami.core.data.local.database.dao.AppFolderDao
import br.eng.diraol.arami.core.data.local.database.dao.AppRenameDao
import br.eng.diraol.arami.core.data.local.database.dao.BlockingScheduleDao
import br.eng.diraol.arami.core.data.local.database.dao.HiddenAppDao
import br.eng.diraol.arami.core.data.local.database.dao.WidgetSlotDao
import br.eng.diraol.arami.core.data.local.database.entity.AppBlockingConfigEntity
import br.eng.diraol.arami.core.data.local.database.entity.AppFolderEntity
import br.eng.diraol.arami.core.data.local.database.entity.AppRenameEntity
import br.eng.diraol.arami.core.data.local.database.entity.BlockingScheduleEntity
import br.eng.diraol.arami.core.data.local.database.entity.HiddenAppEntity
import br.eng.diraol.arami.core.data.local.database.entity.WidgetSlotEntity

@Database(
    entities = [
        HiddenAppEntity::class,
        AppBlockingConfigEntity::class,
        BlockingScheduleEntity::class,
        WidgetSlotEntity::class,
        AppFolderEntity::class,
        AppRenameEntity::class,
    ],
    version = 4,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
    ],
    exportSchema = true,
)
abstract class AramiDatabase : RoomDatabase() {
    abstract fun hiddenAppDao(): HiddenAppDao
    abstract fun appBlockingConfigDao(): AppBlockingConfigDao
    abstract fun blockingScheduleDao(): BlockingScheduleDao
    abstract fun widgetSlotDao(): WidgetSlotDao
    abstract fun appFolderDao(): AppFolderDao
    abstract fun appRenameDao(): AppRenameDao
}
