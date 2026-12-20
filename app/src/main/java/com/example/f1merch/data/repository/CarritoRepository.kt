package com.example.f1merch.data.repository

import com.example.f1merch.data.local.dao.CarritoDao
import com.example.f1merch.data.local.entity.LineaCarrito
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface CarritoRepository {
    fun observar(usuarioId: Int): Flow<List<LineaCarrito>>
    suspend fun agregar(usuarioId: Int, productoId: Int): Boolean
    suspend fun restar(usuarioId: Int, productoId: Int)
    suspend fun quitar(usuarioId: Int, productoId: Int)
}

class CarritoRepositoryImpl @Inject constructor(private val dao: CarritoDao) : CarritoRepository {
    override fun observar(usuarioId: Int) = dao.observar(usuarioId)
    override suspend fun agregar(usuarioId: Int, productoId: Int) = dao.agregar(usuarioId, productoId)
    override suspend fun restar(usuarioId: Int, productoId: Int) = dao.restar(usuarioId, productoId)
    override suspend fun quitar(usuarioId: Int, productoId: Int) = dao.quitar(usuarioId, productoId)
}
