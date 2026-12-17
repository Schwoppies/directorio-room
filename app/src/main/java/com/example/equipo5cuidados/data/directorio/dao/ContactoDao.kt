package com.example.equipo5cuidados.data.directorio.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.equipo5cuidados.data.directorio.entity.ContactoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactoDao {
    @Query("SELECT * FROM contacto ORDER BY id ASC")
    fun obtenerTodos(): Flow<List<ContactoEntity>>

    @Query("SELECT * FROM contacto WHERE usuario_id = :usuarioId ORDER BY es_principal DESC, id ASC")
    fun obtenerPorUsuarioId(usuarioId: Int): Flow<List<ContactoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(contacto: ContactoEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(contactos: List<ContactoEntity>)
}
