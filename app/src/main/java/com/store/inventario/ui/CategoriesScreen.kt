package com.store.inventario.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.store.inventario.viewmodel.InventoryViewModel
import com.store.inventario.model.Categoria

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    onNavigateBack: () -> Unit,
    viewModel: InventoryViewModel = viewModel()
) {
    var nuevaCategoriaNombre by remember { mutableStateOf("") }
    val categorias = viewModel.listaCategorias

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestionar Categorías") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = nuevaCategoriaNombre,
                    onValueChange = { nuevaCategoriaNombre = it },
                    label = { Text("Nueva Categoría") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    if (nuevaCategoriaNombre.isNotBlank()) {
                        viewModel.agregarCategoria(nuevaCategoriaNombre)
                        nuevaCategoriaNombre = ""
                    }
                }) {
                    Text("Añadir")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Categorías Existentes", style = MaterialTheme.typography.titleMedium)

            LazyColumn {
                // Especificamos el tipo explícitamente para evitar el error de "infer type"
                items(categorias) { categoria: Categoria ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = categoria.nombre)
                            IconButton(onClick = { viewModel.eliminarCategoria(categoria) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Eliminar",
                                    tint = Color.Red
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}