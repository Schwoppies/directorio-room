package com.example.equipo5cuidados.data.directorio.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "usuario",
    foreignKeys = [
        ForeignKey(
            entity = AreaEntity::class,
            parentColumns = ["id"],
            childColumns = ["area_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["jefe_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["username"], unique = true),
        Index(value = ["email"], unique = true),
        Index(value = ["apellidos", "nombres"], name = "ix_usuario_nombre"),
        Index(value = ["area_id"], name = "ix_usuario_area"),
        Index(value = ["jefe_id"], name = "ix_usuario_jefe"),
        Index(value = ["estado"], name = "ix_usuario_estado")
    ]
)
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val email: String,
    val nombres: String,
    val apellidos: String,
    val cargo: String? = null,
    @ColumnInfo(name = "area_id")
    val areaId: Int? = null,
    @ColumnInfo(name = "jefe_id")
    val jefeId: Int? = null,
    @ColumnInfo(name = "fecha_ingreso")
    val fechaIngreso: String? = null,
    @ColumnInfo(name = "foto_url")
    val fotoUrl: String? = null,
    val estado: String = "ACTIVO",
    @ColumnInfo(name = "ultimo_acceso")
    val ultimoAcceso: String? = null,
    @ColumnInfo(name = "creado_en")
    val creadoEn: String = "2025-01-01 00:00:00",
    @ColumnInfo(name = "actualizado_en")
    val actualizadoEn: String = "2025-01-01 00:00:00"
)
