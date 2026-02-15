package br.eng.diraol.arami.core.data.di

import android.content.Context
import androidx.room.Room
import br.eng.diraol.arami.core.data.local.database.AramiDatabase
import br.eng.diraol.arami.core.data.local.database.dao.HiddenAppDao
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
}
