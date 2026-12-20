package com.example.f1merch.data.repository

import androidx.room.withTransaction
import com.example.f1merch.data.local.AppDatabase
import com.example.f1merch.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface PedidoRepository {
    suspend fun confirmar(usuarioId: Int, resumen: List<LineaCarrito>): Long
    fun historial(usuarioId: Int): Flow<List<Pedido>>
    suspend fun factura(usuarioId: Int, pedidoId: Long): Factura?
    fun gastoPorCategoria(usuarioId: Int): Flow<List<GastoCategoria>>
}

class CarritoModificado : Exception()

class PedidoRepositoryImpl @Inject constructor(private val db: AppDatabase) : PedidoRepository {
    private val pedidos = db.pedidoDao()
    private val carrito = db.carritoDao()

    override fun historial(usuarioId: Int) = pedidos.historial(usuarioId)
    override suspend fun factura(usuarioId: Int, pedidoId: Long) = pedidos.factura(usuarioId, pedidoId)
    override fun gastoPorCategoria(usuarioId: Int) = pedidos.gastoPorCategoria(usuarioId)

    override suspend fun confirmar(usuarioId: Int, resumen: List<LineaCarrito>): Long =
        db.withTransaction {
            // Si el catálogo o las cantidades cambiaron, hay que revisar de nuevo el resumen.
            val lineas = carrito.leer(usuarioId)
            if (lineas.isEmpty() || lineas != resumen) throw CarritoModificado()

            val pedidoId = pedidos.insertar(
                Pedido(usuarioId = usuarioId, fecha = System.currentTimeMillis(), totalCentimos = lineas.totalCentimos())
            )
            val detalles = lineas.map { linea ->
                val producto = linea.producto
                if (pedidos.descontarStock(producto.id, linea.cantidad) != 1) {
                    // Lanzar la excepción revierte también los descuentos de las líneas anteriores.
                    throw CarritoModificado()
                }
                DetallePedido(
                    pedidoId, producto.id, producto.nombre, producto.tipo,
                    linea.precioCentimos, linea.cantidad
                )
            }
            pedidos.insertarDetalles(detalles)
            carrito.vaciar(usuarioId)
            pedidoId
        }
}
