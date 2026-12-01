package cl.duoc.esfocar.data.trivia

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class TraduccionResponse(
    val responseData: TraduccionData
)

data class TraduccionData(
    val translatedText: String
)

interface TraduccionApi {

    @GET("get")
    suspend fun traducir(
        @Query("q") texto: String,
        @Query("langpair") idioma: String = "en|es"
    ): TraduccionResponse
}

object TraduccionRetrofitInstance {

    val api: TraduccionApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.mymemory.translated.net/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TraduccionApi::class.java)
    }
}


