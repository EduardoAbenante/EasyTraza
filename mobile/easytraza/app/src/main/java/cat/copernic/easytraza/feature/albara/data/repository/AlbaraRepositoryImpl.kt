package cat.copernic.easytraza.feature.albara.data.repository

import cat.copernic.easytraza.core.dto.AlbaraProveidorCreateDTO
import cat.copernic.easytraza.core.dto.AlbaraProveidorDTO
import cat.copernic.easytraza.feature.albara.data.repository.remote.AlbaraApiService
import cat.copernic.easytraza.feature.albara.domain.repository.AlbaraRepository
import javax.inject.Inject

/**
 * Implementació del repositori d’albarans que comunica la capa de domini
 * amb la font de dades remota mitjançant [AlbaraApiService].
 *
 * Aquesta classe encapsula totes les crides a l’API REST i converteix
 * les respostes en objectes [Result], permetent un maneig d’errors
 * segur i controlat des de la capa de presentació.
 *
 * Funcionalitats principals:
 * - Crear un albarà de proveïdor.
 * - Obtenir tots els albarans registrats.
 * - Consultar un albarà concret pel seu identificador.
 *
 * Totes les operacions estan envoltades en blocs `try/catch` per capturar
 * excepcions de xarxa, serialització o altres errors inesperats.
 */
class AlbaraRepositoryImpl @Inject constructor(
    private val api: AlbaraApiService
) : AlbaraRepository {

    /**
     * Envia al backend la sol·licitud per crear un nou albarà.
     *
     * @param request Dades necessàries per registrar l’albarà.
     * @return Un [Result] amb l’albarà creat o un error si la petició falla.
     */
    override suspend fun createAlbara(
        request: AlbaraProveidorCreateDTO
    ): Result<AlbaraProveidorDTO> {
        return try {
            val response = api.createAlbara(request)

            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(
                    Exception("Error creant l’albarà: ${response.code()}")
                )
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Recupera la llista completa d’albarans des del backend.
     *
     * @return Un [Result] amb la llista d’albarans o un error si la petició falla.
     */
    override suspend fun getAlbarans(): Result<List<AlbaraProveidorDTO>> {
        return try {
            val response = api.getAllAlbarans()

            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error obtenint els albarans"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obté un albarà concret pel seu identificador.
     *
     * @param id Identificador únic de l’albarà.
     * @return Un [Result] amb l’albarà trobat o un error si no existeix.
     */
    override suspend fun getAlbaraById(id: Long): Result<AlbaraProveidorDTO> {
        return try {
            val response = api.getAlbaraById(id)

            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Albarà no trobat"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
