package com.example.equipo5cuidados.data.directorio.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.example.equipo5cuidados.data.directorio.model.UsuarioConDetalles
import kotlinx.coroutines.flow.Flow

@Dao
interface DirectorioDao {

    @Transaction
    @Query("SELECT * FROM usuario ORDER BY apellidos ASC, nombres ASC")
    fun obtenerUsuariosConDetalles(): Flow<List<UsuarioConDetalles>>

    @Transaction
    @Query("""
        SELECT * FROM usuario 
        WHERE nombres LIKE '%' || :query || '%' 
           OR apellidos LIKE '%' || :query || '%' 
           OR username LIKE '%' || :query || '%' 
           OR email LIKE '%' || :query || '%'
           OR cargo LIKE '%' || :query || '%'
        ORDER BY apellidos ASC, nombres ASC
    """)
    fun buscarUsuarios(query: String): Flow<List<UsuarioConDetalles>>

    @Query("SELECT COUNT(*) FROM usuario")
    fun contarUsuarios(): Flow<Int>

    @Query("SELECT COUNT(*) FROM area")
    fun contarAreas(): Flow<Int>

    @Query("SELECT COUNT(*) FROM contacto")
    fun contarContactos(): Flow<Int>

    @Query("SELECT COUNT(*) FROM rol")
    fun contarRoles(): Flow<Int>
}
