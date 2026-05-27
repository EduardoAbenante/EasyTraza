package cat.copernic.easytraza.feature.materiaPrimera.data.remote

import cat.copernic.easytraza.core.dto.MateriaPrimeraCreateDTO
import cat.copernic.easytraza.core.dto.MateriaPrimeraDTO
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Body

/**
 * Servei Retrofit que defineix els endpoints REST relacionats amb
 * la gestió de les matèries primeres.
 *
 * Aquesta interfície forma part de la capa remota del mòdul de dades
 * i proporciona accés directe a les operacions exposades pel backend.
 * A diferència d’altres serveis, aquest backend retorna directament
 * els DTO sense embolcallar-los en [retrofit2.Response], fet que
 * simplifica la implementació del repositori.
 *
 * Endpoints disponibles:
 * - Obtenir totes les matèries primeres.
 * - Crear una nova matèria primera.
 */
interface MateriaPrimeraApiService {

    companion object {
        /** Ruta base comuna per a tots els endpoints de matèries primeres. */
        const val BASE_URL = "/rest/materia-primera/"
    }

    /**
     * Recupera totes les matèries primeres registrades al sistema.
     *
     * @return Llista de [MateriaPrimeraDTO] retornada pel backend.
     */
    @GET(BASE_URL + "read/all")
    suspend fun getAllMaterias(): List<MateriaPrimeraDTO>

    /**
     * Crea una nova matèria primera al backend.
     *
     * @param dto Dades necessàries per registrar la matèria primera.
     * @return La matèria primera creada.
     */
    @POST(BASE_URL + "create")
    suspend fun createMateria(
        @Body dto: MateriaPrimeraCreateDTO
    ): MateriaPrimeraDTO
}
