package com.example.f1merch.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun BarraNavegacionTienda(
    seleccion: SeccionTienda,
    seleccionar: (SeccionTienda) -> Unit
) {
    Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            SeccionTienda.entries.forEach { seccion ->
                NavigationBarItem(
                    selected = seleccion == seccion,
                    onClick = { seleccionar(seccion) },
                    icon = {
                        IconoTienda(
                            seccion,
                            if (seleccion == seccion) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    label = { Text(seccion.titulo) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
fun BotonFavorito(
    favorito: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sobreImagen: Boolean = false
) {
    val color by animateColorAsState(
        targetValue = if (favorito) Color(0xFFD71920)
        else if (sobreImagen) Color(0xFF202020) else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(180),
        label = "color favorito"
    )
    val escala by animateFloatAsState(
        targetValue = if (favorito) 1.12f else 1f,
        animationSpec = tween(200),
        label = "escala favorito"
    )
    IconButton(
        onClick = onClick,
        modifier = modifier.size(44.dp)
            .then(if (sobreImagen) Modifier.background(Color.White.copy(alpha = 0.94f), CircleShape) else Modifier)
            .semantics { contentDescription = if (favorito) "Quitar de favoritos" else "Añadir a favoritos" }
    ) {
        IconoTienda(
            seccion = SeccionTienda.Favoritos,
            color = color,
            lleno = favorito,
            modifier = Modifier.graphicsLayer { scaleX = escala; scaleY = escala }
        )
    }
}

@Composable
fun IconoTienda(
    seccion: SeccionTienda,
    color: Color,
    modifier: Modifier = Modifier,
    lleno: Boolean = false
) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val trazo = 1.7.dp.toPx()
        val borde = Stroke(width = trazo, cap = StrokeCap.Round)
        when (seccion) {
            SeccionTienda.Inicio -> {
                val p = Path().apply {
                    moveTo(w * 0.11f, h * 0.43f)
                    lineTo(w * 0.50f, h * 0.10f)
                    lineTo(w * 0.89f, h * 0.43f)
                    lineTo(w * 0.79f, h * 0.43f)
                    lineTo(w * 0.79f, h * 0.88f)
                    lineTo(w * 0.59f, h * 0.88f)
                    lineTo(w * 0.59f, h * 0.62f)
                    lineTo(w * 0.41f, h * 0.62f)
                    lineTo(w * 0.41f, h * 0.88f)
                    lineTo(w * 0.21f, h * 0.88f)
                    lineTo(w * 0.21f, h * 0.43f)
                    close()
                }
                drawPath(p, color, style = borde)
            }
            SeccionTienda.Catalogo -> {
                listOf(0.13f, 0.55f).forEach { x ->
                    listOf(0.13f, 0.55f).forEach { y ->
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(w * x, h * y),
                            size = Size(w * 0.32f, h * 0.32f),
                            cornerRadius = CornerRadius(w * 0.035f),
                            style = borde
                        )
                    }
                }
            }
            SeccionTienda.Buscar -> {
                drawCircle(color, w * 0.30f, Offset(w * 0.41f, h * 0.41f), style = borde)
                drawLine(color, Offset(w * 0.64f, h * 0.64f), Offset(w * 0.88f, h * 0.88f),
                    strokeWidth = trazo, cap = StrokeCap.Round)
            }
            SeccionTienda.Mapa -> {
                val pin = Path().apply {
                    moveTo(w * 0.5f, h * 0.92f)
                    cubicTo(w * 0.4f, h * 0.8f, w * 0.17f, h * 0.55f, w * 0.17f, h * 0.4f)
                    cubicTo(w * 0.17f, 0f, w * 0.83f, 0f, w * 0.83f, h * 0.4f)
                    cubicTo(w * 0.83f, h * 0.55f, w * 0.6f, h * 0.8f, w * 0.5f, h * 0.92f)
                    close()
                }
                drawPath(pin, color, style = borde)
                drawCircle(color, w * 0.11f, Offset(w * 0.5f, h * 0.4f), style = borde)
            }
            SeccionTienda.Favoritos -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.88f)
                    cubicTo(w * 0.32f, h * 0.71f, w * 0.08f, h * 0.53f, w * 0.08f, h * 0.32f)
                    cubicTo(w * 0.08f, h * 0.06f, w * 0.38f, h * 0.04f, w * 0.50f, h * 0.26f)
                    cubicTo(w * 0.62f, h * 0.04f, w * 0.92f, h * 0.06f, w * 0.92f, h * 0.32f)
                    cubicTo(w * 0.92f, h * 0.53f, w * 0.68f, h * 0.71f, w * 0.50f, h * 0.88f)
                    close()
                }
                if (lleno) drawPath(p, color)
                else drawPath(p, color, style = borde)
            }
        }
    }
}
