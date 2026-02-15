package br.eng.diraol.arami.core.systemapi.profile

import android.content.Context
import android.content.pm.LauncherApps
import android.os.UserHandle
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserProfileManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val launcherApps: LauncherApps by lazy {
        context.getSystemService(LauncherApps::class.java)
    }

    private val userManager: UserManager by lazy {
        context.getSystemService(UserManager::class.java)
    }

    fun getPrivateProfileHandle(): UserHandle? =
        launcherApps.profiles.firstOrNull { handle ->
            val userInfo = launcherApps.getLauncherUserInfo(handle)
            userInfo?.userType == "android.os.usertype.profile.PRIVATE"
        }

    fun isPrivateSpaceLocked(handle: UserHandle): Boolean =
        userManager.isQuietModeEnabled(handle)

    fun requestQuietModeEnabled(enabled: Boolean, handle: UserHandle): Boolean =
        userManager.requestQuietModeEnabled(enabled, handle)
}
