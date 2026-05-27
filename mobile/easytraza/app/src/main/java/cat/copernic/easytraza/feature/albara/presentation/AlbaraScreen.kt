package cat.copernic.easytraza.feature.albara.presentation

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import cat.copernic.easytraza.core.components.EasyButton
import cat.copernic.easytraza.core.components.EasyCard
import cat.copernic.easytraza.core.components.EasyCardColumn
import cat.copernic.easytraza.core.components.EasyDateField
import cat.copernic.easytraza.core.components.EasyList
import cat.copernic.easytraza.core.components.EasyPrimaryButton
import cat.copernic.easytraza.core.components.EasyScreen
import cat.copernic.easytraza.core.components.EasySectionTitle
import cat.copernic.easytraza.core.components.EasySelector
import cat.copernic.easytraza.core.components.EasyTextField
import cat.copernic.easytraza.core.dto.MateriaPrimeraDTO
import cat.copernic.easytraza.core.dto.ProveidorDTO
import cat.copernic.easytraza.feature.ocr.presentation.OcrButton
import cat.copernic.easytraza.ui.theme.BgLight
import cat.copernic.easytraza.ui.theme.BrownDark
import cat.copernic.easytraza.ui.theme.BrownMedium
import cat.copernic.easytraza.ui.theme.DangerRed
import cat.copernic.easytraza.ui.theme.EasySpacing
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Pantalla principal per a la creació i edició d’un albarà.
 *
 * Aquesta pantalla utilitza el design system d’EasyTraza per presentar
 * un formulari complet amb camps de data, selector de proveïdor, llistat
 * de lots i accions principals. Gestiona l’estat mitjançant [AlbaraViewModel]
 * i mostra un botó flotant per afegir nous lots.
 *
 * Components personalitzats utilitzats:
 * - [EasyScreen] per a l’estructura general amb scroll.
 * - [EasySectionTitle] per separar seccions.
 * - [EasyCardColumn] per agrupar camps del formulari.
 * - [EasyDateField] per seleccionar la data de recepció.
 * - [EasySelector] per seleccionar el proveïdor.
 * - [EasyPrimaryButton] per a l’acció de guardar.
 * - [OcrButton] per processar imatges amb OCR.
 *
 * @param viewModel ViewModel injectat amb Hilt que gestiona l’estat i les accions.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AlbaraScreen(
    viewModel: AlbaraViewModel = hiltViewModel()
) {
    val state = viewModel.uiState

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.addLot() },
                icon = { Icon(Icons.Default.Add, contentDescription = null, tint = Color.White) },
                text = { Text("Añadir lote", color = Color.White) },
                containerColor = BrownMedium,
                shape = MaterialTheme.shapes.large,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
            )
        },
        floatingActionButtonPosition = FabPosition.End
    ) { innerPadding ->

        EasyScreen(
            scrollable = true,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(BgLight)
                .padding(bottom = EasySpacing.xl)
        ) {

            EasySectionTitle("Datos del albarán")

            EasyCardColumn(spacing = EasySpacing.md) {

                EasyDateField(
                    label = "Fecha recepción",
                    date = state.dataRecepcio,
                    onDateSelected = { viewModel.setDataRecepcio(it) }
                )

                EasySelector(
                    items = viewModel.proveedores,
                    selected = viewModel.proveedores.find { it.id == state.proveidorId },
                    label = { it.nomProveidor },
                    placeholder = "Seleccionar proveedor",
                    onSelect = { viewModel.setProveidor(it.id) }
                )
            }

            Spacer(modifier = Modifier.height(EasySpacing.lg))

            // Sección: Lotes
            EasySectionTitle("Lotes")

            Column(
                verticalArrangement = Arrangement.spacedBy(EasySpacing.md),
                modifier = Modifier.fillMaxWidth()
            ) {
                state.lots.forEach { lot ->
                    LotItemWeb(
                        lot = lot,
                        materias = viewModel.materias,
                        onChange = { updated ->
                            viewModel.updateLot(state.lots.indexOf(lot), updated)
                        },
                        onRemove = {
                            viewModel.removeLot(state.lots.indexOf(lot))
                        }
                    )
                }
            }

            state.error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(EasySpacing.md))

            Column(
                verticalArrangement = Arrangement.spacedBy(EasySpacing.md),
                modifier = Modifier.fillMaxWidth()
            ) {
                OcrButton(
                    onImageSelected = { file ->
                        viewModel.procesarOcr(file)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(2.dp, MaterialTheme.shapes.medium)
                )

                EasyPrimaryButton(
                    text = if (state.isLoading) "Guardando..." else "Guardar albarán",
                    onClick = { viewModel.createAlbara() }
                )
            }

            Spacer(modifier = Modifier.height(EasySpacing.xl)) // ← asegura visibilidad del último elemento
        }
    }
}

/**
 * Element visual que representa un lot dins del formulari d’albarà.
 *
 * Aquest component encapsula tots els camps necessaris per definir un lot:
 * identificador, matèria primera, quantitat, unitat i data de caducitat.
 * Utilitza components personalitzats del design system d’EasyTraza per
 * mantenir coherència visual i funcional.
 *
 * Components utilitzats:
 * - [EasyCardColumn] com a contenidor principal del lot.
 * - [EasyTextField] per als camps de text (ID, quantitat, unitat).
 * - [EasySelector] per seleccionar la matèria primera.
 * - [EasyDateField] per seleccionar la data de caducitat.
 *
 * @param lot Estat actual del lot representat.
 * @param materias Llista de matèries primeres disponibles per seleccionar.
 * @param onChange Callback cridat quan algun camp del lot canvia.
 * @param onRemove Callback cridat quan l’usuari elimina el lot.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun LotItemWeb(
    lot: LotFormState,
    materias: List<MateriaPrimeraDTO>,
    onChange: (LotFormState) -> Unit,
    onRemove: () -> Unit
) {
    EasyCardColumn(spacing = EasySpacing.md) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Lote",
                style = MaterialTheme.typography.titleMedium,
                color = BrownDark
            )

            TextButton(onClick = onRemove) {
                Text(
                    "Eliminar",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        EasyTextField(
            value = lot.idLot,
            label = "ID Lote",
            onChange = { onChange(lot.copy(idLot = it)) }
        )

        EasySelector(
            items = materias,
            selected = materias.find { it.id == lot.materiaPrimeraId },
            label = { it.nomMateria },
            placeholder = "Seleccionar materia prima",
            onSelect = { onChange(lot.copy(materiaPrimeraId = it.id)) }
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(EasySpacing.md),
            modifier = Modifier.fillMaxWidth()
        ) {
            EasyTextField(
                value = lot.quantitat,
                label = "Cantidad",
                modifier = Modifier.weight(1f),
                onChange = { input ->
                    val filtered = input.filter { it.isDigit() || it == '.' }
                    onChange(lot.copy(quantitat = filtered))
                }
            )

            EasyTextField(
                value = lot.unitat,
                label = "Unidad",
                modifier = Modifier.weight(1f),
                onChange = { onChange(lot.copy(unitat = it)) }
            )
        }

        EasyDateField(
            label = "Caducidad",
            date = lot.dataCaducitat,
            onDateSelected = { onChange(lot.copy(dataCaducitat = it)) }
        )
    }
}
