package com.example.dolar.domain

/**
 * Persistencia local de la colección de productos capturados (fichero JSON + fotos privadas).
 * 100 % offline.
 */
interface ScannedProductsRepository {

    /** Lista ordenada del más reciente al más antiguo. */
    suspend fun list(): List<ScannedProductRecord>

    /**
     * Guarda un registro. Si [photoJpeg] no es nulo, se escribe la foto y se asigna
     * [ScannedProductRecord.photoRelativePath] automáticamente.
     */
    suspend fun save(record: ScannedProductRecord, photoJpeg: ByteArray?)

    /** Elimina el registro y su foto asociada. */
    suspend fun delete(id: String)
}
