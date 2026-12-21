package com.example.f1merch.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.f1merch.ui.viewmodel.PedidoViewModel

@Composable
fun PantallaGastos(
    usuarioId: Int,
    volver: () -> Unit,
    vm: PedidoViewModel = hiltViewModel()
) {
    val gastos by remember(usuarioId) { vm.gastos(usuarioId) }.collectAsState(initial = null)
    Scaffold(topBar = { BarraTienda("Mis gastos", volver) }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            val lista = gastos
            when {
                vm.error != null -> EstadoVacio("Gastos no disponibles", vm.error.orEmpty())
                lista == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                lista.isEmpty() -> EstadoVacio("Aún no tienes pedidos", "Aquí verás el gasto por categoría.")
                else -> {
                    val total = lista.sumOf { it.totalCentimos }
                    LazyColumn(
                        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        item {
                            Text("Total  ${euros(total)}", style = MaterialTheme.typography.headlineSmall)
                            Text("Gasto por categoría sobre el total")
                        }
                        items(lista, key = { it.tipo }) { gasto ->
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row {
                                    Text(gasto.tipo.ifBlank { "Sin categoría" }, Modifier.weight(1f))
                                    Text(euros(gasto.totalCentimos))
                                }
                                LinearProgressIndicator(
                                    progress = { proporcionGasto(gasto.totalCentimos, total) },
                                    modifier = Modifier.fillMaxWidth().height(14.dp),
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun proporcionGasto(importe: Long, total: Long): Float =
    if (total > 0) (importe.toFloat() / total).coerceIn(0f, 1f) else 0f
