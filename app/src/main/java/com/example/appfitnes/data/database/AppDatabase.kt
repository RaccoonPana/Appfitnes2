package com.example.appfitnes.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.appfitnes.data.database.dao.ExerciseDao
import com.example.appfitnes.data.database.dao.UserDao
import com.example.appfitnes.data.database.entity.ExerciseEntity
import com.example.appfitnes.data.database.entity.User

/**
 * Clase principal de la base de datos de la aplicación.
 * 
 * entities: Lista todas las tablas que existirán en la base de datos.
 * version: Número de versión. Debe incrementarse cada vez que se modifica la estructura de una tabla.
 */
@Database(entities = [User::class, ExerciseEntity::class], version = 5, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    // Métodos abstractos para que Room nos proporcione acceso a cada DAO.
    abstract fun userDao(): UserDao
    abstract fun exerciseDao(): ExerciseDao

    // Singleton para asegurar una única instancia de la base de datos en toda la app.
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                // Estrategia de migración simple: si la versión cambia, destruye la BD y la recrea.
                // Útil para desarrollo, pero no para producción con datos críticos.
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
