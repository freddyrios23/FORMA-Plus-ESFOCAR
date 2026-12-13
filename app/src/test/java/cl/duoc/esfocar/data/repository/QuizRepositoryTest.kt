package cl.duoc.esfocar.data.repository

import cl.duoc.esfocar.data.CuestionarioDAO
import cl.duoc.esfocar.data.model.Cuestionario
import cl.duoc.esfocar.data.model.Question
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Implementación simulada (Fake) de CuestionarioDAO para pruebas sin base de datos real.
class FakeCuestionarioDAO : CuestionarioDAO {
    private val preguntas = mutableListOf<Question>()

    override suspend fun insertarCuestionario(cuestionario: Cuestionario): Long = 1L
    override suspend fun obtenerCuestionarios(): List<Cuestionario> = emptyList()

    override suspend fun insertarPregunta(pregunta: Question) {
        preguntas.add(pregunta)
    }

    override suspend fun obtenerPreguntas(cuestionarioId: Int): List<Question> {
        return preguntas.filter { it.cuestionarioId == cuestionarioId }
    }
}

// Pruebas unitarias para QuizRepository.
class QuizRepositoryTest {

    private lateinit var fakeDao: FakeCuestionarioDAO
    private lateinit var repository: QuizRepository

    @Before
    fun setUp() {
        fakeDao = FakeCuestionarioDAO()
        repository = QuizRepository(fakeDao)
    }

    @Test
    fun getQuestions_cuandoExistenPreguntasParaElCuestionario_retornaPreguntasCorrespondientes() = runBlocking {
        // Arrange: Insertamos preguntas en el DAO simulado.
        val pregunta1 = Question(
            id = 1,
            cuestionarioId = 1,
            text = "¿Pregunta 1 del Cuestionario 1?",
            alternativa1 = "A",
            alternativa2 = "B",
            alternativa3 = "C",
            correctAnswerIndex = 1
        )
        val pregunta2 = Question(
            id = 2,
            cuestionarioId = 2,
            text = "¿Pregunta 1 del Cuestionario 2?",
            alternativa1 = "X",
            alternativa2 = "Y",
            alternativa3 = "Z",
            correctAnswerIndex = 2
        )

        fakeDao.insertarPregunta(pregunta1)
        fakeDao.insertarPregunta(pregunta2)

        // Act: Consultamos las preguntas para el cuestionario ID 1.
        val resultado = repository.getQuestions(1)

        // Assert: Comprobamos que retorne solo las preguntas asociadas al cuestionario 1.
        assertEquals(1, resultado.size)
        assertEquals("¿Pregunta 1 del Cuestionario 1?", resultado[0].text)
    }

    @Test
    fun getQuestions_cuandoNoHayPreguntasParaElCuestionario_retornaListaVacia() = runBlocking {
        // Act: Consultamos las preguntas de un cuestionario sin registros.
        val resultado = repository.getQuestions(99)

        // Assert: Verificamos que devuelva una lista vacía.
        assertTrue(resultado.isEmpty())
    }
}
