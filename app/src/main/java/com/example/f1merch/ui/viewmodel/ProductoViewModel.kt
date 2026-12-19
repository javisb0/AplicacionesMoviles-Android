package com.example.f1merch.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.f1merch.data.local.entity.Producto
import com.example.f1merch.data.local.ProductosAmpliados
import com.example.f1merch.data.repository.ProductoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductoViewModel @Inject constructor(
    private val repository: ProductoRepository
) : ViewModel() {
    val productos: StateFlow<List<Producto>> = repository.obtenerProductos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun obtenerProducto(id: Int) = repository.obtenerProducto(id)

    fun obtenerPorTipo(tipo: String) = repository.obtenerPorTipo(tipo)

    fun buscarProductos(texto: String) = repository.buscarProductos(texto)

    fun ampliarCatalogo(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val cantidad = repository.importarProductos(ProductosAmpliados.productos)
                onResult(true, if (cantidad == 0) "El catálogo ampliado ya está disponible"
                    else "Se han añadido $cantidad productos")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onResult(false, "No se pudo ampliar el catálogo")
            }
        }
    }

    fun guardarProducto(producto: Producto, onResult: (Boolean, String) -> Unit) {
        if (producto.nombre.isBlank() || producto.descripcion.isBlank() || producto.tipo.isBlank()) {
            onResult(false, "Completa todos los campos")
            return
        }
        if (!producto.precio.isFinite() || producto.precio <= 0 || producto.stock < 0) {
            onResult(false, "Revisa el precio y el stock")
            return
        }

        viewModelScope.launch {
            try {
                if (producto.id == 0) {
                    repository.insertarProducto(producto)
                } else if (repository.actualizarProducto(producto) == 0) {
                    onResult(false, "El producto ya no existe")
                    return@launch
                }
                onResult(true, "Producto guardado")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onResult(false, "No se pudo guardar el producto")
            }
        }
    }

    fun eliminarProducto(producto: Producto, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val borrado = repository.eliminarProducto(producto) > 0
                onResult(borrado, if (borrado) "Producto eliminado" else "El producto ya no existe")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onResult(false, "No se pudo eliminar el producto")
            }
        }
    }
}
