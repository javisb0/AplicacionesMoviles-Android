package com.example.f1merch.data.repository

import com.example.f1merch.data.local.entity.Producto
import kotlinx.coroutines.flow.Flow

interface ProductoRepository {
    fun obtenerProductos(): Flow<List<Producto>>
    fun obtenerProducto(id: Int): Flow<Producto?>
    fun obtenerPorTipo(tipo: String): Flow<List<Producto>>
    fun buscarProductos(texto: String): Flow<List<Producto>>
    suspend fun importarProductos(productos: List<Producto>): Int
    suspend fun insertarProducto(producto: Producto): Long
    suspend fun actualizarProducto(producto: Producto): Int
    suspend fun eliminarProducto(producto: Producto): Int
}
