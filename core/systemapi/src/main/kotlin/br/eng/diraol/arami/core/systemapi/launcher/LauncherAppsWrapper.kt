package br.eng.diraol.arami.core.systemapi.launcher

import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.os.UserHandle
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LauncherAppsWrapper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val service: LauncherApps by lazy {
        context.getSystemService(LauncherApps::class.java)
    }

    fun getProfiles(): List<UserHandle> = service.profiles

    fun getActivityList(packageName: String?, userHandle: UserHandle) =
        service.getActivityList(packageName, userHandle)

    fun startMainActivity(
        componentName: ComponentName,
        userHandle: UserHandle,
        sourceBounds: android.graphics.Rect?,
        opts: android.os.Bundle?,
    ) {
        service.startMainActivity(componentName, userHandle, sourceBounds, opts)
    }
}
