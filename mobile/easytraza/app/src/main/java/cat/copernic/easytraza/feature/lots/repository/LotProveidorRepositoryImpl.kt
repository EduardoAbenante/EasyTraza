package cat.copernic.easytraza.feature.lots.repository

import cat.copernic.easytraza.core.dto.LotObrirPreviewDTO
import cat.copernic.easytraza.core.dto.LotProveidorCreateDTO
import cat.copernic.easytraza.core.dto.LotProveidorDTO
import cat.copernic.easytraza.feature.lots.domain.LotProveidorRepository
import cat.copernic.easytraza.feature.lots.repository.remote.LotProveidorApiService
import javax.inject.Inject

/**
 * Implementació del repositori de lots de proveïdor que comunica
 * la capa de domini amb la font de dades remota mitjançant
 * [LotProveidorApiService].
 *
 * Aquesta classe encapsula totes les crides a l’API REST i converteix
 * les respostes en objectes [Result], permetent un maneig d’errors
 * segur i controlat des de la capa de presentació.
 *
 * Funcionalitats principals:
 * - Crear un lot de proveïdor.
 * - Obtenir lots filtrats per matèria primera.
 * - Previsualitzar l’obertura d’un lot.
 * - Obrir i tancar lots.
 *
 * Totes les operacions estan envoltades en blocs `try/catch` per capturar
 * excepcions de xarxa, serialització o altres errors inesperats.
 */
class LotProveidorRepositoryImpl @Inject constructor(
    private val api: LotProveidorApiService
) : LotProveidorRepository {

    /**
     * Crea un nou lot de proveïdor al backend.
     *
     * @param request Dades necessàries per registrar el lot.
     * @return Un [Result] amb el lot creat o un error si la petició falla.
     */
    override suspend fun createLot(
        request: LotProveidorCreateDTO
    ): Result<LotProveidorDTO> {
        return try {
            val response = api.createLot(request)

            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error creant el lot: ${response.code()}"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obté tots els lots associats a una matèria primera.
     *
     * @param idMateria Identificador de la matèria primera.
     * @return Un [Result] amb la llista de lots o un error si la petició falla.
     */
    override suspend fun getLotsByMateria(idMateria: Long): Result<List<LotProveidorDTO>> {
        return try {
            val response = api.getLotsByMateria(idMateria)

            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error obtenint lots per matèria"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obté una previsualització abans d’obrir un lot.
     *
     * @param id Identificador del lot.
     * @return Un [Result] amb la previsualització o un error si la petició falla.
     */
    override suspend fun preObrirLot(id: Long): Result<LotObrirPreviewDTO> {
        return try {
            val response = api.preObrirLot(id)

            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error previsualitzant l’obertura"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Confirma l’obertura d’un lot.
     *
     * @param id Identificador del lot.
     * @return Un [Result] buit si l’operació té èxit o un error si falla.
     */
    override suspend fun obrirLot(id: Long): Result<Unit> {
        return try {
            val response = api.obrirLot(id)

            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error obrint el lot"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Tanca un lot obert.
     *
     * @param id Identificador del lot.
     * @return Un [Result] buit si l’operació té èxit o un error si falla.
     */
    override suspend fun tancarLot(id: Long): Result<Unit> {
        return try {
            val response = api.tancarLot(id)

            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error tancant el lot"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
