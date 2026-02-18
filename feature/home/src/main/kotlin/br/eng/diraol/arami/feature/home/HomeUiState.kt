package br.eng.diraol.arami.feature.home

import br.eng.diraol.arami.core.domain.model.ClockStyle
import br.eng.diraol.arami.core.domain.model.DEFAULT_GESTURES
import br.eng.diraol.arami.core.domain.model.GestureAction
import br.eng.diraol.arami.core.domain.model.GestureType
import br.eng.diraol.arami.core.systemapi.notification.AppNotification

data class HomeUiState(
    val clockStyle: ClockStyle = ClockStyle.DIGITAL_LARGE,
    val isMonochromeEnabled: Boolean = false,
    val defaultPhonePackage: String? = null,
    val defaultCameraPackage: String? = null,
    val defaultBrowserPackage: String? = null,
    val recentNotifications: List<AppNotification> = emptyList(),
    val isNotificationListenerConnected: Boolean = false,
    val gestures: Map<GestureType, GestureAction> = DEFAULT_GESTURES,
)
