package cl.duoc.esfocar.data.remote

import retrofit2.HttpException
import java.io.IOException

// Centraliza la autenticación remota con el backend Spring Boot
class AuthRemoteRepository {

    private val api = RetrofitInstance.moduloApi

    // Realiza la petición POST /api/auth/login
    suspend fun iniciarSesion(correo: String, clave: String): UsuarioDto {
        try {
            val request = LoginRequest(
                correo = correo.trim().lowercase(),
                contrasena = clave
            )
            return api.iniciarSesion(request)
        } catch (e: HttpException) {
            when (e.code()) {
                401 -> throw Exception("Correo o contraseña incorrectos en el servidor.")
                404 -> throw Exception("Usuario no encontrado en el servidor.")
                else -> throw Exception("Error del servidor (${e.code()}). Inténtalo más tarde.")
            }
        } catch (e: IOException) {
            throw Exception("No se pudo conectar con el servidor Spring Boot (10.0.2.2:8080): ${e.localizedMessage}")
        } catch (e: Exception) {
            throw Exception(e.localizedMessage ?: "Ocurrió un error inesperado al iniciar sesión.")
        }
    }

    // Realiza la petición POST /api/auth/registro
    suspend fun registrarUsuario(nombre: String, correo: String, clave: String): UsuarioDto {
        try {
            val request = RegistroRequest(
                nombre = nombre.trim(),
                correo = correo.trim().lowercase(),
                contrasena = clave
            )
            return api.registrarUsuario(request)
        } catch (e: HttpException) {
            when (e.code()) {
                400, 409 -> throw Exception("Ya existe una cuenta con ese correo electrónico en el servidor.")
                else -> throw Exception("Error en el registro (${e.code()}). Inténtalo nuevamente.")
            }
        } catch (e: IOException) {
            throw Exception("No se pudo conectar con el servidor Spring Boot. Revisa tu conexión.")
        } catch (e: Exception) {
            throw Exception(e.localizedMessage ?: "Ocurrió un error inesperado al registrarte.")
        }
    }
}
