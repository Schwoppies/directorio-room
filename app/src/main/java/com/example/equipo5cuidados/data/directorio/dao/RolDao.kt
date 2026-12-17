package com.example.equipo5cuidados.data.directorio.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.equipo5cuidados.data.directorio.entity.RolEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RolDao {
    @Query("SELECT * FROM rol ORDER BY id ASC")
    fun obtenerTodos(): Flow<List<RolEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(rol: RolEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(roles: List<RolEntity>)
}
