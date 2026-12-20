package com.example.f1merch.ui.screen

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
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
    composable("carrito") {
        usuarioActivo()?.let { id ->
            PantallaCarrito(
                usuarioId = id,
                volver = { nav.popBackStack() },
                irATienda = { nav.popBackStack("home", false) }
            )
        }
    }
}
