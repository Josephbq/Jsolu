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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ft.data.entity.Producto
import com.example.ft.ui.components.DeleteConfirmDialog
import com.example.ft.ui.components.EmptyState
import com.example.ft.ui.components.FormDialog
import com.example.ft.ui.components.MontoField
import com.example.ft.ui.components.SucursalDropdown
import com.example.ft.ui.components.SucursalSelector
import com.example.ft.ui.theme.AccentOrange
import com.example.ft.ui.theme.AccentRed
import com.example.ft.ui.theme.NegativeRed
import com.example.ft.ui.theme.TextSecondary
import com.example.ft.viewmodel.JsolutionsViewModel

@Composable
fun InventarioScreen(viewModel: JsolutionsViewModel) {
    val productos by viewModel.productos.collectAsState()
    val sucursales by viewModel.sucursales.collectAsState()
    val sucursalSeleccionada by viewModel.sucursalSeleccionada.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<Producto?>(null) }
    var deleteTarget by remember { mutableStateOf<Producto?>(null) }

    val filteredProductos = if (sucursalSeleccionada != null) {
        productos.filter { it.sucursalId == sucursalSeleccionada }
    } else {
        productos
    }

    // Agrupar por categoría
    val groupedProductos = filteredProductos.groupBy { it.categoria }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = AccentOrange
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar producto", tint = Color.White)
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
                text = "Inventario",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${filteredProductos.size} productos",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            SucursalSelector(
                sucursales = sucursales,
                selectedId = sucursalSeleccionada,
                onSelect = { viewModel.seleccionarSucursal(it) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredProductos.isEmpty()) {
                EmptyState(
                    message = "No hay productos registrados",
                    icon = Icons.Default.Inventory2
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    groupedProductos.forEach { (categoria, productosCategoria) ->
                        item {
                            Text(
                                text = categoria,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = AccentOrange,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                            )
                        }
                        items(productosCategoria, key = { it.id }) { producto ->
                            val sucNombre = sucursales.find { it.id == producto.sucursalId }?.nombre?.replace("Sucursal ", "") ?: ""
                            val isLowStock = producto.cantidad <= 5

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isLowStock) AccentRed.copy(alpha = 0.04f) else MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = producto.nombre,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 14.sp
                                            )
                                            if (isLowStock) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    Icons.Default.Warning,
                                                    contentDescription = "Stock bajo",
                                                    tint = AccentOrange,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        if (sucursalSeleccionada == null) {
                                            Text(
                                                text = sucNombre,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${producto.cantidad} unids",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = if (isLowStock) AccentRed else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "$${String.format("%.2f", producto.precioUnitario)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(
                                        onClick = { editTarget = producto },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Editar",
                                            tint = AccentOrange.copy(alpha = 0.7f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { deleteTarget = producto },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Eliminar",
                                            tint = NegativeRed.copy(alpha = 0.5f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    // Dialogo agregar producto
    if (showAddDialog) {
        ProductoFormDialog(
            title = "Nuevo Producto",
            sucursales = sucursales,
            defaultSucursalId = sucursalSeleccionada ?: sucursales.firstOrNull()?.id ?: 1,
            onDismiss = { showAddDialog = false },
            onConfirm = { sucId, nombre, cantidad, precio, cat ->
                viewModel.agregarProducto(sucId, nombre, cantidad, precio, cat)
                showAddDialog = false
            }
        )
    }

    // Dialogo editar producto
    editTarget?.let { producto ->
        ProductoFormDialog(
            title = "Editar Producto",
            sucursales = sucursales,
            defaultSucursalId = producto.sucursalId,
            initialNombre = producto.nombre,
            initialCantidad = producto.cantidad.toString(),
            initialPrecio = producto.precioUnitario.toString(),
            initialCategoria = producto.categoria,
            onDismiss = { editTarget = null },
            onConfirm = { sucId, nombre, cantidad, precio, cat ->
                viewModel.actualizarProducto(
                    producto.copy(
                        sucursalId = sucId,
                        nombre = nombre,
                        cantidad = cantidad,
                        precioUnitario = precio,
                        categoria = cat
                    )
                )
                editTarget = null
            }
        )
    }

    // Confirmar eliminación
    deleteTarget?.let { producto ->
        DeleteConfirmDialog(
            itemName = producto.nombre,
            onConfirm = {
                viewModel.eliminarProducto(producto)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun ProductoFormDialog(
    title: String,
    sucursales: List<com.example.ft.data.entity.Sucursal>,
    defaultSucursalId: Long,
    initialNombre: String = "",
    initialCantidad: String = "",
    initialPrecio: String = "",
    initialCategoria: String = "",
    onDismiss: () -> Unit,
    onConfirm: (sucursalId: Long, nombre: String, cantidad: Int, precioUnitario: Double, categoria: String) -> Unit
) {
    var sucursalId by remember { mutableStateOf(defaultSucursalId) }
    var nombre by remember { mutableStateOf(initialNombre) }
    var cantidad by remember { mutableStateOf(initialCantidad) }
    var precio by remember { mutableStateOf(initialPrecio) }
    var categoria by remember { mutableStateOf(initialCategoria) }

    val categorias = listOf("Hamburguesas", "Hot Dogs", "Tacos", "Acompañamientos", "Bebidas", "Postres")

    val isValid = nombre.isNotBlank() &&
            cantidad.isNotBlank() && (cantidad.toIntOrNull() ?: 0) >= 0 &&
            precio.isNotBlank() && (precio.toDoubleOrNull() ?: 0.0) > 0 &&
            categoria.isNotBlank()

    FormDialog(
        title = title,
        onDismiss = onDismiss,
        onConfirm = {
            onConfirm(sucursalId, nombre, cantidad.toInt(), precio.toDouble(), categoria)
        },
        confirmEnabled = isValid
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SucursalDropdown(
                sucursales = sucursales,
                selectedId = sucursalId,
                onSelect = { sucursalId = it }
            )
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del producto") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cantidad,
                    onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*$"))) cantidad = it },
                    label = { Text("Cantidad") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(8.dp)
                )
                MontoField(
                    value = precio,
                    onValueChange = { precio = it },
                    label = "Precio unit.",
                    modifier = Modifier.weight(1f)
                )
            }
            Column {
                OutlinedTextField(
                    value = categoria,
                    onValueChange = { categoria = it },
                    label = { Text("Categoría") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categorias.take(3).forEach { cat ->
                        androidx.compose.material3.AssistChip(
                            onClick = { categoria = cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categorias.drop(3).take(3).forEach { cat ->
                        androidx.compose.material3.AssistChip(
                            onClick = { categoria = cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }
    }
}
