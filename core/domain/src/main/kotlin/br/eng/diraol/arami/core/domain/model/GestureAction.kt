package br.eng.diraol.arami.core.domain.model

enum class GestureType {
    SWIPE_UP,
    SWIPE_DOWN,
    DOUBLE_TAP,
    LONG_PRESS,
    SWIPE_LEFT,
    SWIPE_RIGHT,
}

enum class GestureAction {
    OPEN_APP_DRAWER,
    OPEN_SETTINGS,
    OPEN_NOTIFICATIONS,
    LOCK_SCREEN,
    OPEN_SCREEN_TIME,
    OPEN_PRIVATE_SPACE,
    TOGGLE_FLASHLIGHT,
    NONE,
}

data class GestureConfig(
    val gestureType: GestureType,
    val action: GestureAction,
)

val DEFAULT_GESTURES = mapOf(
    GestureType.SWIPE_UP to GestureAction.OPEN_APP_DRAWER,
    GestureType.SWIPE_DOWN to GestureAction.OPEN_NOTIFICATIONS,
    GestureType.DOUBLE_TAP to GestureAction.LOCK_SCREEN,
    GestureType.LONG_PRESS to GestureAction.OPEN_SETTINGS,
    GestureType.SWIPE_LEFT to GestureAction.NONE,
    GestureType.SWIPE_RIGHT to GestureAction.NONE,
)
