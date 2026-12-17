package com.example.equipo5cuidados.data.directorio.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "usuario_rol",
    primaryKeys = ["usuario_id", "rol_id"],
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["usuario_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RolEntity::class,
            parentColumns = ["id"],
            childColumns = ["rol_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["asignado_por"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["rol_id"], name = "ix_usuario_rol_rol")
    ]
)
data class UsuarioRolEntity(
    @ColumnInfo(name = "usuario_id")
    val usuarioId: Int,
    @ColumnInfo(name = "rol_id")
    val rolId: Int,
    @ColumnInfo(name = "asignado_en")
    val asignadoEn: String = "2025-01-01 00:00:00",
    @ColumnInfo(name = "asignado_por")
    val asignadoPor: Int? = null
)
