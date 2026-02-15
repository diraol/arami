package br.eng.diraol.arami.core.domain.usecase

import br.eng.diraol.arami.core.domain.model.AppInfo
import br.eng.diraol.arami.core.domain.repository.AppRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetInstalledAppsUseCase @Inject constructor(
    private val appRepository: AppRepository,
) {
    operator fun invoke(includeHidden: Boolean = false): Flow<List<AppInfo>> =
        combine(
            appRepository.getInstalledApps(),
            appRepository.getHiddenPackageNames(),
        ) { apps, hiddenNames ->
            apps.map { app ->
                app.copy(isHidden = app.packageName in hiddenNames)
            }.let { allApps ->
                if (includeHidden) allApps
                else allApps.filter { !it.isHidden }
            }.sortedBy { it.label.lowercase() }
        }
}
