package com.example.equipo5cuidados.data.directorio.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.equipo5cuidados.data.directorio.entity.UsuarioRolEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioRolDao {
    @Query("SELECT * FROM usuario_rol")
    fun obtenerTodos(): Flow<List<UsuarioRolEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(usuarioRol: UsuarioRolEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(usuarioRoles: List<UsuarioRolEntity>)
}
