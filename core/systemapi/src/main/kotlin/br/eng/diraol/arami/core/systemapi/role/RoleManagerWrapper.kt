package br.eng.diraol.arami.core.systemapi.role

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoleManagerWrapper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val roleManager: RoleManager by lazy {
        context.getSystemService(RoleManager::class.java)
    }

    fun isDefaultLauncher(): Boolean =
        roleManager.isRoleHeld(RoleManager.ROLE_HOME)

    fun createRequestRoleIntent(): Intent =
        roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
}
