package cat.copernic.easytraza.core.dto


data class MateriaPrimeraDTO(
    val id: Long,
    val nomMateria: String
)

data class MateriaPrimeraCreateDTO(
    val nomMateria: String
)