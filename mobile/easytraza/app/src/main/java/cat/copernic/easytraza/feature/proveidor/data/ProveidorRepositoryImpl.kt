package cat.copernic.easytraza.feature.proveidor.data

import cat.copernic.easytraza.core.dto.ProveidorDTO
import cat.copernic.easytraza.feature.proveidor.data.remote.ProveidorApiService
import cat.copernic.easytraza.feature.proveidor.domain.ProveidorRepository
import jakarta.inject.Inject

/**
 * Implementació del repositori de proveïdors que comunica
 * la capa de domini amb la font de dades remota mitjançant
 * [ProveidorApiService].
 *
 * Aquesta classe actua com a adaptador simple entre el domini i l’API,
 * delegant totes les operacions al servei Retrofit sense afegir lògica
 * extra. És una implementació lleugera i directa, adequada quan no cal
 * cap transformació ni tractament d’errors especial.
 *
 * Funcionalitats principals:
 * - Obtenir tots els proveïdors registrats al backend.
 */
class ProveidorRepositoryImpl @Inject constructor(
    private val api: ProveidorApiService
) : ProveidorRepository {

    /**
     * Recupera tots els proveïdors disponibles al sistema.
     *
     * @return Llista de [ProveidorDTO] retornada pel backend.
     */
    override suspend fun getProveidors(): List<ProveidorDTO> {
        return api.getProveidors()
    }
}
