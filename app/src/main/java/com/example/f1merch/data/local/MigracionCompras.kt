package com.example.f1merch.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object MigracionCompras : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE carrito (
                usuarioId INTEGER NOT NULL,
                productoId INTEGER NOT NULL,
                cantidad INTEGER NOT NULL,
                PRIMARY KEY (usuarioId, productoId),
                FOREIGN KEY (usuarioId) REFERENCES usuario(id) ON DELETE CASCADE,
                FOREIGN KEY (productoId) REFERENCES producto(id) ON DELETE CASCADE
            )
        """)
        db.execSQL("CREATE INDEX index_carrito_productoId ON carrito(productoId)")
        db.execSQL("""
            CREATE TABLE pedido (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                usuarioId INTEGER NOT NULL,
                fecha INTEGER NOT NULL,
                totalCentimos INTEGER NOT NULL,
                FOREIGN KEY (usuarioId) REFERENCES usuario(id) ON DELETE CASCADE
            )
        """)
        db.execSQL("CREATE INDEX index_pedido_usuarioId ON pedido(usuarioId)")
        db.execSQL("""
            CREATE TABLE detalle_pedido (
                pedidoId INTEGER NOT NULL,
                productoId INTEGER NOT NULL,
                nombre TEXT NOT NULL,
                tipo TEXT NOT NULL,
                precioCentimos INTEGER NOT NULL,
                cantidad INTEGER NOT NULL,
                PRIMARY KEY (pedidoId, productoId),
                FOREIGN KEY (pedidoId) REFERENCES pedido(id) ON DELETE CASCADE
            )
        """)
    }
}
