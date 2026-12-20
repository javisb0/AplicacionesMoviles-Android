package com.example.f1merch.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.f1merch.ui.viewmodel.PedidoViewModel

@Composable
fun PantallaFinalizarPedido(
    usuarioId: Int,
    volver: () -> Unit,
    verFactura: (Long) -> Unit,
    vm: PedidoViewModel = hiltViewModel()
) {
    val lineas by remember(usuarioId) { vm.resumen(usuarioId) }.collectAsState(initial = null)
    val ocupado = vm.confirmando || vm.pedidoConfirmado != null
    BackHandler(enabled = ocupado) { }
    LaunchedEffect(vm.pedidoConfirmado) {
        vm.pedidoConfirmado?.let(verFactura)
    }
    TemaTienda {
        Scaffold(
            topBar = { BarraTienda("Finalizar pedido", if (ocupado) null else volver) }
        ) { padding ->
            val lista = lineas
            if (lista == null || ocupado) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                ContenidoCarrito(lista, Modifier.fillMaxSize().padding(padding)) {
                    Text("Compra simulada. No se realizará ningún cargo.")
                    vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Button(
                        onClick = { vm.confirmar(usuarioId, lista) },
                        enabled = lista.isNotEmpty() && lista.all { it.cantidad <= it.producto.stock },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Confirmar pedido") }
                    OutlinedButton(onClick = volver, modifier = Modifier.fillMaxWidth()) {
                        Text("Editar carrito")
                    }
                }
            }
        }
    }
}
