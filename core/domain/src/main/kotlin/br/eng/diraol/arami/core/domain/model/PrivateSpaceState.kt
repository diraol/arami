package br.eng.diraol.arami.core.domain.model

sealed interface PrivateSpaceState {
    data object Unavailable : PrivateSpaceState
    data object Locked : PrivateSpaceState
    data class Unlocked(val apps: List<AppInfo>) : PrivateSpaceState
}
