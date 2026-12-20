package com.example.f1merch.data.repository

import com.example.f1merch.data.local.entity.LineaCarrito
import kotlinx.coroutines.flow.Flow

interface CarritoRepository {
    fun observar(usuarioId: Int): Flow<List<LineaCarrito>>
    suspend fun agregar(usuarioId: Int, productoId: Int): Boolean
    suspend fun restar(usuarioId: Int, productoId: Int)
    suspend fun quitar(usuarioId: Int, productoId: Int)
}
