package cat.copernic.easytraza.core.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cat.copernic.easytraza.ui.theme.BrownDark

/**
 * Botó secundari estilitzat segons el design system d’EasyTraza.
 *
 * Aquest component utilitza un [OutlinedButton] amb cantonades arrodonides
 * i tipografia corporativa. S’utilitza per a accions secundàries o menys
 * prioritàries dins de la interfície, mantenint coherència visual amb
 * l’estètica marró/crema de l’aplicació.
 *
 * @param text Text visible del botó.
 * @param onClick Acció executada quan l’usuari prem el botó.
 * @param modifier Modificador opcional per personalitzar el layout.
 */
@Composable
fun EasySecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(
            text = text,
            color = BrownDark,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
