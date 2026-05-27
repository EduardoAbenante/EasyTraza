package cat.copernic.easytraza.core.dto

data class UsuariCreateDTO(
    val nomUsuari: String,
    val esAdmin: Boolean,
    val email: String,
    val password: String?
)