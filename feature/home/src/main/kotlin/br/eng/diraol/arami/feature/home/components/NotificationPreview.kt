package br.eng.diraol.arami.feature.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.eng.diraol.arami.core.systemapi.notification.AppNotification

@Composable
fun NotificationPreviewList(
    notifications: List<AppNotification>,
    onNotificationClicked: (AppNotification) -> Unit,
    modifier: Modifier = Modifier,
    tintColor: Color = Color.White,
) {
    Column(modifier = modifier) {
        notifications.take(5).forEach { notification ->
            NotificationPreviewItem(
                notification = notification,
                onClick = { onNotificationClicked(notification) },
                tintColor = tintColor,
            )
        }
    }
}

@Composable
private fun NotificationPreviewItem(
    notification: AppNotification,
    onClick: () -> Unit,
    tintColor: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 32.dp, vertical = 6.dp),
    ) {
        Text(
            text = "\u2022",
            color = tintColor.copy(alpha = 0.5f),
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 2.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = notification.title,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                ),
                color = tintColor.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (notification.text.isNotBlank()) {
                Text(
                    text = notification.text,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Light,
                    ),
                    color = tintColor.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
