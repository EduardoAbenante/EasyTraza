package cat.copernic.easytraza.feature.materiaPrimera.data

import cat.copernic.easytraza.core.dto.MateriaPrimeraCreateDTO
import cat.copernic.easytraza.core.dto.MateriaPrimeraDTO
import cat.copernic.easytraza.feature.materiaPrimera.data.remote.MateriaPrimeraApiService
import cat.copernic.easytraza.feature.materiaPrimera.domain.repository.MateriaPrimeraRepository
import javax.inject.Inject

/**
 * Implementació del repositori de matèries primeres que comunica
 * la capa de domini amb la font de dades remota mitjançant
 * [MateriaPrimeraApiService].
 *
 * Aquesta classe actua com a adaptador simple entre el domini i l’API,
 * delegant totes les operacions al servei Retrofit sense afegir lògica
 * extra. És una implementació lleugera i directa, adequada quan no cal
 * cap transformació ni tractament d’errors especial.
 *
 * Funcionalitats principals:
 * - Obtenir totes les matèries primeres.
 * - Crear una nova matèria primera.
 */
class MateriaPrimeraRepositoryImpl @Inject constructor(
    private val api: MateriaPrimeraApiService
) : MateriaPrimeraRepository {

    /**
     * Recupera totes les matèries primeres disponibles.
     *
     * @return Llista de [MateriaPrimeraDTO] obtinguda del backend.
     */
    override suspend fun getAll(): List<MateriaPrimeraDTO> {
        return api.getAllMaterias()
    }

    /**
     * Crea una nova matèria primera al backend.
     *
     * @param dto Dades necessàries per registrar la matèria primera.
     * @return La matèria primera creada.
     */
    override suspend fun create(dto: MateriaPrimeraCreateDTO): MateriaPrimeraDTO {
        return api.createMateria(dto)
    }
}
