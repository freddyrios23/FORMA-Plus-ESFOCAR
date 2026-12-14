package cl.duoc.esfocar.data.remote

import okhttp3.Credentials

// Administra las credenciales y el estado de la sesión activa en memoria
object SessionManager {

    // Guarda el DTO del usuario autenticado devuelto por el backend
    var usuarioActual: UsuarioDto? = null
        private set

    // Guarda el correo del usuario activo
    var correo: String? = null
        private set

    // Guarda la contraseña del usuario activo para peticiones HTTP Basic
    var contrasena: String? = null
        private set

    // Configura la sesión activa tras una autenticación exitosa
    fun iniciarSesion(usuario: UsuarioDto, clave: String) {
        usuarioActual = usuario
        correo = usuario.correo
        contrasena = clave
    }

    // Limpia la sesión y desvincula las credenciales al cerrar sesión
    fun cerrarSesion() {
        usuarioActual = null
        correo = null
        contrasena = null
    }

    // Devuelve el encabezado de autorización HTTP Basic si existen credenciales activas
    fun obtenerHeaderBasic(): String? {
        val user = correo
        val pass = contrasena

        return if (!user.isNullOrBlank() && !pass.isNullOrBlank()) {
            Credentials.basic(user, pass)
        } else {
            null
        }
    }

    // Comprueba si hay una sesión activa configurada
    fun estaAutenticado(): Boolean {
        return usuarioActual != null && !correo.isNullOrBlank() && !contrasena.isNullOrBlank()
    }
}
