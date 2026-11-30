
package cl.duoc.esfocar.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Define las operaciones CRUD de nuestra API Spring Boot.
interface ModuloApi {

    // Obtener todos los módulos.
    @GET("api/modulos")
    suspend fun listarModulos(): List<ModuloDto>

    // Buscar un módulo por su ID.
    @GET("api/modulos/{id}")
    suspend fun buscarModulo(
        @Path("id") id: Long
    ): Response<ModuloDto>

    // Crear un módulo.
    @POST("api/modulos")
    suspend fun crearModulo(
        @Body modulo: ModuloDto
    ): ModuloDto

    // Actualizar un módulo existente.
    @PUT("api/modulos/{id}")
    suspend fun actualizarModulo(
        @Path("id") id: Long,
        @Body modulo: ModuloDto
    ): Response<ModuloDto>

    // Eliminar un módulo.
    @DELETE("api/modulos/{id}")
    suspend fun eliminarModulo(
        @Path("id") id: Long
    ): Response<Unit>
}
