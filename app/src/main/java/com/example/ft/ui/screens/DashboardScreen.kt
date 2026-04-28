package com.example.ft.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ft.ui.components.StatCard
import com.example.ft.ui.components.currencyFormat
import com.example.ft.ui.theme.AccentOrange
import com.example.ft.ui.theme.AccentRed
import com.example.ft.ui.theme.NegativeRed
import com.example.ft.ui.theme.PositiveGreen
import com.example.ft.viewmodel.JsolutionsViewModel

@Composable
fun DashboardScreen(viewModel: JsolutionsViewModel) {
    val totalIngresos by viewModel.totalIngresos.collectAsState()
    val totalGastos by viewModel.totalGastos.collectAsState()
    val sucursales by viewModel.sucursales.collectAsState()
    val ingresos by viewModel.ingresos.collectAsState()
    val gastos by viewModel.gastos.collectAsState()
    val stockBajo by viewModel.stockBajo.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    val ingresoNeto = totalIngresos - totalGastos

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header con toggle dark mode
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Jsolutions",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Panel de Control",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
            IconButton(onClick = { viewModel.toggleDarkMode() }) {
                Icon(
                    imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = if (isDarkMode) "Modo claro" else "Modo oscuro",
                    tint = if (isDarkMode) AccentOrange else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Tarjetas principales
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Ingreso Bruto",
                value = totalIngresos,
                icon = Icons.Default.TrendingUp,
                color = PositiveGreen,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Gastos",
                value = totalGastos,
                icon = Icons.Default.TrendingDown,
                color = AccentRed,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Ingreso Neto
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (ingresoNeto >= 0) PositiveGreen.copy(alpha = 0.08f) else NegativeRed.copy(alpha = 0.08f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccountBalance,
                        contentDescription = null,
                        tint = if (ingresoNeto >= 0) PositiveGreen else NegativeRed,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ingreso Neto",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = currencyFormat.format(ingresoNeto),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (ingresoNeto >= 0) PositiveGreen else NegativeRed,
                    fontSize = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Resumen por sucursal
        Text(
            text = "Por Sucursal",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))

        sucursales.forEach { sucursal ->
            val ingSuc = viewModel.getIngresoBrutoPorSucursal(sucursal.id)
            val gasSuc = viewModel.getGastosPorSucursal(sucursal.id)
            val netoSuc = ingSuc - gasSuc

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = sucursal.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.ArrowUpward,
                                    contentDescription = null,
                                    tint = PositiveGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ingresos", style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                text = currencyFormat.format(ingSuc),
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = PositiveGreen
                            )
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.ArrowDownward,
                                    contentDescription = null,
                                    tint = AccentRed,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Gastos", style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                text = currencyFormat.format(gasSuc),
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = AccentRed
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Neto", style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = currencyFormat.format(netoSuc),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (netoSuc >= 0) PositiveGreen else NegativeRed
                            )
                        }
                    }
                }
            }
        }

        // Alerta de stock bajo
        if (stockBajo.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = AccentOrange.copy(alpha = 0.08f)
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = AccentOrange,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Stock Bajo (${stockBajo.size} productos)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = AccentOrange
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    stockBajo.take(5).forEach { prod ->
                        val sucNombre = sucursales.find { it.id == prod.sucursalId }?.nombre?.replace("Sucursal ", "") ?: ""
                        Text(
                            text = "• ${prod.nombre} ($sucNombre) — ${prod.cantidad} unids",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (stockBajo.size > 5) {
                        Text(
                            text = "... y ${stockBajo.size - 5} más",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp)) // espacio para bottom nav
    }
}
