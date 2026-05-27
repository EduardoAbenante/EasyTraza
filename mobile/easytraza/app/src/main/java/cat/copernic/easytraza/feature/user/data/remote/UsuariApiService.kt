package cat.copernic.easytraza.feature.usuari.data.remote

import cat.copernic.easytraza.core.dto.UsuariCreateDTO
import cat.copernic.easytraza.core.dto.UsuariDTO
import retrofit2.Response
import retrofit2.http.*

/**
 * Servei Retrofit encarregat de comunicar-se amb el backend per gestionar
 * les operacions relacionades amb els usuaris del sistema.
 *
 * Aquesta interfície forma part de la capa remota del mòdul d’usuaris i
 * proporciona accés als endpoints REST per:
 * - Obtenir tots els usuaris.
 * - Consultar un usuari concret.
 * - Actualitzar un usuari existent.
 *
 * Totes les operacions retornen un [Response] per permetre gestionar
 * codis HTTP i errors des de la capa de repositori.
 */
interface UsuariApiService {

    companion object {
        /** Ruta base comuna per a tots els endpoints d’usuaris. */
        const val BASE_URL = "/rest/usuaris/"
    }

    /**
     * Recupera tots els usuaris registrats al sistema.
     *
     * @return [Response] amb la llista de [UsuariDTO].
     */
    @GET(BASE_URL + "read/all")
    suspend fun getAllUsuaris(): Response<List<UsuariDTO>>

    /**
     * Obté un usuari concret pel seu identificador.
     *
     * @param id Identificador de l’usuari.
     * @return [Response] amb l’usuari trobat o un error HTTP.
     */
    @GET(BASE_URL + "{id}")
    suspend fun getUsuariById(
        @Path("id") id: Long
    ): Response<UsuariDTO>

    /**
     * Actualitza un usuari existent.
     *
     * @param id Identificador de l’usuari a modificar.
     * @param dto Dades noves de l’usuari.
     * @return [Response] amb l’usuari actualitzat.
     */
    @PUT(BASE_URL + "{id}")
    suspend fun updateUsuari(
        @Path("id") id: Long,
        @Body dto: UsuariCreateDTO
    ): Response<UsuariDTO>
}
