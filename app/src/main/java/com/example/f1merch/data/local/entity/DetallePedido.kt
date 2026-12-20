package com.example.f1merch.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Relation

// Sin clave externa a producto. La factura debe sobrevivir a cambios y bajas del catálogo.
@Entity(
    tableName = "detalle_pedido",
    primaryKeys = ["pedidoId", "productoId"],
    foreignKeys = [
        ForeignKey(entity = Pedido::class, parentColumns = ["id"], childColumns = ["pedidoId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class DetallePedido(
    val pedidoId: Long,
    val productoId: Int,
    val nombre: String,
    val tipo: String,
    val precioCentimos: Long,
    val cantidad: Int
)

data class Factura(
    @Embedded val pedido: Pedido,
    @Relation(parentColumn = "id", entityColumn = "pedidoId")
    val detalles: List<DetallePedido>
)

data class GastoCategoria(val tipo: String, val totalCentimos: Long)
