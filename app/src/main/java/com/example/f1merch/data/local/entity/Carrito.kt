package com.example.f1merch.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import java.math.BigDecimal
import java.math.RoundingMode

@Entity(
    tableName = "carrito",
    primaryKeys = ["usuarioId", "productoId"],
    indices = [Index("productoId")],
    foreignKeys = [
        ForeignKey(entity = Usuario::class, parentColumns = ["id"], childColumns = ["usuarioId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Producto::class, parentColumns = ["id"], childColumns = ["productoId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class Carrito(val usuarioId: Int, val productoId: Int, val cantidad: Int)

data class LineaCarrito(@Embedded val producto: Producto, val cantidad: Int) {
    // Redondear el precio por unidad antes de multiplicar evita sumar importes en Double.
    val precioCentimos: Long
        get() = BigDecimal.valueOf(producto.precio).movePointRight(2)
            .setScale(0, RoundingMode.HALF_UP).longValueExact()

    val subtotalCentimos: Long get() = Math.multiplyExact(precioCentimos, cantidad.toLong())
}

fun List<LineaCarrito>.totalCentimos(): Long =
    fold(0L) { total, linea -> Math.addExact(total, linea.subtotalCentimos) }
