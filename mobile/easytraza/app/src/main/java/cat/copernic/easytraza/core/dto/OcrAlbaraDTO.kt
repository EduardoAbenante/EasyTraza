package cat.copernic.easytraza.core.dto

data class OcrAlbaraDTO(
    val proveidorNom: String?,
    val dataRecepcio: String?,
    val linies: List<OcrLiniaDTO>
)