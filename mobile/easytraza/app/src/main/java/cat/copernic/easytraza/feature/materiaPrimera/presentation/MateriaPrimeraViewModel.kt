package cat.copernic.easytraza.feature.materiaPrimera.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.easytraza.core.dto.MateriaPrimeraCreateDTO
import cat.copernic.easytraza.core.dto.MateriaPrimeraDTO
import cat.copernic.easytraza.feature.materiaPrimera.domain.repository.MateriaPrimeraRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel encarregat de gestionar la lògica de negoci relacionada
 * amb les matèries primeres dins de la UI.
 *
 * Funcionalitats principals:
 * - Carregar totes les matèries primeres.
 * - Crear una nova matèria primera.
 *
 * Utilitza `StateFlow` per exposar l’estat de manera reactiva i segura,
 * permetent que la UI es mantingui sincronitzada amb els canvis.
 *
 * Aquest ViewModel delega totes les operacions al repositori de domini
 * [MateriaPrimeraRepository], mantenint una arquitectura clara i modular.
 */
@HiltViewModel
class MateriaPrimeraViewModel @Inject constructor(
    private val repository: MateriaPrimeraRepository
) : ViewModel() {

    /** Flux amb la llista de matèries primeres carregades. */
    private val _materias = MutableStateFlow<List<MateriaPrimeraDTO>>(emptyList())
    val materias: StateFlow<List<MateriaPrimeraDTO>> = _materias

    /** Indica si s’està realitzant una operació de càrrega. */
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    /** Conté un missatge d’error si alguna operació falla. */
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        loadMaterias()
    }

    /**
     * Carrega totes les matèries primeres des del repositori.
     *
     * Actualitza:
     * - [_isLoading] mentre dura l’operació.
     * - [_materias] amb les dades obtingudes.
     * - [_error] en cas d’error.
     */
    fun loadMaterias() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _materias.value = repository.getAll()
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Error carregant matèries primeres"
            } finally {
                _isLoading.value = false
            }
        }
    }


}
