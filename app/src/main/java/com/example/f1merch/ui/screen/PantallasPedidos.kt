package com.example.f1merch.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.f1merch.ui.viewmodel.PedidoViewModel
import java.text.DateFormat
import java.util.Date

private fun fechaPedido(fecha: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(fecha))

@Composable
fun PantallaHistorial(
    usuarioId: Int,
    volver: () -> Unit,
    verFactura: (Long) -> Unit,
    vm: PedidoViewModel = hiltViewModel()
) {
    val pedidos by remember(usuarioId) { vm.historial(usuarioId) }.collectAsState(initial = null)
    TemaTienda {
        Scaffold(topBar = { BarraTienda("Mis pedidos", volver) }) { padding ->
            val lista = pedidos
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
                when {
                    vm.error != null -> EstadoVacio("Historial no disponible", vm.error.orEmpty())
                    lista == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    lista.isEmpty() -> EstadoVacio("Aún no tienes pedidos", "Aquí aparecerán tus compras.")
                    else -> LazyColumn(
                        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(lista, key = { it.id }) { pedido ->
                            OutlinedCard(onClick = { verFactura(pedido.id) }) {
                                Column(Modifier.fillMaxWidth().padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Pedido #${pedido.id}", style = MaterialTheme.typography.titleMedium)
                                    Text(fechaPedido(pedido.fecha), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(euros(pedido.totalCentimos), fontWeight = FontWeight.Bold)
                                        Text("Ver factura ›")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaFactura(
    usuarioId: Int,
    pedidoId: Long,
    volver: () -> Unit,
    irATienda: () -> Unit,
    vm: PedidoViewModel = hiltViewModel()
) {
    val factura by remember(usuarioId, pedidoId) {
        vm.factura(usuarioId, pedidoId)
    }.collectAsState(initial = null)
    TemaTienda {
        Scaffold(topBar = { BarraTienda("Factura #$pedidoId", volver) }) { padding ->
            val actual = factura
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
                when {
                    vm.error != null -> EstadoVacio("Factura no disponible", vm.error.orEmpty())
                    actual == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    else -> LazyColumn(
                        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Text("Pedido confirmado", style = MaterialTheme.typography.headlineSmall)
                            Text(fechaPedido(actual.pedido.fecha), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Compra simulada · Sin cargo", style = MaterialTheme.typography.bodySmall)
                        }
                        items(actual.detalles, key = { it.productoId }) { detalle ->
                            HorizontalDivider()
                            Text(detalle.nombre, Modifier.padding(vertical = 6.dp), fontWeight = FontWeight.SemiBold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${detalle.cantidad} × ${euros(detalle.precioCentimos)}", Modifier.weight(1f))
                                Text(euros(detalle.cantidad * detalle.precioCentimos))
                            }
                        }
                        item {
                            HorizontalDivider()
                            Text("Total  ${euros(actual.pedido.totalCentimos)}",
                                modifier = Modifier.padding(vertical = 16.dp),
                                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Button(onClick = irATienda, modifier = Modifier.fillMaxWidth()) {
                                Text("Volver a la tienda")
                            }
                        }
                    }
                }
            }
        }
    }
}
