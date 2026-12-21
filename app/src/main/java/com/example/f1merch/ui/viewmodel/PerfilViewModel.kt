package com.example.f1merch.ui.viewmodel

import android.graphics.Bitmap
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.f1merch.data.repository.PerfilRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class PerfilViewModel @Inject constructor(private val perfil: PerfilRepository) : ViewModel() {
    val modoOscuro = perfil.modoOscuro.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    var foto by mutableStateOf<Bitmap?>(null)
        private set
    var ocupado by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf<String?>(null)

    fun cambiarTema(activado: Boolean) {
        viewModelScope.launch {
            try {
                perfil.cambiarTema(activado)
                mensaje = null
            } catch (_: IOException) {
                mensaje = "No se pudo guardar el tema"
            }
        }
    }

    fun cargarFoto(id: Int) {
        if (ocupado) return
        viewModelScope.launch {
            ocupado = true
            foto = perfil.leerFoto(id)
            ocupado = false
        }
    }

    fun guardarFoto(id: Int, imagen: Bitmap?) {
        if (imagen == null) {
            mensaje = "Captura cancelada o sin imagen"
            return
        }
        viewModelScope.launch {
            ocupado = true
            try {
                perfil.guardarFoto(id, imagen)
                foto = imagen
                mensaje = null
            } catch (_: IOException) {
                mensaje = "No se pudo guardar la foto"
            } finally {
                ocupado = false
            }
        }
    }
}
