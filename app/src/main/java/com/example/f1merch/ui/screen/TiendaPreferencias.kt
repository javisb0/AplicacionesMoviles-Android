package com.example.f1merch.ui.screen

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

enum class SeccionTienda(val titulo: String) {
    Inicio("Inicio"),
    Catalogo("Catálogo"),
    Buscar("Buscar"),
    Favoritos("Favoritos"),
    Mapa("Mapa")
}

private fun preferenciasTienda(context: Context): SharedPreferences =
    context.applicationContext.getSharedPreferences("f1merch_catalogo", Context.MODE_PRIVATE)

private fun idsFavoritos(preferencias: SharedPreferences): Set<Int> =
    preferencias.getStringSet("favoritos", emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()

@Composable
fun recordarFavoritos(): State<Set<Int>> {
    val contexto = LocalContext.current
    val preferencias = remember(contexto) { preferenciasTienda(contexto) }
    val estado = remember(preferencias) { mutableStateOf(idsFavoritos(preferencias)) }
    DisposableEffect(preferencias) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { p, clave ->
            if (clave == "favoritos") estado.value = idsFavoritos(p)
        }
        preferencias.registerOnSharedPreferenceChangeListener(listener)
        estado.value = idsFavoritos(preferencias)
        onDispose { preferencias.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return estado
}

fun cambiarFavorito(contexto: Context, productoId: Int) {
    val preferencias = preferenciasTienda(contexto)
    val ids = idsFavoritos(preferencias).toMutableSet()
    if (!ids.add(productoId)) ids.remove(productoId)
    preferencias.edit().putStringSet("favoritos", ids.map { it.toString() }.toSet()).apply()
}

private fun leerSeccion(preferencias: SharedPreferences): SeccionTienda =
    SeccionTienda.entries.firstOrNull {
        it.name == preferencias.getString("seccion", SeccionTienda.Inicio.name) && it != SeccionTienda.Buscar
    } ?: SeccionTienda.Inicio

@Composable
fun recordarSeccion(): State<SeccionTienda> {
    val contexto = LocalContext.current
    val preferencias = remember(contexto) { preferenciasTienda(contexto) }
    val estado = remember(preferencias) { mutableStateOf(leerSeccion(preferencias)) }
    DisposableEffect(preferencias) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { p, clave ->
            if (clave == "seccion") estado.value = leerSeccion(p)
        }
        preferencias.registerOnSharedPreferenceChangeListener(listener)
        estado.value = leerSeccion(preferencias)
        onDispose { preferencias.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return estado
}

fun seleccionarSeccion(contexto: Context, seccion: SeccionTienda) {
    if (seccion != SeccionTienda.Buscar) {
        preferenciasTienda(contexto).edit().putString("seccion", seccion.name).apply()
    }
}
