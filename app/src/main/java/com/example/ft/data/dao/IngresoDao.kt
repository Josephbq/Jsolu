package com.example.ft.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.ft.data.entity.Ingreso
import kotlinx.coroutines.flow.Flow

@Dao
interface IngresoDao {
    @Query("SELECT * FROM ingresos ORDER BY fecha DESC")
    fun getAll(): Flow<List<Ingreso>>

    @Query("SELECT * FROM ingresos WHERE sucursalId = :sucursalId ORDER BY fecha DESC")
    fun getBySucursal(sucursalId: Long): Flow<List<Ingreso>>

    @Query("SELECT * FROM ingresos WHERE fecha BETWEEN :fechaInicio AND :fechaFin ORDER BY fecha DESC")
    fun getByFechaRange(fechaInicio: String, fechaFin: String): Flow<List<Ingreso>>

    @Query("SELECT * FROM ingresos WHERE sucursalId = :sucursalId AND fecha BETWEEN :fechaInicio AND :fechaFin ORDER BY fecha DESC")
    fun getBySucursalAndFecha(sucursalId: Long, fechaInicio: String, fechaFin: String): Flow<List<Ingreso>>

    @Query("SELECT COALESCE(SUM(monto), 0.0) FROM ingresos")
    fun getTotalIngresos(): Flow<Double>

    @Query("SELECT COALESCE(SUM(monto), 0.0) FROM ingresos WHERE sucursalId = :sucursalId")
    fun getTotalBySucursal(sucursalId: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(monto), 0.0) FROM ingresos WHERE fecha BETWEEN :fechaInicio AND :fechaFin")
    fun getTotalByFechaRange(fechaInicio: String, fechaFin: String): Flow<Double>

    @Query("SELECT COALESCE(SUM(monto), 0.0) FROM ingresos WHERE sucursalId = :sucursalId AND fecha BETWEEN :fechaInicio AND :fechaFin")
    fun getTotalBySucursalAndFecha(sucursalId: Long, fechaInicio: String, fechaFin: String): Flow<Double>

    @Insert
    suspend fun insert(ingreso: Ingreso): Long

    @Update
    suspend fun update(ingreso: Ingreso)

    @Delete
    suspend fun delete(ingreso: Ingreso)

    @Query("SELECT * FROM ingresos WHERE fecha BETWEEN :fechaInicio AND :fechaFin ORDER BY sucursalId, fecha DESC")
    suspend fun getByFechaRangeSync(fechaInicio: String, fechaFin: String): List<Ingreso>
}
