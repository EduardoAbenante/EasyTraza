package cat.copernic.easytraza.core.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import cat.copernic.easytraza.ui.theme.BrownDark
import cat.copernic.easytraza.ui.theme.BrownMedium

/**
 * Selector desplegable estilitzat segons el design system d’EasyTraza.
 *
 * Aquest component permet seleccionar un element d’una llista mostrant
 * un camp personalitzat amb estil propi i un menú desplegable. Mostra
 * un placeholder quan no hi ha cap element seleccionat i permet mostrar
 * un missatge d’error amb animació.
 *
 * És ideal per a formularis, filtres i pantalles on cal seleccionar
 * un valor d’entre diverses opcions.
 *
 * @param items Llista d’elements disponibles per seleccionar.
 * @param selected Element actualment seleccionat, o `null` si no n’hi ha.
 * @param label Funció que converteix cada element en el text visible.
 * @param placeholder Text a mostrar quan no hi ha cap selecció.
 * @param onSelect Callback cridat quan l’usuari selecciona un element.
 * @param enabled Indica si el selector és interactiu o està deshabilitat.
 * @param error Missatge d’error opcional que es mostra sota el camp.
 */
@Composable
fun <T> EasySelector(
    items: List<T>,
    selected: T?,
    label: (T) -> String,
    placeholder: String,
    onSelect: (T) -> Unit,
    enabled: Boolean = true,
    error: String? = null
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .shadow(2.dp, RoundedCornerShape(12.dp))
                .background(
                    color = if (enabled) Color.White else Color.LightGray.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable(enabled = enabled) { expanded = true }
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {

            Text(
                text = selected?.let(label) ?: placeholder,
                color = if (selected == null) BrownDark.copy(alpha = 0.5f) else BrownDark,
                style = MaterialTheme.typography.bodyMedium
            )

            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = BrownDark,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .shadow(3.dp, RoundedCornerShape(6.dp))
        ) {
            items.forEachIndexed { index, item ->
                DropdownMenuItem(
                    text = {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label(item),
                                color = BrownDark,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(item)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                )

                if (index < items.lastIndex) {
                    Divider(
                        color = BrownMedium.copy(alpha = 0.2f),
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = error != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }
        }
    }
}
