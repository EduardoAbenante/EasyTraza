package cat.copernic.easytraza.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cat.copernic.easytraza.ui.theme.BrownDark
import cat.copernic.easytraza.ui.theme.EasySpacing

/**
 * Camp de text personalitzat segons el design system d’EasyTraza.
 *
 * Aquest component encapsula un [TextField] de Material3 dins d’un contenidor
 * estilitzat amb ombra, cantonades arrodonides i colors coherents amb la
 * identitat visual de l’aplicació. Mostra un placeholder quan el camp és buit
 * i pot mostrar un missatge d’error sota el camp.
 *
 * És ideal per a formularis i pantalles que requereixen camps d’entrada
 * consistents i visualment integrats amb la resta del sistema.
 *
 * @param value Valor actual del camp.
 * @param label Text del placeholder quan el camp és buit.
 * @param onChange Callback cridat quan l’usuari modifica el text.
 * @param modifier Modificador opcional per personalitzar el layout.
 * @param enabled Indica si el camp és editable o està deshabilitat.
 * @param error Missatge d’error opcional que es mostra sota el camp.
 * @param visualTransformation Transformació visual del text (per exemple, per contrasenyes).
 */
@Composable
fun EasyTextField(
    value: String,
    label: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    error: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .shadow(2.dp, MaterialTheme.shapes.medium)
                .background(
                    color = if (enabled) Color.White else Color.LightGray.copy(alpha = 0.3f),
                    shape = MaterialTheme.shapes.medium
                )
                .padding(horizontal = EasySpacing.md),
            contentAlignment = Alignment.CenterStart
        ) {
            TextField(
                value = value,
                onValueChange = onChange,
                enabled = enabled,
                visualTransformation = visualTransformation,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = BrownDark),
                placeholder = {
                    Text(
                        text = label,
                        color = BrownDark.copy(alpha = 0.5f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    cursorColor = BrownDark
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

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
