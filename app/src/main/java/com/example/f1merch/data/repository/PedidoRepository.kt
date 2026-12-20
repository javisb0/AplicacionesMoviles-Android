package com.example.f1merch.data.repository

import com.example.f1merch.data.local.entity.*
import kotlinx.coroutines.flow.Flow

interface PedidoRepository {
    suspend fun confirmar(usuarioId: Int, resumen: List<LineaCarrito>): Long
    fun historial(usuarioId: Int): Flow<List<Pedido>>
    suspend fun factura(usuarioId: Int, pedidoId: Long): Factura?
    fun gastoPorCategoria(usuarioId: Int): Flow<List<GastoCategoria>>
}

