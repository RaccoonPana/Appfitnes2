package com.example.appfitnes.data.repository

import android.util.Log
import com.example.appfitnes.data.database.dao.ExerciseDao
import com.example.appfitnes.data.database.entity.ExerciseEntity
import com.example.appfitnes.data.model.Exercise
import com.example.appfitnes.data.network.WgerApiService

/**
 * Repositorio para gestionar los datos de los ejercicios.
 * Es la única fuente de verdad para la UI. Se encarga de decidir si obtener
 * los datos de la red (API) o de la base de datos local.
 */
class ExerciseRepository(
    private val exerciseDao: ExerciseDao,
    private val wgerApiService: WgerApiService,
    private val wgerApiKey: String
) {

    /**
     * Obtiene la lista completa de ejercicios.
     * Si la base de datos está vacía, los descarga de la API y los guarda localmente.
     * En usos posteriores, los obtiene directamente de la base de datos.
     */
    suspend fun getExercises(): List<ExerciseEntity> {
        val exerciseCountInDb = exerciseDao.getExerciseCount()

        if (exerciseCountInDb == 0) {
            Log.d("ExerciseRepository", "Base de datos vacía. Descargando ejercicios de la API...")
            // Lógica de primer uso: descargar, mapear y guardar.
            val exercisesFromApi = wgerApiService.getExercises("Token $wgerApiKey").results
            val exerciseEntities = mapApiToEntity(exercisesFromApi)
            exerciseDao.insertAll(exerciseEntities)
        }
        
        Log.d("ExerciseRepository", "Obteniendo ejercicios desde la base de datos local.")
        return exerciseDao.getAllExercises()
    }

    /**
     * Mapea (convierte) la lista de objetos complejos de la API a una lista
     * de objetos de entidad simples para nuestra base de datos.
     */
    private fun mapApiToEntity(apiExercises: List<Exercise>): List<ExerciseEntity> {
        return apiExercises.mapNotNull { exercise ->
            // Buscamos el nombre en español o, en su defecto, en inglés.
            val name = exercise.translations.find { it.language == 4 }?.name 
                       ?: exercise.translations.find { it.language == 2 }?.name
            
            // Si no encontramos un nombre, descartamos este ejercicio.
            if (name == null) return@mapNotNull null

            ExerciseEntity(
                id = exercise.id,
                name = name,
                description = exercise.translations.find { it.language == 4 }?.description ?: "",
                category = exercise.category.name,
                muscles = exercise.muscles.joinToString(separator = ", ") { it.name },
                equipment = exercise.equipment.joinToString(separator = ", ") { it.name }
            )
        }
    }
}
