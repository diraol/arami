package br.eng.diraol.arami.core.data.repository

import android.content.ComponentName
import android.content.pm.LauncherApps
import android.os.UserHandle
import br.eng.diraol.arami.core.data.local.database.dao.HiddenAppDao
import br.eng.diraol.arami.core.data.local.database.entity.HiddenAppEntity
import br.eng.diraol.arami.core.domain.model.AppInfo
import br.eng.diraol.arami.core.domain.repository.AppRepository
import br.eng.diraol.arami.core.systemapi.launcher.LauncherAppsWrapper
import br.eng.diraol.arami.core.systemapi.profile.UserProfileManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepositoryImpl @Inject constructor(
    private val launcherAppsWrapper: LauncherAppsWrapper,
    private val userProfileManager: UserProfileManager,
    private val hiddenAppDao: HiddenAppDao,
) : AppRepository {

    override fun getInstalledApps(): Flow<List<AppInfo>> = callbackFlow {
        fun loadApps() {
            val mainProfile = android.os.Process.myUserHandle()
            val activities = launcherAppsWrapper.getActivityList(null, mainProfile)
            val apps = activities.map { info ->
                AppInfo(
                    packageName = info.applicationInfo.packageName,
                    label = info.label.toString(),
                    activityName = info.componentName.className,
                    userHandle = mainProfile,
                    isPrivateSpace = false,
                    isSystemApp = info.applicationInfo.flags and
                        android.content.pm.ApplicationInfo.FLAG_SYSTEM != 0,
                )
            }
            trySend(apps)
        }

        // Initial load
        loadApps()

        // Listen for app install/uninstall/update events
        val callback = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String, user: UserHandle) = loadApps()
            override fun onPackageAdded(packageName: String, user: UserHandle) = loadApps()
            override fun onPackageChanged(packageName: String, user: UserHandle) = loadApps()
            override fun onPackagesAvailable(
                packageNames: Array<out String>,
                user: UserHandle,
                replacing: Boolean,
            ) = loadApps()
            override fun onPackagesUnavailable(
                packageNames: Array<out String>,
                user: UserHandle,
                replacing: Boolean,
            ) = loadApps()
        }

        launcherAppsWrapper.service.registerCallback(callback)

        awaitClose {
            launcherAppsWrapper.service.unregisterCallback(callback)
        }
    }

    override fun getPrivateSpaceApps(): Flow<List<AppInfo>> = flow {
        val privateHandle = userProfileManager.getPrivateProfileHandle()
        if (privateHandle == null) {
            emit(emptyList())
            return@flow
        }
        val activities = launcherAppsWrapper.getActivityList(null, privateHandle)
        val apps = activities.map { info ->
            AppInfo(
                packageName = info.applicationInfo.packageName,
                label = info.label.toString(),
                activityName = info.componentName.className,
                userHandle = privateHandle,
                isPrivateSpace = true,
            )
        }
        emit(apps)
    }

    override fun getHiddenPackageNames(): Flow<Set<String>> =
        hiddenAppDao.getHiddenPackageNames().map { it.toSet() }

    override suspend fun hideApp(packageName: String) {
        hiddenAppDao.hideApp(HiddenAppEntity(packageName = packageName))
    }

    override suspend fun unhideApp(packageName: String) {
        hiddenAppDao.unhideByPackage(packageName)
    }

    override fun launchApp(appInfo: AppInfo) {
        val componentName = ComponentName(appInfo.packageName, appInfo.activityName)
        launcherAppsWrapper.startMainActivity(
            componentName = componentName,
            userHandle = appInfo.userHandle,
            sourceBounds = null,
            opts = null,
        )
    }
}
