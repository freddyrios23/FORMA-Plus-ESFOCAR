package cl.duoc.esfocar.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

// Pruebas unitarias para la entidad Cuestionario.
class CuestionarioTest {

    @Test
    fun crearCuestionario_sinId_asignaIdCeroPorDefecto() {
        // Arrange & Act: Creamos un cuestionario solo con título.
        val cuestionario = Cuestionario(titulo = "Examen Diagnóstico")

        // Assert: Comprobamos que el ID por defecto sea 0.
        assertEquals(0, cuestionario.id)
        assertEquals("Examen Diagnóstico", cuestionario.titulo)
    }

    @Test
    fun crearCuestionario_conIdEspecifico_guardaIdYTituloCorrectos() {
        // Arrange & Act: Creamos un cuestionario con ID explícito.
        val cuestionario = Cuestionario(id = 5, titulo = "Evaluación 1")

        // Assert: Verificamos los atributos.
        assertEquals(5, cuestionario.id)
        assertEquals("Evaluación 1", cuestionario.titulo)
    }
}
