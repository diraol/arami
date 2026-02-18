package br.eng.diraol.arami.feature.home

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraManager
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.eng.diraol.arami.core.domain.usecase.GetSettingsUseCase
import br.eng.diraol.arami.core.systemapi.notification.AppNotification
import br.eng.diraol.arami.core.systemapi.notification.AramiNotificationListener
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    getSettings: GetSettingsUseCase,
) : ViewModel() {

    val uiState = combine(
        getSettings(),
        AramiNotificationListener.notifications,
    ) { settings, notifications ->
        // Flatten all notifications and take the 5 most recent
        val recentNotifications = notifications.values
            .flatten()
            .sortedByDescending { it.timestamp }
            .take(5)

        HomeUiState(
            clockStyle = settings.clockStyle,
            isMonochromeEnabled = settings.isMonochromeEnabled,
            defaultPhonePackage = settings.defaultPhonePackage,
            defaultCameraPackage = settings.defaultCameraPackage,
            defaultBrowserPackage = settings.defaultBrowserPackage,
            recentNotifications = recentNotifications,
            isNotificationListenerConnected = AramiNotificationListener.isConnected(),
            gestures = settings.gestures,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    fun onNotificationClicked(notification: AppNotification) {
        // Launch the app that sent the notification
        val intent = context.packageManager.getLaunchIntentForPackage(notification.packageName)
        intent?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(it)
        }
    }

    fun lockScreen() {
        // Note: Requires AccessibilityService to be enabled
        // The actual implementation would need to access the accessibility service instance
        // For now, this is a placeholder. The actual implementation would be in an AccessibilityService
        Log.w("HomeViewModel", "Lock screen requires AccessibilityService to be enabled")
    }

    private var isFlashlightOn = false

    fun toggleFlashlight() {
        try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cameraManager.cameraIdList.firstOrNull() ?: return

            isFlashlightOn = !isFlashlightOn
            cameraManager.setTorchMode(cameraId, isFlashlightOn)
        } catch (e: CameraAccessException) {
            Log.e("HomeViewModel", "Failed to toggle flashlight", e)
        }
    }
}
