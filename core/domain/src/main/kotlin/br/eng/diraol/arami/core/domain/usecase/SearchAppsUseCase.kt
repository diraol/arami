package br.eng.diraol.arami.core.domain.usecase

import br.eng.diraol.arami.core.domain.model.AppInfo
import javax.inject.Inject

class SearchAppsUseCase @Inject constructor() {
    operator fun invoke(apps: List<AppInfo>, query: String): List<AppInfo> {
        if (query.isBlank()) return apps
        val lowerQuery = query.lowercase()
        return apps.filter { app ->
            app.label.lowercase().contains(lowerQuery) ||
                app.packageName.lowercase().contains(lowerQuery)
        }
    }
}
