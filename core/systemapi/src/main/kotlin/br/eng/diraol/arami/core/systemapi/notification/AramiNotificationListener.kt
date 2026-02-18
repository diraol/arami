package br.eng.diraol.arami.core.systemapi.notification

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppNotification(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val timestamp: Long,
)

class AramiNotificationListener : NotificationListenerService() {

    companion object {
        private val _notifications = MutableStateFlow<Map<String, List<AppNotification>>>(emptyMap())
        val notifications: StateFlow<Map<String, List<AppNotification>>> = _notifications.asStateFlow()

        private var instance: AramiNotificationListener? = null

        fun isConnected(): Boolean = instance != null
    }

    override fun onListenerConnected() {
        instance = this
        refreshNotifications()
    }

    override fun onListenerDisconnected() {
        instance = null
        _notifications.value = emptyMap()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        refreshNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        refreshNotifications()
    }

    private fun refreshNotifications() {
        val active = runCatching { activeNotifications }.getOrDefault(emptyArray())
        val grouped = active
            .filter { !it.isOngoing }
            .mapNotNull { sbn ->
                val extras = sbn.notification.extras
                val title = extras.getCharSequence("android.title")?.toString() ?: return@mapNotNull null
                val text = extras.getCharSequence("android.text")?.toString() ?: ""
                AppNotification(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    title = title,
                    text = text,
                    timestamp = sbn.postTime,
                )
            }
            .groupBy { it.packageName }
            .mapValues { (_, notifs) ->
                notifs.sortedByDescending { it.timestamp }.take(3)
            }

        _notifications.update { grouped }
    }
}
