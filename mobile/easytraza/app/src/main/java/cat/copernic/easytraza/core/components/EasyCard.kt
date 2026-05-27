package cat.copernic.easytraza.core.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import cat.copernic.easytraza.ui.theme.EasySpacing

/**
 * Targeta d'estil unificat utilitzada com a contenidor visual dins d'EasyTraza.
 *
 * Aquest component encapsula una [Surface] amb ombra, cantonades arrodonides
 * i espaiat intern consistent, proporcionant un contenidor reutilitzable
 * per agrupar contingut de manera clara i coherent amb el disseny de l'app.
 *
 * S'utilitza habitualment per seccions, blocs d'informació o formularis.
 *
 * @param modifier Modificador opcional per personalitzar la targeta.
 * @param content Contingut intern de la targeta, proporcionat com a `ColumnScope`.
 */
@Composable
fun EasyCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .shadow(4.dp, MaterialTheme.shapes.medium),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(EasySpacing.md)
        ) {
            content()
        }
    }
}
