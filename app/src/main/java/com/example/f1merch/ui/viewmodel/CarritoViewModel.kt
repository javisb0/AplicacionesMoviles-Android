package com.example.f1merch.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.f1merch.data.repository.CarritoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CarritoViewModel @Inject constructor(private val carrito: CarritoRepository) : ViewModel() {
    var ocupado by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var agregado by mutableStateOf(false)
        private set

    fun observar(usuarioId: Int) = carrito.observar(usuarioId).catch {
        error = "No se pudo cargar el carrito."
        emit(emptyList())
    }

    fun agregar(usuarioId: Int, productoId: Int) = modificar {
        if (carrito.agregar(usuarioId, productoId)) agregado = true
        else error = "No quedan más unidades disponibles."
    }

    fun restar(usuarioId: Int, productoId: Int) = modificar { carrito.restar(usuarioId, productoId) }

    fun quitar(usuarioId: Int, productoId: Int) = modificar { carrito.quitar(usuarioId, productoId) }

    fun limpiarAviso() {
        agregado = false
        error = null
    }

    private fun modificar(operacion: suspend () -> Unit) {
        if (ocupado) return
        ocupado = true
        limpiarAviso()
        viewModelScope.launch {
            try {
                operacion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = "No se pudo actualizar el carrito."
            } finally {
                ocupado = false
            }
        }
    }
}
