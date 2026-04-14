package com.store.inventario.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
// Asegúrate de que estos imports coincidan con tu carpeta model
import com.store.inventario.model.Producto
import com.store.inventario.model.Categoria
import java.util.UUID

class InventoryViewModel : ViewModel() {

    // Listas observables que notifican a la UI cuando cambian
    val listaProductos = mutableStateListOf<Producto>()
    val listaCategorias = mutableStateListOf<Categoria>()

    // Bloque init para agregar datos iniciales (opcional)
    init {
        agregarCategoria("General")
    }


    fun agregarProducto(nombre: String, precio: Double, stock: Int, categoriaId: String) {
        val nuevoProducto = Producto(
            id = UUID.randomUUID().toString(),
            nombre = nombre,
            precio = precio,
            stock = stock,
            categoriaId = categoriaId
        )
        listaProductos.add(nuevoProducto)
    }

    fun editarProducto(productoEditado: Producto) {
        val index = listaProductos.indexOfFirst { it.id == productoEditado.id }
        if (index != -1) {
            listaProductos[index] = productoEditado
        }
    }

    fun eliminarProducto(producto: Producto) {
        listaProductos.remove(producto)
    }


    fun agregarCategoria(nombre: String) {
        val nuevaCategoria = Categoria(
            id = UUID.randomUUID().toString(),
            nombre = nombre
        )
        listaCategorias.add(nuevaCategoria)
    }

    fun eliminarCategoria(categoria: Categoria) {
        listaCategorias.remove(categoria)
        listaProductos.removeAll { it.categoriaId == categoria.id }
    }
}