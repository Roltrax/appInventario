package com.store.inventario.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Store // <--- Importamos el nuevo icono (Logo)
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight // <--- Para poner el título en negrita
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.store.inventario.viewmodel.InventoryViewModel
import com.store.inventario.model.Producto
import com.store.inventario.model.Categoria

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    onNavigateToCategories: () -> Unit,
    onLogout: () -> Unit,
    viewModel: InventoryViewModel = viewModel()
) {
    val productos = viewModel.listaProductos
    val categorias = viewModel.listaCategorias
    var showDialog by remember { mutableStateOf(false) }
    var productoAEditar by remember { mutableStateOf<Producto?>(null) }
    var nombre by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var categoriaSeleccionada by remember { mutableStateOf<Categoria?>(null) }
    val limpiarFormulario = {
        nombre = ""; precio = ""; stock = ""
        productoAEditar = null
        categoriaSeleccionada = categorias.firstOrNull()
    }
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false; limpiarFormulario() },
            title = { Text(if (productoAEditar == null) "Nuevo Producto" else "Editar Producto") },
            text = {
                Column {
                    OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = precio, onValueChange = { precio = it }, label = { Text("Precio") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Categoría:", style = MaterialTheme.typography.labelMedium)
                    Box {
                        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(categoriaSeleccionada?.nombre ?: "Seleccionar...")
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            categorias.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.nombre) },
                                    onClick = { categoriaSeleccionada = cat; expanded = false }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nombre.isNotBlank() && categoriaSeleccionada != null) {
                        if (productoAEditar == null) {
                            viewModel.agregarProducto(nombre, precio.toDoubleOrNull() ?: 0.0, stock.toIntOrNull() ?: 0, categoriaSeleccionada!!.id)
                        } else {
                            viewModel.editarProducto(productoAEditar!!.copy(nombre = nombre, precio = precio.toDoubleOrNull() ?: 0.0, stock = stock.toIntOrNull() ?: 0, categoriaId = categoriaSeleccionada!!.id))
                        }
                        showDialog = false; limpiarFormulario()
                    }
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false; limpiarFormulario() }) { Text("Cancelar") } }
        )
    }
    // -----------------------------------------------

    Scaffold(
        topBar = {
            // --- PERSONALIZACIÓN ---
            CenterAlignedTopAppBar( // Centramos el título y el logo
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center

                    ) {
                        // LOGO/ICONO
                        Icon(
                            Icons.Default.Store,
                            contentDescription = "Logo Tienda",
                            modifier = Modifier.size(32.dp).padding(end = 8.dp),
                            tint = Color.White // Color del icono
                        )
                        // Título Personalizado
                        Text(
                            "Mi Inventario",
                            color = Color.White, // Color del texto
                            fontWeight = FontWeight.Bold // Negrita
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF0D47A1)
                ),
                actions = {
                    // Botón de Categorías
                    IconButton(onClick = onNavigateToCategories) {
                        Icon(
                            Icons.AutoMirrored.Filled.List,
                            contentDescription = "Categorías",
                            tint = Color.White // Color del icono
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { limpiarFormulario(); showDialog = true },
                containerColor = Color(0xFF1976D2),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { padding ->

        Box(modifier = Modifier.padding(padding)) {
            if (productos.isEmpty()) {
                Text(
                    "No hay productos.\nToca + para agregar.",
                    modifier = Modifier.fillMaxSize().wrapContentHeight(),
                    textAlign = TextAlign.Center,
                    color = Color.Gray // Texto de ayuda en gris
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                    items(productos) { producto ->
                        ProductoItem(
                            producto = producto,
                            onDelete = { viewModel.eliminarProducto(producto) },
                            onEdit = {
                                productoAEditar = producto
                                nombre = producto.nombre
                                precio = producto.precio.toString()
                                stock = producto.stock.toString()
                                categoriaSeleccionada = categorias.find { it.id == producto.categoriaId }
                                showDialog = true
                            }
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun ProductoItem(producto: Producto, onDelete: () -> Unit, onEdit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), // Separación vertical
        onClick = onEdit,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = producto.nombre, style = MaterialTheme.typography.titleLarge)
                Text(text = "Precio: $${producto.precio}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "Stock: ${producto.stock} unidades",
                    color = if(producto.stock < 3) Color(0xFFD32F2F) else Color.Unspecified,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Borrar", tint = Color(0xFFD32F2F))
            }
        }
    }
}