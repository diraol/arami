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
import br.eng.diraol.arami.feature.home.components.QuickAccessBar

@Composable
fun HomeScreen(
    onOpenAppDrawer: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WallpaperBackground(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount < -80) onOpenAppDrawer()
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onLongPress = { onOpenSettings() },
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
