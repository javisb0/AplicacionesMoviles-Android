package com.example.f1merch

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.f1merch.data.local.AppDatabase
import com.example.f1merch.data.local.ProductosAmpliados
import com.example.f1merch.data.repository.ProductoRepositoryImpl
import com.example.f1merch.data.local.entity.Producto
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductoDaoTest {
    private lateinit var db: AppDatabase

    @Before
    fun preparar() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .addCallback(AppDatabase.precarga)
            .build()
    }

    @After
    fun cerrar() {
        db.close()
    }

    @Test
    fun precargaYFiltros() = runBlocking {
        val dao = db.productoDao()
        val productos = dao.obtenerProductos().first()
        assertEquals(8, productos.size)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertTrue(productos.all {
            it.imagen.isNotBlank() &&
                context.resources.getIdentifier(it.imagen, "drawable", context.packageName) != 0
        })

        val tipo = productos.first().tipo
        val filtrados = dao.obtenerPorTipo(tipo).first()
        assertTrue(filtrados.isNotEmpty())
        assertTrue(filtrados.all { it.tipo == tipo })

        val nombre = productos.first().nombre
        assertTrue(dao.buscarProductos(nombre).first().any { it.nombre == nombre })
    }

    @Test
    fun ampliarCatalogoSinDuplicados() = runBlocking {
        val repository = ProductoRepositoryImpl(db.productoDao())
        assertEquals(24, repository.importarProductos(ProductosAmpliados.productos))
        assertEquals(0, repository.importarProductos(ProductosAmpliados.productos))
        val productos = db.productoDao().obtenerProductos().first()
        assertEquals(32, productos.size)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertTrue(productos.all {
            it.imagen.isNotBlank() &&
                context.resources.getIdentifier(it.imagen, "drawable", context.packageName) != 0
        })
    }

    @Test
    fun crearEditarYEliminar() = runBlocking {
        val dao = db.productoDao()
        val nuevo = Producto(
            nombre = "Producto de prueba",
            descripcion = "Descripcion de prueba",
            tipo = "Accesorios",
            precio = 15.0,
            stock = 5
        )
        val id = dao.insertarProducto(nuevo).toInt()
        val guardado = dao.obtenerProducto(id).first()!!
        assertEquals(5, guardado.stock)

        dao.actualizarProducto(guardado.copy(precio = 20.0, stock = 3))
        val editado = dao.obtenerProducto(id).first()!!
        assertEquals(20.0, editado.precio, 0.001)
        assertEquals(3, editado.stock)

        dao.eliminarProducto(editado)
        assertNull(dao.obtenerProducto(id).first())
    }

    @Test
    fun migracionConservaUsuarios() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val nombre = "catalogo-migracion-test.db"
        context.deleteDatabase(nombre)
        val antigua = context.openOrCreateDatabase(nombre, 0, null)
        antigua.execSQL("CREATE TABLE usuario (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT NOT NULL, email TEXT NOT NULL, password TEXT NOT NULL)")
        antigua.execSQL("CREATE UNIQUE INDEX index_usuario_email ON usuario(email)")
        antigua.execSQL("INSERT INTO usuario (nombre, email, password) VALUES ('Prueba', 'prueba@example.invalid', 'clave-prueba')")
        antigua.version = 1
        antigua.close()

        val nueva = Room.databaseBuilder(context, AppDatabase::class.java, nombre)
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
            .addCallback(AppDatabase.precarga)
            .build()

        try {
            val usuario = nueva.usuarioDao().obtenerUsuarioPorEmail("prueba@example.invalid")
            assertNotNull(usuario)
            assertFalse(usuario!!.esAdmin)
            assertEquals(8, nueva.productoDao().obtenerProductos().first().size)
        } finally {
            nueva.close()
            context.deleteDatabase(nombre)
        }
    }
}
