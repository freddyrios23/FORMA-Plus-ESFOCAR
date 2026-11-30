package cl.duoc.esfocar.screens

// Componentes de diseño de Jetpack Compose.
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

// Estados de Compose.
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue

// Herramientas de interfaz.
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Base de datos y modelo.
import cl.duoc.esfocar.data.local.DatabaseProvider
import cl.duoc.esfocar.data.model.Cuestionario

// Corrutinas.
import kotlinx.coroutines.launch

// Colores institucionales de ESFOCAR.
private val VerdeAdmin = Color(0xFF17452F)
private val FondoAdmin = Color(0xFFF6F7F3)

@Composable
fun AdministrarCuestionariosScreen(
    onVolver: () -> Unit,
    onEditarCuestionario: (Int) -> Unit
) {
    // Obtiene el contexto y la conexión con Room.
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()

    // Obtiene el DAO para trabajar con los cuestionarios.
    val cuestionarioDAO = remember {
        DatabaseProvider.obtenerDatabase(contexto).cuestionarioDAO()
    }

    // Guarda la lista de cuestionarios registrados.
    var cuestionarios by remember {
        mutableStateOf<List<Cuestionario>>(emptyList())
    }

    // Controla el indicador de carga.
    var cargando by remember {
        mutableStateOf(true)
    }

    // Guarda el cuestionario que se desea eliminar.
    var cuestionarioEliminar by remember {
        mutableStateOf<Cuestionario?>(null)
    }

    // Muestra mensajes de error cuando ocurre un problema.
    var mensajeError by remember {
        mutableStateOf<String?>(null)
    }

    // Consulta los cuestionarios guardados en Room.
    fun cargarCuestionarios() {
        alcance.launch {
            cargando = true

            try {
                cuestionarios = cuestionarioDAO.obtenerCuestionarios()
                mensajeError = null
            } catch (e: Exception) {
                mensajeError = "No se pudieron cargar los cuestionarios."
            } finally {
                cargando = false
            }
        }
    }

    // Carga la información al abrir esta pantalla.
    LaunchedEffect(Unit) {
        cargarCuestionarios()
    }

    // Ventana de confirmación antes de eliminar.
    if (cuestionarioEliminar != null) {
        AlertDialog(
            onDismissRequest = {
                cuestionarioEliminar = null
            },
            title = {
                Text("Eliminar cuestionario")
            },
            text = {
                Text(
                    "¿Estás seguro de que deseas eliminar " +
                            "\"${cuestionarioEliminar?.titulo}\"? " +
                            "También se eliminarán todas sus preguntas."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val seleccionado = cuestionarioEliminar

                        if (seleccionado != null) {
                            alcance.launch {
                                try {
                                    // Primero elimina las preguntas relacionadas.
                                    cuestionarioDAO.eliminarPreguntas(seleccionado.id)

                                    // Después elimina el cuestionario.
                                    cuestionarioDAO.eliminarCuestionario(seleccionado.id)

                                    // Actualiza la lista después de eliminar.
                                    cuestionarios =
                                        cuestionarioDAO.obtenerCuestionarios()

                                    mensajeError = null
                                } catch (e: Exception) {
                                    mensajeError =
                                        "No se pudo eliminar el cuestionario."
                                } finally {
                                    cuestionarioEliminar = null
                                }
                            }
                        }
                    }
                ) {
                    Text(
                        text = "Eliminar",
                        color = Color.Red
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        cuestionarioEliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Estructura principal de la pantalla.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Administrar cuestionarios",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = VerdeAdmin
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Desde aquí puedes editar o eliminar los cuestionarios creados.",
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Permite actualizar manualmente la lista.
        Button(
            onClick = {
                cargarCuestionarios()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Actualizar lista")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Muestra los mensajes de error.
        if (mensajeError != null) {
            Text(
                text = mensajeError ?: "",
                color = Color.Red
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Muestra el contenido según el estado de carga.
        when {
            cargando -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Cargando cuestionarios...")
                }
            }

            cuestionarios.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Todavía no hay cuestionarios guardados.")
                }
            }

            else -> {
                // Lista de cuestionarios registrados.
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = cuestionarios,
                        key = { it.id }
                    ) { cuestionario ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = FondoAdmin
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 3.dp
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                // Título del cuestionario.
                                Text(
                                    text = cuestionario.titulo,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VerdeAdmin
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Botones para editar y eliminar.
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            onEditarCuestionario(cuestionario.id)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Editar")
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            cuestionarioEliminar = cuestionario
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "Eliminar",
                                            color = Color.Red
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Regresa al menú principal del profesor.
        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al menú del profesor")
        }
    }
}
