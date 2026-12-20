package com.example.f1merch.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.f1merch.data.local.dao.CarritoDao
import com.example.f1merch.data.local.dao.PedidoDao
import com.example.f1merch.data.local.dao.ProductoDao
import com.example.f1merch.data.local.dao.UsuarioDao
import com.example.f1merch.data.local.entity.Carrito
import com.example.f1merch.data.local.entity.DetallePedido
import com.example.f1merch.data.local.entity.Pedido
import com.example.f1merch.data.local.entity.Producto
import com.example.f1merch.data.local.entity.Usuario

@Database(
    entities = [Usuario::class, Producto::class, Carrito::class, Pedido::class, DetallePedido::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun productoDao(): ProductoDao
    abstract fun carritoDao(): CarritoDao
    abstract fun pedidoDao(): PedidoDao

    companion object {
        val MIGRATION_2_3 = MigracionCompras

        val precarga = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                ProductosIniciales.insertar(db)
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS producto (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT NOT NULL, descripcion TEXT NOT NULL, tipo TEXT NOT NULL, precio REAL NOT NULL, stock INTEGER NOT NULL, imagen TEXT NOT NULL)")
                db.execSQL("ALTER TABLE usuario ADD COLUMN esAdmin INTEGER NOT NULL DEFAULT 0")
                ProductosIniciales.insertar(db)
            }
        }
    }
}
