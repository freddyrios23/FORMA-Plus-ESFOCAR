package cl.duoc.esfocar.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duoc.esfocar.data.remote.ModuloDto
import cl.duoc.esfocar.data.remote.ModuloRemoteRepository
import kotlinx.coroutines.launch

private val VerdeEsfocar = Color(0xFF17452F)
private val FondoEsfocar = Color(0xFFF6F7F3)

@Composable
fun EstudioScreen(onVolver: () -> Unit) {

    val repository = remember { ModuloRemoteRepository() }
    val scope = rememberCoroutineScope()

    var modulos by remember {
        mutableStateOf<List<ModuloDto>>(emptyList())
    }

    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    fun cargarModulos() {
        scope.launch {
            cargando = true
            error = null

            try {
                modulos = repository.listar()
                Log.d("ESFOCAR_API", "Módulos cargados: ${modulos.size}")

            } catch (e: Exception) {
                Log.e("ESFOCAR_API", "Error al cargar módulos", e)

                error = "Error al cargar módulos: ${e.localizedMessage ?: "Error desconocido"}"

            } finally {
                cargando = false
            }
        }
    }

    LaunchedEffect(Unit) {
        cargarModulos()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoEsfocar)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        Text(
            text = "Módulos de estudio",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = VerdeEsfocar
        )

        Text("Selecciona un módulo para revisar los contenidos disponibles.")

        when {
            cargando -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = VerdeEsfocar)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Cargando módulos...")
                }
            }

            error != null -> {
                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.error
                )

                Button(
                    onClick = { cargarModulos() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdeEsfocar
                    )
                ) {
                    Text("Intentar nuevamente")
                }

                Spacer(modifier = Modifier.weight(1f))
            }

            modulos.isEmpty() -> {
                Text("Todavía no hay módulos disponibles. Vuelve más tarde.")

                Spacer(modifier = Modifier.weight(1f))
            }

            else -> {
                Text(
                    text = "Módulos disponibles: ${modulos.size}",
                    fontWeight = FontWeight.SemiBold,
                    color = VerdeEsfocar
                )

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
                                modifier = Modifier.padding(18.dp)
                            ) {
                                Text(
                                    text = modulo.nombre,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VerdeEsfocar
                                )

                                Spacer(modifier = Modifier.height(5.dp))

                                Text(
                                    text = "Módulo de aprendizaje",
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = VerdeEsfocar
            )
        ) {
            Text("Volver al inicio")
        }
    }
}
