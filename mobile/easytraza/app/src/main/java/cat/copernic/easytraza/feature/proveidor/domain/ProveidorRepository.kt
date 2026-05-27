package cat.copernic.easytraza.feature.proveidor.domain

import cat.copernic.easytraza.core.dto.ProveidorDTO

/**
 * Contracte del repositori encarregat de gestionar les operacions
 * relacionades amb els proveïdors dins del domini d’EasyTraza.
 *
 * Aquesta interfície defineix les accions principals que la capa de dades
 * ha d’implementar, independentment de si la informació prové d’una API,
 * base de dades local o qualsevol altra font.
 *
 * Actualment, el repositori només proporciona la funcionalitat
 * d’obtenir tots els proveïdors registrats.
 */
interface ProveidorRepository {

    /**
     * Obté tots els proveïdors disponibles al sistema.
     *
     * @return Llista de [ProveidorDTO].
     */
    suspend fun getProveidors(): List<ProveidorDTO>
}
