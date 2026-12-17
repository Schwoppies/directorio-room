package com.example.equipo5cuidados.data.directorio.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "contacto",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["usuario_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["usuario_id", "tipo", "valor"], unique = true),
        Index(value = ["valor"], name = "ix_contacto_valor")
    ]
)
data class ContactoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "usuario_id")
    val usuarioId: Int,
    val tipo: String,
    val valor: String,
    val visible: Int = 1,
    @ColumnInfo(name = "es_principal")
    val esPrincipal: Int = 0
)
