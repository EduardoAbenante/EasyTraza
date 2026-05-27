package cat.copernic.easytraza.feature.lots.domain

import cat.copernic.easytraza.core.dto.LotObrirPreviewDTO
import cat.copernic.easytraza.core.dto.LotProveidorCreateDTO
import cat.copernic.easytraza.core.dto.LotProveidorDTO

/**
 * Contracte del repositori encarregat de gestionar les operacions
 * relacionades amb els lots de proveïdor dins del domini d’EasyTraza.
 *
 * Aquesta interfície defineix les accions principals que la capa de dades
 * ha d’implementar, independentment de si la informació prové d’una API,
 * base de dades local o qualsevol altra font.
 *
 * Les funcions retornen [Result] per permetre un maneig segur d’errors
 * des de la capa de presentació i evitar excepcions no controlades.
 */
interface LotProveidorRepository {

    /**
     * Crea un nou lot de proveïdor.
     *
     * @param request Dades necessàries per registrar el lot.
     * @return Un [Result] amb el lot creat o un error si la creació falla.
     */
    suspend fun createLot(request: LotProveidorCreateDTO): Result<LotProveidorDTO>

    /**
     * Obté tots els lots associats a una matèria primera concreta.
     *
     * @param idMateria Identificador de la matèria primera.
     * @return Un [Result] amb la llista de lots o un error si la petició falla.
     */
    suspend fun getLotsByMateria(idMateria: Long): Result<List<LotProveidorDTO>>

    /**
     * Obté una previsualització abans d’obrir un lot.
     *
     * Aquesta operació permet validar i mostrar informació rellevant
     * abans de confirmar l’obertura del lot.
     *
     * @param id Identificador del lot.
     * @return Un [Result] amb la previsualització o un error.
     */
    suspend fun preObrirLot(id: Long): Result<LotObrirPreviewDTO>

    /**
     * Confirma l’obertura d’un lot.
     *
     * @param id Identificador del lot.
     * @return Un [Result] buit si l’operació té èxit o un error si falla.
     */
    suspend fun obrirLot(id: Long): Result<Unit>

    /**
     * Tanca un lot obert.
     *
     * @param id Identificador del lot.
     * @return Un [Result] buit si l’operació té èxit o un error si falla.
     */
    suspend fun tancarLot(id: Long): Result<Unit>
}
