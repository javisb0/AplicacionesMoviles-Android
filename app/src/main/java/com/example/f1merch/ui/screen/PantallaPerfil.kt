package com.example.f1merch.ui.screen

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.f1merch.data.local.entity.Usuario
import com.example.f1merch.ui.viewmodel.PerfilViewModel

@Composable
fun PantallaPerfil(
    usuario: Usuario,
    volver: () -> Unit,
    gastos: () -> Unit,
    cerrarSesion: () -> Unit,
    vm: PerfilViewModel = hiltViewModel()
) {
    val oscuro by vm.modoOscuro.collectAsState()
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) {
        vm.guardarFoto(usuario.id, it)
    }
    LaunchedEffect(usuario.id) { vm.cargarFoto(usuario.id) }

    Scaffold(topBar = { BarraTienda("Mi perfil", volver) }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val foto = vm.foto
                Surface(Modifier.size(112.dp), shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer) {
                    if (foto == null) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(usuario.nombre.take(1).uppercase().ifBlank { "?" },
                                style = MaterialTheme.typography.displayMedium)
                        }
                    } else {
                        Image(foto.asImageBitmap(), "Foto de perfil",
                            Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                    }
                }
                Text(usuario.nombre, style = MaterialTheme.typography.headlineSmall)
                Text(usuario.email)
                Text(if (usuario.esAdmin) "Administrador" else "Cliente",
                    color = MaterialTheme.colorScheme.primary)
                OutlinedButton(enabled = !vm.ocupado, onClick = {
                    try {
                        camara.launch(null)
                    } catch (_: ActivityNotFoundException) {
                        vm.mensaje = "No hay una aplicación de cámara disponible"
                    } catch (_: SecurityException) {
                        vm.mensaje = "Acceso a la cámara denegado"
                    }
                }) {
                    Text(if (foto == null) "Hacer foto" else "Cambiar foto")
                }
                vm.mensaje?.let { Text(it) }
                HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Modo oscuro", Modifier.weight(1f))
                    Switch(checked = oscuro, onCheckedChange = vm::cambiarTema)
                }
                Button(gastos, Modifier.fillMaxWidth()) { Text("Gasto por categorías") }
                TextButton(cerrarSesion) { Text("Cerrar sesión") }
            }
        }
    }
}
