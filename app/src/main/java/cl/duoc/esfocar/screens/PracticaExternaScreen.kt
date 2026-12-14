package cl.duoc.esfocar.screens

import android.text.Html
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duoc.esfocar.data.trivia.TriviaQuestion
import cl.duoc.esfocar.data.trivia.TriviaRepository
import kotlinx.coroutines.launch

@Composable
fun PracticaExternaScreen(
    onVolver: () -> Unit
) {
    val repository = remember { TriviaRepository() }
    val scope = rememberCoroutineScope()

    val categorias = listOf(
        9 to "Cultura general",
        17 to "Ciencia y naturaleza",
        18 to "Informática",
        19 to "Matemáticas",
        22 to "Geografía",
        23 to "Historia",
        27 to "Animales"
    )

    val dificultades = listOf(
        "easy" to "Fácil",
        "medium" to "Intermedia",
        "hard" to "Difícil"
    )

    var categoriaSeleccionada by remember { mutableIntStateOf(9) }
    var dificultadSeleccionada by remember { mutableStateOf("easy") }

    var menuCategoria by remember { mutableStateOf(false) }
    var menuDificultad by remember { mutableStateOf(false) }

    var preguntas by remember {
        mutableStateOf<List<TriviaQuestion>>(emptyList())
    }

    var indice by remember { mutableIntStateOf(0) }
    var alternativas by remember { mutableStateOf<List<String>>(emptyList()) }
    var seleccionada by remember { mutableStateOf<String?>(null) }
    var respondida by remember { mutableStateOf(false) }
    var correctas by remember { mutableIntStateOf(0) }
    var cargando by remember { mutableStateOf(false) }
    var iniciada by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun cargarPreguntas() {
        scope.launch {
            cargando = true
            error = null

            try {
                val obtenidas = repository.obtenerPreguntas(
                    categoriaSeleccionada,
                    dificultadSeleccionada
                )

                // Palabras para descartar contenido de entretenimiento.
                val palabrasProhibidas = listOf(
                    "video game", "videogame", "videojuego",
                    "minecraft", "pokemon", "pokémon",
                    "anime", "manga", "cartoon",
                    "película", "peliculas", "películas",
                    "movie", "movies", "film",
                    "television", "televisión", "tv show",
                    "celebrity", "celebridad",
                    "actor", "actriz", "actress",
                    "superhero", "superhéroe",
                    "marvel", "dc comics", "star wars",
                    "harry potter", "nintendo",
                    "playstation", "xbox", "fortnite",
                    "league of legends", "fifa"
                )

                val filtradas = obtenidas.filter { pregunta ->
                    val contenido = (
                            pregunta.question + " " +
                                    pregunta.correctAnswer + " " +
                                    pregunta.incorrectAnswers.joinToString(" ")
                            ).lowercase()

                    palabrasProhibidas.none { palabra ->
                        contenido.contains(palabra)
                    }
                }

                if (filtradas.isEmpty()) {
                    throw Exception("No encontramos preguntas adecuadas. Intenta con otra categoría o dificultad.")
                }

                preguntas = filtradas
                indice = 0
                correctas = 0
                seleccionada = null
                respondida = false
                alternativas = emptyList()
                iniciada = true

            } catch (e: Exception) {
                error = e.message
                    ?: "No se pudieron cargar las preguntas. Revisa tu conexión."
            } finally {
                cargando = false
            }
        }
    }

    val pregunta = preguntas.getOrNull(indice)

    LaunchedEffect(pregunta) {
        alternativas = pregunta?.let {
            (it.incorrectAnswers + it.correctAnswer).shuffled()
        } ?: emptyList()
    }

    fun limpiar(texto: String): String {
        return Html.fromHtml(
            texto,
            Html.FROM_HTML_MODE_LEGACY
        ).toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {

        Text(
            "Práctica adicional",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF17452F)
        )

        Text("Refuerza tus conocimientos con preguntas educativas.")

        if (!iniciada) {

            Text(
                "Selecciona una categoría",
                fontWeight = FontWeight.Bold
            )

            Box {
                OutlinedButton(
                    onClick = { menuCategoria = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        categorias.first {
                            it.first == categoriaSeleccionada
                        }.second
                    )
                }

                DropdownMenu(
                    expanded = menuCategoria,
                    onDismissRequest = { menuCategoria = false }
                ) {
                    categorias.forEach { categoria ->
                        DropdownMenuItem(
                            text = { Text(categoria.second) },
                            onClick = {
                                categoriaSeleccionada = categoria.first
                                menuCategoria = false
                            }
                        )
                    }
                }
            }

            Text(
                "Selecciona la dificultad",
                fontWeight = FontWeight.Bold
            )

            Box {
                OutlinedButton(
                    onClick = { menuDificultad = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        dificultades.first {
                            it.first == dificultadSeleccionada
                        }.second
                    )
                }

                DropdownMenu(
                    expanded = menuDificultad,
                    onDismissRequest = { menuDificultad = false }
                ) {
                    dificultades.forEach { dificultad ->
                        DropdownMenuItem(
                            text = { Text(dificultad.second) },
                            onClick = {
                                dificultadSeleccionada = dificultad.first
                                menuDificultad = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = { cargarPreguntas() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !cargando
            ) {
                Text("Comenzar práctica")
            }
        }

        if (cargando) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            Text("Cargando y traduciendo preguntas...")
        }

        error?.let {
            Text(
                it,
                color = Color.Red
            )

            Button(
                onClick = {
                    if (iniciada) {
                        cargarPreguntas()
                    } else {
                        cargarPreguntas()
                    }
                },
                enabled = !cargando
            ) {
                Text("Intentar nuevamente")
            }
        }

        if (pregunta != null && iniciada) {

            Text("Pregunta ${indice + 1} de ${preguntas.size}")

            Text(
                "Categoría: ${
                    categorias.first {
                        it.first == categoriaSeleccionada
                    }.second
                }",
                color = Color.Gray
            )

            Text(
                limpiar(pregunta.question),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(alternativas) { opcion ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                respondida &&
                                        opcion == pregunta.correctAnswer ->
                                    Color(0xFFD9EEDC)

                                respondida &&
                                        opcion == seleccionada ->
                                    Color(0xFFFFDDDD)

                                else -> Color.White
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = seleccionada == opcion,
                                onClick = {
                                    if (!respondida) {
                                        seleccionada = opcion
                                    }
                                },
                                enabled = !respondida
                            )

                            Text(limpiar(opcion))
                        }
                    }
                }
            }

            if (respondida) {
                Text(
                    if (seleccionada == pregunta.correctAnswer) {
                        "¡Respuesta correcta!"
                    } else {
                        "Respuesta correcta: ${
                            limpiar(pregunta.correctAnswer)
                        }"
                    },
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = respondida || seleccionada != null,
                onClick = {
                    if (!respondida) {
                        respondida = true

                        if (seleccionada == pregunta.correctAnswer) {
                            correctas++
                        }
                    } else {
                        indice++
                        seleccionada = null
                        respondida = false
                    }
                }
            ) {
                Text(
                    if (!respondida) {
                        "Comprobar respuesta"
                    } else if (indice < preguntas.lastIndex) {
                        "Siguiente pregunta"
                    } else {
                        "Ver resultado"
                    }
                )
            }
        }

        if (preguntas.isNotEmpty() && indice >= preguntas.size) {

            Text(
                "¡Práctica terminada!",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Text("Respuestas correctas: $correctas de ${preguntas.size}")

            Text("Puntuación: ${correctas * 100 / preguntas.size}%")

            Button(
                onClick = { cargarPreguntas() },
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Practicar nuevamente")
            }
        }

        Spacer(modifier = Modifier.weight(1f, fill = false))

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}
