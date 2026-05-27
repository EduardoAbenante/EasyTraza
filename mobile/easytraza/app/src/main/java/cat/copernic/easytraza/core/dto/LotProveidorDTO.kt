package cat.copernic.easytraza.core.dto

import java.time.LocalDate

data class LotProveidorDTO(
    val id: Long,
    val idLot: String,
    val dataCaducitat: LocalDate,
    val dataObertura: LocalDate?,
    val dataTancament: LocalDate?,
    val quantitat: Double,
    val unitat: String,
    val estat: String,
    val materiaPrimeraId: Long
)
