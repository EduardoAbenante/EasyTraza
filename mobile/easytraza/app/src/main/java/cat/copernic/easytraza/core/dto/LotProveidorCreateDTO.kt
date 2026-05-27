package cat.copernic.easytraza.core.dto

import java.time.LocalDate

data class LotProveidorCreateDTO(
    val idLot: String,
    val dataCaducitat: LocalDate,
    val quantitat: Double,
    val unitat: String,
    val materiaPrimeraId: Long,
    val dataObertura: LocalDate? = null,
    val dataTancament: LocalDate? = null
)


