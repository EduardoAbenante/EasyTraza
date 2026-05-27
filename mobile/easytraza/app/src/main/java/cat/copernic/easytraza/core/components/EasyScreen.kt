package cat.copernic.easytraza.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import cat.copernic.easytraza.ui.theme.EasySpacing

/**
 * Contenidor base per a pantalles d’EasyTraza.
 *
 * Aquest component proporciona una estructura vertical amb espaiat configurable
 * i opcionalment scrollable. S’utilitza com a layout principal per a pantalles
 * que necessiten una disposició consistent, marges amplis i separació clara
 * entre seccions.
 *
 * Quan `scrollable` és `true`, el contingut es mostra dins d’una columna
 * amb scroll vertical. Si és `false`, la pantalla queda fixa però manté
 * el mateix espaiat i padding.
 *
 * @param modifier Modificador opcional per personalitzar el contenidor.
 * @param scrollable Indica si la pantalla ha de permetre scroll vertical.
 * @param spacing Espai vertical entre elements de la pantalla.
 * @param content Contingut composable de la pantalla, proporcionat com a `ColumnScope`.
 */
@Composable
fun EasyScreen(
    modifier: Modifier = Modifier,
    scrollable: Boolean = false,
    spacing: Dp = EasySpacing.lg,
    content: @Composable ColumnScope.() -> Unit
) {
    val internalModifier = if (scrollable) {
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(EasySpacing.lg)
    } else {
        modifier
            .fillMaxSize()
            .padding(EasySpacing.lg)
    }

    Column(
        modifier = internalModifier,
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        content()
    }
}
