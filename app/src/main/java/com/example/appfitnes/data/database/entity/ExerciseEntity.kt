package com.example.appfitnes.data.database.entity

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

/**
 * Define la estructura de la tabla de ejercicios en la base de datos.
 * Cada instancia de esta clase representa una fila en la tabla.
 */
@Parcelize // ¡NUEVO! Hacemos esta clase "empaquetable" para pasarla entre pantallas.
@Entity(tableName = "exercises_table")
data class ExerciseEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val description: String,
    val category: String,
    val muscles: String,
    val equipment: String
) : Parcelable // ¡NUEVO! Heredamos de Parcelable.
