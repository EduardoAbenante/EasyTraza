package cat.copernic.easytraza.feature.user.data

import cat.copernic.easytraza.core.dto.UsuariDTO
import cat.copernic.easytraza.feature.usuari.data.remote.UsuariApiService
import cat.copernic.easytraza.feature.usuari.domain.repository.UsuariRepository
import javax.inject.Inject

/**
 * Implementació del repositori d’usuaris que connecta la capa de domini
 * amb la font de dades remota mitjançant [UsuariApiService].
 *
 * Aquesta classe encapsula tota la lògica de:
 * - Fer crides HTTP al backend.
 * - Validar respostes i codis d’estat.
 * - Convertir resultats en [Result] per a una gestió d’errors segura.
 *
 * No aplica transformacions addicionals, mantenint un comportament
 * predictible i alineat amb la resta de repositoris del projecte.
 */
class UsuariRepositoryImpl @Inject constructor(
    private val api: UsuariApiService
) : UsuariRepository {

    /**
     * Obté tots els usuaris registrats al backend.
     *
     * @return `Result` amb la llista d’usuaris o un error en cas de fallada.
     */
    override suspend fun getUsuaris(): Result<List<UsuariDTO>> {
        return try {
            val response = api.getAllUsuaris()

            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error obteniendo usuarios"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obté un usuari concret pel seu identificador.
     *
     * @param id Identificador de l’usuari.
     * @return `Result` amb l’usuari o un error si no existeix o la crida falla.
     */
    override suspend fun getUsuariById(id: Long): Result<UsuariDTO> {
        return try {
            val response = api.getUsuariById(id)

            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Usuario no encontrado"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
