package com.example.equipo5cuidados.data.directorio.model

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.equipo5cuidados.data.directorio.entity.AreaEntity
import com.example.equipo5cuidados.data.directorio.entity.ContactoEntity
import com.example.equipo5cuidados.data.directorio.entity.RolEntity
import com.example.equipo5cuidados.data.directorio.entity.UsuarioEntity
import com.example.equipo5cuidados.data.directorio.entity.UsuarioRolEntity

data class UsuarioConDetalles(
    @Embedded
    val usuario: UsuarioEntity,

    @Relation(
        parentColumn = "area_id",
        entityColumn = "id"
    )
    val area: AreaEntity?,

    @Relation(
        parentColumn = "jefe_id",
        entityColumn = "id"
    )
    val jefe: UsuarioEntity?,

    @Relation(
        parentColumn = "id",
        entityColumn = "usuario_id"
    )
    val contactos: List<ContactoEntity>,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = UsuarioRolEntity::class,
            parentColumn = "usuario_id",
            entityColumn = "rol_id"
        )
    )
    val roles: List<RolEntity>
)
