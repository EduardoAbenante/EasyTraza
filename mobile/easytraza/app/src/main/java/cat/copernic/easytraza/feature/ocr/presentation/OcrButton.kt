package cat.copernic.easytraza.feature.ocr.presentation

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cat.copernic.easytraza.core.components.EasyButton
import cat.copernic.easytraza.core.components.EasyButtonStyle
import cat.copernic.easytraza.feature.ocr.util.FileUtils
import java.io.File

/**
 * Botó reutilitzable que permet seleccionar una imatge de la galeria
 * i enviar-la al sistema d’OCR.
 *
 * Aquest component encapsula tota la lògica necessària per:
 * - Obrir el selector d’imatges del dispositiu.
 * - Convertir el `Uri` retornat en un fitxer temporal.
 * - Retornar el fitxer a la capa superior mitjançant [onImageSelected].
 *
 * Forma part del design system d’EasyTraza utilitzant [EasyButton]
 * i està pensat per integrar-se fàcilment en qualsevol pantalla
 * que necessiti funcionalitat OCR.
 *
 * @param onImageSelected Callback que rep el fitxer seleccionat.
 * @param modifier Modificador opcional per personalitzar el botó.
 */
@Composable
fun OcrButton(
    onImageSelected: (File) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val file = FileUtils.getFileFromUri(context, it)
            onImageSelected(file)
        }
    }

    EasyButton(
        text = "OCR",
        style = EasyButtonStyle.Primary,
        onClick = { launcher.launch("image/*") },
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    )
}
