package br.eng.diraol.arami.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.eng.diraol.arami.core.domain.model.AppListDisplayMode
import br.eng.diraol.arami.core.domain.model.ClockStyle
import br.eng.diraol.arami.core.domain.model.GestureAction
import br.eng.diraol.arami.core.domain.model.GestureType
import br.eng.diraol.arami.core.domain.model.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit = {},
    onOpenScreenTime: () -> Unit = {},
    onBackup: () -> Unit = {},
    onRestore: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        modifier = modifier.systemBarsPadding(),
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            // Theme
            item {
                SettingsGroupHeader("Theme")
                ThemeMode.entries.forEach { mode ->
                    SettingsRadioItem(
                        label = mode.displayName(),
                        selected = settings.themeMode == mode,
                        onClick = { viewModel.updateThemeMode(mode) },
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            // Clock Style
            item {
                SettingsGroupHeader("Clock Style")
                ClockStyle.entries.forEach { style ->
                    SettingsRadioItem(
                        label = style.displayName(),
                        selected = settings.clockStyle == style,
                        onClick = { viewModel.updateClockStyle(style) },
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            // App List Display
            item {
                SettingsGroupHeader("App List")
                AppListDisplayMode.entries.forEach { mode ->
                    SettingsRadioItem(
                        label = mode.displayName(),
                        selected = settings.appListDisplayMode == mode,
                        onClick = { viewModel.updateDisplayMode(mode) },
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            // Monochrome
            item {
                SettingsToggleItem(
                    label = "Monochrome Mode",
                    description = "Show app icons in grayscale",
                    checked = settings.isMonochromeEnabled,
                    onCheckedChange = viewModel::updateMonochromeEnabled,
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            // Gestures
            item {
                SettingsGroupHeader("Home Screen Gestures")
                GestureType.entries.forEach { gestureType ->
                    GestureSettingItem(
                        gestureType = gestureType,
                        currentAction = settings.gestures[gestureType] ?: GestureAction.NONE,
                        onActionSelected = { action ->
                            viewModel.updateGestureAction(gestureType, action)
                        },
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            // Font Size
            item {
                SettingsGroupHeader("Font Size")
                Text(
                    text = "${settings.fontSize.toInt()} sp",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp),
                )
                Slider(
                    value = settings.fontSize,
                    onValueChange = viewModel::updateFontSize,
                    valueRange = 12f..24f,
                    steps = 5,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Wellbeing
            item {
                SettingsGroupHeader("Wellbeing")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenScreenTime)
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(text = "Screen Time", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "View app usage and manage blocking",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Backup & Restore
            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                SettingsGroupHeader("Data")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onBackup)
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                ) {
                    Column {
                        Text(text = "Backup Settings", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "Export all settings, hidden apps, and schedules",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onRestore)
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                ) {
                    Column {
                        Text(text = "Restore Settings", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "Import from a backup file",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun GestureSettingItem(
    gestureType: GestureType,
    currentAction: GestureAction,
    onActionSelected: (GestureAction) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = true }
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = gestureType.displayName(), style = MaterialTheme.typography.bodyLarge)
            Text(
                text = currentAction.displayName(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            GestureAction.entries.forEach { action ->
                DropdownMenuItem(
                    text = { Text(action.displayName()) },
                    onClick = {
                        onActionSelected(action)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun SettingsGroupHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
        ),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun SettingsRadioItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
private fun SettingsToggleItem(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun ThemeMode.displayName(): String = when (this) {
    ThemeMode.LIGHT -> "Light"
    ThemeMode.DARK -> "Dark"
    ThemeMode.SYSTEM -> "System Default"
}

private fun ClockStyle.displayName(): String = when (this) {
    ClockStyle.DIGITAL_LARGE -> "Digital Large"
    ClockStyle.DIGITAL_MINIMAL -> "Digital Minimal"
    ClockStyle.ANALOG_SIMPLE -> "Analog Simple"
}

private fun AppListDisplayMode.displayName(): String = when (this) {
    AppListDisplayMode.TEXT_ONLY -> "Text Only"
    AppListDisplayMode.ICON_AND_TEXT -> "Icon + Text"
}

private fun GestureType.displayName(): String = when (this) {
    GestureType.SWIPE_UP -> "Swipe Up"
    GestureType.SWIPE_DOWN -> "Swipe Down"
    GestureType.DOUBLE_TAP -> "Double Tap"
    GestureType.LONG_PRESS -> "Long Press"
    GestureType.SWIPE_LEFT -> "Swipe Left"
    GestureType.SWIPE_RIGHT -> "Swipe Right"
}

private fun GestureAction.displayName(): String = when (this) {
    GestureAction.OPEN_APP_DRAWER -> "Open App Drawer"
    GestureAction.OPEN_SETTINGS -> "Open Settings"
    GestureAction.OPEN_NOTIFICATIONS -> "Open Notifications"
    GestureAction.LOCK_SCREEN -> "Lock Screen"
    GestureAction.OPEN_SCREEN_TIME -> "Open Screen Time"
    GestureAction.OPEN_PRIVATE_SPACE -> "Open Private Space"
    GestureAction.TOGGLE_FLASHLIGHT -> "Toggle Flashlight"
    GestureAction.NONE -> "None"
}
