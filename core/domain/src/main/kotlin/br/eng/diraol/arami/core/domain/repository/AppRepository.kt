package br.eng.diraol.arami.core.domain.repository

import br.eng.diraol.arami.core.domain.model.AppInfo
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    fun getInstalledApps(): Flow<List<AppInfo>>
    fun getPrivateSpaceApps(): Flow<List<AppInfo>>
    fun getHiddenPackageNames(): Flow<Set<String>>
    suspend fun hideApp(packageName: String)
    suspend fun unhideApp(packageName: String)
    fun launchApp(appInfo: AppInfo)
}
