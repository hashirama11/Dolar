package com.example.dolar.domain

/** Persistencia de la tasa favorita (TasaHero) seleccionada por el usuario. */
interface FavoriteRateRepository {

    /** Id de la tasa favorita guardada, o null si aún no se ha elegido ninguna. */
    suspend fun current(): String?

    /** Guarda el id de la tasa favorita (sobrescribe la anterior). */
    suspend fun save(id: String)
}
