package com.example.appfitnes.data.network

import com.example.appfitnes.data.model.ExerciseResponse
import retrofit2.http.GET
import retrofit2.http.Header

// Esta interfaz define los "endpoints" (los puntos de acceso) de la API de WGER que queremos usar.
// Retrofit la usará para generar el código necesario para hacer las llamadas de red.
interface WgerApiService {
    
    /**
     * Obtiene la lista de ejercicios con información detallada.
     * La anotación @GET le dice a Retrofit que esta es una petición GET a la ruta "exerciseinfo".
     * La ruta completa será: https://wger.de/api/v2/exerciseinfo/
     *
     * La anotación @Header le dice a Retrofit que añada una cabecera a la petición.
     * En este caso, la cabecera de "Authorization" necesaria para autenticarse en la API.
     */
    @GET("exerciseinfo")
    suspend fun getExercises(@Header("Authorization") token: String): ExerciseResponse
}
