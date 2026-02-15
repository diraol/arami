package br.eng.diraol.arami.core.data.di

import br.eng.diraol.arami.core.data.repository.AppRepositoryImpl
import br.eng.diraol.arami.core.data.repository.BlockingRepositoryImpl
import br.eng.diraol.arami.core.data.repository.PrivateSpaceRepositoryImpl
import br.eng.diraol.arami.core.data.repository.SettingsRepositoryImpl
import br.eng.diraol.arami.core.data.repository.UsageRepositoryImpl
import br.eng.diraol.arami.core.domain.repository.AppRepository
import br.eng.diraol.arami.core.domain.repository.BlockingRepository
import br.eng.diraol.arami.core.domain.repository.PrivateSpaceRepository
import br.eng.diraol.arami.core.domain.repository.SettingsRepository
import br.eng.diraol.arami.core.domain.repository.UsageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    abstract fun bindAppRepository(impl: AppRepositoryImpl): AppRepository

    @Binds
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    abstract fun bindPrivateSpaceRepository(impl: PrivateSpaceRepositoryImpl): PrivateSpaceRepository

    @Binds
    abstract fun bindUsageRepository(impl: UsageRepositoryImpl): UsageRepository

    @Binds
    abstract fun bindBlockingRepository(impl: BlockingRepositoryImpl): BlockingRepository
}
