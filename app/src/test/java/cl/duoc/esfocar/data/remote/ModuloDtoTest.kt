package cl.duoc.esfocar.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas unitarias para el DTO de comunicación con Spring Boot.
class ModuloDtoTest {

    @Test
    fun crearModuloDto_sinId_asignaIdNull() {
        // Arrange & Act: Creamos un DTO de nuevo módulo (sin ID asignado por el servidor).
        val dto = ModuloDto(nombre = "Matemáticas")

        // Assert: Comprobamos que el ID sea nulo por defecto.
        assertNull(dto.id)
        assertEquals("Matemáticas", dto.nombre)
    }

    @Test
    fun crearModuloDto_conId_guardaValoresCorrectamente() {
        // Arrange & Act: Creamos un DTO recibido del backend con su ID asignado.
        val dto = ModuloDto(id = 50L, nombre = "Historia")

        // Assert: Comprobamos los valores del DTO.
        assertEquals(50L, dto.id)
        assertEquals("Historia", dto.nombre)
    }
}
