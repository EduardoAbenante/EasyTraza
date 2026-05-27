package cat.copernic.easytraza.core.dto

import java.time.LocalDate

data class AlbaraProveidorDTO(
    val id: Long,
    val dataRecepcio: LocalDate,
    val proveidorId: Long,
    val proveidorNom: String,
    val lots: List<LotProveidorDTO>
)