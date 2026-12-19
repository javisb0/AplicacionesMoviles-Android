package com.example.f1merch.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.f1merch.R
import com.example.f1merch.data.local.entity.Producto
import java.util.Locale

private val RojoTienda = Color(0xFFD71920)
private val FondoImagen = Color(0xFFF3F3F3)

private val TiendaClara = lightColorScheme(
    primary = Color(0xFF181818),
    onPrimary = Color.White,
    secondary = RojoTienda,
    onSecondary = Color.White,
    primaryContainer = Color(0xFFE9E6E3),
    onPrimaryContainer = Color(0xFF181818),
    background = Color(0xFFFAFAF9),
    onBackground = Color(0xFF181818),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF181818),
    surfaceVariant = Color(0xFFF0EFED),
    onSurfaceVariant = Color(0xFF5A5653),
    outline = Color(0xFFB7B3AF),
    outlineVariant = Color(0xFFE5E2DF),
    error = Color(0xFFB91C1C)
)

private val TiendaOscura = darkColorScheme(
    primary = Color(0xFFF4F2EF),
    onPrimary = Color(0xFF181818),
    secondary = Color(0xFFFF5B61),
    onSecondary = Color(0xFF181818),
    primaryContainer = Color(0xFF353331),
    onPrimaryContainer = Color(0xFFF4F2EF),
    background = Color(0xFF191919),
    onBackground = Color(0xFFF4F2EF),
    surface = Color(0xFF222222),
    onSurface = Color(0xFFF4F2EF),
    surfaceVariant = Color(0xFF31302F),
    onSurfaceVariant = Color(0xFFCFCCC8),
    outline = Color(0xFF807C78),
    outlineVariant = Color(0xFF3B3937),
    error = Color(0xFFFF8588)
)

@Composable
fun TemaTienda(content: @Composable () -> Unit) {
    val esquema = if (MaterialTheme.colorScheme.background.luminance() < 0.4f)
        TiendaOscura else TiendaClara

    MaterialTheme(
        colorScheme = esquema,
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes,
        content = content
    )
}

@Composable
fun BarraTienda(
    titulo: String? = null,
    volver: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding()
                    .heightIn(min = 60.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (volver != null) {
                    TextButton(
                        onClick = volver,
                        contentPadding = PaddingValues(end = 12.dp)
                    ) {
                        Text("‹", fontSize = 29.sp, fontWeight = FontWeight.Normal)
                        Text("Volver")
                    }
                }
                if (titulo == null) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text("F1", color = MaterialTheme.colorScheme.secondary,
                            fontSize = 25.sp, fontWeight = FontWeight.Black)
                        Text("MERCH", fontSize = 25.sp, fontWeight = FontWeight.Black,
                            letterSpacing = (-1).sp, maxLines = 1)
                    }
                } else {
                    Text(
                        text = titulo,
                        modifier = Modifier.weight(1f),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                acciones()
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

private fun imagenInicial(nombre: String): String = when (nombre.trim().lowercase(Locale.ROOT)) {
    "camiseta ferrari" -> "camiseta_ferrari"
    "camiseta red bull" -> "camiseta_red_bull"
    "gorra mercedes" -> "gorra_mercedes"
    "gorra mclaren" -> "gorra_mclaren"
    "sudadera ferrari" -> "sudadera_ferrari"
    "sudadera aston martin" -> "sudadera_aston_martin"
    "llavero f1" -> "llavero_f1"
    "taza formula 1" -> "taza_formula_1"
    else -> ""
}

@Composable
fun ImagenProducto(
    producto: Producto,
    modifier: Modifier = Modifier,
    ajuste: ContentScale = ContentScale.Fit
) {
    val context = LocalContext.current
    val recurso = remember(producto.imagen, producto.nombre) {
        val nombre = producto.imagen.ifBlank { imagenInicial(producto.nombre) }
            .substringBeforeLast('.')
        if (nombre.isBlank()) 0
        else context.resources.getIdentifier(nombre, "drawable", context.packageName)
    }
    Box(
        modifier = modifier.background(FondoImagen),
        contentAlignment = Alignment.Center
    ) {
        if (recurso != 0) {
            Image(
                painter = painterResource(recurso),
                contentDescription = producto.nombre,
                contentScale = ajuste,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.logof1merch),
                    contentDescription = null,
                    modifier = Modifier.size(56.dp),
                    contentScale = ContentScale.Fit
                )
                Text(
                    text = "Imagen no disponible",
                    color = Color(0xFF55514D),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
fun TarjetaProducto(
    producto: Producto,
    onClick: () -> Unit,
    favorito: Boolean = false,
    alternarFavorito: (() -> Unit)? = null
) {
    var visible by remember(producto.id) { mutableStateOf(false) }
    LaunchedEffect(producto.id) { visible = true }
    val aparicion by animateFloatAsState(
        if (visible) 1f else 0f,
        animationSpec = tween(240),
        label = "aparicion producto"
    )
    Column(
        modifier = Modifier.fillMaxWidth().graphicsLayer {
            alpha = aparicion
            translationY = (1f - aparicion) * 9.dp.toPx()
        }.clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(0.75f)) {
            ImagenProducto(producto, Modifier.fillMaxSize())
            if (alternarFavorito != null) {
                BotonFavorito(
                    favorito = favorito,
                    onClick = alternarFavorito,
                    modifier = Modifier.align(Alignment.TopEnd).padding(5.dp),
                    sobreImagen = true
                )
            }
            if (producto.stock == 0) {
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Text("Agotado", modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
                }
            }
        }
        Text(
            text = producto.tipo.uppercase(Locale.ROOT),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.7.sp,
            modifier = Modifier.padding(top = 5.dp)
        )
        Text(
            text = producto.nombre,
            fontWeight = FontWeight.Medium,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 2,
            minLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = formatoPrecio(producto.precio),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
    }
}

@Composable
fun Disponibilidad(stock: Int) {
    val color = if (stock > 0) {
        if (MaterialTheme.colorScheme.background.luminance() < 0.4f)
            Color(0xFF8FCE9F) else Color(0xFF23743D)
    } else MaterialTheme.colorScheme.error

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(
            if (stock > 0) "Disponible · $stock unidades" else "Agotado",
            color = color,
            fontWeight = FontWeight.Medium,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun EstadoVacio(titulo: String, descripcion: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(descripcion, color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium)
    }
}

fun formatoPrecio(precio: Double): String = String.format(Locale("es", "ES"), "%.2f €", precio)
