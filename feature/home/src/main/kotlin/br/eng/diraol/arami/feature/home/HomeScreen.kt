package br.eng.diraol.arami.feature.home

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.eng.diraol.arami.core.ui.components.ClockDisplay
import br.eng.diraol.arami.core.ui.components.DateDisplay
import br.eng.diraol.arami.core.ui.components.WallpaperBackground
import br.eng.diraol.arami.feature.home.components.NotificationPreviewList
import br.eng.diraol.arami.feature.home.components.QuickAccessBar

@Composable
fun HomeScreen(
    onOpenAppDrawer: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenScreenTime: () -> Unit = {},
    onOpenPrivateSpace: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Gesture action mapper
    fun handleGestureAction(action: br.eng.diraol.arami.core.domain.model.GestureAction) {
        when (action) {
            br.eng.diraol.arami.core.domain.model.GestureAction.OPEN_APP_DRAWER -> onOpenAppDrawer()
            br.eng.diraol.arami.core.domain.model.GestureAction.OPEN_SETTINGS -> onOpenSettings()
            br.eng.diraol.arami.core.domain.model.GestureAction.OPEN_SCREEN_TIME -> onOpenScreenTime()
            br.eng.diraol.arami.core.domain.model.GestureAction.OPEN_PRIVATE_SPACE -> onOpenPrivateSpace()
            br.eng.diraol.arami.core.domain.model.GestureAction.OPEN_NOTIFICATIONS -> onOpenNotifications()
            br.eng.diraol.arami.core.domain.model.GestureAction.LOCK_SCREEN -> viewModel.lockScreen()
            br.eng.diraol.arami.core.domain.model.GestureAction.TOGGLE_FLASHLIGHT -> viewModel.toggleFlashlight()
            br.eng.diraol.arami.core.domain.model.GestureAction.NONE -> { /* Do nothing */ }
        }
    }

    WallpaperBackground(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount ->
                        when {
                            dragAmount < -80 -> {
                                // Swipe up
                                uiState.gestures[br.eng.diraol.arami.core.domain.model.GestureType.SWIPE_UP]?.let {
                                    handleGestureAction(it)
                                }
                            }
                            dragAmount > 80 -> {
                                // Swipe down
                                uiState.gestures[br.eng.diraol.arami.core.domain.model.GestureType.SWIPE_DOWN]?.let {
                                    handleGestureAction(it)
                                }
                            }
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onLongPress = {
                            uiState.gestures[br.eng.diraol.arami.core.domain.model.GestureType.LONG_PRESS]?.let {
                                handleGestureAction(it)
                            }
                        },
                        onDoubleTap = {
                            uiState.gestures[br.eng.diraol.arami.core.domain.model.GestureType.DOUBLE_TAP]?.let {
                                handleGestureAction(it)
                            }
                        },
                    )
                },
        ) {
            // Clock and date centered
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp)
                    .padding(bottom = 100.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start,
            ) {
                ClockDisplay(
                    clockStyle = uiState.clockStyle,
                    textColor = Color.White,
                )
                Spacer(modifier = Modifier.height(8.dp))
                DateDisplay(
                    textColor = Color.White,
                )

                // Notification previews below clock/date
                if (uiState.isNotificationListenerConnected && uiState.recentNotifications.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(32.dp))
                    NotificationPreviewList(
                        notifications = uiState.recentNotifications,
                        onNotificationClicked = viewModel::onNotificationClicked,
                        tintColor = Color.White,
                    )
                }
            }

            // Quick access bar at bottom
            QuickAccessBar(
                phonePackage = uiState.defaultPhonePackage,
                cameraPackage = uiState.defaultCameraPackage,
                browserPackage = uiState.defaultBrowserPackage,
                tintColor = Color.White,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}
