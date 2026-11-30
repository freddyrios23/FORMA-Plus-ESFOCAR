
package cl.duoc.esfocar.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Configura la conexión con nuestro backend Spring Boot.
object RetrofitInstance {

    // Dirección del backend para el emulador Android.
    private const val BASE_URL = "http://10.0.2.2:8080/"

    // Creamos una instancia de Retrofit.
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Instancia de nuestra API de módulos.
    val moduloApi: ModuloApi by lazy {
        retrofit.create(ModuloApi::class.java)
    }
}
