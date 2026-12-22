package com.example.f1merch.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.f1merch.data.local.entity.Carrito
import com.example.f1merch.data.local.entity.LineaCarrito
import kotlinx.coroutines.flow.Flow

private const val CONSULTA_CARRITO = """
    SELECT p.*, c.cantidad FROM carrito c JOIN producto p ON p.id = c.productoId
    WHERE c.usuarioId = :usuarioId ORDER BY p.id
"""

@Dao
interface CarritoDao {
    @Query(CONSULTA_CARRITO)
    fun observar(usuarioId: Int): Flow<List<LineaCarrito>>

    @Query(CONSULTA_CARRITO)
    suspend fun leer(usuarioId: Int): List<LineaCarrito>

    @Query("SELECT stock FROM producto WHERE id = :productoId")
    suspend fun stock(productoId: Int): Int?

    @Query("SELECT cantidad FROM carrito WHERE usuarioId = :usuarioId AND productoId = :productoId")
    suspend fun cantidad(usuarioId: Int, productoId: Int): Int?

    @Insert
    suspend fun insertar(linea: Carrito)

    @Query("UPDATE carrito SET cantidad = :unidades WHERE usuarioId = :usuarioId AND productoId = :productoId")
    suspend fun actualizar(usuarioId: Int, productoId: Int, unidades: Int)

    @Transaction
    suspend fun agregar(usuarioId: Int, productoId: Int): Boolean {
        val disponibles = stock(productoId) ?: return false
        val unidades = cantidad(usuarioId, productoId) ?: 0
        if (unidades >= disponibles) return false
        if (unidades == 0) insertar(Carrito(usuarioId, productoId, 1))
        else actualizar(usuarioId, productoId, unidades + 1)
        return true
    }

    @Query("UPDATE carrito SET cantidad = cantidad - 1 WHERE usuarioId = :usuarioId AND productoId = :productoId AND cantidad > 1")
    suspend fun restar(usuarioId: Int, productoId: Int)

    @Query("DELETE FROM carrito WHERE usuarioId = :usuarioId AND productoId = :productoId")
    suspend fun quitar(usuarioId: Int, productoId: Int)

    @Query("DELETE FROM carrito WHERE usuarioId = :usuarioId")
    suspend fun vaciar(usuarioId: Int)
}
