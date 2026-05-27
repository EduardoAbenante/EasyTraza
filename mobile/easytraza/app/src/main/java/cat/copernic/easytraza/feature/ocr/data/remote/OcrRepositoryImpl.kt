package cat.copernic.easytraza.feature.ocr.data.remote

import cat.copernic.easytraza.core.dto.OcrAlbaraDTO
import cat.copernic.easytraza.feature.ocr.domain.OcrRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import javax.inject.Inject
import java.io.File

/**
 * Implementació del repositori d’OCR que comunica la capa de domini
 * amb el backend mitjançant [OcrApiService].
 *
 * Aquesta classe s’encarrega de:
 * - Convertir un fitxer d’imatge en una petició multipart.
 * - Enviar-lo al backend per ser processat amb OCR.
 * - Validar la resposta i retornar un [OcrAlbaraDTO].
 *
 * Si el backend retorna un codi d’error o una resposta buida,
 * es llancen excepcions per garantir un comportament controlat
 * a la capa superior.
 */
class OcrRepositoryImpl @Inject constructor(
    private val api: OcrApiService
) : OcrRepository {

    /**
     * Processa una imatge mitjançant OCR enviant-la al backend.
     *
     * @param file Fitxer d’imatge a processar.
     * @return L’albarà extret del contingut de la imatge.
     * @throws RuntimeException Si la resposta no és satisfactòria
     *         o si el backend retorna un cos buit.
     */
    override suspend fun procesarImagen(file: File): OcrAlbaraDTO {

        val requestFile = file.asRequestBody("image/*".toMediaType())

        val multipart = MultipartBody.Part.createFormData(
            "file",
            file.name,
            requestFile
        )

        val response = api.processImage(multipart)

        if (!response.isSuccessful) {
            throw RuntimeException("Error OCR: ${response.code()}")
        }

        return response.body()
            ?: throw RuntimeException("Resposta OCR buida")
    }
}
