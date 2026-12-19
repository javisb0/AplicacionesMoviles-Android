package com.example.f1merch.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.f1merch.data.local.entity.Producto
import com.example.f1merch.ui.viewmodel.ProductoViewModel
import kotlinx.coroutines.flow.collect
import java.util.Locale

@Composable
fun PantallaDetalle(
    productoId: Int,
    volver: () -> Unit,
    viewModel: ProductoViewModel = hiltViewModel(),
    agregarAlCarrito: ((Int) -> Unit)? = null
) {
    val favoritos by recordarFavoritos()
    val contexto = LocalContext.current
    var producto by remember(productoId) { mutableStateOf<Producto?>(null) }
    var cargando by remember(productoId) { mutableStateOf(true) }
    LaunchedEffect(productoId) {
        viewModel.obtenerProducto(productoId).collect {
            producto = it
            cargando = false
        }
    }

    TemaTienda {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                BarraTienda(titulo = "Detalle del producto", volver = volver) {
                    if (producto != null) {
                        BotonFavorito(
                            favorito = productoId in favoritos,
                            onClick = { cambiarFavorito(contexto, productoId) }
                        )
                    }
                }
            }
        ) { padding ->
            val actual = producto
            if (cargando || actual == null) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    if (cargando) CircularProgressIndicator()
                    else EstadoVacio("Producto no disponible", "El producto puede haber sido eliminado.")
                }
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(padding)) {
                    if (maxWidth >= 700.dp) {
                        Row(
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(26.dp),
                            horizontalArrangement = Arrangement.spacedBy(32.dp)
                        ) {
                            ImagenProducto(actual, Modifier.weight(1f).aspectRatio(0.85f), ContentScale.Fit)
                            Column(Modifier.weight(1f)) {
                                InformacionProducto(actual, agregarAlCarrito)
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(22.dp)
                        ) {
                            ImagenProducto(
                                actual,
                                Modifier.fillMaxWidth().heightIn(max = 410.dp).aspectRatio(0.85f),
                                ContentScale.Fit
                            )
                            InformacionProducto(actual, agregarAlCarrito)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InformacionProducto(
    producto: Producto,
    agregarAlCarrito: ((Int) -> Unit)?
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            producto.tipo.uppercase(Locale.ROOT),
            style = MaterialTheme.typography.labelMedium,
            letterSpacing = 1.1.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            producto.nombre,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            lineHeight = 34.sp
        )
        Text(
            formatoPrecio(producto.precio),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )
        Disponibilidad(producto.stock)
        if (agregarAlCarrito != null) {
            Button(
                onClick = { agregarAlCarrito(producto.id) },
                enabled = producto.stock > 0,
                shape = RoundedCornerShape(3.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Añadir al carrito", fontWeight = FontWeight.Bold)
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("Descripción", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            producto.descripcion,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 25.sp
        )
    }
}
