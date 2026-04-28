package com.example.ft.util

import android.content.Context
import android.content.Intent
import android.os.Environment
import androidx.core.content.FileProvider
import com.example.ft.data.entity.Gasto
import com.example.ft.data.entity.Ingreso
import com.example.ft.data.entity.Producto
import com.example.ft.data.entity.Sucursal
import org.apache.poi.ss.usermodel.BorderStyle
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExcelExporter {

    fun exportarReporte(
        context: Context,
        sucursales: List<Sucursal>,
        ingresos: List<Ingreso>,
        gastos: List<Gasto>,
        productos: List<Producto>,
        fechaInicio: String,
        fechaFin: String
    ): File? {
        return try {
            val workbook = XSSFWorkbook()

            // Estilos
            val headerStyle = workbook.createCellStyle().apply {
                val font = workbook.createFont().apply {
                    bold = true
                    fontHeightInPoints = 12
                    color = IndexedColors.WHITE.index
                }
                setFont(font)
                fillForegroundColor = IndexedColors.DARK_RED.index
                fillPattern = FillPatternType.SOLID_FOREGROUND
                alignment = HorizontalAlignment.CENTER
                borderBottom = BorderStyle.THIN
                borderTop = BorderStyle.THIN
                borderLeft = BorderStyle.THIN
                borderRight = BorderStyle.THIN
            }

            val titleStyle = workbook.createCellStyle().apply {
                val font = workbook.createFont().apply {
                    bold = true
                    fontHeightInPoints = 16
                }
                setFont(font)
                alignment = HorizontalAlignment.CENTER
            }

            val currencyStyle = workbook.createCellStyle().apply {
                dataFormat = workbook.createDataFormat().getFormat("#,##0.00")
                borderBottom = BorderStyle.THIN
                borderTop = BorderStyle.THIN
                borderLeft = BorderStyle.THIN
                borderRight = BorderStyle.THIN
            }

            val normalStyle = workbook.createCellStyle().apply {
                borderBottom = BorderStyle.THIN
                borderTop = BorderStyle.THIN
                borderLeft = BorderStyle.THIN
                borderRight = BorderStyle.THIN
            }

            val numberStyle = workbook.createCellStyle().apply {
                dataFormat = workbook.createDataFormat().getFormat("#,##0")
                borderBottom = BorderStyle.THIN
                borderTop = BorderStyle.THIN
                borderLeft = BorderStyle.THIN
                borderRight = BorderStyle.THIN
                alignment = HorizontalAlignment.CENTER
            }

            val totalStyle = workbook.createCellStyle().apply {
                val font = workbook.createFont().apply {
                    bold = true
                    fontHeightInPoints = 11
                }
                setFont(font)
                fillForegroundColor = IndexedColors.LIGHT_ORANGE.index
                fillPattern = FillPatternType.SOLID_FOREGROUND
                dataFormat = workbook.createDataFormat().getFormat("#,##0.00")
                borderBottom = BorderStyle.THIN
                borderTop = BorderStyle.THIN
                borderLeft = BorderStyle.THIN
                borderRight = BorderStyle.THIN
            }

            val totalLabelStyle = workbook.createCellStyle().apply {
                val font = workbook.createFont().apply {
                    bold = true
                    fontHeightInPoints = 11
                }
                setFont(font)
                fillForegroundColor = IndexedColors.LIGHT_ORANGE.index
                fillPattern = FillPatternType.SOLID_FOREGROUND
                alignment = HorizontalAlignment.RIGHT
                borderBottom = BorderStyle.THIN
                borderTop = BorderStyle.THIN
                borderLeft = BorderStyle.THIN
                borderRight = BorderStyle.THIN
            }

            val lowStockStyle = workbook.createCellStyle().apply {
                val font = workbook.createFont().apply {
                    bold = true
                    color = IndexedColors.RED.index
                }
                setFont(font)
                dataFormat = workbook.createDataFormat().getFormat("#,##0")
                borderBottom = BorderStyle.THIN
                borderTop = BorderStyle.THIN
                borderLeft = BorderStyle.THIN
                borderRight = BorderStyle.THIN
                alignment = HorizontalAlignment.CENTER
            }

            // --- Hoja RESUMEN ---
            val resumenSheet = workbook.createSheet("Resumen")
            var row = 0

            // Título
            resumenSheet.createRow(row).createCell(0).apply {
                setCellValue("JSOLUTIONS - Reporte Financiero")
                cellStyle = titleStyle
            }
            resumenSheet.addMergedRegion(CellRangeAddress(row, row, 0, 4))
            row++

            resumenSheet.createRow(row).createCell(0).apply {
                setCellValue("Período: $fechaInicio al $fechaFin")
            }
            resumenSheet.addMergedRegion(CellRangeAddress(row, row, 0, 4))
            row += 2

            // Headers resumen
            val resumenHeaders = listOf("Sucursal", "Ingresos Brutos", "Gastos Totales", "Ingreso Neto", "Margen %")
            val headerRow = resumenSheet.createRow(row)
            resumenHeaders.forEachIndexed { index, header ->
                headerRow.createCell(index).apply {
                    setCellValue(header)
                    cellStyle = headerStyle
                }
            }
            row++

            var totalIngresos = 0.0
            var totalGastos = 0.0

            sucursales.forEach { sucursal ->
                val ingSuc = ingresos.filter { it.sucursalId == sucursal.id }.sumOf { it.monto }
                val gasSuc = gastos.filter { it.sucursalId == sucursal.id }.sumOf { it.monto }
                val neto = ingSuc - gasSuc
                val margen = if (ingSuc > 0) (neto / ingSuc) * 100 else 0.0

                totalIngresos += ingSuc
                totalGastos += gasSuc

                val dataRow = resumenSheet.createRow(row)
                dataRow.createCell(0).apply { setCellValue(sucursal.nombre); cellStyle = normalStyle }
                dataRow.createCell(1).apply { setCellValue(ingSuc); cellStyle = currencyStyle }
                dataRow.createCell(2).apply { setCellValue(gasSuc); cellStyle = currencyStyle }
                dataRow.createCell(3).apply { setCellValue(neto); cellStyle = currencyStyle }
                dataRow.createCell(4).apply { setCellValue(String.format("%.1f%%", margen)); cellStyle = normalStyle }
                row++
            }

            // Fila total
            val totalRow = resumenSheet.createRow(row)
            totalRow.createCell(0).apply { setCellValue("TOTAL"); cellStyle = totalLabelStyle }
            totalRow.createCell(1).apply { setCellValue(totalIngresos); cellStyle = totalStyle }
            totalRow.createCell(2).apply { setCellValue(totalGastos); cellStyle = totalStyle }
            totalRow.createCell(3).apply { setCellValue(totalIngresos - totalGastos); cellStyle = totalStyle }
            val margenTotal = if (totalIngresos > 0) ((totalIngresos - totalGastos) / totalIngresos) * 100 else 0.0
            totalRow.createCell(4).apply { setCellValue(String.format("%.1f%%", margenTotal)); cellStyle = totalStyle }

            // Auto-size columnas
            for (i in 0..4) resumenSheet.setColumnWidth(i, 5000)

            // --- Hoja INGRESOS ---
            val ingresosSheet = workbook.createSheet("Ingresos")
            row = 0

            ingresosSheet.createRow(row).createCell(0).apply {
                setCellValue("Detalle de Ingresos - $fechaInicio al $fechaFin")
                cellStyle = titleStyle
            }
            ingresosSheet.addMergedRegion(CellRangeAddress(row, row, 0, 4))
            row += 2

            val ingHeaders = listOf("Fecha", "Sucursal", "Categoría", "Descripción", "Monto")
            val ingHeaderRow = ingresosSheet.createRow(row)
            ingHeaders.forEachIndexed { index, header ->
                ingHeaderRow.createCell(index).apply {
                    setCellValue(header)
                    cellStyle = headerStyle
                }
            }
            row++

            ingresos.forEach { ingreso ->
                val sucNombre = sucursales.find { it.id == ingreso.sucursalId }?.nombre ?: "N/A"
                val dataRow = ingresosSheet.createRow(row)
                dataRow.createCell(0).apply { setCellValue(ingreso.fecha); cellStyle = normalStyle }
                dataRow.createCell(1).apply { setCellValue(sucNombre); cellStyle = normalStyle }
                dataRow.createCell(2).apply { setCellValue(ingreso.categoria); cellStyle = normalStyle }
                dataRow.createCell(3).apply { setCellValue(ingreso.descripcion); cellStyle = normalStyle }
                dataRow.createCell(4).apply { setCellValue(ingreso.monto); cellStyle = currencyStyle }
                row++
            }

            // Total ingresos
            val ingTotalRow = ingresosSheet.createRow(row)
            ingTotalRow.createCell(3).apply { setCellValue("TOTAL:"); cellStyle = totalLabelStyle }
            ingTotalRow.createCell(4).apply { setCellValue(totalIngresos); cellStyle = totalStyle }

            for (i in 0..4) ingresosSheet.setColumnWidth(i, 5000)

            // --- Hoja GASTOS ---
            val gastosSheet = workbook.createSheet("Gastos")
            row = 0

            gastosSheet.createRow(row).createCell(0).apply {
                setCellValue("Detalle de Gastos - $fechaInicio al $fechaFin")
                cellStyle = titleStyle
            }
            gastosSheet.addMergedRegion(CellRangeAddress(row, row, 0, 4))
            row += 2

            val gasHeaders = listOf("Fecha", "Sucursal", "Categoría", "Descripción", "Monto")
            val gasHeaderRow = gastosSheet.createRow(row)
            gasHeaders.forEachIndexed { index, header ->
                gasHeaderRow.createCell(index).apply {
                    setCellValue(header)
                    cellStyle = headerStyle
                }
            }
            row++

            gastos.forEach { gasto ->
                val sucNombre = sucursales.find { it.id == gasto.sucursalId }?.nombre ?: "N/A"
                val dataRow = gastosSheet.createRow(row)
                dataRow.createCell(0).apply { setCellValue(gasto.fecha); cellStyle = normalStyle }
                dataRow.createCell(1).apply { setCellValue(sucNombre); cellStyle = normalStyle }
                dataRow.createCell(2).apply { setCellValue(gasto.categoria); cellStyle = normalStyle }
                dataRow.createCell(3).apply { setCellValue(gasto.descripcion); cellStyle = normalStyle }
                dataRow.createCell(4).apply { setCellValue(gasto.monto); cellStyle = currencyStyle }
                row++
            }

            // Total gastos
            val gasTotalRow = gastosSheet.createRow(row)
            gasTotalRow.createCell(3).apply { setCellValue("TOTAL:"); cellStyle = totalLabelStyle }
            gasTotalRow.createCell(4).apply { setCellValue(totalGastos); cellStyle = totalStyle }

            for (i in 0..4) gastosSheet.setColumnWidth(i, 5000)

            // --- Hoja INVENTARIO ---
            val inventarioSheet = workbook.createSheet("Inventario")
            row = 0

            inventarioSheet.createRow(row).createCell(0).apply {
                setCellValue("Inventario Actual - Generado el ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())}")
                cellStyle = titleStyle
            }
            inventarioSheet.addMergedRegion(CellRangeAddress(row, row, 0, 5))
            row += 2

            val invHeaders = listOf("Sucursal", "Categoría", "Producto", "Cantidad", "Precio Unit.", "Valor Total")
            val invHeaderRow = inventarioSheet.createRow(row)
            invHeaders.forEachIndexed { index, header ->
                invHeaderRow.createCell(index).apply {
                    setCellValue(header)
                    cellStyle = headerStyle
                }
            }
            row++

            var totalValorInventario = 0.0

            // Group by sucursal for cleaner output
            sucursales.forEach { sucursal ->
                val productosSuc = productos.filter { it.sucursalId == sucursal.id }
                    .sortedBy { it.categoria }

                productosSuc.forEach { producto ->
                    val valorTotal = producto.cantidad * producto.precioUnitario
                    totalValorInventario += valorTotal
                    val isLowStock = producto.cantidad <= 5

                    val dataRow = inventarioSheet.createRow(row)
                    dataRow.createCell(0).apply { setCellValue(sucursal.nombre); cellStyle = normalStyle }
                    dataRow.createCell(1).apply { setCellValue(producto.categoria); cellStyle = normalStyle }
                    dataRow.createCell(2).apply { setCellValue(producto.nombre); cellStyle = normalStyle }
                    dataRow.createCell(3).apply {
                        setCellValue(producto.cantidad.toDouble())
                        cellStyle = if (isLowStock) lowStockStyle else numberStyle
                    }
                    dataRow.createCell(4).apply { setCellValue(producto.precioUnitario); cellStyle = currencyStyle }
                    dataRow.createCell(5).apply { setCellValue(valorTotal); cellStyle = currencyStyle }
                    row++
                }
            }

            // Total inventario
            val invTotalRow = inventarioSheet.createRow(row)
            invTotalRow.createCell(4).apply { setCellValue("VALOR TOTAL:"); cellStyle = totalLabelStyle }
            invTotalRow.createCell(5).apply { setCellValue(totalValorInventario); cellStyle = totalStyle }

            row += 2

            // Resumen de stock bajo
            val lowStockProducts = productos.filter { it.cantidad <= 5 }
            if (lowStockProducts.isNotEmpty()) {
                inventarioSheet.createRow(row).createCell(0).apply {
                    setCellValue("⚠ Productos con Stock Bajo (≤ 5 unidades): ${lowStockProducts.size}")
                    cellStyle = titleStyle
                }
                inventarioSheet.addMergedRegion(CellRangeAddress(row, row, 0, 5))
            }

            for (i in 0..5) inventarioSheet.setColumnWidth(i, 5000)

            // Guardar archivo
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "Jsolutions_Reporte_$timestamp.xlsx"
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadsDir, fileName)

            FileOutputStream(file).use { fos ->
                workbook.write(fos)
            }
            workbook.close()

            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun compartirArchivo(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Compartir Reporte"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
