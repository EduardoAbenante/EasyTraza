package cat.copernic.easytraza.feature.settings.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cat.copernic.easytraza.core.components.*
import cat.copernic.easytraza.ui.theme.BrownDark
import cat.copernic.easytraza.ui.theme.EasySpacing

/**
 * Pantalla de configuració del servidor dins d’EasyTraza.
 *
 * Aquesta UI permet:
 * - Consultar la IP actual configurada.
 * - Modificar-la i guardar-la de manera persistent.
 *
 * La pantalla utilitza el *design system* propi (EasyScreen, EasyCard,
 * EasyTextField, EasyPrimaryButton…) per mantenir coherència visual
 * i una experiència d’usuari clara i neta.
 *
 * El ViewModel associat ([SettingsViewModel]) exposa:
 * - Un flux amb la IP actual.
 * - Una funció per guardar una nova IP.
 *
 * La UI és completament reactiva: quan la IP canvia al DataStore,
 * la pantalla s’actualitza automàticament.
 *
 * @param viewModel ViewModel injectat amb Hilt que gestiona la lògica
 *                  de configuració.
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val ip by viewModel.serverIp.collectAsState()
    var textFieldValue by remember(ip) { mutableStateOf(ip ?: "") }
    var savedMessage by remember { mutableStateOf(false) }

    EasyScreen {

        EasySectionTitle("Configuración del servidor")

        EasyCardColumn(spacing = EasySpacing.md) {

            EasyTextField(
                value = textFieldValue,
                label = "IP del servidor",
                onChange = {
                    textFieldValue = it
                    savedMessage = false
                }
            )

            EasyPrimaryButton(
                text = "Guardar IP",
                onClick = {
                    viewModel.guardarIp(textFieldValue)
                    savedMessage = true
                }
            )

            if (savedMessage) {
                Text(
                    text = "IP guardada correctamente",
                    color = BrownDark,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(EasySpacing.lg))

        EasySectionTitle("IP actual")

        EasyCard {
            Text(
                text = ip ?: "No configurada",
                color = BrownDark,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(EasySpacing.md)
            )
        }
    }
}
