package com.example.f1merch.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.f1merch.data.local.entity.Producto
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {
    @Query("SELECT * FROM producto ORDER BY nombre")
    fun obtenerProductos(): Flow<List<Producto>>

    @Query("SELECT * FROM producto WHERE id = :id LIMIT 1")
    fun obtenerProducto(id: Int): Flow<Producto?>

    @Query("SELECT * FROM producto WHERE tipo = :tipo ORDER BY nombre")
    fun obtenerPorTipo(tipo: String): Flow<List<Producto>>

    @Query("SELECT * FROM producto WHERE nombre LIKE '%' || :texto || '%' OR descripcion LIKE '%' || :texto || '%' OR tipo LIKE '%' || :texto || '%' ORDER BY nombre")
    fun buscarProductos(texto: String): Flow<List<Producto>>

    @Query("SELECT nombre FROM producto")
    suspend fun obtenerNombres(): List<String>

    @Insert
    suspend fun insertarProductos(productos: List<Producto>): List<Long>

    @Insert
    suspend fun insertarProducto(producto: Producto): Long

    @Update
    suspend fun actualizarProducto(producto: Producto): Int

    @Delete
    suspend fun eliminarProducto(producto: Producto): Int
}
