package com.example.ft.viewmodel

import android.app.Application
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ft.JsolutionsApp
import com.example.ft.data.AppDatabase
import com.example.ft.data.entity.Gasto
import com.example.ft.data.entity.Ingreso
import com.example.ft.data.entity.Producto
import com.example.ft.data.entity.Sucursal
import com.example.ft.util.DatabaseBackupManager
import com.example.ft.util.ExcelExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class JsolutionsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = (application as JsolutionsApp).database
    private val sucursalDao = db.sucursalDao()
    private val ingresoDao = db.ingresoDao()
    private val gastoDao = db.gastoDao()
    private val productoDao = db.productoDao()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // Dark mode
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Sucursales
    val sucursales: StateFlow<List<Sucursal>> = sucursalDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Todos los ingresos y gastos
    val ingresos: StateFlow<List<Ingreso>> = ingresoDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gastos: StateFlow<List<Gasto>> = gastoDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Totales
    val totalIngresos: StateFlow<Double> = ingresoDao.getTotalIngresos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalGastos: StateFlow<Double> = gastoDao.getTotalGastos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Productos
    val productos: StateFlow<List<Producto>> = productoDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stockBajo: StateFlow<List<Producto>> = productoDao.getStockBajo()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Sucursal seleccionada para filtros
    private val _sucursalSeleccionada = MutableStateFlow<Long?>(null)
    val sucursalSeleccionada: StateFlow<Long?> = _sucursalSeleccionada.asStateFlow()

    // Estado de exportación
    private val _exportando = MutableStateFlow(false)
    val exportando: StateFlow<Boolean> = _exportando.asStateFlow()

    // Estado del splash de éxito
    private val _showSuccess = MutableStateFlow(false)
    val showSuccess: StateFlow<Boolean> = _showSuccess.asStateFlow()

    private val _successMessage = MutableStateFlow("")
    val successMessage: StateFlow<String> = _successMessage.asStateFlow()

    // Estado de backup/restore
    private val _isProcessingDb = MutableStateFlow(false)
    val isProcessingDb: StateFlow<Boolean> = _isProcessingDb.asStateFlow()

    private val _dbValidationResult = MutableStateFlow<Pair<Boolean, String>?>(null)
    val dbValidationResult: StateFlow<Pair<Boolean, String>?> = _dbValidationResult.asStateFlow()

    // --- DARK MODE ---
    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun seleccionarSucursal(sucursalId: Long?) {
        _sucursalSeleccionada.value = sucursalId
    }

    fun showSuccessSplash(message: String) {
        _successMessage.value = message
        _showSuccess.value = true
    }

    fun dismissSuccess() {
        _showSuccess.value = false
    }

    fun clearValidationResult() {
        _dbValidationResult.value = null
    }

    // --- INGRESOS ---
    fun agregarIngreso(sucursalId: Long, monto: Double, descripcion: String, categoria: String, fecha: String? = null) {
        viewModelScope.launch {
            val fechaActual = fecha ?: dateFormat.format(Calendar.getInstance().time)
            ingresoDao.insert(
                Ingreso(
                    sucursalId = sucursalId,
                    monto = monto,
                    descripcion = descripcion,
                    categoria = categoria,
                    fecha = fechaActual
                )
            )
            showSuccessSplash("Ingreso registrado")
        }
    }

    fun eliminarIngreso(ingreso: Ingreso) {
        viewModelScope.launch {
            ingresoDao.delete(ingreso)
            showSuccessSplash("Ingreso eliminado")
        }
    }

    fun actualizarIngreso(ingreso: Ingreso) {
        viewModelScope.launch {
            ingresoDao.update(ingreso)
            showSuccessSplash("Ingreso actualizado")
        }
    }

    // --- GASTOS ---
    fun agregarGasto(sucursalId: Long, monto: Double, descripcion: String, categoria: String, fecha: String? = null) {
        viewModelScope.launch {
            val fechaActual = fecha ?: dateFormat.format(Calendar.getInstance().time)
            gastoDao.insert(
                Gasto(
                    sucursalId = sucursalId,
                    monto = monto,
                    descripcion = descripcion,
                    categoria = categoria,
                    fecha = fechaActual
                )
            )
            showSuccessSplash("Gasto registrado")
        }
    }

    fun eliminarGasto(gasto: Gasto) {
        viewModelScope.launch {
            gastoDao.delete(gasto)
            showSuccessSplash("Gasto eliminado")
        }
    }

    fun actualizarGasto(gasto: Gasto) {
        viewModelScope.launch {
            gastoDao.update(gasto)
            showSuccessSplash("Gasto actualizado")
        }
    }

    // --- PRODUCTOS ---
    fun agregarProducto(sucursalId: Long, nombre: String, cantidad: Int, precioUnitario: Double, categoria: String) {
        viewModelScope.launch {
            productoDao.insert(
                Producto(
                    sucursalId = sucursalId,
                    nombre = nombre,
                    cantidad = cantidad,
                    precioUnitario = precioUnitario,
                    categoria = categoria
                )
            )
            showSuccessSplash("Producto agregado")
        }
    }

    fun actualizarProducto(producto: Producto) {
        viewModelScope.launch {
            productoDao.update(producto)
            showSuccessSplash("Producto actualizado")
        }
    }

    fun eliminarProducto(producto: Producto) {
        viewModelScope.launch {
            productoDao.delete(producto)
            showSuccessSplash("Producto eliminado")
        }
    }

    // --- EXPORTAR EXCEL ---
    fun exportarExcel(fechaInicio: String, fechaFin: String) {
        viewModelScope.launch {
            _exportando.value = true
            try {
                val sucursalesList = sucursales.value
                val ingresosList = ingresoDao.getByFechaRangeSync(fechaInicio, fechaFin)
                val gastosList = gastoDao.getByFechaRangeSync(fechaInicio, fechaFin)
                val productosList = productos.value

                val context = getApplication<JsolutionsApp>()
                val file = ExcelExporter.exportarReporte(
                    context = context,
                    sucursales = sucursalesList,
                    ingresos = ingresosList,
                    gastos = gastosList,
                    productos = productosList,
                    fechaInicio = fechaInicio,
                    fechaFin = fechaFin
                )

                if (file != null) {
                    showSuccessSplash("Reporte exportado exitosamente")
                    ExcelExporter.compartirArchivo(context, file)
                } else {
                    Toast.makeText(context, "Error al generar el reporte", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(getApplication(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                _exportando.value = false
            }
        }
    }

    // --- DATABASE BACKUP / RESTORE ---
    fun exportarBaseDeDatos() {
        viewModelScope.launch {
            _isProcessingDb.value = true
            try {
                val context = getApplication<JsolutionsApp>()
                val file = withContext(Dispatchers.IO) {
                    DatabaseBackupManager.exportDatabase(context)
                }
                if (file != null) {
                    showSuccessSplash("Base de datos exportada")
                    DatabaseBackupManager.shareDatabase(context, file)
                } else {
                    Toast.makeText(context, "Error al exportar la base de datos", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(getApplication(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                _isProcessingDb.value = false
            }
        }
    }

    fun validarBaseDeDatos(uri: Uri) {
        viewModelScope.launch {
            _isProcessingDb.value = true
            try {
                val context = getApplication<JsolutionsApp>()
                val result = withContext(Dispatchers.IO) {
                    DatabaseBackupManager.validateDatabase(context, uri)
                }
                _dbValidationResult.value = result
            } catch (e: Exception) {
                _dbValidationResult.value = Pair(false, "Error: ${e.message}")
            } finally {
                _isProcessingDb.value = false
            }
        }
    }

    fun importarBaseDeDatos(uri: Uri, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isProcessingDb.value = true
            try {
                val context = getApplication<JsolutionsApp>()
                val result = withContext(Dispatchers.IO) {
                    DatabaseBackupManager.importDatabase(context, uri)
                }
                if (result.first) {
                    showSuccessSplash("Base de datos importada")
                    // Re-open the database
                    AppDatabase.getDatabase(context)
                    onComplete(true)
                } else {
                    Toast.makeText(context, result.second, Toast.LENGTH_LONG).show()
                    onComplete(false)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(getApplication(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                onComplete(false)
            } finally {
                _isProcessingDb.value = false
                _dbValidationResult.value = null
            }
        }
    }

    // Helper para obtener ingreso bruto y neto
    fun getIngresoBruto(): Double = totalIngresos.value
    fun getIngresoNeto(): Double = totalIngresos.value - totalGastos.value

    fun getIngresoBrutoPorSucursal(sucursalId: Long): Double {
        return ingresos.value.filter { it.sucursalId == sucursalId }.sumOf { it.monto }
    }

    fun getGastosPorSucursal(sucursalId: Long): Double {
        return gastos.value.filter { it.sucursalId == sucursalId }.sumOf { it.monto }
    }

    fun getIngresoNetoPorSucursal(sucursalId: Long): Double {
        return getIngresoBrutoPorSucursal(sucursalId) - getGastosPorSucursal(sucursalId)
    }
}
