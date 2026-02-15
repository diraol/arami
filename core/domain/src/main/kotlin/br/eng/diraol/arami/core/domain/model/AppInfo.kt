package br.eng.diraol.arami.core.domain.model

import android.os.UserHandle

data class AppInfo(
    val packageName: String,
    val label: String,
    val activityName: String,
    val userHandle: UserHandle,
    val isPrivateSpace: Boolean = false,
    val isHidden: Boolean = false,
    val isSystemApp: Boolean = false,
)
