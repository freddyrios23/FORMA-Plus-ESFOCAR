package cl.duoc.esfocar.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.esfocar.data.local.DatabaseProvider
import cl.duoc.esfocar.data.model.ResultadoCuestionario
import cl.duoc.esfocar.viewmodel.QuizViewModel
import kotlinx.coroutines.launch

@Composable
fun ResponderCuestionarioScreen(
    cuestionarioId: Int,
    nombreAlumno: String,
    correoAlumno: String,
    onVolver: () -> Unit
) {
    val contexto = LocalContext.current

    // Obtenemos los accesos a la base de datos.
    val database = remember {
        DatabaseProvider.obtenerDatabase(contexto)
    }

    val cuestionarioDAO = database.cuestionarioDAO()
    val resultadoDAO = database.resultadoDAO()

    // ViewModel del cuestionario.
    val viewModel: QuizViewModel = viewModel()

    // Permite ejecutar operaciones suspendidas.
    val scope = rememberCoroutineScope()

    // Estados para controlar el guardado.
    var guardando by remember { mutableStateOf(false) }
    var resultadoGuardado by remember { mutableStateOf(false) }
    var mensajeGuardado by remember { mutableStateOf("") }

    // Cargamos las preguntas.
    LaunchedEffect(cuestionarioId) {
        viewModel.cargarPreguntas(cuestionarioId, cuestionarioDAO)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Responder cuestionario",
            fontSize = 24.sp
        )

        when {

            viewModel.cargando -> {
                Text("Cargando preguntas...")
            }

            viewModel.questions.isEmpty() -> {
                Text(
                    viewModel.mensaje.ifBlank {
                        "Este cuestionario no tiene preguntas."
                    }
                )

                Button(onClick = onVolver) {
                    Text("Volver a cuestionarios")
                }
            }

            else -> {

                val pregunta = viewModel.currentQuestion

                if (pregunta != null) {

                    Text(
                        text = "Pregunta ${viewModel.currentQuestionIndex + 1} de ${viewModel.totalPreguntas}",
                        fontSize = 18.sp
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = pregunta.text,
                                fontSize = 20.sp
                            )

                            val alternativas = listOf(
                                pregunta.alternativa1,
                                pregunta.alternativa2,
                                pregunta.alternativa3
                            )

                            alternativas.forEachIndexed { index, alternativa ->

                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    RadioButton(
                                        selected = viewModel.selectedAnswer == index,
                                        onClick = {
                                            viewModel.selectAnswer(index)
                                        },
                                        enabled = !viewModel.answerChecked
                                    )

                                    Text(
                                        text = alternativa,
                                        modifier = Modifier.padding(top = 12.dp)
                                    )
                                }
                            }

                            // Mostramos si la respuesta es correcta.
                            if (viewModel.answerChecked) {

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = if (viewModel.isAnswerCorrect) {
                                        "¡Respuesta correcta!"
                                    } else {
                                        "Respuesta incorrecta."
                                    }
                                )

                                if (pregunta.explanation.isNotBlank()) {
                                    Text(text = pregunta.explanation)
                                }
                            }
                        }
                    }

                    // Botón para comprobar la respuesta.
                    if (!viewModel.answerChecked) {

                        Button(
                            onClick = {
                                viewModel.checkAnswer()
                            },
                            enabled = viewModel.selectedAnswer != null
                        ) {
                            Text("Comprobar respuesta")
                        }

                    } else if (
                        viewModel.currentQuestionIndex < viewModel.questions.lastIndex
                    ) {

                        // Avanzar a la siguiente pregunta.
                        Button(
                            onClick = {
                                viewModel.nextQuestion()
                            }
                        ) {
                            Text("Siguiente pregunta")
                        }

                    } else {

                        // Resumen del resultado.
                        Text("¡Has terminado el cuestionario!")

                        Text(
                            text = "Respuestas correctas: ${viewModel.respuestasCorrectas} de ${viewModel.totalPreguntas}"
                        )

                        Text(
                            text = "Porcentaje obtenido: ${viewModel.porcentajeResultado}%"
                        )

                        if (resultadoGuardado) {

                            Text(
                                text = "¡Resultado guardado correctamente!"
                            )

                            Button(onClick = onVolver) {
                                Text("Volver a cuestionarios")
                            }

                        } else {

                            // Guardar resultado en Room.
                            Button(
                                onClick = {

                                    if (!guardando && !resultadoGuardado) {

                                        scope.launch {

                                            guardando = true
                                            mensajeGuardado = ""

                                            try {

                                                val cuestionario =
                                                    cuestionarioDAO.obtenerCuestionarioPorId(
                                                        cuestionarioId
                                                    )

                                                val resultado = ResultadoCuestionario(
                                                    nombreAlumno = nombreAlumno,
                                                    correoAlumno = correoAlumno,
                                                    cuestionarioId = cuestionarioId,
                                                    tituloCuestionario =
                                                        cuestionario?.titulo
                                                            ?: "Cuestionario $cuestionarioId",
                                                    respuestasCorrectas =
                                                        viewModel.respuestasCorrectas,
                                                    totalPreguntas =
                                                        viewModel.totalPreguntas,
                                                    porcentaje =
                                                        viewModel.porcentajeResultado
                                                )

                                                resultadoDAO.guardarResultado(resultado)

                                                resultadoGuardado = true

                                            } catch (e: Exception) {

                                                mensajeGuardado =
                                                    "No se pudo guardar el resultado."

                                            } finally {

                                                guardando = false
                                            }
                                        }
                                    }
                                },
                                enabled = !guardando
                            ) {
                                Text(
                                    if (guardando) {
                                        "Guardando..."
                                    } else {
                                        "Finalizar y guardar resultado"
                                    }
                                )
                            }

                            if (mensajeGuardado.isNotBlank()) {
                                Text(mensajeGuardado)
                            }
                        }
                    }
                }
            }
        }
    }
}