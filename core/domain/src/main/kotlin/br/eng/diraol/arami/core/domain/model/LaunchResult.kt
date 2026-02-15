package br.eng.diraol.arami.core.domain.model

sealed interface LaunchResult {
    data object Launched : LaunchResult
    data object Blocked : LaunchResult
    data class MindfulDelay(val seconds: Int) : LaunchResult
}
