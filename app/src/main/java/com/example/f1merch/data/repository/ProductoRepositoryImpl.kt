package com.example.f1merch.data.repository

import com.example.f1merch.data.local.dao.ProductoDao
import com.example.f1merch.data.local.entity.Producto
import javax.inject.Inject
import java.util.Locale

class ProductoRepositoryImpl @Inject constructor(
    private val productoDao: ProductoDao
) : ProductoRepository {
    override fun obtenerProductos() = productoDao.obtenerProductos()

    override fun obtenerProducto(id: Int) = productoDao.obtenerProducto(id)

    override fun obtenerPorTipo(tipo: String) = productoDao.obtenerPorTipo(tipo)

    override fun buscarProductos(texto: String) = productoDao.buscarProductos(texto)

    override suspend fun importarProductos(productos: List<Producto>): Int {
        val nombres = productoDao.obtenerNombres().map { it.trim().lowercase(Locale.ROOT) }.toSet()
        val nuevos = productos.filter { it.nombre.trim().lowercase(Locale.ROOT) !in nombres }
            .distinctBy { it.nombre.trim().lowercase(Locale.ROOT) }
            .map { it.copy(id = 0) }
        return if (nuevos.isEmpty()) 0 else productoDao.insertarProductos(nuevos).size
    }

    override suspend fun insertarProducto(producto: Producto) = productoDao.insertarProducto(producto)

    override suspend fun actualizarProducto(producto: Producto) = productoDao.actualizarProducto(producto)

    override suspend fun eliminarProducto(producto: Producto) = productoDao.eliminarProducto(producto)
}
