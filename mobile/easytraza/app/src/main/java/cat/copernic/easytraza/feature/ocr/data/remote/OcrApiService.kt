package cat.copernic.easytraza.feature.ocr.data.remote

import cat.copernic.easytraza.core.dto.OcrAlbaraDTO
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/**
 * Servei Retrofit encarregat de comunicar-se amb el backend per processar
 * imatges mitjançant OCR (reconeixement òptic de caràcters).
 *
 * Aquest servei forma part de la capa remota del mòdul d’OCR i proporciona
 * un únic endpoint que rep una imatge en format multipart i retorna
 * la informació extreta en forma d'[OcrAlbaraDTO].
 *
 * El backend s’encarrega de:
 * - Processar la imatge.
 * - Detectar text rellevant.
 * - Mapar-lo a un albarà estructurat.
 *
 * El servei retorna un [Response] per permetre que la capa de repositori
 * gestioni codis HTTP i possibles errors.
 */
interface OcrApiService {

    companion object {
        /** Ruta base comuna per als endpoints d’OCR. */
        const val BASE_URL = "/rest/ocr/"
    }

    /**
     * Envia una imatge al backend per ser processada amb OCR.
     *
     * @param file Imatge enviada com a part multipart amb el nom "file".
     * @return [Response] amb l’albarà extret o un error HTTP.
     */
    @Multipart
    @POST(BASE_URL + "process")
    suspend fun processImage(
        @Part file: MultipartBody.Part
    ): Response<OcrAlbaraDTO>
}
