package com.example.f1merch.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.f1merch.data.local.entity.LineaCarrito
import com.example.f1merch.data.repository.CarritoModificado
import com.example.f1merch.data.repository.CarritoRepository
import com.example.f1merch.data.repository.PedidoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PedidoViewModel @Inject constructor(
    private val pedidos: PedidoRepository,
    private val carrito: CarritoRepository
) : ViewModel() {
    var confirmando by mutableStateOf(false)
        private set
    var pedidoConfirmado by mutableStateOf<Long?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun resumen(usuarioId: Int) = carrito.observar(usuarioId).catch {
        error = "No se pudo cargar el resumen."
        emit(emptyList())
    }

    fun gastos(usuarioId: Int) = pedidos.gastoPorCategoria(usuarioId).catch {
        error = "No se pudo cargar el gasto."
        emit(emptyList())
    }

    fun historial(usuarioId: Int) = pedidos.historial(usuarioId).catch {
        error = "No se pudo cargar el historial."
        emit(emptyList())
    }

    fun factura(usuarioId: Int, pedidoId: Long) = flow {
        val factura = pedidos.factura(usuarioId, pedidoId)
        if (factura == null) error = "No se ha encontrado la factura."
        else emit(factura)
    }.catch { error = "No se pudo cargar la factura." }

    fun confirmar(usuarioId: Int, resumen: List<LineaCarrito>) {
        if (confirmando || pedidoConfirmado != null || resumen.isEmpty()) return
        confirmando = true
        error = null
        viewModelScope.launch {
            try {
                pedidoConfirmado = pedidos.confirmar(usuarioId, resumen)
            } catch (e: CarritoModificado) {
                error = "Ha cambiado el carrito o el stock. Revisa las cantidades y el total."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = "No se pudo completar el pedido. Vuelve a intentarlo."
            } finally {
                confirmando = false
            }
        }
    }
}
