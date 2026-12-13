package cl.duoc.esfocar.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Pruebas unitarias para el QuizViewModel.
class QuizViewModelTest {

    private lateinit var viewModel: QuizViewModel

    @Before
    fun setUp() {
        viewModel = QuizViewModel()
    }

    @Test
    fun estadoInicial_propiedadesTienenValoresPorDefecto() {
        // Assert: Verificamos el estado inicial antes de cargar un cuestionario.
        assertTrue(viewModel.questions.isEmpty())
        assertFalse(viewModel.cargando)
        assertEquals("", viewModel.mensaje)
        assertEquals(0, viewModel.currentQuestionIndex)
        assertNull(viewModel.selectedAnswer)
        assertFalse(viewModel.answerChecked)
        assertNull(viewModel.currentQuestion)
    }

    @Test
    fun selectAnswer_conIndiceValido_actualizaRespuestaSeleccionada() {
        // Act: Seleccionamos la opción 1 (índice 1).
        viewModel.selectAnswer(1)

        // Assert: Comprobamos que el estado guarde el índice 1.
        assertEquals(1, viewModel.selectedAnswer)
    }

    @Test
    fun selectAnswer_conIndiceInvalido_noModificaSeleccion() {
        // Act: Intentamos seleccionar opciones fuera del rango 0..2.
        viewModel.selectAnswer(5)
        viewModel.selectAnswer(-1)

        // Assert: Comprobamos que la opción continúe siendo nula.
        assertNull(viewModel.selectedAnswer)
    }

    @Test
    fun checkAnswer_sinPreguntaActual_noCambiaEstadoComprobado() {
        // Arrange: Seleccionamos una opción pero no hay preguntas cargadas.
        viewModel.selectAnswer(0)

        // Act: Intentamos comprobar la respuesta.
        viewModel.checkAnswer()

        // Assert: Como no existe una pregunta actual, answerChecked debe mantenerse en false.
        assertFalse(viewModel.answerChecked)
    }

    @Test
    fun isAnswerCorrect_sinPregunta_retornaFalse() {
        // Act & Assert: Si no hay preguntas, la respuesta correcta siempre debe ser false.
        assertFalse(viewModel.isAnswerCorrect)
    }

    @Test
    fun restartQuiz_reiniciaEstadoAlInicio() {
        // Arrange: Simulamos una selección previa.
        viewModel.selectAnswer(2)

        // Act: Reiniciamos el cuestionario.
        viewModel.restartQuiz()

        // Assert: Verificamos que los datos hayan vuelto a cero/nulo.
        assertEquals(0, viewModel.currentQuestionIndex)
        assertNull(viewModel.selectedAnswer)
        assertFalse(viewModel.answerChecked)
    }
}
