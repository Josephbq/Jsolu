package com.example.ft.util

import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import com.example.ft.data.AppDatabase
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DatabaseBackupManager {

    private const val DB_NAME = "jsolutions_db"

    // Required tables and their minimum column sets for validation
    private val REQUIRED_TABLES = mapOf(
        "sucursales" to listOf("id", "nombre", "direccion"),
        "ingresos" to listOf("id", "sucursalId", "monto", "descripcion", "categoria", "fecha"),
        "gastos" to listOf("id", "sucursalId", "monto", "descripcion", "categoria", "fecha"),
        "productos" to listOf("id", "sucursalId", "nombre", "cantidad", "precioUnitario", "categoria")
    )

    /**
     * Exports the current database to the Downloads folder.
     * Returns the exported File on success, null on failure.
     */
    fun exportDatabase(context: Context): File? {
        return try {
            // Checkpoint WAL to merge into main DB file
            val db = AppDatabase.getDatabase(context)
            db.openHelper.writableDatabase.execSQL("PRAGMA wal_checkpoint(FULL)")

            val dbFile = context.getDatabasePath(DB_NAME)
            if (!dbFile.exists()) return null

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "Jsolutions_Backup_$timestamp.db"
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val outputFile = File(downloadsDir, fileName)

            FileInputStream(dbFile).use { input ->
                FileOutputStream(outputFile).use { output ->
                    input.copyTo(output)
                }
            }

            // Also copy WAL and SHM files if they exist
            val walFile = File(dbFile.path + "-wal")
            val shmFile = File(dbFile.path + "-shm")
            if (walFile.exists()) {
                FileInputStream(walFile).use { input ->
                    FileOutputStream(File(downloadsDir, "$fileName-wal")).use { output ->
                        input.copyTo(output)
                    }
                }
            }
            if (shmFile.exists()) {
                FileInputStream(shmFile).use { input ->
                    FileOutputStream(File(downloadsDir, "$fileName-shm")).use { output ->
                        input.copyTo(output)
                    }
                }
            }

            outputFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Shares the exported database file.
     */
    fun shareDatabase(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/octet-stream"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Compartir Base de Datos"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Validates whether the given database file is compatible with the app.
     * Checks for required tables and their columns.
     *
     * @return Pair<Boolean, String> - (isValid, errorMessage)
     */
    fun validateDatabase(context: Context, uri: Uri): Pair<Boolean, String> {
        var tempFile: File? = null
        try {
            // Copy the content URI to a temp file so we can open it with SQLiteDatabase
            tempFile = File(context.cacheDir, "validate_temp.db")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return Pair(false, "No se pudo leer el archivo")

            // Try opening as SQLite database
            val db: SQLiteDatabase
            try {
                db = SQLiteDatabase.openDatabase(
                    tempFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY
                )
            } catch (e: Exception) {
                return Pair(false, "El archivo no es una base de datos válida")
            }

            // Check for required tables
            val tables = mutableSetOf<String>()
            val cursor = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table'", null
            )
            while (cursor.moveToNext()) {
                tables.add(cursor.getString(0))
            }
            cursor.close()

            val missingTables = REQUIRED_TABLES.keys.filter { it !in tables }
            if (missingTables.isNotEmpty()) {
                db.close()
                return Pair(false, "Faltan tablas: ${missingTables.joinToString(", ")}")
            }

            // Check columns for each required table
            for ((table, requiredColumns) in REQUIRED_TABLES) {
                val colCursor = db.rawQuery("PRAGMA table_info($table)", null)
                val columns = mutableSetOf<String>()
                while (colCursor.moveToNext()) {
                    columns.add(colCursor.getString(1)) // column name is index 1
                }
                colCursor.close()

                val missingColumns = requiredColumns.filter { it !in columns }
                if (missingColumns.isNotEmpty()) {
                    db.close()
                    return Pair(
                        false,
                        "Tabla '$table' no tiene las columnas: ${missingColumns.joinToString(", ")}"
                    )
                }
            }

            db.close()
            return Pair(true, "Base de datos válida")
        } catch (e: Exception) {
            e.printStackTrace()
            return Pair(false, "Error al validar: ${e.message}")
        } finally {
            tempFile?.delete()
        }
    }

    /**
     * Imports a database from the given URI, replacing the current one.
     * MUST call validateDatabase first.
     *
     * @return Pair<Boolean, String> - (success, message)
     */
    fun importDatabase(context: Context, uri: Uri): Pair<Boolean, String> {
        try {
            // Close the current database
            AppDatabase.closeDatabase()

            val dbFile = context.getDatabasePath(DB_NAME)

            // Delete existing WAL and SHM files
            File(dbFile.path + "-wal").delete()
            File(dbFile.path + "-shm").delete()

            // Copy the new database
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dbFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return Pair(false, "No se pudo leer el archivo")

            return Pair(true, "Base de datos importada exitosamente")
        } catch (e: Exception) {
            e.printStackTrace()
            return Pair(false, "Error al importar: ${e.message}")
        }
    }
}
