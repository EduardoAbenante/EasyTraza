package cat.copernic.easytraza.feature.user.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.easytraza.core.dto.UsuariDTO
import cat.copernic.easytraza.core.session.SessionManager
import cat.copernic.easytraza.feature.usuari.domain.repository.UsuariRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel encarregat de gestionar tota la lògica relacionada amb
 * la selecció d’usuari i l’estat de sessió dins d’EasyTraza.
 *
 * Funcionalitats principals:
 * - Carregar la llista d’usuaris des del repositori.
 * - Gestionar l’estat UI (càrrega, error, usuaris, usuari seleccionat).
 * - Controlar la sessió mitjançant [SessionManager].
 * - Permetre iniciar i tancar sessió.
 *
 * Aquest ViewModel segueix un patró reactiu basat en [StateFlow],
 * garantint que la UI es mantingui sempre sincronitzada amb l’estat actual.
 */
@HiltViewModel
class UsuariViewModel @Inject constructor(
    private val repository: UsuariRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    /**
     * Estat immutable de la UI per a la pantalla de selecció d’usuari.
     *
     * @property loading Indica si s’estan carregant els usuaris.
     * @property error Missatge d’error si la càrrega falla.
     * @property usuaris Llista d’usuaris recuperats del backend.
     * @property usuariSeleccionat Usuari actualment seleccionat.
     * @property isLogged Indica si hi ha una sessió activa.
     */
    data class UiState(
        val loading: Boolean = false,
        val error: String? = null,
        val usuaris: List<UsuariDTO> = emptyList(),
        val usuariSeleccionat: UsuariDTO? = null,
        val isLogged: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    init {
        // Si ja hi havia sessió activa, reflectir-ho en la UI
        if (sessionManager.isLogged()) {
            _uiState.value = _uiState.value.copy(
                isLogged = true
            )
        }
    }

    /**
     * Carrega tots els usuaris del repositori i actualitza l’estat UI.
     *
     * Gestiona:
     * - Estat de càrrega.
     * - Resultats correctes.
     * - Errors de xarxa o excepcions.
     */
    fun loadUsuaris() {
        _uiState.value = _uiState.value.copy(loading = true, error = null)

        viewModelScope.launch {
            val result = repository.getUsuaris()

            _uiState.value = result.fold(
                onSuccess = { list ->
                    _uiState.value.copy(
                        loading = false,
                        usuaris = list
                    )
                },
                onFailure = { e ->
                    _uiState.value.copy(
                        loading = false,
                        error = e.message ?: "Error desconegut"
                    )
                }
            )
        }
    }

    /**
     * Inicia sessió amb l’usuari seleccionat.
     *
     * Desa l’ID a [SessionManager] i actualitza l’estat UI.
     *
     * @param usuari Usuari seleccionat.
     */
    fun login(usuari: UsuariDTO) {
        viewModelScope.launch {
            sessionManager.login(usuari.id.toString())
        }

        _uiState.value = _uiState.value.copy(
            usuariSeleccionat = usuari,
            isLogged = true
        )
    }

    /**
     * Tanca la sessió activa i reinicia l’estat UI relacionat.
     */
    fun logout() {
        viewModelScope.launch {
            sessionManager.logout()
        }

        _uiState.value = _uiState.value.copy(
            usuariSeleccionat = null,
            isLogged = false
        )
    }

    /**
     * Esborra el missatge d’error actual.
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
