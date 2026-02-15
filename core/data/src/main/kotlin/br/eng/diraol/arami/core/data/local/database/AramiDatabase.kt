package br.eng.diraol.arami.core.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import br.eng.diraol.arami.core.data.local.database.dao.HiddenAppDao
import br.eng.diraol.arami.core.data.local.database.entity.HiddenAppEntity

@Database(
    entities = [HiddenAppEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AramiDatabase : RoomDatabase() {
    abstract fun hiddenAppDao(): HiddenAppDao
}
