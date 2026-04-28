package com.example.ft.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.ft.data.entity.Gasto
import kotlinx.coroutines.flow.Flow

@Dao
interface GastoDao {
    @Query("SELECT * FROM gastos ORDER BY fecha DESC")
    fun getAll(): Flow<List<Gasto>>

    @Query("SELECT * FROM gastos WHERE sucursalId = :sucursalId ORDER BY fecha DESC")
    fun getBySucursal(sucursalId: Long): Flow<List<Gasto>>

    @Query("SELECT * FROM gastos WHERE fecha BETWEEN :fechaInicio AND :fechaFin ORDER BY fecha DESC")
    fun getByFechaRange(fechaInicio: String, fechaFin: String): Flow<List<Gasto>>

    @Query("SELECT * FROM gastos WHERE sucursalId = :sucursalId AND fecha BETWEEN :fechaInicio AND :fechaFin ORDER BY fecha DESC")
    fun getBySucursalAndFecha(sucursalId: Long, fechaInicio: String, fechaFin: String): Flow<List<Gasto>>

    @Query("SELECT COALESCE(SUM(monto), 0.0) FROM gastos")
    fun getTotalGastos(): Flow<Double>

    @Query("SELECT COALESCE(SUM(monto), 0.0) FROM gastos WHERE sucursalId = :sucursalId")
    fun getTotalBySucursal(sucursalId: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(monto), 0.0) FROM gastos WHERE fecha BETWEEN :fechaInicio AND :fechaFin")
    fun getTotalByFechaRange(fechaInicio: String, fechaFin: String): Flow<Double>

    @Query("SELECT COALESCE(SUM(monto), 0.0) FROM gastos WHERE sucursalId = :sucursalId AND fecha BETWEEN :fechaInicio AND :fechaFin")
    fun getTotalBySucursalAndFecha(sucursalId: Long, fechaInicio: String, fechaFin: String): Flow<Double>

    @Insert
    suspend fun insert(gasto: Gasto): Long

    @Update
    suspend fun update(gasto: Gasto)

    @Delete
    suspend fun delete(gasto: Gasto)

    @Query("SELECT * FROM gastos WHERE fecha BETWEEN :fechaInicio AND :fechaFin ORDER BY sucursalId, fecha DESC")
    suspend fun getByFechaRangeSync(fechaInicio: String, fechaFin: String): List<Gasto>
}
