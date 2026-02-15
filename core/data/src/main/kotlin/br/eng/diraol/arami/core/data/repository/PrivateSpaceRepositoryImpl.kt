package br.eng.diraol.arami.core.data.repository

import br.eng.diraol.arami.core.domain.model.AppInfo
import br.eng.diraol.arami.core.domain.model.PrivateSpaceState
import br.eng.diraol.arami.core.domain.repository.PrivateSpaceRepository
import br.eng.diraol.arami.core.systemapi.launcher.LauncherAppsWrapper
import br.eng.diraol.arami.core.systemapi.profile.UserProfileManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrivateSpaceRepositoryImpl @Inject constructor(
    private val userProfileManager: UserProfileManager,
    private val launcherAppsWrapper: LauncherAppsWrapper,
) : PrivateSpaceRepository {

    override fun getPrivateSpaceState(): Flow<PrivateSpaceState> = flow {
        val handle = userProfileManager.getPrivateProfileHandle()
        if (handle == null) {
            emit(PrivateSpaceState.Unavailable)
            return@flow
        }

        if (userProfileManager.isPrivateSpaceLocked(handle)) {
            emit(PrivateSpaceState.Locked)
        } else {
            val activities = launcherAppsWrapper.getActivityList(null, handle)
            val apps = activities.map { info ->
                AppInfo(
                    packageName = info.applicationInfo.packageName,
                    label = info.label.toString(),
                    activityName = info.componentName.className,
                    userHandle = handle,
                    isPrivateSpace = true,
                )
            }.sortedBy { it.label.lowercase() }
            emit(PrivateSpaceState.Unlocked(apps))
        }
    }

    override suspend fun toggleLock() {
        val handle = userProfileManager.getPrivateProfileHandle() ?: return
        val isLocked = userProfileManager.isPrivateSpaceLocked(handle)
        userProfileManager.requestQuietModeEnabled(!isLocked, handle)
    }
}
