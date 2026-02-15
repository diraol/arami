package br.eng.diraol.arami.core.domain.model

data class CustomTheme(
    val primaryColor: Long = 0xFF6750A4,
    val backgroundColor: Long = 0xFF1C1B1F,
    val fontFamily: FontChoice = FontChoice.DEFAULT,
)

enum class FontChoice {
    DEFAULT,
    SANS_SERIF,
    SERIF,
    MONOSPACE,
}
