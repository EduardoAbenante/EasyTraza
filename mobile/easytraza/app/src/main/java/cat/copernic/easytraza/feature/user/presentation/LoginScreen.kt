package cat.copernic.easytraza.feature.user.presentation

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cat.copernic.easytraza.core.dto.UsuariDTO

/**
 * Pantalla de selecció d’usuari d’EasyTraza, utilitzada com a pantalla
 * d’inici de sessió tipus “perfil de Netflix”.
 *
 * Funcionalitats principals:
 * - Carrega automàticament la llista d’usuaris mitjançant [UsuariViewModel].
 * - Mostra un fons amb degradat radial personalitzat.
 * - Presenta els usuaris en una graella de 2 columnes.
 * - Permet seleccionar un usuari i notificar-ho a la capa superior.
 *
 * La UI és reactiva i mostra:
 * - Indicador de càrrega mentre es recuperen els usuaris.
 * - Missatge d’error si la crida falla.
 * - Targetes d’usuari amb avatar (foto o inicial) i estil personalitzat.
 *
 * @param viewModel ViewModel injectat amb Hilt que gestiona la lògica d’usuaris.
 * @param onUserSelected Callback que rep l’usuari seleccionat.
 */
@Composable
fun LoginScreen(
    viewModel: UsuariViewModel = hiltViewModel(),
    onUserSelected: (UsuariDTO) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadUsuaris()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF4A2F1B), // marró fosc
                        Color(0xFFF5E9DD)  // crema suau
                    ),
                    radius = 2500f
                )
            )
    ) {

        when {
            state.loading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color.White
            )

            state.error != null -> Text(
                text = state.error ?: "Error desconegut",
                color = Color.Red,
                modifier = Modifier.align(Alignment.Center)
            )

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "EasyTraza",
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "Qui està utilitzant l'aplicació?",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(32.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.usuaris) { usuari ->
                        UsuariCard(
                            usuari = usuari,
                            onClick = {
                                viewModel.login(usuari)
                                onUserSelected(usuari)
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Targeta visual d’un usuari dins de la pantalla de login.
 *
 * Característiques:
 * - Mostra una foto si l’usuari en té (Base64).
 * - Si no, genera un color únic basat en el nom i mostra la inicial.
 * - Els administradors tenen un marc daurat distintiu.
 * - La targeta és clicable i notifica la selecció.
 *
 * @param usuari Usuari a mostrar.
 * @param onClick Acció a executar en seleccionar-lo.
 */
@Composable
fun UsuariCard(
    usuari: UsuariDTO,
    onClick: () -> Unit
) {
    val bgColor = remember(usuari.nomUsuari) { stringToColor(usuari.nomUsuari) }
    val borderColor = if (usuari.esAdmin)
        Brush.linearGradient(
            listOf(
                Color(0xFFFFE066),
                Color(0xFFCC9A06)
            )
        )
    else
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.15f))
        )

    Column(
        modifier = Modifier
            .clickable { onClick() }
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(if (usuari.foto.isNullOrEmpty()) bgColor else Color.Transparent)
                .border(
                    width = 3.dp,
                    brush = borderColor,
                    shape = RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {

            if (!usuari.foto.isNullOrEmpty()) {
                val bitmap = remember(usuari.foto) {
                    val bytes = Base64.decode(usuari.foto, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                }

                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Foto de ${usuari.nomUsuari}",
                    modifier = Modifier.fillMaxSize()
                )

            } else {
                Text(
                    text = usuari.nomUsuari.first().uppercase(),
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = usuari.nomUsuari,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Genera un color únic i consistent a partir d’un nom.
 *
 * El color es calcula aplicant un hash simple sobre els caràcters
 * del nom i utilitzant-lo com a tonalitat (HSL).
 *
 * @param name Nom de l’usuari.
 * @return Color generat a partir del nom.
 */
fun stringToColor(name: String): Color {
    var hash = 0
    for (char in name) {
        hash = char.code + ((hash shl 5) - hash)
    }
    val hue = kotlin.math.abs(hash) % 360
    return Color.hsl(hue.toFloat(), 0.7f, 0.5f)
}
