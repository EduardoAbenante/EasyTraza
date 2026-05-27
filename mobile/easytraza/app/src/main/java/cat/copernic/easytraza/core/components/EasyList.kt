package cat.copernic.easytraza.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cat.copernic.easytraza.ui.theme.EasySpacing

/**
 * Llista vertical reutilitzable basada en [LazyColumn], amb espaiat configurable
 * i suport per a claus estables.
 *
 * Aquest component simplifica la creació de llistes en Compose, permetent
 * definir només els elements i el contingut de cada fila. Manté un espai
 * vertical consistent i millora el rendiment gràcies al paràmetre [key].
 *
 * @param items Llista d'elements a mostrar.
 * @param spacing Espai vertical entre elements de la llista.
 * @param key Funció que retorna una clau única per a cada element, útil per a recomposicions eficients.
 * @param itemContent Contingut composable que representa cada element de la llista.
 */
@Composable
fun <T> EasyList(
    items: List<T>,
    spacing: Dp = EasySpacing.md,
    key: (T) -> Any,
    itemContent: @Composable (T) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(spacing)) {
        items(items, key = key) { item ->
            itemContent(item)
        }
    }
}
