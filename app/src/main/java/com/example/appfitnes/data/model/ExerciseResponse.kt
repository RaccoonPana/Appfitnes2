package com.example.appfitnes.data.model

// Esta clase representa la estructura de la respuesta principal de la API de WGER cuando pedimos una lista de ejercicios.
// La API no devuelve la lista directamente, sino que la envuelve en un objeto que contiene información de paginación.
data class ExerciseResponse(
    // El número total de ejercicios disponibles en la API.
    val count: Int,
    // La URL para obtener la siguiente página de resultados (si existe).
    val next: String?,
    // La URL para obtener la página anterior de resultados (si existe).
    val previous: String?,
    // La lista real de ejercicios para la página actual.
    val results: List<Exercise>
)
