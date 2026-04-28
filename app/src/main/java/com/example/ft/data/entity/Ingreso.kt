package com.example.ft.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ingresos",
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
data class Ingreso(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sucursalId: Long,
    val monto: Double,
    val descripcion: String,
    val categoria: String,
    val fecha: String // formato: yyyy-MM-dd
)
