package com.example.f1merch.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "producto")
data class Producto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val tipo: String,
    val precio: Double,
    val stock: Int,
    val imagen: String = ""
)
