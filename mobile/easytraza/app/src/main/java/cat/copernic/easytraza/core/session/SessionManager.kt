package cat.copernic.easytraza.core.session

import cat.copernic.easytraza.core.datastore.SettingsDataStore
import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Gestiona l'estat de sessió de l'usuari dins de l'aplicació.
 *
 * Aquesta classe actua com a punt central per consultar i modificar la sessió
 * activa. Manté en memòria el `userId` actual i escolta els canvis provinents
 * de [SettingsDataStore] per garantir que la informació de sessió estigui
 * sempre sincronitzada, fins i tot després de reinicis de l'app.
 *
 * @property settings DataStore encarregat de persistir l'identificador de l'usuari.
 */
class SessionManager @Inject constructor(
    private val settings: SettingsDataStore
) {

    /**
     * Identificador de l'usuari actualment autenticat.
     *
     * Aquest valor s'actualitza automàticament cada vegada que
     * [SettingsDataStore.userIdFlow] emet un nou valor. És `null` quan no hi ha
     * cap sessió activa.
     */
    var userId: String? = null
        private set

    /**
     * Inicialitza la recollida del flux de l'identificador d'usuari.
     *
     * Cada canvi emès pel DataStore actualitza l'estat en memòria, permetent
     * que la UI reaccioni de manera immediata als canvis de sessió.
     */
    init {
        CoroutineScope(Dispatchers.IO).launch {
            settings.userIdFlow.collect { id ->
                userId = id
            }
        }
    }

    /**
     * Inicia sessió guardant l'identificador de l'usuari.
     *
     * @param id Identificador únic de l'usuari autenticat.
     */
    suspend fun login(id: String) {
        settings.guardarUserId(id)
    }

    /**
     * Tanca la sessió eliminant l'identificador emmagatzemat.
     */
    suspend fun logout() {
        settings.guardarUserId(null)
    }

    /**
     * Indica si hi ha una sessió activa.
     *
     * @return `true` si hi ha un usuari autenticat, `false` en cas contrari.
     */
    fun isLogged(): Boolean = userId != null
}
