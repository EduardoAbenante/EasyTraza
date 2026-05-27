package cat.copernic.easytraza.feature.settings.domain

import kotlinx.coroutines.flow.Flow

/**
 * Contracte del repositori encarregat de gestionar la configuració
 * persistent de l’aplicació, concretament la IP del servidor utilitzada
 * per realitzar les connexions de xarxa.
 *
 * Aquesta interfície defineix les operacions que la capa de dades
 * ha d’implementar, independentment del mecanisme de persistència
 * utilitzat (DataStore, base de dades, fitxer, etc.).
 *
 * Funcionalitats principals:
 * - Obtenir la IP del servidor de manera reactiva.
 * - Actualitzar i persistir una nova IP.
 */
interface SettingsRepository {

    /**
     * Retorna un [Flow] que emet la IP del servidor cada vegada que canvia.
     *
     * @return Flux reactiu amb la IP guardada o `null` si no està configurada.
     */
    fun getServerIp(): Flow<String?>

    /**
     * Desa una nova IP del servidor.
     *
     * @param ip Nova IP a guardar.
     */
    suspend fun setServerIp(ip: String)
}
