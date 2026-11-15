package es.ieselrincon.saul.rutasgastronomicas.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // 10.0.2.2 es la dirección del ordenador visto desde el emulador de Android.
    // En un móvil real hay que poner aquí la IP del ordenador en la red wifi.
    private const val URL_BASE = "http://10.0.2.2:8080/api/"

    // "by lazy" crea el objeto la primera vez que se usa y luego lo reutiliza.
    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
