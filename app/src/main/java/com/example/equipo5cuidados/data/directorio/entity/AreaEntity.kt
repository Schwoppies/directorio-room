package com.example.equipo5cuidados.data.directorio.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "area",
    foreignKeys = [
        ForeignKey(
            entity = AreaEntity::class,
            parentColumns = ["id"],
            childColumns = ["area_padre_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["codigo"], unique = true)
    ]
)
data class AreaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val codigo: String,
    val nombre: String,
    @ColumnInfo(name = "area_padre_id")
    val areaPadreId: Int? = null,
    val ubicacion: String? = null,
    val activo: Int = 1
)
