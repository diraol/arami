package br.eng.diraol.arami.feature.home

import br.eng.diraol.arami.core.domain.model.ClockStyle

data class HomeUiState(
    val clockStyle: ClockStyle = ClockStyle.DIGITAL_LARGE,
    val isMonochromeEnabled: Boolean = false,
)
