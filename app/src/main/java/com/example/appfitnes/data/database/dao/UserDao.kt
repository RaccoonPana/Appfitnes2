package com.example.appfitnes.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.appfitnes.data.database.entity.User

// La anotación @Dao le dice a Room que esta es una interfaz de "Data Access Object".
// Un DAO es el único lugar donde debemos definir cómo leemos y escribimos en la base de datos.
// Es una buena práctica para mantener el código organizado y separado por responsabilidades.
@Dao
interface UserDao {
    
    /**
     * Inserta un nuevo usuario en la base de datos o lo actualiza si ya existe.
     * La estrategia OnConflictStrategy.REPLACE es muy útil: si intentamos insertar un usuario
     * con una clave primaria (id) que ya existe, Room simplemente lo reemplazará con el nuevo.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    /**
     * Obtiene el primer (y en nuestro caso, único) usuario de la tabla.
     * La anotación @Query nos permite escribir consultas SQL directamente.
     * Room verifica en tiempo de compilación que estas consultas sean válidas, lo que evita errores en tiempo de ejecución.
     */
    @Query("SELECT * FROM user_table LIMIT 1")
    suspend fun getUser(): User?
}
