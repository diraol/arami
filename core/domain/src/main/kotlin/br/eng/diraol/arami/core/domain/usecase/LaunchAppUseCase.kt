package br.eng.diraol.arami.core.domain.usecase

import br.eng.diraol.arami.core.domain.model.AppInfo
import br.eng.diraol.arami.core.domain.model.LaunchResult
import br.eng.diraol.arami.core.domain.repository.AppRepository
import br.eng.diraol.arami.core.domain.repository.BlockingRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

class LaunchAppUseCase @Inject constructor(
    private val appRepository: AppRepository,
    private val blockingRepository: BlockingRepository,
) {
    suspend operator fun invoke(appInfo: AppInfo, bypassBlock: Boolean = false): LaunchResult {
        if (!bypassBlock) {
            // Check if app is currently blocked by schedule or direct block
            if (blockingRepository.isAppCurrentlyBlocked(appInfo.packageName)) {
                return LaunchResult.Blocked
            }

            // Check if app has mindful delay configured
            val config = blockingRepository.getAppBlockingConfig(appInfo.packageName).firstOrNull()
            if (config?.hasMindfulDelay == true) {
                return LaunchResult.MindfulDelay(config.mindfulDelaySeconds)
            }
        }

        appRepository.launchApp(appInfo)
        return LaunchResult.Launched
    }
}
