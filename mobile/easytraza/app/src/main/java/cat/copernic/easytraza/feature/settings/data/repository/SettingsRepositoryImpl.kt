package cat.copernic.easytraza.feature.settings.data.repository

import cat.copernic.easytraza.core.datastore.SettingsDataStore
import cat.copernic.easytraza.feature.settings.domain.SettingsRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

/**
 * Implementació del repositori de configuració que actua com a pont
 * entre la capa de domini i el [SettingsDataStore].
 *
 * Aquest repositori encapsula tota la gestió de preferències relacionades
 * amb la configuració de l’aplicació, concretament la IP del servidor.
 *
 * Característiques:
 * - Exposa un flux reactiu amb la IP actual del servidor.
 * - Permet actualitzar i persistir la IP de manera segura.
 *
 * La lògica de persistència real es delega completament al `DataStore`,
 * mantenint una arquitectura neta i desacoblada.
 */
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: SettingsDataStore
) : SettingsRepository {

    /**
     * Retorna un [Flow] que emet la IP del servidor cada vegada que canvia.
     *
     * @return Flux reactiu amb la IP guardada o `null` si no està configurada.
     */
    override fun getServerIp(): Flow<String?> {
        return dataStore.serverIpFlow
    }

    /**
     * Desa una nova IP del servidor al `DataStore`.
     *
     * @param ip Nova IP a guardar.
     */
    override suspend fun setServerIp(ip: String) {
        dataStore.guardarIp(ip)
    }
}
