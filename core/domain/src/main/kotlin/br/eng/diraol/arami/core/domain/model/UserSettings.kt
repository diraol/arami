package br.eng.diraol.arami.core.domain.model

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val clockStyle: ClockStyle = ClockStyle.DIGITAL_LARGE,
    val fontSize: Float = 16f,
    val isMonochromeEnabled: Boolean = false,
    val appListDisplayMode: AppListDisplayMode = AppListDisplayMode.TEXT_ONLY,
    val defaultPhonePackage: String? = null,
    val defaultCameraPackage: String? = null,
    val defaultBrowserPackage: String? = null,
    val gestures: Map<GestureType, GestureAction> = DEFAULT_GESTURES,
)

enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM,
}

enum class ClockStyle {
    DIGITAL_LARGE,
    DIGITAL_MINIMAL,
    ANALOG_SIMPLE,
}

enum class AppListDisplayMode {
    TEXT_ONLY,
    ICON_AND_TEXT,
}
