package cat.copernic.easytraza.core.components

import androidx.compose.runtime.Composable

/**
 * Diàleg de confirmació estàndard basat en [EasyModal].
 *
 * Aquest component proporciona una interfície senzilla per mostrar
 * un diàleg amb títol, missatge i accions de confirmació/cancel·lació.
 * És útil per validar accions crítiques com eliminar, tancar o modificar dades.
 *
 * @param title Títol del diàleg.
 * @param message Missatge explicatiu o descripció de l'acció a confirmar.
 * @param onDismiss Acció executada quan l'usuari cancel·la o tanca el diàleg.
 * @param onConfirm Acció executada quan l'usuari confirma l'operació.
 */
@Composable
fun EasyConfirmDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    EasyModal(
        title = title,
        message = message,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}
