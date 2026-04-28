package com.example.ft.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Dashboard : Screen("dashboard", "Inicio", Icons.Default.Dashboard)
    data object Ingresos : Screen("ingresos", "Ingresos", Icons.Default.ArrowUpward)
    data object Gastos : Screen("gastos", "Gastos", Icons.Default.ArrowDownward)
    data object Inventario : Screen("inventario", "Inventario", Icons.Default.Inventory2)
    data object Reportes : Screen("reportes", "Reportes", Icons.Default.Description)

    companion object {
        val items = listOf(Dashboard, Ingresos, Gastos, Inventario, Reportes)
    }
}
