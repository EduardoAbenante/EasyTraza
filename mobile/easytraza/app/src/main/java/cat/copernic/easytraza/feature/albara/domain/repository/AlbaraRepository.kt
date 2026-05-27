package cat.copernic.easytraza.feature.albara.domain.repository

import cat.copernic.easytraza.core.dto.AlbaraProveidorCreateDTO
import cat.copernic.easytraza.core.dto.AlbaraProveidorDTO

/**
 * Contracte del repositori encarregat de gestionar les operacions
 * relacionades amb els albarans de proveïdor dins del domini d’EasyTraza.
 *
 * Aquesta interfície defineix les accions principals que la capa de dades
 * ha d’implementar, independentment de si la informació prové d’una API,
 * base de dades local o qualsevol altra font.
 *
 * Les funcions retornen [Result] per permetre un maneig segur d’errors
 * des de la capa de presentació.
 */
interface AlbaraRepository {

    /**
     * Crea un nou albarà de proveïdor.
     *
     * @param request Dades necessàries per registrar l’albarà.
     * @return Un [Result] amb l’albarà creat o un error si la creació falla.
     */
    suspend fun createAlbara(
        request: AlbaraProveidorCreateDTO
    ): Result<AlbaraProveidorDTO>

    /**
     * Obté la llista completa d’albarans registrats.
     *
     * @return Un [Result] amb la llista d’albarans o un error en cas de fallada.
     */
    suspend fun getAlbarans(): Result<List<AlbaraProveidorDTO>>

    /**
     * Recupera un albarà concret pel seu identificador.
     *
     * @param id Identificador únic de l’albarà.
     * @return Un [Result] amb l’albarà trobat o un error si no existeix.
     */
    suspend fun getAlbaraById(id: Long): Result<AlbaraProveidorDTO>
}
