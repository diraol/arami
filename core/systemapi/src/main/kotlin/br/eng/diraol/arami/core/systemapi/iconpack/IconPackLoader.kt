package br.eng.diraol.arami.core.systemapi.iconpack

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

data class IconPackInfo(
    val packageName: String,
    val label: String,
)

@Singleton
class IconPackLoader @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    companion object {
        private val ICON_PACK_ACTIONS = listOf(
            "org.adw.launcher.THEMES",
            "com.gau.go.launcherex.theme",
            "com.novalauncher.THEME",
        )
    }

    fun getInstalledIconPacks(): List<IconPackInfo> {
        val pm = context.packageManager
        val packs = mutableSetOf<String>()
        val result = mutableListOf<IconPackInfo>()

        for (action in ICON_PACK_ACTIONS) {
            val intent = Intent(action)
            val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            for (info in resolveInfos) {
                val packageName = info.activityInfo.packageName
                if (packageName !in packs) {
                    packs.add(packageName)
                    result.add(
                        IconPackInfo(
                            packageName = packageName,
                            label = info.loadLabel(pm).toString(),
                        ),
                    )
                }
            }
        }

        return result.sortedBy { it.label.lowercase() }
    }

    fun loadIcon(iconPackPackage: String, targetPackage: String): Drawable? {
        return runCatching {
            val iconPackResources = context.packageManager.getResourcesForApplication(iconPackPackage)
            val resName = targetPackage.replace(".", "_")
            val resId = iconPackResources.getIdentifier(resName, "drawable", iconPackPackage)
            if (resId != 0) {
                iconPackResources.getDrawable(resId, null)
            } else {
                null
            }
        }.getOrNull()
    }
}
