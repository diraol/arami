package br.eng.diraol.arami.core.domain.model

data class WidgetSlot(
    val id: Long = 0,
    val position: Int,
    val widgetIds: List<Int>,
    val activeIndex: Int = 0,
) {
    val currentWidgetId: Int?
        get() = widgetIds.getOrNull(activeIndex)

    val canAddMore: Boolean
        get() = widgetIds.size < MAX_WIDGETS_PER_STACK

    companion object {
        const val MAX_WIDGETS_PER_STACK = 4
    }
}
