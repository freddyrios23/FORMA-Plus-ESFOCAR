package cl.duoc.esfocar.screens

// Componentes de diseño de Jetpack Compose.
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text

// Estados de Compose.
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue

// Herramientas visuales.
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Base de datos y modelos.
import androidx.compose.ui.platform.LocalContext
import cl.duoc.esfocar.data.local.DatabaseProvider
import cl.duoc.esfocar.data.model.Cuestionario
import cl.duoc.esfocar.data.model.Question

// Corrutinas.
import kotlinx.coroutines.launch

// Colores institucionales de ESFOCAR.
private val VerdeEditar = Color(0xFF17452F)
private val FondoEditar = Color(0xFFF6F7F3)

@Composable
fun EditarCuestionarioScreen(
    cuestionarioId: Int,
    onVolver: () -> Unit
) {
    // Obtiene el contexto de la aplicación.
    val contexto = LocalContext.current

    // Permite ejecutar operaciones de base de datos.
    val alcance = rememberCoroutineScope()

    // Obtiene el DAO de cuestionarios.
    val cuestionarioDAO = remember {
        DatabaseProvider.obtenerDatabase(contexto).cuestionarioDAO()
    }

    // Guarda el título del cuestionario.
    var titulo by remember {
        mutableStateOf("")
    }

    // Guarda las preguntas que pertenecen al cuestionario.
    var preguntas by remember {
        mutableStateOf<List<Question>>(emptyList())
    }

    // Controla el estado de carga.
    var cargando by remember {
        mutableStateOf(true)
    }

    // Controla el proceso de guardado.
    var guardando by remember {
        mutableStateOf(false)
    }

    // Muestra mensajes de información o error.
    var mensaje by remember {
        mutableStateOf("")
    }

    // Carga el cuestionario y sus preguntas desde Room.
    LaunchedEffect(cuestionarioId) {
        try {
            val cuestionario =
                cuestionarioDAO.obtenerCuestionarioPorId(cuestionarioId)

            if (cuestionario != null) {
                titulo = cuestionario.titulo
                preguntas = cuestionarioDAO.obtenerPreguntas(cuestionarioId)
            } else {
                mensaje = "No se encontró el cuestionario."
            }
        } catch (e: Exception) {
            mensaje = "Ocurrió un error al cargar el cuestionario."
        } finally {
            cargando = false
        }
    }

    // Estructura principal de la pantalla.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Editar cuestionario",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = VerdeEditar
        )

        Spacer(modifier = Modifier.height(15.dp))

        when {
            cargando -> {
                Text("Cargando información del cuestionario...")
            }

            else -> {
                // Campo para modificar el título.
                OutlinedTextField(
                    value = titulo,
                    onValueChange = {
                        titulo = it
                    },
                    label = {
                        Text("Título del cuestionario")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Muestra todas las preguntas del cuestionario.
                preguntas.forEachIndexed { index, pregunta ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = FondoEditar
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(15.dp)
                        ) {
                            Text(
                                text = "Pregunta ${index + 1}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = VerdeEditar
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Permite modificar el enunciado.
                            OutlinedTextField(
                                value = pregunta.text,
                                onValueChange = { nuevoTexto ->
                                    preguntas = preguntas.toMutableList().also {
                                        it[index] = pregunta.copy(text = nuevoTexto)
                                    }
                                },
                                label = {
                                    Text("Enunciado de la pregunta")
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Permite modificar la alternativa 1.
                            OutlinedTextField(
                                value = pregunta.alternativa1,
                                onValueChange = { nuevoTexto ->
                                    preguntas = preguntas.toMutableList().also {
                                        it[index] = pregunta.copy(
                                            alternativa1 = nuevoTexto
                                        )
                                    }
                                },
                                label = {
                                    Text("Alternativa 1")
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Permite modificar la alternativa 2.
                            OutlinedTextField(
                                value = pregunta.alternativa2,
                                onValueChange = { nuevoTexto ->
                                    preguntas = preguntas.toMutableList().also {
                                        it[index] = pregunta.copy(
                                            alternativa2 = nuevoTexto
                                        )
                                    }
                                },
                                label = {
                                    Text("Alternativa 2")
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Permite modificar la alternativa 3.
                            OutlinedTextField(
                                value = pregunta.alternativa3,
                                onValueChange = { nuevoTexto ->
                                    preguntas = preguntas.toMutableList().also {
                                        it[index] = pregunta.copy(
                                            alternativa3 = nuevoTexto
                                        )
                                    }
                                },
                                label = {
                                    Text("Alternativa 3")
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Permite cambiar el número de la respuesta correcta.
                            // En la base de datos se guarda como 1, 2 o 3.
                            OutlinedTextField(
                                value = pregunta.correctAnswerIndex.toString(),
                                onValueChange = { nuevoValor ->
                                    val numero = nuevoValor.toIntOrNull()

                                    if (numero != null && numero in 1..3) {
                                        preguntas = preguntas.toMutableList().also {
                                            it[index] = pregunta.copy(
                                                correctAnswerIndex = numero
                                            )
                                        }
                                    }
                                },
                                label = {
                                    Text("Respuesta correcta (1, 2 o 3)")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Permite modificar la explicación de la respuesta.
                            OutlinedTextField(
                                value = pregunta.explanation,
                                onValueChange = { nuevaExplicacion ->
                                    preguntas = preguntas.toMutableList().also {
                                        it[index] = pregunta.copy(
                                            explanation = nuevaExplicacion
                                        )
                                    }
                                },
                                label = {
                                    Text("Explicación de la respuesta")
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(15.dp))
                }

                // Guarda todos los cambios realizados.
                Button(
                    onClick = {
                        alcance.launch {
                            guardando = true
                            mensaje = ""

                            try {
                                // Comprueba que el título no esté vacío.
                                if (titulo.isBlank()) {
                                    mensaje = "El título no puede estar vacío."
                                    guardando = false
                                    return@launch
                                }

                                // Comprueba que existan preguntas.
                                if (preguntas.isEmpty()) {
                                    mensaje = "El cuestionario no tiene preguntas."
                                    guardando = false
                                    return@launch
                                }

                                // Comprueba que los campos de las preguntas estén completos.
                                val preguntasIncompletas = preguntas.any { pregunta ->
                                    pregunta.text.isBlank() ||
                                            pregunta.alternativa1.isBlank() ||
                                            pregunta.alternativa2.isBlank() ||
                                            pregunta.alternativa3.isBlank() ||
                                            pregunta.correctAnswerIndex !in 1..3
                                }

                                if (preguntasIncompletas) {
                                    mensaje =
                                        "Completa todas las preguntas y alternativas. " +
                                                "La respuesta correcta debe ser 1, 2 o 3."
                                    guardando = false
                                    return@launch
                                }

                                // Actualiza el título del cuestionario.
                                val cuestionarioActualizado = Cuestionario(
                                    id = cuestionarioId,
                                    titulo = titulo.trim()
                                )

                                cuestionarioDAO.actualizarCuestionario(
                                    cuestionarioActualizado
                                )

                                // Actualiza cada pregunta existente.
                                preguntas.forEach { pregunta ->
                                    cuestionarioDAO.actualizarPregunta(pregunta)
                                }

                                mensaje = "Cuestionario actualizado correctamente."

                            } catch (e: Exception) {
                                mensaje = "No se pudieron guardar los cambios."
                            } finally {
                                guardando = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !guardando && !cargando && preguntas.isNotEmpty()
                ) {
                    Text(
                        if (guardando) {
                            "Guardando..."
                        } else {
                            "Guardar cambios"
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // Muestra el resultado de la operación.
        if (mensaje.isNotBlank()) {
            Text(
                text = mensaje,
                color = if (mensaje.contains("correctamente")) {
                    VerdeEditar
                } else {
                    Color.Red
                }
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        // Regresa a la pantalla anterior.
        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}


