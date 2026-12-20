package com.example.f1merch.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pedido",
    indices = [Index("usuarioId")],
    foreignKeys = [
        ForeignKey(entity = Usuario::class, parentColumns = ["id"], childColumns = ["usuarioId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class Pedido(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Int,
    val fecha: Long,
    val totalCentimos: Long
)
