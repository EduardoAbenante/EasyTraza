package cat.copernic.easytraza.feature.lots.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.easytraza.core.dto.LotObrirPreviewDTO
import cat.copernic.easytraza.core.dto.LotProveidorDTO
import cat.copernic.easytraza.core.dto.MateriaPrimeraDTO
import cat.copernic.easytraza.feature.lots.domain.LotProveidorRepository
import cat.copernic.easytraza.feature.materiaPrimera.domain.repository.MateriaPrimeraRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Estat immutable que representa la informació necessària per mostrar
 * i gestionar els lots d’una matèria primera.
 *
 * Inclou:
 * - Llista de lots carregats.
 * - Previsualització d’obertura d’un lot.
 * - Estat de càrrega i errors.
 * - Indicador d’èxit per a operacions completes.
 */
data class LotProveidorUiState(
    val lots: List<LotProveidorDTO> = emptyList(),
    val preview: LotObrirPreviewDTO? = null,
    val isLoading: Boolean = false,
    val success: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel encarregat de gestionar la lògica de negoci relacionada
 * amb els lots de proveïdor:
 *
 * - Carregar matèries primeres.
 * - Carregar lots filtrats per matèria.
 * - Previsualitzar l’obertura d’un lot.
 * - Obrir i tancar lots.
 *
 * Manté un estat observable [uiState] consumit per la UI i actualitzat
 * de manera reactiva. Utilitza repositoris de domini per accedir a dades
 * remotes i encapsula totes les operacions en coroutines.
 */
@HiltViewModel
class LotProveidorViewModel @Inject constructor(
    private val repository: LotProveidorRepository,
    private val materiaRepo: MateriaPrimeraRepository
) : ViewModel() {

    /** Estat principal de la pantalla. */
    var uiState by mutableStateOf(LotProveidorUiState())
        private set

    /** Llista de matèries primeres disponibles. */
    var materias by mutableStateOf<List<MateriaPrimeraDTO>>(emptyList())
        private set

    /** Identificador temporal del lot seleccionat per obrir. */
    private var lotActualId: Long? = null

    /**
     * Assigna el lot actual sobre el qual es vol operar.
     */
    fun setLotActual(id: Long) {
        lotActualId = id
    }

    /**
     * Retorna l’ID del lot actual seleccionat.
     */
    fun getLotActualId(): Long? = lotActualId

    init {
        loadMaterias()
    }

    /**
     * Carrega totes les matèries primeres disponibles.
     */
    fun loadMaterias() {
        viewModelScope.launch {
            try {
                materias = materiaRepo.getAll()
            } catch (e: Exception) {
                uiState = uiState.copy(error = "Error carregant matèries primeres")
            }
        }
    }

    /**
     * Carrega tots els lots associats a una matèria primera.
     *
     * @param idMateria Identificador de la matèria primera.
     */
    fun loadLotsByMateria(idMateria: Long) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, error = null)

            val result = repository.getLotsByMateria(idMateria)

            uiState = result.fold(
                onSuccess = { lots ->
                    uiState.copy(
                        lots = ordenarLots(lots),
                        isLoading = false
                    )
                },
                onFailure = { e ->
                    uiState.copy(
                        isLoading = false,
                        error = e.message ?: "Error desconegut"
                    )
                }
            )
        }
    }

    /**
     * Obté una previsualització abans d’obrir un lot.
     *
     * @param id Identificador del lot.
     */
    fun preObrirLot(id: Long) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, error = null)

            val result = repository.preObrirLot(id)

            uiState = result.fold(
                onSuccess = { preview ->
                    uiState.copy(
                        preview = preview,
                        isLoading = false
                    )
                },
                onFailure = { e ->
                    uiState.copy(
                        isLoading = false,
                        error = e.message ?: "Error desconegut"
                    )
                }
            )
        }
    }

    /**
     * Confirma l’obertura del lot seleccionat.
     *
     * @param idMateria Matèria primera a la qual pertany el lot.
     */
    fun obrirLot(idMateria: Long) {
        val id = lotActualId ?: return

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, error = null)

            val result = repository.obrirLot(id)

            uiState = result.fold(
                onSuccess = {
                    loadLotsByMateria(idMateria)
                    uiState.copy(
                        success = true,
                        isLoading = false,
                        preview = null
                    )
                },
                onFailure = { e ->
                    uiState.copy(
                        isLoading = false,
                        error = e.message ?: "Error desconegut"
                    )
                }
            )
        }
    }

    /**
     * Tanca un lot obert.
     *
     * @param id Identificador del lot.
     * @param idMateria Matèria primera per recarregar els lots després del tancament.
     */
    fun tancarLot(id: Long, idMateria: Long) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, error = null)

            val result = repository.tancarLot(id)

            uiState = result.fold(
                onSuccess = {
                    loadLotsByMateria(idMateria)
                    uiState.copy(
                        success = true,
                        isLoading = false
                    )
                },
                onFailure = { e ->
                    uiState.copy(
                        isLoading = false,
                        error = e.message ?: "Error desconegut"
                    )
                }
            )
        }
    }

    /**
     * Ordena els lots segons el seu estat:
     * - OBERT → primer
     * - STOCK → després
     * - TANCAT → últim
     */
    private fun ordenarLots(lots: List<LotProveidorDTO>): List<LotProveidorDTO> {
        return lots.sortedWith(
            compareBy {
                when (it.estat) {
                    "OBERT" -> 0
                    "STOCK" -> 1
                    "TANCAT" -> 2
                    else -> 3
                }
            }
        )
    }

    /**
     * Neteja la previsualització d’obertura.
     */
    fun clearPreview() {
        uiState = uiState.copy(preview = null)
    }

    /**
     * Neteja l’error actual.
     */
    fun clearError() {
        uiState = uiState.copy(error = null)
    }
}
