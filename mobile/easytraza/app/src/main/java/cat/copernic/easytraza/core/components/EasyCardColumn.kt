package cat.copernic.easytraza.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import cat.copernic.easytraza.ui.theme.EasySpacing

/**
 * Variant d'[EasyCard] que organitza el contingut en una columna
 * amb espaiat vertical configurable.
 *
 * Aquest component és útil per crear targetes amb diversos elements
 * alineats verticalment, mantenint un espai consistent entre ells
 * i reutilitzant l'estètica unificada d'EasyTraza.
 *
 * @param spacing Espai vertical entre elements de la columna.
 * @param content Contingut intern de la targeta, proporcionat com a `ColumnScope`.
 */
@Composable
fun EasyCardColumn(
    spacing: Dp = EasySpacing.md,
    content: @Composable ColumnScope.() -> Unit
) {
    EasyCard {
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            content()
        }
    }
}
