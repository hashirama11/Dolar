package com.example.dolar.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.dolar.domain.dolarapi.DolarApiRate
import com.example.dolar.domain.usdtcom.UsdtRatesResponse
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persistencia local ligera (DataStore Preferences, JSON). No es un banco de datos:
 * solo guarda la última consulta (y la anterior) para estabilidad y acceso offline.
 */
@Singleton
class LocalRatesStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val json: Json
) {
    private object Keys {
        val dolarOficial = stringPreferencesKey("dolar_oficial")
        val dolarOficialFecha = stringPreferencesKey("dolar_oficial_fecha")
        val euroOficial = stringPreferencesKey("euro_oficial")
        val euroOficialFecha = stringPreferencesKey("euro_oficial_fecha")

        val dolarParaleloCurrent = stringPreferencesKey("dolar_paralelo_current")
        val dolarParaleloPrevious = stringPreferencesKey("dolar_paralelo_previous")
        val euroParaleloCurrent = stringPreferencesKey("euro_paralelo_current")
        val euroParaleloPrevious = stringPreferencesKey("euro_paralelo_previous")

        val p2pCurrent = stringPreferencesKey("p2p_current")
        val p2pPrevious = stringPreferencesKey("p2p_previous")

        val tasaHeroId = stringPreferencesKey("tasa_hero_id")
    }

    // ---------- Oficial (consulta una vez al día) ----------

    suspend fun saveDolarOficial(rate: DolarApiRate) = dataStore.edit { prefs ->
        prefs[Keys.dolarOficial] = json.encodeToString(DolarApiRate.serializer(), rate)
        prefs[Keys.dolarOficialFecha] = today()
    }

    suspend fun readDolarOficial(): DolarApiRate? =
        dataStore.data.first()[Keys.dolarOficial]?.let { raw ->
            runCatching { json.decodeFromString(DolarApiRate.serializer(), raw) }.getOrNull()
        }

    suspend fun dolarOficialFetchedToday(): Boolean =
        dataStore.data.first()[Keys.dolarOficialFecha] == today()

    suspend fun saveEuroOficial(rate: DolarApiRate) = dataStore.edit { prefs ->
        prefs[Keys.euroOficial] = json.encodeToString(DolarApiRate.serializer(), rate)
        prefs[Keys.euroOficialFecha] = today()
    }

    suspend fun readEuroOficial(): DolarApiRate? =
        dataStore.data.first()[Keys.euroOficial]?.let { raw ->
            runCatching { json.decodeFromString(DolarApiRate.serializer(), raw) }.getOrNull()
        }

    suspend fun euroOficialFetchedToday(): Boolean =
        dataStore.data.first()[Keys.euroOficialFecha] == today()

    // ---------- Paralelo (actual + anterior) ----------

    suspend fun saveDolarParalelo(rate: DolarApiRate) = saveRolling(
        Keys.dolarParaleloCurrent,
        Keys.dolarParaleloPrevious,
        json.encodeToString(DolarApiRate.serializer(), rate)
    )

    suspend fun readDolarParalelo(): DolarApiRate? =
        dataStore.data.first()[Keys.dolarParaleloCurrent]?.let { raw ->
            runCatching { json.decodeFromString(DolarApiRate.serializer(), raw) }.getOrNull()
        }

    suspend fun saveEuroParalelo(rate: DolarApiRate) = saveRolling(
        Keys.euroParaleloCurrent,
        Keys.euroParaleloPrevious,
        json.encodeToString(DolarApiRate.serializer(), rate)
    )

    suspend fun readEuroParalelo(): DolarApiRate? =
        dataStore.data.first()[Keys.euroParaleloCurrent]?.let { raw ->
            runCatching { json.decodeFromString(DolarApiRate.serializer(), raw) }.getOrNull()
        }

    // ---------- P2P (actual + anterior) ----------

    suspend fun saveP2P(rates: UsdtRatesResponse) = saveRolling(
        Keys.p2pCurrent,
        Keys.p2pPrevious,
        json.encodeToString(UsdtRatesResponse.serializer(), rates)
    )

    suspend fun readP2P(): UsdtRatesResponse? =
        dataStore.data.first()[Keys.p2pCurrent]?.let { raw ->
            runCatching { json.decodeFromString(UsdtRatesResponse.serializer(), raw) }.getOrNull()
        }

    // ---------- Tasa favorita (id del catálogo UI) ----------

    suspend fun saveTasaHeroId(id: String) {
        dataStore.edit { prefs ->
            prefs[Keys.tasaHeroId] = id
        }
    }

    suspend fun readTasaHeroId(): String? =
        dataStore.data.first()[Keys.tasaHeroId]

    // ---------- interno ----------

    /**
     * Ventana rodante de 2 snapshots: la actual pasa a ser la anterior y la nueva a la actual.
     * Nunca se guardan más de 2; el último siempre queda como actual para el caso offline.
     */
    private suspend fun saveRolling(
        currentKey: Preferences.Key<String>,
        previousKey: Preferences.Key<String>,
        rawJson: String
    ) = dataStore.edit { prefs ->
        prefs[currentKey]?.let { prefs[previousKey] = it }
        prefs[currentKey] = rawJson
    }

    private fun today(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
