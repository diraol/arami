package br.eng.diraol.arami.feature.home.widget

import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import br.eng.diraol.arami.core.systemapi.widget.WidgetHostWrapper

@Composable
fun WidgetStackView(
    widgetIds: List<Int>,
    widgetHost: WidgetHostWrapper,
    modifier: Modifier = Modifier,
) {
    if (widgetIds.isEmpty()) return

    var activeIndex by remember { mutableIntStateOf(0) }
    val currentWidgetId = widgetIds.getOrNull(activeIndex) ?: return

    val context = LocalContext.current
    val providerInfo: AppWidgetProviderInfo? = remember(currentWidgetId) {
        widgetHost.getAppWidgetInfo(currentWidgetId)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(widgetIds.size) {
                if (widgetIds.size > 1) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        if (dragAmount > 50 && activeIndex > 0) {
                            activeIndex--
                        } else if (dragAmount < -50 && activeIndex < widgetIds.size - 1) {
                            activeIndex++
                        }
                    }
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (providerInfo != null) {
            AndroidView(
                factory = {
                    widgetHost.createView(currentWidgetId, providerInfo)
                },
                update = { view ->
                    // View updates automatically via AppWidgetHostView
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Widget not available",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Page indicator dots
        if (widgetIds.size > 1) {
            Text(
                text = "${activeIndex + 1}/${widgetIds.size}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
