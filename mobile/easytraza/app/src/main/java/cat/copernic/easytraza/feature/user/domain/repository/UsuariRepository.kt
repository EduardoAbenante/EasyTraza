package cat.copernic.easytraza.feature.usuari.domain.repository

import cat.copernic.easytraza.core.dto.UsuariCreateDTO
import cat.copernic.easytraza.core.dto.UsuariDTO

/**
 * Contracte del repositori encarregat de gestionar les operacions
 * relacionades amb els usuaris dins del domini d’EasyTraza.
 *
 * Aquesta interfície defineix les accions principals que la capa de dades
 * ha d’implementar, independentment de la font d’origen (API, base de dades,
 * memòria cau, etc.).
 *
 * Funcionalitats principals:
 * - Obtenir tots els usuaris registrats.
 * - Consultar un usuari concret pel seu identificador.
 *
 * Les operacions retornen un `Result<T>` per garantir una gestió
 * d’errors segura i consistent a tota l’aplicació.
 */
interface UsuariRepository {

    /**
     * Obté tots els usuaris disponibles al sistema.
     *
     * @return `Result` amb la llista d’usuaris o un error.
     */
    suspend fun getUsuaris(): Result<List<UsuariDTO>>

    /**
     * Obté un usuari concret pel seu identificador.
     *
     * @param id Identificador de l’usuari.
     * @return `Result` amb l’usuari o un error si no existeix.
     */
    suspend fun getUsuariById(id: Long): Result<UsuariDTO>
}
