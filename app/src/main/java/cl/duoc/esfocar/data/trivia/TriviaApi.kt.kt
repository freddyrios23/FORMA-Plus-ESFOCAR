
package cl.duoc.esfocar.data.trivia

import retrofit2.http.GET
import retrofit2.http.Query

interface TriviaApi {

    @GET("api.php")
    suspend fun obtenerPreguntas(
        @Query("amount") cantidad: Int = 5,
        @Query("category") categoria: Int? = null,
        @Query("difficulty") dificultad: String? = null,
        @Query("type") tipo: String = "multiple"
    ): TriviaResponse
}




