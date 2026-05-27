package cat.copernic.easytraza.feature.ocr.util

import android.content.Context
import android.net.Uri
import java.io.File

/**
 * Utilitats per treballar amb fitxers dins del mòdul d’OCR.
 *
 * Aquesta classe proporciona funcions per convertir un [Uri] obtingut
 * del selector d’imatges en un fitxer temporal físic dins del directori
 * de memòria cau de l’aplicació. Això és necessari perquè el backend
 * d’OCR requereix rebre un fitxer real en una petició multipart.
 *
 * Característiques:
 * - Genera un fitxer temporal únic amb prefix `ocr_` i extensió `.jpg`.
 * - Copia de manera segura el contingut del `Uri` al fitxer temporal.
 * - Garanteix el tancament correcte dels fluxos d’entrada i sortida.
 */
object FileUtils {

    /**
     * Converteix un [Uri] en un fitxer temporal dins del directori
     * de memòria cau de l’aplicació.
     *
     * @param context Context necessari per accedir al `ContentResolver`.
     * @param uri Referència a la imatge seleccionada.
     * @return Fitxer temporal amb el contingut de la imatge.
     * @throws IllegalArgumentException Si no es pot obrir l’InputStream.
     */
    fun getFileFromUri(context: Context, uri: Uri): File {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Cannot open input stream from URI")

        val tempFile = File.createTempFile("ocr_", ".jpg", context.cacheDir)

        input.use { inputStream ->
            tempFile.outputStream().use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }

        return tempFile
    }
}
