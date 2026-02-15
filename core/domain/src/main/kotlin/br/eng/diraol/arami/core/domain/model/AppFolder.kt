package br.eng.diraol.arami.core.domain.model

data class AppFolder(
    val id: Long = 0,
    val name: String,
    val packageNames: List<String>,
    val position: Int = 0,
)
