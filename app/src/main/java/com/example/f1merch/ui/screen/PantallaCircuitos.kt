package com.example.f1merch.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.f1merch.BuildConfig
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

private data class Circuito(val nombre: String, val lugar: String, val posicion: LatLng)

private val circuitos = listOf(
    Circuito("Barcelona-Catalunya", "Montmeló, España", LatLng(41.57, 2.26111)),
    Circuito("Monza", "Monza, Italia", LatLng(45.6156, 9.28111)),
    Circuito("Silverstone", "Silverstone, Reino Unido", LatLng(52.0786, -1.01694)),
    Circuito("Spa-Francorchamps", "Spa, Bélgica", LatLng(50.4372, 5.97139)),
    Circuito("Mónaco", "Montecarlo, Mónaco", LatLng(43.7347, 7.42056))
)

@Composable
fun PantallaCircuitos(modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.TopCenter) {
        if (BuildConfig.MAPS_CONFIGURADO) {
            val camara = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(LatLng(47.0, 4.0), 4f)
            }
            GoogleMap(Modifier.fillMaxSize(), cameraPositionState = camara) {
                circuitos.forEach { circuito ->
                    Marker(
                        state = rememberMarkerState(position = circuito.posicion),
                        title = circuito.nombre,
                        snippet = circuito.lugar
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Text("Mapa sin configurar. Estos son los circuitos disponibles.") }
                items(circuitos) {
                    Text(it.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(it.lugar)
                    HorizontalDivider()
                }
            }
        }
    }
}
