package cl.duoc.esfocar.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duoc.esfocar.data.local.DatabaseProvider
import cl.duoc.esfocar.data.model.ResultadoCuestionario
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun ResultadosScreen(onVolver: () -> Unit = {}) {

    val contexto = LocalContext.current

    // Obtenemos el DAO de resultados.
    val resultadoDAO = remember {
        DatabaseProvider.obtenerDatabase(contexto).resultadoDAO()
    }

    // Lista que contendrá los resultados de los estudiantes.
    var resultados by remember {
        mutableStateOf<List<ResultadoCuestionario>>(emptyList())
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var mensaje by remember {
        mutableStateOf("")
    }

    val scope = rememberCoroutineScope()

    // Consultamos los resultados guardados en Room.
    LaunchedEffect(Unit) {
        try {
            resultados = resultadoDAO.obtenerResultados()
        } catch (e: Exception) {
            mensaje = "No se pudieron cargar los resultados."
        } finally {
            cargando = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "Resultados de estudiantes",
            fontSize = 24.sp,
            color = Color(0xFF17452F)
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {

            cargando -> {
                CircularProgressIndicator()
                Text("Cargando resultados...")
            }

            mensaje.isNotBlank() -> {
                Text(mensaje)
            }

            resultados.isEmpty() -> {
                Text("Todavía no hay resultados registrados.")
            }

            else -> {

                Text(
                    text = "Total de intentos: ${resultados.size}",
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {

                    items(resultados) { resultado ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {

                                Text(
                                    text = resultado.nombreAlumno,
                                    fontSize = 18.sp,
                                    color = Color(0xFF17452F)
                                )

                                Text("Correo: ${resultado.correoAlumno}")

                                Text(
                                    "Cuestionario: ${resultado.tituloCuestionario}"
                                )

                                Text(
                                    "Respuestas correctas: " +
                                            "${resultado.respuestasCorrectas} de " +
                                            "${resultado.totalPreguntas}"
                                )

                                Text(
                                    "Porcentaje: ${resultado.porcentaje}%"
                                )

                                val fecha = SimpleDateFormat(
                                    "dd/MM/yyyy HH:mm",
                                    Locale.getDefault()
                                ).format(Date(resultado.fecha))

                                Text("Fecha: $fecha")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                // Volvemos a consultar por si hay resultados nuevos.
                scope.launch {
                    cargando = true
                    mensaje = ""

                    try {
                        resultados = resultadoDAO.obtenerResultados()
                    } catch (e: Exception) {
                        mensaje = "No se pudieron cargar los resultados."
                    } finally {
                        cargando = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Actualizar resultados")
        }

        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}


