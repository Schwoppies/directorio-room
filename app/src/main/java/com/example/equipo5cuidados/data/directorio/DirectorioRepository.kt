package com.example.equipo5cuidados.data.directorio

import com.example.equipo5cuidados.data.directorio.entity.AreaEntity
import com.example.equipo5cuidados.data.directorio.entity.ContactoEntity
import com.example.equipo5cuidados.data.directorio.entity.RolEntity
import com.example.equipo5cuidados.data.directorio.entity.UsuarioEntity
import com.example.equipo5cuidados.data.directorio.entity.UsuarioRolEntity
import com.example.equipo5cuidados.data.directorio.model.UsuarioConDetalles
import kotlinx.coroutines.flow.Flow

interface DirectorioRepository {
    fun obtenerUsuariosConDetalles(): Flow<List<UsuarioConDetalles>>
    fun buscarUsuarios(query: String): Flow<List<UsuarioConDetalles>>
    fun obtenerAreas(): Flow<List<AreaEntity>>
    fun obtenerContactos(): Flow<List<ContactoEntity>>
    fun obtenerRoles(): Flow<List<RolEntity>>
    fun obtenerUsuarioRoles(): Flow<List<UsuarioRolEntity>>

    fun contarUsuarios(): Flow<Int>
    fun contarAreas(): Flow<Int>
    fun contarContactos(): Flow<Int>
    fun contarRoles(): Flow<Int>

    suspend fun agregarUsuario(usuario: UsuarioEntity): Long
    suspend fun agregarArea(area: AreaEntity): Long
    suspend fun agregarContacto(contacto: ContactoEntity): Long
    suspend fun eliminarUsuario(id: Int)
}

class DirectorioRepositoryImpl(
    private val db: DirectorioDatabase
) : DirectorioRepository {

    override fun obtenerUsuariosConDetalles(): Flow<List<UsuarioConDetalles>> =
        db.directorioDao().obtenerUsuariosConDetalles()

    override fun buscarUsuarios(query: String): Flow<List<UsuarioConDetalles>> =
        db.directorioDao().buscarUsuarios(query)

    override fun obtenerAreas(): Flow<List<AreaEntity>> =
        db.areaDao().obtenerTodas()

    override fun obtenerContactos(): Flow<List<ContactoEntity>> =
        db.contactoDao().obtenerTodos()

    override fun obtenerRoles(): Flow<List<RolEntity>> =
        db.rolDao().obtenerTodos()

    override fun obtenerUsuarioRoles(): Flow<List<UsuarioRolEntity>> =
        db.usuarioRolDao().obtenerTodos()

    override fun contarUsuarios(): Flow<Int> =
        db.directorioDao().contarUsuarios()

    override fun contarAreas(): Flow<Int> =
        db.directorioDao().contarAreas()

    override fun contarContactos(): Flow<Int> =
        db.directorioDao().contarContactos()

    override fun contarRoles(): Flow<Int> =
        db.directorioDao().contarRoles()

    override suspend fun agregarUsuario(usuario: UsuarioEntity): Long =
        db.usuarioDao().insertar(usuario)

    override suspend fun agregarArea(area: AreaEntity): Long =
        db.areaDao().insertar(area)

    override suspend fun agregarContacto(contacto: ContactoEntity): Long =
        db.contactoDao().insertar(contacto)

    override suspend fun eliminarUsuario(id: Int) =
        db.usuarioDao().eliminarPorId(id)
}
