package cl.duoc.esfocar.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

// Pruebas unitarias para la entidad Question.
class QuestionTest {

    @Test
    fun crearPregunta_conValoresMinimos_asignaIdCeroYExplicacionVacia() {
        // Arrange & Act: Creamos una pregunta sin id ni explicación.
        val pregunta = Question(
            cuestionarioId = 1,
            text = "¿Qué es Kotlin?",
            alternativa1 = "Un lenguaje de programación",
            alternativa2 = "Un sistema operativo",
            alternativa3 = "Una base de datos",
            correctAnswerIndex = 1
        )

        // Assert: Comprobamos los valores asignados.
        assertEquals(0, pregunta.id)
        assertEquals(1, pregunta.cuestionarioId)
        assertEquals("¿Qué es Kotlin?", pregunta.text)
        assertEquals("Un lenguaje de programación", pregunta.alternativa1)
        assertEquals("Un sistema operativo", pregunta.alternativa2)
        assertEquals("Una base de datos", pregunta.alternativa3)
        assertEquals(1, pregunta.correctAnswerIndex)
        assertEquals("", pregunta.explanation)
    }

    @Test
    fun crearPregunta_conExplicacion_guardaExplicacionCorrectamente() {
        // Arrange & Act: Creamos una pregunta incluyendo una explicación detallada.
        val pregunta = Question(
            id = 100,
            cuestionarioId = 2,
            text = "¿Cuál es el IDE oficial de Android?",
            alternativa1 = "Eclipse",
            alternativa2 = "Android Studio",
            alternativa3 = "VS Code",
            correctAnswerIndex = 2,
            explanation = "Android Studio es el IDE oficial desarrollado por Google."
        )

        // Assert: Comprobamos que la explicación se guarde correctamente.
        assertEquals(100, pregunta.id)
        assertEquals(2, pregunta.correctAnswerIndex)
        assertEquals("Android Studio es el IDE oficial desarrollado por Google.", pregunta.explanation)
    }
}
