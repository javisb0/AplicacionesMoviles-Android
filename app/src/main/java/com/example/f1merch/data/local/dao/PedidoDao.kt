package com.example.f1merch.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.f1merch.data.local.entity.DetallePedido
import com.example.f1merch.data.local.entity.Factura
import com.example.f1merch.data.local.entity.GastoCategoria
import com.example.f1merch.data.local.entity.Pedido
import kotlinx.coroutines.flow.Flow

@Dao
interface PedidoDao {
    @Insert
    suspend fun insertar(pedido: Pedido): Long

    @Insert
    suspend fun insertarDetalles(detalles: List<DetallePedido>)

    @Query("UPDATE producto SET stock = stock - :cantidad WHERE id = :productoId AND stock >= :cantidad AND :cantidad > 0")
    suspend fun descontarStock(productoId: Int, cantidad: Int): Int

    @Query("SELECT * FROM pedido WHERE usuarioId = :usuarioId ORDER BY fecha DESC, id DESC")
    fun historial(usuarioId: Int): Flow<List<Pedido>>

    @Transaction
    @Query("SELECT * FROM pedido WHERE usuarioId = :usuarioId AND id = :pedidoId")
    suspend fun factura(usuarioId: Int, pedidoId: Long): Factura?

    @Query("""
        SELECT d.tipo, SUM(d.cantidad * d.precioCentimos) AS totalCentimos
        FROM detalle_pedido d JOIN pedido p ON d.pedidoId = p.id
        WHERE p.usuarioId = :usuarioId GROUP BY d.tipo ORDER BY totalCentimos DESC
    """)
    fun gastoPorCategoria(usuarioId: Int): Flow<List<GastoCategoria>>
}
