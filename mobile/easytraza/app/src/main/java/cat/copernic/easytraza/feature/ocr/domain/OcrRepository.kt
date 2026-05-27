package cat.copernic.easytraza.feature.ocr.domain

import cat.copernic.easytraza.core.dto.OcrAlbaraDTO
import java.io.File

/**
 * Contracte del repositori encarregat de gestionar el processament
 * d’imatges mitjançant OCR dins del domini d’EasyTraza.
 *
 * Aquesta interfície defineix l’operació principal que la capa de dades
 * ha d’implementar: enviar una imatge al backend i obtenir-ne la
 * informació extreta en forma d’un [OcrAlbaraDTO].
 *
 * La implementació concreta s’encarrega de preparar la petició multipart,
 * comunicar-se amb el backend i validar la resposta.
 */
interface OcrRepository {

    /**
     * Processa una imatge mitjançant OCR.
     *
     * @param file Fitxer d’imatge a analitzar.
     * @return L’albarà extret del contingut de la imatge.
     */
    suspend fun procesarImagen(file: File): OcrAlbaraDTO
}
