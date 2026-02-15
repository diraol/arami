package br.eng.diraol.arami.feature.home.components

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Process
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun QuickAccessBar(
    phonePackage: String?,
    cameraPackage: String?,
    browserPackage: String?,
    modifier: Modifier = Modifier,
    tintColor: Color = Color.White,
) {
    val context = LocalContext.current

    val apps = listOf(
        "Phone" to (phonePackage ?: resolveDefaultApp(context, Intent.ACTION_DIAL)),
        "Camera" to (cameraPackage ?: resolveDefaultApp(context, "android.media.action.STILL_IMAGE_CAMERA")),
        "Browser" to (browserPackage ?: resolveDefaultApp(context, Intent.ACTION_VIEW, "https://")),
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        apps.forEach { (label, pkg) ->
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 1.sp,
                ),
                color = tintColor.copy(alpha = 0.7f),
                modifier = Modifier
                    .clickable { pkg?.let { launchPackage(context, it) } }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}

private fun resolveDefaultApp(context: Context, action: String, data: String? = null): String? {
    val intent = Intent(action).apply {
        if (data != null) this.data = android.net.Uri.parse(data)
    }
    return context.packageManager.resolveActivity(intent, 0)?.activityInfo?.packageName
}

private fun launchPackage(context: Context, packageName: String) {
    runCatching {
        val launcherApps = context.getSystemService(LauncherApps::class.java)
        val activities = launcherApps.getActivityList(packageName, Process.myUserHandle())
        activities.firstOrNull()?.let {
            launcherApps.startMainActivity(it.componentName, Process.myUserHandle(), null, null)
        }
    }
}
