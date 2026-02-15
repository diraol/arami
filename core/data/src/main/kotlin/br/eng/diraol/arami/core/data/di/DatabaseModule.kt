package br.eng.diraol.arami.core.data.di

import android.content.Context
import androidx.room.Room
import br.eng.diraol.arami.core.data.local.database.AramiDatabase
import br.eng.diraol.arami.core.data.local.database.dao.AppBlockingConfigDao
import br.eng.diraol.arami.core.data.local.database.dao.AppFolderDao
import br.eng.diraol.arami.core.data.local.database.dao.BlockingScheduleDao
import br.eng.diraol.arami.core.data.local.database.dao.HiddenAppDao
import br.eng.diraol.arami.core.data.local.database.dao.WidgetSlotDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AramiDatabase =
        Room.databaseBuilder(
            context,
            AramiDatabase::class.java,
            "arami_database",
        ).build()

    @Provides
    fun provideHiddenAppDao(database: AramiDatabase): HiddenAppDao =
        database.hiddenAppDao()

    @Provides
    fun provideAppBlockingConfigDao(database: AramiDatabase): AppBlockingConfigDao =
        database.appBlockingConfigDao()

    @Provides
    fun provideBlockingScheduleDao(database: AramiDatabase): BlockingScheduleDao =
        database.blockingScheduleDao()

    @Provides
    fun provideWidgetSlotDao(database: AramiDatabase): WidgetSlotDao =
        database.widgetSlotDao()

    @Provides
    fun provideAppFolderDao(database: AramiDatabase): AppFolderDao =
        database.appFolderDao()
}
