package com.store.inventario.model

data class Producto(
    val id: String,
    val nombre: String,
    val precio: Double,
    val stock: Int,
    val categoriaId: String
)

data class Categoria(
    val id: String,
    val nombre: String
)