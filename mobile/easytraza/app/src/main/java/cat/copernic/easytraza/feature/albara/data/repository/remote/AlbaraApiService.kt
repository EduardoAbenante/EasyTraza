package cat.copernic.easytraza.feature.albara.data.repository.remote

import cat.copernic.easytraza.core.dto.AlbaraProveidorCreateDTO
import cat.copernic.easytraza.core.dto.AlbaraProveidorDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Servei Retrofit que defineix els endpoints REST relacionats amb
 * la gestió dels albarans de proveïdor.
 *
 * Aquesta interfície forma part de la capa remota del mòdul de dades
 * i proporciona accés directe a les operacions exposades pel backend.
 * Totes les funcions retornen un [Response] per permetre que la capa
 * de repositori interpreti els codis HTTP i gestioni els errors
 * de manera controlada.
 *
 * Endpoints disponibles:
 * - Crear un albarà.
 * - Obtenir tots els albarans.
 * - Obtenir un albarà per ID.
 */
interface AlbaraApiService {

    companion object {
        /** Ruta base comuna per a tots els endpoints d’albarans. */
        const val BASE_URL = "/rest/albara/"
    }

    /**
     * Crea un nou albarà al backend.
     *
     * @param request Dades necessàries per registrar l’albarà.
     * @return [Response] que conté l’albarà creat o un error HTTP.
     */
    @POST(BASE_URL + "create")
    suspend fun createAlbara(
        @Body request: AlbaraProveidorCreateDTO
    ): Response<AlbaraProveidorDTO>

    /**
     * Recupera la llista completa d’albarans registrats.
     *
     * @return [Response] amb la llista d’albarans o un error HTTP.
     */
    @GET("albara-proveidor")
    suspend fun getAllAlbarans(): Response<List<AlbaraProveidorDTO>>

    /**
     * Obté un albarà concret pel seu identificador.
     *
     * @param id Identificador únic de l’albarà.
     * @return [Response] amb l’albarà trobat o un error HTTP.
     */
    @GET("albara-proveidor/{id}")
    suspend fun getAlbaraById(
        @Path("id") id: Long
    ): Response<AlbaraProveidorDTO>
}
