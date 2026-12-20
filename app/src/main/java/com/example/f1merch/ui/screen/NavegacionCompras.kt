package com.example.f1merch.ui.screen

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import com.example.f1merch.ui.viewmodel.CarritoViewModel

@Composable
fun accionAgregar(
    usuarioId: Int?,
    abrirCarrito: () -> Unit,
    carrito: CarritoViewModel = hiltViewModel()
): ((Int) -> Unit)? {
    val contexto = LocalContext.current
    LaunchedEffect(carrito.agregado, carrito.error) {
        val agregado = carrito.agregado
        carrito.error?.let { Toast.makeText(contexto, it, Toast.LENGTH_SHORT).show() }
        carrito.limpiarAviso()
        if (agregado && usuarioId != null) abrirCarrito()
    }
    if (usuarioId == null) return null
    return { productoId -> carrito.agregar(usuarioId, productoId) }
}

fun NavGraphBuilder.compras(nav: NavHostController, usuarioActivo: () -> Int?) {
    fun volver() { nav.popBackStack() }
    fun tienda() { nav.popBackStack("home", false) }

    composable("carrito") {
        usuarioActivo()?.let { id ->
            PantallaCarrito(
                usuarioId = id,
                volver = ::volver,
                irATienda = ::tienda,
                finalizar = { nav.navigate("finalizar") { launchSingleTop = true } },
                historial = { nav.navigate("pedidos") { launchSingleTop = true } }
            )
        }
    }
    composable("finalizar") {
        usuarioActivo()?.let { id ->
            PantallaFinalizarPedido(id, ::volver, verFactura = { pedidoId ->
                nav.navigate("factura/$pedidoId") {
                    popUpTo("carrito") { inclusive = false }
                    launchSingleTop = true
                }
            })
        }
    }
    composable("pedidos") {
        usuarioActivo()?.let { id ->
            PantallaHistorial(id, ::volver, verFactura = { pedidoId ->
                nav.navigate("factura/$pedidoId") { launchSingleTop = true }
            })
        }
    }
    composable(
        route = "factura/{pedidoId}",
        arguments = listOf(navArgument("pedidoId") { type = NavType.LongType })
    ) { entrada ->
        val pedidoId = entrada.arguments?.getLong("pedidoId") ?: return@composable
        usuarioActivo()?.let { id -> PantallaFactura(id, pedidoId, ::volver, ::tienda) }
    }
}
