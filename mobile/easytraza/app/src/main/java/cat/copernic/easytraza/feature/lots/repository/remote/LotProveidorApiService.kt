package cat.copernic.easytraza.feature.lots.repository.remote

import cat.copernic.easytraza.core.dto.LotObrirPreviewDTO
import cat.copernic.easytraza.core.dto.LotProveidorCreateDTO
import cat.copernic.easytraza.core.dto.LotProveidorDTO
import retrofit2.Response
import retrofit2.http.*

/**
 * Servei Retrofit que defineix els endpoints REST relacionats amb
 * la gestió dels lots de proveïdor.
 *
 * Aquesta interfície forma part de la capa remota del mòdul de dades
 * i proporciona accés directe a les operacions exposades pel backend.
 * Totes les funcions retornen un [Response] per permetre que la capa
 * de repositori interpreti els codis HTTP i gestioni els errors
 * de manera controlada.
 *
 * Endpoints disponibles:
 * - Crear un lot.
 * - Obtenir tots els lots.
 * - Obtenir lots filtrats per matèria primera.
 * - Previsualitzar l’obertura d’un lot.
 * - Obrir un lot.
 * - Tancar un lot.
 */
interface LotProveidorApiService {

    companion object {
        /** Ruta base comuna per a tots els endpoints de lots de proveïdor. */
        const val BASE_URL = "/rest/lot-proveidor/"
    }

    /**
     * Crea un nou lot de proveïdor al backend.
     *
     * @param request Dades necessàries per registrar el lot.
     * @return [Response] amb el lot creat o un error HTTP.
     */
    @POST(BASE_URL + "create")
    suspend fun createLot(
        @Body request: LotProveidorCreateDTO
    ): Response<LotProveidorDTO>

    /**
     * Recupera tots els lots registrats.
     *
     * @return [Response] amb la llista de lots o un error HTTP.
     */
    @GET(BASE_URL + "read/all")
    suspend fun getAllLots(): Response<List<LotProveidorDTO>>

    /**
     * Obté tots els lots associats a una matèria primera concreta.
     *
     * @param idMateria Identificador de la matèria primera.
     * @return [Response] amb la llista de lots o un error HTTP.
     */
    @GET(BASE_URL + "read/by-materia/{idMateria}")
    suspend fun getLotsByMateria(
        @Path("idMateria") idMateria: Long
    ): Response<List<LotProveidorDTO>>

    /**
     * Obté una previsualització abans d’obrir un lot.
     *
     * @param id Identificador del lot.
     * @return [Response] amb la informació de previsualització o un error HTTP.
     */
    @GET(BASE_URL + "{id}/preobrir")
    suspend fun preObrirLot(
        @Path("id") id: Long
    ): Response<LotObrirPreviewDTO>

    /**
     * Confirma l’obertura d’un lot.
     *
     * @param id Identificador del lot.
     * @return [Response] buit si l’operació té èxit o un error HTTP.
     */
    @POST(BASE_URL + "{id}/obrir")
    suspend fun obrirLot(
        @Path("id") id: Long
    ): Response<Void>

    /**
     * Tanca un lot obert.
     *
     * @param id Identificador del lot.
     * @return [Response] buit si l’operació té èxit o un error HTTP.
     */
    @POST(BASE_URL + "{id}/tancar")
    suspend fun tancarLot(
        @Path("id") id: Long
    ): Response<Void>
}
