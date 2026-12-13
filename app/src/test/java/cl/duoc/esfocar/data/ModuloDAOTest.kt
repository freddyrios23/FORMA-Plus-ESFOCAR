package cl.duoc.esfocar.data

import cl.duoc.esfocar.data.model.Modulo
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Implementación simulada (Fake) de ModuloDAO para pruebas unitarias.
class FakeModuloDAO : ModuloDAO {
    private val modulos = mutableListOf<Modulo>()
    private var idCounter = 1

    override suspend fun insertar(modulo: Modulo) {
        val nuevoId = if (modulo.id == 0) idCounter++ else modulo.id
        modulos.add(modulo.copy(id = nuevoId))
    }

    override suspend fun obtenerModulos(): List<Modulo> {
        return modulos.sortedBy { it.id }
    }

    override suspend fun eliminar(modulo: Modulo) {
        modulos.removeAll { it.id == modulo.id }
    }
}

// Pruebas unitarias para ModuloDAO.
class ModuloDAOTest {

    private lateinit var moduloDAO: FakeModuloDAO

    @Before
    fun setUp() {
        moduloDAO = FakeModuloDAO()
    }

    @Test
    fun insertarYObtenerModulos_guardaYRetornaListaModulos() = runBlocking {
        // Arrange: Creamos dos módulos.
        val m1 = Modulo(nombre = "Matemáticas")
        val m2 = Modulo(nombre = "Física")

        // Act: Insertamos ambos módulos.
        moduloDAO.insertar(m1)
        moduloDAO.insertar(m2)
        val lista = moduloDAO.obtenerModulos()

        // Assert: Verificamos que la lista contenga los 2 elementos guardados.
        assertEquals(2, lista.size)
        assertEquals("Matemáticas", lista[0].nombre)
        assertEquals("Física", lista[1].nombre)
    }

    @Test
    fun eliminar_eliminaModuloCorrectamente() = runBlocking {
        // Arrange: Insertamos un módulo.
        val modulo = Modulo(id = 1, nombre = "Química")
        moduloDAO.insertar(modulo)

        // Act: Eliminamos el módulo.
        moduloDAO.eliminar(modulo)
        val lista = moduloDAO.obtenerModulos()

        // Assert: Comprobamos que la lista quede vacía.
        assertTrue(lista.isEmpty())
    }
}
