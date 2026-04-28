package com.example.ft.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.ft.data.entity.Producto
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {
    @Query("SELECT * FROM productos ORDER BY sucursalId, categoria, nombre")
    fun getAll(): Flow<List<Producto>>

    @Query("SELECT * FROM productos WHERE sucursalId = :sucursalId ORDER BY categoria, nombre")
    fun getBySucursal(sucursalId: Long): Flow<List<Producto>>

    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun getById(id: Long): Producto?

    @Insert
    suspend fun insert(producto: Producto): Long

    @Update
    suspend fun update(producto: Producto)

    @Delete
    suspend fun delete(producto: Producto)

    @Query("SELECT * FROM productos WHERE cantidad <= :minimo ORDER BY cantidad ASC")
    fun getStockBajo(minimo: Int = 5): Flow<List<Producto>>
}
