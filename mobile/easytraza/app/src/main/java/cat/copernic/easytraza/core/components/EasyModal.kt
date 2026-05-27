package cat.copernic.easytraza.core.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cat.copernic.easytraza.ui.theme.BrownDark
import cat.copernic.easytraza.ui.theme.CreamSoft
import cat.copernic.easytraza.ui.theme.EasySpacing

/**
 * Diàleg modal estilitzat segons la identitat visual d’EasyTraza.
 *
 * Aquest component encapsula un [AlertDialog] de Material3 aplicant-hi
 * colors, tipografies i botons personalitzats per mantenir coherència
 * amb el design system marró/crema de l’aplicació.
 *
 * S’utilitza per mostrar missatges importants, confirmacions i avisos
 * que requereixen una acció explícita de l’usuari.
 *
 * @param title Títol del diàleg.
 * @param message Missatge o descripció de la informació a mostrar.
 * @param onDismiss Acció executada quan l’usuari tanca o cancel·la el diàleg.
 * @param onConfirm Acció executada quan l’usuari confirma l’operació.
 */
@Composable
fun EasyModal(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = EasySpacing.lg),
        title = {
            Text(
                text = title,
                color = BrownDark,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = message,
                color = BrownDark,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            EasyButton(
                text = "Confirmar",
                style = EasyButtonStyle.Primary,
                onClick = onConfirm,
                modifier = Modifier.height(48.dp)
            )
        },
        dismissButton = {
            EasySecondaryButton(
                text = "Cancelar",
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            )
        },
        containerColor = CreamSoft,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 6.dp
    )
}
