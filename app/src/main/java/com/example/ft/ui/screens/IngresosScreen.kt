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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ft.data.entity.Ingreso
import com.example.ft.ui.components.DeleteConfirmDialog
import com.example.ft.ui.components.EmptyState
import com.example.ft.ui.components.FormDialog
import com.example.ft.ui.components.MontoField
import com.example.ft.ui.components.SucursalDropdown
import com.example.ft.ui.components.SucursalSelector
import com.example.ft.ui.components.currencyFormat
import com.example.ft.ui.theme.AccentOrange
import com.example.ft.ui.theme.AccentRed
import com.example.ft.ui.theme.NegativeRed
import com.example.ft.ui.theme.PositiveGreen
import com.example.ft.ui.theme.TextSecondary
import com.example.ft.viewmodel.JsolutionsViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun IngresosScreen(viewModel: JsolutionsViewModel) {
    val ingresos by viewModel.ingresos.collectAsState()
    val sucursales by viewModel.sucursales.collectAsState()
    val sucursalSeleccionada by viewModel.sucursalSeleccionada.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Ingreso?>(null) }

    val filteredIngresos = if (sucursalSeleccionada != null) {
        ingresos.filter { it.sucursalId == sucursalSeleccionada }
    } else {
        ingresos
    }

    val totalFiltrado = filteredIngresos.sumOf { it.monto }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = AccentRed
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar ingreso", tint = Color.White)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Ingresos",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Total: ${currencyFormat.format(totalFiltrado)}",
                style = MaterialTheme.typography.titleMedium,
                color = PositiveGreen,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            SucursalSelector(
                sucursales = sucursales,
                selectedId = sucursalSeleccionada,
                onSelect = { viewModel.seleccionarSucursal(it) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredIngresos.isEmpty()) {
                EmptyState(
                    message = "No hay ingresos registrados",
                    icon = Icons.Default.TrendingUp
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredIngresos, key = { it.id }) { ingreso ->
                        val sucNombre = sucursales.find { it.id == ingreso.sucursalId }?.nombre?.replace("Sucursal ", "") ?: ""

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.ArrowUpward,
                                    contentDescription = null,
                                    tint = PositiveGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ingreso.descripcion,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                    Row {
                                        Text(
                                            text = "$sucNombre • ${ingreso.categoria}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    }
                                    Text(
                                        text = ingreso.fecha,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                        fontSize = 11.sp
                                    )
                                }
                                Text(
                                    text = currencyFormat.format(ingreso.monto),
                                    fontWeight = FontWeight.Bold,
                                    color = PositiveGreen,
                                    fontSize = 15.sp
                                )
                                IconButton(
                                    onClick = { deleteTarget = ingreso },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Eliminar",
                                        tint = NegativeRed.copy(alpha = 0.6f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    // Dialogo agregar ingreso
    if (showAddDialog) {
        AddIngresoDialog(
            sucursales = sucursales,
            defaultSucursalId = sucursalSeleccionada ?: sucursales.firstOrNull()?.id ?: 1,
            onDismiss = { showAddDialog = false },
            onConfirm = { sucId, monto, desc, cat ->
                viewModel.agregarIngreso(sucId, monto, desc, cat)
                showAddDialog = false
            }
        )
    }

    // Confirmar eliminación
    deleteTarget?.let { ingreso ->
        DeleteConfirmDialog(
            itemName = ingreso.descripcion,
            onConfirm = {
                viewModel.eliminarIngreso(ingreso)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun AddIngresoDialog(
    sucursales: List<com.example.ft.data.entity.Sucursal>,
    defaultSucursalId: Long,
    onDismiss: () -> Unit,
    onConfirm: (sucursalId: Long, monto: Double, descripcion: String, categoria: String) -> Unit
) {
    var sucursalId by remember { mutableStateOf(defaultSucursalId) }
    var monto by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }

    val categorias = listOf("Venta de comida", "Bebidas", "Combos", "Eventos", "Otro")
    var showCategorias by remember { mutableStateOf(false) }

    val isValid = monto.isNotBlank() && (monto.toDoubleOrNull() ?: 0.0) > 0 &&
            descripcion.isNotBlank() && categoria.isNotBlank()

    FormDialog(
        title = "Nuevo Ingreso",
        onDismiss = onDismiss,
        onConfirm = {
            onConfirm(sucursalId, monto.toDouble(), descripcion, categoria)
        },
        confirmEnabled = isValid
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SucursalDropdown(
                sucursales = sucursales,
                selectedId = sucursalId,
                onSelect = { sucursalId = it }
            )
            MontoField(value = monto, onValueChange = { monto = it })
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )
            // Categoría con sugerencias
            Column {
                OutlinedTextField(
                    value = categoria,
                    onValueChange = { categoria = it; showCategorias = it.isEmpty() },
                    label = { Text("Categoría") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                if (categoria.isEmpty() || showCategorias) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categorias.take(3).forEach { cat ->
                            androidx.compose.material3.AssistChip(
                                onClick = { categoria = cat; showCategorias = false },
                                label = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }
    }
}
