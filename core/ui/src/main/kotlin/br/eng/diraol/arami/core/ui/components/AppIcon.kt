package br.eng.diraol.arami.core.ui.components

import android.content.Context
import android.content.pm.LauncherApps
import android.graphics.drawable.Drawable
import android.os.UserHandle
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AppIcon(
    packageName: String,
    userHandle: UserHandle,
    isGrayscale: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    val context = LocalContext.current
    val drawable = remember(packageName, userHandle) {
        loadAppIcon(context, packageName, userHandle)
    }

    GrayscaleImage(
        drawable = drawable,
        contentDescription = packageName,
        isGrayscale = isGrayscale,
        modifier = modifier.size(size),
    )
}

private fun loadAppIcon(context: Context, packageName: String, userHandle: UserHandle): Drawable? {
    return runCatching {
        val launcherApps = context.getSystemService(LauncherApps::class.java)
        val activities = launcherApps.getActivityList(packageName, userHandle)
        activities.firstOrNull()?.getIcon(0)
    }.getOrElse {
        runCatching {
            context.packageManager.getApplicationIcon(packageName)
        }.getOrNull()
    }
}
