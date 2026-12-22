package com.example.f1merch.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.f1merch.data.local.entity.Usuario
import com.example.f1merch.data.repository.UsuarioRepository
import com.example.f1merch.data.util.HashPassword
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UsuarioViewModel @Inject constructor(
    private val repository: UsuarioRepository
) : ViewModel() {
    val usuarios: StateFlow<List<Usuario>> = repository.obtenerUsuarios()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    fun agregarUsuario(nombre: String, email: String, password: String) {
        viewModelScope.launch {
            repository.insertarUsuario(
                Usuario(nombre = nombre, email = email, password = password)
            )
        }
    }

    fun registrarUsuario(nombre: String, email: String, password: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val existente = repository.obtenerUsuarioPorEmail(email)
            if (existente != null) {
                onResult(false, "El correo ya está registrado")
            } else {
                val esAdmin = email.equals("admin@f1.com", ignoreCase = true)

                val passwordHasheada = HashPassword.hash(password)

                repository.insertarUsuario(Usuario(nombre = nombre, email = email, password = passwordHasheada, esAdmin = esAdmin))
                onResult(true, "Registro exitoso")
            }
        }
    }

    fun iniciarSesion(email: String, password: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val usuario = repository.obtenerUsuarioPorEmail(email)
            if (usuario == null) {
                onResult(false, "El usuario no existe")
            } else if (!HashPassword.verificar(password, usuario.password)) {
                onResult(false, "Contraseña incorrecta")
            } else {
                onResult(true, "Bienvenido ${usuario.nombre}")
            }
        }
    }
}