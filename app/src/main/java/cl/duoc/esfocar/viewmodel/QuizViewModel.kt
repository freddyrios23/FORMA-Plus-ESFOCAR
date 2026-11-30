package cl.duoc.esfocar.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.esfocar.data.CuestionarioDAO
import cl.duoc.esfocar.data.model.Question
import cl.duoc.esfocar.data.repository.QuizRepository
import kotlinx.coroutines.launch

// ViewModel contiene la lógica y el estado del cuestionario.
class QuizViewModel : ViewModel() {

    // Lista de preguntas obtenidas desde Room.
    var questions by mutableStateOf<List<Question>>(emptyList())
        private set

    var cargando by mutableStateOf(false)
        private set

    var mensaje by mutableStateOf("")
        private set

    // Posición de la pregunta actual.
    var currentQuestionIndex by mutableStateOf(0)
        private set

    // Alternativa seleccionada por el estudiante.
    var selectedAnswer by mutableStateOf<Int?>(null)
        private set

    // Indica si la respuesta ya fue comprobada.
    var answerChecked by mutableStateOf(false)
        private set

    // NUEVO: cantidad de respuestas correctas.
    var respuestasCorrectas by mutableStateOf(0)
        private set

    // Devuelve la pregunta actual.
    val currentQuestion: Question?
        get() = questions.getOrNull(currentQuestionIndex)

    // Cantidad total de preguntas.
    val totalPreguntas: Int
        get() = questions.size

    // NUEVO: calcula el porcentaje obtenido.
    val porcentajeResultado: Int
        get() {
            if (totalPreguntas == 0) return 0

            return (respuestasCorrectas * 100) / totalPreguntas
        }

    // NUEVO: indica si se terminó el cuestionario.
    val cuestionarioTerminado: Boolean
        get() = questions.isNotEmpty() &&
                currentQuestionIndex == questions.lastIndex &&
                answerChecked

    // Carga las preguntas desde Room.
    fun cargarPreguntas(
        cuestionarioId: Int,
        cuestionarioDAO: CuestionarioDAO
    ) {
        viewModelScope.launch {

            cargando = true
            mensaje = ""

            try {
                val repository = QuizRepository(cuestionarioDAO)

                questions = repository.getQuestions(cuestionarioId)

                // Reinicia los datos del cuestionario.
                currentQuestionIndex = 0
                selectedAnswer = null
                answerChecked = false
                respuestasCorrectas = 0

                if (questions.isEmpty()) {
                    mensaje = "Este cuestionario no tiene preguntas."
                }

            } catch (e: Exception) {
                questions = emptyList()
                mensaje = "No se pudieron cargar las preguntas."
            } finally {
                cargando = false
            }
        }
    }

    // Registra la alternativa seleccionada.
    fun selectAnswer(index: Int) {

        if (!answerChecked && index in 0..2) {
            selectedAnswer = index
        }
    }

    // Comprueba la respuesta y cuenta los aciertos.
    fun checkAnswer() {

        // Evita comprobar o contar dos veces la misma respuesta.
        if (!answerChecked &&
            selectedAnswer != null &&
            currentQuestion != null
        ) {
            if (isAnswerCorrect) {
                respuestasCorrectas++
            }

            answerChecked = true
        }
    }

    // Comprueba si la respuesta seleccionada es correcta.
    val isAnswerCorrect: Boolean
        get() {
            val pregunta = currentQuestion

            return pregunta != null &&
                    selectedAnswer == pregunta.correctAnswerIndex - 1
        }

    // Avanza a la siguiente pregunta.
    fun nextQuestion() {

        if (
            answerChecked &&
            currentQuestionIndex < questions.lastIndex
        ) {
            currentQuestionIndex++
            selectedAnswer = null
            answerChecked = false
        }
    }

    // Reinicia el cuestionario.
    fun restartQuiz() {
        currentQuestionIndex = 0
        selectedAnswer = null
        answerChecked = false
        respuestasCorrectas = 0
    }
}
