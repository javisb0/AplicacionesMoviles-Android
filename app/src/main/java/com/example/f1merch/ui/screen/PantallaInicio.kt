package com.example.f1merch.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.f1merch.R
import com.example.f1merch.data.local.entity.Producto
import com.example.f1merch.ui.viewmodel.ProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    navegarADetalle: (Int) -> Unit,
    navegarABusqueda: () -> Unit,
    navegarAAdmin: () -> Unit,
    esAdmin: Boolean,
    navegarAPerfil: () -> Unit,
    navegarACarrito: () -> Unit,
    viewModel: ProductoViewModel = hiltViewModel()
) {
    val productos by viewModel.productos.collectAsState()
    val favoritos by recordarFavoritos()
    val seccion by recordarSeccion()
    val contexto = LocalContext.current
    var tipo by rememberSaveable { mutableStateOf("Todos") }
    var equipo by rememberSaveable { mutableStateOf("Todos") }
    var soloDisponibles by rememberSaveable { mutableStateOf(false) }
    var orden by rememberSaveable { mutableStateOf("Destacados") }
    var mostrarOrden by remember { mutableStateOf(false) }

    val tipos = listOf("Todos") + productos.map { it.tipo }.distinct().sorted()
    val equipos = listOf("Todos") + productos.map { escuderia(it) }.filter { it.isNotBlank() }.distinct().sorted()
    val seleccion = if (tipo in tipos) tipo else "Todos"
    val escuderiaSeleccionada = if (equipo in equipos) equipo else "Todos"
    val filtrados = when (seccion) {
        SeccionTienda.Favoritos -> productos.filter { it.id in favoritos }
        SeccionTienda.Inicio -> productos.sortedBy { it.id }.take(8)
        else -> productos.filter {
            (seleccion == "Todos" || it.tipo == seleccion) &&
                (escuderiaSeleccionada == "Todos" || escuderia(it) == escuderiaSeleccionada) &&
                (!soloDisponibles || it.stock > 0)
        }
    }
    val visibles = when (orden) {
        "Menor precio" -> filtrados.sortedBy { it.precio }
        "Mayor precio" -> filtrados.sortedByDescending { it.precio }
        "Nombre" -> filtrados.sortedBy { it.nombre.lowercase() }
        else -> filtrados.sortedBy { it.id }
    }
    val grid = rememberLazyGridState()

    fun irA(destino: SeccionTienda) {
        if (destino == SeccionTienda.Buscar) navegarABusqueda()
        else seleccionarSeccion(contexto, destino)
    }

    fun limpiarFiltros() {
        tipo = "Todos"
        equipo = "Todos"
        soloDisponibles = false
        orden = "Destacados"
    }

    LaunchedEffect(seccion) {
        grid.scrollToItem(0)
    }

    TemaTienda {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                BarraTienda {
                    if (esAdmin) TextButton(onClick = navegarAAdmin) { Text("Admin") }
                    BotonCarrito(navegarACarrito)
                    TextButton(onClick = navegarAPerfil) { Text("Perfil") }
                }
            },
            bottomBar = { BarraNavegacionTienda(seccion, ::irA) }
        ) { padding ->
            if (seccion == SeccionTienda.Mapa) {
                PantallaCircuitos(Modifier.fillMaxSize().padding(padding))
                return@Scaffold
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 145.dp),
                state = grid,
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (seccion == SeccionTienda.Inicio) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        PortadaTienda {
                            limpiarFiltros()
                            irA(SeccionTienda.Catalogo)
                        }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Compra por categoría",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(tipos.filter { it != "Todos" }) { item ->
                                    val foto = productos.firstOrNull { it.tipo == item }
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(6.dp),
                                        onClick = {
                                            limpiarFiltros()
                                            tipo = item
                                            irA(SeccionTienda.Catalogo)
                                        }
                                    ) {
                                        Column(
                                            modifier = Modifier.width(102.dp).padding(bottom = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            if (foto != null) {
                                                ImagenProducto(foto, Modifier.fillMaxWidth().height(78.dp))
                                            }
                                            Text(item, style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.padding(top = 6.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (seccion == SeccionTienda.Catalogo) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("Catálogo", style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold)
                            Text("Categorías", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(tipos) { item ->
                                    ChipTienda(item, seleccion == item) { tipo = item }
                                }
                            }
                            Text("Escuderías", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(equipos) { item ->
                                    ChipTienda(item, escuderiaSeleccionada == item) { equipo = item }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ChipTienda("Solo disponibles", soloDisponibles) {
                                    soloDisponibles = !soloDisponibles
                                }
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = ::limpiarFiltros) { Text("Limpiar filtros") }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                when (seccion) {
                                    SeccionTienda.Inicio -> "Destacados"
                                    SeccionTienda.Favoritos -> "Mis favoritos"
                                    else -> if (seleccion == "Todos") "Todos los productos" else seleccion
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "${visibles.size} productos",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (seccion == SeccionTienda.Inicio) {
                            TextButton(onClick = {
                                limpiarFiltros()
                                irA(SeccionTienda.Catalogo)
                            }) { Text("Ver todo") }
                        } else {
                            Box {
                                OutlinedButton(
                                    onClick = { mostrarOrden = true },
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(if (orden == "Destacados") "Ordenar" else orden)
                                    Text(" ▾")
                                }
                                DropdownMenu(
                                    expanded = mostrarOrden,
                                    onDismissRequest = { mostrarOrden = false }
                                ) {
                                    listOf("Destacados", "Menor precio", "Mayor precio", "Nombre").forEach { opcion ->
                                        DropdownMenuItem(
                                            text = { Text(opcion) },
                                            onClick = {
                                                orden = opcion
                                                mostrarOrden = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (visibles.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (seccion == SeccionTienda.Favoritos) {
                                EstadoVacio("Todavía no tienes favoritos", "Guarda los productos que te gusten.")
                                Button(onClick = {
                                    limpiarFiltros()
                                    irA(SeccionTienda.Catalogo)
                                }) { Text("Explorar catálogo") }
                            } else {
                                EstadoVacio("No hay productos", "Prueba con otros filtros.")
                                TextButton(onClick = ::limpiarFiltros) { Text("Ver todos") }
                            }
                        }
                    }
                }

                items(visibles, key = { it.id }) { producto ->
                    TarjetaProducto(
                        producto = producto,
                        onClick = { navegarADetalle(producto.id) },
                        favorito = producto.id in favoritos,
                        alternarFavorito = { cambiarFavorito(contexto, producto.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun ChipTienda(texto: String, seleccionado: Boolean, pulsar: () -> Unit) {
    FilterChip(
        selected = seleccionado,
        onClick = pulsar,
        label = { Text(texto) },
        shape = RoundedCornerShape(4.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

fun escuderia(producto: Producto): String {
    val nombre = producto.nombre.lowercase()
    return when {
        "ferrari" in nombre -> "Ferrari"
        "mclaren" in nombre || "norris" in nombre -> "McLaren"
        "mercedes" in nombre -> "Mercedes"
        "aston martin" in nombre || "alonso" in nombre -> "Aston Martin"
        "red bull" in nombre || "verstappen" in nombre -> "Red Bull"
        "racing bulls" in nombre -> "Racing Bulls"
        "williams" in nombre -> "Williams"
        "alpine" in nombre -> "Alpine"
        "haas" in nombre -> "Haas"
        "audi" in nombre -> "Audi"
        "cadillac" in nombre -> "Cadillac"
        else -> "Formula 1"
    }
}

@Composable
private fun PortadaTienda(explorar: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val aparicion by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(350),
        label = "portada"
    )
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = aparicion }) {
        val alto = if (maxWidth > 650.dp) 325.dp else 265.dp
        Box(modifier = Modifier.fillMaxWidth().height(alto)) {
            Image(
                painter = painterResource(R.drawable.campana_f1),
                contentDescription = "Gran Premio de Austria de Fórmula 1",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.horizontalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.78f), Color.Black.copy(alpha = 0.1f))
                    )
                )
            )
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(20.dp).widthIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "VIVE LA F1",
                    fontSize = 34.sp,
                    lineHeight = 35.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text("Merchandising de tus escuderías", color = Color.White,
                    style = MaterialTheme.typography.bodyMedium)
                Button(
                    onClick = explorar,
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF171717)
                    )
                ) {
                    Text("Ver catálogo  →", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun ListaProductos(
    productos: List<Producto>,
    navegarADetalle: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val favoritos by recordarFavoritos()
    val contexto = LocalContext.current
    if (productos.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            EstadoVacio("No se encontraron productos", "Prueba con otro término.")
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 145.dp),
            modifier = modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(productos, key = { it.id }) { producto ->
                TarjetaProducto(
                    producto = producto,
                    onClick = { navegarADetalle(producto.id) },
                    favorito = producto.id in favoritos,
                    alternarFavorito = { cambiarFavorito(contexto, producto.id) }
                )
            }
        }
    }
}
