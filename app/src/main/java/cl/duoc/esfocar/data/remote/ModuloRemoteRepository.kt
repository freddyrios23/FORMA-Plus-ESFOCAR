package cl.duoc.esfocar.data.remote

// Centraliza las operaciones que realizamos contra el backend.
class ModuloRemoteRepository {

    // Utilizamos la API configurada con Retrofit.
    private val api = RetrofitInstance.moduloApi

    // Obtiene todos los módulos registrados.
    suspend fun listar() = api.listarModulos()

    // Registra un nuevo módulo.
    suspend fun crear(nombre: String) =
        api.crearModulo(ModuloDto(nombre = nombre))

    // Actualiza el nombre de un módulo.
    suspend fun actualizar(id: Long, nombre: String) =
        api.actualizarModulo(id, ModuloDto(id = id, nombre = nombre))

    // Elimina un módulo.
    suspend fun eliminar(id: Long) =
        api.eliminarModulo(id)
}
