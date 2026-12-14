package com.example.f1merch.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.f1merch.data.local.dao.UsuarioDao
import com.example.f1merch.data.local.entity.Usuario
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UsuarioViewModel @Inject constructor(
    private val usuarioDao: UsuarioDao
) : ViewModel() {
    val usuarios: StateFlow<List<Usuario>> = usuarioDao.obtenerUsuarios()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    fun agregarUsuario(nombre: String, email: String, password: String) {
        viewModelScope.launch {
            usuarioDao.insertarUsuario(
                Usuario(nombre = nombre, email = email, password = password)
            )
        }
    }

    fun registrarUsuario(nombre: String, email: String, password: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val existente = usuarioDao.obtenerUsuarioPorEmail(email)
            if (existente != null) {
                onResult(false, "El correo ya está registrado")
            } else {
                usuarioDao.insertarUsuario(Usuario(nombre = nombre, email = email, password = password))
                onResult(true, "Registro exitoso")
            }
        }
    }

    fun iniciarSesion(email: String, password: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val usuario = usuarioDao.obtenerUsuarioPorEmail(email)
            if (usuario == null) {
                onResult(false, "El usuario no existe")
            } else if (usuario.password != password) {
                onResult(false, "Contraseña incorrecta")
            } else {
                onResult(true, "Bienvenido ${usuario.nombre}")
            }
        }
    }
}