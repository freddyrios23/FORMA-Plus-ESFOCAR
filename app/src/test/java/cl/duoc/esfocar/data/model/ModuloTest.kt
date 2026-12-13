package cl.duoc.esfocar.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

// Pruebas unitarias para la entidad Modulo.
class ModuloTest {

    @Test
    fun crearModulo_sinId_asignaIdCeroPorDefecto() {
        // Arrange & Act: Creamos un módulo indicando únicamente su nombre.
        val modulo = Modulo(nombre = "Programación Móvil")

        // Assert: Verificamos que el ID inicial sea 0 por defecto para Room.
        assertEquals(0, modulo.id)
        assertEquals("Programación Móvil", modulo.nombre)
    }

    @Test
    fun crearModulo_conIdEspecifico_asignaValoresCorrectamente() {
        // Arrange & Act: Creamos un módulo con ID y nombre explícitos.
        val modulo = Modulo(id = 10, nombre = "Base de Datos")

        // Assert: Comprobamos que retorne los valores asignados.
        assertEquals(10, modulo.id)
        assertEquals("Base de Datos", modulo.nombre)
    }
}
