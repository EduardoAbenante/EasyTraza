package cat.copernic.easytraza.core.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Botó primari preconfigurat segons el design system d’EasyTraza.
 *
 * Aquest component és un embolcall d’[EasyButton] amb l’estil
 * [EasyButtonStyle.Primary] aplicat per defecte i una alçada estàndard.
 * S’utilitza per a accions principals o destacades dins de la interfície.
 *
 * @param text Text visible del botó.
 * @param onClick Acció executada quan l’usuari prem el botó.
 * @param modifier Modificador opcional per personalitzar el layout.
 */
@Composable
fun EasyPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    EasyButton(
        text = text,
        style = EasyButtonStyle.Primary,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    )
}
