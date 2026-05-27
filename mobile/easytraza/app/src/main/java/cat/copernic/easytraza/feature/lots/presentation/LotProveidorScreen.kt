package cat.copernic.easytraza.feature.lots.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cat.copernic.easytraza.core.components.EasyButton
import cat.copernic.easytraza.core.components.EasyButtonStyle
import cat.copernic.easytraza.core.components.EasyCard
import cat.copernic.easytraza.core.components.EasyCardColumn
import cat.copernic.easytraza.core.components.EasyConfirmDialog
import cat.copernic.easytraza.core.components.EasyList
import cat.copernic.easytraza.core.components.EasyScreen
import cat.copernic.easytraza.core.components.EasySectionTitle
import cat.copernic.easytraza.core.components.EasySelector
import cat.copernic.easytraza.core.dto.LotProveidorDTO
import cat.copernic.easytraza.core.dto.MateriaPrimeraDTO
import cat.copernic.easytraza.ui.theme.BrownDark
import cat.copernic.easytraza.ui.theme.EasySpacing

/**
 * Pantalla de gestió dels lots de proveïdor filtrats per matèria primera.
 *
 * Aquesta pantalla permet:
 * - Seleccionar una matèria primera.
 * - Carregar i mostrar els lots associats.
 * - Obrir o tancar lots segons el seu estat.
 * - Mostrar previsualitzacions abans d’obrir un lot.
 *
 * Utilitza components personalitzats del design system d’EasyTraza:
 * - [EasyScreen] com a contenidor principal.
 * - [EasySectionTitle] per separar seccions.
 * - [EasyCardColumn] per agrupar elements del formulari.
 * - [EasySelector] per seleccionar la matèria primera.
 * - [EasyList] per mostrar la llista de lots.
 * - [EasyConfirmDialog] per confirmar l’obertura d’un lot.
 *
 * @param viewModel ViewModel injectat amb Hilt que gestiona l’estat i les accions.
 */
@Composable
fun LotProveidorScreen(
    viewModel: LotProveidorViewModel = hiltViewModel()
) {
    val state = viewModel.uiState
    val materias = viewModel.materias
    var selectedMateria by remember { mutableStateOf<MateriaPrimeraDTO?>(null) }

    EasyScreen {

        EasySectionTitle("Lotes por materia prima")

        EasyCardColumn(spacing = EasySpacing.md) {

            EasySelector(
                items = materias,
                selected = selectedMateria,
                label = { it.nomMateria },
                placeholder = "Selecciona materia primera",
                onSelect = {
                    selectedMateria = it
                    viewModel.loadLotsByMateria(it.id)
                }
            )

            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = EasySpacing.lg),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            state.error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            selectedMateria?.let {
                EasySectionTitle("Lotes de ${it.nomMateria}")

                EasyList(
                    items = state.lots,
                    key = { it.id }
                ) { lot ->
                    LotItemWeb(
                        lot = lot,
                        onObrir = { id ->
                            viewModel.setLotActual(id)
                            viewModel.preObrirLot(id)
                        },
                        onTancar = { id ->
                            viewModel.tancarLot(id, selectedMateria!!.id)
                        }
                    )
                }
            }
        }

        state.preview?.let { preview ->
            EasyConfirmDialog(
                title = "Abrir lote",
                message = if (preview.hiHaLotAnterior)
                    "⚠️ Hi ha un altre lot obert:\n${preview.lotAnteriorIdLot}\n\nEs tancarà automàticament."
                else
                    "No hi ha cap lot obert. Vols obrir aquest lot?",
                onDismiss = { viewModel.clearPreview() },
                onConfirm = { viewModel.obrirLot(selectedMateria!!.id) }
            )
        }
    }
}


/**
 * Element visual que representa un lot dins de la llista de lots d’una matèria primera.
 *
 * Mostra informació essencial del lot:
 * - ID del lot.
 * - Estat actual (OBERT, STOCK…).
 * - Quantitat i unitat.
 *
 * També mostra accions contextuals segons l’estat:
 * - Obrir lot (quan està en STOCK).
 * - Tancar lot (quan està OBERT).
 *
 * Utilitza components del design system:
 * - [EasyCard] com a contenidor visual.
 * - [EasyButton] per a les accions d’obrir i tancar.
 *
 * @param lot Dades del lot a mostrar.
 * @param onObrir Callback cridat quan l’usuari vol obrir el lot.
 * @param onTancar Callback cridat quan l’usuari vol tancar el lot.
 */
@Composable
fun LotItemWeb(
    lot: LotProveidorDTO,
    onObrir: (Long) -> Unit,
    onTancar: (Long) -> Unit
) {
    EasyCard(modifier = Modifier.fillMaxWidth()) {

        Column(verticalArrangement = Arrangement.spacedBy(EasySpacing.sm)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Lote ${lot.idLot}",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrownDark
                )

                val estatColor = when (lot.estat) {
                    "OBERT" -> Color(0xFFDAA520)
                    "STOCK" -> Color(0xFF2E7D32)
                    else -> BrownDark
                }

                Text(
                    text = lot.estat,
                    color = estatColor,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            Text(
                "Cantidad: ${lot.quantitat} ${lot.unitat}",
                color = BrownDark,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(EasySpacing.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                when (lot.estat) {
                    "STOCK" -> {
                        EasyButton(
                            text = "Abrir lote",
                            style = EasyButtonStyle.Primary,
                            onClick = { onObrir(lot.id) }
                        )
                    }

                    "OBERT" -> {
                        EasyButton(
                            text = "Cerrar lote",
                            style = EasyButtonStyle.Danger,
                            onClick = { onTancar(lot.id) }
                        )
                    }
                }
            }
        }
    }
}






