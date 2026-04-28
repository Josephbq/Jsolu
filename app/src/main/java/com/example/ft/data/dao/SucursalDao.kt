package com.example.ft.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.ft.data.entity.Sucursal
import kotlinx.coroutines.flow.Flow

@Dao
interface SucursalDao {
    @Query("SELECT * FROM sucursales ORDER BY id")
    fun getAll(): Flow<List<Sucursal>>

    @Query("SELECT * FROM sucursales WHERE id = :id")
    suspend fun getById(id: Long): Sucursal?

    @Insert
    suspend fun insert(sucursal: Sucursal): Long

    @Query("SELECT COUNT(*) FROM sucursales")
    suspend fun count(): Int
}
