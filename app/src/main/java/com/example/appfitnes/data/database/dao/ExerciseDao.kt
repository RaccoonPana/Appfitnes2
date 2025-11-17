package com.example.appfitnes.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.appfitnes.data.database.entity.ExerciseEntity

/**
 * DAO para la tabla de ejercicios. Define los métodos para interactuar con ella.
 */
@Dao
interface ExerciseDao {

    /**
     * Inserta una lista de ejercicios en la base de datos.
     * Si un ejercicio con la misma clave primaria ya existe, será reemplazado.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(exercises: List<ExerciseEntity>)

    /**
     * Obtiene todos los ejercicios de la tabla, ordenados por nombre.
     */
    @Query("SELECT * FROM exercises_table ORDER BY name ASC")
    suspend fun getAllExercises(): List<ExerciseEntity>
    
    /**
     * Cuenta cuántos ejercicios hay en la tabla.
     * Nos servirá para saber si la base de datos ya ha sido poblada.
     */
    @Query("SELECT COUNT(*) FROM exercises_table")
    suspend fun getExerciseCount(): Int
}
