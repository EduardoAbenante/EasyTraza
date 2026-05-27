package cat.copernic.easytraza.feature.materiaPrimera.domain.repository

import cat.copernic.easytraza.core.dto.MateriaPrimeraCreateDTO
import cat.copernic.easytraza.core.dto.MateriaPrimeraDTO

/**
 * Contracte del repositori encarregat de gestionar les operacions
 * relacionades amb les matèries primeres dins del domini d’EasyTraza.
 *
 * Aquesta interfície defineix les accions principals que la capa de dades
 * ha d’implementar, independentment de si la informació prové d’una API,
 * base de dades local o qualsevol altra font.
 *
 * Les funcions retornen directament els DTO, ja que el backend no utilitza
 * cap embolcall de resposta ni gestió d’errors basada en Result.
 */
interface MateriaPrimeraRepository {

    /**
     * Obté totes les matèries primeres registrades.
     *
     * @return Llista de [MateriaPrimeraDTO].
     */
    suspend fun getAll(): List<MateriaPrimeraDTO>

    /**
     * Crea una nova matèria primera.
     *
     * @param dto Dades necessàries per registrar la matèria primera.
     * @return La matèria primera creada.
     */
    suspend fun create(dto: MateriaPrimeraCreateDTO): MateriaPrimeraDTO
}
