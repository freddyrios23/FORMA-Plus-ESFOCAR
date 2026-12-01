package cl.duoc.esfocar.data.trivia

class TriviaRepository {

    private val api = TriviaRetrofitInstance.api
    private val traduccionApi = TraduccionRetrofitInstance.api

    private suspend fun traducirTexto(texto: String): String {
        return try {
            traduccionApi.traducir(texto).responseData.translatedText
        } catch (e: Exception) {
            texto
        }
    }

    suspend fun obtenerPreguntas(
        categoria: Int?,
        dificultad: String?
    ): List<TriviaQuestion> {

        val respuesta = api.obtenerPreguntas(
            cantidad = 5,
            categoria = categoria,
            dificultad = dificultad
        )

        if (respuesta.responseCode != 0) {
            throw Exception(
                "No hay preguntas disponibles para esta selección. Código: ${respuesta.responseCode}"
            )
        }

        return respuesta.results.map { pregunta ->

            val preguntaTraducida =
                traducirTexto(pregunta.question)

            val correctaTraducida =
                traducirTexto(pregunta.correctAnswer)

            val incorrectasTraducidas =
                pregunta.incorrectAnswers.map {
                    traducirTexto(it)
                }

            pregunta.copy(
                question = preguntaTraducida,
                correctAnswer = correctaTraducida,
                incorrectAnswers = incorrectasTraducidas
            )
        }
    }
}
