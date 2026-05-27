package cat.copernic.easytraza.core.dto

data class LotObrirPreviewDTO(
    val lotActualId: Long,
    val hiHaLotAnterior: Boolean,
    val lotAnteriorId: Long?,
    val lotAnteriorIdLot: String?
)
