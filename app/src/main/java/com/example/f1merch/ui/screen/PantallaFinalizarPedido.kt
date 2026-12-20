package com.example.f1merch.ui.screen

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.f1merch.notifications.avisarPedido
import com.example.f1merch.notifications.puedeNotificar
import com.example.f1merch.ui.viewmodel.PedidoViewModel

@Composable
fun PantallaFinalizarPedido(
    usuarioId: Int,
    volver: () -> Unit,
    verFactura: (Long) -> Unit,
    vm: PedidoViewModel = hiltViewModel()
) {
    val contexto = LocalContext.current
    val lineas by remember(usuarioId) { vm.resumen(usuarioId) }.collectAsState(initial = null)
    val ocupado = vm.confirmando || vm.pedidoConfirmado != null
    BackHandler(enabled = ocupado) { }
    LaunchedEffect(vm.pedidoConfirmado) {
        vm.pedidoConfirmado?.let { id ->
            avisarPedido(contexto, id)
            verFactura(id)
        }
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
                    if (lista.isNotEmpty()) PermisoAvisos()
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

@Composable
private fun PermisoAvisos() {
    val contexto = LocalContext.current
    var activo by remember { mutableStateOf(puedeNotificar(contexto)) }
    var solicitado by rememberSaveable { mutableStateOf(false) }
    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        activo = puedeNotificar(contexto)
        solicitado = true
    }
    when {
        activo -> Text("Recibirás un aviso al confirmar el pedido.")
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !solicitado -> {
            Text("¿Quieres recibir una notificación al confirmar?")
            OutlinedButton(onClick = { permiso.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                Text("Activar avisos")
            }
        }
        else -> Text("Avisos desactivados. Puedes consultar la factura en Mis pedidos.")
    }
}
