package com.example.ft.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "productos",
    foreignKeys = [
        ForeignKey(
            entity = Sucursal::class,
            parentColumns = ["id"],
            childColumns = ["sucursalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sucursalId")]
)
data class Producto(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sucursalId: Long,
    val nombre: String,
    val cantidad: Int,
    val precioUnitario: Double,
    val categoria: String
)
