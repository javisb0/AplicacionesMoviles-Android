package com.example.f1merch.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.f1merch.ui.viewmodel.ProductoViewModel

@Composable
fun PantallaBusqueda(
    volver: () -> Unit,
    navegarADetalle: (Int) -> Unit,
    viewModel: ProductoViewModel = hiltViewModel()
) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    val productos by viewModel.productos.collectAsState()
    val texto = busqueda.trim()
    val foco = LocalFocusManager.current
    val contexto = LocalContext.current
    val resultados = productos.filter {
        it.nombre.contains(texto, ignoreCase = true) ||
            it.descripcion.contains(texto, ignoreCase = true) ||
            it.tipo.contains(texto, ignoreCase = true) ||
            escuderia(it).contains(texto, ignoreCase = true)
    }

    TemaTienda {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { BarraTienda(titulo = "Buscar", volver = volver) },
            bottomBar = {
                BarraNavegacionTienda(SeccionTienda.Buscar) { destino ->
                    if (destino != SeccionTienda.Buscar) {
                        seleccionarSeccion(contexto, destino)
                        foco.clearFocus()
                        volver()
                    }
                }
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    OutlinedTextField(
                        value = busqueda,
                        onValueChange = { busqueda = it },
                        placeholder = { Text("Producto, categoría o escudería") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { foco.clearFocus() }),
                        leadingIcon = {
                            IconoTienda(SeccionTienda.Buscar, MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        trailingIcon = {
                            if (busqueda.isNotEmpty()) {
                                TextButton(onClick = { busqueda = "" }) { Text("Borrar") }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(4.dp)
                    )
                    if (texto.isBlank()) {
                        Text("Explorar categorías", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(productos.map { it.tipo }.distinct().sorted()) { categoria ->
                                ChipTienda(categoria, false) {
                                    busqueda = categoria
                                    foco.clearFocus()
                                }
                            }
                        }
                    }
                    Text(
                        if (texto.isBlank()) "Todos los productos" else "Resultados para \"$texto\"",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "${resultados.size} productos",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ListaProductos(resultados, navegarADetalle, Modifier.weight(1f))
            }
        }
    }
}
