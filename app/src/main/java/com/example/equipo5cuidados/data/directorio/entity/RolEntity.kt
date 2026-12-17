package com.example.equipo5cuidados.data.directorio.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "rol",
    indices = [
        Index(value = ["codigo"], unique = true)
    ]
)
data class RolEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val codigo: String,
    val nombre: String,
    val descripcion: String? = null
)
