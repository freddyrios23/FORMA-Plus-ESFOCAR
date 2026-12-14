package cl.duoc.esfocar.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ModuloApi {

    // Autenticación
    @POST("api/auth/login")
    suspend fun iniciarSesion(
        @Body datos: LoginRequest
    ): UsuarioDto

    @POST("api/auth/registro")
    suspend fun registrarUsuario(
        @Body datos: RegistroRequest
    ): UsuarioDto

    // Módulos
    @GET("api/modulos")
    suspend fun listarModulos(): List<ModuloDto>

    @GET("api/modulos/{id}")
    suspend fun buscarModulo(
        @Path("id") id: Long
    ): Response<ModuloDto>

    @POST("api/modulos")
    suspend fun crearModulo(
        @Body modulo: ModuloDto
    ): ModuloDto

    @PUT("api/modulos/{id}")
    suspend fun actualizarModulo(
        @Path("id") id: Long,
        @Body modulo: ModuloDto
    ): Response<ModuloDto>

    @DELETE("api/modulos/{id}")
    suspend fun eliminarModulo(
        @Path("id") id: Long
    ): Response<Unit>
}
