package cat.copernic.easytraza

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import cat.copernic.easytraza.feature.albara.presentation.AlbaraScreen
import cat.copernic.easytraza.feature.lots.presentation.LotProveidorScreen
import cat.copernic.easytraza.feature.settings.presentation.SettingsScreen
import cat.copernic.easytraza.feature.user.presentation.LoginScreen
import cat.copernic.easytraza.feature.user.presentation.UsuariViewModel
import cat.copernic.easytraza.ui.theme.EasytrazaTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Activitat principal d’EasyTraza i punt d’entrada de l’aplicació.
 *
 * Aquesta activitat:
 * - Inicialitza el tema visual.
 * - Activa el mode *edge-to-edge*.
 * - Carrega el composable principal [EasytrazaApp].
 *
 * Està anotada amb [AndroidEntryPoint] per permetre la injecció
 * de dependències amb Hilt.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EasytrazaTheme {
                EasytrazaApp()
            }
        }
    }
}

/**
 * Composable principal de l’aplicació.
 *
 * Gestiona:
 * - L’estat de sessió mitjançant [UsuariViewModel].
 * - La pantalla de login quan no hi ha sessió activa.
 * - La navegació principal quan l’usuari està autenticat.
 *
 * La navegació utilitza [NavigationSuiteScaffold], mostrant
 * diferents pantalles segons la destinació seleccionada:
 * - Lotes
 * - Albaranes
 * - Configuración
 *
 * @param usuariViewModel ViewModel injectat que gestiona la sessió i l’usuari actiu.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun EasytrazaApp(
    usuariViewModel: UsuariViewModel = hiltViewModel()
) {
    val state by usuariViewModel.uiState.collectAsState()

    // Si no hi ha sessió → mostrar pantalla de login
    if (!state.isLogged) {
        LoginScreen(
            onUserSelected = {
                // El login ja es gestiona dins del ViewModel
            }
        )
        return
    }

    // Si hi ha sessió → mostrar navegació principal
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.ALBARANES) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach { destination ->
                item(
                    icon = {
                        Icon(
                            destination.icon,
                            contentDescription = destination.label
                        )
                    },
                    label = { Text(destination.label) },
                    selected = destination == currentDestination,
                    onClick = { currentDestination = destination }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

            when (currentDestination) {
                AppDestinations.LOTS -> LotProveidorScreen()
                AppDestinations.ALBARANES -> AlbaraScreen()
                AppDestinations.SETTINGS -> SettingsScreen()
            }
        }
    }
}

/**
 * Destinacions principals de la navegació d’EasyTraza.
 *
 * Cada entrada defineix:
 * - Una etiqueta visible.
 * - Una icona representativa.
 */
enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    LOTS("Lotes", Icons.Default.Favorite),
    ALBARANES("Albaranes", Icons.Default.Home),
    SETTINGS("Configuración", Icons.Default.AccountBox),
}
