package cat.copernic.easytraza.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.easytraza.feature.settings.domain.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel encarregat de gestionar la configuració del servidor dins
 * de la UI d’EasyTraza.
 *
 * Funcionalitats principals:
 * - Exposar la IP del servidor com un `StateFlow` reactiu.
 * - Permetre guardar una nova IP de manera persistent.
 *
 * Aquest ViewModel utilitza [SettingsRepository] per accedir al mecanisme
 * de persistència (DataStore) i converteix el `Flow` original en un
 * `StateFlow` mitjançant `stateIn`, assegurant que la UI sempre disposi
 * d’un valor inicial i d’actualitzacions automàtiques.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository
): ViewModel() {

    /**
     * Flux reactiu que conté la IP del servidor.
     *
     * - `initialValue = null` indica que encara no s’ha carregat cap IP.
     * - `SharingStarted.WhileSubscribed(5000)` optimitza la recollida
     *   mantenint el flux actiu mentre hi ha observadors.
     */
    val serverIp = repository.getServerIp()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    /**
     * Desa una nova IP del servidor al repositori.
     *
     * @param ip Nova IP a guardar.
     */
    fun guardarIp(ip: String) {
        viewModelScope.launch {
            repository.setServerIp(ip)
        }
    }
}
