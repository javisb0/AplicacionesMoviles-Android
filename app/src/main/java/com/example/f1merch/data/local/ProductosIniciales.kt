package com.example.f1merch.data.local

import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.f1merch.data.local.entity.Producto

object ProductosIniciales {
    val productos = listOf(
        Producto(nombre = "Camiseta Ferrari", descripcion = "Camiseta roja de manga corta de la escuderia Ferrari.", tipo = "Camisetas", precio = 39.95, stock = 15, imagen = "camiseta_ferrari"),
        Producto(nombre = "Camiseta Red Bull", descripcion = "Camiseta azul marino de Red Bull Racing.", tipo = "Camisetas", precio = 39.95, stock = 12, imagen = "camiseta_red_bull"),
        Producto(nombre = "Gorra Mercedes", descripcion = "Gorra negra ajustable del equipo Mercedes.", tipo = "Gorras", precio = 29.95, stock = 20, imagen = "gorra_mercedes"),
        Producto(nombre = "Gorra McLaren", descripcion = "Gorra naranja ajustable de McLaren.", tipo = "Gorras", precio = 29.95, stock = 18, imagen = "gorra_mclaren"),
        Producto(nombre = "Sudadera Ferrari", descripcion = "Sudadera con capucha de Ferrari.", tipo = "Sudaderas", precio = 69.95, stock = 8, imagen = "sudadera_ferrari"),
        Producto(nombre = "Sudadera Aston Martin", descripcion = "Sudadera verde del equipo Aston Martin.", tipo = "Sudaderas", precio = 64.95, stock = 10, imagen = "sudadera_aston_martin"),
        Producto(nombre = "Llavero F1", descripcion = "Llavero para los aficionados a la Formula 1.", tipo = "Accesorios", precio = 9.95, stock = 30, imagen = "llavero_f1"),
        Producto(nombre = "Taza Formula 1", descripcion = "Taza de ceramica de Formula 1.", tipo = "Accesorios", precio = 14.95, stock = 25, imagen = "taza_formula_1")
    )

    fun insertar(db: SupportSQLiteDatabase) {
        productos.forEach { producto ->
            db.execSQL(
                "INSERT INTO producto (nombre, descripcion, tipo, precio, stock, imagen) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf(producto.nombre, producto.descripcion, producto.tipo, producto.precio, producto.stock, producto.imagen)
            )
        }
    }
}
