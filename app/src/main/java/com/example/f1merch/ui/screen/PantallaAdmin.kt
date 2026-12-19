package com.example.f1merch.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.f1merch.data.local.entity.Producto
import com.example.f1merch.ui.viewmodel.ProductoViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAdmin(
    volver: () -> Unit,
    viewModel: ProductoViewModel = hiltViewModel()
) {
    TemaTienda {
        AdminContenido(volver, viewModel)
    }
}

@Composable
private fun AdminContenido(
    volver: () -> Unit,
    viewModel: ProductoViewModel
) {
    val productos by viewModel.productos.collectAsState()
    var editando by remember { mutableStateOf<Producto?>(null) }
    var mostrarFormulario by remember { mutableStateOf(false) }
    var borrar by remember { mutableStateOf<Producto?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var ocupado by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            BarraTienda(titulo = "Administrar", volver = volver)
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editando = null
                    mostrarFormulario = true
                }
            ) { Text("+ Nuevo producto") }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Inventario", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("${productos.size} productos · ${productos.sumOf { it.stock }} unidades",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedButton(
                            enabled = !ocupado,
                            onClick = {
                                ocupado = true
                                viewModel.ampliarCatalogo { _, mensaje ->
                                    ocupado = false
                                    scope.launch { snackbar.showSnackbar(mensaje) }
                                }
                            }
                        ) { Text("Ampliar catálogo a 32 productos") }
                    }
                }
            }
            if (productos.isEmpty()) {
                item { Text("Todavía no hay productos") }
            }
            items(productos, key = { it.id }) { producto ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ImagenProducto(producto, Modifier.size(72.dp))
                            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(producto.nombre, fontWeight = FontWeight.Bold)
                                Text(producto.tipo, style = MaterialTheme.typography.bodySmall)
                                Text("${formatoPrecio(producto.precio)} · Stock: ${producto.stock}")
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(
                                enabled = !ocupado,
                                onClick = {
                                    editando = producto
                                    mostrarFormulario = true
                                }
                            ) { Text("Editar") }
                            TextButton(
                                enabled = !ocupado,
                                onClick = { borrar = producto }
                            ) {
                                Text("Eliminar", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarFormulario) {
        FormularioProducto(
            producto = editando,
            ocupado = ocupado,
            cerrar = { if (!ocupado) mostrarFormulario = false },
            guardar = {
                ocupado = true
                viewModel.guardarProducto(it) { exito, mensaje ->
                    ocupado = false
                    if (exito) mostrarFormulario = false
                    scope.launch { snackbar.showSnackbar(mensaje) }
                }
            }
        )
    }

    borrar?.let { producto ->
        AlertDialog(
            onDismissRequest = { if (!ocupado) borrar = null },
            title = { Text("Eliminar producto") },
            text = { Text("¿Quieres eliminar ${producto.nombre}?") },
            confirmButton = {
                TextButton(
                    enabled = !ocupado,
                    onClick = {
                        ocupado = true
                        viewModel.eliminarProducto(producto) { _, mensaje ->
                            ocupado = false
                            borrar = null
                            scope.launch { snackbar.showSnackbar(mensaje) }
                        }
                    }
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(enabled = !ocupado, onClick = { borrar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun FormularioProducto(
    producto: Producto?,
    ocupado: Boolean,
    cerrar: () -> Unit,
    guardar: (Producto) -> Unit
) {
    var nombre by remember(producto) { mutableStateOf(producto?.nombre.orEmpty()) }
    var descripcion by remember(producto) { mutableStateOf(producto?.descripcion.orEmpty()) }
    var tipo by remember(producto) { mutableStateOf(producto?.tipo.orEmpty()) }
    var precio by remember(producto) { mutableStateOf(producto?.precio?.toString().orEmpty()) }
    var stock by remember(producto) { mutableStateOf(producto?.stock?.toString().orEmpty()) }
    var imagen by remember(producto) { mutableStateOf(producto?.imagen.orEmpty()) }

    val importe = precio.replace(',', '.').toDoubleOrNull()
    val unidades = stock.toIntOrNull()
    val precioValido = importe != null && importe.isFinite() && importe > 0
    val stockValido = unidades != null && unidades >= 0
    val valido = nombre.isNotBlank() && descripcion.isNotBlank() && tipo.isNotBlank() &&
        precioValido && stockValido

    AlertDialog(
        onDismissRequest = cerrar,
        title = { Text(if (producto == null) "Nuevo producto" else "Editar producto") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, singleLine = true)
                OutlinedTextField(descripcion, { descripcion = it }, label = { Text("Descripción") }, minLines = 2)
                OutlinedTextField(tipo, { tipo = it }, label = { Text("Tipo") }, singleLine = true)
                OutlinedTextField(
                    value = precio,
                    onValueChange = { precio = it },
                    label = { Text("Precio (€)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = precio.isNotBlank() && !precioValido,
                    singleLine = true
                )
                OutlinedTextField(
                    value = stock,
                    onValueChange = { stock = it },
                    label = { Text("Stock") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = stock.isNotBlank() && !stockValido,
                    singleLine = true
                )
                OutlinedTextField(
                    value = imagen,
                    onValueChange = { imagen = it },
                    label = { Text("Imagen (opcional)") },
                    supportingText = { Text("Nombre del archivo en drawable, sin extensión") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = valido && !ocupado,
                onClick = {
                    guardar(
                        Producto(
                            id = producto?.id ?: 0,
                            nombre = nombre.trim(),
                            descripcion = descripcion.trim(),
                            tipo = tipo.trim(),
                            precio = importe ?: 0.0,
                            stock = unidades ?: 0,
                            imagen = imagen.trim()
                        )
                    )
                }
            ) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(enabled = !ocupado, onClick = cerrar) { Text("Cancelar") }
        }
    )
}
