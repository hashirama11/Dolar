package com.example.dolar.data

import android.content.Context
import com.example.dolar.domain.ScannedProductRecord
import com.example.dolar.domain.ScannedProductsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persistencia local de productos: fichero JSON atómico + fotos JPEG en el directorio privado.
 */
@Singleton
class ScannedProductsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) : ScannedProductsRepository {

    private val productsDir = File(context.filesDir, "scanned_products")
    private val catalogFile = File(context.filesDir, "scanned_products_catalog.json")

    override suspend fun list(): List<ScannedProductRecord> = withContext(Dispatchers.IO) {
        readAll().sortedByDescending { it.capturedAtEpochMillis }
    }

    override suspend fun save(record: ScannedProductRecord, photoJpeg: ByteArray?) =
        withContext(Dispatchers.IO) {
            productsDir.mkdirs()
            val id = record.id.ifBlank { UUID.randomUUID().toString() }
            var photoPath: String? = record.photoRelativePath

            if (photoJpeg != null) {
                // Reemplaza la foto: borra la anterior para no dejar huérfanos.
                record.photoRelativePath?.let { rel ->
                    runCatching { File(context.filesDir, rel).delete() }
                }
                val fileName = "prod_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.jpg"
                File(productsDir, fileName).writeBytes(photoJpeg)
                photoPath = "scanned_products/$fileName"
            }

            val stored = record.copy(id = id, photoRelativePath = photoPath)
            val updated = (readAll().filterNot { it.id == id } + stored)
                .sortedByDescending { it.capturedAtEpochMillis }
            writeAll(updated)
        }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            val current = readAll()
            val target = current.firstOrNull { it.id == id }
            writeAll(current.filterNot { it.id == id })
            target?.photoRelativePath?.let { rel ->
                runCatching { File(context.filesDir, rel).delete() }
            }
        }
    }

    // ---------- interno ----------

    private fun readAll(): List<ScannedProductRecord> {
        if (!catalogFile.exists()) return emptyList()
        val raw = runCatching { catalogFile.readText() }.getOrNull() ?: return emptyList()
        return runCatching {
            json.decodeFromString(ListSerializer(ScannedProductRecord.serializer()), raw)
        }.getOrNull() ?: emptyList()
    }

    private fun writeAll(records: List<ScannedProductRecord>) {
        val tmp = File(context.filesDir, "scanned_products_catalog.json.tmp")
        val raw = json.encodeToString(ListSerializer(ScannedProductRecord.serializer()), records)
        tmp.writeText(raw)
        if (!tmp.renameTo(catalogFile)) {
            catalogFile.writeText(raw)
            tmp.delete()
        }
    }
}
