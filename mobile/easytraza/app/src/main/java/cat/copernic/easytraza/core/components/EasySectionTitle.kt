package cat.copernic.easytraza.core.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cat.copernic.easytraza.ui.theme.BrownDark
import cat.copernic.easytraza.ui.theme.EasySpacing

/**
 * Títol de secció estilitzat segons el design system d’EasyTraza.
 *
 * Aquest component s’utilitza per separar i identificar seccions dins
 * d’una pantalla, aplicant tipografia destacada i un espai inferior
 * consistent per mantenir una jerarquia visual clara.
 *
 * @param text Text del títol de la secció.
 * @param modifier Modificador opcional per personalitzar el layout.
 */
@Composable
fun EasySectionTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = BrownDark,
        modifier = modifier.padding(bottom = EasySpacing.sm)
    )
}
