package com.example.appfitnes.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Define la estructura de la tabla de usuario en la base de datos.
 * Cada propiedad representa una columna en la tabla.
 */
@Entity(tableName = "user_table")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val age: Int,                  // <-- NUEVO CAMPO
    val weight: Double,            // <-- NUEVO CAMPO
    val email: String?,            // <-- CAMPO AHORA OPCIONAL
    val limitations: String?,
    val generatedRoutine: String? = null
)
