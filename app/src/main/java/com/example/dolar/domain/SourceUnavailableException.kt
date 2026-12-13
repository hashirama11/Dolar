package com.example.dolar.domain

/**
 * Excepción que expresa la indisponibilidad de una fuente mediante un booleano,
 * en lugar de un mensaje de error. Las capas superiores leen [isAvailable].
 */
open class SourceUnavailableException(
    open val isAvailable: Boolean = false
) : Exception()

class DolarApiUnavailableException(override val isAvailable: Boolean = false) :
    SourceUnavailableException(isAvailable)

class UsdtComUnavailableException(override val isAvailable: Boolean = false) :
    SourceUnavailableException(isAvailable)
