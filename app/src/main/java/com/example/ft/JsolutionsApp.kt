package com.example.ft

import android.app.Application
import com.example.ft.data.AppDatabase

class JsolutionsApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
}
