package br.eng.diraol.arami.core.common.result

sealed interface AramiResult<out T> {
    data class Success<T>(val data: T) : AramiResult<T>
    data class Error(val exception: Throwable) : AramiResult<Nothing>
}
