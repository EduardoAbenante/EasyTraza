package cat.copernic.easytraza.feature.proveidor.data.remote

import cat.copernic.easytraza.core.dto.ProveidorDTO
import retrofit2.http.GET

/**
 * Servei Retrofit encarregat de comunicar-se amb el backend
 * per obtenir la llista de proveïdors registrats.
 *
 * Aquesta interfície forma part de la capa remota del mòdul
 * de proveïdors i proporciona un únic endpoint que retorna
 * directament una llista de [ProveidorDTO] sense embolcall
 * de resposta HTTP.
 *
 * El backend exposa l’endpoint `/rest/proveidor/read/all`,
 * que retorna tots els proveïdors disponibles al sistema.
 */
interface ProveidorApiService {

    /**
     * Recupera tots els proveïdors registrats.
     *
     * @return Llista de [ProveidorDTO] retornada pel backend.
     */
    @GET("/rest/proveidor/read/all")
    suspend fun getProveidors(): List<ProveidorDTO>
}
