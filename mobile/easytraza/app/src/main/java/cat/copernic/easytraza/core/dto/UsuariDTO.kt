package cat.copernic.easytraza.core.dto

data class UsuariDTO(
    val id: Long,
    val nomUsuari: String,
    val esAdmin: Boolean,
    val email: String,
    val foto: String?
)
