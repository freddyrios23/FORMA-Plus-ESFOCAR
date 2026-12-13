package cl.duoc.esfocar.data

import cl.duoc.esfocar.data.model.Usuario
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Implementación simulada (Fake) de UsuarioDAO para pruebas unitarias.
class FakeUsuarioDAO : UsuarioDAO {
    private val usuarios = mutableListOf<Usuario>()
    private var idCounter = 1

    override suspend fun insertar(usuario: Usuario) {
        val nuevoId = if (usuario.id == 0) idCounter++ else usuario.id
        usuarios.add(usuario.copy(id = nuevoId))
    }

    override suspend fun buscarUsuario(correo: String, password: String): Usuario? {
        return usuarios.find { it.correo == correo && it.password == password }
    }

    override suspend fun buscarPorCorreo(correo: String): Usuario? {
        return usuarios.find { it.correo == correo }
    }

    override suspend fun existeAdministrador(): Boolean {
        return usuarios.any { it.rol == "ADMIN" }
    }

    override suspend fun obtenerProfesores(): List<Usuario> {
        return usuarios.filter { it.rol == "PROFESOR" }.sortedBy { it.nombre }
    }

    override suspend fun actualizar(usuario: Usuario) {
        val index = usuarios.indexOfFirst { it.id == usuario.id }
        if (index != -1) {
            usuarios[index] = usuario
        }
    }

    override suspend fun eliminar(usuario: Usuario) {
        usuarios.removeAll { it.id == usuario.id }
    }

    override suspend fun correoExisteEnOtroUsuario(correo: String, id: Int): Boolean {
        return usuarios.any { it.correo == correo && it.id != id }
    }
}

// Pruebas unitarias para las operaciones de UsuarioDAO.
class UsuarioDAOTest {

    private lateinit var usuarioDAO: FakeUsuarioDAO

    @Before
    fun setUp() {
        usuarioDAO = FakeUsuarioDAO()
    }

    @Test
    fun insertarYBuscarUsuario_conCredencialesCorrectas_retornaUsuario() = runBlocking {
        // Arrange: Insertamos un usuario.
        val usuario = Usuario(
            nombre = "Carlos Perez",
            correo = "carlos@duocuc.cl",
            password = "secreta123",
            rol = "ESTUDIANTE"
        )
        usuarioDAO.insertar(usuario)

        // Act: Buscamos el usuario por su correo y contraseña.
        val resultado = usuarioDAO.buscarUsuario("carlos@duocuc.cl", "secreta123")

        // Assert: Comprobamos que encuentre al usuario guardado.
        assertNotNull(resultado)
        assertEquals("Carlos Perez", resultado?.nombre)
    }

    @Test
    fun buscarUsuario_conPasswordIncorrecta_retornaNull() = runBlocking {
        // Arrange: Guardamos un usuario.
        usuarioDAO.insertar(
            Usuario(nombre = "Ana", correo = "ana@duocuc.cl", password = "pass")
        )

        // Act: Intentamos buscarlo con contraseña equivocada.
        val resultado = usuarioDAO.buscarUsuario("ana@duocuc.cl", "pass_errada")

        // Assert: Debe retornar null.
        assertNull(resultado)
    }

    @Test
    fun existeAdministrador_cuandoHayAdmin_retornaTrue() = runBlocking {
        // Arrange: Insertamos un administrador.
        usuarioDAO.insertar(
            Usuario(nombre = "Admin", correo = "admin@duocuc.cl", password = "admin", rol = "ADMIN")
        )

        // Act & Assert: Comprobamos que confirme la existencia del admin.
        assertTrue(usuarioDAO.existeAdministrador())
    }

    @Test
    fun existeAdministrador_cuandoNoHayAdmin_retornaFalse() = runBlocking {
        // Arrange: Insertamos solo un estudiante.
        usuarioDAO.insertar(
            Usuario(nombre = "Estudiante", correo = "estudiante@duocuc.cl", password = "123")
        )

        // Act & Assert: Debe retornar false al no haber administradores.
        assertFalse(usuarioDAO.existeAdministrador())
    }

    @Test
    fun correoExisteEnOtroUsuario_detectaDuplicadoDeCorreo() = runBlocking {
        // Arrange: Insertamos dos usuarios diferentes.
        usuarioDAO.insertar(Usuario(id = 1, nombre = "User1", correo = "user1@duocuc.cl", password = "123"))
        usuarioDAO.insertar(Usuario(id = 2, nombre = "User2", correo = "user2@duocuc.cl", password = "123"))

        // Act: Verificamos si el correo de User1 ya existe al intentar asignarlo a User2 (ID 2).
        val existe = usuarioDAO.correoExisteEnOtroUsuario("user1@duocuc.cl", id = 2)

        // Assert: Debe indicar true porque el correo pertenece a ID 1.
        assertTrue(existe)
    }
}
