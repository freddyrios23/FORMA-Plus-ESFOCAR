package cl.duoc.esfocar.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    private const val BASE_URL = "http://10.0.2.2:8080/"

    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val original = chain.request()
                val requestBuilder = original.newBuilder()

                // Agrega las credenciales HTTP Basic si existe una sesión activa.
                val authHeader = SessionManager.obtenerHeaderBasic()

                if (authHeader != null) {
                    requestBuilder.header("Authorization", authHeader)
                }

                chain.proceed(requestBuilder.build())
            }
            .build()
    }

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val moduloApi: ModuloApi by lazy {
        retrofit.create(ModuloApi::class.java)
    }
}
