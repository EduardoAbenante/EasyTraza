package cat.copernic.easytraza.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import cat.copernic.easytraza.ui.theme.BrownDark
import cat.copernic.easytraza.ui.theme.EasySpacing

/**
 * Base visual per a camps d'entrada personalitzats dins d'EasyTraza.
 *
 * Aquest component proporciona l'estructura comuna per a tots els camps:
 * alçada fixa, amplada completa, ombra, cantonades arrodonides i espaiat
 * horitzontal consistent. S'utilitza com a contenidor per camps com
 * selectors, camps de text, dates, etc.
 *
 * El color de fons s'ajusta automàticament segons si el camp està habilitat.
 *
 * @param modifier Modificador opcional per personalitzar el contenidor.
 * @param enabled Indica si el camp és interactiu o està deshabilitat.
 * @param content Contingut intern del camp, proporcionat com a `RowScope`.
 */
@Composable
fun EasyFieldBase(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(2.dp, MaterialTheme.shapes.medium)
            .background(
                color = if (enabled) Color.White else Color.LightGray.copy(alpha = 0.3f),
                shape = MaterialTheme.shapes.medium
            )
            .padding(horizontal = EasySpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}
