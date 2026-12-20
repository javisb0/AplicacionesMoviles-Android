package com.example.f1merch.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.f1merch.R
import com.example.f1merch.data.local.entity.LineaCarrito
import com.example.f1merch.data.local.entity.totalCentimos
import com.example.f1merch.ui.viewmodel.CarritoViewModel
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

@Composable
fun BotonCarrito(abrir: () -> Unit) {
    IconButton(onClick = abrir) {
        Icon(painterResource(R.drawable.ic_carrito), contentDescription = "Abrir carrito")
    }
}

internal fun euros(centimos: Long): String =
    NumberFormat.getCurrencyInstance(Locale("es", "ES")).format(BigDecimal.valueOf(centimos, 2))

@Composable
fun PantallaCarrito(
    usuarioId: Int,
    volver: () -> Unit,
    irATienda: () -> Unit,
    finalizar: () -> Unit,
    historial: () -> Unit,
    vm: CarritoViewModel = hiltViewModel()
) {
    val lineas by remember(usuarioId) { vm.observar(usuarioId) }.collectAsState(initial = null)
    TemaTienda {
        Scaffold(
            topBar = {
                BarraTienda("Carrito", volver) {
                    TextButton(onClick = historial) { Text("Mis pedidos") }
                }
            }
        ) { padding ->
            val lista = lineas
            if (lista == null) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                ContenidoCarrito(
                    lineas = lista,
                    modifier = Modifier.fillMaxSize().padding(padding),
                    controles = { linea ->
                        val id = linea.producto.id
                        ControlesCantidad(
                            linea, !vm.ocupado,
                            restar = { vm.restar(usuarioId, id) },
                            agregar = { vm.agregar(usuarioId, id) },
                            quitar = { vm.quitar(usuarioId, id) }
                        )
                    }
                ) {
                    vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    if (lista.isNotEmpty()) {
                        Button(
                            onClick = finalizar,
                            enabled = !vm.ocupado && lista.all { it.cantidad <= it.producto.stock },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Finalizar pedido") }
                    }
                    OutlinedButton(onClick = irATienda, modifier = Modifier.fillMaxWidth()) {
                        Text("Seguir comprando")
                    }
                }
            }
        }
    }
}

@Composable
internal fun ContenidoCarrito(
    lineas: List<LineaCarrito>,
    modifier: Modifier,
    controles: (@Composable (LineaCarrito) -> Unit)? = null,
    acciones: @Composable ColumnScope.() -> Unit
) {
    val resumen: @Composable () -> Unit = {
        Surface(shape = RoundedCornerShape(8.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (lineas.isNotEmpty()) {
                    Text("Total", style = MaterialTheme.typography.titleMedium)
                    Text(euros(lineas.totalCentimos()), style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold)
                }
                acciones()
            }
        }
    }
    BoxWithConstraints(modifier) {
        val amplia = maxWidth >= 700.dp && lineas.isNotEmpty()
        Row(Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (lineas.isEmpty()) {
                    item { EstadoVacio("Tu carrito está vacío", "Añade productos desde la tienda.") }
                }
                items(lineas, key = { it.producto.id }) { linea ->
                    val producto = linea.producto
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ImagenProducto(producto, Modifier.size(84.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(producto.nombre, fontWeight = FontWeight.SemiBold)
                                Text("${linea.cantidad} × ${euros(linea.precioCentimos)}",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(euros(linea.subtotalCentimos), fontWeight = FontWeight.Bold)
                            }
                        }
                        if (linea.cantidad > producto.stock) {
                            Text("Stock insuficiente. Disponibles: ${producto.stock}.",
                                color = MaterialTheme.colorScheme.error)
                        }
                        controles?.invoke(linea)
                        HorizontalDivider()
                    }
                }
                if (!amplia) item { resumen() }
            }
            if (amplia) {
                LazyColumn(Modifier.width(310.dp), contentPadding = PaddingValues(16.dp)) {
                    item { resumen() }
                }
            }
        }
    }
}

@Composable
private fun ControlesCantidad(
    linea: LineaCarrito, activo: Boolean,
    restar: () -> Unit, agregar: () -> Unit, quitar: () -> Unit
) {
    val nombre = linea.producto.nombre
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = restar, enabled = activo && linea.cantidad > 1,
            modifier = Modifier.semantics { contentDescription = "Restar una unidad de $nombre" }) {
            Text("−", style = MaterialTheme.typography.titleLarge)
        }
        Text(linea.cantidad.toString(), fontWeight = FontWeight.Bold)
        IconButton(onClick = agregar, enabled = activo && linea.cantidad < linea.producto.stock,
            modifier = Modifier.semantics { contentDescription = "Añadir una unidad de $nombre" }) {
            Text("+", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.weight(1f))
        TextButton(onClick = quitar, enabled = activo,
            modifier = Modifier.semantics { contentDescription = "Quitar $nombre" }) { Text("Quitar") }
    }
}
