package com.example.f1merch

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.f1merch.data.local.AppDatabase
import com.example.f1merch.data.local.entity.*
import com.example.f1merch.data.repository.CarritoModificado
import com.example.f1merch.data.repository.PedidoRepositoryImpl
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComprasTest {
    private lateinit var db: AppDatabase
    private lateinit var pedidos: PedidoRepositoryImpl
    private val carrito get() = db.carritoDao()
    private val gorra = Producto(1, "Gorra", "Modelo rojo", "Gorras", 19.95, 2)
    private val taza = Producto(2, "Taza", "Modelo azul", "Accesorios", 9.99, 1)

    @Before
    fun preparar() {
        val contexto = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(contexto, AppDatabase::class.java).build()
        pedidos = PedidoRepositoryImpl(db)
        runBlocking {
            for (id in 1..2) {
                db.usuarioDao().insertarUsuario(Usuario(id, "Prueba", "u$id@example.invalid", "prueba"))
            }
            db.productoDao().insertarProductos(listOf(gorra, taza))
        }
    }

    @After
    fun cerrar() = db.close()

    @Test
    fun cantidadesYCarritosIndependientes() = runBlocking {
        assertTrue(carrito.agregar(1, 1))
        assertTrue(carrito.agregar(1, 1))
        assertFalse(carrito.agregar(1, 1))
        assertFalse(carrito.agregar(1, 99))
        assertTrue(carrito.agregar(2, 1))
        assertEquals(2, carrito.observar(1).first().single().cantidad)
        carrito.restar(1, 1)
        carrito.restar(1, 1)
        assertEquals(1, carrito.leer(1).single().cantidad)
        carrito.quitar(1, 1)
        assertTrue(carrito.leer(1).isEmpty())
        assertEquals(1, carrito.leer(2).single().cantidad)
    }

    @Test
    fun facturaYGastoSeConservanAlCambiarElCatalogo() = runBlocking {
        carrito.agregar(1, 1)
        carrito.agregar(1, 1)
        carrito.agregar(1, 2)
        carrito.agregar(2, 1)
        val id = pedidos.confirmar(1, carrito.leer(1))
        assertTrue(carrito.leer(1).isEmpty())
        assertEquals(0, carrito.leer(2).single().producto.stock)
        assertNull(pedidos.factura(2, id))
        assertTrue(pedidos.historial(2).first().isEmpty())
        db.productoDao().actualizarProducto(gorra.copy(nombre = "Otra", precio = 30.0, tipo = "Otro"))
        db.productoDao().eliminarProducto(taza)
        val factura = pedidos.factura(1, id)!!
        assertEquals(2 * 1995L + 999L, factura.pedido.totalCentimos)
        assertEquals("Gorra", factura.detalles.single { it.productoId == 1 }.nombre)
        assertEquals(2, factura.detalles.size)
        assertEquals(listOf(GastoCategoria("Gorras", 3990), GastoCategoria("Accesorios", 999)),
            pedidos.gastoPorCategoria(1).first())
    }

    @Test
    fun stockInsuficienteEnSegundaLineaRevierteTodo() = runBlocking {
        carrito.agregar(1, 1)
        carrito.agregar(1, 2)
        db.productoDao().actualizarProducto(taza.copy(stock = 0))
        val lineas = carrito.leer(1)
        assertTrue(runCatching { pedidos.confirmar(1, lineas) }.exceptionOrNull() is CarritoModificado)
        assertEquals(lineas, carrito.leer(1))
        assertTrue(pedidos.historial(1).first().isEmpty())
    }

    @Test
    fun noConfirmaCarritoVacioNiPreciosDesactualizados() = runBlocking {
        assertTrue(runCatching { pedidos.confirmar(1, emptyList()) }.exceptionOrNull() is CarritoModificado)
        carrito.agregar(1, 1)
        val resumen = carrito.leer(1)
        db.productoDao().actualizarProducto(gorra.copy(precio = 25.0))
        assertTrue(runCatching { pedidos.confirmar(1, resumen) }.exceptionOrNull() is CarritoModificado)
        assertTrue(pedidos.historial(1).first().isEmpty())
    }

    @Test
    fun unaConfirmacionDobleSoloCreaUnPedido() = runBlocking {
        carrito.agregar(1, 1)
        val resumen = carrito.leer(1)
        val intentos = List(2) { async { runCatching { pedidos.confirmar(1, resumen) } } }.awaitAll()
        assertEquals(1, intentos.count { it.isSuccess })
        assertEquals(1, pedidos.historial(1).first().size)
        assertEquals(1, db.productoDao().obtenerProducto(1).first()!!.stock)
    }
}
