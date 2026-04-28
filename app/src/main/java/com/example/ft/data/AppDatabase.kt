package com.example.ft.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.ft.data.dao.GastoDao
import com.example.ft.data.dao.IngresoDao
import com.example.ft.data.dao.ProductoDao
import com.example.ft.data.dao.SucursalDao
import com.example.ft.data.entity.Gasto
import com.example.ft.data.entity.Ingreso
import com.example.ft.data.entity.Producto
import com.example.ft.data.entity.Sucursal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Sucursal::class, Ingreso::class, Gasto::class, Producto::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sucursalDao(): SucursalDao
    abstract fun ingresoDao(): IngresoDao
    abstract fun gastoDao(): GastoDao
    abstract fun productoDao(): ProductoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "jsolutions_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    seedDatabase(database)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        fun closeDatabase() {
            synchronized(this) {
                INSTANCE?.close()
                INSTANCE = null
            }
        }

        private suspend fun seedDatabase(database: AppDatabase) {
            val sucursalDao = database.sucursalDao()

            // Insertar las 3 sucursales predefinidas
            if (sucursalDao.count() == 0) {
                sucursalDao.insert(Sucursal(nombre = "Centro 1", direccion = "Zona Centro, Local 1"))
                sucursalDao.insert(Sucursal(nombre = "Centro 2", direccion = "Zona Centro, Local 2"))
                sucursalDao.insert(Sucursal(nombre = "Sopocachi", direccion = "Zona Sopocachi"))
            }
        }
    }
}
