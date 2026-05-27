package cat.copernic.easytraza.core.dto

data class ProveidorDTO(
    val id: Long,
    val nomProveidor: String,
    val cif: String,
    val adreca: String?,
    val anotacions: String?
)