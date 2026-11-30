
package cl.duoc.esfocar.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duoc.esfocar.data.remote.ModuloDto
import cl.duoc.esfocar.data.remote.ModuloRemoteRepository
import kotlinx.coroutines.launch

// Color verde utilizado en ESFOCAR.
private val Verde = Color(0xFF17452F)

// Color de fondo de la pantalla.
private val Fondo = Color(0xFFF6F7F3)

@Composable
fun GestionModulosScreen(
    onVolver: () -> Unit = {}
) {
    // Creamos el repositorio para comunicarnos con Spring Boot.
    val repositorio = remember {
        ModuloRemoteRepository()
    }

    // Permite ejecutar operaciones sin bloquear la pantalla.
    val scope = rememberCoroutineScope()

    // Guarda los módulos recibidos desde el backend.
    var modulos by remember {
        mutableStateOf<List<ModuloDto>>(emptyList())
    }

    // Guarda el nombre escrito por el profesor.
    var nombreModulo by remember {
        mutableStateOf("")
    }

    // Guarda el ID del módulo que estamos editando.
    var idEditando by remember {
        mutableStateOf<Long?>(null)
    }

    // Muestra mensajes de confirmación o errores.
    var mensaje by remember {
        mutableStateOf("")
    }

    // Controla el estado de carga.
    var cargando by remember {
        mutableStateOf(false)
    }

    // Consulta los módulos al abrir la pantalla.
    LaunchedEffect(Unit) {
        cargando = true

        try {
            modulos = repositorio.listar()
        } catch (e: Exception) {
            mensaje = "Error al cargar módulos: ${e.message}"
        } finally {
            cargando = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .padding(20.dp)
    ) {
        Text(
            text = "Gestionar módulos",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Verde
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Campo para escribir o modificar el nombre.
        OutlinedTextField(
            value = nombreModulo,
            onValueChange = { nombreModulo = it },
            label = {
                Text(
                    if (idEditando == null)
                        "Nombre del módulo"
                    else
                        "Editar nombre del módulo"
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Si hay un ID seleccionado, actualizamos.
        // Si no, registramos un módulo nuevo.
        Button(
            onClick = {
                if (nombreModulo.isNotBlank()) {
                    scope.launch {
                        cargando = true

                        try {
                            val id = idEditando

                            if (id == null) {
                                repositorio.crear(nombreModulo.trim())
                                mensaje = "Módulo agregado correctamente."
                            } else {
                                val respuesta = repositorio.actualizar(
                                    id,
                                    nombreModulo.trim()
                                )

                                if (respuesta.isSuccessful) {
                                    mensaje = "Módulo actualizado correctamente."
                                } else {
                                    mensaje = "No se pudo actualizar el módulo."
                                }
                            }

                            // Actualizamos la lista desde el backend.
                            modulos = repositorio.listar()

                            // Limpiamos el formulario.
                            nombreModulo = ""
                            idEditando = null

                        } catch (e: Exception) {
                            mensaje = "Error en la operación: ${e.message}"
                        } finally {
                            cargando = false
                        }
                    }
                } else {
                    mensaje = "Debes ingresar un nombre."
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando,
            colors = ButtonDefaults.buttonColors(
                containerColor = Verde
            )
        ) {
            Text(
                if (idEditando == null)
                    "Agregar módulo"
                else
                    "Guardar cambios"
            )
        }

        // Permite cancelar una edición.
        if (idEditando != null) {
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    idEditando = null
                    nombreModulo = ""
                    mensaje = "Edición cancelada."
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !cargando,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Gray
                )
            ) {
                Text("Cancelar edición")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Muestra mensajes de las operaciones.
        if (mensaje.isNotBlank()) {
            Text(
                text = mensaje,
                color = Verde,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Módulos existentes",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Verde
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Muestra todos los módulos recibidos desde Spring Boot.
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = modulos,
                key = { modulo -> modulo.id ?: modulo.nombre }
            ) { modulo ->

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(15.dp)
                    ) {
                        Text(
                            text = modulo.nombre,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Selecciona el módulo que queremos editar.
                        Button(
                            onClick = {
                                idEditando = modulo.id
                                nombreModulo = modulo.nombre
                                mensaje = "Editando: ${modulo.nombre}"
                            },
                            enabled = !cargando && modulo.id != null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Verde
                            )
                        ) {
                            Text("Editar")
                        }

                        // Elimina el módulo desde Spring Boot.
                        Button(
                            onClick = {
                                scope.launch {
                                    cargando = true

                                    try {
                                        val id = modulo.id

                                        if (id != null) {
                                            val respuesta =
                                                repositorio.eliminar(id)

                                            if (respuesta.isSuccessful) {
                                                modulos = repositorio.listar()
                                                mensaje = "Módulo eliminado correctamente."
                                            } else {
                                                mensaje = "No se pudo eliminar."
                                            }
                                        }
                                    } catch (e: Exception) {
                                        mensaje = "Error al eliminar: ${e.message}"
                                    } finally {
                                        cargando = false
                                    }
                                }
                            },
                            enabled = !cargando,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF9B2424)
                            )
                        ) {
                            Text("Eliminar")
                        }
                    }
                }
            }
        }

        // Regresa al menú del profesor.
        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Verde
            )
        ) {
            Text("Volver")
        }
    }
}
