package cat.copernic.easytraza.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * DataStore de preferències utilitzat per emmagatzemar configuracions persistents
 * de l'aplicació, com la IP del servidor i l'identificador de l'usuari.
 *
 * Aquesta classe encapsula totes les operacions de lectura i escriptura
 * relacionades amb la configuració, exposant-les com a fluxos reactius.
 *
 * @property context Context d'aplicació necessari per accedir al DataStore.
 */
private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        /** Clau per emmagatzemar la IP del servidor configurada per l'usuari. */
        private val serverIP = stringPreferencesKey("serverIP")

        /** Clau per emmagatzemar l'identificador de l'usuari autenticat. */
        private val userIdKey = stringPreferencesKey("user_id")
    }

    /**
     * Flux que emet la IP del servidor cada vegada que canvia.
     *
     * Retorna `null` si encara no s'ha configurat cap IP.
     */
    val serverIpFlow: Flow<String?> = context.dataStore.data
        .map { prefs -> prefs[serverIP] }

    /**
     * Flux que emet l'identificador de l'usuari actual.
     *
     * Retorna `null` quan no hi ha cap sessió activa.
     */
    val userIdFlow: Flow<String?> = context.dataStore.data
        .map { prefs -> prefs[userIdKey] }

    /**
     * Desa la IP del servidor al DataStore.
     *
     * @param ip Nova IP configurada per l'usuari.
     */
    suspend fun guardarIp(ip: String) {
        context.dataStore.edit { prefs ->
            prefs[serverIP] = ip
        }
    }

    /**
     * Desa o elimina l'identificador de l'usuari.
     *
     * Si `id` és `null`, s'elimina la clau del DataStore.
     *
     * @param id Identificador de l'usuari o `null` per tancar sessió.
     */
    suspend fun guardarUserId(id: String?) {
        context.dataStore.edit { prefs ->
            if (id == null) prefs.remove(userIdKey)
            else prefs[userIdKey] = id
        }
    }
}
