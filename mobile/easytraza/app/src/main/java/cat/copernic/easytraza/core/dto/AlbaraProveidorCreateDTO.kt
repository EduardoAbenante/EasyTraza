package cat.copernic.easytraza.core.dto

import java.time.LocalDate

data class AlbaraProveidorCreateDTO(
    val dataRecepcio: LocalDate,
    val proveidorId: Long,
    val linies: List<LotProveidorCreateDTO>
)