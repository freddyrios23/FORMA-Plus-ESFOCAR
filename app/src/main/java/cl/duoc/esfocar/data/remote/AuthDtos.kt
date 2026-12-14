package cl.duoc.esfocar.data.remote

data class LoginRequest(
    val correo: String,
    val contrasena: String
)

data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val contrasena: String
)

data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String
)
