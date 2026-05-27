package cat.copernic.easytraza.feature.albara.presentation

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.easytraza.core.dto.*
import cat.copernic.easytraza.feature.albara.domain.repository.AlbaraRepository
import cat.copernic.easytraza.feature.materiaPrimera.domain.repository.MateriaPrimeraRepository
import cat.copernic.easytraza.feature.ocr.domain.OcrRepository
import cat.copernic.easytraza.feature.proveidor.domain.ProveidorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

/**
 * Estat immutable que representa totes les dades necessàries per gestionar
 * la creació d’un albarà dins de la UI.
 *
 * Inclou la data de recepció, el proveïdor seleccionat, la llista de lots,
 * així com estats de càrrega, èxit i errors.
 *
 * Aquest estat és consumit directament per la pantalla [AlbaraScreen].
 */
data class AlbaraUiState(
    val dataRecepcio: LocalDate? = null,
    val proveidorId: Long? = null,
    val lots: List<LotFormState> = emptyList(),

    val isLoading: Boolean = false,
    val success: Boolean = false,
    val error: String? = null
)

/**
 * Estat d’un lot dins del formulari d’albarà.
 *
 * Cada lot conté informació essencial per a la traçabilitat:
 * identificador intern estable, ID del lot, matèria primera,
 * quantitat, unitat i data de caducitat.
 *
 * Aquest estat és gestionat i modificat per [AlbaraViewModel] i
 * representat visualment per [LotItemWeb].
 */
data class LotFormState(
    val internalId: String = UUID.randomUUID().toString(),
    val idLot: String = "",
    val materiaPrimeraId: Long? = null,
    val quantitat: String = "",
    val unitat: String = "",
    val dataCaducitat: LocalDate? = null
)



private const val TAG = "AlbaraVM"

@HiltViewModel
class AlbaraViewModel @Inject constructor(
    private val repository: AlbaraRepository,
    private val provrepository: ProveidorRepository,
    private val materiaRepo: MateriaPrimeraRepository,
    private val ocrRepository: OcrRepository
) : ViewModel() {

    var uiState by mutableStateOf(AlbaraUiState())
        private set

    var proveedores by mutableStateOf<List<ProveidorDTO>>(emptyList())
        private set

    var materias by mutableStateOf<List<MateriaPrimeraDTO>>(emptyList())
        private set

    init {
        loadProveedores()
        loadMaterias()
    }

    /**
     * Assigna la data de recepció seleccionada per l’usuari.
     */
    fun setDataRecepcio(date: LocalDate) {
        uiState = uiState.copy(dataRecepcio = date)
    }
    /**
     * Assigna el proveïdor seleccionat.
     */
    fun setProveidor(id: Long) {
        uiState = uiState.copy(proveidorId = id)
    }
    /**
     * Afegeix un nou lot buit al formulari.
     * Cada lot rep un identificador intern únic.
     */
    fun addLot() {
        uiState = uiState.copy(
            lots = uiState.lots + LotFormState()
        )
    }

    /**
     * Elimina un lot segons la seva posició dins de la llista.
     */
    fun removeLot(index: Int) {
        val updated = uiState.lots.toMutableList()
        updated.removeAt(index)
        uiState = uiState.copy(lots = updated)
    }

    /**
     * Actualitza un lot existent amb noves dades.
     */
    fun updateLot(index: Int, lot: LotFormState) {
        val updated = uiState.lots.toMutableList()
        updated[index] = lot
        uiState = uiState.copy(lots = updated)
    }

    /**
     * Carrega la llista de proveïdors des del backend.
     * En cas d’error, actualitza l’estat amb un missatge d’error.
     */
    fun loadProveedores() {
        viewModelScope.launch {
            try {
                proveedores = provrepository.getProveidors()
            } catch (e: Exception) {
                uiState = uiState.copy(error = "Error cargando proveedores")
            }
        }
    }

    /**
     * Carrega la llista de matèries primeres des del backend.
     */
    fun loadMaterias() {
        viewModelScope.launch {
            try {
                materias = materiaRepo.getAll()
            } catch (e: Exception) {
                uiState = uiState.copy(error = "Error cargando materias")
            }
        }
    }

    /**
     * Valida totes les dades del formulari i, si són correctes,
     * construeix el DTO i envia l’albarà al backend.
     *
     * Gestiona estats de càrrega, errors i èxit.
     */
    fun createAlbara() {
        val state = uiState

        if (state.dataRecepcio == null || state.proveidorId == null) {
            uiState = state.copy(error = "Falten dades!")
            return
        }

        if (state.lots.isEmpty()) {
            uiState = state.copy(error = "Afegeix com a mínim un lot!")
            return
        }

        if (state.lots.any {
                it.idLot.isBlank() ||
                        it.materiaPrimeraId == null ||
                        it.dataCaducitat == null ||
                        it.quantitat.toDoubleOrNull() == null ||
                        it.quantitat.toDoubleOrNull()!! <= 0.0 ||
                        it.unitat.isBlank()
            }) {
            uiState = state.copy(error = "Falten dades al lot!")
            return
        }

        viewModelScope.launch {
            uiState = state.copy(isLoading = true, error = null)

            try {
                val dto = AlbaraProveidorCreateDTO(
                    dataRecepcio = state.dataRecepcio,
                    proveidorId = state.proveidorId,
                    linies = state.lots.map { lot ->
                        LotProveidorCreateDTO(
                            idLot = lot.idLot,
                            dataCaducitat = lot.dataCaducitat!!,
                            quantitat = lot.quantitat.toDouble(),
                            unitat = lot.unitat,
                            materiaPrimeraId = lot.materiaPrimeraId!!
                        )
                    }
                )

                repository.createAlbara(dto)

                uiState = AlbaraUiState(success = true)

            } catch (e: Exception) {
                uiState = state.copy(
                    isLoading = false,
                    error = e.message ?: "Error desconegut"
                )
            }
        }
    }

    /**
     * Processa una imatge mitjançant OCR per extreure automàticament:
     * - proveïdor
     * - data de recepció
     * - llistat de lots
     *
     * Les dades extretes s’integren directament al formulari.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun procesarOcr(file: File) {
        viewModelScope.launch {
            try {
                uiState = uiState.copy(isLoading = true, error = null)

                val ocr = ocrRepository.procesarImagen(file)

                val proveedor = proveedores.find {
                    it.nomProveidor.equals(ocr.proveidorNom, ignoreCase = true)
                }

                val fecha = ocr.dataRecepcio?.let { LocalDate.parse(it) }

                val lotes = ocr.linies.map { linia ->
                    LotFormState(
                        idLot = linia.idLot ?: "",
                        quantitat = linia.quantitat?.toString() ?: "",
                        unitat = linia.unitat ?: "",
                        materiaPrimeraId = findMateriaIdByName(linia.materiaPrimeraNom),
                        dataCaducitat = linia.dataCaducitat?.let { LocalDate.parse(it) }
                    )
                }

                uiState = uiState.copy(
                    proveidorId = proveedor?.id,
                    dataRecepcio = fecha,
                    lots = lotes,
                    isLoading = false
                )

            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    error = "Error processant OCR"
                )
            }
        }
    }

    /**
     * Cerca la matèria primera pel seu nom, ignorant majúscules/minúscules.
     * Retorna el seu ID o `null` si no existeix.
     */
    private fun findMateriaIdByName(name: String?): Long? {
        if (name.isNullOrBlank()) return null

        return materias.find {
            it.nomMateria.equals(name, ignoreCase = true)
        }?.id
    }


}
