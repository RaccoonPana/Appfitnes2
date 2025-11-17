package com.example.appfitnes.data.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Objeto Singleton para asegurar que solo haya una instancia de Retrofit en toda la app.
object RetrofitClient {
    // La URL base de la API de WGER a la que nos conectaremos.
    private const val BASE_URL = "https://wger.de/api/v2/"

    // Usamos 'lazy' para que la inicialización de Retrofit solo ocurra una vez, la primera vez que se accede.
    val instance: WgerApiService by lazy {
        
        // Creamos un interceptor de logging. Esto es una herramienta de depuración muy potente.
        // Nos permite ver en el Logcat el cuerpo completo de las peticiones que hacemos y las respuestas que recibimos.
        val logging = HttpLoggingInterceptor()
        logging.setLevel(HttpLoggingInterceptor.Level.BODY)

        // Creamos un cliente de OkHttp, que es el "motor" que realmente hace las llamadas de red.
        // Le añadimos nuestro interceptor para que registre todo el tráfico.
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        // Creamos la instancia de Retrofit.
        val retrofit = Retrofit.Builder()
            // Le decimos cuál es la URL base para todas las llamadas.
            .baseUrl(BASE_URL)
            // Le decimos que use Gson para convertir automáticamente las respuestas JSON a nuestras clases de datos Kotlin.
            .addConverterFactory(GsonConverterFactory.create())
            // Le asignamos nuestro cliente OkHttp con el interceptor.
            .client(client) 
            .build()

        // Finalmente, le pedimos a Retrofit que cree una implementación de nuestra interfaz 'WgerApiService'.
        retrofit.create(WgerApiService::class.java)
    }
}
